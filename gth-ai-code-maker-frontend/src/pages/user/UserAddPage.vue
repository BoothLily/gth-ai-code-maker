<template>
    <div id="userAddPage">
        <h2 class="title">新增用户</h2>
        <a-form :model="formState" name="addUserForm" autocomplete="off" @finish="handleSubmit">
            <a-form-item name="userAccount" label="账号" :rules="[{ required: true, message: '请输入账号' }]">
                <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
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

            <a-form-item name="userRole" label="用户角色" :rules="[{ required: true, message: '请选择用户角色' }]">
                <a-select v-model:value="formState.userRole" placeholder="选择角色">
                    <a-select-option value="user">普通用户</a-select-option>
                    <a-select-option value="admin">管理员</a-select-option>
                </a-select>
            </a-form-item>

            <a-form-item>
                <a-button type="primary" html-type="submit" style="width: 100%">保存</a-button>
            </a-form-item>
        </a-form>
    </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { addUser } from '@/api/userController'

const router = useRouter()
const formState = reactive<API.UserAddRequest>({
    userAccount: '',
    userName: '',
    userAvatar: '',
    userProfile: '',
    userRole: 'user',
})

const handleSubmit = async () => {
    const res = await addUser(formState)
    if (res.data.code === 0) {
        message.success('新增用户成功')
        await router.push('/admin/userManage')
    } else {
        message.error('新增用户失败，' + res.data.message)
    }
}
</script>

<style scoped>
#userAddPage {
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
