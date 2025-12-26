<template>
  <div class="detail-container page-container" v-loading="loading">
    <el-page-header @back="$router.back()" class="mb-4">
      <template #content>
        <span class="font-bold">工单详情 #{{ ticket.id }}</span>
        <TicketStatusTag :status="ticket.status" class="ml-2" />
      </template>
    </el-page-header>

    <el-row :gutter="20">
      <el-col :span="16">

        <el-card class="mb-4">
          <template #header><div class="card-title">基本信息</div></template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="标题" :span="2">{{ ticket.title }}</el-descriptions-item>
            <el-descriptions-item label="业务分类">{{ categoryMap[ticket.category] || ticket.category }}</el-descriptions-item>
            <el-descriptions-item label="优先级">
              <el-tag :type="getPriorityType(ticket.priority)">{{ priorityMap[ticket.priority] || ticket.priority }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="问题描述" :span="2">
              <div class="pre-wrap">{{ ticket.description }}</div>
            </el-descriptions-item>
          </el-descriptions>

          <div v-if="images.length > 0" class="mt-4">
            <h4 class="sub-title">附件图片 ({{ images.length }})</h4>
            <div class="image-preview-list">
              <el-image
                  v-for="(url, index) in images"
                  :key="index"
                  :src="url"
                  :preview-src-list="images"
                  :initial-index="index"
                  class="thumb"
              />
            </div>
          </div>
        </el-card>

        <el-card v-if="ticket.resultDesc" class="result-card mb-4">
          <template #header><div class="card-title">处理反馈</div></template>
          <div class="result-text">{{ ticket.resultDesc }}</div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card header="流程执行">

          <div v-if="isMyTask && ticket.status === 'ASSIGNED'" class="action-box">
            <p class="box-hint">请在下方填写处理方案或结果：</p>
            <el-form label-position="top">
              <el-form-item label="处理结果说明">
                <el-input v-model="resolveForm.resultDesc" type="textarea" :rows="4" placeholder="请详细说明您是如何解决该问题的..." />
              </el-form-item>
              <el-button type="success" class="w-full" :loading="opLoading" @click="handleResolve">提交处理方案</el-button>
            </el-form>
          </div>

          <div v-else-if="userStore.isAdmin && ticket.status === 'CREATED'" class="action-box">
            <p class="box-hint">选择分配策略：</p>
            <el-radio-group v-model="assignForm.strategyType" class="mb-4">
              <el-radio label="random">随机分配</el-radio>
              <el-radio label="minLoad">最小负载</el-radio>
            </el-radio-group>
            <el-button type="primary" class="w-full" :loading="opLoading" @click="handleAssign">执行自动指派</el-button>
          </div>

          <div v-else-if="userStore.isAdmin && ticket.status === 'RESOLVED'" class="action-box">
            <p class="box-hint">技术人员已处理完成，请审核：</p>
            <div class="btn-group">
              <el-button type="success" @click="handleApprove">审批通过</el-button>
              <el-button type="danger" plain @click="handleReject">驳回</el-button>
            </div>
          </div>

          <el-empty v-else description="当前无需处理" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getTicketDetail, resolveTicket, assignTicket, approveTicket, rejectTicket } from '@/api/ticket'
import TicketStatusTag from '@/components/TicketStatusTag.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const ticket = ref({})
const loading = ref(false)
const opLoading = ref(false)

const categoryMap = { 'HARDWARE': '硬件故障', 'SOFTWARE': '软件安装', 'NETWORK': '网络报修', 'ACCOUNT': '账号权限' }
const priorityMap = { 'LOW': '普通', 'MEDIUM': '中等', 'HIGH': '紧急', 'URGENT': '特急' }

const isMyTask = computed(() => {
  const isHandler = userStore.userInfo.roleId === 3
  const isTargetHandler = String(ticket.value.handlerId) === String(userStore.userInfo.id)
  return isHandler && isTargetHandler
})

const images = computed(() => ticket.value.attachmentUrls ? ticket.value.attachmentUrls.split(',') : [])

const resolveForm = reactive({ resultDesc: '' })
const assignForm = reactive({ strategyType: 'minLoad' })

const getPriorityType = (p) => {
  const map = { 'URGENT': 'danger', 'HIGH': 'warning', 'MEDIUM': '', 'LOW': 'info' }
  return map[p] || 'info'
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getTicketDetail(route.params.id)
    ticket.value = res.data
  } finally {
    loading.value = false
  }
}

const handleResolve = async () => {
  if (!resolveForm.resultDesc) return ElMessage.warning('请填写处理结果说明')
  opLoading.value = true
  try {
    await resolveTicket({ ticketId: ticket.value.id, resultDesc: resolveForm.resultDesc })
    ElMessage.success('处理结果已提交，等待管理员审核')
    fetchDetail()
  } finally {
    opLoading.value = false
  }
}

const handleAssign = async () => {
  opLoading.value = true
  try {
    await assignTicket({ ticketId: ticket.value.id, strategyType: assignForm.strategyType })
    ElMessage.success('分配成功')
    fetchDetail()
  } finally {
    opLoading.value = false
  }
}

const handleApprove = async () => {
  await approveTicket(ticket.value.id)
  ElMessage.success('审批通过，已结单')
  fetchDetail()
}

const handleReject = async () => {
  await rejectTicket(ticket.value.id)
  ElMessage.warning('已驳回给处理人')
  fetchDetail()
}

onMounted(fetchDetail)
</script>

<style scoped lang="scss">
.card-title { font-weight: bold; }
.pre-wrap { white-space: pre-wrap; font-size: 14px; color: #606266; line-height: 1.6; }
.sub-title { font-size: 14px; margin-bottom: 10px; color: #303133; }
.image-preview-list {
  display: flex; gap: 10px; flex-wrap: wrap;
  .thumb { width: 100px; height: 100px; border-radius: 4px; border: 1px solid #eee; cursor: pointer; }
}
.result-card { border-left: 5px solid #67C23A; .result-text { color: #67C23A; font-weight: 500; } }
.action-box {
  .box-hint { font-size: 12px; color: #909399; margin-bottom: 15px; }
  .w-full { width: 100%; }
  .btn-group { display: flex; flex-direction: column; gap: 10px; .el-button { margin-left: 0; } }
}
</style>