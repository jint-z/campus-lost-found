<template>
  <div class="comment-section">
    <h3>留言 ({{ comments.length }})</h3>

    <!-- 发布留言 -->
    <div v-if="isLoggedIn()" class="comment-form">
      <el-input
        v-model="content"
        type="textarea"
        :rows="3"
        placeholder="输入你的留言..."
        maxlength="500"
        show-word-limit
      />
      <el-button type="primary" size="small" class="submit-btn" @click="handleSubmit">
        发布留言
      </el-button>
    </div>
    <div v-else class="comment-login-hint">
      <el-text type="info">请先登录后再留言</el-text>
    </div>

    <!-- 留言列表 -->
    <div v-if="comments.length > 0" class="comment-list">
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-header">
          <span class="comment-user">{{ comment.nickname || '匿名' }}</span>
          <span class="comment-time">{{ comment.createTime }}</span>
        </div>
        <div class="comment-content">{{ comment.content }}</div>
        <div v-if="canDelete(comment)" class="comment-actions">
          <el-button type="danger" link size="small" @click="handleDelete(comment.id)">
            删除
          </el-button>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂无留言" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { isLoggedIn } from '../utils/auth'
import { createComment, getCommentsByItemId, deleteComment } from '../api/comment'
import { ElMessage, ElMessageBox } from 'element-plus'

const props = defineProps({
  itemId: {
    type: [Number, String],
    required: true,
  },
  itemUserId: {
    type: [Number, String],
    default: null,
  },
})

const emit = defineEmits(['refresh'])
const comments = ref([])
const content = ref('')

// 加载留言
const loadComments = async () => {
  try {
    const res = await getCommentsByItemId(props.itemId)
    comments.value = res.data
  } catch (e) {
    // 错误已在拦截器处理
  }
}

// 发布留言
const handleSubmit = async () => {
  if (!content.value.trim()) {
    ElMessage.warning('留言内容不能为空')
    return
  }
  try {
    await createComment({
      itemId: Number(props.itemId),
      content: content.value.trim(),
    })
    ElMessage.success('留言成功')
    content.value = ''
    await loadComments()
    emit('refresh')
  } catch (e) {
    // 错误已在拦截器处理
  }
}

// 删除留言
const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该留言？', '提示', { type: 'warning' })
    await deleteComment(id)
    ElMessage.success('删除成功')
    await loadComments()
    emit('refresh')
  } catch (e) {
    if (e !== 'cancel') {
      // 错误已在拦截器处理
    }
  }
}

// 判断是否可删除：留言发布者 或 信息发布者
const canDelete = (comment) => {
  const user = JSON.parse(localStorage.getItem('lost_found_user') || '{}')
  return user.id === comment.userId || user.id === Number(props.itemUserId)
}

// 初始化
loadComments()
</script>

<style scoped>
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
</style>
