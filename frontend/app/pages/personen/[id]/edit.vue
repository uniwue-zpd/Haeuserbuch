<script setup lang="ts">
import PersonForm from "~/components/forms/PersonForm.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Person bearbeiten',
}));

const route = useRoute();
const person_id = Number(route.params.id);
const personApi = usePersons();

const { data: personItem, status } = await useAsyncData(`person-${person_id}-details`, () => personApi.getPerson(person_id));

const breadcrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Personen', icon: 'i-lucide-users', to: '/personen' },
  { label: personItem.value?.fullName ?? `Person ${ person_id }`, to: `/personen/${ person_id }` },
  { label: 'Bearbeitungsmodus' },
]);
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
        :items="breadcrumbItems"
        :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <PersonForm
        header="Person-Objekt bearbeiten"
        action="edit"
        :person="personItem ?? undefined"
    />
  </div>
</template>
