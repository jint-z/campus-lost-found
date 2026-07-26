<template>
  <el-menu
    :default-active="activeIndex"
    mode="horizontal"
    router
    class="navbar"
  >
    <div class="navbar-left">
      <el-menu-item index="/">
        <span class="logo">🏫 校园失物招领</span>
      </el-menu-item>
    </div>
    <div class="navbar-right">
      <template v-if="isLoggedIn()">
        <el-menu-item index="/publish">
          <el-button type="primary" size="small">发布信息</el-button>
        </el-menu-item>
        <el-menu-item index="/my-items">我的发布</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
        <el-menu-item index="" @click="handleLogout">退出</el-menu-item>
      </template>
      <template v-else>
        <el-menu-item index="/login">登录</el-menu-item>
        <el-menu-item index="/register">注册</el-menu-item>
      </template>
    </div>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { isLoggedIn, logout } from '../utils/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const activeIndex = computed(() => route.path)

const handleLogout = () => {
  logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  padding: 0 16px;
}
.navbar-left {
  display: flex;
}
.navbar-right {
  display: flex;
  margin-left: auto;
}
.logo {
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}
</style>
