<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { usePanierStore } from '@/stores/panier'
import { objetsApi, commandesApi, ApiError } from '@/api/client'
import type { Objet, ObjetInput } from '@/types/objet'
import AppHeader from '@/Components/AppHeader.vue'
import ObjetCard from '@/Components/ObjetCard.vue'
import ObjetForm from '@/Components/ObjetForm.vue'
import PanierModal from '@/Components/PanierModal.vue'
import IconSearch from '~icons/game-icons/magnifying-glass'
import IconOpenChest from '~icons/game-icons/open-chest'
import IconKnapsack from '~icons/game-icons/knapsack'
import MesCommandes from '@/Components/MesCommandes.vue'

const auth = useAuthStore()
const panier = usePanierStore()
const router = useRouter()

const objets = ref<Objet[]>([])
const loading = ref(true)
const error = ref('')
const recherche = ref('')

const formOpen = ref(false)
const editing = ref<Objet | null>(null)
const saving = ref(false)

const panierOpen = ref(false)
const mesCommandes = ref(false)
const envoi = ref(false)
const erreurPanier = ref('')

const succes = ref('')

const filtres = computed(() => {
  const q = recherche.value.trim().toLowerCase()
  if (!q) return objets.value
  return objets.value.filter(
    (o) => o.nom.toLowerCase().includes(q) || o.description?.toLowerCase().includes(q),
  )
})

function handleError(e: unknown) {
  if (e instanceof ApiError && e.status === 401) return router.push({ name: 'acceuil' })
  error.value = e instanceof Error ? e.message : 'Une erreur est survenue.'
}

async function charger() {
  loading.value = true
  error.value = ''
  try {
    objets.value = await objetsApi.lister()
    panier.synchroniser(objets.value)
  } catch (e) {
    handleError(e)
  } finally {
    loading.value = false
  }
}

function ouvrir(objet: Objet | null = null) {
  editing.value = objet
  formOpen.value = true
}

async function enregistrer(data: ObjetInput) {
  saving.value = true
  try {
    if (editing.value) {
      const maj = await objetsApi.modifier(editing.value.id, data)
      objets.value = objets.value.map((o) => (o.id === maj.id ? maj : o))
    } else {
      objets.value.push(await objetsApi.creer(data))
    }
    formOpen.value = false
  } catch (e) {
    handleError(e)
  } finally {
    saving.value = false
  }
}

async function supprimer(objet: Objet) {
  if (!confirm(`Retirer « ${objet.nom} » du catalogue ?`)) return
  try {
    await objetsApi.supprimer(objet.id)
    objets.value = objets.value.filter((o) => o.id !== objet.id)
  } catch (e) {
    handleError(e)
  }
}

function ouvrirPanier() {
  erreurPanier.value = ''
  panierOpen.value = true
}

function cmdPannel() {
  mesCommandes.value = true
}

async function commander() {
  envoi.value = true
  erreurPanier.value = ''
  try {
    const commande = await commandesApi.creer(panier.versCommande())
    panier.vider()
    panierOpen.value = false
    succes.value = `Commande n°${commande.id} passée, le marchand prépare ton sac !`
    await charger()
  } catch (e) {
    if (e instanceof ApiError && e.status === 401) return handleError(e)
    erreurPanier.value =
      e instanceof ApiError && e.status === 409
        ? 'Stock insuffisant pour un des objets, ton panier a été mis à jour.'
        : 'La commande n’a pas pu être passée.'
    await charger()
  } finally {
    envoi.value = false
  }
}

onMounted(charger)
</script>

