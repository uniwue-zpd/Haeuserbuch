<script setup lang="ts">
import maplibregl, {
  type GeoJSONSource,
  type MapLayerMouseEvent,
  type RasterLayerSpecification,
  type RasterSourceSpecification,
} from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { initMap } from "~/service/map_init";

const props = defineProps<{
  filters: FilterCitizenship;
}>();

const citizenshipApi = useCitizenships();
const { sources, layers } = useTiles();

const MAP_ID = "citizenship-immigration-map";
const SOURCE_ID = "immigration-places";
const HEATMAP_LAYER_ID = "immigration-heatmap";
const CIRCLE_LAYER_ID = "immigration-circles";
const OUTLIER_LAYER_ID = "immigration-outliers";
/** Places farther away than the threshold get their own point */
const CORE_RADIUS_KM = ref(200);
const TARGET_SOURCE_ID = "immigration-target";

const ORIGIN_COLOR = "#3254a8";
const TARGET_COLOR = "#d9480f";

const INITIAL_ZOOM = 7;
/** Zoom range in which the heatmap fades into circles */
const FADE_START_ZOOM = 8;
const FADE_END_ZOOM = 9;
/** Color ramp from transparent to the origin color to the target color (densest areas) */
const HEATMAP_COLORS = ["rgba(50,84,168,0)", "rgba(50,84,168,0.45)", "#7b6fd6", "#f2a541", TARGET_COLOR] as const;

const features = ref<MigrationPlaceFeature[]>([]);
const loading = ref(true);
const hasError = ref(false);

const totalPersons = computed(() => features.value.reduce((sum, feature) => sum + feature.properties.count, 0));
const maxCount = computed(() => Math.max(1, ...features.value.map((feature) => feature.properties.count)));

let map: maplibregl.Map | null = null;
let mapLoaded = false;
let latestRequest = 0;
const popup = new maplibregl.Popup({ closeButton: false, closeOnClick: false, offset: 8 });

/** Great-circle distance to Würzburg in km */
const distanceToTargetKm = ([lng, lat]: [number, number]) => {
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const [targetLng, targetLat] = DEFAULT_MAP_CENTER;
  const a = Math.sin(toRad(lat - targetLat) / 2) ** 2
    + Math.cos(toRad(targetLat)) * Math.cos(toRad(lat)) * Math.sin(toRad(lng - targetLng) / 2) ** 2;
  return 6371 * 2 * Math.asin(Math.sqrt(a));
};

/** Map data: the features plus their distance to Würzburg (`distanceKm`) for the outlier layer */
const toCollection = (): MigrationFeatureCollection => ({
  type: "FeatureCollection",
  features: features.value.map((feature) => ({
    ...feature,
    properties: { ...feature.properties, distanceKm: distanceToTargetKm(feature.geometry.coordinates) },
  })),
});

/** Puts the current features on the map; the heatmap weight is relative to the largest place */
function renderFeatures() {
  if (!map || !mapLoaded) return;
  (map.getSource(SOURCE_ID) as GeoJSONSource | undefined)?.setData(toCollection());
  map.setPaintProperty(HEATMAP_LAYER_ID, "heatmap-weight", [
    "interpolate", ["linear"], ["sqrt", ["get", "count"]],
    0, 0,
    Math.sqrt(maxCount.value), 1,
  ]);
}

