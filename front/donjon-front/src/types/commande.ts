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
  lignes: LigneCommande[]
}

// Ce que l'API attend pour créer une commande : l'id de l'objet et la quantité
export interface CommandeInput {
  lignes: { objet: { id: number }; quantite: number }[]
}
