<script setup lang="ts">
/** Origin of a person: transmitted designation, possible place(s) of origin and localizability in one card */
const props = defineProps<{
  origin: PersonOrigin;
}>();
</script>

<template>
  <div class="flex w-fit min-w-64 max-w-xl items-start gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
    <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
      <UIcon name="i-lucide-map-pin" class="size-4" />
    </span>
    <dl class="flex min-w-0 flex-1 flex-col gap-2">
      <div v-if="props.origin.originalText" class="flex flex-col gap-0.5">
        <dt class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überliefert</dt>
        <dd class="text-sm font-medium italic">„{{ props.origin.originalText }}“</dd>
      </div>
      <div v-if="props.origin.places.length > 0" class="flex flex-col gap-0.5">
        <dt class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Möglicherweise</dt>
        <dd class="flex flex-wrap gap-x-3 gap-y-1">
          <NuxtLink
            v-for="place in props.origin.places"
            :key="place.id ?? place.realName ?? ''"
            :to="`/orte/${place.id}`"
            :aria-label="`Ort ${place.realName ?? ''} öffnen`"
            class="group inline-flex items-center gap-1 text-sm font-semibold text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
          >
            {{ place.realName }}
            <UIcon
              name="i-lucide-arrow-up-right"
              class="size-3.5 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted"
              aria-hidden="true"
            />
          </NuxtLink>
        </dd>
      </div>
      <div v-if="props.origin.certainty" class="flex flex-col gap-0.5">
        <dt class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Lokalisierbarkeit</dt>
        <dd>
          <span
            :class="`inline-flex items-center rounded-full px-2 py-0.5 text-[0.6875rem] font-semibold uppercase leading-4 tracking-wide text-gray-900 ring-1 ring-inset ring-black/10 ${ORIGIN_CERTAINTY[props.origin.certainty]?.color}`"
          >
            {{ ORIGIN_CERTAINTY[props.origin.certainty]?.label }}
          </span>
        </dd>
      </div>
    </dl>
  </div>
</template>
