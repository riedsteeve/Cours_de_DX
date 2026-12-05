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
  <dialog ref="dialog" class="objet-form" @close="emit('close')">
    <form class="objet-form__boite" @submit.prevent="submit">
      <h2 class="objet-form__titre">
        {{ objet ? 'Modifier l’objet' : 'Nouvel objet' }}
      </h2>

      <div class="objet-form__champs">
        <fieldset class="objet-form__champ">
          <legend class="objet-form__label">Nom</legend>
          <input v-model="form.nom" class="objet-form__input" placeholder="Épée runique" required />
        </fieldset>
        <fieldset class="objet-form__champ">
          <legend class="objet-form__label">Description</legend>
          <textarea
            v-model="form.description"
            class="objet-form__textarea"
            rows="3"
            maxlength="1000"
            placeholder="Forgée dans les profondeurs…"
          />
        </fieldset>
        <div class="objet-form__grille">
          <fieldset class="objet-form__champ">
            <legend class="objet-form__label">Prix (po)</legend>
            <input
              v-model.number="form.prix"
              type="number"
              min="1"
              class="objet-form__input"
              required
            />
          </fieldset>
          <fieldset class="objet-form__champ">
            <legend class="objet-form__label">Stock</legend>
            <input
              v-model.number="form.stock"
              type="number"
              min="0"
              class="objet-form__input"
              required
            />
          </fieldset>
        </div>
      </div>

      <div class="objet-form__actions">
        <button type="button" class="objet-form__bouton" @click="emit('close')">Annuler</button>
        <button
          type="submit"
          class="objet-form__bouton objet-form__bouton--principal"
          :disabled="saving"
        >
          <span v-if="saving" class="objet-form__chargement" />
          Enregistrer
        </button>
      </div>
    </form>
    <div class="objet-form__fond" @click="emit('close')" />
  </dialog>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.objet-form {
  @apply modal;
}

/* Éléments */
.objet-form__boite {
  @apply modal-box border border-base-300 bg-base-200;
}

.objet-form__titre {
  @apply font-medieval text-3xl text-primary;
}

.objet-form__champs {
  @apply mt-4;
}

.objet-form__champ {
  @apply fieldset;
}

.objet-form__label {
  @apply fieldset-legend;
}

.objet-form__input {
  @apply input w-full;
}

.objet-form__textarea {
  @apply textarea w-full resize-none;
}

.objet-form__grille {
  @apply grid grid-cols-2 gap-4;
}

.objet-form__actions {
  @apply modal-action;
}

.objet-form__bouton {
  @apply btn btn-ghost;
}

.objet-form__chargement {
  @apply loading loading-sm loading-spinner;
}

.objet-form__fond {
  @apply modal-backdrop bg-black/60;
}

/* État ouvert : DaisyUI cible « > .modal-box » en dur, on le refait pour notre élément */
.objet-form[open] > .objet-form__boite {
  opacity: 1;
  translate: 0;
  scale: 1;
}

/* Modificateurs */
.objet-form__bouton--principal {
  @apply btn-primary;
}
</style>
