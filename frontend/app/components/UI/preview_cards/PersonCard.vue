<script setup lang="ts">
const props = withDefaults(defineProps<{
  person: PersonDTO;
  hiddenFields?: (keyof PersonDTO)[];
}>(), { hiddenFields: () => [] });

// Default state: collapsed.
const open = ref(false);
const showOriginal = ref(false);

// Checks whether a field is visible.
const isVisible = (key: keyof PersonDTO) => !props.hiddenFields.includes(key);

// Shows a field if it is visible and has a normalized or original value.
const showField = (key: keyof PersonDTO) => {
  if (!isVisible(key)) return false;
  const p = props.person;
  switch (key) {
    case "job":
      return !!(p.job?.jobCategory || p.job?.originalText);
    case "religion":
      return !!(p.religion?.religionCategory || p.religion?.originalText);
    case "weapons":
      return !!p.weapons?.length;
    case "origin":
      return !!(p.origin?.places?.length || p.origin?.originalText);
    case "emigration":
      return !!(p.emigration?.place || p.emigration?.originalText);
    default:
      return !!p[key];
  }
};

// The card body is only shown if at least one of them has data.
const fields: (keyof PersonDTO)[] = [
  "sex", "isCitizen", "job", "religion", "weapons", "origin", "emigration", "associatedBuilding", "generalNotes",
];
const hasDetails = computed(() => fields.some(showField));
const expanded = computed(() => open.value && hasDetails.value);

// Show the switch only if at least one of the visible fields has an original spelling.
const hasOriginals = computed(() => {
  const p = props.person;
  return (
    p.altNames?.length > 0 ||
    (isVisible("job") && !!p.job?.originalText) ||
    (isVisible("religion") && !!p.religion?.originalText) ||
    (isVisible("weapons") && !!p.weapons?.some((w) => w.originalText)) ||
    (isVisible("origin") && !!p.origin?.originalText) ||
    (isVisible("emigration") && !!p.emigration?.originalText)
  );
});
</script>

