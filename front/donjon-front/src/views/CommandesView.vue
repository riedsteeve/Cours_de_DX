<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { commandesApi, ApiError } from '@/api/client'
import { STATUTS, type Commande } from '@/types/commande'
import AppHeader from '@/Components/AppHeader.vue'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconScroll from '~icons/game-icons/scroll-unfurled'

const router = useRouter()

const commandes = ref<Commande[]>([])
const loading = ref(true)
const error = ref('')
// Id de la commande en cours de mise à jour (désactive ses boutons)
const enCours = ref<number | null>(null)

// Les plus récentes en premier
const triees = computed(() => [...commandes.value].sort((a, b) => b.id - a.id))

function formaterDate(date: string) {
  return new Date(date).toLocaleString('fr-FR', { dateStyle: 'medium', timeStyle: 'short' })
}

function handleError(e: unknown) {
  if (e instanceof ApiError && e.status === 401) return router.push({ name: 'acceuil' })
  if (e instanceof ApiError && e.status === 409) {
    // Recharge d'abord (charger() vide l'erreur), puis affiche le message
    return charger().then(() => {
      error.value = 'Action impossible pour ce statut, la liste a été rechargée.'
    })
  }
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

// Remplace la commande dans la liste par celle renvoyée par l'API
async function mettreAJour(commande: Commande, action: () => Promise<Commande>) {
  enCours.value = commande.id
  error.value = ''
  try {
    const maj = await action()
    commandes.value = commandes.value.map((c) => (c.id === maj.id ? maj : c))
  } catch (e) {
    handleError(e)
  } finally {
    enCours.value = null
  }
}

function valider(commande: Commande) {
  mettreAJour(commande, () => commandesApi.changerStatut(commande.id, 'VALIDEE'))
}

function livrer(commande: Commande) {
  mettreAJour(commande, () => commandesApi.changerStatut(commande.id, 'LIVREE'))
}

function annuler(commande: Commande) {
  if (!confirm(`Annuler la commande n°${commande.id} ? Ses objets retourneront en stock.`)) return
  mettreAJour(commande, () => commandesApi.annuler(commande.id))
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
                <p class="text-xs text-base-content/60">
                  {{ c.nomAventurier }} · {{ formaterDate(c.dateCreation) }}
                </p>
              </div>
              <div class="flex items-center gap-2">
                <span class="badge badge-sm" :class="STATUTS[c.statut].cls">
                  {{ STATUTS[c.statut].text }}
                </span>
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

            <div class="mt-2 flex items-center justify-between gap-4">
              <!-- Actions selon le statut : rien une fois livrée ou annulée -->
              <div class="flex gap-2">
                <button
                  v-if="c.statut === 'EN_ATTENTE'"
                  class="btn btn-sm btn-primary"
                  :disabled="enCours === c.id"
                  @click="valider(c)"
                >
                  Valider
                </button>
                <button
                  v-if="c.statut === 'VALIDEE'"
                  class="btn btn-sm btn-primary"
                  :disabled="enCours === c.id"
                  @click="livrer(c)"
                >
                  Livrer
                </button>
                <button
                  v-if="c.statut === 'EN_ATTENTE' || c.statut === 'VALIDEE'"
                  class="btn btn-sm btn-ghost hover:text-error"
                  :disabled="enCours === c.id"
                  @click="annuler(c)"
                >
                  Annuler
                </button>
              </div>
              <p class="flex items-center gap-2 font-medieval text-2xl text-primary">
                <IconTwoCoins class="h-5 w-5" />
                {{ c.total.toLocaleString('fr-FR') }}
                <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase"
                  >po</span
                >
              </p>
            </div>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>
