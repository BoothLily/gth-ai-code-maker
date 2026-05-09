import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/pages/HomeView.vue'
import UserLoginPage from '@/pages/user/UserLoginPage.vue'
import UserRegisterPage from '@/pages/user/UserRegisterPage.vue'
import UserProfileEditPage from '@/pages/user/UserProfileEditPage.vue'
import UserAddPage from '@/pages/user/UserAddPage.vue'
import UserManagePage from '@/pages/admin/UserManagePage.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
  {
    path: '/',
    name: '主页',
    component: HomeView,
  },
  {
    path: '/user/login',
    name: '用户登录',
    component: UserLoginPage,
  },
  {
    path: '/user/register',
    name: '用户注册',
    component: UserRegisterPage,
  },
  {
    path: '/user/profile/edit',
    name: '编辑个人信息',
    component: UserProfileEditPage,
  },
  {
    path: '/admin/user/add',
    name: '新增用户',
    component: UserAddPage,
  },
  {
    path: '/admin/user/:id/edit',
    name: '编辑用户信息',
    component: UserProfileEditPage,
  },
  {
    path: '/admin/userManage',
    name: '用户管理',
    component: UserManagePage,
  },
],

})

export default router
