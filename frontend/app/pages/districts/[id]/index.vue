<script setup lang="ts">
import DistrictSkeleton from "~/components/UI/skeletons/DistrictSkeleton.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

const route = useRoute();
const districtApi = useDistricts();
const buildingApi = useBuildings();

const districtId = Number(route.params.id);

const {
  data: districtItem,
  pending: districtPending,
  error: hasError,
} = useAsyncData(
  `district-${districtId}-details`,
  () => districtApi.getDistrict(districtId),
);

const { data: relatedBuildings, pending: buildingsPending } = useAsyncData(
  `district-${districtId}-buildings`,
  () => buildingApi.filterBuildings({ "district-id": districtId }),
  { default: () => [] },
);

const isLoading = computed(
  () => districtPending.value || buildingsPending.value,
);

useHead(() => ({
  title: districtItem.value
    ? `${districtItem.value.name || "Unbekannt"} - Distriktverzeichnis`
    : "Nicht gefunden",
}));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Distrikte", icon: "i-lucide-map-pin", to: "/districts" },
  { label: `Distrikt ${ districtItem.value?.name ?? districtId }` },
]);
</script>

<template>
  <DistrictSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div v-else class="flex min-h-full flex-col gap-4">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <Card>
      <template #title>
        <h1 class="text-3xl font-bold text-highlighted">
          Distrikt {{ districtItem?.name }}
        </h1>
      </template>
      <template #content>
        <div class="flex flex-col gap-2">
          <div v-show="districtItem?.description">
            <div class="flex flex-col gap-2">
              <div class="text-xs font-bold">Beschreibung</div>
              <div>{{ districtItem?.description }}</div>
            </div>
          </div>
          <Divider />
          <div v-show="relatedBuildings.length > 0" class="flex flex-col gap-2">
            <h2 class="text-lg font-bold text-highlighted">Zugeordnete Gebäude</h2>
            <DataTable :value="relatedBuildings" paginator :rows="10" stripedRows>
              <Column
                field="districtPropertyNumber"
                header="Bezeichnung"
                :sortable="true"
              >
                <template #body="{ data }">
                  <NuxtLink
                    :to="`/katasterplan/${data.id}`"
                    class="font-bold text-highlighted"
                  >
                    {{ data.districtPropertyNumber }}
                  </NuxtLink>
                </template>
              </Column>
            </DataTable>
          </div>
        </div>
      </template>
      <template #footer>
        <Panel header="Notizen" toggleable v-show="districtItem?.generalNotes">
          <template #header>
            <p class="text-sm font-bold text-highlighted">Notizen</p>
          </template>
          <p class="text-sm text-highlighted">{{ districtItem?.generalNotes }}</p>
        </Panel>
      </template>
    </Card>
    <UIContentMetadata
      :created-date="districtItem?.createdDate"
      :created-by="districtItem?.createdBy"
      :last-modified-date="districtItem?.lastModifiedDate"
      :last-modified-by="districtItem?.lastModifiedBy"
    />
  </div>
</template>
