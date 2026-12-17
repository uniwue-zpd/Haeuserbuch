<script setup lang="ts">
import JobForm from "~/components/forms/JobForm.vue";

const breadCrumbItems = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Berufe', icon: 'i-lucide-briefcase', to: '/berufe' },
  { label: 'Neuer Beruf' },
];

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neuen Beruf erstellen'
}));
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <JobForm header="Neuen Beruf erstellen" action="create" />
  </div>
</template>
