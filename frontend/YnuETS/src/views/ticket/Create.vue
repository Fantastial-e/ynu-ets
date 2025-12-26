<template>
  <div class="create-container page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">发起新工单申请</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="create-form">
        <el-form-item label="工单标题" prop="title">
          <el-input v-model="form.title" placeholder="请简要描述您的问题" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">

            <el-form-item label="业务分类" prop="category">
              <el-select v-model="form.category" class="w-full" placeholder="请选择">
                <el-option label="硬件故障" value="HARDWARE" />
                <el-option label="软件安装" value="SOFTWARE" />
                <el-option label="网络报修" value="NETWORK" />
                <el-option label="账号权限" value="ACCOUNT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">

            <el-form-item label="优先级" prop="priority">
              <el-select v-model="form.priority" class="w-full" placeholder="请选择">
                <el-option label="普通" value="LOW" />
                <el-option label="中等" value="MEDIUM" />
                <el-option label="紧急" value="HIGH" />
                <el-option label="特急" value="URGENT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="请详细说明问题..." />
        </el-form-item>


        <el-form-item label="证据附件">
          <el-upload
              action="#"
              list-type="picture-card"
              :auto-upload="true"
              :http-request="handleUpload"
              :on-remove="handleRemove"
              :on-preview="handlePreview"
              accept=".jpg,.jpeg,.png"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="el-upload__tip">支持多图上传，每张不超过5MB</div>
        </el-form-item>

        <el-form-item class="mt-4">
          <el-button type="primary" :loading="loading" @click="submitForm" size="large">确认提交</el-button>
          <el-button @click="$router.back()" size="large">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-dialog v-model="previewVisible">
      <img :src="previewImageUrl" style="width: 100%" alt="Preview" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createTicket } from '@/api/ticket'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const previewImageUrl = ref('')
const previewVisible = ref(false)

const uploadedUrls = ref([])

const form = reactive({
  title: '',
  description: '',
  category: 'HARDWARE',
  priority: 'MEDIUM',
  attachmentUrls: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请填写描述', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}


const handleUpload = async (options) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await request({
      url: '/file/upload',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (res.code === 200) {

      const url = res.data
      uploadedUrls.value.push({ uid: file.uid, url: url })
      ElMessage.success('上传成功')
      return url
    }
  } catch (error) {
    ElMessage.error('上传失败')
  }
}

const handleRemove = (file) => {

  uploadedUrls.value = uploadedUrls.value.filter(item => item.uid !== file.uid)
}

const handlePreview = (file) => {

  const target = uploadedUrls.value.find(item => item.uid === file.uid)
  previewImageUrl.value = target ? target.url : file.url
  previewVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {

        form.attachmentUrls = uploadedUrls.value.map(item => item.url).join(',')

        console.log('提交的数据内容:', form) // 调试用

        const res = await createTicket(form)
        if (res.code === 200) {
          ElMessage.success('工单已成功发布')
          router.push('/ticket/my')
        }
      } catch (err) {
        console.error('提交报错:', err)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.create-form { max-width: 800px; padding-top: 20px; }
.w-full { width: 100%; }
.mt-4 { margin-top: 20px; }
</style>