# 校园失物招领前端重设计 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将前端从暗色赛博主题重设计为暖色手账便签风，去掉 AI 味，让产品看起来像同学自己做的。

**Architecture:** 纯视觉重设计 — 修改所有 Vue 组件的 `<template>`（文案 + 结构调整）和 `<style scoped>`（完整替换），不改 `<script setup>` 逻辑。保留 Element Plus 组件库但全面覆盖其默认样式。

**Tech Stack:** Vue 3 + Element Plus 2.7 + Vite 5 + 纯 CSS（无预处理器）

## Global Constraints

- 色板：暖奶油底 `#fdf6ee`，珊瑚橘主强调 `#f26b4b`，暖黄辅强调 `#f4c542`
- 字体：`system-ui, 'PingFang SC', 'Microsoft YaHei', 'Hiragino Sans GB', sans-serif`
- 间距：4px 步进（8/12/16/20/24/32/40/48）
- 圆角：sm 6px / 默认 10px / lg 16px / full 20px
- 投影：卡片 `0 2px 12px rgba(61,50,40,0.06)`，hover `0 4px 20px rgba(61,50,40,0.10)`
- 去掉所有 `backdrop-filter: blur()`、`repeating-linear-gradient`、`radial-gradient`、伪元素装饰圆圈
- 去掉所有英文 kicker（"Live Board"、"Signal Detail"、"Create Signal"、"Campus Signal Desk"、"Lost and Found Matrix"）
- 逻辑不变，只改模板和样式
- 内容区统一 `max-width: 960px`
- 移动端断点统一 `768px`

---

### Task 1: App.vue 全局样式 + CSS 变量

**Files:**
- Modify: `frontend/src/App.vue`

- [ ] **Step 1: 替换 `:root` CSS 变量块**

将现有 `:root { ... }` 块替换为：

```css
:root {
  --lf-bg: #fdf6ee;
  --lf-card: #ffffff;
  --lf-card-warm: #fefaf5;
  --lf-panel: #ffffff;
  --lf-panel-solid: #ffffff;
  --lf-border: #e6ddd0;
  --lf-border-light: #f0eae0;
  --lf-border-strong: #d4c8b8;
  --lf-text: #3d3228;
  --lf-text-secondary: #6b5f52;
  --lf-muted: #a89880;
  --lf-accent: #f26b4b;
  --lf-accent-hover: #e85a3a;
  --lf-accent-light: #fef0ec;
  --lf-accent-deep: #d45535;
  --lf-warning: #f4c542;
  --lf-warning-light: #fef9e8;
  --lf-success: #5cb885;
  --lf-danger: #e05555;
  --lf-radius-sm: 6px;
  --lf-radius: 10px;
  --lf-radius-lg: 16px;
  --lf-radius-full: 20px;
  --lf-shadow-card: 0 2px 12px rgba(61, 50, 40, 0.06);
  --lf-shadow-hover: 0 4px 20px rgba(61, 50, 40, 0.10);
  --lf-shadow-button: 0 2px 8px rgba(242, 107, 75, 0.25);
}
```

- [ ] **Step 2: 替换 `body` 样式**

```css
body {
  min-width: 320px;
  font-family: system-ui, 'PingFang SC', 'Microsoft YaHei', 'Hiragino Sans GB', sans-serif;
  color: var(--lf-text);
  background: var(--lf-bg);
}
```

去掉原来的 5 层渐变 + 条纹 + 径向光晕。

- [ ] **Step 3: 调整 `.main-container`**

```css
.main-container {
  width: min(960px, calc(100% - 32px));
  margin: 0 auto;
  padding: 24px 16px 48px;
  min-height: calc(100dvh - 64px);
}
```

- [ ] **Step 4: 替换所有 Element Plus 全局覆盖样式**

完整替换 `.el-card` 到 `.el-empty__description p` 之间的所有样式为：

