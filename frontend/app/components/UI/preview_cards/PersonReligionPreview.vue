<script setup lang="ts">
/** Religion of a person: the normalized category with the transmitted designation (no religion pages yet, so no link) */
const props = defineProps<{
  religion: PersonReligion;
}>();
</script>

<template>
  <div class="flex w-fit min-w-64 max-w-md items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-book-open" class="size-4" />
    </span>
    <span class="flex min-w-0 flex-1 flex-col gap-0.5">
      <template v-if="props.religion.religionCategory">
        <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Religion</span>
        <span class="truncate text-sm font-semibold">{{ props.religion.religionCategory.name }}</span>
        <span v-if="props.religion.originalText" class="text-xs text-muted">
          Überliefert: <span class="font-medium italic text-toned">„{{ props.religion.originalText }}“</span>
        </span>
      </template>
      <template v-else>
        <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überlieferte Bezeichnung</span>
        <span class="truncate text-sm font-semibold italic">„{{ props.religion.originalText }}“</span>
      </template>
    </span>
  </div>
</template>
