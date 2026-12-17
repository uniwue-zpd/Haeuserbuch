<script setup lang="ts">
import type { BreadcrumbItem } from "@nuxt/ui";

useHead(() => ({
  title: "Beschreibung der Bürgermatrikel",
}));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Bürgermatrikel", icon: "i-lucide-id-card", to: "/buergermatrikel" },
  { label: "Beschreibung" }
]);
</script>

<template>
  <div class="mx-auto w-full max-w-7xl">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <CitizenshipsDescriptionContent />
  </div>
</template>
