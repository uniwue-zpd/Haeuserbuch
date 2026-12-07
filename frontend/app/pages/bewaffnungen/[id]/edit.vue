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
</script>

<template>
  <WeaponForm header="Bewaffnung bearbeiten" action="edit" :weapon="weaponItem ?? undefined" />
</template>