```css
/* Cards */
.el-card {
  --el-card-border-color: var(--lf-border);
  --el-card-bg-color: var(--lf-card);
  --el-card-border-radius: var(--lf-radius);
  color: var(--lf-text);
  box-shadow: var(--lf-shadow-card);
}

/* Buttons */
.el-button {
  border-radius: var(--lf-radius-full);
  font-weight: 600;
  transition: all 160ms ease;
}

.el-button--primary {
  --el-button-bg-color: var(--lf-accent);
  --el-button-border-color: var(--lf-accent);
  --el-button-text-color: #ffffff;
  --el-button-hover-bg-color: var(--lf-accent-hover);
  --el-button-hover-border-color: var(--lf-accent-hover);
  --el-button-active-bg-color: var(--lf-accent-deep);
  --el-button-active-border-color: var(--lf-accent-deep);
  box-shadow: var(--lf-shadow-button);
}

.el-button--default {
  --el-button-bg-color: var(--lf-card);
  --el-button-border-color: var(--lf-border);
  --el-button-text-color: var(--lf-text);
  --el-button-hover-bg-color: var(--lf-accent-light);
  --el-button-hover-border-color: var(--lf-accent);
  --el-button-hover-text-color: var(--lf-accent);
}

/* Inputs */
.el-input__wrapper,
.el-textarea__inner,
.el-select__wrapper {
  border-radius: var(--lf-radius-sm);
  background: var(--lf-card);
  box-shadow: 0 0 0 1px var(--lf-border) inset;
}

.el-input__wrapper.is-focus,
.el-textarea__inner:focus,
.el-select__wrapper.is-focused {
  box-shadow: 0 0 0 1px var(--lf-accent) inset, 0 0 0 3px rgba(242, 107, 75, 0.12);
}

.el-input__inner,
.el-textarea__inner {
  color: var(--lf-text);
}

.el-input__inner::placeholder,
.el-textarea__inner::placeholder {
  color: var(--lf-muted);
}

/* Form labels & misc */
.el-form-item__label,
.el-checkbox,
.el-radio,
.el-pagination__total,
.el-pagination__sizes,
.el-pagination button,
.el-pager li {
  color: var(--lf-text-secondary);
}

/* Dropdowns & overlays */
.el-select-dropdown,
.el-picker-panel,
.el-message-box,
.el-dialog {
  background: var(--lf-card);
  border: 1px solid var(--lf-border);
  color: var(--lf-text);
  border-radius: var(--lf-radius-lg);
  box-shadow: var(--lf-shadow-hover);
}

.el-select-dropdown__item:hover,
.el-select-dropdown__item.is-hovering {
  background: var(--lf-accent-light);
}

.el-select-dropdown__item.selected {
  color: var(--lf-accent);
  font-weight: 600;
}

.el-popper.is-light {
  background: var(--lf-card);
  border: 1px solid var(--lf-border);
  color: var(--lf-text);
}

/* Dialog */
.el-dialog__header {
  padding: 20px 24px 0;
}

.el-dialog__body {
  padding: 16px 24px;
}

.el-dialog__footer {
  padding: 0 24px 20px;
}

/* Empty state */
.el-empty__description p {
  color: var(--lf-muted);
}

/* Message box */
.el-message-box__title {
  color: var(--lf-text);
}

.el-message-box__message {
  color: var(--lf-text-secondary);
}

/* Pagination active */
.el-pager li.is-active {
  background: var(--lf-accent);
  color: #ffffff;
  border-radius: var(--lf-radius-sm);
}

.el-pager li:hover {
  color: var(--lf-accent);
}

/* Date picker */
.el-date-table td.current:not(.disabled) .el-date-table-cell__text {
  background: var(--lf-accent);
  border-radius: var(--lf-radius-sm);
}

.el-date-table td.today .el-date-table-cell__text {
  color: var(--lf-accent);
}

/* Tabs override for search quick-tabs */
.el-radio-group .el-radio-button__inner {
  border-color: var(--lf-border);
  background: var(--lf-card);
  color: var(--lf-text-secondary);
}

.el-radio-group .el-radio-button__original-radio:checked + .el-radio-button__inner {
  background: var(--lf-accent);
  border-color: var(--lf-accent);
  color: #ffffff;
  box-shadow: none;
}
```

- [ ] **Step 5: 添加移动端响应式**

```css
@media (max-width: 768px) {
  .main-container {
    width: min(100% - 16px, 960px);
    padding-top: 16px;
  }

  .el-button {
    border-radius: var(--lf-radius);
  }
}
```

替换原来的 `@media (max-width: 720px)` 块。

- [ ] **Step 6: 构建验证**

```bash
cd frontend && npx vite build
```

确认无 CSS 编译错误。

- [ ] **Step 7: Commit**

```bash
git add frontend/src/App.vue
git commit -m "refactor: replace dark cyber theme with warm notebook palette

- Replace CSS variables: cream bg, coral accent, warm text
- Remove 5-layer gradient body background, use solid warm cream
- Remove all backdrop-filter blur from Element Plus overrides
- Redesign buttons: coral primary with capsule radius
- Redesign inputs: white bg, warm borders, coral focus ring
- Unify main container to 960px, mobile breakpoint to 768px
- Remove glassmorphism from all global component styles"
```

---

### Task 2: NavBar.vue 导航栏

**Files:**
- Modify: `frontend/src/components/NavBar.vue`

- [ ] **Step 1: 重写模板 — 去掉英文副标题和绿色方块 logo**

将 `<template>` 块替换为：

```html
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
```

- [ ] **Step 2: 去掉不再需要的 import**

将 `<script setup>` 中的 `useRouter` import 改为只需要 `import { useRouter } from 'vue-router'`（保留，因为 `handleLogout` 用到 `router.push`）。

去掉 `ElMessage` import 中不需要的部分。实际保持 script 不变即可，只需确认 `Plus` 图标不再在 NavBar 中使用（因为发布按钮从 `el-button` 改成了 nav-link）。

Script 保持：
```js
import { useRouter } from 'vue-router'
import { isLoggedIn, logout } from '../utils/auth'
import { ElMessage } from 'element-plus'
```

- [ ] **Step 3: 完整替换 scoped 样式**

```css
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
```

- [ ] **Step 4: 构建验证**

```bash
cd frontend && npx vite build
```

- [ ] **Step 5: Commit**

```bash
git add frontend/src/components/NavBar.vue
git commit -m "refactor: redesign NavBar with warm notebook style

- Replace green icon square with 📌 emoji
- Remove English subtitle 'Campus Signal Desk'
- Replace glassmorphism with solid warm bg
- Active link style: coral underline instead of bg block
- Publish/Register buttons: coral capsule pills
- Remove Element Plus button dependency in navbar"
```

---

### Task 3: ItemCard.vue 物品卡片

**Files:**
- Modify: `frontend/src/components/ItemCard.vue`

- [ ] **Step 1: 替换模板**