function addLayers() {
  if (!map) return;
  map.addSource(SOURCE_ID, { type: "geojson", data: toCollection() });
  map.addLayer({
    id: HEATMAP_LAYER_ID,
    type: "heatmap",
    source: SOURCE_ID,
    maxzoom: FADE_END_ZOOM,
    paint: {
      "heatmap-weight": ["interpolate", ["linear"], ["sqrt", ["get", "count"]], 0, 0, 10, 1],
      "heatmap-intensity": ["interpolate", ["linear"], ["zoom"], 4, 0.6, FADE_END_ZOOM, 2],
      "heatmap-radius": ["interpolate", ["linear"], ["zoom"], 4, 8, 6, 14, FADE_END_ZOOM, 30],
      "heatmap-color": [
        "interpolate", ["linear"], ["heatmap-density"],
        0, HEATMAP_COLORS[0],
        0.15, HEATMAP_COLORS[1],
        0.4, HEATMAP_COLORS[2],
        0.7, HEATMAP_COLORS[3],
        1, HEATMAP_COLORS[4],
      ],
      "heatmap-opacity": ["interpolate", ["linear"], ["zoom"], FADE_START_ZOOM, 0.85, FADE_END_ZOOM, 0],
    },
  });
  map.addLayer({
    id: CIRCLE_LAYER_ID,
    type: "circle",
    source: SOURCE_ID,
    minzoom: FADE_START_ZOOM,
    layout: {
      "circle-sort-key": ["-", ["get", "count"]],
    },
    paint: {
      "circle-radius": ["interpolate", ["linear"], ["sqrt", ["get", "count"]], 1, 3, 11, 18],
      "circle-color": ORIGIN_COLOR,
      "circle-opacity": ["interpolate", ["linear"], ["zoom"], FADE_START_ZOOM, 0, FADE_END_ZOOM, 0.6],
      "circle-stroke-color": "#ffffff",
      "circle-stroke-width": 1,
      "circle-stroke-opacity": ["interpolate", ["linear"], ["zoom"], FADE_START_ZOOM, 0, FADE_END_ZOOM, 1],
    },
  });
  map.addLayer({
    id: OUTLIER_LAYER_ID,
    type: "circle",
    source: SOURCE_ID,
    maxzoom: FADE_END_ZOOM,
    filter: [">", ["get", "distanceKm"], CORE_RADIUS_KM.value],
    layout: { "circle-sort-key": ["-", ["get", "count"]] },
    paint: {
      "circle-radius": ["interpolate", ["linear"], ["sqrt", ["get", "count"]], 1, 2.5, 6, 7],
      "circle-color": ORIGIN_COLOR,
      "circle-opacity": ["interpolate", ["linear"], ["zoom"], FADE_START_ZOOM, 0.85, FADE_END_ZOOM, 0],
      "circle-stroke-color": "#ffffff",
      "circle-stroke-width": 1,
      "circle-stroke-opacity": ["interpolate", ["linear"], ["zoom"], FADE_START_ZOOM, 1, FADE_END_ZOOM, 0],
    },
  });
  map.addSource(TARGET_SOURCE_ID, {
    type: "geojson",
    data: { type: "Feature", properties: {}, geometry: { type: "Point", coordinates: DEFAULT_MAP_CENTER } },
  });
  map.addLayer({
    id: TARGET_SOURCE_ID,
    type: "circle",
    source: TARGET_SOURCE_ID,
    paint: {
      "circle-radius": 6,
      "circle-color": TARGET_COLOR,
      "circle-stroke-color": "#ffffff",
      "circle-stroke-width": 2,
    },
  });

  for (const layerId of [CIRCLE_LAYER_ID, OUTLIER_LAYER_ID]) {
    map.on("mousemove", layerId, handleHover);
    map.on("mouseleave", layerId, handleLeave);
    map.on("click", layerId, handleClick);
  }
}

function handleHover(event: MapLayerMouseEvent) {
  const feature = event.features?.[0];
  if (!map || !feature) return;
  const { count, realName } = feature.properties as MigrationPlaceProperties;
  map.getCanvas().style.cursor = "pointer";
  popup
    .setLngLat((feature.geometry as unknown as Point).coordinates)
    .setText(`${ count } ${ count === 1 ? "Person" : "Personen" } aus ${ realName ?? "unbekanntem Ort" }`)
    .addTo(map);
}

function handleLeave() {
  if (map) map.getCanvas().style.cursor = "";
  popup.remove();
}

function handleClick(event: MapLayerMouseEvent) {
  const id = (event.features?.[0]?.properties as MigrationPlaceProperties | undefined)?.id;
  if (id) navigateTo(`/orte/${id}`);
}

/** Data fetching */
async function loadFeatures() {
  const request = ++latestRequest;
  loading.value = true;
  hasError.value = false;
  try {
    const collection = await citizenshipApi.fetchImmigrationGeoJson(props.filters);
    if (request !== latestRequest) return;
    features.value = collection.features.filter((feature) => feature.geometry?.coordinates);
  } catch (error) {
    if (request !== latestRequest) return;
    console.error("Unable to load immigration places", error);
    hasError.value = true;
    features.value = [];
  } finally {
    if (request === latestRequest) {
      loading.value = false;
      renderFeatures();
    }
  }
}

/** Reactivity controls */
const debouncedLoadFeatures = debounce(loadFeatures, 500);
watch(() => props.filters, debouncedLoadFeatures, { deep: true });
watch(CORE_RADIUS_KM, (radius) => {
  if (!map || !mapLoaded) return;
  map.setFilter(OUTLIER_LAYER_ID, [">", ["get", "distanceKm"], radius]);
});

