<script setup lang="ts">
import TaskBar from "~/components/UI/page_actions/TaskBar.vue";
import StreetSkeleton from "~/components/UI/skeletons/StreetSkeleton.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

const route = useRoute();
const streetApi = useStreets();
const buildingApi = useBuildings();
const streetId = Number(route.params.id);

const {
  data: streetItem,
  pending: streetPending,
  error: hasError,
} = useAsyncData(
  `street-${streetId}-details`,
  () => streetApi.getStreet(streetId),
);

const { data: relatedBuildings, pending: relatedBuildingsPending } =
  useAsyncData(
    `street-${streetId}-buildings`,
    () => buildingApi.filterBuildings({ "street-id": streetId }),
    { default: () => [] },
  );

const altNames = computed(() => streetItem.value?.altNames || null);

const isLoading = computed(
  () => streetPending.value || relatedBuildingsPending.value,
);

useHead(() => ({
  title: streetItem.value
    ? `${streetItem.value.name || "Unbekannt"} - Straßenverzeichnis`
    : "Nicht gefunden",
}));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Straßen", icon: "i-lucide-signpost", to: "/streets" },
  { label: streetItem.value?.name ?? `Straße ${streetId}` },
]);
</script>

<template>
  <StreetSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div v-else class="flex min-h-full flex-col gap-4">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <Card>
      <template #title>
        <div class="flex flex-row justify-between">
          <h1 class="text-3xl font-bold text-highlighted">{{ streetItem?.name }}</h1>
          <TaskBar :id="streetId" entity_type="streets" />
        </div>
      </template>
      <template #content>
        <div class="flex flex-col gap-2">
          <div v-show="streetItem?.description">
            <div class="flex flex-col gap-2">
              <div class="text-lg font-bold">Beschreibung</div>
              <div>{{ streetItem?.description }}</div>
            </div>
          </div>
          <div v-show="altNames">
            <div class="flex flex-col gap-2">
              <h2 class="text-lg font-bold">Andere Namen</h2>
              <ul class="list-disc list-inside">
                <li v-for="(altName, index) in altNames" :key="index">
                  {{ altName }}
                </li>
              </ul>
            </div>
          </div>
          <Divider />
          <div v-show="relatedBuildings.length > 0" class="flex flex-col gap-2">
            <h2 class="text-lg font-bold text-highlighted">Zugeordnete Gebäude</h2>
            <DataTable
              :value="relatedBuildings"
              paginator
              :rows="10"
              stripedRows
              :loading="!relatedBuildings"
            >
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
              <Column field="id" header="ID" :sortable="true" />
            </DataTable>
          </div>
        </div>
      </template>
      <template #footer>
        <Panel header="Notizen" toggleable v-show="streetItem?.generalNotes">
          <template #header>
            <p class="text-sm font-bold text-highlighted">Notizen</p>
          </template>
          <p class="text-sm text-highlighted">{{ streetItem?.generalNotes }}</p>
        </Panel>
      </template>
    </Card>
    <UIContentMetadata
      :created-date="streetItem?.createdDate"
      :created-by="streetItem?.createdBy"
      :last-modified-date="streetItem?.lastModifiedDate"
      :last-modified-by="streetItem?.lastModifiedBy"
    />
  </div>
</template>
