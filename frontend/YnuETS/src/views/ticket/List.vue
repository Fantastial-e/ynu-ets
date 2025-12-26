<template>
  <div class="list-container page-container">
    <el-card shadow="never">
      <template #header>
        <div class="header-content">
          <span class="title">{{ pageTitle }}</span>
          <el-button v-if="type === 'my'" type="primary" icon="Plus" @click="$router.push('/ticket/create')">
            新建工单
          </el-button>
        </div>
      </template>

      <el-table :data="pagedData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="工单标题" min-width="200" show-overflow-tooltip />

        <el-table-column label="业务分类" width="120">
          <template #default="{ row }">
            {{ categoryMap[row.category] || row.category }}
          </template>
        </el-table-column>

        <el-table-column label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)" size="small">
              {{ priorityMap[row.priority] || row.priority }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="工单状态" width="120">
          <template #default="{ row }">
            <TicketStatusTag :status="row.status" />
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="申请时间" width="180" />

        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
            <el-button
                v-if="type === 'my' && row.status === 'CREATED'"
                link type="danger"
                @click="handleRevoke(row)"
            >撤销</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container mt-4 flex justify-end">
        <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[5, 10, 15, 20]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="tableData.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMyTickets, getAllTickets, getMyTasks, revokeTicket } from '@/api/ticket'
import TicketStatusTag from '@/components/TicketStatusTag.vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const type = computed(() => route.meta.type)
const pageTitle = computed(() => route.meta.title)

const loading = ref(false)
const tableData = ref([])


const pagination = reactive({
  currentPage: 1,
  pageSize: 10
})

const pagedData = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize
  const end = pagination.currentPage * pagination.pageSize
  return tableData.value.slice(start, end)
})

// 映射表定义
const categoryMap = {
  'HARDWARE': '硬件故障',
  'SOFTWARE': '软件安装',
  'NETWORK': '网络报修',
  'ACCOUNT': '账号权限'
}

const priorityMap = {
  'LOW': '普通',
  'MEDIUM': '中等',
  'HIGH': '紧急',
  'URGENT': '特急'
}

const getPriorityType = (p) => {
  const map = { 'URGENT': 'danger', 'HIGH': 'warning', 'MEDIUM': '', 'LOW': 'info' }
  return map[p] || 'info'
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.currentPage = 1
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
}

const loadData = async () => {
  loading.value = true
  try {
    let res
    if (type.value === 'my') res = await getMyTickets()
    else if (type.value === 'tasks') res = await getMyTasks()
    else res = await getAllTickets()
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  router.push(`/ticket/detail/${row.id}`)
}

const handleRevoke = (row) => {
  ElMessageBox.confirm('确定要撤销该工单吗？', '提示', { type: 'warning' }).then(async () => {
    await revokeTicket(row.id)
    ElMessage.success('已撤销')
    loadData()
  })
}

onMounted(loadData)

watch(() => route.path, () => {
  pagination.currentPage = 1
  loadData()
})
</script>

<style scoped>
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.list-container {
  padding: 20px;
}

.mt-4 {
  margin-top: 16px;
}

.flex {
  display: flex;
}

.justify-end {
  justify-content: flex-end;
}
</style>