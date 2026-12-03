import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from './views/Dashboard.vue'
import Holdings from './views/Holdings.vue'
import Transactions from './views/Transactions.vue'
import Assets from './views/Assets.vue'
import Accounts from './views/Accounts.vue'
import Prices from './views/Prices.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: Dashboard },
    { path: '/holdings', name: 'holdings', component: Holdings },
    { path: '/transactions', name: 'transactions', component: Transactions },
    { path: '/assets', name: 'assets', component: Assets },
    { path: '/accounts', name: 'accounts', component: Accounts },
    { path: '/prices', name: 'prices', component: Prices }
  ]
})
