<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { addApp, listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { getDeployUrl } from '@/config/env'
import AppCard from '@/components/AppCard.vue'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 用户提示词
const userPrompt = ref('')
const creating = ref(false)

// 我的应用数据
const myApps = ref<API.AppVO[]>([])
const myAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 精选应用数据
const featuredApps = ref<API.AppVO[]>([])
const featuredAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

// 设置提示词
const setPrompt = (prompt: string) => {
  userPrompt.value = prompt
}

// 优化提示词功能已移除

// 创建应用
const createApp = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入应用描述')
    return
  }

  if (!loginUserStore.loginUser.id) {
    message.warning('请先登录')
    await router.push('/user/login')
    return
  }

  creating.value = true
  try {
    const res = await addApp({
      initPrompt: userPrompt.value.trim(),
    })

    if (res.data.code === 0 && res.data.data) {
      message.success('应用创建成功')
      // 跳转到对话页面，确保ID是字符串类型
      const appId = String(res.data.data)
      await router.push(`/app/chat/${appId}`)
    } else {
      message.error('创建失败：' + res.data.message)
    }
  } catch (error) {
    console.error('创建应用失败：', error)
    message.error('创建失败，请重试')
  } finally {
    creating.value = false
  }
}

// 加载我的应用
const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    return
  }

  try {
    const res = await listMyAppVoByPage({
      pageNum: myAppsPage.current,
      pageSize: myAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records || []
      myAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载我的应用失败：', error)
  }
}

// 加载精选应用
const loadFeaturedApps = async () => {
  try {
    const res = await listGoodAppVoByPage({
      pageNum: featuredAppsPage.current,
      pageSize: featuredAppsPage.pageSize,
      sortField: 'createTime',
      sortOrder: 'desc',
    })

    if (res.data.code === 0 && res.data.data) {
      featuredApps.value = res.data.data.records || []
      featuredAppsPage.total = res.data.data.totalRow || 0
    }
  } catch (error) {
    console.error('加载精选应用失败：', error)
  }
}

// 查看对话
const viewChat = (appId: string | number | undefined) => {
  if (appId) {
    router.push(`/app/chat/${appId}?view=1`)
  }
}

// 查看作品
const viewWork = (app: API.AppVO) => {
  if (app.deployKey) {
    const url = getDeployUrl(app.deployKey)
    window.open(url, '_blank')
  }
}

// 格式化时间函数已移除，不再需要显示创建时间

// 页面加载时获取数据
onMounted(() => {
  loadMyApps()
  loadFeaturedApps()

  // 鼠标跟随光效
  const handleMouseMove = (e: MouseEvent) => {
    const { clientX, clientY } = e
    const { innerWidth, innerHeight } = window
    const x = (clientX / innerWidth) * 100
    const y = (clientY / innerHeight) * 100

    document.documentElement.style.setProperty('--mouse-x', `${x}%`)
    document.documentElement.style.setProperty('--mouse-y', `${y}%`)
  }

  document.addEventListener('mousemove', handleMouseMove)

  // 清理事件监听器
  return () => {
    document.removeEventListener('mousemove', handleMouseMove)
  }
})
</script>

<template>
  <div id="homePage">
    <div class="container">
      <!-- 网站标题和描述 -->
      <div class="hero-section">
        <h1 class="hero-title">AI 应用生成平台</h1>
        <p class="hero-description">一句话轻松创建网站应用</p>
      </div>

      <!-- 用户提示词输入框 -->
      <div class="input-section">
        <a-textarea
          v-model:value="userPrompt"
          placeholder="帮我创建个人博客网站"
          :rows="4"
          :maxlength="1000"
          class="prompt-input"
        />
        <div class="input-actions">
          <a-button type="primary" size="large" @click="createApp" :loading="creating">
            <template #icon>
              <span>↑</span>
            </template>
          </a-button>
        </div>
      </div>

      <!-- 快捷按钮 -->
      <div class="quick-actions">
        <a-button
          type="default"
          @click="
            setPrompt(
              '创建一个现代化的个人博客网站，包含文章列表、详情页、分类标签、搜索功能、评论系统和个人简介页面。采用简洁的设计风格，支持响应式布局，文章支持Markdown格式，首页展示最新文章和热门推荐。',
            )
          "
          >个人博客网站</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '设计一个专业的企业官网，包含公司介绍、产品服务展示、新闻资讯、联系我们等页面。采用商务风格的设计，包含轮播图、产品展示卡片、团队介绍、客户案例展示，支持多语言切换和在线客服功能。',
            )
          "
          >企业官网</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '构建一个功能完整的在线商城，包含商品展示、购物车、用户注册登录、订单管理、支付结算等功能。设计现代化的商品卡片布局，支持商品搜索筛选、用户评价、优惠券系统和会员积分功能。',
            )
          "
          >在线商城</a-button
        >
        <a-button
          type="default"
          @click="
            setPrompt(
              '制作一个精美的作品展示网站，适合设计师、摄影师、艺术家等创作者。包含作品画廊、项目详情页、个人简历、联系方式等模块。采用瀑布流或网格布局展示作品，支持图片放大预览和作品分类筛选。',
            )
          "
          >作品展示网站</a-button
        >
      </div>

      <!-- 我的作品 -->
      <div class="section">
        <h2 class="section-title">我的作品</h2>
        <div class="app-grid">
          <AppCard
            v-for="app in myApps"
            :key="app.id"
            :app="app"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="myAppsPage.current"
            v-model:page-size="myAppsPage.pageSize"
            :total="myAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个应用`"
            @change="loadMyApps"
          />
        </div>
      </div>

      <!-- 精选案例 -->
      <div class="section">
        <h2 class="section-title">精选案例</h2>
        <div class="featured-grid">
          <AppCard
            v-for="app in featuredApps"
            :key="app.id"
            :app="app"
            :featured="true"
            @view-chat="viewChat"
            @view-work="viewWork"
          />
        </div>
        <div class="pagination-wrapper">
          <a-pagination
            v-model:current="featuredAppsPage.current"
            v-model:page-size="featuredAppsPage.pageSize"
            :total="featuredAppsPage.total"
            :show-size-changer="false"
            :show-total="(total: number) => `共 ${total} 个案例`"
            @change="loadFeaturedApps"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