```html
<template>
  <article class="item-card" @click="goDetail">
    <div class="item-visual" :class="{ empty: !item.imageUrl }">
      <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.title" loading="lazy" />
      <div v-else class="visual-placeholder">
        <span class="placeholder-emoji">{{ item.type === 0 ? '🔍' : '📦' }}</span>
        <span class="placeholder-label">{{ item.type === 0 ? '失物' : '招领' }}</span>
      </div>
    </div>

    <div class="item-main">
      <div class="item-header">
        <div class="tag-row">
          <span class="type-pill" :class="item.type === 0 ? 'lost' : 'found'">
            {{ item.type === 0 ? '失物' : '招领' }}
          </span>
          <span class="status-pill" :class="{ done: item.status === 1 }">
            {{ item.status === 1 ? '已完成' : '待处理' }}
          </span>
        </div>
        <span class="time">{{ item.createTime }}</span>
      </div>

      <h3 class="title">{{ item.title }}</h3>
      <p class="description">{{ item.description }}</p>

      <div class="item-meta">
        <span v-if="item.category">
          <el-icon><Collection /></el-icon> {{ item.category }}
        </span>
        <span v-if="item.location">
          <el-icon><Location /></el-icon> {{ item.location }}
        </span>
        <span>
          <el-icon><View /></el-icon> {{ item.viewCount || 0 }} 次浏览
        </span>
      </div>

      <div class="item-footer">
        <span class="nickname">{{ item.nickname || '匿名' }}</span>
        <span class="detail-link">
          查看详情
          <el-icon><ArrowRight /></el-icon>
        </span>
      </div>
    </div>
  </article>
</template>
```

- [ ] **Step 2: 替换类型码 computed**

将 `typeCode` computed 移除（不再使用），更新 script：

```js
import { useRouter } from 'vue-router'

const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
})

const router = useRouter()

const goDetail = () => {
  router.push(`/item/${props.item.id}`)
}
```

- [ ] **Step 3: 完整替换 scoped 样式**

```css
.item-card {
  display: grid;
  grid-template-columns: 168px minmax(0, 1fr);
  gap: 16px;
  min-height: 160px;
  padding: 16px;
  border: 1px solid var(--lf-border);
  border-left: 4px solid transparent;
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
  cursor: pointer;
  transition: border-color 160ms ease, border-left-color 160ms ease, box-shadow 160ms ease;
}

.item-card:hover {
  border-color: var(--lf-accent);
  border-left-color: var(--lf-accent);
  box-shadow: var(--lf-shadow-hover);
}

.item-visual {
  position: relative;
  overflow: hidden;
  border-radius: var(--lf-radius-sm);
  background: var(--lf-bg);
  aspect-ratio: 1 / 0.86;
}

.item-visual img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.item-visual.empty {
  display: grid;
  place-items: center;
  border: 1px solid var(--lf-border-light);
  background: var(--lf-card-warm);
}

.visual-placeholder {
  display: grid;
  gap: 6px;
  justify-items: center;
}

.placeholder-emoji {
  font-size: 36px;
  line-height: 1;
}

.placeholder-label {
  color: var(--lf-muted);
  font-size: 12px;
  font-weight: 600;
}

.item-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.item-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.tag-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.type-pill,
.status-pill {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 3px 10px;
  border-radius: var(--lf-radius-full);
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
}

.type-pill.lost {
  background: var(--lf-accent);
}

.type-pill.found {
  background: var(--lf-success);
}

.status-pill {
  color: var(--lf-text-secondary);
  background: var(--lf-warning-light);
}

.status-pill.done {
  color: var(--lf-muted);
  background: var(--lf-border-light);
}

.title {
  margin: 10px 0 6px;
  color: var(--lf-text);
  font-size: 17px;
  font-weight: 600;
  line-height: 1.35;
}

.description {
  display: -webkit-box;
  overflow: hidden;
  color: var(--lf-text-secondary);
  font-size: 14px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.time {
  color: var(--lf-muted);
  font-size: 12px;
  white-space: nowrap;
}

.item-meta {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 12px;
  font-size: 13px;
  color: var(--lf-muted);
}

.item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  margin-top: auto;
  padding-top: 12px;
}

.nickname {
  font-size: 12px;
  color: var(--lf-muted);
}

.detail-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--lf-accent);
  font-size: 13px;
  font-weight: 600;
}

@media (max-width: 768px) {
  .item-card {
    grid-template-columns: 1fr;
  }

  .item-visual {
    aspect-ratio: 16 / 9;
  }

  .item-header,
  .item-footer {
    flex-direction: column;
    align-items: flex-start;
  }
}
```

- [ ] **Step 4: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/components/ItemCard.vue
git commit -m "refactor: redesign ItemCard with warm sticky-note style

