import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

const KEY = 'donjon.auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(sessionStorage.getItem(KEY))
  const username = ref<string | null>(token.value ? atob(token.value).split(':')[0] ?? null : null)

  const isAuthenticated = computed(() => token.value !== null)

  function login(user: string, password: string) {
    token.value = btoa(`${user}:${password}`)
    username.value = user
    sessionStorage.setItem(KEY, token.value)
  }

  function logout() {
    token.value = null
    username.value = null
    sessionStorage.removeItem(KEY)
  }

  return { token, username, isAuthenticated, login, logout }
})
