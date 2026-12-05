import { useAuthStore } from '@/stores/auth'
import type { Objet, ObjetInput } from '@/types/objet'
import type { Utilisateur } from '@/types/utilisateur'
import type { Commande, CommandeInput } from '@/types/commande'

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
  supprimer: (id: number) => request<void>(`/commandes/${id}`, { method: 'DELETE' }),
}
