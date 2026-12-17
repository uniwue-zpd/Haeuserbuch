<script setup lang="ts">
import type {BreadcrumbItem, TableColumn} from "@nuxt/ui";
import type { Column } from "@tanstack/vue-table";

const weaponApi = useWeapons();
const { loggedIn } = useUserSession();
const UButton = resolveComponent("UButton");
const UTooltip = resolveComponent("UTooltip");

const rows = ref<WeaponDTO[]>([]);
const loading = ref(false);
const page = ref(0);
const rowsPerPage = ref(10);
const rowsPerPageOptions = [5, 10, 25, 50, 100];
const totalRecords = ref(0);
const sorting = ref<{ id: string; desc: boolean }[]>([]);

const filterValues = reactive({
  name: "",
  description: "",
});

const resetFilters = () => {
  Object.assign(filterValues, {
    name: "",
    description: "",
  });
};

const sortableHeader = (label: string) =>
  ({ column }: { column: Column<WeaponDTO, unknown> }) =>
    h(
      UButton,
      {
        color: "neutral",
        variant: "ghost",
        label,
        icon:
          column.getIsSorted() === "asc"
            ? "i-lucide-arrow-up-narrow-wide"
            : column.getIsSorted() === "desc"
              ? "i-lucide-arrow-down-wide-narrow"
              : "i-lucide-arrow-up-down",
        class: "-mx-2.5",
        onClick: () =>
          column.toggleSorting(column.getIsSorted() === "asc"),
      },
    );

const columns: TableColumn<WeaponDTO>[] = [
  {
    id: "actions",
    header: "",
    enableSorting: false,
    meta: { class: { th: "w-12", td: "w-12" } },
    cell: ({ row }) =>
      h(UTooltip, { text: "Einzelansicht öffnen" }, () =>
        h(UButton, {
          to: `/bewaffnungen/${row.original.id}`,
          color: "neutral",
          variant: "outline",
          size: "xs",
          icon: "i-lucide-arrow-up-right",
          "aria-label": `Einzelansicht von Bewaffnung ${row.original.name ?? ""} öffnen`,
        }),
      ),
  },
  {
    accessorKey: "name",
    header: sortableHeader("Bezeichnung"),
  },
  {
    id: "altNames",
    header: "Alternative Bezeichnungen",
    enableSorting: false,
  },
  {
    accessorKey: "description",
    header: sortableHeader("Beschreibung"),
  },
];

const filterParams = computed<FilterWeapon>(() => ({
  name: filterValues.name,
  description: filterValues.description,
}));

const loadData = async () => {
  loading.value = true;
  try {
    const sortField = sorting.value[0]?.id;
    const sort = sorting.value[0]
      ? `${sortField},${sorting.value[0].desc ? "desc" : "asc"}`
      : undefined;
    const res = await weaponApi.fetchPaginated({
      ...filterParams.value,
      page: page.value,
      size: rowsPerPage.value,
      sort,
    });
    rows.value = res.content;
    totalRecords.value = res.totalElements;
  } finally {
    loading.value = false;
  }
};

const debouncedLoadData = debounce(() => {
  loadData();
}, 500);

const onPageChange = (nextPage: number) => {
  page.value = nextPage - 1;
  loadData();
};

const onRowsPerPageChange = () => {
  page.value = 0;
  loadData();
};

watch(
  filterValues,
  () => {
    page.value = 0;
    debouncedLoadData();
  },
  { deep: true },
);

watch(
  sorting,
  () => {
    page.value = 0;
    loadData();
  },
  { deep: true },
);

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Bewaffnungen", icon: "i-lucide-shield" }
]);

onMounted(() => {
  loadData();
});

useHead(() => ({
  title: "Bewaffnungen - Verzeichnis",
}));
</script>

