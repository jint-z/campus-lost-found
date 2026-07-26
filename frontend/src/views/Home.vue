<template>
  <div class="home">
    <!-- 搜索筛选区域 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="搜索标题或描述..." clearable
                    @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.type" placeholder="类型" clearable style="width: 120px">
            <el-option label="全部" :value="undefined" />
            <el-option label="失物" :value="0" />
            <el-option label="招领" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.category" placeholder="分类" clearable style="width: 140px">
            <el-option label="全部" value="" />
            <el-option label="校园卡" value="校园卡" />
            <el-option label="电子产品" value="电子产品" />
            <el-option label="书籍" value="书籍" />
            <el-option label="衣物" value="衣物" />
            <el-option label="钥匙" value="钥匙" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
            <el-option label="全部" :value="undefined" />
            <el-option label="待处理" :value="0" />
            <el-option label="已完成" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 信息列表 -->
    <div v-loading="loading" class="item-list">
      <ItemCard v-for="item in list" :key="item.id" :item="item" />
      <el-empty v-if="!loading && list.length === 0" description="暂无数据" />
    </div>

    <!-- 分页 -->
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
import { reactive, ref } from 'vue'
import { getItemList } from '../api/lostItem'
import ItemCard from '../components/ItemCard.vue'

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
  max-width: 900px;
  margin: 0 auto;
}
.search-card {
  margin-bottom: 16px;
}
.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.item-list {
  min-height: 200px;
}
.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
