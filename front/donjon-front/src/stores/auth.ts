import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { Role } from '@/types/utilisateur'

const KEY = 'donjon.auth'
const ROLES_KEY = 'donjon.roles'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(sessionStorage.getItem(KEY))
  const username = ref<string | null>(
    token.value ? (atob(token.value).split(':')[0] ?? null) : null,
  )
  const roles = ref<Role[]>(JSON.parse(sessionStorage.getItem(ROLES_KEY) ?? '[]'))

  const isAuthenticated = computed(() => token.value !== null)
  // Seul le marchand peut créer, modifier ou supprimer des objets
  const isMarchand = computed(() => roles.value.includes('MARCHAND'))

  function login(user: string, password: string, userRoles: Role[]) {
    token.value = btoa(`${user}:${password}`)
    username.value = user
    roles.value = userRoles
    sessionStorage.setItem(KEY, token.value)
    sessionStorage.setItem(ROLES_KEY, JSON.stringify(userRoles))
  }

  function logout() {
    token.value = null
    username.value = null
    roles.value = []
    sessionStorage.removeItem(KEY)
    sessionStorage.removeItem(ROLES_KEY)
  }

  return { token, username, roles, isAuthenticated, isMarchand, login, logout }
})
