<script setup lang="ts">
import FileList from "~/components/files/FileList.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Dateimanagement'
}));

const breadCrumbItems: BreadcrumbItem[] = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Dateien", icon: "i-lucide-folder" },
];
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <div class="flex flex-col items-start justify-between gap-3 md:flex-row md:items-center">
      <h1 class="text-3xl font-bold montserrat-headline">Dateimanagement</h1>
      <UButton
        to="/dateien/create"
        icon="i-lucide-upload"
        color="neutral"
        variant="outline"
        label="Dateien hochladen"
        class="cursor-pointer"
      />
    </div>
    <FileList />
  </div>
</template>
