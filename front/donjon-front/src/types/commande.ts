import type { Objet } from '@/types/objet'

export type StatutCommande = 'EN_ATTENTE' | 'VALIDEE' | 'LIVREE' | 'ANNULEE'

export interface LigneCommande {
  id: number
  quantite: number
  prixUnitaire: number
  objet: Objet
}

export interface Commande {
  id: number
  dateCreation: string
  statut: StatutCommande
  nomAventurier: string
  total: number
  lignes: LigneCommande[]
}

// Ce que l'API attend pour créer une commande : l'id de l'objet et la quantité
export interface CommandeInput {
  lignes: { objet: { id: number }; quantite: number }[]
}

// Libellé et couleur DaisyUI de chaque statut (page marchand et « Mes commandes »)
export const STATUTS: Record<StatutCommande, { text: string; cls: string }> = {
  EN_ATTENTE: { text: 'En attente', cls: 'badge-warning' },
  VALIDEE: { text: 'Validée', cls: 'badge-info' },
  LIVREE: { text: 'Livrée', cls: 'badge-success' },
  ANNULEE: { text: 'Annulée', cls: 'badge-error' },
}