/** Lifecycle */
onMounted(() => {
  map = initMap(
    MAP_ID,
    DEFAULT_MAP_CENTER,
    INITIAL_ZOOM,
    sources.value as Record<string, RasterSourceSpecification>,
    layers.value as RasterLayerSpecification[],
    { constrainToRasterBounds: false },
  );
  map.on("load", () => {
    mapLoaded = true;
    addLayers();
    renderFeatures();
  });
  loadFeatures();
});

onBeforeUnmount(() => {
  popup.remove();
  map?.remove();
  map = null;
});
</script>

<template>
  <div class="flex flex-col gap-3">
    <p class="flex items-start gap-2 text-sm text-default">
      <UIcon name="i-lucide-info" class="mt-0.5 size-4 shrink-0 text-muted"/>
      Die Karte zeigt die Zuwanderung nach Würzburg: die Herkunftsorte der eingebürgerten Personen, deren
      Herkunftsort identifiziert werden konnte.
    </p>
    <div class="flex flex-col gap-3 sm:relative sm:block">
      <div class="relative">
        <div :id="MAP_ID" class="h-[60vh] min-h-80 sm:h-144 lg:h-170 w-full overflow-hidden rounded-md"/>
        <div
          v-if="!loading && (hasError || !features.length)"
          class="pointer-events-none absolute inset-x-0 top-1/2 mx-auto w-fit -translate-y-1/2 rounded-md bg-default/90 p-2 text-sm text-muted shadow"
        >
          {{ hasError ? "Die Herkunftsorte konnten nicht geladen werden." : "Keine identifizierten Herkunftsorte für die aktuelle Auswahl." }}
        </div>
      </div>
      <section
        aria-label="Kartensteuerung"
        class="order-first flex flex-col gap-3 rounded-md border border-default bg-default p-3 sm:absolute sm:left-3 sm:top-3 sm:w-64 sm:border-0 sm:bg-default/90 sm:shadow-md sm:backdrop-blur"
      >
        <div v-if="loading" class="flex items-center gap-2 text-sm text-muted" role="status">
          <UIcon name="i-lucide-loader-circle" class="size-4 animate-spin"/>
          Herkunftsorte werden geladen…
        </div>
        <dl v-else class="grid grid-cols-2 gap-2">
          <div>
            <dt class="text-xs text-muted">Personen</dt>
            <dd class="text-lg font-semibold tabular-nums text-highlighted">{{ totalPersons }}</dd>
          </div>
          <div>
            <dt class="text-xs text-muted">Herkunftsorte</dt>
            <dd class="text-lg font-semibold tabular-nums text-highlighted">{{ features.length }}</dd>
          </div>
        </dl>
        <USeparator />
        <div class="flex flex-col gap-1.5">
          <div class="flex items-center justify-between gap-2 text-sm">
            <span class="font-medium text-default">Heatmap-Abdeckung</span>
            <span class="tabular-nums text-muted">{{ CORE_RADIUS_KM }} km</span>
          </div>
          <USlider
            v-model="CORE_RADIUS_KM"
            :min="0"
            :step="50"
            :max="1000"
            aria-label="Entfernung zu Würzburg, ab der Herkunftsorte als Einzelpunkt angezeigt werden"
          />
          <p class="text-xs text-muted">Entfernung zu Würzburg (Luftlinie)</p>
        </div>
      </section>
      <section
        aria-label="Legende"
        class="flex flex-col gap-1.5 text-xs text-muted sm:pointer-events-none sm:absolute sm:bottom-3 sm:left-3 sm:rounded-md sm:bg-default/90 sm:p-3 sm:shadow-md sm:backdrop-blur"
      >
        <span class="font-semibold text-default">Legende</span>
        <span class="flex items-center gap-2">
          gering
          <span
            class="h-2.5 w-16 rounded-full"
            :style="{ background: `linear-gradient(to right, ${ HEATMAP_COLORS.slice(1).join(', ') })` }"
          />
          hohe Dichte
        </span>
        <span class="flex items-center gap-2">
          wenig
          <span class="size-2 rounded-full opacity-70" :style="{ backgroundColor: ORIGIN_COLOR }" />
          <span class="size-4 rounded-full opacity-70" :style="{ backgroundColor: ORIGIN_COLOR }" />
          mehr Personen
        </span>
        <span class="flex items-center gap-2">
          <span class="size-2 rounded-full ring-1 ring-white" :style="{ backgroundColor: ORIGIN_COLOR }" />
          Herkunftsort außerhalb Heatmap-Abdeckung
        </span>
        <span class="flex items-center gap-2">
          <span class="size-3 rounded-full" :style="{ backgroundColor: TARGET_COLOR }" />
          Würzburg
        </span>
      </section>
    </div>
  </div>
</template>
