<template>
  <div class="detail-container" v-loading="loading">
    <el-card v-if="item">
      <!-- 标题区域 -->
      <div class="detail-header">
        <h2>{{ item.title }}</h2>
        <div class="header-tags">
          <el-tag :type="item.type === 0 ? 'danger' : 'success'">
            {{ item.type === 0 ? '失物' : '招领' }}
          </el-tag>
          <el-tag :type="item.status === 1 ? 'info' : 'warning'">
            {{ item.status === 1 ? '已完成' : '待处理' }}
          </el-tag>
        </div>
      </div>

      <!-- 信息区域 -->
      <el-descriptions :column="2" border class="info-table">
        <el-descriptions-item v-if="item.category" label="分类">{{ item.category }}</el-descriptions-item>
        <el-descriptions-item v-if="item.location" label="地点">{{ item.location }}</el-descriptions-item>
        <el-descriptions-item v-if="item.eventTime" label="时间">{{ item.eventTime }}</el-descriptions-item>
        <el-descriptions-item label="浏览量">{{ item.viewCount }} 次</el-descriptions-item>
        <el-descriptions-item v-if="item.contactName" label="联系人">{{ item.contactName }}</el-descriptions-item>
        <el-descriptions-item v-if="item.contactInfo" label="联系方式">{{ item.contactInfo }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ item.createTime }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{ item.nickname || '匿名' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 描述 -->
      <div class="detail-desc">
        <h3>详细描述</h3>
        <p>{{ item.description }}</p>
      </div>

      <!-- 操作按钮（仅发布者可见） -->
      <div v-if="isOwner()" class="detail-actions">
        <el-button type="primary" @click="handleEdit">修改</el-button>
        <el-button v-if="item.status === 0" type="success" @click="handleFinish">标记已完成</el-button>
        <el-button type="danger" @click="handleDelete">删除</el-button>
      </div>
    </el-card>

    <!-- 修改对话框 -->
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
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdate">保存</el-button>
      </template>
    </el-dialog>

    <!-- 留言区域 -->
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
import { ElMessage, ElMessageBox } from 'element-plus'
import CommentList from '../components/CommentList.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const item = ref(null)
const editVisible = ref(false)
const editForm = ref({})

const loadDetail = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const res = await getItemDetail(id)
    item.value = res.data
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const isOwner = () => {
  const user = JSON.parse(localStorage.getItem('lost_found_user') || '{}')
  return user.id && item.value && user.id === item.value.userId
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
  max-width: 800px;
  margin: 0 auto;
}
.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.detail-header h2 {
  font-size: 20px;
  color: #303133;
}
.header-tags {
  display: flex;
  gap: 8px;
}
.info-table {
  margin-bottom: 20px;
}
.detail-desc {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 4px;
}
.detail-desc h3 {
  margin-bottom: 10px;
  font-size: 15px;
  color: #303133;
}
.detail-desc p {
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}
.detail-actions {
  display: flex;
  gap: 10px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}
</style>
