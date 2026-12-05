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

// etat = modificateur BEM du badge : objet-card__stock--epuise | --faible | --normal
const stock = computed(() => {
  const s = props.objet.stock
  if (s === 0) return { text: 'Épuisé', etat: 'epuise' }
  if (s < 5) return { text: `${s} restant${s > 1 ? 's' : ''}`, etat: 'faible' }
  // Séparateur de milliers (1 500 000) comme pour le prix
  return { text: `${s.toLocaleString('fr-FR')} en stock`, etat: 'normal' }
})
</script>

<template>
  <article class="objet-card">
    <div class="objet-card__corps">
      <div class="objet-card__entete">
        <h3 class="objet-card__titre">{{ objet.nom }}</h3>
        <span
          class="objet-card__stock"
          :class="`objet-card__stock--${stock.etat}`"
          :title="stock.text"
        >
          <IconChest class="objet-card__stock-icone" />
          <span class="objet-card__stock-texte">{{ stock.text }}</span>
        </span>
      </div>

      <p class="objet-card__description">
        {{ objet.description || 'Aucune description.' }}
      </p>

      <div class="objet-card__pied">
        <p class="objet-card__prix">
          <IconTwoCoins class="objet-card__prix-icone" />
          {{ objet.prix.toLocaleString('fr-FR') }}
          <span class="objet-card__devise">po</span>
        </p>
        <div v-if="editable" class="objet-card__actions">
          <button class="objet-card__action" title="Modifier" @click="$emit('edit')">
            <IconQuill class="objet-card__action-icone" />
          </button>
          <button
            class="objet-card__action objet-card__action--supprimer"
            title="Supprimer"
            @click="$emit('remove')"
          >
            <IconTrash class="objet-card__action-icone" />
          </button>
        </div>
        <button
          v-else-if="commandable"
          class="objet-card__ajouter"
          :disabled="plusDispo"
          @click="$emit('ajouter')"
        >
          <IconCart class="objet-card__action-icone" />
          {{ dansPanier > 0 ? `Dans le sac (${dansPanier})` : 'Ajouter' }}
        </button>
      </div>
    </div>
  </article>
</template>

<style scoped>
@reference "../assets/main.css";

/* Bloc */
.objet-card {
  @apply card border border-base-300 bg-base-200 transition hover:-translate-y-0.5 hover:border-primary/40;
}

/* Éléments */
.objet-card__corps {
  @apply card-body;
}

.objet-card__entete {
  @apply flex items-start justify-between gap-4;
}

/* min-w-0 + break-words : le titre passe à la ligne au lieu de pousser le badge hors de la carte */
.objet-card__titre {
  @apply card-title min-w-0 font-medieval text-2xl font-normal break-words;
}

/* Le badge garde sa taille mais ne dépasse jamais la carte (texte tronqué en dernier recours) */
.objet-card__stock {
  @apply badge badge-sm max-w-full shrink-0 gap-1 whitespace-nowrap;
}

.objet-card__stock-icone {
  @apply h-3 w-3 shrink-0;
}

.objet-card__stock-texte {
  @apply truncate;
}

.objet-card__description {
  @apply line-clamp-3 flex-1 text-sm leading-relaxed text-base-content/60;
}

.objet-card__pied {
  @apply mt-4 flex items-end justify-between;
}

.objet-card__prix {
  @apply flex items-center gap-2 font-medieval text-2xl text-primary;
}

.objet-card__prix-icone {
  @apply h-5 w-5;
}

.objet-card__devise {
  @apply font-sans text-xs tracking-wide text-base-content/40 uppercase;
}

/* Boutons du marchand : cachés, visibles au survol de la carte ou au focus clavier */
.objet-card__actions {
  @apply flex gap-1 opacity-0 transition focus-within:opacity-100;
}

.objet-card:hover .objet-card__actions {
  @apply opacity-100;
}

.objet-card__action {
  @apply btn btn-square btn-ghost btn-sm;
}

.objet-card__action-icone {
  @apply h-4 w-4;
}

.objet-card__ajouter {
  @apply btn btn-outline btn-sm btn-primary;
}

/* Modificateurs */
.objet-card__stock--epuise {
  @apply badge-error;
}

.objet-card__stock--faible {
  @apply badge-warning;
}

.objet-card__stock--normal {
  @apply badge-ghost;
}

.objet-card__action--supprimer {
  @apply hover:text-error;
}
</style>
