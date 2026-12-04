<script setup lang="ts">
const props = defineProps<{
  building: BuildingDTO;
}>();

const title = computed(() => props.building.districtPropertyNumber ?? `Gebäude ${props.building.id}`);
</script>

<template>
  <NuxtLink
    :to="`/katasterplan/${props.building.id}`"
    :aria-label="`Gebäude ${title} öffnen`"
    class="group flex w-fit min-w-64 max-w-md items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs transition-[border-color,background-color,box-shadow] hover:border-accented hover:bg-muted hover:shadow-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
  >
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-house" class="size-4" />
    </span>
    <span class="flex min-w-0 flex-1 flex-col gap-0.5">
      <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Gebäude</span>
      <span class="truncate text-sm font-semibold">{{ title }}</span>
    </span>
    <UIcon name="i-lucide-arrow-up-right" class="size-4 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted" aria-hidden="true" />
  </NuxtLink>
</template>
