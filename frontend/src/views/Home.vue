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

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getItemList } from '../api/lostItem'
import ItemCard from '../components/ItemCard.vue'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  pageSize: 10,
  keyword: '',
  type: undefined,
  category: '',
  status: undefined,
})

const activeCount = computed(() => list.value.filter((item) => item.status === 0).length)
const finishedCount = computed(() => list.value.filter((item) => item.status === 1).length)

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: query.page,
      pageSize: query.pageSize,
      ...(query.keyword && { keyword: query.keyword }),
      ...(query.type !== undefined && query.type !== '' && { type: query.type }),
      ...(query.category && { category: query.category }),
      ...(query.status !== undefined && query.status !== '' && { status: query.status }),
    }
    const res = await getItemList(params)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

const setType = (type) => {
  query.type = type
  handleSearch()
}

const goPublish = () => {
  router.push('/publish')
}

const handleReset = () => {
  query.keyword = ''
  query.type = undefined
  query.category = ''
  query.status = undefined
  query.page = 1
  loadData()
}

// 初始加载
loadData()
</script>

<style scoped>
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
</style>
