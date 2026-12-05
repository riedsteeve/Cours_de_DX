import { useAuthStore } from '@/stores/auth'
import type { Objet, ObjetInput } from '@/types/objet'
import type { Utilisateur } from '@/types/utilisateur'
import type { Commande, CommandeInput, StatutCommande } from '@/types/commande'

export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message)
  }
}

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const auth = token ?? useAuthStore().token
  const res = await fetch(`/api${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(auth ? { Authorization: `Basic ${auth}` } : {}),
      ...init.headers,
    },
  })

  if (res.status === 401) {
    useAuthStore().logout()
    throw new ApiError(401, 'Identifiants invalides')
  }
  if (!res.ok) throw new ApiError(res.status, `Erreur ${res.status}`)
  if (res.status === 204) return undefined as T
  return res.json() as Promise<T>
}

export const utilisateurApi = {
  // Vérifie les identifiants et récupère les rôles de l'utilisateur
  verifier: (token: string) => request<Utilisateur>('/utilisateur', {}, token),
}

export const objetsApi = {
  lister: () => request<Objet[]>('/objets'),
  creer: (o: ObjetInput) => request<Objet>('/objets', { method: 'POST', body: JSON.stringify(o) }),
  modifier: (id: number, o: ObjetInput) =>
    request<Objet>(`/objets/${id}`, { method: 'PUT', body: JSON.stringify(o) }),
  supprimer: (id: number) => request<void>(`/objets/${id}`, { method: 'DELETE' }),
}

export const commandesApi = {
  creer: (c: CommandeInput) =>
    request<Commande>('/commandes', { method: 'POST', body: JSON.stringify(c) }),
  lister: () => request<Commande[]>('/commandes'),
  // Commandes de l'aventurier connecté
  mesCommandes: () => request<Commande[]>('/commandes/mes-commandes'),
  // Valider (EN_ATTENTE → VALIDEE) ou livrer (VALIDEE → LIVREE)
  changerStatut: (id: number, statut: StatutCommande) =>
    request<Commande>(`/commandes/${id}/statut?nouveauStatut=${statut}`, { method: 'PUT' }),
  // Toujours annuler par ici : c'est la seule route qui remet les objets en stock
  annuler: (id: number) => request<Commande>(`/commandes/${id}/annulation`, { method: 'PUT' }),
}
