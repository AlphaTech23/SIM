import type { RouteRecordRaw } from 'vue-router'

const evenementsStatutRoutes: Array<RouteRecordRaw> = [
  {
    path: 'evenementsStatuts',
    name: 'evenementsStatutlistview',
    component: () => import('@/views/evenementsStatut/EvenementsStatutListView.vue'),
    
  },
  {
    path: 'evenementsStatuts/:id',
    name: 'evenementsStatutdetailsview',
    component: () => import('@/views/evenementsStatut/EvenementsStatutDetailsView.vue'),
    
  },
  {
    path: 'evenementsStatuts/update/:id',
    name: 'evenementsStatutupdateview',
    component: () => import('@/views/evenementsStatut/EvenementsStatutUpdateView.vue'),
  },
  {
    path: 'evenementsStatuts/create',
    name: 'evenementsStatutcreateview',
    component: () => import('@/views/evenementsStatut/EvenementsStatutCreateView.vue'),
  },
]

export default evenementsStatutRoutes
