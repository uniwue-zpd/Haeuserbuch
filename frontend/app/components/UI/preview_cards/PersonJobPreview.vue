<script setup lang="ts">
/** Job of a person: the linked job category with the transmitted designation, or only the designation */
const props = defineProps<{
  job: PersonJob;
}>();
</script>

<template>
  <NuxtLink
    v-if="props.job.jobCategory"
    :to="`/berufe/${props.job.jobCategory.id}`"
    :aria-label="`Beruf ${props.job.jobCategory.name ?? ''} öffnen`"
    class="group flex w-fit min-w-64 max-w-md items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs transition-[border-color,background-color,box-shadow] hover:border-accented hover:bg-muted hover:shadow-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
  >
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-briefcase" class="size-4" />
    </span>
    <span class="flex min-w-0 flex-1 flex-col gap-0.5">
      <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Berufskategorie</span>
      <span class="truncate text-sm font-semibold">{{ props.job.jobCategory.name }}</span>
      <span v-if="props.job.originalText" class="text-xs text-muted">
        Überliefert: <span class="font-medium italic text-toned">„{{ props.job.originalText }}“</span>
      </span>
    </span>
    <UIcon name="i-lucide-arrow-up-right" class="size-4 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted" aria-hidden="true" />
  </NuxtLink>
  <div v-else-if="props.job.originalText" class="flex w-fit min-w-64 max-w-md items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-briefcase" class="size-4" />
    </span>
    <span class="flex min-w-0 flex-1 flex-col gap-0.5">
      <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überlieferte Bezeichnung</span>
      <span class="truncate text-sm font-semibold italic">„{{ props.job.originalText }}“</span>
    </span>
  </div>
</template>
