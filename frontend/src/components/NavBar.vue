<template>
  <header class="navbar">
    <router-link class="brand" to="/">
      <span class="brand-icon">📌</span>
      <span class="brand-text">校园失物招领</span>
    </router-link>

    <nav class="nav-links">
      <router-link class="nav-link" to="/">广场</router-link>
      <template v-if="isLoggedIn()">
        <router-link class="nav-link" to="/my-items">我的发布</router-link>
        <router-link class="nav-link" to="/my-claims">我的认领</router-link>
        <router-link class="nav-link" to="/profile">个人中心</router-link>
        <router-link class="nav-link publish-link" to="/publish">发布信息</router-link>
        <button class="logout-btn" type="button" @click="handleLogout">退出</button>
      </template>
      <template v-else>
        <router-link class="nav-link" to="/login">登录</router-link>
        <router-link class="nav-link register-link" to="/register">注册</router-link>
      </template>
    </nav>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { isLoggedIn, logout } from '../utils/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()

const handleLogout = () => {
  logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 64px;
  padding: 0 max(16px, calc((100vw - 960px) / 2));
  position: sticky;
  top: 0;
  z-index: 20;
  border-bottom: 1px solid var(--lf-border);
  background: var(--lf-bg);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--lf-text);
  text-decoration: none;
  font-weight: 700;
  font-size: 17px;
}

.brand-icon {
  font-size: 22px;
  line-height: 1;
}

.brand-text {
  letter-spacing: 0;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.nav-link {
  min-height: 36px;
  padding: 8px 14px;
  border: 1px solid transparent;
  border-radius: var(--lf-radius);
  color: var(--lf-text-secondary);
  background: transparent;
  font-size: 14px;
  text-decoration: none;
  cursor: pointer;
  position: relative;
  transition: color 160ms ease;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--lf-accent);
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 4px;
  height: 2px;
  border-radius: 1px;
  background: var(--lf-accent);
}

.publish-link {
  color: #ffffff;
  background: var(--lf-accent);
  border-radius: var(--lf-radius-full);
  padding: 8px 18px;
  font-weight: 600;
  box-shadow: var(--lf-shadow-button);
  border-color: transparent;
}

.publish-link:hover {
  background: var(--lf-accent-hover);
  color: #ffffff;
}

.publish-link.router-link-active {
  background: var(--lf-accent-hover);
  color: #ffffff;
}

.publish-link.router-link-active::after {
  display: none;
}

.register-link.router-link-active::after {
  display: none;
}

.register-link {
  color: #ffffff;
  background: var(--lf-accent);
  border-radius: var(--lf-radius-full);
  padding: 8px 18px;
  font-weight: 600;
  box-shadow: var(--lf-shadow-button);
}

.register-link:hover {
  background: var(--lf-accent-hover);
  color: #ffffff;
}

.logout-btn {
  min-height: 36px;
  padding: 8px 14px;
  border: 1px solid transparent;
  border-radius: var(--lf-radius);
  color: var(--lf-muted);
  background: transparent;
  font-size: 14px;
  cursor: pointer;
  transition: color 160ms ease;
}

.logout-btn:hover {
  color: var(--lf-danger);
}

@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    align-items: flex-start;
    padding: 12px 16px;
  }

  .nav-links {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
