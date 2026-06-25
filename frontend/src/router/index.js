import { createRouter, createWebHashHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import CompilerView from '@/views/CompilerView.vue'

const routes = [
  { path: '/', name: 'home', component: HomeView },
  { path: '/compiler', name: 'compiler', component: CompilerView },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

export default router