<template>
  <div class="catalogue">
    <AppHeader>
      <button v-if="!auth.isMarchand" class="catalogue__bouton-entete" @click="ouvrirPanier">
        <IconKnapsack class="catalogue__icone" />
        Panier
        <span v-if="panier.nombre > 0" class="catalogue__compteur">
          {{ panier.nombre }}
        </span>
      </button>

      <button v-if="!auth.isMarchand" class="catalogue__bouton-entete" @click="cmdPannel">
        Mes commandes
      </button>
    </AppHeader>

    <main class="catalogue__contenu">
      <div class="catalogue__entete">
        <div>
          <p class="catalogue__surtitre">L'échoppe</p>
          <h1 class="catalogue__titre">Catalogue</h1>
          <p v-if="!loading" class="catalogue__sous-titre">{{ objets.length }} objets</p>
        </div>
        <div class="catalogue__outils">
          <label class="catalogue__recherche">
            <IconSearch class="catalogue__recherche-icone" />
            <input v-model="recherche" type="search" placeholder="Rechercher…" />
          </label>
          <button v-if="auth.isMarchand" class="catalogue__nouveau" @click="ouvrir()">
            Nouvel objet
          </button>
        </div>
      </div>

      <div v-if="succes" role="status" class="catalogue__alerte catalogue__alerte--succes">
        <span>{{ succes }}</span>
        <button class="catalogue__alerte-bouton" @click="succes = ''">Fermer</button>
      </div>

      <div v-if="error" role="alert" class="catalogue__alerte catalogue__alerte--erreur">
        <span>{{ error }}</span>
        <button class="catalogue__alerte-bouton" @click="charger">Réessayer</button>
      </div>

      <div v-if="loading" class="catalogue__grille">
        <div v-for="i in 6" :key="i" class="catalogue__squelette" />
      </div>

      <div v-else-if="filtres.length === 0" class="catalogue__vide">
        <IconOpenChest class="catalogue__vide-icone" />
        <p class="catalogue__vide-titre">
          {{ recherche ? 'Rien ne correspond.' : 'Les étagères sont vides.' }}
        </p>
        <p class="catalogue__vide-texte">
          {{
            recherche
              ? 'Essaie un autre nom.'
              : auth.isMarchand
                ? 'Ajoute ton premier objet pour ouvrir boutique.'
                : 'Le marchand n’a encore rien mis en vente.'
          }}
        </p>
      </div>

      <div v-else class="catalogue__grille">
        <ObjetCard
          v-for="o in filtres"
          :key="o.id"
          :objet="o"
          :editable="auth.isMarchand"
          :commandable="!auth.isMarchand"
          :dans-panier="panier.quantiteDe(o.id)"
          @edit="ouvrir(o)"
          @remove="supprimer(o)"
          @ajouter="panier.ajouter(o)"
        />
      </div>
    </main>

    <ObjetForm
      :open="formOpen"
      :objet="editing"
      :saving="saving"
      @close="formOpen = false"
      @save="enregistrer"
    />

    <PanierModal
      :open="panierOpen"
      :envoi="envoi"
      :error="erreurPanier"
      @close="panierOpen = false"
      @commander="commander"
    />

    <MesCommandes :open="mesCommandes" @close="mesCommandes = false" />
  </div>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.catalogue {
  @apply min-h-screen bg-base-100;
}

/* Éléments */
.catalogue__bouton-entete {
  @apply btn btn-ghost btn-sm;
}

.catalogue__icone {
  @apply h-4 w-4;
}

.catalogue__compteur {
  @apply badge badge-sm badge-primary;
}

.catalogue__contenu {
  @apply mx-auto max-w-6xl px-6 py-12;
}

.catalogue__entete {
  @apply flex flex-col gap-6 sm:flex-row sm:items-end sm:justify-between;
}

.catalogue__surtitre {
  @apply text-xs font-medium tracking-[0.25em] text-secondary uppercase;
}

.catalogue__titre {
  @apply mt-1 font-medieval text-5xl;
}

.catalogue__sous-titre {
  @apply mt-2 text-sm text-base-content/60;
}

.catalogue__outils {
  @apply flex gap-3;
}

.catalogue__recherche {
  @apply input sm:w-64;
}

.catalogue__recherche-icone {
  @apply h-4 w-4 opacity-50;
}

.catalogue__nouveau {
  @apply btn shrink-0 btn-primary;
}

.catalogue__alerte {
  @apply alert mt-8 alert-soft;
}

.catalogue__alerte-bouton {
  @apply btn btn-ghost btn-sm;
}

.catalogue__grille {
  @apply mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-3;
}

.catalogue__squelette {
  @apply skeleton h-48 rounded-box;
}

.catalogue__vide {
  @apply mt-10 rounded-box border border-dashed border-base-300 py-20 text-center;
}

.catalogue__vide-icone {
  @apply mx-auto mb-4 h-12 w-12 text-base-content/30;
}

.catalogue__vide-titre {
  @apply font-medieval text-2xl;
}

.catalogue__vide-texte {
  @apply mt-2 text-sm text-base-content/60;
}

/* Modificateurs */
.catalogue__alerte--succes {
  @apply alert-success;
}

.catalogue__alerte--erreur {
  @apply alert-error;
}
</style>
