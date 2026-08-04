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

        <el-form-item label="物品图片">
          <div class="upload-row">
            <el-upload
              class="image-uploader"
              action="/api/upload"
              name="file"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              accept="image/*"
            >
              <div v-if="form.imageUrl" class="uploaded-box">
                <img :src="form.imageUrl" :alt="form.title || '物品图片'" />
                <span class="upload-mask">
                  <el-icon><Refresh /></el-icon>
                  更换图片
                </span>
              </div>
              <div v-else class="upload-box">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span class="upload-text">点击上传图片</span>
                <span class="upload-hint">支持 jpg / png / gif / webp，最大 10MB</span>
              </div>
            </el-upload>
            <el-input v-model="form.imageUrl" placeholder="或直接粘贴图片链接（选填）" clearable />
          </div>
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

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { createItem } from '../api/lostItem'
import { getToken } from '../utils/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

// 上传请求头：带上登录 Token
const uploadHeaders = { Authorization: `Bearer ${getToken()}` }

const form = reactive({
  type: 0,
  title: '',
  category: '',
  location: '',
  eventTime: '',
  description: '',
  contactName: '',
  contactInfo: '',
  imageUrl: '',
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入地点', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  imageUrl: [
    {
      type: 'url',
      message: '请输入完整的图片 URL',
      trigger: 'blur',
      transform: (value) => value || undefined,
    },
  ],
}

const imagePreview = computed(() => form.imageUrl.trim())

const beforeUpload = (file) => {
  if (!file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size / 1024 / 1024 >= 10) {
    ElMessage.error('图片不能超过 10MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.imageUrl = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('图片上传失败，请重试')
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await createItem({
      type: form.type,
      title: form.title,
      description: form.description,
      category: form.category,
      location: form.location,
      eventTime: form.eventTime || null,
      contactName: form.contactName,
      contactInfo: form.contactInfo,
      imageUrl: form.imageUrl || null,
    })
    ElMessage.success('发布成功')
    router.push('/')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  router.back()
}
</script>

<style scoped>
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

/* Upload */
.upload-row {
  display: grid;
  gap: 10px;
  width: 100%;
}

.image-uploader :deep(.el-upload) {
  width: 100%;
}

.upload-box,
.uploaded-box {
  position: relative;
  display: grid;
  place-items: center;
  gap: 6px;
  width: 100%;
  height: 180px;
  border: 1px dashed var(--lf-border-strong);
  border-radius: var(--lf-radius);
  background: var(--lf-card-warm);
  cursor: pointer;
  overflow: hidden;
  transition: border-color 160ms ease;
}

.upload-box:hover,
.uploaded-box:hover {
  border-color: var(--lf-accent);
}

.upload-icon {
  font-size: 28px;
  color: var(--lf-muted);
}

.upload-text {
  color: var(--lf-text-secondary);
  font-size: 14px;
  font-weight: 600;
}

.upload-hint {
  color: var(--lf-muted);
  font-size: 12px;
}

.uploaded-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  display: grid;
  place-items: center;
  padding: 6px 0;
  color: #ffffff;
  font-size: 12px;
  background: rgba(61, 50, 40, 0.55);
  opacity: 0;
  transition: opacity 160ms ease;
}

.uploaded-box:hover .upload-mask {
  opacity: 1;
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
</style>
