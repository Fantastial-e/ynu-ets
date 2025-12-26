<template>
  <div class="log-container page-container">
    <el-card shadow="never">
      <template #header>
        <div class="header">
          <span class="title">
            <el-icon><Monitor /></el-icon> 系统操作审计日志
          </span>
          <el-button icon="Refresh" circle @click="handleRefresh" :loading="loading" />
        </div>
      </template>

      <el-table :data="pagedLogs" v-loading="loading" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60">
          <template #default="scope">
            {{ (pagination.currentPage - 1) * pagination.pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="模块标题" width="120" />
        <el-table-column prop="businessType" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.businessType)">{{ row.businessType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operName" label="操作人" width="120" />
        <el-table-column prop="operIp" label="操作IP" width="130" />
        <el-table-column prop="requestMethod" label="方式" width="80">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.requestMethod }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'">
              {{ row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operTime" label="操作时间" width="180" sortable />
        <el-table-column prop="costTime" label="耗时" width="90">
          <template #default="{ row }">
            <span :class="row.costTime > 500 ? 'text-danger' : ''">{{ row.costTime }}ms</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container mt-4 flex justify-end">
        <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[5, 10, 15, 20]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="logs.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
        v-model="detailVisible"
        title="操作日志详情"
        width="750px"
        append-to-body
        class="log-detail-dialog"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作模块">{{ currentLog.title }} / {{ currentLog.businessType }}</el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ currentLog.operName }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ currentLog.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ currentLog.operIp }}</el-descriptions-item>
        <el-descriptions-item label="请求地址" :span="2">
          <div class="text-wrap">{{ currentLog.operUrl }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="目标方法" :span="2">
          <code class="code-block">{{ currentLog.method }}</code>
        </el-descriptions-item>

        <el-descriptions-item label="操作状态">
          <el-tag :type="currentLog.status === 0 ? 'success' : 'danger'">
            {{ currentLog.status === 0 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="耗时时间">{{ currentLog.costTime }}ms</el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ currentLog.operTime }}</el-descriptions-item>

        <el-descriptions-item label="请求参数" :span="2">
          <div class="json-box">
            <pre>{{ formatJson(currentLog.operParam) }}</pre>
          </div>
        </el-descriptions-item>

        <el-descriptions-item label="返回结果" :span="2">
          <div class="json-box">
            <pre>{{ formatJson(currentLog.jsonResult) }}</pre>
          </div>
        </el-descriptions-item>

        <el-descriptions-item v-if="currentLog.status === 1" label="错误消息" :span="2">
          <div class="error-box">{{ currentLog.errorMsg }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getLogList } from '@/api/log'

const logs = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const currentLog = ref({})

// 分页配置状态
const pagination = reactive({
  currentPage: 1,
  pageSize: 10
})

// 核心功能：前端分页切片
const pagedLogs = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize
  const end = pagination.currentPage * pagination.pageSize
  return logs.value.slice(start, end)
})

const fetchLogs = async () => {
  loading.value = true
  try {
    const res = await getLogList()
    logs.value = res.data || []
  } finally {
    loading.value = false
  }
}

// 刷新处理
const handleRefresh = () => {
  pagination.currentPage = 1
  fetchLogs()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.currentPage = 1
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
}

const handleView = (row) => {
  currentLog.value = row
  detailVisible.value = true
}

// 格式化 JSON 字符串显示
const formatJson = (jsonStr) => {
  if (!jsonStr) return '无'
  try {
    let content = jsonStr
    if (typeof content === 'string' && (content.startsWith('{') || content.startsWith('['))) {
      const obj = JSON.parse(content)
      return JSON.stringify(obj, null, 2)
    }
    return content
  } catch (e) {
    return jsonStr
  }
}

const getTypeTag = (type) => {
  const map = {
    'INSERT': 'success',
    'UPDATE': 'warning',
    'DELETE': 'danger',
    'SELECT': 'info',
    'LOGIN': '',
    'OTHER': 'info'
  }
  return map[type] || 'info'
}

onMounted(fetchLogs)
</script>

<style scoped lang="scss">
.log-container {
  padding: 20px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}

.text-wrap {
  word-break: break-all;
  white-space: normal;
}

.code-block {
  font-family: Consolas, Monaco, monospace;
  background-color: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  word-break: break-all;
  display: block;
  line-height: 1.4;
  color: #475669;
}

.json-box {
  background-color: #2d2d2d;
  color: #ccc;
  padding: 12px;
  border-radius: 4px;
  max-height: 300px;
  overflow: auto;
  border: 1px solid #1a1a1a;

  pre {
    margin: 0;
    font-family: Consolas, Monaco, monospace;
    font-size: 12px;
    white-space: pre-wrap;
    word-wrap: break-word;
    word-break: break-all;
    line-height: 1.5;
  }
}

.error-box {
  color: #f56c6c;
  background-color: #fef0f0;
  padding: 12px;
  border-radius: 4px;
  font-size: 13px;
  border-left: 4px solid #f56c6c;
  word-break: break-all;
  white-space: pre-wrap;
  max-height: 200px;
  overflow-y: auto;
}

.mt-4 { margin-top: 16px; }
.flex { display: flex; }
.justify-end { justify-content: flex-end; }


:deep(.el-descriptions__content) {
  word-break: break-all;
}
</style>