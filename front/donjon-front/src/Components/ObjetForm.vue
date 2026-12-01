<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import type { Objet, ObjetInput } from '@/types/objet'

const props = defineProps<{ open: boolean; objet: Objet | null; saving: boolean }>()
const emit = defineEmits<{ close: []; save: [data: ObjetInput] }>()

const dialog = ref<HTMLDialogElement>()
const form = reactive<ObjetInput>({ nom: '', description: '', prix: 1, stock: 0 })

watch(
  () => props.open,
  (open) => {
    if (open) {
      Object.assign(form, props.objet ?? { nom: '', description: '', prix: 1, stock: 0 })
      dialog.value?.showModal()
    } else {
      dialog.value?.close()
    }
  },
)

function submit() {
  emit('save', { ...form, description: form.description?.trim() || null })
}
</script>

<template>
  <dialog ref="dialog" class="modal" @close="emit('close')">
    <form class="modal-box border border-base-300 bg-base-200" @submit.prevent="submit">
      <h2 class="font-medieval text-3xl text-primary">
        {{ objet ? 'Modifier l’objet' : 'Nouvel objet' }}
      </h2>

      <div class="mt-4">
        <fieldset class="fieldset">
          <legend class="fieldset-legend">Nom</legend>
          <input v-model="form.nom" class="input w-full" placeholder="Épée runique" required />
        </fieldset>
        <fieldset class="fieldset">
          <legend class="fieldset-legend">Description</legend>
          <textarea
            v-model="form.description"
            class="textarea w-full resize-none"
            rows="3"
            maxlength="1000"
            placeholder="Forgée dans les profondeurs…"
          />
        </fieldset>
        <div class="grid grid-cols-2 gap-4">
          <fieldset class="fieldset">
            <legend class="fieldset-legend">Prix (po)</legend>
            <input v-model.number="form.prix" type="number" min="1" class="input w-full" required />
          </fieldset>
          <fieldset class="fieldset">
            <legend class="fieldset-legend">Stock</legend>
            <input v-model.number="form.stock" type="number" min="0" class="input w-full" required />
          </fieldset>
        </div>
      </div>

      <div class="modal-action">
        <button type="button" class="btn btn-ghost" @click="emit('close')">Annuler</button>
        <button type="submit" class="btn btn-primary" :disabled="saving">
          <span v-if="saving" class="loading loading-spinner loading-sm" />
          Enregistrer
        </button>
      </div>
    </form>
    <div class="modal-backdrop bg-black/60" @click="emit('close')" />
  </dialog>
</template>
