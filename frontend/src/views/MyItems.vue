<template>
  <div class="my-items">
    <h2>我的发布</h2>
    <div v-loading="loading">
      <ItemCard v-for="item in list" :key="item.id" :item="item" />
      <el-empty v-if="!loading && list.length === 0" description="还没有发布过信息" />
    </div>
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getMyItems } from '../api/lostItem'
import ItemCard from '../components/ItemCard.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyItems({ page: page.value, pageSize: pageSize.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

loadData()
</script>

<style scoped>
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
</style>
