<script setup lang="ts">
import TaskBar from "~/components/UI/page_actions/TaskBar.vue";
import UniversalSkeleton from "~/components/UI/skeletons/UniversalSkeleton.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";
const route = useRoute();
const jobId = Number(route.params.id);
const jobApi = useJobs();
const personApi = usePersons();

const {
  data: jobItem,
  pending: isLoading,
  error: hasError,
} = await useAsyncData(`job-${jobId}-details`, () => jobApi.fetchById(jobId));

const { data: persons } = await useAsyncData(
  `job-${jobId}-persons`,
  () => personApi.filterPersons({ "job-id": jobId }),
  { default: () => [] },
);

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Berufe", icon: "i-lucide-briefcase", to: "/berufe" },
  { label: jobItem.value?.name ?? `Beruf ${jobId}` },
]);

useHead(() => ({
  title: jobItem.value
    ? `${jobItem.value.name} - Berufe`
    : "Nicht gefunden",
}));
</script>

<template>
  <UniversalSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div v-else-if="jobItem" class="job-page flex min-h-full flex-col gap-8">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <header class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <h1 class="text-4xl font-bold leading-none tracking-tighter text-highlighted sm:text-6xl">
        {{ jobItem.name || `Beruf ${jobId}` }}
      </h1>
      <TaskBar :id="jobId" entity_type="jobs" />
    </header>
    <div class="grid grid-cols-1 gap-4 lg:grid-cols-12 lg:items-start">
      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-7">
        <h2 class="text-xl font-semibold leading-tight text-highlighted">Angaben zum Beruf</h2>
        <div class="flex flex-col">
          <div class="content-table-row">
            <p class="content-table-label">Bezeichnung</p>
            <p class="font-semibold">{{ jobItem.name ?? "–" }}</p>
          </div>
          <div v-if="jobItem.altNames?.length" class="content-table-row">
            <p class="content-table-label">Alternative Bezeichnungen</p>
            <div class="flex flex-wrap gap-1.5">
              <UBadge
                v-for="altName in jobItem.altNames"
                :key="altName"
                :label="altName"
                color="neutral"
                variant="soft"
              />
            </div>
          </div>
          <div v-if="jobItem.description" class="content-table-row">
            <p class="content-table-label">Beschreibung</p>
            <p class="whitespace-pre-wrap text-justify">{{ jobItem.description }}</p>
          </div>
          <div v-if="jobItem.generalNotes" class="content-table-row">
            <p class="content-table-label">Anmerkungen</p>
            <p class="whitespace-pre-wrap text-justify">{{ jobItem.generalNotes }}</p>
          </div>
          <div v-if="jobItem.internalNotes" class="content-table-row">
            <p class="content-table-label">Notizen</p>
            <p class="whitespace-pre-wrap text-justify">{{ jobItem.internalNotes }}</p>
          </div>
        </div>
      </section>

      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-5">
        <div class="flex items-start justify-between gap-3">
          <h2 class="text-xl font-semibold leading-tight text-highlighted">Personen mit diesem Beruf</h2>
          <UBadge :label="String(persons.length)" color="neutral" variant="outline" />
        </div>
        <UIEntityList
          v-if="persons.length"
          title="Beruf von"
          type="persons"
          :entries="persons"
        />
        <p v-else class="italic text-muted">Keine Personen mit diesem Beruf erfasst</p>
        <UButton
          to="/register?type=berufe"
          color="neutral"
          variant="outline"
          icon="i-lucide-list"
          label="Zum Register der Berufe"
          class="self-start"
        />
      </section>
    </div>
    <UIContentMetadata
      :created-date="jobItem.createdDate"
      :created-by="jobItem.createdBy"
      :last-modified-date="jobItem.lastModifiedDate"
      :last-modified-by="jobItem.lastModifiedBy"
    />
  </div>
</template>
