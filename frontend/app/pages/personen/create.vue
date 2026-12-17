<script setup lang="ts">
import PersonForm from "~/components/forms/PersonForm.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neue Person erstellen',
}));

const breadcrumbItems: BreadcrumbItem[] = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Personen', icon: 'i-lucide-users', to: '/personen' },
  { label: 'Neue Person' },
];
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb :items="breadcrumbItems" />
    <PersonForm header="Neues Person-Objekt erstellen" action="create"/>
  </div>
</template>
