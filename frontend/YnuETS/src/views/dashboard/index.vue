<template>
  <div class="dashboard-container page-container">
    <!-- 欢迎 Banner -->
    <div class="welcome-banner mb-4">
      <div class="left">
        <h1>您好, {{ userStore.userInfo.nickName || userStore.userInfo.username }}! 欢迎使用云南大学统一工单管理系统</h1>
        <p>角色：{{ roleName }} | 今天是 {{ currentDate }}</p>
      </div>
      <el-button v-if="!isTechnical" type="primary" size="large" @click="$router.push('/ticket/create')">
        <el-icon class="mr-2"><Plus /></el-icon>发布工单请求
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="mb-4" v-loading="loading">
      <el-col :span="8">
        <div class="data-card border-blue">
          <div class="label">{{ isAdmin ? '全系统工单总量' : (isTechnical ? '我处理的任务数' : '我发起的申请') }}</div>
          <div class="value">{{ totalDisplayCount }}</div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="data-card border-orange">
          <div class="label">{{ isAdmin ? '待处理/待审批' : (isTechnical ? '待我解决任务' : '进行中工单') }}</div>
          <div class="value">{{ pendingCount }}</div>
        </div>
      </el-col>

      <el-col :span="8">
        <div class="data-card border-green">
          <div class="label">已结单归档</div>
          <div class="value">{{ closedCount }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 下方内容区 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card :header="isAdmin ? '全系统最近动态' : (isTechnical ? '分配给我的待办任务' : '我的最近工单')" shadow="never">
          <el-table :data="displayTableData" stripe>
            <el-table-column prop="title" label="工单标题" show-overflow-tooltip />
            <el-table-column label="优先级" width="100">
              <template #default="{row}">
                <el-tag :type="row.priority === 'URGENT' ? 'danger' : (row.priority === 'HIGH' ? 'warning' : 'info')" size="small">
                  {{ priorityMap[row.priority] || row.priority }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{row}">
                <TicketStatusTag :status="row.status" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{row}">
                <el-button link type="primary" @click="$router.push(`/ticket/detail/${row.id}`)">
                  {{ isTechnical || isAdmin ? '处理' : '详情' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card header="快速导航" shadow="never">
          <div class="shortcut-grid">
            <div class="item" v-if="isTechnical || isAdmin" @click="$router.push(isAdmin ? '/ticket/all' : '/ticket/tasks')">
              <el-icon color="#E6A23C"><Bell /></el-icon>
              <span>{{ isAdmin ? '全量监控' : '待办任务' }}</span>
            </div>
            <div class="item" @click="$router.push('/ticket/my')">
              <el-icon color="#409EFF"><List /></el-icon>
              <span>我的申请</span>
            </div>
            <div class="item" @click="$router.push('/profile')">
              <el-icon color="#67C23A"><User /></el-icon>
              <span>个人中心</span>
            </div>
            <div class="item" v-if="isAdmin" @click="$router.push('/user-manager')">
              <el-icon color="#909399"><Setting /></el-icon>
              <span>账户管理</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyTickets, getMyTasks, getAllTickets } from '@/api/ticket'
import TicketStatusTag from '@/components/TicketStatusTag.vue'

const userStore = useUserStore()
const loading = ref(false)
const tickets = ref([])
const tasks = ref([])
const allTickets = ref([])

const priorityMap = { 'LOW': '普通', 'MEDIUM': '中等', 'HIGH': '紧急', 'URGENT': '特急' }
const currentDate = new Date().toLocaleDateString('zh-CN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })

const isTechnical = computed(() => Number(userStore.userInfo.roleId) === 3)
const isAdmin = computed(() => Number(userStore.userInfo.roleId) === 1)
const roleName = computed(() => isAdmin.value ? '系统管理员' : (isTechnical.value ? '技术工程师' : '普通员工'))

const currentDataSource = computed(() => {
  if (isAdmin.value) return allTickets.value
  if (isTechnical.value) return tasks.value
  return tickets.value
})

const totalDisplayCount = computed(() => currentDataSource.value.length)

const closedCount = computed(() => {
  return currentDataSource.value.filter(t => t.status === 'CLOSED' || t.status === 'APPROVED').length
})

const pendingCount = computed(() => {
  if (isAdmin.value) {
    return allTickets.value.filter(t => t.status === 'CREATED' || t.status === 'RESOLVED').length
  }
  if (isTechnical.value) {
    return tasks.value.filter(t => t.status === 'ASSIGNED').length
  }

  return tickets.value.filter(t => !['CLOSED', 'APPROVED', 'REVOKED', 'CANCELLED'].includes(t.status)).length
})


const displayTableData = computed(() => {
  if (!currentDataSource.value) return []
  return [...currentDataSource.value]
      .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      .slice(0, 6)
})

const fetchData = async () => {
  loading.value = true
  try {
    const res1 = await getMyTickets()
    tickets.value = res1.data || []

    if (isTechnical.value || isAdmin.value) {
      const res2 = await getMyTasks()
      tasks.value = res2.data || []
    }

    if (isAdmin.value) {
      const res3 = await getAllTickets()
      allTickets.value = res3.data || []
    }
  } catch (err) {
    console.error('统计加载失败', err)
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.welcome-banner {
  display: flex; justify-content: space-between; align-items: center;
  background: white; padding: 30px; border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  h1 { font-size: 20px; margin: 0 0 10px 0; color: #303133; }
  p { margin: 0; color: #909399; font-size: 14px; }
}

.data-card {
  background: #fff; padding: 25px; border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  border-top: 4px solid #eee;
  transition: transform 0.3s;
  &:hover { transform: translateY(-5px); }

  &.border-blue { border-top-color: #409EFF; }
  &.border-green { border-top-color: #67C23A; }
  &.border-orange { border-top-color: #E6A23C; }

  .label { color: #909399; font-size: 14px; margin-bottom: 10px; }
  .value { font-size: 32px; font-weight: bold; color: #303133; }
}

.shortcut-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 15px;
  .item {
    background: #f9fafb; padding: 15px; border-radius: 8px; cursor: pointer;
    display: flex; flex-direction: column; align-items: center; gap: 8px;
    transition: all 0.3s;
    &:hover { background: #ecf5ff; transform: scale(1.05); }
    span { font-size: 13px; color: #606266; }
    .el-icon { font-size: 24px; }
  }
}
</style>