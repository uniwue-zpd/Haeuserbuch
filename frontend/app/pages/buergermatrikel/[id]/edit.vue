<script setup lang="ts">
import CitizenshipForm from "~/components/forms/CitizenshipForm.vue";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Bürgermatrikel bearbeiten'
}));

const route = useRoute();
const citizenship_id = Number(route.params.id);
const citizenshipApi = useCitizenships();

const { data: citizenshipItem, status } = await useAsyncData(`citizenship-${citizenship_id}-details`, () => citizenshipApi.fetchById(citizenship_id));

const breadCrumbItems = computed(() => [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Bürgermatrikel', icon: 'i-lucide-id-card', to: '/buergermatrikel' },
  { label: citizenshipItem?.value?.signature ?? `Bürgermatrikel ${citizenshipItem?.value?.id}`, to: `/buergermatrikel/${citizenship_id}` },
  { label: 'Bearbeitungsmodus' }
]);
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <CitizenshipForm header="Bürgermatrikel bearbeiten" action="edit" :citizenship="citizenshipItem ?? undefined"/>
  </div>
</template>
