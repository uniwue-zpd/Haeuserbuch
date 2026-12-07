<script setup lang="ts">
import WeaponForm from "~/components/forms/WeaponForm.vue";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neue Bewaffnung erstellen'
}));
</script>

<template>
  <WeaponForm header="Neue Bewaffnung erstellen" action="create" />
</template>
