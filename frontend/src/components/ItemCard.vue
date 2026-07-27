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
</style>
