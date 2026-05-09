<template>
  <div id="userProfileEditPage">
    <h2 class="title">编辑个人信息</h2>
    <a-form :model="formState" name="profileForm" autocomplete="off" @finish="handleSubmit">
      <a-form-item label="登录账号">
        <a-input v-model:value="formState.userAccount" disabled />
      </a-form-item>

      <a-form-item name="userName" label="用户名" :rules="[{ required: true, message: '请输入用户名' }]">
        <a-input v-model:value="formState.userName" placeholder="请输入用户名" />
      </a-form-item>

      <a-form-item name="userAvatar" label="头像 URL">
        <a-input v-model:value="formState.userAvatar" placeholder="请输入头像地址" />
      </a-form-item>

      <a-form-item name="userProfile" label="个人简介">
        <a-textarea v-model:value="formState.userProfile" placeholder="请输入个人简介" rows="4" />
      </a-form-item>

      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">保存</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { getUserById, updateUser } from '@/api/userController'

const router = useRouter()
const route = useRoute()
const loginUserStore = useLoginUserStore()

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
  Object.assign(formState, {
    id: loginUserStore.loginUser.id,
    userAccount: loginUserStore.loginUser.userAccount,
    userName: loginUserStore.loginUser.userName,
    userAvatar: loginUserStore.loginUser.userAvatar,
    userProfile: loginUserStore.loginUser.userProfile,
  })
}

onMounted(loadUser)

const handleSubmit = async () => {
  const res = await updateUser({
    id: formState.id,
    userName: formState.userName,
    userAvatar: formState.userAvatar,
    userProfile: formState.userProfile,
  })

  if (res.data.code === 0) {
    if (!isAdminEdit.value || formState.id === loginUserStore.loginUser.id) {
      loginUserStore.setLoginUser({
        ...loginUserStore.loginUser,
        userName: formState.userName,
        userAvatar: formState.userAvatar,
        userProfile: formState.userProfile,
      })
    }
    message.success('个人信息已更新')
    await router.push(isAdminEdit.value ? '/admin/userManage' : '/')
  } else {
    message.error('更新失败，' + res.data.message)
  }
}
</script>

<style scoped>
#userProfileEditPage {
  max-width: 560px;
  margin: 24px auto;
  padding: 24px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.title {
  margin-bottom: 24px;
  font-size: 22px;
  color: #1890ff;
}
</style>
