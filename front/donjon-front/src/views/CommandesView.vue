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
  <div class="commandes">
    <AppHeader />

    <main class="commandes__contenu">
      <div>
        <p class="commandes__surtitre">Le registre</p>
        <h1 class="commandes__titre">Commandes</h1>
        <p v-if="!loading" class="commandes__sous-titre">{{ commandes.length }} commandes</p>
      </div>

      <div v-if="error" role="alert" class="commandes__alerte">
        <span>{{ error }}</span>
        <button class="commandes__alerte-bouton" @click="charger">Réessayer</button>
      </div>

      <div v-if="loading" class="commandes__liste">
        <div v-for="i in 3" :key="i" class="commandes__squelette" />
      </div>

      <div v-else-if="commandes.length === 0" class="commandes__vide">
        <IconScroll class="commandes__vide-icone" />
        <p class="commandes__vide-titre">Le registre est vierge.</p>
        <p class="commandes__vide-texte">Aucun aventurier n’a encore commandé.</p>
      </div>

      <div v-else class="commandes__liste">
        <article v-for="c in triees" :key="c.id" class="commandes__carte">
          <div class="commandes__carte-corps">
            <div class="commandes__carte-entete">
              <div>
                <h3 class="commandes__numero">Commande n°{{ c.id }}</h3>
                <p class="commandes__meta">
                  {{ c.nomAventurier }} · {{ formaterDate(c.dateCreation) }}
                </p>
              </div>
              <span
                class="commandes__statut"
                :class="`commandes__statut--${STATUTS[c.statut].modificateur}`"
              >
                {{ STATUTS[c.statut].text }}
              </span>
            </div>

            <table class="commandes__tableau">
              <thead>
                <tr>
                  <th>Objet</th>
                  <th class="commandes__cellule--nombre">Quantité</th>
                  <th class="commandes__cellule--nombre">Prix unitaire</th>
                  <th class="commandes__cellule--nombre">Sous-total</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="l in c.lignes" :key="l.id">
                  <td>{{ l.objet.nom }}</td>
                  <td class="commandes__cellule--nombre">{{ l.quantite }}</td>
                  <td class="commandes__cellule--nombre">
                    {{ l.prixUnitaire.toLocaleString('fr-FR') }} po
                  </td>
                  <td class="commandes__cellule--nombre">
                    {{ (l.quantite * l.prixUnitaire).toLocaleString('fr-FR') }} po
                  </td>
                </tr>
              </tbody>
            </table>

            <div class="commandes__pied">
              <!-- Actions selon le statut : rien une fois livrée ou annulée -->
              <div class="commandes__actions">
                <button
                  v-if="c.statut === 'EN_ATTENTE'"
                  class="commandes__action commandes__action--principale"
                  :disabled="enCours === c.id"
                  @click="valider(c)"
                >
                  Valider
                </button>
                <button
                  v-if="c.statut === 'VALIDEE'"
                  class="commandes__action commandes__action--principale"
                  :disabled="enCours === c.id"
                  @click="livrer(c)"
                >
                  Livrer
                </button>
                <button
                  v-if="c.statut === 'EN_ATTENTE' || c.statut === 'VALIDEE'"
                  class="commandes__action commandes__action--annuler"
                  :disabled="enCours === c.id"
                  @click="annuler(c)"
                >
                  Annuler
                </button>
              </div>
              <p class="commandes__total">
                <IconTwoCoins class="commandes__total-icone" />
                {{ c.total.toLocaleString('fr-FR') }}
                <span class="commandes__devise">po</span>
              </p>
            </div>
          </div>
        </article>
      </div>
    </main>
  </div>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.commandes {
  @apply min-h-screen bg-base-100;
}

/* Éléments */
.commandes__contenu {
  @apply mx-auto max-w-6xl px-6 py-12;
}

.commandes__surtitre {
  @apply text-xs font-medium tracking-[0.25em] text-secondary uppercase;
}

.commandes__titre {
  @apply mt-1 font-medieval text-5xl;
}

.commandes__sous-titre {
  @apply mt-2 text-sm text-base-content/60;
}

.commandes__alerte {
  @apply alert mt-8 alert-error alert-soft;
}

.commandes__alerte-bouton {
  @apply btn btn-ghost btn-sm;
}

.commandes__liste {
  @apply mt-10 space-y-5;
}

.commandes__squelette {
  @apply skeleton h-40 rounded-box;
}

.commandes__vide {
  @apply mt-10 rounded-box border border-dashed border-base-300 py-20 text-center;
}

.commandes__vide-icone {
  @apply mx-auto mb-4 h-12 w-12 text-base-content/30;
}

.commandes__vide-titre {
  @apply font-medieval text-2xl;
}

.commandes__vide-texte {
  @apply mt-2 text-sm text-base-content/60;
}

.commandes__carte {
  @apply card border border-base-300 bg-base-200;
}

.commandes__carte-corps {
  @apply card-body;
}

.commandes__carte-entete {
  @apply flex items-start justify-between gap-4;
}

.commandes__numero {
  @apply card-title font-medieval text-2xl font-normal;
}

.commandes__meta {
  @apply text-xs text-base-content/60;
}

.commandes__statut {
  @apply badge badge-sm;
}

.commandes__tableau {
  @apply table mt-2 table-sm;
}

.commandes__pied {
  @apply mt-2 flex items-center justify-between gap-4;
}

.commandes__actions {
  @apply flex gap-2;
}

.commandes__action {
  @apply btn btn-sm;
}

.commandes__total {
  @apply flex items-center gap-2 font-medieval text-2xl text-primary;
}

.commandes__total-icone {
  @apply h-5 w-5;
}

.commandes__devise {
  @apply font-sans text-xs tracking-wide text-base-content/40 uppercase;
}

/* Modificateurs */
.commandes__cellule--nombre {
  @apply text-right;
}

.commandes__action--principale {
  @apply btn-primary;
}

.commandes__action--annuler {
  @apply btn-ghost hover:text-error;
}

.commandes__statut--en-attente {
  @apply badge-warning;
}

.commandes__statut--validee {
  @apply badge-info;
}

.commandes__statut--livree {
  @apply badge-success;
}

.commandes__statut--annulee {
  @apply badge-error;
}
</style>
