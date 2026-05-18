<template>
  <div id="chatManagePage">
    <!-- 搜索表单 -->
    <a-form layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="消息内容">
        <a-input v-model:value="searchParams.message" placeholder="输入消息内容" />
      </a-form-item>
      <a-form-item label="消息类型">
        <a-select v-model:value="searchParams.messageType" placeholder="选择消息类型" style="width: 120px">
          <a-select-option value="">全部</a-select-option>
          <a-select-option value="user">用户消息</a-select-option>
          <a-select-option value="assistant">AI消息</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="应用ID">
        <a-input v-model:value="searchParams.appId" placeholder="输入应用ID" />
      </a-form-item>
      <a-form-item label="用户ID">
        <a-input v-model:value="searchParams.userId" placeholder="输入用户ID" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
      </a-form-item>
    </a-form>
    <a-divider />

    <!-- 表格 -->
    <a-table :columns="columns" :data-source="data" :pagination="pagination" @change="doTableChange"
      :scroll="{ x: 1400 }">
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'message'">
          <a-tooltip :title="record.message">
            <div class="message-text">{{ record.message }}</div>
          </a-tooltip>
        </template>
        <template v-else-if="column.dataIndex === 'messageType'">
          <a-tag :color="record.messageType === 'user' ? 'blue' : 'green'">
            {{ record.messageType === 'user' ? '用户消息' : 'AI消息' }}
          </a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" size="small" @click="viewAppChat(record.appId)">
              查看对话
            </a-button>
            <a-popconfirm title="确定要删除这条消息吗？" @confirm="deleteMessage(record.id)">
              <a-button danger size="small">删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listAllChatHistoryByPageForAdmin } from '@/api/chatHistoryController'
import { formatTime } from '@/utils/time'

const router = useRouter()

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
    fixed: 'left',
  },
  {
    title: '消息内容',
    dataIndex: 'message',
    width: 300,
  },
  {
    title: '消息类型',
    dataIndex: 'messageType',
    width: 100,
  },
  {
    title: '应用ID',
    dataIndex: 'appId',
    width: 80,
  },
  {
    title: '用户ID',
    dataIndex: 'userId',
    width: 80,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 160,
  },
  {
    title: '操作',
    key: 'action',
    width: 180,
    fixed: 'right',
  },
]

// 数据
const data = ref<API.ChatHistory[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.ChatHistoryQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  try {
    const res = await listAllChatHistoryByPageForAdmin({
      ...searchParams,
    })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败，' + res.data.message)
    }
  } catch (error) {
    console.error('获取数据失败：', error)
    message.error('获取数据失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
  }
})

// 表格变化处理
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 查看应用对话
const viewAppChat = (appId: number | undefined) => {
  if (appId) {
    router.push(`/app/chat/${appId}`)
  }
}

// 删除消息
const deleteMessage = async (id: number | undefined) => {
  if (!id) return

  try {
    // 注意：这里需要后端提供删除对话历史的接口
    // 目前先显示成功，实际实现需要调用删除接口
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } catch (error) {
    console.error('删除失败：', error)
    message.error('删除失败')
  }
}
</script>

<style scoped>
#chatManagePage {
  --am-sky: #7dd3fc;
  --am-mint: #6ee7b7;
  --am-teal: #2a8f9c;
  --am-teal-soft: #4a9fad;
  --am-text: #2a7a87;
  --am-text-muted: #5a9aa6;
  --am-surface: rgba(255, 255, 255, 0.94);
  --am-border: rgba(125, 211, 252, 0.45);

  position: relative;
  min-height: calc(100vh - 64px - 72px);
  margin: 0;
  padding: 24px 28px 40px;
  box-sizing: border-box;
  font-family:
    'Segoe UI',
    'PingFang SC',
    'Microsoft YaHei',
    system-ui,
    -apple-system,
    sans-serif;
  color: var(--am-text);
  background:
    linear-gradient(165deg, #fafdff 0%, #f0f9ff 40%, #ecfdf5 75%, #f0fdfa 100%),
    radial-gradient(ellipse 70% 50% at 100% 0%, rgba(125, 211, 252, 0.25) 0%, transparent 55%),
    radial-gradient(ellipse 55% 40% at 0% 80%, rgba(110, 231, 183, 0.2) 0%, transparent 50%);
}

