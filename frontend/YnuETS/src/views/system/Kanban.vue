<template>
  <div class="kanban-container page-container" v-loading="loading">
    <div class="header-section mb-6">
      <h2 class="text-xl font-bold text-gray-800">系统运营概览看板</h2>
      <p class="text-gray-500 text-sm">实时监控全站工单流转效率与状态分布</p>
    </div>

    <el-row :gutter="20" class="mb-6">
      <el-col :span="6" v-for="card in statCards" :key="card.title">
        <div class="stat-card" :style="{ borderTopColor: card.color }">
          <div class="label">{{ card.title }}</div>
          <div class="value-box">
            <span class="value">{{ card.value }}</span>
            <span class="unit">{{ card.unit }}</span>
          </div>
          <div class="desc">{{ card.desc }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="never" header="工单状态实时分布">
          <div ref="pieChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card shadow="never" header="近 7 日工单量增长趋势">
          <div ref="lineChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { getAllTickets } from '@/api/ticket'

const loadECharts = () => {
  return new Promise((resolve) => {
    if (window.echarts) return resolve(window.echarts)
    const script = document.createElement('script')
    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/echarts/5.4.3/echarts.min.js'
    script.onload = () => resolve(window.echarts)
    document.head.appendChild(script)
  })
}

const loading = ref(false)
const tickets = ref([])
const pieChartRef = ref(null)
const lineChartRef = ref(null)
let charts = []

const formatHours = (ms) => (ms / (1000 * 60 * 60)).toFixed(1)

const statCards = computed(() => {

  const totalRaw = tickets.value.length

  const validTickets = tickets.value.filter(t => !['CLOSED', 'CANCELLED', 'REVOKED'].includes(t.status))
  const totalValid = validTickets.length

  const resolved = tickets.value.filter(t => t.status === 'APPROVED')
  const resolvedCount = resolved.length


  const rate = totalValid > 0 ? ((resolvedCount / totalValid) * 100).toFixed(1) : '0'


  let totalTime = 0
  let validTimeCount = 0
  resolved.forEach(t => {
    if (t.createTime && t.updateTime) {
      const duration = new Date(t.updateTime) - new Date(t.createTime)
      if (duration > 0) {
        totalTime += duration
        validTimeCount++
      }
    }
  })
  const avgHours = validTimeCount > 0 ? formatHours(totalTime / validTimeCount) : '0'

  return [
    { title: '工单总数', value: totalRaw, unit: '件', desc: '系统内所有历史单据', color: '#409EFF' },
    { title: '已解决数', value: resolvedCount, unit: '件', desc: '已通过管理员终审', color: '#67C23A' },
    { title: '有效解决率', value: rate, unit: '%', desc: '排除已撤销/已关闭单据', color: '#E6A23C' },
    { title: '平均处理时长', value: avgHours, unit: '小时', desc: '解决工单的平均耗时', color: '#F56C6C' }
  ]
})

const initCharts = async () => {
  const echarts = await loadECharts()


  const statusGroups = {
    'CREATED': { name: '待分配', value: 0 },
    'ASSIGNED': { name: '处理中', value: 0 },
    'RESOLVED': { name: '待审批', value: 0 },
    'APPROVED': { name: '已结单', value: 0 },
    'CLOSED': { name: '已关闭', value: 0 },
    'CANCELLED': { name: '已撤回', value: 0 }
  }
  tickets.value.forEach(t => {
    const key = t.status === 'REVOKED' ? 'CANCELLED' : t.status
    if (statusGroups[key]) statusGroups[key].value++
  })

  const pieInstance = echarts.init(pieChartRef.value)
  pieInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } },
      data: Object.values(statusGroups).filter(item => item.value > 0)
    }]
  })


  const days = []
  const counts = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    const dateStr = d.toISOString().split('T')[0]
    days.push(dateStr.substring(5))

    const count = tickets.value.filter(t => t.createTime && t.createTime.startsWith(dateStr)).length
    counts.push(count)
  }

  const lineInstance = echarts.init(lineChartRef.value)
  lineInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: days, boundaryGap: false },
    yAxis: { type: 'value' },
    series: [{
      data: counts,
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0)' }
        ])
      },
      lineStyle: { width: 4, color: '#409EFF' },
      symbolSize: 8
    }]
  })

  charts = [pieInstance, lineInstance]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAllTickets()
    tickets.value = res.data || []
    await initCharts()
  } catch (err) {
    console.error('看板加载失败', err)
  } finally {
    loading.value = false
  }
}

const handleResize = () => charts.forEach(c => c.resize())

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.stat-card {
  background: #fff; padding: 20px; border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  border-top: 4px solid #409EFF;
  .label { color: #909399; font-size: 14px; }
  .value-box {
    margin: 10px 0;
    .value { font-size: 28px; font-weight: bold; color: #303133; }
    .unit { font-size: 14px; color: #909399; margin-left: 4px; }
  }
  .desc { font-size: 12px; color: #c0c4cc; }
}
.mb-6 { margin-bottom: 24px; }
</style>