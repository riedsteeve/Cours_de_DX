<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { usePanierStore } from '@/stores/panier'
import IconTorch from '~icons/game-icons/torch'
import IconExit from '~icons/game-icons/exit-door'

const auth = useAuthStore()
const panier = usePanierStore()
const router = useRouter()

function deconnexion() {
  panier.vider()
  auth.logout()
  router.push({ name: 'acceuil' })
}
</script>

<template>
  <header class="app-header">
    <div class="app-header__contenu">
      <div class="app-header__gauche">
        <span class="app-header__logo">
          <IconTorch class="app-header__logo-icone" />
          Donjon Marchand
        </span>
        <!-- Navigation visible uniquement pour le marchand : l'aventurier n'a que le catalogue -->
        <nav v-if="auth.isMarchand" class="app-header__nav">
          <RouterLink
            :to="{ name: 'catalogue' }"
            class="app-header__lien"
            active-class="app-header__lien--actif"
          >
            Catalogue
          </RouterLink>
          <RouterLink
            :to="{ name: 'commandes' }"
            class="app-header__lien"
            active-class="app-header__lien--actif"
          >
            Commandes
          </RouterLink>
        </nav>
      </div>
      <div class="app-header__droite">
        <slot />
        <span class="app-header__utilisateur">{{ auth.username }}</span>
        <button class="app-header__quitter" @click="deconnexion">
          <IconExit class="app-header__quitter-icone" />
          Quitter
        </button>
      </div>
    </div>
  </header>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.app-header {
  @apply sticky top-0 z-10 border-b border-base-300 bg-base-100/80 backdrop-blur;
}

/* Éléments */
.app-header__contenu {
  @apply mx-auto flex h-16 max-w-6xl items-center justify-between px-6;
}

.app-header__gauche {
  @apply flex items-center gap-6;
}

.app-header__logo {
  @apply flex items-center gap-2 font-medieval text-xl text-primary;
}

.app-header__logo-icone {
  @apply h-5 w-5;
}

.app-header__nav {
  @apply flex gap-1 text-sm;
}

.app-header__lien {
  @apply btn btn-ghost btn-sm;
}

.app-header__droite {
  @apply flex items-center gap-3 text-sm;
}

.app-header__utilisateur {
  @apply hidden text-base-content/60 sm:inline;
}

.app-header__quitter {
  @apply btn btn-ghost btn-sm;
}

.app-header__quitter-icone {
  @apply h-4 w-4;
}

/* Modificateurs */
.app-header__lien--actif {
  @apply text-primary;
}
</style>
