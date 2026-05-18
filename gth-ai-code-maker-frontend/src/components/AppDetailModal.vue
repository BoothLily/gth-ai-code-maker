<template>
  <a-modal
    v-model:open="visible"
    title="应用详情"
    :footer="null"
    width="500px"
    wrap-class-name="app-detail-modal"
  >
    <div class="app-detail-content">
      <!-- 应用基础信息 -->
      <div class="app-basic-info">
        <div class="info-item">
          <span class="info-label">创建者：</span>
          <UserInfo :user="app?.user" size="small" />
        </div>
        <div class="info-item">
          <span class="info-label">创建时间：</span>
          <span>{{ formatTime(app?.createTime) }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">生成类型：</span>
          <a-tag v-if="app?.codeGenType" color="blue">
            {{ formatCodeGenType(app.codeGenType) }}
          </a-tag>
          <span v-else>未知类型</span>
        </div>

      </div>

      <!-- 操作栏（仅本人或管理员可见） -->
      <div v-if="showActions" class="app-actions">
        <a-space>
          <a-button type="primary" @click="handleEdit">
            <template #icon>
              <EditOutlined />
            </template>
            修改
          </a-button>
          <a-popconfirm title="确定要删除这个应用吗？" @confirm="handleDelete" ok-text="确定" cancel-text="取消">
            <a-button danger>
              <template #icon>
                <DeleteOutlined />
              </template>
              删除
            </a-button>
          </a-popconfirm>
        </a-space>
      </div>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { EditOutlined, DeleteOutlined } from '@ant-design/icons-vue'
import UserInfo from './UserInfo.vue'
import { formatTime } from '@/utils/time'
import { formatCodeGenType } from '@/utils/codeGenTypes'

interface Props {
  open: boolean
  app?: API.AppVO
  showActions?: boolean
}

interface Emits {
  (e: 'update:open', value: boolean): void
  (e: 'edit'): void
  (e: 'delete'): void
}

const props = withDefaults(defineProps<Props>(), {
  showActions: false,
})

const emit = defineEmits<Emits>()

const visible = computed({
  get: () => props.open,
  set: (value) => emit('update:open', value),
})

const handleEdit = () => {
  emit('edit')
}

const handleDelete = () => {
  emit('delete')
}
</script>

<style scoped>
.app-detail-content {
  --adm-sky: #7dd3fc;
  --adm-mint: #6ee7b7;
  --adm-teal: #2a8f9c;
  --adm-teal-soft: #4a9fad;
  --adm-text: #2a7a87;
  --adm-text-muted: #5a9aa6;
  --adm-border: rgba(125, 211, 252, 0.45);

  padding: 4px 0 0;
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
  color: var(--adm-text);
}

.app-basic-info {
  margin-bottom: 20px;
  padding: 18px 16px;
  border-radius: 16px;
  background: linear-gradient(145deg, rgba(240, 249, 255, 0.9), rgba(236, 253, 245, 0.85));
  border: 1px solid rgba(186, 230, 253, 0.55);
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 14px;
  gap: 8px;
  font-size: 14px;
  line-height: 1.5;
  color: var(--adm-text);
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  width: 80px;
  color: var(--adm-text-muted);
  font-size: 14px;
  font-weight: 500;
  flex-shrink: 0;
}

.info-item :deep(.ant-tag) {
  margin: 0;
  border-radius: 999px;
  border: 1px solid var(--adm-border);
  background: rgba(255, 255, 255, 0.85);
  color: var(--adm-teal);
  font-weight: 500;
}

.info-item :deep(.user-info) {
  flex: 1;
  min-width: 0;
}

.info-item :deep(.user-name) {
  color: var(--adm-text);
  font-weight: 500;
}

.info-item :deep(.ant-avatar) {
  border: 2px solid rgba(125, 211, 252, 0.45);
}

.app-actions {
  padding-top: 18px;
  border-top: 1px solid rgba(186, 230, 253, 0.5);
}

.app-actions :deep(.ant-space) {
  width: 100%;
  justify-content: flex-end;
}

.app-actions :deep(.ant-btn) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  height: 38px;
  border-radius: 999px;
  font-weight: 500;
  padding-inline: 20px;
}

.app-actions :deep(.ant-btn-primary) {
  border: none;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 4px 14px rgba(56, 189, 248, 0.28);
}

.app-actions :deep(.ant-btn-primary:hover) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
}

.app-actions :deep(.ant-btn-dangerous) {
  color: #e11d48 !important;
  background: rgba(255, 241, 242, 0.95) !important;
  border: 1px solid rgba(253, 164, 175, 0.75) !important;
  box-shadow: none;
}

.app-actions :deep(.ant-btn-dangerous:hover) {
  color: #be123c !important;
  background: #fff !important;
  border-color: #fda4af !important;
}
</style>

<style>
/* 弹窗挂载到 body，需全局类名配合 wrap-class-name */
.app-detail-modal .ant-modal-content {
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.95);
  box-shadow: 0 12px 48px rgba(56, 189, 248, 0.18);
  background: linear-gradient(180deg, #ffffff 0%, #f8fcff 100%);
}

.app-detail-modal .ant-modal-header {
  padding: 18px 24px 14px;
  background: linear-gradient(180deg, rgba(240, 249, 255, 0.95), rgba(255, 255, 255, 0.9));
  border-bottom: 1px solid rgba(186, 230, 253, 0.5);
}

.app-detail-modal .ant-modal-title {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0.04em;
  background: linear-gradient(120deg, #0d9488 0%, #0891b2 45%, #38bdf8 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.app-detail-modal .ant-modal-close {
  top: 16px;
  color: #4a9fad;
}

.app-detail-modal .ant-modal-close:hover {
  color: #2a8f9c;
  background: rgba(224, 242, 254, 0.65);
  border-radius: 8px;
}

.app-detail-modal .ant-modal-body {
  padding: 20px 24px 24px;
}
</style>
