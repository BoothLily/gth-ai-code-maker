<template>
  <div id="userProfileEditPage">
    <div class="auth-panel">
      <div class="auth-header">
        <div class="auth-badge">{{ isAdminEdit ? '管理员编辑用户' : '个人中心' }}</div>
        <h2 class="title">编辑个人信息</h2>
        <p class="subtitle">更新你的用户名、头像与个人简介</p>
      </div>

      <div v-if="formState.userAvatar" class="avatar-preview">
        <a-avatar :src="formState.userAvatar" :size="72" />
      </div>

      <a-form
        :model="formState"
        name="profileForm"
        layout="vertical"
        autocomplete="off"
        class="profile-form"
        @finish="handleSubmit"
      >
        <a-form-item label="登录账号">
          <a-input v-model:value="formState.userAccount" disabled size="large" />
        </a-form-item>

        <a-form-item
          name="userName"
          label="用户名"
          :rules="[{ required: true, message: '请输入用户名' }]"
        >
          <a-input v-model:value="formState.userName" placeholder="请输入用户名" size="large" />
        </a-form-item>

        <a-form-item name="userAvatar" label="头像 URL">
          <a-input v-model:value="formState.userAvatar" placeholder="请输入头像图片链接" size="large" />
        </a-form-item>

        <a-form-item name="userProfile" label="个人简介">
          <a-textarea
            v-model:value="formState.userProfile"
            placeholder="介绍一下自己吧"
            :rows="4"
            size="large"
          />
        </a-form-item>

        <a-form-item class="submit-item">
          <a-space class="form-actions">
            <a-button type="primary" html-type="submit" class="submit-btn" size="large" :loading="submitting">
              保存修改
            </a-button>
            <a-button class="cancel-btn" size="large" @click="goBack">取消</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { getUserById, updateUser } from '@/api/userController'

const router = useRouter()
const route = useRoute()
const loginUserStore = useLoginUserStore()
const submitting = ref(false)

const formState = reactive<API.UserUpdateRequest & { userAccount?: string }>({
  id: loginUserStore.loginUser.id,
  userAccount: loginUserStore.loginUser.userAccount,
  userName: loginUserStore.loginUser.userName,
  userAvatar: loginUserStore.loginUser.userAvatar,
  userProfile: loginUserStore.loginUser.userProfile,
})

const isAdminEdit = computed(() => !!route.params.id)

const loadUser = async () => {
  if (isAdminEdit.value) {
    const id = route.params.id as string
    if (!id) {
      message.error('无效的用户 ID')
      await router.push('/admin/userManage')
      return
    }
    const res = await getUserById({ id: id as any })
    if (res.data.code === 0 && res.data.data) {
      Object.assign(formState, {
        id: res.data.data.id as any,
        userAccount: res.data.data.userAccount,
        userName: res.data.data.userName,
        userAvatar: res.data.data.userAvatar,
        userProfile: res.data.data.userProfile,
      })
    } else {
      message.error('获取用户信息失败，' + res.data.message)
      await router.push('/admin/userManage')
    }
    return
  }

  if (!loginUserStore.loginUser?.id) {
    await loginUserStore.fetchLoginUser()
  }
  if (!loginUserStore.loginUser?.id) {
    message.warning('请先登录')
    await router.push('/user/login')
    return
  }
  Object.assign(formState, {
    id: loginUserStore.loginUser.id,
    userAccount: loginUserStore.loginUser.userAccount,
    userName: loginUserStore.loginUser.userName,
    userAvatar: loginUserStore.loginUser.userAvatar,
    userProfile: loginUserStore.loginUser.userProfile,
  })
}

onMounted(loadUser)

