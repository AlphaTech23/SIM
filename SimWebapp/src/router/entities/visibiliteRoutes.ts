import type { RouteRecordRaw } from 'vue-router'

const visibiliteRoutes: Array<RouteRecordRaw> = [
  {
    path: 'visibilites',
    name: 'visibilitelistview',
    component: () => import('@/views/visibilite/VisibiliteListView.vue'),
    
  },
  {
    path: 'visibilites/:id',
    name: 'visibilitedetailsview',
    component: () => import('@/views/visibilite/VisibiliteDetailsView.vue'),
    
  },
  {
    path: 'visibilites/update/:id',
    name: 'visibiliteupdateview',
    component: () => import('@/views/visibilite/VisibiliteUpdateView.vue'),
  },
  {
    path: 'visibilites/create',
    name: 'visibilitecreateview',
    component: () => import('@/views/visibilite/VisibiliteCreateView.vue'),
  },
]

export default visibiliteRoutes