- Replace scanline/gradient placeholder with emoji icons
- White card bg with subtle shadow, remove glassmorphism
- Hover: coral left border bar instead of translateY lift
- Pills: solid coral/success bg instead of translucent
- Remove typeCode computed (no longer needed)"
```

---

### Task 4: Home.vue 首页

**Files:**
- Modify: `frontend/src/views/Home.vue`

- [ ] **Step 1: 替换模板**

```html
<template>
  <div class="home">
    <section class="hero">
      <div class="hero-content">
        <h1>丢了东西？来这里找找。</h1>
        <p>发布失物或招领信息，按分类和状态快速筛选，让物品回到正确的人手里。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="goPublish">
            <el-icon><Plus /></el-icon>
            发布信息
          </el-button>
          <el-button size="large" @click="handleReset">查看全部</el-button>
        </div>
      </div>
      <div class="stats-board">
        <div class="stat-item">
          <span class="stat-label">全部信息</span>
          <strong class="stat-value">{{ total }}</strong>
        </div>
        <div class="stat-item">
          <span class="stat-label">当前页待处理</span>
          <strong class="stat-value accent">{{ activeCount }}</strong>
        </div>
        <div class="stat-item">
          <span class="stat-label">当前页已完成</span>
          <strong class="stat-value success">{{ finishedCount }}</strong>
        </div>
      </div>
    </section>

    <section class="search-section">
      <div class="search-tabs">
        <button :class="{ active: query.type === undefined }" @click="setType(undefined)">全部</button>
        <button :class="{ active: query.type === 0 }" @click="setType(0)">失物</button>
        <button :class="{ active: query.type === 1 }" @click="setType(1)">招领</button>
      </div>

      <el-form :model="query" class="search-form">
        <el-form-item class="keyword-field">
          <el-input
            v-model="query.keyword"
            placeholder="搜索标题、描述"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.category" placeholder="分类" clearable>
            <el-option label="全部分类" value="" />
            <el-option label="校园卡" value="校园卡" />
            <el-option label="电子产品" value="电子产品" />
            <el-option label="书籍" value="书籍" />
            <el-option label="衣物" value="衣物" />
            <el-option label="钥匙" value="钥匙" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable>
            <el-option label="全部状态" :value="undefined" />
            <el-option label="待处理" :value="0" />
            <el-option label="已完成" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item class="search-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <div class="feed-header">
      <h2>最新发布</h2>
      <span class="result-count">共 {{ total }} 条</span>
    </div>

    <div v-loading="loading" class="item-list" element-loading-background="rgba(253, 246, 238, 0.6)">
      <ItemCard v-for="item in list" :key="item.id" :item="item" />
      <div v-if="!loading && list.length === 0" class="empty-state">
        <div class="empty-illustration">📭</div>
        <h3>还没有匹配的信息</h3>
        <p>换个关键词试试，或者发布第一条失物招领</p>
        <el-button type="primary" @click="goPublish">发布信息</el-button>
      </div>
    </div>

    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 30]"
        layout="total, sizes, prev, pager, next"
        @change="loadData"
      />
    </div>
  </div>
</template>
```

- [ ] **Step 2: Script 不变**

Script 保持不变（`ItemCard` import 和所有逻辑不修改）。

- [ ] **Step 3: 完整替换 scoped 样式**

```css
.home {
  display: grid;
  gap: 20px;
}

/* Hero */
.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(240px, 0.8fr);
  gap: 24px;
  padding: 32px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius-lg);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.hero-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hero h1 {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.35;
  color: var(--lf-text);
  margin: 0 0 8px;
}

.hero p {
  color: var(--lf-text-secondary);
  font-size: 15px;
  line-height: 1.7;
  margin: 0 0 20px;
}

.hero-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

/* Stats */
.stats-board {
  display: grid;
  gap: 8px;
  align-self: end;
  padding: 16px;
  border: 1px solid var(--lf-border-light);
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  padding: 10px 0;
  border-bottom: 1px solid var(--lf-border-light);
}

.stat-item:last-child {
  border-bottom: 0;
}

.stat-label {
  color: var(--lf-muted);
  font-size: 13px;
}

.stat-value {
  color: var(--lf-text);
  font-size: 28px;
  font-weight: 700;
}

.stat-value.accent {
  color: var(--lf-accent);
}

.stat-value.success {
  color: var(--lf-success);
}

/* Search */
.search-section {
  padding: 20px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.search-tabs {
  display: flex;
  gap: 0;
  margin-bottom: 16px;
  border-bottom: 1px solid var(--lf-border-light);
}

.search-tabs button {
  padding: 10px 20px;
  border: none;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: var(--lf-text-secondary);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: color 160ms ease, border-color 160ms ease;
}

.search-tabs button:hover {
  color: var(--lf-text);
}

.search-tabs button.active {
  color: var(--lf-accent);
  border-bottom-color: var(--lf-accent);
}

.search-form {
  display: grid;
  grid-template-columns: minmax(200px, 1fr) 150px 140px auto;
  gap: 8px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.keyword-field {
  min-width: 0;
}

.search-actions {
  white-space: nowrap;
}

/* Feed */
.feed-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  padding: 4px 0 0;
}

.feed-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: var(--lf-text);
  margin: 0;
}

.result-count {
  color: var(--lf-muted);
  font-size: 13px;
}

/* Item list */
.item-list {
  min-height: 200px;
  display: grid;
  gap: 12px;
}

/* Empty state */
.empty-state {
  display: grid;
  justify-items: center;
  gap: 12px;
  padding: 48px 20px;
  text-align: center;
}

.empty-illustration {
  font-size: 56px;
  line-height: 1;
  margin-bottom: 4px;
}

.empty-state h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--lf-text);
  margin: 0;
}

.empty-state p {
  color: var(--lf-muted);
  font-size: 14px;
  margin: 0;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

@media (max-width: 768px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 24px;
  }

  .hero h1 {
    font-size: 24px;
  }

  .search-form {
    grid-template-columns: 1fr 1fr;
  }

  .keyword-field,
  .search-actions {
    grid-column: 1 / -1;
  }

  .search-tabs {
    overflow-x: auto;
  }
}

