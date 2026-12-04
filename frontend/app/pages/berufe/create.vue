<script setup lang="ts">
import JobForm from "~/components/forms/JobForm.vue";

definePageMeta({
  middleware: 'auth',
});

useHead(() => ({
  title: 'Neuen Beruf erstellen'
}));
</script>

<template>
  <JobForm header="Neuen Beruf erstellen" action="create" />
</template>
