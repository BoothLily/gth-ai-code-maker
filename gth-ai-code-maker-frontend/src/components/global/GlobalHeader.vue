<template>
  <a-layout-header class="header">
    <a-row :wrap="false">
      <!-- 左侧：Logo和标题 -->
      <a-col flex="200px">
        <RouterLink to="/">
          <div class="header-left">
            <img class="logo" src="@/assets/logo.png" alt="Logo" />
            <h1 class="site-title">AI应用生成平台</h1>
          </div>
        </RouterLink>
      </a-col>
      <!-- 中间：导航菜单 -->
      <a-col flex="auto">
        <a-menu v-model:selectedKeys="selectedKeys" mode="horizontal" :items="menuItems" @click="handleMenuClick" />
      </a-col>
      <!-- 右侧：用户操作区域 -->
      <a-col>
        <div class="user-login-status">
          <div v-if="loginUserStore.loginUser.id">
            <a-dropdown overlay-class-name="global-header-dropdown">
              <a-space>
                <a-avatar :src="loginUserStore.loginUser.userAvatar" />
                {{ loginUserStore.loginUser.userName ?? '无名' }}
              </a-space>
              <template #overlay>
                <a-menu>
                  <a-menu-item key="profile" @click="goToProfileEdit">
                    <UserOutlined />
                    修改个人信息
                  </a-menu-item>
                  <a-menu-item key="logout" @click="doLogout">
                    <LogoutOutlined />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else>
            <a-button type="primary" href="/user/login">登录</a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </a-layout-header>
</template>

<script setup lang="ts">
import { computed, h, ref } from 'vue'
import { useRouter } from 'vue-router'
import { type MenuProps, message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout } from '@/api/userController.ts'
import { LogoutOutlined, HomeOutlined, UserOutlined } from '@ant-design/icons-vue'

const loginUserStore = useLoginUserStore()
const router = useRouter()
// 当前选中菜单
const selectedKeys = ref<string[]>(['/'])
// 监听路由变化，更新当前选中菜单
router.afterEach((to, from, next) => {
  selectedKeys.value = [to.path]
})

// 菜单配置项
const originItems = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '主页',
    title: '主页',
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: '/admin/appManage',
    label: '应用管理',
    title: '应用管理',
  },
]

// 过滤菜单项
const filterMenus = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    const menuKey = menu?.key as string
    if (menuKey?.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true
  })
}

// 展示在菜单的路由数组
const menuItems = computed<MenuProps['items']>(() => filterMenus(originItems))

// 处理菜单点击
const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  selectedKeys.value = [key]
  // 跳转到对应页面
  if (key.startsWith('/')) {
    router.push(key)
  }
}

// 修改个人信息
const goToProfileEdit = () => {
  router.push('/user/profile')
}

// 退出登录
const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
.header {
  --gh-sky: #7dd3fc;
  --gh-mint: #6ee7b7;
  --gh-teal: #2a8f9c;
  --gh-teal-soft: #4a9fad;
  --gh-text: #2a7a87;
  --gh-text-muted: #5a9aa6;
  --gh-border: rgba(125, 211, 252, 0.4);

  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px !important;
  line-height: normal;
  padding: 0 28px !important;
  background: linear-gradient(
    180deg,
    rgba(255, 255, 255, 0.92) 0%,
    rgba(240, 249, 255, 0.88) 100%
  ) !important;
  backdrop-filter: blur(16px) saturate(1.2);
  border-bottom: 1px solid rgba(186, 230, 253, 0.65);
  box-shadow: 0 4px 24px rgba(56, 189, 248, 0.08);
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
}

.header :deep(.ant-row) {
  height: 64px;
  align-items: center;
}

.header :deep(.ant-col) {
  display: flex;
  align-items: center;
  line-height: normal;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  transition: opacity 0.2s ease;
}

.header-left:hover {
  opacity: 0.92;
}

.logo {
  height: 42px;
  width: 42px;
  border-radius: 12px;
  padding: 4px;
  background: linear-gradient(145deg, rgba(224, 242, 254, 0.9), rgba(209, 250, 229, 0.85));
  box-shadow: 0 2px 10px rgba(56, 189, 248, 0.12);
  object-fit: contain;
}