@media (max-width: 480px) {
  .search-form {
    grid-template-columns: 1fr;
  }
}
```

- [ ] **Step 4: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/views/Home.vue
git commit -m "refactor: redesign Home page with warm notebook style

- Remove hero pseudo-element circle and gradient backgrounds
- Replace AI copy: remove 'Lost and Found Matrix' kicker, simplify heading
- Stats board: white warm card instead of glass panel
- Search tabs: underline style instead of capsule toggle group
- Remove 'Live Board' kicker, keep '最新发布'
- Empty state: emoji illustration instead of dashed border box
- Unify responsive breakpoint to 768px"
```

---

### Task 5: Publish.vue 发布页

**Files:**
- Modify: `frontend/src/views/Publish.vue`

- [ ] **Step 1: 替换模板**

```html
<template>
  <div class="publish-container">
    <section class="publish-grid">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="publish-form"
      >
        <h1 class="form-title">发布信息</h1>

        <div class="type-switch">
          <button :class="{ active: form.type === 0 }" type="button" @click="form.type = 0">
            <el-icon><Warning /></el-icon>
            我丢了东西
          </button>
          <button :class="{ active: form.type === 1 }" type="button" @click="form.type = 1">
            <el-icon><CircleCheck /></el-icon>
            我捡到东西
          </button>
        </div>

        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：图书馆二楼遗失黑色耳机" maxlength="100" show-word-limit />
        </el-form-item>

        <div class="form-row">
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="请选择分类">
              <el-option label="校园卡" value="校园卡" />
              <el-option label="电子产品" value="电子产品" />
              <el-option label="书籍" value="书籍" />
              <el-option label="衣物" value="衣物" />
              <el-option label="钥匙" value="钥匙" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="发生时间" prop="eventTime">
            <el-date-picker
              v-model="form.eventTime"
              type="datetime"
              placeholder="选择日期时间"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
        </div>

        <el-form-item label="地点" prop="location">
          <el-input v-model="form.location" placeholder="例如：三食堂门口、教学楼 A305" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="图片链接" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="可粘贴物品图片 URL，便于他人辨认" />
        </el-form-item>

        <el-form-item label="详细描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="描述品牌、颜色、特殊标记、丢失或拾取经过"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <div class="form-row">
          <el-form-item label="联系人" prop="contactName">
            <el-input v-model="form.contactName" placeholder="你的姓名或昵称" maxlength="50" />
          </el-form-item>
          <el-form-item label="联系方式" prop="contactInfo">
            <el-input v-model="form.contactInfo" placeholder="微信、QQ、手机号或邮箱" maxlength="100" show-word-limit />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            <el-icon><Upload /></el-icon>
            发布信息
          </el-button>
          <el-button size="large" @click="handleCancel">取消</el-button>
        </div>
      </el-form>

      <aside class="preview-panel">
        <span class="preview-label">实时预览</span>
        <div class="preview-visual" :class="{ empty: !imagePreview }">
          <img v-if="imagePreview" :src="imagePreview" :alt="form.title || '物品图片预览'" />
          <div v-else class="preview-placeholder">
            <span class="preview-emoji">{{ form.type === 0 ? '🔍' : '📦' }}</span>
            <span class="preview-hint">{{ form.type === 0 ? '失物' : '招领' }}</span>
          </div>
        </div>
        <div class="preview-card">
          <div class="preview-tags">
            <span :class="form.type === 0 ? 'lost' : 'found'">{{ form.type === 0 ? '失物' : '招领' }}</span>
            <span>待处理</span>
          </div>
          <h2>{{ form.title || '填写标题后会在这里显示' }}</h2>
          <p>{{ form.description || '详细描述会帮助同学快速确认物品是否属于自己。' }}</p>
          <dl>
            <div>
              <dt>分类</dt>
              <dd>{{ form.category || '未选择' }}</dd>
            </div>
            <div>
              <dt>地点</dt>
              <dd>{{ form.location || '待补充' }}</dd>
            </div>
            <div>
              <dt>联系</dt>
              <dd>{{ form.contactInfo || '待补充' }}</dd>
            </div>
          </dl>
        </div>
      </aside>
    </section>
  </div>
</template>
```

- [ ] **Step 2: Script 不变**

逻辑完全不变。

- [ ] **Step 3: 完整替换 scoped 样式**