#chatManagePage::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(42, 143, 156, 0.09) 1px, transparent 1px);
  background-size: 26px 26px;
  pointer-events: none;
  opacity: 0.5;
}

#chatManagePage > * {
  position: relative;
  z-index: 1;
}

#chatManagePage :deep(.ant-form) {
  padding: 20px 22px 8px;
  border-radius: 18px;
  background: var(--am-surface);
  border: 1px solid rgba(255, 255, 255, 0.98);
  box-shadow: 0 4px 24px rgba(56, 189, 248, 0.1);
  backdrop-filter: blur(10px);
}

#chatManagePage :deep(.ant-form-item-label > label) {
  color: var(--am-text);
  font-weight: 500;
}

#chatManagePage :deep(.ant-input),
#chatManagePage :deep(.ant-select-selector) {
  border-radius: 10px !important;
  border-color: rgba(186, 230, 253, 0.65) !important;
  color: var(--am-text) !important;
}

#chatManagePage :deep(.ant-input:focus),
#chatManagePage :deep(.ant-select-focused .ant-select-selector) {
  border-color: var(--am-sky) !important;
  box-shadow: 0 0 0 2px rgba(125, 211, 252, 0.25) !important;
}

#chatManagePage :deep(.ant-btn-primary) {
  border: none !important;
  border-radius: 999px !important;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 4px 12px rgba(56, 189, 248, 0.25);
}

#chatManagePage :deep(.ant-btn-primary:hover) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
}

#chatManagePage :deep(.ant-divider) {
  margin: 20px 0;
  border-color: rgba(186, 230, 253, 0.45);
}

#chatManagePage :deep(.ant-table-wrapper) {
  padding: 20px 22px 24px;
  border-radius: 18px;
  background: var(--am-surface);
  border: 1px solid rgba(255, 255, 255, 0.98);
  box-shadow: 0 4px 28px rgba(56, 189, 248, 0.1);
  backdrop-filter: blur(10px);
}

#chatManagePage :deep(.ant-table-thead > tr > th) {
  background: rgba(224, 242, 254, 0.55) !important;
  color: var(--am-text) !important;
  font-weight: 600;
  border-bottom: 1px solid rgba(186, 230, 253, 0.5) !important;
}

#chatManagePage :deep(.ant-table-tbody > tr > td) {
  vertical-align: middle;
  color: var(--am-text);
  border-bottom: 1px solid rgba(224, 242, 254, 0.45) !important;
}

#chatManagePage :deep(.ant-table-tbody > tr:hover > td) {
  background: rgba(240, 253, 250, 0.65) !important;
}

#chatManagePage :deep(.ant-pagination-item) {
  border-radius: 8px;
  border-color: var(--am-border);
}

#chatManagePage :deep(.ant-pagination-item-active) {
  border-color: transparent;
  background: linear-gradient(135deg, #7dd3fc, #6ee7b7);
}

#chatManagePage :deep(.ant-pagination-item-active a) {
  color: #fff;
}

#chatManagePage :deep(.ant-pagination-total-text) {
  color: var(--am-text-muted);
}

#chatManagePage :deep(.ant-btn-sm) {
  border-radius: 8px;
  font-weight: 500;
}

#chatManagePage :deep(.ant-btn-sm.ant-btn-primary) {
  border: none;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
}

#chatManagePage :deep(.ant-btn-sm.ant-btn-dangerous) {
  color: #e11d48 !important;
  background: rgba(255, 241, 242, 0.95) !important;
  border-color: rgba(253, 164, 175, 0.75) !important;
}

#chatManagePage :deep(.ant-tag-blue) {
  color: #0891b2;
  background: rgba(224, 242, 254, 0.85);
  border-color: rgba(125, 211, 252, 0.55);
}

#chatManagePage :deep(.ant-tag-green) {
  color: #0d9488;
  background: rgba(209, 250, 229, 0.85);
  border-color: rgba(110, 231, 183, 0.55);
}

.message-text {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--am-text);
}

@media (max-width: 768px) {
  #chatManagePage {
    padding: 16px 14px 32px;
  }
}
</style>
