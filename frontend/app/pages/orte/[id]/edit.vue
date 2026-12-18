<script setup lang="ts">
import PlaceForm from "~/components/forms/PlaceForm.vue";
import FetchError from "~/components/UI/FetchError.vue";
import type { BreadcrumbItem } from "@nuxt/ui";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Ort bearbeiten'
}));

const route = useRoute();
const placeId = Number(route.params.id);
const placeApi = usePlaces();
const { data: placeItem, error: hasError } = useAsyncData(`place-${placeId}-details`, () => placeApi.fetchById(placeId));

const breadCrumbItems = computed<BreadcrumbItem[]>(() => [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Orte", icon: "i-lucide-map", to: "/orte" },
  { label: (placeItem.value?.properties as PlaceProperties | null)?.realName ?? `Ort ${ placeId }` }
]);
</script>

<template>
  <FetchError v-if="hasError" :error="hasError"/>
  <PlaceForm
      v-else
      header="Ort bearbeiten"
      action="edit"
      :place="placeItem ?? undefined"
  />
</template>
