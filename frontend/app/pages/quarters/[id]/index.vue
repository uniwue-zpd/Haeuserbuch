<script setup lang="ts">
import QuarterSkeleton from "~/components/UI/skeletons/QuarterSkeleton.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

const route = useRoute();
const quarterApi = useQuarters();
const buildingApi = useBuildings();

const quarterId = Number(route.params.id);

const {
  data: quarterItem,
  pending: quarterPending,
  error: hasError,
} = useAsyncData(
  `quarter-${quarterId}-details`,
  () => quarterApi.getQuarter(quarterId),
);

const { data: relatedBuildings, pending: buildingsPending } = useAsyncData(
  `quarter-${quarterId}-buildings`,
  () => buildingApi.filterBuildings({ "quarter-id": quarterId }),
  { default: () => [] },
);

const isLoading = computed(
  () => quarterPending.value || buildingsPending.value,
);

useHead(() => ({
  title: quarterItem.value
    ? `${quarterItem.value.name} - Verzeichnis der Viertel`
    : "Nicht gefunden",
}));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Viertel", icon: "i-lucide-layout-grid", to: "/quarters" },
  { label: quarterItem.value?.name ?? `Viertel ${quarterId}` },
]);
</script>

<template>
  <QuarterSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div v-else class="flex min-h-full flex-col gap-4">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <Card>
      <template #title>
        <h1 class="text-3xl font-bold text-highlighted">{{ quarterItem?.name }}</h1>
      </template>
      <template #content>
        <div class="flex flex-col gap-2">
          <div v-show="quarterItem?.description">
            <div class="text-xs font-bold">Beschreibung</div>
            <div>{{ quarterItem?.description }}</div>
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
        <Panel header="Notizen" toggleable v-show="quarterItem?.generalNotes">
          <template #header>
            <p class="text-sm font-bold text-highlighted">Notizen</p>
          </template>
          <p class="text-sm text-highlighted">{{ quarterItem?.generalNotes }}</p>
        </Panel>
      </template>
    </Card>
    <UIContentMetadata
      :created-date="quarterItem?.createdDate"
      :created-by="quarterItem?.createdBy"
      :last-modified-date="quarterItem?.lastModifiedDate"
      :last-modified-by="quarterItem?.lastModifiedBy"
    />
  </div>
</template>
