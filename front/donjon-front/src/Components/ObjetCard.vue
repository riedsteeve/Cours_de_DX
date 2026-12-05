<script setup lang="ts">
import { computed } from 'vue'
import type { Objet } from '@/types/objet'
import IconTwoCoins from '~icons/game-icons/two-coins'
import IconChest from '~icons/game-icons/locked-chest'
import IconQuill from '~icons/game-icons/quill-ink'
import IconTrash from '~icons/game-icons/trash-can'
import IconCart from '~icons/game-icons/shopping-cart'

// editable : le marchand peut modifier/supprimer
// commandable : l'aventurier peut ajouter au panier (dansPanier = quantité déjà prise)
const props = defineProps<{
  objet: Objet
  editable: boolean
  commandable: boolean
  dansPanier: number
}>()
defineEmits<{ edit: []; remove: []; ajouter: [] }>()

const plusDispo = computed(() => props.dansPanier >= props.objet.stock)

const stock = computed(() => {
  const s = props.objet.stock
  if (s === 0) return { text: 'Épuisé', cls: 'badge-error' }
  if (s < 5) return { text: `${s} restant${s > 1 ? 's' : ''}`, cls: 'badge-warning' }
  return { text: `${s} en stock`, cls: 'badge-ghost' }
})
</script>

<template>
  <article
    class="group card border border-base-300 bg-base-200 transition hover:-translate-y-0.5 hover:border-primary/40"
  >
    <div class="card-body">
      <div class="flex items-start justify-between gap-4">
        <h3 class="card-title font-medieval text-2xl font-normal">{{ objet.nom }}</h3>
        <span class="badge badge-sm shrink-0 gap-1" :class="stock.cls">
          <IconChest class="h-3 w-3" />
          {{ stock.text }}
        </span>
      </div>

      <p class="line-clamp-3 flex-1 text-sm leading-relaxed text-base-content/60">
        {{ objet.description || 'Aucune description.' }}
      </p>

      <div class="mt-4 flex items-end justify-between">
        <p class="flex items-center gap-2 font-medieval text-2xl text-primary">
          <IconTwoCoins class="h-5 w-5" />
          {{ objet.prix.toLocaleString('fr-FR') }}
          <span class="font-sans text-xs tracking-wide text-base-content/40 uppercase">po</span>
        </p>
        <div
          v-if="editable"
          class="flex gap-1 opacity-0 transition group-hover:opacity-100 focus-within:opacity-100"
        >
          <button class="btn btn-ghost btn-sm btn-square" title="Modifier" @click="$emit('edit')">
            <IconQuill class="h-4 w-4" />
          </button>
          <button
            class="btn btn-ghost btn-sm btn-square hover:text-error"
            title="Supprimer"
            @click="$emit('remove')"
          >
            <IconTrash class="h-4 w-4" />
          </button>
        </div>
        <button
          v-else-if="commandable"
          class="btn btn-sm btn-outline btn-primary"
          :disabled="plusDispo"
          @click="$emit('ajouter')"
        >
          <IconCart class="h-4 w-4" />
          {{ dansPanier > 0 ? `Dans le sac (${dansPanier})` : 'Ajouter' }}
        </button>
      </div>
    </div>
  </article>
</template>
