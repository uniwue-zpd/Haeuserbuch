<script setup lang="ts">
import type { PickingInfo } from "@deck.gl/core";
import { ArcLayer, ScatterplotLayer } from "@deck.gl/layers";
import { MapboxOverlay } from "@deck.gl/mapbox";
import maplibregl, { type RasterLayerSpecification, type RasterSourceSpecification } from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { initMap } from "~/service/map_init";

/**
 * Immigration to Würzburg: arcs from the identified origin places of the naturalized persons (matching the
 * Bürgermatrikel filters) to Würzburg, weighted by the number of persons.
 */
const props = defineProps<{
  filters: FilterCitizenship;
}>();

const citizenshipApi = useCitizenships();
const { sources, layers } = useTiles();

const MAP_ID = "citizenship-immigration-map";
/** Same colours as the origin/emigration markers in `PersonMap.vue` */
const ORIGIN_COLOR: [number, number, number] = [50, 84, 168];
const TARGET_COLOR: [number, number, number] = [217, 72, 15];
/** Origins closer than this (in degrees) to Würzburg get no arc */
const MIN_ARC_DISTANCE = 0.05;

const features = ref<MigrationPlaceFeature[]>([]);
const loading = ref(false);
const hasError = ref(false);

const totalPersons = computed(() => features.value.reduce((sum, feature) => sum + feature.properties.count, 0));
const maxCount = computed(() => Math.max(1, ...features.value.map((feature) => feature.properties.count)));

let map: maplibregl.Map | null = null;
let deckOverlay: MapboxOverlay | null = null;
let mapLoaded = false;
let latestRequest = 0;

/** sqrt scale, so single persons stay visible next to large groups */
const scale = (count: number, min: number, max: number) => min + (max - min) * Math.sqrt(count / maxCount.value);

const isFarFromTarget = (feature: MigrationPlaceFeature) => {
  const [lng, lat] = feature.geometry.coordinates;
  return Math.hypot(lng - DEFAULT_MAP_CENTER[0], lat - DEFAULT_MAP_CENTER[1]) > MIN_ARC_DISTANCE;
};

const isPlaceFeature = (object: unknown): object is MigrationPlaceFeature =>
  typeof object === "object" && object !== null && "properties" in object;

function createLayers() {
  return [
    new ArcLayer<MigrationPlaceFeature>({
      id: "immigration-arcs",
      data: features.value.filter(isFarFromTarget),
      getSourcePosition: (feature) => feature.geometry.coordinates,
      getTargetPosition: () => DEFAULT_MAP_CENTER,
      getSourceColor: [...ORIGIN_COLOR, 210],
      getTargetColor: [...TARGET_COLOR, 210],
      getWidth: (feature) => scale(feature.properties.count, 1, 8),
      widthUnits: "pixels",
      // The map is shown top-down (pitch 0): tilt the arcs into the map plane so they curve visibly
      getTilt: 90,
      getHeight: 0.4,
      pickable: true,
      autoHighlight: true,
      highlightColor: [255, 200, 0, 230],
      updateTriggers: { getWidth: maxCount.value },
    }),
    new ScatterplotLayer<MigrationPlaceFeature>({
      id: "immigration-origins",
      data: features.value,
      getPosition: (feature) => feature.geometry.coordinates,
      getRadius: (feature) => scale(feature.properties.count, 3, 12),
      radiusUnits: "pixels",
      getFillColor: [...ORIGIN_COLOR, 230],
      getLineColor: [255, 255, 255],
      lineWidthMinPixels: 1,
      stroked: true,
      pickable: true,
      autoHighlight: true,
      highlightColor: [255, 200, 0, 230],
      updateTriggers: { getRadius: maxCount.value },
    }),
    new ScatterplotLayer<{ position: [number, number] }>({
      id: "immigration-target",
      data: [{ position: DEFAULT_MAP_CENTER }],
      getPosition: (target) => target.position,
      getRadius: 7,
      radiusUnits: "pixels",
      getFillColor: TARGET_COLOR,
      getLineColor: [255, 255, 255],
      lineWidthMinPixels: 2,
      stroked: true,
    }),
  ];
}

