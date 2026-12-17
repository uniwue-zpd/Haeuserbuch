<script setup lang="ts">
import JobForm from "~/components/forms/JobForm.vue";

/**
definePageMeta({
  middleware: 'auth',
});
*/

useHead(() => ({
  title: 'Beruf bearbeiten'
}));

const route = useRoute();
const job_id = Number(route.params.id);
const jobApi = useJobs();

const { data: jobItem } = await useAsyncData(`job-${job_id}-details`, () => jobApi.fetchById(job_id));

const label = computed(() => `${jobItem.value?.name || jobItem.value?.altNames?.[0] || 'Beruf'} (Bearbeitungsmodus)`);

const breadCrumbItems = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Berufe', icon: 'i-lucide-briefcase', to: '/berufe' },
  { label: jobItem.value?.name ?? `Beruf ${ jobItem.value?.id }`, to: `/berufe/${ jobItem.value?.id }` },
  { label: 'Bearbeitungsmodus' },
];
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <JobForm header="Beruf bearbeiten" action="edit" :job="jobItem ?? undefined" />
  </div>
</template>
