import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import ProjectsView from '../views/ProjectsView.vue';
import ProjectDetailView from '../views/ProjectDetailView.vue';
import MasterDataView from '../views/MasterDataView.vue';
import ContractsView from '../views/ContractsView.vue';
import ReportsView from '../views/ReportsView.vue';
import SearchView from '../views/SearchView.vue';
import { getToken } from '../api/client';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      component: LoginView,
      meta: { hideNav: true },
    },
    {
      path: '/',
      redirect: '/projects',
    },
    {
      path: '/projects',
      component: ProjectsView,
    },
    {
      path: '/master',
      component: MasterDataView,
    },
    {
      path: '/contracts',
      component: ContractsView,
    },
    {
      path: '/reports',
      component: ReportsView,
    },
    {
      path: '/search',
      component: SearchView,
    },
    {
      path: '/projects/:id',
      component: ProjectDetailView,
    },
  ],
});

router.beforeEach((to) => {
  if (to.path === '/login') {
    return true;
  }
  if (!getToken()) {
    return '/login';
  }
  return true;
});

export default router;
