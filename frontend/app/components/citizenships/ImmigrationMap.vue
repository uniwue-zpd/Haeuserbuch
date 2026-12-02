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
const CORE_RADIUS_KM = 150;
const TARGET_SOURCE_ID = "immigration-target";

const ORIGIN_COLOR = "#3254a8";
const TARGET_COLOR = "#d9480f";

const INITIAL_ZOOM = 6.5;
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
    filter: [">", ["get", "distanceKm"], CORE_RADIUS_KM],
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

const debouncedLoadFeatures = debounce(loadFeatures, 500);
watch(() => props.filters, debouncedLoadFeatures, { deep: true });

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
      <UIcon name="i-lucide-info" class="mt-0.5 size-4 shrink-0 text-muted" />
      Die Karte zeigt die Zuwanderung nach Würzburg: die Herkunftsorte der eingebürgerten Personen, deren
      Herkunftsort identifiziert werden konnte.
    </p>
    <p class="text-sm text-muted">
      Herkunftsorte: {{ features.length }} · Personen erfasst: {{ totalPersons }}
    </p>
    <div class="relative">
      <div :id="MAP_ID" class="h-144 w-full overflow-hidden rounded-md" />
      <div
        v-if="loading"
        class="pointer-events-none absolute left-3 top-3 flex items-center gap-2 rounded-md bg-default/90 px-3 py-1.5 text-sm text-muted shadow"
      >
        <UIcon name="i-lucide-loader-circle" class="size-4 animate-spin" />
        Herkunftsorte werden geladen…
      </div>
      <div
        v-else-if="hasError || !features.length"
        class="pointer-events-none absolute inset-x-0 top-1/2 mx-auto w-fit -translate-y-1/2 rounded-md bg-default/90 px-4 py-2 text-sm text-muted shadow"
      >
        {{ hasError ? "Die Herkunftsorte konnten nicht geladen werden." : "Keine identifizierten Herkunftsorte für die aktuelle Auswahl." }}
      </div>
    </div>
    <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm font-medium text-muted">
      <span class="font-semibold">Legende</span>
      <span class="flex items-center gap-2">
        Dichte: gering
        <span
          class="h-3 w-16 rounded-full"
          :style="{ background: `linear-gradient(to right, ${ HEATMAP_COLORS.slice(1).join(', ') })` }"
        />
        hoch
      </span>
      <USeparator orientation="vertical" class="h-4" />
      <span class="flex items-center gap-2">
        <span class="size-2 rounded-full ring-1 ring-white" :style="{ backgroundColor: ORIGIN_COLOR }" />
        Herkunftsort über {{ CORE_RADIUS_KM }} km entfernt
      </span>
      <USeparator orientation="vertical" class="h-4" />
      <span class="flex items-center gap-2">
        <span class="size-2 rounded-full opacity-70" :style="{ backgroundColor: ORIGIN_COLOR }" />
        weniger
        <span class="size-5 rounded-full opacity-70" :style="{ backgroundColor: ORIGIN_COLOR }" />
        mehr Personen
      </span>
      <USeparator orientation="vertical" class="h-4" />
      <span class="flex items-center gap-2">
        <span class="size-3 rounded-full" :style="{ backgroundColor: TARGET_COLOR }" />
        Würzburg
      </span>
    </div>
  </div>
</template>
