<script setup lang="ts">
import SourceForm from "~/components/forms/SourceForm.vue";

const breadCrumbItems = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Quellen', icon: 'i-lucide-book-open', to: '/quellen' },
  { label: 'Neue Quelle' },
];

definePageMeta({
  middleware: 'auth',
});

useHead({
  title: 'Neue Quelle hinzufügen - Häuserbuch',
});
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <SourceForm header="Neue Quelle hinzufügen" action="create"/>
  </div>
</template>