#homePage {
  --hp-sky: #7dd3fc;
  --hp-mint: #6ee7b7;
  --hp-teal: #2a8f9c;
  --hp-teal-soft: #4a9fad;
  --hp-coral: #fda4af;
  --hp-text: #2a7a87;
  --hp-text-muted: #5a9aa6;
  --hp-surface: rgba(255, 255, 255, 0.88);
  --hp-border: rgba(125, 211, 252, 0.45);

  width: 100%;
  margin: 0;
  padding: 0;
  min-height: 100vh;
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
  color: var(--hp-text);
  background:
    linear-gradient(165deg, #fafdff 0%, #f0f9ff 35%, #ecfdf5 70%, #f0fdfa 100%),
    radial-gradient(ellipse 90% 60% at 10% 0%, rgba(125, 211, 252, 0.35) 0%, transparent 55%),
    radial-gradient(ellipse 70% 50% at 95% 15%, rgba(110, 231, 183, 0.28) 0%, transparent 50%),
    radial-gradient(ellipse 60% 40% at 50% 100%, rgba(253, 164, 175, 0.15) 0%, transparent 45%);
  position: relative;
  overflow: hidden;
}

/* 轻柔点阵纹理 */
#homePage::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(42, 143, 156, 0.12) 1px, transparent 1px);
  background-size: 28px 28px;
  pointer-events: none;
  opacity: 0.55;
  animation: dotDrift 24s ease-in-out infinite;
}

/* 鼠标跟随柔光 */
#homePage::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(
    520px circle at var(--mouse-x, 50%) var(--mouse-y, 50%),
    rgba(125, 211, 252, 0.22) 0%,
    rgba(110, 231, 183, 0.1) 45%,
    transparent 75%
  );
  pointer-events: none;
  animation: softGlow 10s ease-in-out infinite alternate;
}

@keyframes dotDrift {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(3px, -3px);
  }
}

@keyframes softGlow {
  0% {
    opacity: 0.45;
  }
  100% {
    opacity: 0.85;
  }
}

.container {
  max-width: 1160px;
  margin: 0 auto;
  padding: 24px 28px 64px;
  position: relative;
  z-index: 2;
  width: 100%;
  box-sizing: border-box;
}

