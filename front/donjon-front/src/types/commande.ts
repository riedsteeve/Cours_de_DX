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

// Libellé et modificateur BEM de chaque statut (ex. commandes__statut--en-attente)
export const STATUTS: Record<StatutCommande, { text: string; modificateur: string }> = {
  EN_ATTENTE: { text: 'En attente', modificateur: 'en-attente' },
  VALIDEE: { text: 'Validée', modificateur: 'validee' },
  LIVREE: { text: 'Livrée', modificateur: 'livree' },
  ANNULEE: { text: 'Annulée', modificateur: 'annulee' },
}
