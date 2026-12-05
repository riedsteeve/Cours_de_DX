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
  <dialog ref="dialog" class="modal" @close="emit('close')">
    <div class="modal-box border border-base-300 bg-base-200">
      <h2 class="font-medieval text-3xl text-primary">Ton panier</h2>

      <div v-if="panier.lignes.length === 0" class="py-10 text-center">
        <IconKnapsack class="mx-auto mb-4 h-12 w-12 text-base-content/30" />
        <p class="text-sm text-base-content/60">Ton sac est vide pour l’instant.</p>
      </div>

      <ul v-else class="mt-4 divide-y divide-base-300">
        <li v-for="l in panier.lignes" :key="l.objet.id" class="flex items-center gap-4 py-3">
          <div class="flex-1">
            <p class="font-medieval text-xl">{{ l.objet.nom }}</p>
            <p class="text-xs text-base-content/60">
              {{ l.objet.prix.toLocaleString('fr-FR') }} po l’unité ·
              {{ l.objet.stock.toLocaleString('fr-FR') }} en stock
            </p>
          </div>
          <input
            :value="l.quantite"
            type="number"
            min="1"
            :max="l.objet.stock"
            class="input input-sm w-20"
            @change="panier.modifier(l.objet.id, Number(($event.target as HTMLInputElement).value))"
          />
          <button
            class="btn btn-ghost btn-sm btn-square hover:text-error"
            title="Retirer"
            @click="panier.retirer(l.objet.id)"
          >
            <IconTrash class="h-4 w-4" />
          </button>
        </li>
      </ul>

      <div
        v-if="panier.lignes.length > 0"
        class="mt-4 flex items-center justify-between border-t border-base-300 pt-4"
      >
        <span class="text-sm tracking-wide text-base-content/60 uppercase">Total</span>
        <span class="flex items-center gap-2 font-medieval text-2xl text-primary">
          <IconTwoCoins class="h-5 w-5" />
          {{ panier.total.toLocaleString('fr-FR') }}
          <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase">po</span>
        </span>
      </div>

      <p v-if="error" class="mt-4 text-sm text-error">{{ error }}</p>

      <div class="modal-action">
        <button type="button" class="btn btn-ghost" @click="emit('close')">Continuer</button>
        <button
          class="btn btn-primary"
          :disabled="envoi || panier.lignes.length === 0"
          @click="emit('commander')"
        >
          <span v-if="envoi" class="loading loading-spinner loading-sm" />
          Commander
        </button>
      </div>
    </div>
    <div class="modal-backdrop bg-black/60" @click="emit('close')" />
  </dialog>
</template>
