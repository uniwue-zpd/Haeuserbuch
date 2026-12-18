<script setup lang="ts">
import StreetForm from "~/components/forms/StreetForm.vue";

definePageMeta({
  middleware: 'auth',
});

const route = useRoute();
const streetId = Number(route.params.id);
const streetApi = useStreets();

const { data: streetItem } = await useAsyncData(`street-${streetId}-details`, () => streetApi.getStreet(streetId));

useHead(() => ({
  title: `Straße bearbeiten`
}));

const breadCrumbItems = computed(() => [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Straßen', icon: 'i-lucide-signpost', to: '/streets' },
  { label: streetItem.value?.name ?? `Straße ${streetId}`, to: `/streets/${streetId}` },
  { label: 'Bearbeitungsmodus' }
]);
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <StreetForm
        header="Straße bearbeiten"
        action="edit"
        :street="streetItem ?? undefined"
    />
  </div>
</template>
