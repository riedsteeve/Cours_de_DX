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
  <main class="accueil">
    <div class="accueil__contenu">
      <div class="accueil__entete">
        <IconDungeonGate class="accueil__logo" />
        <h1 class="accueil__titre">Donjon Marchand</h1>
        <p class="accueil__sous-titre">Bienvenue, voyageur. Identifie-toi pour ouvrir l'échoppe.</p>
      </div>

      <form class="accueil__formulaire" @submit.prevent="submit">
        <fieldset class="accueil__champ">
          <legend class="accueil__label">Nom de l'utilisateur</legend>
          <input v-model="username" class="accueil__input" autocomplete="username" required />
        </fieldset>
        <fieldset class="accueil__champ">
          <legend class="accueil__label">Mot de passe</legend>
          <input
            v-model="password"
            type="password"
            class="accueil__input"
            autocomplete="current-password"
            required
          />
        </fieldset>

        <p v-if="error" class="accueil__erreur">{{ error }}</p>

        <button type="submit" class="accueil__bouton" :disabled="loading">
          <span v-if="loading" class="accueil__chargement" />
          {{ loading ? 'Ouverture…' : 'Entrer' }}
        </button>
      </form>
    </div>
  </main>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.accueil {
  @apply flex min-h-screen items-center justify-center bg-base-100 px-6;
}

/* Éléments */
.accueil__contenu {
  @apply w-full max-w-sm;
}

.accueil__entete {
  @apply mb-10 text-center;
}

.accueil__logo {
  @apply mx-auto mb-5 h-14 w-14 text-primary;
}

.accueil__titre {
  @apply font-medieval text-5xl text-primary;
}

.accueil__sous-titre {
  @apply mt-3 text-sm text-base-content/60;
}

.accueil__formulaire {
  @apply space-y-2;
}

.accueil__champ {
  @apply fieldset;
}

.accueil__label {
  @apply fieldset-legend;
}

.accueil__input {
  @apply input w-full;
}

.accueil__erreur {
  @apply text-sm text-error;
}

.accueil__bouton {
  @apply btn mt-4 w-full btn-primary;
}

.accueil__chargement {
  @apply loading loading-sm loading-spinner;
}
</style>