<template>
  <div class="flex min-w-0 flex-col rounded-md border border-default bg-default p-4 text-sm shadow-md">
    <div class="flex items-center justify-between gap-3">
      <div class="flex items-center gap-1">
        <UButton
          v-if="hasDetails"
          color="neutral"
          variant="ghost"
          size="xs"
          :icon="open ? 'i-lucide-chevron-down' : 'i-lucide-chevron-right'"
          :aria-label="open ? 'Einklappen' : 'Ausklappen'"
          :title="open ? 'Einklappen' : 'Ausklappen'"
          :aria-expanded="open"
          @click="open = !open"
        />
        <h3 class="text-base font-semibold leading-tight text-highlighted">
          {{ person.fullName || "Unbenannte Person" }}
        </h3>
      </div>
      <USwitch
        v-if="hasOriginals && expanded"
        v-model="showOriginal"
        label="Ursprüngliche Schreibungen einblenden"
        size="xs"
      />
      <UButton
        v-if="!expanded && person.id"
        :to="`/personen/${person.id}`"
        color="neutral"
        variant="ghost"
        size="xs"
        trailing-icon="i-lucide-arrow-right"
        label="Einzelansicht"
        :aria-label="`Einzelansicht von ${person.fullName || 'Person'} öffnen`"
      />
    </div>
    <span v-if="expanded && showOriginal" class="mt-1 pl-7 text-xs text-muted">
      orig.: {{ person.altNames?.join(", ") || "–" }}
    </span>
    <UCollapsible v-if="hasDetails" v-model:open="open">
      <template #content>
        <dl class="mt-4 grid grid-cols-[8rem_1fr] items-baseline gap-3">
          <template v-if="showField('sex')">
            <dt class="text-xs text-muted">Geschlecht</dt>
            <dd class="font-medium text-highlighted">{{ person.sex }}</dd>
          </template>
          <template v-if="showField('isCitizen')">
            <dt class="text-xs text-muted">Bürger</dt>
            <dd class="font-medium text-highlighted">Ja</dd>
          </template>
          <template v-if="showField('job')">
            <dt class="text-xs text-muted">Beruf</dt>
            <dd class="flex flex-col">
              <NuxtLink
                v-if="person.job.jobCategory"
                :to="`/berufe/${person.job.jobCategory.id}`"
                class="font-medium text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current"
              >
                {{ person.job.jobCategory.name }}
              </NuxtLink>
              <span v-else class="font-medium text-highlighted">–</span>
              <span v-if="showOriginal" class="text-xs text-muted">orig.: {{ person.job.originalText ?? "–" }}</span>
            </dd>
          </template>
          <template v-if="showField('religion')">
            <dt class="text-xs text-muted">Religion</dt>
            <dd class="flex flex-col">
              <span class="font-medium text-highlighted">{{ person.religion.religionCategory?.name ?? "–" }}</span>
              <span v-if="showOriginal" class="text-xs text-muted">orig.: {{ person.religion.originalText ?? "–" }}</span>
            </dd>
          </template>
          <template v-if="showField('weapons')">
            <dt class="text-xs text-muted">Bewaffnung</dt>
            <dd class="flex flex-col">
              <span v-for="(weaponry, index) in person.weapons" :key="weaponry.id ?? index" class="flex flex-col">
                <span class="font-medium text-highlighted">{{ weaponry.weapon?.name ?? "–" }}</span>
                <span v-if="showOriginal" class="text-xs text-muted">orig.: {{ weaponry.originalText ?? "–" }}</span>
              </span>
            </dd>
          </template>
          <template v-if="showField('origin')">
            <dt class="text-xs text-muted">Herkunft</dt>
            <dd class="flex flex-col">
              <span v-if="person.origin.places?.length" class="flex items-center gap-1.5">
                <span
                  v-if="person.origin.certainty"
                  :class="`size-2 rounded-full border border-gray-400 ${ORIGIN_CERTAINTY[person.origin.certainty].color}`"
                  :title="`Lokalisierbarkeit: ${ORIGIN_CERTAINTY[person.origin.certainty].label}`"
                  :aria-label="`Lokalisierbarkeit: ${ORIGIN_CERTAINTY[person.origin.certainty].label}`"
                />
                <NuxtLink
                  v-for="place in person.origin.places"
                  :key="place.id"
                  :to="`/orte/${place.id}`"
                  :title="place.realName ?? undefined"
                  class="font-medium text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current"
                >
                  {{ place.realName?.split(",")[0] ?? "Ort" }}
                </NuxtLink>
              </span>
              <span v-else class="font-medium text-highlighted">–</span>
              <span v-if="showOriginal" class="text-xs text-muted">orig.: {{ person.origin.originalText ?? "–" }}</span>
            </dd>
          </template>
          <template v-if="showField('emigration')">
            <dt class="text-xs text-muted">Wegzug</dt>
            <dd class="flex flex-col">
              <NuxtLink
                v-if="person.emigration.place"
                :to="`/orte/${person.emigration.place.id}`"
                class="font-medium text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current"
              >
                {{ person.emigration.place.realName }}
              </NuxtLink>
              <span v-else class="font-medium text-highlighted">–</span>
              <span v-if="showOriginal" class="text-xs text-muted">orig.: {{ person.emigration.originalText ?? "–" }}</span>
            </dd>
          </template>
          <template v-if="showField('associatedBuilding')">
            <dt class="text-xs text-muted">Gebäude</dt>
            <dd>
              <NuxtLink
                :to="`/katasterplan/${person.associatedBuilding?.id}`"
                class="font-medium text-highlighted underline decoration-muted underline-offset-4 hover:decoration-current"
              >
                {{ person.associatedBuilding?.districtPropertyNumber ?? "Zum Gebäude" }}
              </NuxtLink>
            </dd>
          </template>
          <template v-if="showField('generalNotes')">
            <dt class="text-xs text-muted">Anmerkungen</dt>
            <dd class="whitespace-pre-wrap font-medium text-highlighted">{{ person.generalNotes }}</dd>
          </template>
        </dl>
      </template>
    </UCollapsible>
    <div v-if="expanded && person.id" class="mt-2 flex justify-end">
      <UButton
        :to="`/personen/${person.id}`"
        color="neutral"
        variant="outline"
        size="sm"
        trailing-icon="i-lucide-arrow-right"
        label="Einzelansicht"
        :aria-label="`Einzelansicht von ${person.fullName || 'Person'} öffnen`"
      />
    </div>
  </div>
</template>