const goBack = () => {
  router.push(isAdminEdit.value ? '/admin/userManage' : '/')
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    const res = await updateUser({
      id: formState.id,
      userName: formState.userName,
      userAvatar: formState.userAvatar,
      userProfile: formState.userProfile,
    })

    if (res.data.code === 0) {
      if (!isAdminEdit.value || formState.id === loginUserStore.loginUser.id) {
        await loginUserStore.fetchLoginUser()
      }
      message.success('个人信息已更新')
      await router.push(isAdminEdit.value ? '/admin/userManage' : '/')
    } else {
      message.error('更新失败，' + res.data.message)
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
#userProfileEditPage {
  --auth-sky: #7dd3fc;
  --auth-mint: #6ee7b7;
  --auth-teal: #2a8f9c;
  --auth-teal-soft: #4a9fad;
  --auth-text: #2a7a87;
  --auth-text-muted: #5a9aa6;
  --auth-surface: rgba(255, 255, 255, 0.94);
  --auth-border: rgba(125, 211, 252, 0.45);

  position: relative;
  min-height: calc(100vh - 64px - 72px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 20px 56px;
  margin: 0;
  max-width: none;
  box-sizing: border-box;
  overflow: hidden;
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
  color: var(--auth-text);
  background:
    linear-gradient(165deg, #fafdff 0%, #f0f9ff 38%, #ecfdf5 72%, #f0fdfa 100%),
    radial-gradient(ellipse 70% 55% at 15% 20%, rgba(125, 211, 252, 0.3) 0%, transparent 55%),
    radial-gradient(ellipse 55% 45% at 90% 80%, rgba(110, 231, 183, 0.25) 0%, transparent 50%);
}

#userProfileEditPage::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(42, 143, 156, 0.1) 1px, transparent 1px);
  background-size: 28px 28px;
  pointer-events: none;
  opacity: 0.5;
}

.auth-panel {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 480px;
  padding: 36px 36px 32px;
  border-radius: 24px;
  background: var(--auth-surface);
  border: 1px solid rgba(255, 255, 255, 0.98);
  box-shadow:
    0 8px 40px rgba(56, 189, 248, 0.14),
    0 1px 0 rgba(255, 255, 255, 1) inset;
  backdrop-filter: blur(16px);
}

.auth-panel::before {
  content: '';
  position: absolute;
  top: 0;
  left: 24px;
  right: 24px;
  height: 4px;
  border-radius: 0 0 4px 4px;
  background: linear-gradient(90deg, #38bdf8, #2dd4bf, #7dd3fc);
}

.auth-header {
  text-align: center;
  margin-bottom: 20px;
}

.auth-badge {
  display: inline-block;
  margin-bottom: 12px;
  padding: 5px 14px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--auth-teal);
  background: linear-gradient(135deg, rgba(224, 242, 254, 0.9), rgba(209, 250, 229, 0.85));
  border: 1px solid var(--auth-border);
  border-radius: 999px;
}

.title {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 700;
  line-height: 1.3;
  background: linear-gradient(120deg, #0d9488 0%, #0891b2 45%, #38bdf8 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--auth-text-muted);
  line-height: 1.6;
}

.avatar-preview {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-preview :deep(.ant-avatar) {
  border: 3px solid rgba(125, 211, 252, 0.55);
  box-shadow: 0 4px 16px rgba(56, 189, 248, 0.15);
}

.profile-form :deep(.ant-form-item-label > label) {
  color: var(--auth-text);
  font-weight: 500;
}

.profile-form :deep(.ant-input),
.profile-form :deep(textarea.ant-input) {
  border-radius: 12px !important;
  border-color: rgba(186, 230, 253, 0.65) !important;
  color: var(--auth-text) !important;
  background: rgba(255, 255, 255, 0.95) !important;
}

.profile-form :deep(.ant-input::placeholder),
.profile-form :deep(textarea.ant-input::placeholder) {
  color: #7eb8c4 !important;
}

.profile-form :deep(.ant-input:hover:not(:disabled)),
.profile-form :deep(textarea.ant-input:hover:not(:disabled)) {
  border-color: var(--auth-border) !important;
}

.profile-form :deep(.ant-input:focus),
.profile-form :deep(textarea.ant-input:focus) {
  border-color: var(--auth-sky) !important;
  box-shadow: 0 0 0 3px rgba(125, 211, 252, 0.28) !important;
}

.profile-form :deep(.ant-input[disabled]) {
  color: var(--auth-text-muted) !important;
  background: rgba(224, 242, 254, 0.45) !important;
}

.form-actions {
  width: 100%;
  display: flex;
  gap: 12px;
}

.form-actions :deep(.ant-space-item) {
  flex: 1;
}

.submit-item {
  margin-bottom: 0 !important;
}

.submit-btn {
  width: 100%;
  height: 44px !important;
  border: none !important;
  border-radius: 12px !important;
  font-weight: 600;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 6px 20px rgba(56, 189, 248, 0.28);
}

.submit-btn:hover:not(:disabled) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
}

.cancel-btn {
  width: 100%;
  height: 44px !important;
  border-radius: 12px !important;
  color: var(--auth-teal-soft) !important;
  border: 1px solid var(--auth-border) !important;
  background: #fff !important;
  font-weight: 500;
}

.cancel-btn:hover {
  color: var(--auth-teal) !important;
  border-color: rgba(110, 231, 183, 0.55) !important;
  background: rgba(240, 253, 250, 0.95) !important;
}

@media (max-width: 480px) {
  #userProfileEditPage {
    padding: 32px 14px 40px;
  }

  .auth-panel {
    padding: 28px 22px 24px;
  }

  .form-actions {
    flex-direction: column;
  }
}
</style>
