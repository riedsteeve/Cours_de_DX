import { createRouter, createWebHistory } from 'vue-router'
import acceuil from '../Components/acceuil.vue'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'acceuil',
      component: acceuil,
    },
    {
      path: '/catalogue',
      name: 'catalogue',
      component: () => import('../views/CatalogueView.vue'),
      meta: { requiresAuth: true },
    },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) return { name: 'acceuil' }
  if (to.name === 'acceuil' && auth.isAuthenticated) return { name: 'catalogue' }
})

export default router