function renderLayers() {
  if (mapLoaded) deckOverlay?.setProps({ layers: createLayers() });
}

/** Fits the view to all origin places plus Würzburg */
function fitToFeatures() {
  if (!map || !mapLoaded || !features.value.length) return;
  const bounds = new maplibregl.LngLatBounds(DEFAULT_MAP_CENTER, DEFAULT_MAP_CENTER);
  features.value.forEach((feature) => bounds.extend(feature.geometry.coordinates));
  map.fitBounds(bounds, { padding: 60, maxZoom: 8, duration: 600 });
}

async function loadFeatures() {
  const request = ++latestRequest;
  loading.value = true;
  hasError.value = false;
  try {
    const collection = await citizenshipApi.fetchImmigrationGeoJson(props.filters);
    if (request !== latestRequest) return;
    features.value = collection.features.filter((feature) => feature.geometry?.coordinates);
    renderLayers();
    fitToFeatures();
  } catch (error) {
    if (request !== latestRequest) return;
    console.error("Unable to load immigration places", error);
    hasError.value = true;
    features.value = [];
    renderLayers();
  } finally {
    if (request === latestRequest) loading.value = false;
  }
}

const debouncedLoadFeatures = debounce(loadFeatures, 500);
watch(() => props.filters, debouncedLoadFeatures, { deep: true });

function getTooltip({ object }: PickingInfo) {
  if (!isPlaceFeature(object)) return null;
  const { count, realName } = object.properties;
  return { text: `${count} Person${count === 1 ? "" : "en"} aus ${realName ?? "unbekanntem Ort"}` };
}

function handleHover({ object }: PickingInfo) {
  if (map) map.getCanvas().style.cursor = isPlaceFeature(object) ? "pointer" : "";
}

function handleClick({ object }: PickingInfo) {
  if (isPlaceFeature(object)) navigateTo(`/orte/${object.properties.id}`);
}

onMounted(() => {
  map = initMap(
    MAP_ID,
    DEFAULT_MAP_CENTER,
    5,
    sources.value as Record<string, RasterSourceSpecification>,
    layers.value as RasterLayerSpecification[],
    { constrainToRasterBounds: false },
  );
  deckOverlay = new MapboxOverlay({
    interleaved: false,
    layers: [],
    getTooltip,
    onHover: handleHover,
    onClick: handleClick,
    onError: (error) => console.error("Unable to render the immigration overlay", error),
  });
  map.addControl(deckOverlay as unknown as maplibregl.IControl);
  map.on("load", () => {
    mapLoaded = true;
    renderLayers();
    fitToFeatures();
  });
  loadFeatures();
});

onBeforeUnmount(() => {
  if (map && deckOverlay && map.hasControl(deckOverlay as unknown as maplibregl.IControl)) {
    map.removeControl(deckOverlay as unknown as maplibregl.IControl);
  }
  deckOverlay = null;
  map?.remove();
  map = null;
});
</script>

<template>
  <div class="flex flex-col gap-3">
    <div class="flex flex-wrap items-center justify-between gap-3 border-b border-default pb-3">
      <p class="text-sm text-muted">
        Herkunftsorte: {{ features.length }} · zugeordnete Personen: {{ totalPersons }}
      </p>
      <div class="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm font-medium text-muted">
        <span class="flex items-center gap-2">
          <span class="size-3 rounded-full" :style="{ backgroundColor: `rgb(${ORIGIN_COLOR.join(',')})` }" />
          Herkunftsort
        </span>
        <span class="flex items-center gap-2">
          <span class="size-3 rounded-full" :style="{ backgroundColor: `rgb(${TARGET_COLOR.join(',')})` }" />
          Würzburg
        </span>
      </div>
    </div>

    <div class="relative">
      <div :id="MAP_ID" class="h-[36rem] w-full overflow-hidden rounded-md" />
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

    <p class="text-xs text-muted">
      Gezählt werden die eingebürgerten Personen mit identifiziertem Herkunftsort. Linienstärke und Punktgröße
      entsprechen der Anzahl der Personen; Orte ohne Koordinaten werden nicht angezeigt. Ein Klick öffnet den Ort.
    </p>
  </div>
</template>