.site-title {
  margin: 0;
  line-height: 1.35;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 0.03em;
  white-space: nowrap;
  background: linear-gradient(120deg, #0d9488 0%, #0891b2 45%, #38bdf8 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 水平导航菜单 */
.header :deep(.ant-menu-horizontal) {
  border-bottom: none !important;
  background: transparent !important;
  line-height: 62px;
  justify-content: center;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu) {
  top: 0;
  padding-inline: 20px;
  color: var(--gh-teal-soft) !important;
  font-weight: 500;
  letter-spacing: 0.02em;
  transition:
    color 0.2s ease,
    background 0.2s ease;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item::after),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu::after) {
  border-bottom: 3px solid transparent !important;
  border-radius: 3px 3px 0 0;
  inset-inline: 16px !important;
  transition: border-color 0.25s ease;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item:hover),
.header :deep(.ant-menu-horizontal > .ant-menu-submenu:hover) {
  color: var(--gh-teal) !important;
  background: rgba(224, 242, 254, 0.45) !important;
  border-radius: 10px 10px 0 0;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item:hover::after),
.header :deep(.ant-menu-horizontal > .ant-menu-item-selected::after) {
  border-bottom-color: transparent !important;
}

.header :deep(.ant-menu-horizontal > .ant-menu-item-selected) {
  color: var(--gh-teal) !important;
  font-weight: 600;
  background: rgba(224, 242, 254, 0.55) !important;
  border-radius: 10px 10px 0 0;
}

.header :deep(.ant-menu-item .anticon),
.header :deep(.ant-menu-submenu-title .anticon) {
  color: #38bdf8 !important;
}

.header :deep(.ant-menu-item-selected .anticon) {
  color: #0d9488 !important;
}

/* 用户区域 */
.user-login-status {
  display: flex;
  align-items: center;
  line-height: normal;
}

.user-login-status > div {
  display: flex;
  align-items: center;
  line-height: normal;
}

.user-login-status :deep(.ant-space) {
  display: inline-flex;
  align-items: center;
  line-height: 1.5;
  cursor: pointer;
  padding: 6px 14px 6px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid var(--gh-border);
  color: var(--gh-text);
  font-weight: 500;
  transition:
    background 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.user-login-status :deep(.ant-space:hover) {
  background: #fff;
  border-color: rgba(110, 231, 183, 0.55);
  box-shadow: 0 4px 16px rgba(45, 212, 191, 0.15);
}

.user-login-status :deep(.ant-avatar) {
  border: 2px solid rgba(125, 211, 252, 0.55);
  box-shadow: 0 2px 8px rgba(56, 189, 248, 0.12);
}

.user-login-status :deep(.ant-btn-primary) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 38px;
  padding: 0 22px;
  border: none;
  border-radius: 999px !important;
  line-height: 1;
  font-weight: 500;
  vertical-align: middle;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 4px 16px rgba(56, 189, 248, 0.28);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.user-login-status :deep(.ant-btn-primary > span) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.user-login-status :deep(.ant-btn-primary:hover) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(45, 212, 191, 0.35);
}


@media (max-width: 768px) {
  .header {
    padding: 0 14px !important;
  }

  .site-title {
    font-size: 15px;
  }

  .logo {
    height: 36px;
    width: 36px;
  }

  .header :deep(.ant-menu-horizontal > .ant-menu-item) {
    padding-inline: 12px;
    font-size: 14px;
  }
}
</style>

<style>
/* 下拉菜单挂载到 body，使用 overlay-class-name */
.global-header-dropdown .ant-dropdown-menu {
  border-radius: 14px;
  padding: 6px;
  min-width: 160px;
  border: 1px solid rgba(186, 230, 253, 0.65);
  box-shadow: 0 8px 28px rgba(56, 189, 248, 0.12);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
}

.global-header-dropdown .ant-dropdown-menu-item {
  border-radius: 10px;
  color: #4a9fad;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
}

.global-header-dropdown .ant-dropdown-menu-item:hover {
  background: rgba(224, 242, 254, 0.65) !important;
  color: #2a8f9c !important;
}

.global-header-dropdown .ant-dropdown-menu-item .anticon {
  font-size: 14px;
}

.global-header-dropdown .ant-dropdown-menu-item[data-menu-id$='profile'] .anticon,
.global-header-dropdown .ant-dropdown-menu-item:first-child .anticon {
  color: #38bdf8;
}

.global-header-dropdown .ant-dropdown-menu-item[data-menu-id$='logout'] .anticon,
.global-header-dropdown .ant-dropdown-menu-item:last-child .anticon {
  color: #f87171;
}
</style>
