import type { RouteRecordRaw } from 'vue-router'

const inscriptionEvenementRoutes: Array<RouteRecordRaw> = [
  {
    path: 'inscriptionEvenements',
    name: 'inscriptionEvenementlistview',
    component: () => import('@/views/inscriptionEvenement/InscriptionEvenementListView.vue'),
    
  },
  {
    path: 'inscriptionEvenements/:id',
    name: 'inscriptionEvenementdetailsview',
    component: () => import('@/views/inscriptionEvenement/InscriptionEvenementDetailsView.vue'),
    
  },
  {
    path: 'inscriptionEvenements/update/:id',
    name: 'inscriptionEvenementupdateview',
    component: () => import('@/views/inscriptionEvenement/InscriptionEvenementUpdateView.vue'),
  },
  {
    path: 'inscriptionEvenements/create',
    name: 'inscriptionEvenementcreateview',
    component: () => import('@/views/inscriptionEvenement/InscriptionEvenementCreateView.vue'),
  },
]

export default inscriptionEvenementRoutes
