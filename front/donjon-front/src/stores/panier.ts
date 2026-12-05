import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { Objet } from '@/types/objet'
import type { CommandeInput } from '@/types/commande'

export interface LignePanier {
  objet: Objet
  quantite: number
}

export const usePanierStore = defineStore('panier', () => {
  const lignes = ref<LignePanier[]>([])

  const nombre = computed(() => lignes.value.reduce((n, l) => n + l.quantite, 0))
  const total = computed(() => lignes.value.reduce((t, l) => t + l.quantite * l.objet.prix, 0))

  function quantiteDe(objetId: number) {
    return lignes.value.find((l) => l.objet.id === objetId)?.quantite ?? 0
  }

  // Ajoute une unité, sans jamais dépasser le stock de l'objet
  function ajouter(objet: Objet) {
    const ligne = lignes.value.find((l) => l.objet.id === objet.id)
    if (!ligne) {
      if (objet.stock > 0) lignes.value.push({ objet, quantite: 1 })
    } else if (ligne.quantite < objet.stock) {
      ligne.quantite++
    }
  }

  function modifier(objetId: number, quantite: number) {
    const ligne = lignes.value.find((l) => l.objet.id === objetId)
    if (!ligne) return
    if (quantite <= 0) return retirer(objetId)
    ligne.quantite = Math.min(quantite, ligne.objet.stock)
  }

  function retirer(objetId: number) {
    lignes.value = lignes.value.filter((l) => l.objet.id !== objetId)
  }

  function vider() {
    lignes.value = []
  }

  // Après un rechargement du catalogue : met à jour prix/stock et retire ce qui n'est plus dispo
  function synchroniser(objets: Objet[]) {
    lignes.value = lignes.value.flatMap((l) => {
      const objet = objets.find((o) => o.id === l.objet.id)
      if (!objet || objet.stock === 0) return []
      return [{ objet, quantite: Math.min(l.quantite, objet.stock) }]
    })
  }

  function versCommande(): CommandeInput {
    return {
      lignes: lignes.value.map((l) => ({ objet: { id: l.objet.id }, quantite: l.quantite })),
    }
  }

  return {
    lignes,
    nombre,
    total,
    quantiteDe,
    ajouter,
    modifier,
    retirer,
    vider,
    synchroniser,
    versCommande,
  }
})
