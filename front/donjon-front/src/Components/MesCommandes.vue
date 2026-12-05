<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { commandesApi, ApiError } from '@/api/client'
import { STATUTS, type Commande } from '@/types/commande'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconKnapsack from '~icons/game-icons/knapsack'

const props = defineProps<{ open: boolean }>()
const emit = defineEmits<{ close: [] }>()

const router = useRouter()
const dialog = ref<HTMLDialogElement>()

const commandes = ref<Commande[]>([])
const loading = ref(false)
const error = ref('')

// Les plus récentes en premier
const triees = computed(() => [...commandes.value].sort((a, b) => b.id - a.id))

function formaterDate(date: string) {
  return new Date(date).toLocaleString('fr-FR', { dateStyle: 'medium', timeStyle: 'short' })
}

async function charger() {
  loading.value = true
  error.value = ''
  try {
    commandes.value = await commandesApi.mesCommandes()
  } catch (e) {
    if (e instanceof ApiError && e.status === 401) return router.push({ name: 'acceuil' })
    error.value = 'Impossible de charger tes commandes.'
  } finally {
    loading.value = false
  }
}

// À chaque ouverture : on affiche la modale et on recharge (les statuts ont pu changer)
watch(
  () => props.open,
  (open) => {
    if (open) {
      dialog.value?.showModal()
      charger()
    } else {
      dialog.value?.close()
    }
  },
)
</script>

<template>
  <dialog ref="dialog" class="modal" @close="emit('close')">
    <div class="modal-box max-w-2xl border border-base-300 bg-base-200">
      <h2 class="font-medieval text-3xl text-primary">Tes commandes</h2>

      <div v-if="loading" class="mt-4 space-y-3">
        <div v-for="i in 2" :key="i" class="skeleton h-24 rounded-box" />
      </div>

      <p v-else-if="error" class="mt-4 text-sm text-error">{{ error }}</p>

      <div v-else-if="commandes.length === 0" class="py-10 text-center">
        <IconKnapsack class="mx-auto mb-4 h-12 w-12 text-base-content/30" />
        <p class="text-sm text-base-content/60">Tu n'as aucune commande.</p>
      </div>

      <ul v-else class="mt-4 space-y-3">
        <li v-for="c in triees" :key="c.id" class="rounded-box border border-base-300 p-4">
          <div class="flex items-start justify-between gap-4">
            <div>
              <p class="font-medieval text-xl">Commande n°{{ c.id }}</p>
              <p class="text-xs text-base-content/60">{{ formaterDate(c.dateCreation) }}</p>
            </div>
            <span class="badge badge-sm shrink-0" :class="STATUTS[c.statut].cls">
              {{ STATUTS[c.statut].text }}
            </span>
          </div>

          <ul class="mt-2 text-sm text-base-content/80">
            <li v-for="l in c.lignes" :key="l.id">{{ l.quantite }} × {{ l.objet.nom }}</li>
          </ul>

          <p class="mt-2 flex items-center justify-end gap-2 font-medieval text-xl text-primary">
            <IconTwoCoins class="h-4 w-4" />
            {{ c.total.toLocaleString('fr-FR') }}
            <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase">po</span>
          </p>
        </li>
      </ul>

      <div class="modal-action">
        <button type="button" class="btn btn-ghost" @click="emit('close')">Fermer</button>
      </div>
    </div>
    <div class="modal-backdrop bg-black/60" @click="emit('close')" />
  </dialog>
</template>
