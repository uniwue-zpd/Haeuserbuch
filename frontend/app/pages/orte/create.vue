<script setup lang="ts">
import PlaceForm from "~/components/forms/PlaceForm.vue";
import type {BreadcrumbItem} from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Ort erstellen'
}));

const breadCrumbItems: BreadcrumbItem[] = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Orte", icon: "i-lucide-map", to: "/orte" },
  { label: "Neuer Ort" }
];
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <PlaceForm header="Neuen Ort erstellen" action="create"/>
  </div>
</template>