```css
.publish-container {
  display: grid;
  gap: 20px;
}

.publish-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 20px;
  align-items: start;
}

.publish-form,
.preview-panel {
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.publish-form {
  padding: 28px;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--lf-text);
  margin: 0 0 20px;
}

.type-switch {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 20px;
}

.type-switch button {
  min-height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  color: var(--lf-text-secondary);
  background: var(--lf-card);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 160ms ease;
}

.type-switch button:hover {
  border-color: var(--lf-accent);
  color: var(--lf-accent);
}

.type-switch button.active {
  color: #ffffff;
  border-color: var(--lf-accent);
  background: var(--lf-accent);
  box-shadow: var(--lf-shadow-button);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-row :deep(.el-date-editor.el-input) {
  width: 100%;
}

.form-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  padding-top: 8px;
}

/* Preview */
.preview-panel {
  position: sticky;
  top: 80px;
  display: grid;
  gap: 12px;
  padding: 16px;
}

.preview-label {
  color: var(--lf-muted);
  font-size: 12px;
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0;
}

.preview-visual {
  overflow: hidden;
  border-radius: var(--lf-radius-sm);
  aspect-ratio: 4 / 3;
  background: var(--lf-bg);
}

.preview-visual img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.preview-visual.empty {
  display: grid;
  place-items: center;
  border: 1px solid var(--lf-border-light);
  background: var(--lf-card-warm);
}

.preview-placeholder {
  display: grid;
  gap: 6px;
  justify-items: center;
}

.preview-emoji {
  font-size: 48px;
  line-height: 1;
}

.preview-hint {
  color: var(--lf-muted);
  font-size: 12px;
  font-weight: 600;
}

.preview-card {
  padding: 14px;
  border: 1px solid var(--lf-border-light);
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
}

.preview-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.preview-tags span {
  padding: 3px 10px;
  border-radius: var(--lf-radius-full);
  font-size: 12px;
  font-weight: 600;
  color: var(--lf-text-secondary);
  background: var(--lf-border-light);
}

.preview-tags .lost {
  color: #ffffff;
  background: var(--lf-accent);
}

.preview-tags .found {
  color: #ffffff;
  background: var(--lf-success);
}

.preview-card h2 {
  margin: 12px 0 6px;
  font-size: 18px;
  font-weight: 600;
  line-height: 1.35;
  color: var(--lf-text);
}

.preview-card p {
  display: -webkit-box;
  overflow: hidden;
  color: var(--lf-text-secondary);
  font-size: 14px;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
}

.preview-card dl {
  display: grid;
  gap: 8px;
  margin-top: 14px;
}

.preview-card dl div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding-top: 8px;
  border-top: 1px solid var(--lf-border-light);
}

.preview-card dt {
  color: var(--lf-muted);
  font-size: 12px;
}

.preview-card dd {
  color: var(--lf-text);
  text-align: right;
  word-break: break-all;
  font-size: 13px;
}

@media (max-width: 768px) {
  .publish-grid {
    grid-template-columns: 1fr;
  }

  .preview-panel {
    position: static;
  }

  .form-row,
  .type-switch {
    grid-template-columns: 1fr;
  }

  .publish-form {
    padding: 20px;
  }
}
```

- [ ] **Step 4: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/views/Publish.vue
git commit -m "refactor: redesign Publish page with warm notebook style

- Remove hero banner with 'Create Signal' kicker and giant heading
- Simple '发布信息' title inline in form
- Type toggle: coral accent on active, remove green glow
- Preview panel: warm card bg, emoji placeholder instead of scanlines
- Remove '实时预览' English-style kicker styling"
```

---

### Task 6: ItemDetail.vue 详情页

**Files:**
- Modify: `frontend/src/views/ItemDetail.vue`

- [ ] **Step 1: 替换模板**

```html
<template>
  <div class="detail-container" v-loading="loading">
    <section v-if="item" class="detail-card">
      <div class="detail-header">
        <div>
          <h1>{{ item.title }}</h1>
        </div>
        <div class="header-tags">
          <span class="type-pill" :class="item.type === 0 ? 'lost' : 'found'">
            {{ item.type === 0 ? '失物' : '招领' }}
          </span>
          <span class="status-pill" :class="{ done: item.status === 1 }">
            {{ item.status === 1 ? '已完成' : '待处理' }}
          </span>
        </div>
      </div>

      <div class="detail-grid">
        <div class="detail-visual" :class="{ empty: !item.imageUrl }">
          <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.title" />
          <div v-else class="visual-placeholder">
            <span class="placeholder-emoji">{{ item.type === 0 ? '🔍' : '📦' }}</span>
            <span>{{ item.type === 0 ? '失物' : '招领' }}</span>
          </div>
        </div>

        <div class="info-grid">
          <div v-if="item.category" class="info-item">
            <span>分类</span>
            <strong>{{ item.category }}</strong>
          </div>
          <div v-if="item.location" class="info-item">
            <span>地点</span>
            <strong>{{ item.location }}</strong>
          </div>
          <div v-if="item.eventTime" class="info-item">
            <span>时间</span>
            <strong>{{ item.eventTime }}</strong>
          </div>
          <div class="info-item">
            <span>浏览量</span>
            <strong>{{ item.viewCount }} 次</strong>
          </div>
          <div v-if="item.contactName" class="info-item">
            <span>联系人</span>
            <strong>{{ item.contactName }}</strong>
          </div>
          <div v-if="item.contactInfo" class="info-item">
            <span>联系方式</span>
            <strong>{{ item.contactInfo }}</strong>
          </div>
          <div class="info-item">
            <span>发布时间</span>
            <strong>{{ item.createTime }}</strong>
          </div>
          <div class="info-item">
            <span>发布者</span>
            <strong>{{ item.nickname || '匿名' }}</strong>
          </div>
        </div>
      </div>

      <div class="detail-desc">
        <h2>详细描述</h2>
        <p>{{ item.description }}</p>
      </div>

      <div v-if="isOwner()" class="detail-actions">
        <el-button type="primary" @click="handleEdit">修改</el-button>
        <el-button v-if="item.status === 0" type="success" @click="handleFinish">标记已完成</el-button>
        <el-button type="danger" @click="handleDelete">删除</el-button>
      </div>
    </section>

    <el-dialog v-model="editVisible" title="修改信息" width="600px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="类型">
          <el-radio-group v-model="editForm.type">
            <el-radio :value="0">失物</el-radio>
            <el-radio :value="1">招领</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editForm.category" style="width: 200px">
            <el-option label="校园卡" value="校园卡" />
            <el-option label="电子产品" value="电子产品" />
            <el-option label="书籍" value="书籍" />
            <el-option label="衣物" value="衣物" />
            <el-option label="钥匙" value="钥匙" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="editForm.location" />
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="editForm.eventTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="editForm.contactName" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="editForm.contactInfo" />
        </el-form-item>
        <el-form-item label="图片链接">
          <el-input v-model="editForm.imageUrl" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate">保存</el-button>
      </template>
    </el-dialog>

    <CommentList
      v-if="item"
      :item-id="item.id"
      :item-user-id="item.userId"
      @refresh="loadDetail"
    />
  </div>
