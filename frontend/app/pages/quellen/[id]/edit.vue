<script setup lang="ts">
import SourceForm from "~/components/forms/SourceForm.vue";

definePageMeta({
  middleware: 'auth',
});

const route = useRoute();
const sourceId = Number(route.params.id);
const sourceApi = useSources();

const { data: source_item } = await useAsyncData(`source-${sourceId}-details`, () => sourceApi.getSource(sourceId));

useHead(() => ({
  title: `Quelle bearbeiten`
}));

const breadCrumbItems = computed(() => [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Quellen', icon: 'i-lucide-book-open', to: '/quellen' },
  { label: source_item.value?.title ?? `Quelle ${sourceId}`, to: `/quellen/${sourceId}` },
  { label: 'Bearbeitungsmodus' }
]);
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <SourceForm header="Quelle bearbeiten" action="edit" :source="source_item ?? undefined"/>
  </div>
</template>
