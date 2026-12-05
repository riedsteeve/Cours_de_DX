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
  <dialog ref="dialog" class="mes-commandes" @close="emit('close')">
    <div class="mes-commandes__boite">
      <h2 class="mes-commandes__titre">Tes commandes</h2>

      <div v-if="loading" class="mes-commandes__chargement">
        <div v-for="i in 2" :key="i" class="mes-commandes__squelette" />
      </div>

      <p v-else-if="error" class="mes-commandes__erreur">{{ error }}</p>

      <div v-else-if="commandes.length === 0" class="mes-commandes__vide">
        <IconKnapsack class="mes-commandes__vide-icone" />
        <p class="mes-commandes__vide-texte">Tu n'as aucune commande.</p>
      </div>

      <ul v-else class="mes-commandes__liste">
        <li v-for="c in triees" :key="c.id" class="mes-commandes__commande">
          <div class="mes-commandes__entete">
            <div>
              <p class="mes-commandes__numero">Commande n°{{ c.id }}</p>
              <p class="mes-commandes__date">{{ formaterDate(c.dateCreation) }}</p>
            </div>
            <span
              class="mes-commandes__statut"
              :class="`mes-commandes__statut--${STATUTS[c.statut].modificateur}`"
            >
              {{ STATUTS[c.statut].text }}
            </span>
          </div>

          <ul class="mes-commandes__lignes">
            <li v-for="l in c.lignes" :key="l.id">{{ l.quantite }} × {{ l.objet.nom }}</li>
          </ul>

          <p class="mes-commandes__total">
            <IconTwoCoins class="mes-commandes__total-icone" />
            {{ c.total.toLocaleString('fr-FR') }}
            <span class="mes-commandes__devise">po</span>
          </p>
        </li>
      </ul>

      <div class="mes-commandes__actions">
        <button type="button" class="mes-commandes__bouton" @click="emit('close')">Fermer</button>
      </div>
    </div>
    <div class="mes-commandes__fond" @click="emit('close')" />
  </dialog>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.mes-commandes {
  @apply modal;
}

/* Éléments */
.mes-commandes__boite {
  @apply modal-box max-w-2xl border border-base-300 bg-base-200;
}

.mes-commandes__titre {
  @apply font-medieval text-3xl text-primary;
}

.mes-commandes__chargement {
  @apply mt-4 space-y-3;
}

.mes-commandes__squelette {
  @apply skeleton h-24 rounded-box;
}

.mes-commandes__erreur {
  @apply mt-4 text-sm text-error;
}

.mes-commandes__vide {
  @apply py-10 text-center;
}

.mes-commandes__vide-icone {
  @apply mx-auto mb-4 h-12 w-12 text-base-content/30;
}

.mes-commandes__vide-texte {
  @apply text-sm text-base-content/60;
}

.mes-commandes__liste {
  @apply mt-4 space-y-3;
}

.mes-commandes__commande {
  @apply rounded-box border border-base-300 p-4;
}

.mes-commandes__entete {
  @apply flex items-start justify-between gap-4;
}

.mes-commandes__numero {
  @apply font-medieval text-xl;
}

.mes-commandes__date {
  @apply text-xs text-base-content/60;
}

.mes-commandes__statut {
  @apply badge badge-sm shrink-0;
}

.mes-commandes__lignes {
  @apply mt-2 text-sm text-base-content/80;
}

.mes-commandes__total {
  @apply mt-2 flex items-center justify-end gap-2 font-medieval text-xl text-primary;
}

.mes-commandes__total-icone {
  @apply h-4 w-4;
}

.mes-commandes__devise {
  @apply font-sans text-xs tracking-wide text-base-content/40 uppercase;
}

.mes-commandes__actions {
  @apply modal-action;
}

.mes-commandes__bouton {
  @apply btn btn-ghost;
}

.mes-commandes__fond {
  @apply modal-backdrop bg-black/60;
}

/* État ouvert : DaisyUI cible « > .modal-box » en dur, on le refait pour notre élément */
.mes-commandes[open] > .mes-commandes__boite {
  opacity: 1;
  translate: 0;
  scale: 1;
}

/* Modificateurs de statut */
.mes-commandes__statut--en-attente {
  @apply badge-warning;
}

.mes-commandes__statut--validee {
  @apply badge-info;
}

.mes-commandes__statut--livree {
  @apply badge-success;
}

.mes-commandes__statut--annulee {
  @apply badge-error;
}
</style>