</template>
```

- [ ] **Step 2: Script 不变**

- [ ] **Step 3: 完整替换 scoped 样式**

```css
.detail-container {
  max-width: 960px;
  margin: 0 auto;
}

.detail-card {
  display: grid;
  gap: 20px;
  padding: 28px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.detail-header h1 {
  margin: 0;
  color: var(--lf-text);
  font-size: 28px;
  font-weight: 700;
  line-height: 1.3;
}

.header-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.type-pill,
.status-pill {
  display: inline-flex;
  align-items: center;
  min-height: 26px;
  padding: 4px 12px;
  border-radius: var(--lf-radius-full);
  font-size: 12px;
  font-weight: 600;
}

.type-pill.lost {
  color: #ffffff;
  background: var(--lf-accent);
}

.type-pill.found {
  color: #ffffff;
  background: var(--lf-success);
}

.status-pill {
  color: var(--lf-text-secondary);
  background: var(--lf-warning-light);
}

.status-pill.done {
  color: var(--lf-muted);
  background: var(--lf-border-light);
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(260px, 0.9fr) minmax(0, 1.1fr);
  gap: 16px;
}

.detail-visual {
  overflow: hidden;
  border-radius: var(--lf-radius-sm);
  aspect-ratio: 4 / 3;
  background: var(--lf-bg);
}

.detail-visual img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.detail-visual.empty {
  display: grid;
  place-items: center;
  border: 1px solid var(--lf-border-light);
  background: var(--lf-card-warm);
}

.visual-placeholder {
  display: grid;
  gap: 6px;
  justify-items: center;
  color: var(--lf-muted);
  font-size: 12px;
  font-weight: 600;
}

.placeholder-emoji {
  font-size: 56px;
  line-height: 1;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.info-item {
  min-height: 72px;
  display: grid;
  align-content: space-between;
  gap: 6px;
  padding: 12px;
  border: 1px solid var(--lf-border-light);
  border-radius: var(--lf-radius-sm);
  background: var(--lf-card-warm);
}

.info-item span {
  color: var(--lf-muted);
  font-size: 12px;
}

.info-item strong {
  color: var(--lf-text);
  font-size: 14px;
  line-height: 1.35;
  word-break: break-word;
}

.detail-desc {
  padding: 20px;
  border: 1px solid var(--lf-border-light);
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
}

.detail-desc h2 {
  margin: 0 0 10px;
  color: var(--lf-text);
  font-size: 17px;
  font-weight: 600;
}

.detail-desc p {
  line-height: 1.8;
  color: var(--lf-text-secondary);
  white-space: pre-wrap;
  margin: 0;
}

.detail-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  padding-top: 16px;
  border-top: 1px solid var(--lf-border-light);
}

@media (max-width: 768px) {
  .detail-header,
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-header {
    flex-direction: column;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .detail-card {
    padding: 20px;
  }
}
```

- [ ] **Step 4: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/views/ItemDetail.vue
git commit -m "refactor: redesign ItemDetail with warm notebook style

- Remove 'Signal Detail' kicker from header
- White card bg, remove glassmorphism
- Image placeholder: emoji instead of scanline L/F letter
- Info grid: warm card-warm bg
- Description: card-warm bg section
- Unify responsive breakpoint to 768px"
```

---

### Task 7: Login.vue + Register.vue 登录注册

**Files:**
- Modify: `frontend/src/views/Login.vue`
- Modify: `frontend/src/views/Register.vue`

- [ ] **Step 1: 替换 Login.vue 样式**

模板保持不变。只替换 `<style scoped>` 块：

```css
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100dvh - 160px);
}

.login-card {
  width: min(100%, 400px);
  padding: 32px 28px;
  border: 1px solid var(--lf-border);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
  border-radius: var(--lf-radius-lg);
}

.title {
  text-align: center;
  margin: 0 0 28px;
  color: var(--lf-text);
  font-size: 24px;
  font-weight: 700;
}

.login-btn {
  width: 100%;
  border-radius: var(--lf-radius-full);
}

.footer-link {
  text-align: center;
  font-size: 14px;
  color: var(--lf-muted);
  margin-top: 4px;
}

.footer-link a {
  color: var(--lf-accent);
  font-weight: 600;
  text-decoration: none;
}

.footer-link a:hover {
  text-decoration: underline;
}
```

- [ ] **Step 2: 替换 Register.vue 样式**

```css
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100dvh - 160px);
}

.register-card {
  width: min(100%, 440px);
  padding: 32px 28px;
  border: 1px solid var(--lf-border);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
  border-radius: var(--lf-radius-lg);
}

.title {
  text-align: center;
  margin: 0 0 28px;
  color: var(--lf-text);
  font-size: 24px;
  font-weight: 700;
}

.register-btn {
  width: 100%;
  border-radius: var(--lf-radius-full);
}

.footer-link {
  text-align: center;
  font-size: 14px;
  color: var(--lf-muted);
  margin-top: 4px;
}

.footer-link a {
  color: var(--lf-accent);
  font-weight: 600;
  text-decoration: none;
}

.footer-link a:hover {
  text-decoration: underline;
}
```

- [ ] **Step 3: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/views/Login.vue frontend/src/views/Register.vue
git commit -m "refactor: redesign Login/Register with warm notebook style

- White card bg with shadow, remove gradient overlay and glassmorphism
- Capsule buttons (border-radius-full)
- Larger border-radius on cards (lg)
- Cleaner spacing, centered layout preserved"
```

---

### Task 8: Profile.vue + MyItems.vue 个人中心

**Files:**
- Modify: `frontend/src/views/Profile.vue`
- Modify: `frontend/src/views/MyItems.vue`

- [ ] **Step 1: 替换 Profile.vue 样式**

模板不变。替换 `<style scoped>`：

```css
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
```

- [ ] **Step 2: 替换 MyItems.vue 样式**

```css
.my-items {
  max-width: 960px;
  margin: 0 auto;
}

.my-items h2 {
  margin: 0 0 16px;
  color: var(--lf-text);
  font-size: 24px;
  font-weight: 700;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
```

- [ ] **Step 3: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/views/Profile.vue frontend/src/views/MyItems.vue
git commit -m "refactor: redesign Profile/MyItems with warm notebook style

- Replace gradient overlay cards with white cards + shadow
- Profile: increase card padding, larger border-radius
- MyItems: unify max-width to 960px"
```

---

### Task 9: CommentList.vue 评论区

**Files:**
- Modify: `frontend/src/components/CommentList.vue`

- [ ] **Step 1: 替换样式**

模板不变。替换 `<style scoped>`：

```css
.comment-section {
  margin-top: 20px;
  padding: 24px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.comment-section h3 {
  margin: 0 0 16px;
  color: var(--lf-text);
  font-size: 17px;
  font-weight: 600;
}

.comment-form {
  margin-bottom: 20px;
}

.submit-btn {
  margin-top: 8px;
}

.comment-login-hint {
  padding: 20px;
  text-align: center;
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
  margin-bottom: 20px;
  color: var(--lf-muted);
  font-size: 14px;
}

.comment-list {
  margin-top: 16px;
}

.comment-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--lf-border-light);
}

.comment-item:last-child {
  border-bottom: 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.comment-user {
  font-weight: 600;
  color: var(--lf-text);
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: var(--lf-muted);
}

.comment-content {
  color: var(--lf-text-secondary);
  line-height: 1.7;
  font-size: 14px;
}

.comment-actions {
  margin-top: 6px;
}
```

- [ ] **Step 2: 构建验证 + Commit**

```bash
cd frontend && npx vite build
git add frontend/src/components/CommentList.vue
git commit -m "refactor: redesign CommentList with warm notebook style

- White card bg with shadow, remove glassmorphism
- Login hint: warm card bg instead of dashed green border
- Comment dividers: warm light borders"
```

---

### Task 10: 空状态 SVG 插图 + 最终验证

**Files:**
- Create: `frontend/src/assets/empty-box.svg`
- Create: `frontend/src/assets/search-empty.svg`

由于这是纯视觉重设计，SVG 插图为可选增值。建议使用 emoji 作为轻量替代（已在 Task 4 Home.vue 空状态中使用 📭）。如果后续需要手绘 SVG，可单独追加。

- [ ] **Step 1: 最终构建验证**

```bash
cd frontend && npx vite build
```

确认所有页面无样式错误，构建成功。

- [ ] **Step 2: 启动开发服务器手动检查**

```bash
cd frontend && npx vite --host 0.0.0.0 &
```

浏览所有页面确认视觉效果。

- [ ] **Step 3: 最终 Commit**

```bash
git add -A
git commit -m "feat: complete warm notebook redesign of all frontend views

All pages redesigned from dark cyber theme to warm notebook sticky-note style:
- App.vue: new CSS variables, warm cream bg, Element Plus restyle
- NavBar: emoji logo, coral underline active state, capsule buttons
- Home: simplified hero, underline tabs, emoji empty state
- ItemCard: white card + coral left-border hover, emoji placeholder
- Publish: clean form layout, warm preview panel
- ItemDetail: white card detail, warm info grid
- Login/Register: white cards, capsule buttons
- Profile/MyItems: unified widths, warm cards
- CommentList: white card, warm dividers

Removed all AI-smell patterns: glassmorphism, scanlines, gradients,
geometric pseudo-elements, English kickers, oversized headings."
```

---

## Self-Review

**Spec coverage:**
- ✅ 色板/字体/间距/圆角/投影 → Task 1 CSS 变量
- ✅ 去掉玻璃拟态/渐变/伪元素 → 每个 Task 的样式替换
- ✅ 去掉英文 kicker → 每个 Task 的模板替换
- ✅ 统一 max-width 960px → 每个 Task
- ✅ 移动端断点 768px → 每个 Task
- ✅ 文案调整 → Task 4, 5, 6 的模板
- ✅ 空状态插图 → Task 10（用 emoji 轻量替代）
- ✅ Element Plus 重样式 → Task 1

**Placeholder scan:** 无 TBD/TODO/占位符。

**Type consistency:** 所有 CSS 变量名在 Task 1 定义，后续 Task 直接引用。无类型定义冲突。
