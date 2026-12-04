<script setup lang="ts">
const props = withDefaults(defineProps<{
  citizenship: CitizenshipPreviewDTO;
  dateLabel?: string;
}>(), { dateLabel: "Datum" });

const title = computed(() => props.citizenship.signature || `Eintrag ${props.citizenship.id}`);
</script>

<template>
  <NuxtLink
    :to="`/buergermatrikel/${props.citizenship.id}`"
    :aria-label="`Bürgermatrikel ${title} öffnen`"
    class="group flex w-fit min-w-64 max-w-md items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs transition-[border-color,background-color,box-shadow] hover:border-accented hover:bg-muted hover:shadow-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
  >
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-scroll-text" class="size-4" />
    </span>
    <span class="flex min-w-0 flex-1 flex-col gap-0.5">
      <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Bürgermatrikel</span>
      <span class="truncate text-sm font-semibold" :title="title">{{ title }}</span>
      <span v-if="props.citizenship.yearNaturalization" class="text-xs text-muted">
        <template v-if="props.citizenship.yearNaturalization">
          {{ props.dateLabel }} <span class="font-medium text-toned">{{ props.citizenship.yearNaturalization }}</span>
        </template>
      </span>
    </span>
    <UIcon name="i-lucide-arrow-up-right" class="size-4 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted" aria-hidden="true" />
  </NuxtLink>
</template>
