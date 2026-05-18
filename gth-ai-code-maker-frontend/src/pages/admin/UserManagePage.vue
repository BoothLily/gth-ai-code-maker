<template>
  <div id="userManagePage">
    <!-- 搜索表单 -->
    <a-form layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="账号">
        <a-input v-model:value="searchParams.userAccount" placeholder="输入账号" />
      </a-form-item>
      <a-form-item label="用户名">
        <a-input v-model:value="searchParams.userName" placeholder="输入用户名" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
      </a-form-item>
    </a-form>
    <a-divider />
    <!-- 表格 -->
    <a-table
      :columns="columns"
      :data-source="data"
      :pagination="pagination"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'userAvatar'">
          <a-image :src="record.userAvatar" :width="120" />
        </template>
        <template v-else-if="column.dataIndex === 'userRole'">
          <div v-if="record.userRole === 'admin'">
            <a-tag color="green">管理员</a-tag>
          </div>
          <div v-else>
            <a-tag color="blue">普通用户</a-tag>
          </div>
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-button danger @click="doDelete(record.id)">删除</a-button>
        </template>
      </template>
    </a-table>
  </div>
</template>
<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { deleteUser, listUserVoByPage } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const columns = [
  {
    title: 'id',
    dataIndex: 'id',
  },
  {
    title: '账号',
    dataIndex: 'userAccount',
  },
  {
    title: '用户名',
    dataIndex: 'userName',
  },
  {
    title: '头像',
    dataIndex: 'userAvatar',
  },
  {
    title: '简介',
    dataIndex: 'userProfile',
  },
  {
    title: '用户角色',
    dataIndex: 'userRole',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '操作',
    key: 'action',
  },
]

// 展示的数据
const data = ref<API.UserVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.UserQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  const res = await listUserVoByPage({
    ...searchParams,
  })
  if (res.data.data) {
    data.value = res.data.data.records ?? []
    total.value = res.data.data.totalRow ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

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

// 表格分页变化时的操作
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索数据
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 删除数据
const doDelete = async (id: string) => {
  if (!id) {
    return
  }
  const res = await deleteUser({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#userManagePage {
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
    radial-gradient(ellipse 65% 50% at 50% 0%, rgba(125, 211, 252, 0.22) 0%, transparent 55%),
    radial-gradient(ellipse 50% 40% at 100% 100%, rgba(110, 231, 183, 0.18) 0%, transparent 50%);
}

#userManagePage::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(42, 143, 156, 0.09) 1px, transparent 1px);
  background-size: 26px 26px;
  pointer-events: none;
  opacity: 0.5;
}

#userManagePage > * {
  position: relative;
  z-index: 1;
}

#userManagePage :deep(.ant-form) {
  padding: 20px 22px 8px;
  border-radius: 18px;
  background: var(--am-surface);
  border: 1px solid rgba(255, 255, 255, 0.98);
  box-shadow: 0 4px 24px rgba(56, 189, 248, 0.1);
  backdrop-filter: blur(10px);
}

#userManagePage :deep(.ant-form-item-label > label) {
  color: var(--am-text);
  font-weight: 500;
}

#userManagePage :deep(.ant-input) {
  border-radius: 10px !important;
  border-color: rgba(186, 230, 253, 0.65) !important;
  color: var(--am-text) !important;
}

#userManagePage :deep(.ant-input:focus) {
  border-color: var(--am-sky) !important;
  box-shadow: 0 0 0 2px rgba(125, 211, 252, 0.25) !important;
}

#userManagePage :deep(.ant-btn-primary) {
  border: none !important;
  border-radius: 999px !important;
  background: linear-gradient(145deg, #38bdf8, #2dd4bf) !important;
  box-shadow: 0 4px 12px rgba(56, 189, 248, 0.25);
}

#userManagePage :deep(.ant-btn-primary:hover) {
  background: linear-gradient(145deg, #0ea5e9, #14b8a6) !important;
}

#userManagePage :deep(.ant-divider) {
  margin: 20px 0;
  border-color: rgba(186, 230, 253, 0.45);
}

#userManagePage :deep(.ant-table-wrapper) {
  padding: 20px 22px 24px;
  border-radius: 18px;
  background: var(--am-surface);
  border: 1px solid rgba(255, 255, 255, 0.98);
  box-shadow: 0 4px 28px rgba(56, 189, 248, 0.1);
  backdrop-filter: blur(10px);
}

#userManagePage :deep(.ant-table-thead > tr > th) {
  background: rgba(224, 242, 254, 0.55) !important;
  color: var(--am-text) !important;
  font-weight: 600;
  border-bottom: 1px solid rgba(186, 230, 253, 0.5) !important;
}

#userManagePage :deep(.ant-table-tbody > tr > td) {
  vertical-align: middle;
  color: var(--am-text);
  border-bottom: 1px solid rgba(224, 242, 254, 0.45) !important;
}

#userManagePage :deep(.ant-table-tbody > tr:hover > td) {
  background: rgba(240, 253, 250, 0.65) !important;
}

#userManagePage :deep(.ant-pagination-item) {
  border-radius: 8px;
  border-color: var(--am-border);
}

#userManagePage :deep(.ant-pagination-item-active) {
  border-color: transparent;
  background: linear-gradient(135deg, #7dd3fc, #6ee7b7);
}

#userManagePage :deep(.ant-pagination-item-active a) {
  color: #fff;
}

#userManagePage :deep(.ant-pagination-total-text) {
  color: var(--am-text-muted);
}

#userManagePage :deep(.ant-btn-dangerous) {
  border-radius: 8px;
  color: #e11d48 !important;
  background: rgba(255, 241, 242, 0.95) !important;
  border-color: rgba(253, 164, 175, 0.75) !important;
  font-weight: 500;
}

#userManagePage :deep(.ant-btn-dangerous:hover) {
  color: #be123c !important;
  background: #fff !important;
  border-color: #fda4af !important;
}

#userManagePage :deep(.ant-tag-green) {
  color: #0d9488;
  background: rgba(209, 250, 229, 0.85);
  border-color: rgba(110, 231, 183, 0.55);
  border-radius: 999px;
}

#userManagePage :deep(.ant-tag-blue) {
  color: #0891b2;
  background: rgba(224, 242, 254, 0.85);
  border-color: rgba(125, 211, 252, 0.55);
  border-radius: 999px;
}

#userManagePage :deep(.ant-image) {
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid rgba(125, 211, 252, 0.35);
}

@media (max-width: 768px) {
  #userManagePage {
    padding: 16px 14px 32px;
  }
}
</style>
