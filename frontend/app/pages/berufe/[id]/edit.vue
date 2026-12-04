<script setup lang="ts">
import JobForm from "~/components/forms/JobForm.vue";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Beruf bearbeiten'
}));

const route = useRoute();
const job_id = Number(route.params.id);
const jobApi = useJobs();

const { data: jobItem } = await useAsyncData(`job-${job_id}-details`, () => jobApi.fetchById(job_id));
</script>

<template>
  <JobForm header="Beruf bearbeiten" action="edit" :job="jobItem ?? undefined" />
</template>
