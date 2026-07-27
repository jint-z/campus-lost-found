<template>
  <div class="profile-container">
    <el-card v-loading="loading">
      <h2>个人中心</h2>
      <el-form :model="form" label-width="80px" class="profile-form">
        <el-form-item label="用户名">
          <el-input :model-value="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="注册时间">
          <el-input :model-value="form.createTime" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getCurrentUser, updateProfile } from '../api/user'
import { setUser } from '../utils/auth'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const saving = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  createTime: '',
})

const loadProfile = async () => {
  loading.value = true
  try {
    const res = await getCurrentUser()
    Object.assign(form, res.data)
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    await updateProfile({
      nickname: form.nickname,
      phone: form.phone,
      email: form.email,
    })
    // 更新 localStorage 中的用户信息
    const userRes = await getCurrentUser()
    setUser(userRes.data)
    ElMessage.success('保存成功')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-container {
  max-width: 600px;
  margin: 0 auto;
}

.profile-container :deep(.el-card) {
  padding: 28px;
  border: 1px solid var(--lf-border);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
  border-radius: var(--lf-radius-lg);
}

.profile-container h2 {
  margin: 0 0 24px;
  color: var(--lf-text);
  font-size: 24px;
  font-weight: 700;
}

.profile-form {
  margin-top: 16px;
}
</style>
