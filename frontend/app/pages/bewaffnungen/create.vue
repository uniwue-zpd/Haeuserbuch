<script setup lang="ts">
import WeaponForm from "~/components/forms/WeaponForm.vue";
import type {BreadcrumbItem} from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neue Bewaffnung erstellen'
}));

const breadCrumbItems: BreadcrumbItem[] = [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Bewaffnungen', icon: 'i-lucide-shield', to: '/bewaffnungen' },
  { label: 'Neue Bewaffnung' },
];
</script>

<template>
  <UBreadcrumb
    :items="breadCrumbItems"
    :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
  />
  <WeaponForm header="Neue Bewaffnung erstellen" action="create" />
</template>
