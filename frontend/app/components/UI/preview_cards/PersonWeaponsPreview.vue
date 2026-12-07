<script setup lang="ts">
/** Weapons of a person: one card per weapon, linked to the weapon page if a weapon category is assigned */
const props = defineProps<{
  weapons: WeaponryDTO[];
}>();
</script>

<template>
  <ul class="grid w-full max-w-4xl grid-cols-[repeat(auto-fill,minmax(15rem,1fr))] gap-2">
    <template v-for="(weaponItem, weaponIndex) in props.weapons" :key="weaponItem.id ?? `weapon-${weaponIndex}`">
      <li v-if="weaponItem.weapon" class="min-w-0">
        <NuxtLink
          :to="`/bewaffnungen/${weaponItem.weapon.id}`"
          :aria-label="`Bewaffnung ${weaponItem.weapon.name ?? ''} öffnen`"
          class="group flex h-full min-w-0 items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs transition-[border-color,background-color,box-shadow] hover:border-accented hover:bg-muted hover:shadow-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary"
        >
          <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
            <UIcon name="i-lucide-shield" class="size-4" />
          </span>
          <span class="flex min-w-0 flex-1 flex-col gap-0.5">
            <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Bewaffnung</span>
            <span class="truncate text-sm font-semibold" :title="weaponItem.weapon.name ?? undefined">{{ weaponItem.weapon.name }}</span>
            <span v-if="weaponItem.originalText" class="text-xs text-muted">
              Überliefert: <span class="font-medium italic text-toned">„{{ weaponItem.originalText }}“</span>
            </span>
          </span>
          <UIcon name="i-lucide-arrow-up-right" class="size-4 shrink-0 text-dimmed transition-transform group-hover:-translate-y-px group-hover:translate-x-px group-hover:text-highlighted" aria-hidden="true" />
        </NuxtLink>
      </li>
      <li v-else-if="weaponItem.originalText" class="flex min-w-0 items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
        <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
          <UIcon name="i-lucide-shield" class="size-4" />
        </span>
        <span class="flex min-w-0 flex-1 flex-col gap-0.5">
          <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überlieferte Bezeichnung</span>
          <span class="truncate text-sm font-semibold italic">„{{ weaponItem.originalText }}“</span>
        </span>
      </li>
    </template>
  </ul>
</template>
