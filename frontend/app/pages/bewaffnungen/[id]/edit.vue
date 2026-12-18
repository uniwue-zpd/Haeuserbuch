<script setup lang="ts">
import WeaponForm from "~/components/forms/WeaponForm.vue";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Bewaffnung bearbeiten'
}));

const route = useRoute();
const weapon_id = Number(route.params.id);
const weaponApi = useWeapons();

const { data: weaponItem } = await useAsyncData(`weapon-${weapon_id}-details`, () => weaponApi.fetchById(weapon_id));

const breadCrumbItems = computed(() => [
  { label: 'Startseite', icon: 'i-lucide-house', to: '/' },
  { label: 'Bewaffnungen', icon: 'i-lucide-shield', to: '/bewaffnungen' },
  { label: weaponItem.value?.name ?? `Bewaffnung ${weapon_id}`, to: `/bewaffnungen/${weapon_id}` },
  { label: 'Bearbeitungsmodus' }
]);
</script>

<template>
  <div class="flex flex-col gap-6">
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <WeaponForm header="Bewaffnung bearbeiten" action="edit" :weapon="weaponItem ?? undefined" />
  </div>
</template>
