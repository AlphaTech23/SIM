import type { RouteRecordRaw } from 'vue-router'

const evenementRoutes: Array<RouteRecordRaw> = [
  {
    path: 'evenements',
    name: 'evenementlistview',
    component: () => import('@/views/evenement/EvenementListView.vue'),
    
  },
  {
    path: 'evenements/:id',
    name: 'evenementdetailsview',
    component: () => import('@/views/evenement/EvenementDetailsView.vue'),
    
  },
  {
    path: 'evenements/update/:id',
    name: 'evenementupdateview',
    component: () => import('@/views/evenement/EvenementUpdateView.vue'),
  },
  {
    path: 'evenements/create',
    name: 'evenementcreateview',
    component: () => import('@/views/evenement/EvenementCreateView.vue'),
  },
]

export default evenementRoutes
