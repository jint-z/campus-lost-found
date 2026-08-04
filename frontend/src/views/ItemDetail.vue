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

      <div v-if="item && !isOwner() && isLoggedIn() && item.status === 0" class="claim-entry">
        <el-button type="primary" size="large" @click="openClaimDialog">
          <el-icon><Checked /></el-icon>
          申请认领
        </el-button>
        <p class="claim-tip">这确实是你的物品？提交认领说明，发布者确认后信息会标记为已完成。</p>
      </div>
    </section>

    <section v-if="item && isOwner() && claims.length > 0" class="claims-card">
      <div class="claims-header">
        <h2>认领申请（{{ claims.length }}）</h2>
      </div>
      <div v-for="claim in claims" :key="claim.id" class="claim-item">
        <div class="claim-head">
          <strong>{{ claim.nickname || '匿名' }}</strong>
          <span class="claim-status" :class="statusClass(claim.status)">{{ statusText(claim.status) }}</span>
          <span class="claim-time">{{ claim.createTime }}</span>
        </div>
        <p class="claim-message">{{ claim.message }}</p>
        <div class="claim-contact">联系方式：{{ claim.contactInfo || '未填写' }}</div>
        <div v-if="claim.status === 0" class="claim-actions">
          <el-button type="success" size="small" @click="handleApprove(claim)">通过认领</el-button>
          <el-button type="danger" size="small" @click="handleReject(claim)">拒绝</el-button>
        </div>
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

    <el-dialog v-model="claimVisible" title="申请认领" width="520px">
      <p class="claim-dialog-tip">请描述物品特征（品牌、颜色、特殊标记等），方便发布者确认物品属于你。</p>
      <el-form :model="claimForm" label-position="top">
        <el-form-item label="认领说明">
          <el-input
            v-model="claimForm.message"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="例如：品牌、颜色、特殊标记、丢失时间地点"
          />
        </el-form-item>
        <el-form-item label="联系方式（选填）">
          <el-input v-model="claimForm.contactInfo" maxlength="100" placeholder="微信 / QQ / 手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="claimVisible = false">取消</el-button>
        <el-button type="primary" :loading="claiming" @click="handleClaimSubmit">提交申请</el-button>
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

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getItemDetail, updateItem, deleteItem, finishItem } from '../api/lostItem'
import { createClaim, getClaimsByItemId, approveClaim, rejectClaim } from '../api/claim'
import { getUser, isLoggedIn } from '../utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import CommentList from '../components/CommentList.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const item = ref(null)
const editVisible = ref(false)
const editForm = ref({})
const claims = ref([])
const claimVisible = ref(false)
const claiming = ref(false)
const claimForm = ref({ message: '', contactInfo: '' })

const currentUser = getUser()

const loadDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getItemDetail(id)
    item.value = res.data
    if (isOwner()) {
      await loadClaims()
    }
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const isOwner = () => {
  return currentUser && currentUser.id && item.value && currentUser.id === item.value.userId
}

const statusText = (status) =>
  ({ 0: '待处理', 1: '已通过', 2: '已拒绝' }[status] || '未知')

const statusClass = (status) =>
  ({ 0: 'pending', 1: 'approved', 2: 'rejected' }[status] || '')

const loadClaims = async () => {
  try {
    const res = await getClaimsByItemId(item.value.id)
    claims.value = res.data || []
  } catch (e) {
    // 错误已在拦截器处理
  }
}

const openClaimDialog = () => {
  claimForm.value = { message: '', contactInfo: '' }
  claimVisible.value = true
}

const handleClaimSubmit = async () => {
  if (!claimForm.value.message.trim()) {
    ElMessage.warning('请填写认领说明')
    return
  }
  claiming.value = true
  try {
    await createClaim({
      itemId: Number(item.value.id),
      message: claimForm.value.message.trim(),
      contactInfo: claimForm.value.contactInfo.trim() || null,
    })
    ElMessage.success('认领申请已提交，请等待发布者确认')
    claimVisible.value = false
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    claiming.value = false
  }
}

const handleApprove = async (claim) => {
  try {
    await ElMessageBox.confirm(
      `确认通过 ${claim.nickname || '该同学'} 的认领？通过后信息将标记为已完成，其余申请自动拒绝。`,
      '通过认领',
      { type: 'success' }
    )
    await approveClaim(claim.id)
    ElMessage.success('已通过认领')
    await loadClaims()
    await loadDetail()
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

const handleReject = async (claim) => {
  try {
    await ElMessageBox.confirm('确定拒绝该认领申请？', '拒绝认领', { type: 'warning' })
    await rejectClaim(claim.id)
    ElMessage.success('已拒绝该申请')
    await loadClaims()
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

const handleEdit = () => {
  editForm.value = { ...item.value }
  editVisible.value = true
}

const handleUpdate = async () => {
  try {
    await updateItem(item.value.id, {
      type: editForm.value.type,
      title: editForm.value.title,
      description: editForm.value.description,
      category: editForm.value.category,
      location: editForm.value.location,
      eventTime: editForm.value.eventTime,
      contactName: editForm.value.contactName,
      contactInfo: editForm.value.contactInfo,
      imageUrl: editForm.value.imageUrl,
    })
    ElMessage.success('修改成功')
    editVisible.value = false
    await loadDetail()
  } catch (e) {
    // 错误已在拦截器处理
  }
}

const handleFinish = async () => {
  try {
    await ElMessageBox.confirm('确定标记为已完成？', '提示', { type: 'info' })
    await finishItem(item.value.id)
    ElMessage.success('操作成功')
    await loadDetail()
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定删除该信息？删除后不可恢复。', '警告', { type: 'warning' })
    await deleteItem(item.value.id)
    ElMessage.success('删除成功')
    router.push('/')
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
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

/* 认领 */
.claim-entry {
  display: grid;
  gap: 6px;
  padding-top: 16px;
  border-top: 1px solid var(--lf-border-light);
}

.claim-entry .el-button {
  justify-self: start;
}

.claim-tip {
  margin: 0;
  color: var(--lf-muted);
  font-size: 13px;
}

.claims-card {
  display: grid;
  gap: 12px;
  padding: 24px;
  border: 1px solid var(--lf-border);
  border-radius: var(--lf-radius);
  background: var(--lf-card);
  box-shadow: var(--lf-shadow-card);
}

.claims-header h2 {
  margin: 0;
  color: var(--lf-text);
  font-size: 20px;
  font-weight: 600;
}

.claim-item {
  padding: 16px;
  border: 1px solid var(--lf-border-light);
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
}

.claim-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.claim-head strong {
  color: var(--lf-text);
  font-size: 14px;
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

.claim-message {
  margin: 10px 0 0;
  color: var(--lf-text-secondary);
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.claim-contact {
  margin-top: 8px;
  color: var(--lf-muted);
  font-size: 13px;
}

.claim-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.claim-dialog-tip {
  margin: 0 0 12px;
  color: var(--lf-muted);
  font-size: 13px;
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
</style>
