<script setup lang="ts">
/** Weapons of a person: one card per weapon with the transmitted designation (no weapon pages yet, so no link) */
const props = defineProps<{
  weapons: WeaponryDTO[];
}>();
</script>

<template>
  <ul class="grid w-full max-w-4xl grid-cols-[repeat(auto-fill,minmax(15rem,1fr))] gap-2">
    <template v-for="(weaponItem, weaponIndex) in props.weapons" :key="weaponItem.id ?? `weapon-${weaponIndex}`">
      <li v-if="weaponItem.weapon || weaponItem.originalText" class="flex min-w-0 items-center gap-3 rounded-lg border border-default bg-default px-3 py-2.5 text-highlighted shadow-xs">
        <span class="grid size-8 shrink-0 place-items-center rounded-md bg-elevated text-muted" aria-hidden="true">
          <UIcon name="i-lucide-shield" class="size-4" />
        </span>
        <span class="flex min-w-0 flex-1 flex-col gap-0.5">
          <template v-if="weaponItem.weapon">
            <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Bewaffnung</span>
            <span class="truncate text-sm font-semibold" :title="weaponItem.weapon.name ?? undefined">{{ weaponItem.weapon.name }}</span>
            <span v-if="weaponItem.originalText" class="text-xs text-muted">
              Überliefert: <span class="font-medium italic text-toned">„{{ weaponItem.originalText }}“</span>
            </span>
          </template>
          <template v-else>
            <span class="text-[0.6875rem] font-medium uppercase leading-4 tracking-wider text-muted">Überlieferte Bezeichnung</span>
            <span class="truncate text-sm font-semibold italic">„{{ weaponItem.originalText }}“</span>
          </template>
        </span>
      </li>
    </template>
  </ul>
</template>
