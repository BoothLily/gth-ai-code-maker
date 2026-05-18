<template>
  <div id="userRegisterPage">
    <div class="auth-panel">
      <div class="auth-header">
        <div class="auth-badge">AI 应用生成平台</div>
        <h2 class="title">用户注册</h2>
        <p class="subtitle">创建账号，开启你的 AI 建站之旅</p>
      </div>
      <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit" class="auth-form">
        <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
          <a-input v-model:value="formState.userAccount" placeholder="请输入账号" size="large" />
        </a-form-item>
        <a-form-item
          name="userPassword"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 8, message: '密码不能小于 8 位' },
          ]"
        >
          <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" size="large" />
        </a-form-item>
        <a-form-item
          name="checkPassword"
          :rules="[
            { required: true, message: '请确认密码' },
            { min: 8, message: '密码不能小于 8 位' },
            { validator: validateCheckPassword },
          ]"
        >
          <a-input-password v-model:value="formState.checkPassword" placeholder="请确认密码" size="large" />
        </a-form-item>
        <div class="tips">
          已有账号？
          <RouterLink to="/user/login">立即登录</RouterLink>
        </div>
        <a-form-item class="submit-item">
          <a-button type="primary" html-type="submit" class="submit-btn" size="large">注册</a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { userRegister } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import { reactive } from 'vue'

const router = useRouter()

const formState = reactive<API.UserRegisterRequest>({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
})

/**
 * 验证确认密码
 * @param rule
 * @param value
 * @param callback
 */
const validateCheckPassword = (rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (value && value !== formState.userPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: API.UserRegisterRequest) => {
  const res = await userRegister(values)
  // 注册成功，跳转到登录页面
  if (res.data.code === 0) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.message)
  }
}
</script>

<style scoped>
#userRegisterPage {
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
  background:
    linear-gradient(165deg, #fafdff 0%, #f0f9ff 38%, #ecfdf5 72%, #f0fdfa 100%),
    radial-gradient(ellipse 70% 55% at 92% 12%, rgba(125, 211, 252, 0.35) 0%, transparent 55%),
    radial-gradient(ellipse 55% 45% at 8% 88%, rgba(110, 231, 183, 0.28) 0%, transparent 50%),
    radial-gradient(ellipse 40% 35% at 15% 20%, rgba(253, 164, 175, 0.12) 0%, transparent 45%);
}

#userRegisterPage::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(42, 143, 156, 0.11) 1px, transparent 1px);
  background-size: 28px 28px;
  pointer-events: none;
  opacity: 0.55;
}

#userRegisterPage::after {
  content: '';
  position: absolute;
  width: 280px;
  height: 280px;
  bottom: -60px;
  left: -50px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(110, 231, 183, 0.22) 0%, transparent 70%);
  pointer-events: none;
}

.auth-panel {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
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
  background: linear-gradient(90deg, #2dd4bf, #38bdf8, #7dd3fc);
}

.auth-header {
  text-align: center;
  margin-bottom: 28px;
}

.auth-badge {
  display: inline-block;
  margin-bottom: 14px;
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
  margin: 0 0 10px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: 0.03em;
  background: linear-gradient(120deg, #0d9488 0%, #0891b2 45%, #38bdf8 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.subtitle {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--auth-text-muted);
}

.auth-form :deep(.ant-form-item) {
  margin-bottom: 18px;
}

.auth-form :deep(.ant-input),
.auth-form :deep(.ant-input-password .ant-input) {
  border-radius: 12px !important;
  border-color: rgba(186, 230, 253, 0.65) !important;
  color: var(--auth-text) !important;
  background: rgba(255, 255, 255, 0.95) !important;
  transition:
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.auth-form :deep(.ant-input::placeholder) {
  color: #7eb8c4 !important;
}

.auth-form :deep(.ant-input:hover),
.auth-form :deep(.ant-input-affix-wrapper:hover) {
  border-color: var(--auth-border) !important;
}

.auth-form :deep(.ant-input-affix-wrapper-focused),
.auth-form :deep(.ant-input:focus) {
  border-color: var(--auth-sky) !important;
  box-shadow: 0 0 0 3px rgba(125, 211, 252, 0.28) !important;
}

.auth-form :deep(.ant-input-affix-wrapper) {
  border-radius: 12px !important;
  border-color: rgba(186, 230, 253, 0.65) !important;
  padding: 4px 11px;
  background: rgba(255, 255, 255, 0.95) !important;
}

.auth-form :deep(.ant-input-password .ant-input) {
  border: none !important;
  box-shadow: none !important;
}

.tips {
  text-align: center;
  color: var(--auth-text-muted);
  font-size: 14px;
  margin: -2px 0 20px;
  line-height: 1.5;
}

.tips a {
  color: #0891b2;
  font-weight: 600;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s ease;
}

.tips a:hover {
  color: #0d9488;
}

.submit-item {
  margin-bottom: 0 !important;
}

.submit-btn {
  width: 100%;
  height: 46px !important;
  border: none !important;
  border-radius: 14px !important;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.08em;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 6px 22px rgba(56, 189, 248, 0.32);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.submit-btn:hover:not(:disabled) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
  transform: translateY(-1px);
  box-shadow: 0 10px 28px rgba(45, 212, 191, 0.38);
}

@media (max-width: 480px) {
  #userRegisterPage {
    padding: 32px 14px 40px;
  }

  .auth-panel {
    padding: 28px 22px 24px;
    border-radius: 20px;
  }

  .title {
    font-size: 22px;
  }
}
</style>
