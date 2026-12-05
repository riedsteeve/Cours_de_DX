<script setup lang="ts">
import {computed, onMounted, ref, watch} from 'vue'
import { useRouter } from 'vue-router'
import { commandesApi, ApiError } from '@/api/client'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconTrash from '~icons/game-icons/trash-can'
import IconKnapsack from '~icons/game-icons/knapsack'

const props = defineProps<{ open: boolean; envoi: boolean; error: string }>()
const emit = defineEmits<{ close: []; commander: [] }>()

const dialog = ref<HTMLDialogElement>()

const getALLCommandes = () => {commandesApi.lister()}

const TotalCommandes = computed(() => {commandesApi.lister()})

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
      <h2 class="font-medieval text-3xl text-primary">Tes commandes</h2>

      <div v-if="getALLCommandes.length === 0" class="py-10 text-center">
        <IconKnapsack class="mx-auto mb-4 h-12 w-12 text-base-content/30" />
        <p class="text-sm text-base-content/60">Tu n'a aucune commande.</p>
      </div>

      <div
        v-if="getALLCommandes.length > 0"
        class="mt-4 flex items-center justify-between border-t border-base-300 pt-4"
      >
        <span class="text-sm tracking-wide text-base-content/60 uppercase">Total</span>
        <span class="flex items-center gap-2 font-medieval text-2xl text-primary">
          <IconTwoCoins class="h-5 w-5" />
          {{ TotalCommandes }}
          <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase">po</span>
        </span>
      </div>

      <p v-if="error" class="mt-4 text-sm text-error">{{ error }}</p>

      <div class="modal-action">
        <button type="button" class="btn btn-ghost" @click="emit('close')">Fermer</button>
      </div>
    </div>
    <div class="modal-backdrop bg-black/60" @click="emit('close')" />
  </dialog>
</template>
