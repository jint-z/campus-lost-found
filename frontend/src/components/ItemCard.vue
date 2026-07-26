<template>
  <el-card class="item-card" shadow="hover" @click="goDetail">
    <div class="item-header">
      <el-tag :type="item.type === 0 ? 'danger' : 'success'" size="small">
        {{ item.type === 0 ? '失物' : '招领' }}
      </el-tag>
      <el-tag v-if="item.status === 1" type="info" size="small" class="status-tag">
        已完成
      </el-tag>
      <span class="title">{{ item.title }}</span>
    </div>
    <div class="item-meta">
      <span v-if="item.category">
        <el-icon><Collection /></el-icon> {{ item.category }}
      </span>
      <span v-if="item.location">
        <el-icon><Location /></el-icon> {{ item.location }}
      </span>
      <span>
        <el-icon><View /></el-icon> {{ item.viewCount }} 次浏览
      </span>
      <span class="time">{{ item.createTime }}</span>
    </div>
    <div class="item-footer">
      <span class="nickname">发布者：{{ item.nickname || '匿名' }}</span>
    </div>
  </el-card>
</template>

<script setup>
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
</script>

<style scoped>
.item-card {
  margin-bottom: 12px;
  cursor: pointer;
}
.item-card:hover {
  border-color: #409eff;
}
.item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}
.status-tag {
  margin-left: 0;
}
.item-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #909399;
}
.item-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}
.time {
  margin-left: auto;
}
.item-footer {
  margin-top: 10px;
  padding-top: 8px;
  border-top: 1px solid #ebeef5;
}
.nickname {
  font-size: 12px;
  color: #c0c4cc;
}
</style>