/* 英雄区域 */
.hero-section {
  text-align: center;
  padding: 72px 24px 48px;
  margin-bottom: 8px;
  position: relative;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: min(720px, 92vw);
  height: 280px;
  transform: translate(-50%, -55%);
  background: radial-gradient(
    ellipse at center,
    rgba(255, 255, 255, 0.95) 0%,
    rgba(224, 247, 250, 0.6) 45%,
    transparent 72%
  );
  border-radius: 50%;
  pointer-events: none;
  animation: heroBreath 8s ease-in-out infinite alternate;
}

@keyframes heroBreath {
  0% {
    opacity: 0.7;
    transform: translate(-50%, -55%) scale(0.98);
  }
  100% {
    opacity: 1;
    transform: translate(-50%, -55%) scale(1.02);
  }
}

.hero-title {
  font-size: clamp(2rem, 5vw, 3.25rem);
  font-weight: 700;
  margin: 0 0 16px;
  line-height: 1.25;
  letter-spacing: 0.02em;
  position: relative;
  z-index: 2;
  background: linear-gradient(
    120deg,
    #0d9488 0%,
    #0891b2 35%,
    #38bdf8 65%,
    #2dd4bf 100%
  );
  background-size: 200% auto;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleFlow 6s ease-in-out infinite;
  filter: drop-shadow(0 2px 12px rgba(56, 189, 248, 0.2));
}

@keyframes titleFlow {
  0%,
  100% {
    background-position: 0% center;
  }
  50% {
    background-position: 100% center;
  }
}

.hero-description {
  font-size: clamp(1rem, 2.2vw, 1.25rem);
  margin: 0;
  font-weight: 500;
  color: var(--hp-text-muted);
  letter-spacing: 0.06em;
  position: relative;
  z-index: 2;
}

/* 输入区域 */
.input-section {
  position: relative;
  margin: 0 auto 28px;
  max-width: 760px;
  padding: 6px;
  border-radius: 22px;
  background: linear-gradient(135deg, rgba(125, 211, 252, 0.35), rgba(110, 231, 183, 0.3));
  box-shadow:
    0 4px 24px rgba(56, 189, 248, 0.12),
    0 1px 0 rgba(255, 255, 255, 0.8) inset;
}

.input-section :deep(.ant-input),
.input-section :deep(textarea.ant-input) {
  border-radius: 18px !important;
  border: 1px solid rgba(255, 255, 255, 0.9) !important;
  font-size: 16px;
  line-height: 1.65;
  padding: 22px 68px 22px 22px !important;
  min-height: 120px;
  color: var(--hp-text) !important;
  background: var(--hp-surface) !important;
  backdrop-filter: blur(16px);
  box-shadow: 0 8px 32px rgba(56, 189, 248, 0.1);
  transition:
    border-color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s ease;
}

.input-section :deep(.ant-input::placeholder),
.input-section :deep(textarea.ant-input::placeholder) {
  color: #7eb8c4 !important;
}

.input-section :deep(.ant-input:hover),
.input-section :deep(textarea.ant-input:hover) {
  border-color: var(--hp-border) !important;
}

.input-section :deep(.ant-input:focus),
.input-section :deep(textarea.ant-input:focus) {
  border-color: var(--hp-sky) !important;
  box-shadow:
    0 0 0 3px rgba(125, 211, 252, 0.35),
    0 12px 36px rgba(56, 189, 248, 0.15) !important;
  transform: translateY(-1px);
}

.input-actions {
  position: absolute;
  bottom: 18px;
  right: 18px;
  display: flex;
  gap: 8px;
  align-items: center;
  z-index: 3;
}

.input-actions :deep(.ant-btn-primary) {
  width: 48px;
  height: 48px;
  min-width: 48px;
  padding: 0;
  border: none;
  border-radius: 14px !important;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 6px 20px rgba(56, 189, 248, 0.35);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.input-actions :deep(.ant-btn-primary:hover) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
  transform: translateY(-2px) scale(1.03);
  box-shadow: 0 10px 28px rgba(45, 212, 191, 0.4);
}

.input-actions :deep(.ant-btn-primary span) {
  color: #fff;
  font-weight: 600;
}

/* 快捷按钮 */
.quick-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-bottom: 56px;
  flex-wrap: wrap;
  padding: 0 8px;
}

