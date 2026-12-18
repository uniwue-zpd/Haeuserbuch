<script setup lang="ts">
import CitizenshipSkeleton from "~/components/UI/skeletons/CitizenshipSkeleton.vue";
import TaskBar from "~/components/UI/page_actions/TaskBar.vue";
import PersonCard from "~/components/UI/preview_cards/PersonCard.vue";
import SourcePreview from "~/components/UI/preview_cards/SourcePreview.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type {BreadcrumbItem} from "@nuxt/ui";

const citizenshipApi = useCitizenships();

const route = useRoute();
const citizenship_id = Number(route.params.id);

const {
  data: citizenshipItem,
  pending: isLoading,
  error: hasError,
} = await useAsyncData(`citizenship-${citizenship_id}-details`, () =>
  citizenshipApi.fetchById(citizenship_id),
);

// The entry only references persons as previews; their full data is loaded via the persons endpoint.
const personApi = usePersons();
const loadPersons = (people: PersonPreviewDTO[] = []) =>
  Promise.all(
    people
      .map((person) => person.id)
      .filter((id): id is number => id != null)
      .map((id) => personApi.getPerson(id)),
  );

const { data: naturalizedPerson } = await useAsyncData(`citizenship-${citizenship_id}-naturalized-person`, () => {
  const id = citizenshipItem.value?.person?.id;
  return id != null ? personApi.getPerson(id) : Promise.resolve(null);
});
const { data: guarantors } = await useAsyncData(`citizenship-${citizenship_id}-guarantors`, () =>
  loadPersons(citizenshipItem.value?.guarantors),
);
const { data: mentionedPersons } = await useAsyncData(`citizenship-${citizenship_id}-mentioned-persons`, () =>
  loadPersons(citizenshipItem.value?.mentionedPersons),
);

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Bürgermatrikel", icon: "i-lucide-id-card", to: "/buergermatrikel" },
  { label: citizenshipItem.value?.signature ?? `Eintrag ${citizenship_id}` },
]);

useHead(() => ({
  title: citizenshipItem.value
    ? `${citizenshipItem.value.signature} - Bürgermatrikel`
    : "Nicht gefunden",
}));
</script>

<template>
  <CitizenshipSkeleton v-if="isLoading" />
  <FetchError v-else-if="hasError" :error="hasError" />
  <div
    v-else-if="citizenshipItem"
    class="citizenship-page flex min-h-full flex-col gap-8"
  >
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <header class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
      <div>
        <h1 class="text-4xl font-bold leading-none tracking-tighter text-highlighted sm:text-6xl">
          {{ citizenshipItem.signature || `Eintrag ${citizenship_id}` }}
        </h1>
      </div>
      <TaskBar :id="citizenship_id" entity_type="citizenships" />
    </header>

    <div class="grid grid-cols-1 gap-4 lg:auto-rows-auto lg:grid-cols-12 lg:items-start">
      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-7">
        <h2 class="text-xl font-semibold leading-tight text-highlighted">Angaben zum Eintrag</h2>
        <div class="flex flex-col">
          <div v-if="citizenshipItem.signature" class="content-table-row">
            <p class="content-table-label">Signatur</p>
            <p class="font-semibold">{{ citizenshipItem.signature }}</p>
          </div>
          <div v-if="citizenshipItem.refNumber" class="content-table-row">
            <p class="content-table-label">Referenz Meyer-Erlach</p>
            <p class="font-semibold">{{ citizenshipItem.refNumber }}</p>
          </div>
          <div v-if="citizenshipItem.dateNaturalization" class="content-table-row">
            <p class="content-table-label">Datum der Einbürgerung</p>
            <p class="font-semibold">{{ citizenshipItem.dateNaturalization }}</p>
          </div>
          <div v-if="citizenshipItem.dateMisc" class="content-table-row">
            <p class="content-table-label">Andere Datumsangaben</p>
            <p class="font-semibold">{{ citizenshipItem.dateMisc }}</p>
          </div>
          <div v-if="naturalizedPerson" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Eingebürgerte Person</p>
            <PersonCard :person="naturalizedPerson" :hidden-fields="['isCitizen']" />
          </div>
          <div v-if="guarantors?.length" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Bürgen</p>
            <div class="flex flex-col gap-2">
              <PersonCard v-for="person in guarantors" :key="person.id" :person="person" />
            </div>
          </div>
          <div v-if="mentionedPersons?.length" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Weitere erwähnte Personen</p>
            <div class="flex flex-col gap-2">
              <PersonCard v-for="person in mentionedPersons" :key="person.id" :person="person" />
            </div>
          </div>
        </div>
      </section>

      <section class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-5">
        <h2 class="text-xl font-semibold leading-tight text-highlighted">Quellen</h2>
        <div class="flex flex-col gap-3">
          <div v-if="citizenshipItem.primarySource" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Quellen</p>
            <SourcePreview :source="citizenshipItem.primarySource" />
          </div>
          <div v-if="citizenshipItem.secondarySource" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Literatur</p>
            <SourcePreview :source="citizenshipItem.secondarySource" />
          </div>
        </div>
      </section>

      <section
        v-if="citizenshipItem.entryText || citizenshipItem.addendum"
        class="flex min-w-0 flex-col gap-5 rounded-md border border-default bg-default p-5 shadow-md lg:col-span-12"
      >
        <h2 class="text-xl font-semibold leading-tight text-highlighted">Text des Eintrags</h2>
        <div class="flex flex-col">
          <div v-if="citizenshipItem.entryText" class="border-t border-muted py-3 first:border-t-0 first:pt-0">
            <p class="whitespace-pre-wrap text-justify leading-7 text-highlighted">{{ citizenshipItem.entryText }}</p>
          </div>
          <div v-if="citizenshipItem.addendum" class="content-table-row !grid-cols-1 !gap-2 sm:!grid-cols-1">
            <p class="content-table-label">Nachtrag</p>
            <p class="whitespace-pre-wrap text-justify leading-7 text-highlighted">{{ citizenshipItem.addendum }}</p>
          </div>
        </div>
      </section>
    </div>
    <UIContentMetadata
      :created-date="citizenshipItem.createdDate"
      :created-by="citizenshipItem.createdBy"
      :last-modified-date="citizenshipItem.lastModifiedDate"
      :last-modified-by="citizenshipItem.lastModifiedBy"
    />
  </div>
</template>
