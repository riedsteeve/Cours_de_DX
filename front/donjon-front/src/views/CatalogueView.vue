<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { objetsApi, ApiError } from '@/api/client'
import type { Objet, ObjetInput } from '@/types/objet'
import ObjetCard from '@/Components/ObjetCard.vue'
import ObjetForm from '@/Components/ObjetForm.vue'
import IconTorch from '~icons/game-icons/torch'
import IconSearch from '~icons/game-icons/magnifying-glass'
import IconExit from '~icons/game-icons/exit-door'
import IconOpenChest from '~icons/game-icons/open-chest'

const auth = useAuthStore()
const router = useRouter()

const objets = ref<Objet[]>([])
const loading = ref(true)
const error = ref('')
const recherche = ref('')

const formOpen = ref(false)
const editing = ref<Objet | null>(null)
const saving = ref(false)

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

function deconnexion() {
  auth.logout()
  router.push({ name: 'acceuil' })
}

onMounted(charger)
</script>

<template>
  <div class="min-h-screen bg-base-100">
    <header class="sticky top-0 z-10 border-b border-base-300 bg-base-100/80 backdrop-blur">
      <div class="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
        <span class="flex items-center gap-2 font-medieval text-xl text-primary">
          <IconTorch class="h-5 w-5" />
          Donjon Marchand
        </span>
        <div class="flex items-center gap-3 text-sm">
          <span class="hidden text-base-content/60 sm:inline">{{ auth.username }}</span>
          <button class="btn btn-ghost btn-sm" @click="deconnexion">
            <IconExit class="h-4 w-4" />
            Quitter
          </button>
        </div>
      </div>
    </header>

    <main class="mx-auto max-w-6xl px-6 py-12">
      <div class="flex flex-col gap-6 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p class="text-xs font-medium tracking-[0.25em] text-secondary uppercase">L'échoppe</p>
          <h1 class="mt-1 font-medieval text-5xl">Catalogue</h1>
          <p v-if="!loading" class="mt-2 text-sm text-base-content/60">
            {{ objets.length }} objets
          </p>
        </div>
        <div class="flex gap-3">
          <label class="input sm:w-64">
            <IconSearch class="h-4 w-4 opacity-50" />
            <input v-model="recherche" type="search" placeholder="Rechercher…" />
          </label>
          <button class="btn btn-primary shrink-0" @click="ouvrir()">Nouvel objet</button>
        </div>
      </div>

      <div v-if="error" role="alert" class="alert alert-error alert-soft mt-8">
        <span>{{ error }}</span>
        <button class="btn btn-sm btn-ghost" @click="charger">Réessayer</button>
      </div>

      <div v-if="loading" class="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        <div v-for="i in 6" :key="i" class="skeleton h-48 rounded-box" />
      </div>

      <div
        v-else-if="filtres.length === 0"
        class="mt-10 rounded-box border border-dashed border-base-300 py-20 text-center"
      >
        <IconOpenChest class="mx-auto mb-4 h-12 w-12 text-base-content/30" />
        <p class="font-medieval text-2xl">
          {{ recherche ? 'Rien ne correspond.' : 'Les étagères sont vides.' }}
        </p>
        <p class="mt-2 text-sm text-base-content/60">
          {{ recherche ? 'Essaie un autre nom.' : 'Ajoute ton premier objet pour ouvrir boutique.' }}
        </p>
      </div>

      <div v-else class="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        <ObjetCard
          v-for="o in filtres"
          :key="o.id"
          :objet="o"
          @edit="ouvrir(o)"
          @remove="supprimer(o)"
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
  </div>
</template>
