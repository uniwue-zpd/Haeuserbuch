<script setup lang="ts">
import type { BreadcrumbItem } from "@nuxt/ui";

useHead(() => ({
  title: "Beschreibung der Uraufnahme",
}));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Katasterplan", icon: "i-lucide-building", to: "/katasterplan" },
  { label: "Beschreibung" }
]);
</script>

<template>
  <div class="mx-auto w-full max-w-7xl">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <BuildingsDescriptionContent/>
  </div>
</template>
