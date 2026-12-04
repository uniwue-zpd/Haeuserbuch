<script setup lang="ts">
import { useToast as useNuxtToast } from "@nuxt/ui/composables";

const props = defineProps<{
  header: string;
  action: "create" | "edit";
  job?: JobDTO;
}>();

const toast = useNuxtToast();
const jobApi = useJobs();

type JobInput = Omit<
  JobDTO,
  "id" | "createdBy" | "createdDate" | "lastModifiedBy" | "lastModifiedDate"
>;

const submit = async (formData: Partial<JobInput>) => {
  try {
    const saved =
      props.action === "edit" && props.job?.id
        ? await jobApi.update(props.job.id, formData)
        : await jobApi.create(formData);
    toast.add({
      color: "success",
      title: "Erfolg",
      description: props.action === "edit" ? "Beruf erfolgreich aktualisiert" : "Beruf erfolgreich erstellt",
      duration: 3000,
    });
    await navigateTo(`/berufe/${saved.id}`);
  } catch (error) {
    console.error(error);
    toast.add({
      color: "error",
      title: "Fehler",
      description: props.action === "edit" ? "Fehler beim Aktualisieren des Berufs" : "Fehler beim Erstellen des Berufs",
      duration: 3000,
    });
  }
};
</script>

<template>
  <div class="flex flex-col gap-2">
    <h1 class="text-2xl font-bold text-highlighted">{{ props.header }}</h1>
    <p>
      Füllen Sie bitte die untenstehenden Felder aus, um einen Beruf zu erstellen
      oder anzupassen.
    </p>
    <div class="rounded-md border border-default bg-default p-3 shadow-md">
      <FormKit
        type="form"
        id="job_form"
        :actions="false"
        :value="props.job ? props.job : {}"
        :key="props.job?.id || 'create'"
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
