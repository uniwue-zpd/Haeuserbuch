<script setup lang="ts">
import TaskBar from "~/components/UI/page_actions/TaskBar.vue";
import UniversalSkeleton from "~/components/UI/skeletons/UniversalSkeleton.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type {BreadcrumbItem} from "@nuxt/ui";

const route = useRoute();
const weaponId = Number(route.params.id);
const weaponApi = useWeapons();
const personApi = usePersons();

const {
  data: weaponItem,
  pending: isLoading,
  error: hasError,
} = await useAsyncData(`weapon-${weaponId}-details`, () => weaponApi.fetchById(weaponId));

const { data: persons } = await useAsyncData(
  `weapon-${weaponId}-persons`,
  () => personApi.filterPersons({ "weapon-id": weaponId }),
  { default: () => [] },
);

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Bewaffnungen", icon: "i-lucide-shield", to: "/bewaffnungen" },
  { label: weaponItem.value?.name ?? `Bewaffnung ${weaponId}` },
]);

useHead(() => ({
  title: weaponItem.value
    ? `${weaponItem.value.name} - Bewaffnungen`
    : "Nicht gefunden",
}));
</script>

<template>
  <UniversalSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div v-else-if="weaponItem" class="weapon-page flex min-h-full flex-col gap-8">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <header class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <h1 class="text-4xl font-bold leading-none tracking-tighter text-highlighted sm:text-6xl">
        {{ weaponItem.name || `Bewaffnung ${weaponId}` }}
      </h1>
      <TaskBar :id="weaponId" entity_type="weapons" />
    </header>

    <div class="grid grid-cols-1 gap-4 lg:grid-cols-12 lg:items-start">
      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-7">
        <h2 class="text-xl font-semibold leading-tight text-highlighted">Angaben zur Bewaffnung</h2>
        <div class="flex flex-col">
          <div class="content-table-row">
            <p class="content-table-label">Bezeichnung</p>
            <p class="font-semibold">{{ weaponItem.name ?? "–" }}</p>
          </div>
          <div v-if="weaponItem.altNames?.length" class="content-table-row">
            <p class="content-table-label">Alternative Bezeichnungen</p>
            <div class="flex flex-wrap gap-1.5">
              <UBadge
                v-for="altName in weaponItem.altNames"
                :key="altName"
                :label="altName"
                color="neutral"
                variant="soft"
              />
            </div>
          </div>
          <div v-if="weaponItem.description" class="content-table-row">
            <p class="content-table-label">Beschreibung</p>
            <p class="whitespace-pre-wrap text-justify">{{ weaponItem.description }}</p>
          </div>
          <div v-if="weaponItem.generalNotes" class="content-table-row">
            <p class="content-table-label">Anmerkungen</p>
            <p class="whitespace-pre-wrap text-justify">{{ weaponItem.generalNotes }}</p>
          </div>
          <div v-if="weaponItem.internalNotes" class="content-table-row">
            <p class="content-table-label">Notizen</p>
            <p class="whitespace-pre-wrap text-justify">{{ weaponItem.internalNotes }}</p>
          </div>
        </div>
      </section>

      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-5">
        <div class="flex items-start justify-between gap-3">
          <h2 class="text-xl font-semibold leading-tight text-highlighted">Personen mit dieser Bewaffnung</h2>
          <UBadge :label="String(persons.length)" color="neutral" variant="outline" />
        </div>
        <UIEntityList
          v-if="persons.length"
          title="Bewaffnung von"
          type="persons"
          :entries="persons"
        />
        <p v-else class="italic text-muted">Keine Personen mit dieser Bewaffnung erfasst</p>
        <UButton
          to="/register?type=bewaffnungen"
          color="neutral"
          variant="outline"
          icon="i-lucide-list"
          label="Zum Register der Bewaffnungen"
          class="self-start"
        />
      </section>
    </div>
    <UIContentMetadata
      :created-date="weaponItem.createdDate"
      :created-by="weaponItem.createdBy"
      :last-modified-date="weaponItem.lastModifiedDate"
      :last-modified-by="weaponItem.lastModifiedBy"
    />
  </div>
</template>
