<script setup lang="ts">
/** Emigration of a person: transmitted designation and emigration place in one card */
const props = defineProps<{
  emigration: PersonEmigration;
}>();
</script>

<template>
  <div class="flex w-fit min-w-64 max-w-xl items-start gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-signpost" class="size-4" />
    </span>
    <dl class="flex min-w-0 flex-1 flex-col gap-2">
      <div v-if="props.emigration.originalText" class="flex flex-col gap-0.5">
        <dt class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überliefert</dt>
        <dd class="text-sm font-medium italic">„{{ props.emigration.originalText }}“</dd>
      </div>
      <div v-if="props.emigration.place" class="flex flex-col gap-0.5">
        <dt class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Ort</dt>
        <dd>
          <NuxtLink
            :to="`/orte/${props.emigration.place.id}`"
            :aria-label="`Ort ${props.emigration.place.realName ?? ''} öffnen`"
            class="group inline-flex items-center gap-1 text-sm font-semibold text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
          >
            {{ props.emigration.place.realName ?? "Ort" }}
            <UIcon
              name="i-lucide-arrow-up-right"
              class="size-3.5 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted"
              aria-hidden="true"
            />
          </NuxtLink>
        </dd>
      </div>
    </dl>
  </div>
</template>
