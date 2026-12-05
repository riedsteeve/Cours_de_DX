<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { utilisateurApi, ApiError } from '@/api/client'
import IconDungeonGate from '~icons/game-icons/dungeon-gate'

const auth = useAuthStore()
const router = useRouter()

const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const utilisateur = await utilisateurApi.verifier(btoa(`${username.value}:${password.value}`))
    auth.login(username.value, password.value, utilisateur.roles)
    router.push({ name: 'catalogue' })
  } catch (e) {
    error.value =
      e instanceof ApiError && e.status === 401
        ? 'Identifiants incorrects.'
        : 'Impossible de joindre le serveur.'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="flex min-h-screen items-center justify-center bg-base-100 px-6">
    <div class="w-full max-w-sm">
      <div class="mb-10 text-center">
        <IconDungeonGate class="mx-auto mb-5 h-14 w-14 text-primary" />
        <h1 class="font-medieval text-5xl text-primary">Donjon Marchand</h1>
        <p class="mt-3 text-sm text-base-content/60">
          Bienvenue, voyageur. Identifie-toi pour ouvrir l'échoppe.
        </p>
      </div>

      <form class="space-y-2" @submit.prevent="submit">
        <fieldset class="fieldset">
          <legend class="fieldset-legend">Nom du marchand</legend>
          <input v-model="username" class="input w-full" autocomplete="username" required />
        </fieldset>
        <fieldset class="fieldset">
          <legend class="fieldset-legend">Mot de passe</legend>
          <input
            v-model="password"
            type="password"
            class="input w-full"
            autocomplete="current-password"
            required
          />
        </fieldset>

        <p v-if="error" class="text-sm text-error">{{ error }}</p>

        <button type="submit" class="btn btn-primary mt-4 w-full" :disabled="loading">
          <span v-if="loading" class="loading loading-spinner loading-sm" />
          {{ loading ? 'Ouverture…' : 'Entrer' }}
        </button>
      </form>
    </div>
  </main>
</template>
