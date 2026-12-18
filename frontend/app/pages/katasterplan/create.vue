<script setup lang="ts">

import BuildingForm from "~/components/forms/BuildingForm.vue";

const breadCrumbItems = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Katasterplan', icon: 'i-lucide-building', to: '/katasterplan' },
  { label: 'Neues Gebäude' },
];

definePageMeta({
  middleware: 'auth',
});
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <BuildingForm action="create" header="Neues Gebäude-Objekt erstellen"/>
  </div>
</template>
