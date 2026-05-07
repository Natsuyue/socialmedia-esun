import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue' // 1. 引入註冊頁
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'login', component: LoginView },
    { path: '/register', name: 'register', component: RegisterView }, // 2. 新增路徑
    { 
      path: '/', 
      name: 'home', 
      component: HomeView,
      beforeEnter: (to, from, next) => {
        if (!localStorage.getItem('jwtToken')) next('/login');
        else next();
      }
    }
  ]
})

export default router