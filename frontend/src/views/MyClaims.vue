<template>
  <div class="my-claims">
    <h2>我的认领</h2>
    <div v-loading="loading" class="claim-list">
      <div v-for="claim in list" :key="claim.id" class="claim-card">
        <div class="claim-head">
          <span class="claim-status" :class="statusClass(claim.status)">{{ statusText(claim.status) }}</span>
          <span class="claim-time">{{ claim.createTime }}</span>
        </div>
        <router-link class="claim-title" :to="`/item/${claim.itemId}`">
          {{ claim.itemTitle || '信息已删除' }}
        </router-link>
        <p class="claim-message">{{ claim.message }}</p>
        <div class="claim-foot">
          <span class="claim-contact">{{ claim.contactInfo ? `联系方式：${claim.contactInfo}` : '未填写联系方式' }}</span>
          <el-button v-if="claim.status === 0" type="danger" link @click="handleCancel(claim)">撤销申请</el-button>
        </div>
      </div>
      <el-empty v-if="!loading && list.length === 0" description="还没有认领申请" />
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
import { getMyClaims, cancelClaim } from '../api/claim'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

const statusText = (status) =>
  ({ 0: '待处理', 1: '已通过', 2: '已拒绝' }[status] || '未知')

const statusClass = (status) =>
  ({ 0: 'pending', 1: 'approved', 2: 'rejected' }[status] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyClaims({ page: page.value, pageSize: pageSize.value })
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const handleCancel = async (claim) => {
  try {
    await ElMessageBox.confirm('确定撤销这条认领申请？', '撤销申请', { type: 'warning' })
    await cancelClaim(claim.id)
    ElMessage.success('已撤销申请')
    await loadData()
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

loadData()
</script>

<style scoped>
.my-claims {
  max-width: 960px;
  margin: 0 auto;
}

.my-claims h2 {
  margin: 0 0 16px;
  color: var(--lf-text);
  font-size: 24px;
  font-weight: 700;
}

.claim-list {
  display: grid;
  gap: 12px;
  min-height: 120px;
}

.claim-card {
  padding: 18px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.claim-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.claim-status {
  padding: 3px 10px;
  border-radius: var(--lf-radius-full);
  font-size: 12px;
  font-weight: 600;
}

.claim-status.pending {
  color: var(--lf-text-secondary);
  background: var(--lf-warning-light);
}

.claim-status.approved {
  color: #ffffff;
  background: var(--lf-success);
}

.claim-status.rejected {
  color: var(--lf-muted);
  background: var(--lf-border-light);
}

.claim-time {
  margin-left: auto;
  color: var(--lf-muted);
  font-size: 12px;
}

.claim-title {
  color: var(--lf-text);
  font-size: 17px;
  font-weight: 600;
  text-decoration: none;
}

.claim-title:hover {
  color: var(--lf-accent);
}

.claim-message {
  margin: 8px 0 0;
  color: var(--lf-text-secondary);
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.claim-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--lf-border-light);
}

.claim-contact {
  color: var(--lf-muted);
  font-size: 13px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
