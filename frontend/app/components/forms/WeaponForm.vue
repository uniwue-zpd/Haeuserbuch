<script setup lang="ts">
import { useToast as useNuxtToast } from "@nuxt/ui/composables";

const props = defineProps<{
  header: string;
  action: "create" | "edit";
  weapon?: WeaponDTO;
}>();

const toast = useNuxtToast();
const weaponApi = useWeapons();

type WeaponInput = Omit<
  WeaponDTO,
  "id" | "createdBy" | "createdDate" | "lastModifiedBy" | "lastModifiedDate"
>;

const submit = async (formData: Partial<WeaponInput>) => {
  try {
    const saved =
      props.action === "edit" && props.weapon?.id
        ? await weaponApi.update(props.weapon.id, formData)
        : await weaponApi.create(formData);
    toast.add({
      color: "success",
      title: "Erfolg",
      description: props.action === "edit" ? "Bewaffnung erfolgreich aktualisiert" : "Bewaffnung erfolgreich erstellt",
      duration: 3000,
    });
    await navigateTo(`/bewaffnungen/${saved.id}`);
  } catch (error) {
    console.error(error);
    toast.add({
      color: "error",
      title: "Fehler",
      description: props.action === "edit" ? "Fehler beim Aktualisieren der Bewaffnung" : "Fehler beim Erstellen der Bewaffnung",
      duration: 3000,
    });
  }
};
</script>

<template>
  <div class="flex flex-col gap-2">
    <h1 class="text-2xl font-bold text-highlighted">{{ props.header }}</h1>
    <p>
      Füllen Sie bitte die untenstehenden Felder aus, um eine Bewaffnung zu erstellen
      oder anzupassen.
    </p>
    <div class="rounded-md border border-default bg-default p-3 shadow-md">
      <FormKit
        type="form"
        id="weapon_form"
        :actions="false"
        :value="props.weapon ? props.weapon : {}"
        :key="props.weapon?.id || 'create'"
        @submit="submit"
        #default="{ value }"
      >
        <div class="flex flex-col gap-2">
          <FormKit
            type="text"
            name="name"
            label="Bezeichnung"
            prefix-icon="text"
            validation="required"
            outer-class="max-w-full"
          />
          <FormKit
            type="textInput"
            name="altNames"
            :isMultiple="true"
            label="Alternative Bezeichnungen"
            outer-class="max-w-full"
          />
          <FormKit
            type="textarea"
            name="description"
            label="Beschreibung"
            outer-class="max-w-full"
          />
          <FormKit
            type="textarea"
            name="generalNotes"
            label="Anmerkungen"
            outer-class="max-w-full"
          />
          <FormKit
            type="textarea"
            name="internalNotes"
            label="Notizen intern"
            outer-class="max-w-full"
          />
          <div class="mb-2 rounded-md border border-default bg-muted p-5">
            <div class="font-mono">JSON-Preview</div>
            <hr />
            <pre wrap class="text-sm">{{ value }}</pre>
          </div>
          <FormKit type="submit" :label="props.action === 'edit' ? 'Speichern' : 'Erstellen'" />
        </div>
      </FormKit>
    </div>
  </div>
</template>
