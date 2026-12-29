import type { RouteRecordRaw } from 'vue-router'

const statutEvenementRoutes: Array<RouteRecordRaw> = [
  {
    path: 'statutEvenements',
    name: 'statutEvenementlistview',
    component: () => import('@/views/statutEvenement/StatutEvenementListView.vue'),
    
  },
  {
    path: 'statutEvenements/:id',
    name: 'statutEvenementdetailsview',
    component: () => import('@/views/statutEvenement/StatutEvenementDetailsView.vue'),
    
  },
  {
    path: 'statutEvenements/update/:id',
    name: 'statutEvenementupdateview',
    component: () => import('@/views/statutEvenement/StatutEvenementUpdateView.vue'),
  },
  {
    path: 'statutEvenements/create',
    name: 'statutEvenementcreateview',
    component: () => import('@/views/statutEvenement/StatutEvenementCreateView.vue'),
  },
]

export default statutEvenementRoutes
