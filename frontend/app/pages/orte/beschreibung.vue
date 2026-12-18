<script setup lang="ts">
import type { BreadcrumbItem } from "@nuxt/ui";

useHead(() => ({
  title: "Verzeichnis der Orte im Detail"
}));

const breadCrumbItems: BreadcrumbItem[] = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Orte", icon: "i-lucide-map", to: "/orte" },
  { label: "Beschreibung" },
];
</script>

<template>
  <div class="mx-auto w-full max-w-7xl">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <PlacesDescriptionContent/>
  </div>
</template>