<template>
  <div class="weapon-overview flex min-h-full flex-col gap-8">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <div class="flex flex-col gap-4">
      <header class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div class="flex flex-col gap-2">
          <h1 class="text-4xl font-bold leading-none tracking-tighter text-highlighted sm:text-6xl">Bewaffnungen</h1>
          <p class="text-xl sm:text-2xl">Verzeichnis der normalisierten Bewaffnungskategorien</p>
        </div>
      </header>
      <div class="flex flex-wrap justify-end gap-2">
        <UPopover mode="click" :content="{ align: 'end', side: 'bottom', sideOffset: 8 }">
          <UButton color="neutral" variant="outline" icon="i-lucide-info" label="Hinweise" />
          <template #content>
            <ul class="w-sm max-w-[calc(100vw-2rem)] list-inside list-disc space-y-2 p-4 text-sm">
              <li>
                Beim Klicken auf den Pfeil am Anfang einer Zeile öffnet sich die Seite der jeweiligen
                Bewaffnung mit den Personen, denen sie zugeordnet ist
              </li>
              <li>
                Über die Sortierknöpfe in den Spaltenüberschriften können die Werte alphabetisch sortiert werden
              </li>
              <li>
                Der Filter „Bezeichnung“ durchsucht sowohl die normalisierte als auch die alternativen Bezeichnungen
              </li>
            </ul>
          </template>
        </UPopover>
        <UButton to="/register?type=bewaffnungen" color="neutral" variant="outline" icon="i-lucide-list" label="Register der Bewaffnungen" />
        <UButton v-if="loggedIn" to="/bewaffnungen/create" color="neutral" icon="i-lucide-plus" label="Neue Bewaffnung" />
      </div>

      <div class="grid gap-4 lg:grid-cols-[minmax(16rem,18rem)_minmax(0,1fr)]">
        <aside class="overview-filter-panel h-fit">
          <div class="border-b border-muted p-5">
            <div class="flex items-center justify-between">
              <h2 class="text-xl font-semibold text-highlighted">Filter</h2>
              <UButton color="neutral" variant="ghost" size="sm" icon="i-lucide-rotate-ccw" label="Zurücksetzen" @click="resetFilters" />
            </div>
            <p class="mt-2 text-xs text-muted">
              Die Bezeichnung deckt auch die alternativen Bezeichnungen ab.
            </p>
          </div>
          <details open class="border-b border-default p-4">
            <summary class="cursor-pointer list-none text-base font-semibold">
              <span class="flex items-center justify-between">
                Bezeichnung
                <UIcon name="i-lucide-chevron-down" class="size-4" />
              </span>
            </summary>
            <UInput v-model="filterValues.name" class="mt-3 w-full" placeholder="Suchen..." />
          </details>
          <details open class="border-b border-default p-4">
            <summary class="cursor-pointer list-none text-base font-semibold">
              <span class="flex items-center justify-between">
                Beschreibung
                <UIcon name="i-lucide-chevron-down" class="size-4" />
              </span>
            </summary>
            <UInput v-model="filterValues.description" class="mt-3 w-full" placeholder="Suchen..." />
          </details>
        </aside>
        <section class="overview-table-panel min-w-0 p-5">
          <div class="mb-3 flex flex-wrap items-center justify-between gap-3 border-b border-default pb-3">
            <p class="text-sm text-muted">Einträge insgesamt: {{ totalRecords }}</p>
          </div>
          <UTable
            :data="rows"
            :columns="columns"
            :loading="loading"
            v-model:sorting="sorting"
            :sorting-options="{ manualSorting: true }"
            :ui="{ td: 'text-default' }"
            class="w-full"
          >
            <template #name-cell="{ row }">
              <NuxtLink :to="`/bewaffnungen/${row.original.id}`" class="font-medium">
                {{ row.original.name ?? "–" }}
              </NuxtLink>
            </template>
            <template #altNames-cell="{ row }">
              <div v-if="row.original.altNames?.length" class="flex flex-wrap gap-1">
                <UBadge
                  v-for="altName in row.original.altNames"
                  :key="altName"
                  :label="altName"
                  color="neutral"
                  variant="soft"
                  size="sm"
                />
              </div>
              <span v-else class="text-dimmed" title="keine Angabe">–</span>
            </template>
            <template #description-cell="{ row }">
              <p v-if="row.original.description" class="line-clamp-2 max-w-xl whitespace-normal">
                {{ row.original.description }}
              </p>
              <span v-else class="text-dimmed" title="keine Angabe">–</span>
            </template>
          </UTable>
          <div class="flex flex-col gap-4 border-t border-default pt-4 sm:flex-row sm:items-center sm:justify-between">
            <USelect
              v-model="rowsPerPage"
              :items="rowsPerPageOptions"
              class="w-24"
              @update:model-value="onRowsPerPageChange"
            />
            <UPagination
              :page="page + 1"
              :items-per-page="rowsPerPage"
              :total="totalRecords"
              @update:page="onPageChange"
            />
          </div>
        </section>
      </div>
    </div>
  </div>
</template>
