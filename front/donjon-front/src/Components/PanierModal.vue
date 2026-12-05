<script setup lang="ts">
import { ref, watch } from 'vue'
import { usePanierStore } from '@/stores/panier'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconTrash from '~icons/game-icons/trash-can'
import IconKnapsack from '~icons/game-icons/knapsack'

const props = defineProps<{ open: boolean; envoi: boolean; error: string }>()
const emit = defineEmits<{ close: []; commander: [] }>()

const panier = usePanierStore()
const dialog = ref<HTMLDialogElement>()

watch(
  () => props.open,
  (open) => {
    if (open) dialog.value?.showModal()
    else dialog.value?.close()
  },
)
</script>

<template>
  <dialog ref="dialog" class="panier-modal" @close="emit('close')">
    <div class="panier-modal__boite">
      <h2 class="panier-modal__titre">Ton panier</h2>

      <div v-if="panier.lignes.length === 0" class="panier-modal__vide">
        <IconKnapsack class="panier-modal__vide-icone" />
        <p class="panier-modal__vide-texte">Ton sac est vide pour l’instant.</p>
      </div>

      <ul v-else class="panier-modal__lignes">
        <li v-for="l in panier.lignes" :key="l.objet.id" class="panier-modal__ligne">
          <div class="panier-modal__ligne-infos">
            <p class="panier-modal__ligne-nom">{{ l.objet.nom }}</p>
            <p class="panier-modal__ligne-detail">
              {{ l.objet.prix.toLocaleString('fr-FR') }} po l’unité ·
              {{ l.objet.stock.toLocaleString('fr-FR') }} en stock
            </p>
          </div>
          <input
            :value="l.quantite"
            type="number"
            min="1"
            :max="l.objet.stock"
            class="panier-modal__quantite"
            @change="panier.modifier(l.objet.id, Number(($event.target as HTMLInputElement).value))"
          />
          <button class="panier-modal__retirer" title="Retirer" @click="panier.retirer(l.objet.id)">
            <IconTrash class="panier-modal__retirer-icone" />
          </button>
        </li>
      </ul>

      <div v-if="panier.lignes.length > 0" class="panier-modal__total">
        <span class="panier-modal__total-label">Total</span>
        <span class="panier-modal__total-montant">
          <IconTwoCoins class="panier-modal__total-icone" />
          {{ panier.total.toLocaleString('fr-FR') }}
          <span class="panier-modal__devise">po</span>
        </span>
      </div>

      <p v-if="error" class="panier-modal__erreur">{{ error }}</p>

      <div class="panier-modal__actions">
        <button type="button" class="panier-modal__bouton" @click="emit('close')">Continuer</button>
        <button
          class="panier-modal__bouton panier-modal__bouton--principal"
          :disabled="envoi || panier.lignes.length === 0"
          @click="emit('commander')"
        >
          <span v-if="envoi" class="panier-modal__chargement" />
          Commander
        </button>
      </div>
    </div>
    <div class="panier-modal__fond" @click="emit('close')" />
  </dialog>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.panier-modal {
  @apply modal;
}

/* Éléments */
.panier-modal__boite {
  @apply modal-box border border-base-300 bg-base-200;
}

.panier-modal__titre {
  @apply font-medieval text-3xl text-primary;
}

.panier-modal__vide {
  @apply py-10 text-center;
}

.panier-modal__vide-icone {
  @apply mx-auto mb-4 h-12 w-12 text-base-content/30;
}

.panier-modal__vide-texte {
  @apply text-sm text-base-content/60;
}

.panier-modal__lignes {
  @apply mt-4 divide-y divide-base-300;
}

.panier-modal__ligne {
  @apply flex items-center gap-4 py-3;
}

.panier-modal__ligne-infos {
  @apply flex-1;
}

.panier-modal__ligne-nom {
  @apply font-medieval text-xl;
}

.panier-modal__ligne-detail {
  @apply text-xs text-base-content/60;
}

.panier-modal__quantite {
  @apply input input-sm w-20;
}

.panier-modal__retirer {
  @apply btn btn-square btn-ghost btn-sm hover:text-error;
}

.panier-modal__retirer-icone {
  @apply h-4 w-4;
}

.panier-modal__total {
  @apply mt-4 flex items-center justify-between border-t border-base-300 pt-4;
}

.panier-modal__total-label {
  @apply text-sm tracking-wide text-base-content/60 uppercase;
}

.panier-modal__total-montant {
  @apply flex items-center gap-2 font-medieval text-2xl text-primary;
}

.panier-modal__total-icone {
  @apply h-5 w-5;
}

.panier-modal__devise {
  @apply font-sans text-xs tracking-wide text-base-content/40 uppercase;
}

.panier-modal__erreur {
  @apply mt-4 text-sm text-error;
}

.panier-modal__actions {
  @apply modal-action;
}

.panier-modal__bouton {
  @apply btn btn-ghost;
}

.panier-modal__chargement {
  @apply loading loading-sm loading-spinner;
}

.panier-modal__fond {
  @apply modal-backdrop bg-black/60;
}

/* État ouvert : DaisyUI cible « > .modal-box » en dur, on le refait pour notre élément */
.panier-modal[open] > .panier-modal__boite {
  opacity: 1;
  translate: 0;
  scale: 1;
}

/* Modificateurs */
.panier-modal__bouton--principal {
  @apply btn-primary;
}
</style>
