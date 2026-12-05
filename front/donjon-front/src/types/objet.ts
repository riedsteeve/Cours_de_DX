export interface Objet {
  id: number
  nom: string
  description: string | null
  prix: number
  stock: number
}

export type ObjetInput = Omit<Objet, 'id'>