.quick-actions :deep(.ant-btn) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  padding: 10px 22px;
  height: auto;
  line-height: 1.4;
  font-size: 14px;
  font-weight: 500;
  color: var(--hp-teal-soft) !important;
  background: var(--hp-surface) !important;
  border: 1px solid var(--hp-border) !important;
  backdrop-filter: blur(12px);
  box-shadow: 0 2px 12px rgba(56, 189, 248, 0.08);
  transition:
    color 0.25s ease,
    border-color 0.25s ease,
    transform 0.25s ease,
    box-shadow 0.25s ease,
    background 0.25s ease;
}

.quick-actions :deep(.ant-btn:hover) {
  color: #0d9488 !important;
  background: #fff !important;
  border-color: rgba(45, 212, 191, 0.55) !important;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(45, 212, 191, 0.2);
}

/* 内容区块 */
.section {
  margin-bottom: 56px;
  padding: 32px 28px 36px;
  border-radius: 24px;
  background: var(--hp-surface);
  border: 1px solid rgba(255, 255, 255, 0.95);
  box-shadow:
    0 4px 32px rgba(56, 189, 248, 0.08),
    0 1px 0 rgba(255, 255, 255, 1) inset;
  backdrop-filter: blur(12px);
}

.section-title {
  font-size: clamp(1.35rem, 3vw, 1.75rem);
  font-weight: 600;
  margin: 0 0 28px;
  padding-left: 16px;
  color: var(--hp-text);
  position: relative;
  letter-spacing: 0.04em;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 5px;
  height: 1.1em;
  border-radius: 4px;
  background: linear-gradient(180deg, var(--hp-sky), var(--hp-mint));
}

/* 卡片网格（本页内 AppCard 视觉统一） */
.app-grid,
.featured-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 22px;
  margin-bottom: 8px;
}

#homePage :deep(.app-card) {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 18px;
  border: 1px solid rgba(186, 230, 253, 0.65);
  box-shadow: 0 6px 24px rgba(56, 189, 248, 0.1);
  backdrop-filter: blur(8px);
}

#homePage :deep(.app-card:hover) {
  transform: translateY(-6px);
  box-shadow: 0 14px 36px rgba(45, 212, 191, 0.18);
  border-color: rgba(110, 231, 183, 0.5);
}

#homePage :deep(.app-card--featured) {
  border-color: rgba(253, 164, 175, 0.55);
  box-shadow: 0 6px 28px rgba(253, 164, 175, 0.15);
}

#homePage :deep(.app-preview) {
  background: linear-gradient(145deg, #e0f2fe, #d1fae5);
}

#homePage :deep(.app-title) {
  color: var(--hp-text);
}

#homePage :deep(.app-author) {
  color: var(--hp-text-muted);
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 28px;
  padding-top: 8px;
}

.pagination-wrapper :deep(.ant-pagination-item) {
  border-radius: 10px;
  border-color: var(--hp-border);
  background: #fff;
}

.pagination-wrapper :deep(.ant-pagination-item a) {
  color: var(--hp-teal-soft);
}

.pagination-wrapper :deep(.ant-pagination-item-active) {
  border-color: transparent;
  background: linear-gradient(135deg, #7dd3fc, #6ee7b7);
}

.pagination-wrapper :deep(.ant-pagination-item-active a) {
  color: #fff;
}

.pagination-wrapper :deep(.ant-pagination-prev .ant-pagination-item-link),
.pagination-wrapper :deep(.ant-pagination-next .ant-pagination-item-link) {
  border-radius: 10px;
  border-color: var(--hp-border);
  color: var(--hp-teal-soft);
  background: #fff;
}

.pagination-wrapper :deep(.ant-pagination-total-text) {
  color: var(--hp-text-muted);
}

/* 响应式 */
@media (max-width: 768px) {
  .container {
    padding: 16px 16px 48px;
  }

  .hero-section {
    padding: 48px 12px 32px;
  }

  .section {
    padding: 24px 18px 28px;
    border-radius: 20px;
  }

  .app-grid,
  .featured-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    gap: 8px;
  }

  .quick-actions :deep(.ant-btn) {
    padding: 8px 16px;
    font-size: 13px;
  }
}
</style>
