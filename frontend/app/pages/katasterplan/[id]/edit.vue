<script setup lang="ts">
import BuildingForm from "~/components/forms/BuildingForm.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Gebäude bearbeiten'
}));

const route = useRoute();
const building_id = Number(route.params.id);
const buildingApi = useBuildings();
const { data: buildingItem, error: hasError } = await useAsyncData(`building-${building_id}-details`, () => buildingApi.getBuilding(building_id));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => {
  const feature = buildingItem.value;
  const label = feature && isBuildingFeature(feature)
    ? feature.properties.districtPropertyNumber
    : null;
  return [
    { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
    { label: 'Katasterplan', icon: 'i-lucide-building', to: '/katasterplan' },
    { label: label || `Gebäude ${ building_id }`, to: `/katasterplan/${ building_id }` },
    { label: 'Bearbeitungsmodus' }
  ];
});
</script>

<template>
  <FetchError v-if="hasError" :error="hasError"/>
  <div v-else class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <BuildingForm
        header="Gebäude bearbeiten"
        action="edit"
        :building="buildingItem ?? undefined"
    />
  </div>
</template>
