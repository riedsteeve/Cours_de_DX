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
  <header class="sticky top-0 z-10 border-b border-base-300 bg-base-100/80 backdrop-blur">
    <div class="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
      <div class="flex items-center gap-6">
        <span class="flex items-center gap-2 font-medieval text-xl text-primary">
          <IconTorch class="h-5 w-5" />
          Donjon Marchand
        </span>
        <!-- Navigation visible uniquement pour le marchand : l'aventurier n'a que le catalogue -->
        <nav v-if="auth.isMarchand" class="flex gap-1 text-sm">
          <RouterLink
            :to="{ name: 'catalogue' }"
            class="btn btn-ghost btn-sm"
            active-class="text-primary"
          >
            Catalogue
          </RouterLink>
          <RouterLink
            :to="{ name: 'commandes' }"
            class="btn btn-ghost btn-sm"
            active-class="text-primary"
          >
            Commandes
          </RouterLink>
        </nav>
      </div>
      <div class="flex items-center gap-3 text-sm">
        <slot />
        <span class="hidden text-base-content/60 sm:inline">{{ auth.username }}</span>
        <button class="btn btn-ghost btn-sm" @click="deconnexion">
          <IconExit class="h-4 w-4" />
          Quitter
        </button>
      </div>
    </div>
  </header>
</template>
