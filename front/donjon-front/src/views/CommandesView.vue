<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { commandesApi, ApiError } from '@/api/client'
import type { Commande, StatutCommande } from '@/types/commande'
import AppHeader from '@/Components/AppHeader.vue'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconTrash from '~icons/game-icons/trash-can'
import IconScroll from '~icons/game-icons/scroll-unfurled'

const router = useRouter()

const commandes = ref<Commande[]>([])
const loading = ref(true)
const error = ref('')

const STATUTS: Record<StatutCommande, { text: string; cls: string }> = {
  EN_ATTENTE: { text: 'En attente', cls: 'badge-warning' },
  VALIDEE: { text: 'Validée', cls: 'badge-info' },
  LIVREE: { text: 'Livrée', cls: 'badge-success' },
  ANNULEE: { text: 'Annulée', cls: 'badge-error' },
}

// Les plus récentes en premier
const triees = computed(() => [...commandes.value].sort((a, b) => b.id - a.id))

function total(c: Commande) {
  return c.lignes.reduce((t, l) => t + l.quantite * l.prixUnitaire, 0)
}

function formaterDate(date: string) {
  return new Date(date).toLocaleString('fr-FR', { dateStyle: 'medium', timeStyle: 'short' })
}

function handleError(e: unknown) {
  if (e instanceof ApiError && e.status === 401) return router.push({ name: 'acceuil' })
  error.value = e instanceof Error ? e.message : 'Une erreur est survenue.'
}

async function charger() {
  loading.value = true
  error.value = ''
  try {
    commandes.value = await commandesApi.lister()
  } catch (e) {
    handleError(e)
  } finally {
    loading.value = false
  }
}

async function supprimer(commande: Commande) {
  const message =
    commande.statut === 'LIVREE'
      ? `Supprimer la commande n°${commande.id} ?`
      : `Supprimer la commande n°${commande.id} ? Ses objets retourneront en stock.`
  if (!confirm(message)) return
  try {
    await commandesApi.supprimer(commande.id)
    commandes.value = commandes.value.filter((c) => c.id !== commande.id)
  } catch (e) {
    handleError(e)
  }
}

onMounted(charger)
</script>

<template>
  <div class="min-h-screen bg-base-100">
    <AppHeader />

    <main class="mx-auto max-w-6xl px-6 py-12">
      <div>
        <p class="text-xs font-medium tracking-[0.25em] text-secondary uppercase">Le registre</p>
        <h1 class="mt-1 font-medieval text-5xl">Commandes</h1>
        <p v-if="!loading" class="mt-2 text-sm text-base-content/60">
          {{ commandes.length }} commandes
        </p>
      </div>

      <div v-if="error" role="alert" class="alert alert-error alert-soft mt-8">
        <span>{{ error }}</span>
        <button class="btn btn-sm btn-ghost" @click="charger">Réessayer</button>
      </div>

      <div v-if="loading" class="mt-10 space-y-5">
        <div v-for="i in 3" :key="i" class="skeleton h-40 rounded-box" />
      </div>

      <div
        v-else-if="commandes.length === 0"
        class="mt-10 rounded-box border border-dashed border-base-300 py-20 text-center"
      >
        <IconScroll class="mx-auto mb-4 h-12 w-12 text-base-content/30" />
        <p class="font-medieval text-2xl">Le registre est vierge.</p>
        <p class="mt-2 text-sm text-base-content/60">Aucun aventurier n’a encore commandé.</p>
      </div>

      <div v-else class="mt-10 space-y-5">
        <article
          v-for="c in triees"
          :key="c.id"
          class="group card border border-base-300 bg-base-200"
        >
          <div class="card-body">
            <div class="flex items-start justify-between gap-4">
              <div>
                <h3 class="card-title font-medieval text-2xl font-normal">Commande n°{{ c.id }}</h3>
                <p class="text-xs text-base-content/60">{{ formaterDate(c.dateCreation) }}</p>
              </div>
              <div class="flex items-center gap-2">
                <span class="badge badge-sm" :class="STATUTS[c.statut].cls">
                  {{ STATUTS[c.statut].text }}
                </span>
                <button
                  class="btn btn-ghost btn-sm btn-square hover:text-error"
                  title="Supprimer"
                  @click="supprimer(c)"
                >
                  <IconTrash class="h-4 w-4" />
                </button>
              </div>
            </div>

            <table class="table table-sm mt-2">
              <thead>
                <tr>
                  <th>Objet</th>
                  <th class="text-right">Quantité</th>
                  <th class="text-right">Prix unitaire</th>
                  <th class="text-right">Sous-total</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="l in c.lignes" :key="l.id">
                  <td>{{ l.objet.nom }}</td>
                  <td class="text-right">{{ l.quantite }}</td>
                  <td class="text-right">{{ l.prixUnitaire.toLocaleString('fr-FR') }} po</td>
                  <td class="text-right">
                    {{ (l.quantite * l.prixUnitaire).toLocaleString('fr-FR') }} po
                  </td>
                </tr>
              </tbody>
            </table>

            <p class="mt-2 flex items-center justify-end gap-2 font-medieval text-2xl text-primary">
              <IconTwoCoins class="h-5 w-5" />
              {{ total(c).toLocaleString('fr-FR') }}
              <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase">po</span>
            </p>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>
