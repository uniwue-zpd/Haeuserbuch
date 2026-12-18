<script setup lang="ts">
import StreetForm from "~/components/forms/StreetForm.vue";

const breadCrumbItems = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Straßen', icon: 'i-lucide-signpost', to: '/streets' },
  { label: 'Neue Straße' },
];

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neue Straße erstellen',
}));
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <StreetForm header="Neues Straßen-Objekt erstellen" action="create"/>
  </div>
</template>
