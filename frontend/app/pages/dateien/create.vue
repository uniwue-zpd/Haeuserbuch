<script setup lang="ts">
import FileBatchUpload from "~/components/files/FileBatchUpload.vue";
import FileForm from "~/components/forms/FileForm.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Dateien hochladen'
}));

const uploadTabs = [
  { label: "Mehrere Dateien", slot: "batch" as const, icon: "i-lucide-files" },
  { label: "Einzelne Datei mit Metadaten", slot: "single" as const, icon: "i-lucide-file-plus" },
];

const onUploaded = () => navigateTo("/dateien");

const breadCrumbItems: BreadcrumbItem[] = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Dateien", icon: "i-lucide-folder", to: "/dateien" },
  { label: "Dateien hochladen" }
];
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <h1 class="text-3xl font-bold montserrat-headline">Dateien hochladen</h1>
    <UTabs :items="uploadTabs" variant="link" class="w-full">
      <template #batch>
        <FileBatchUpload @uploaded="onUploaded" />
      </template>
      <template #single>
        <div class="pt-4">
          <FileForm @saved="onUploaded" />
        </div>
      </template>
    </UTabs>
  </div>
</template>
