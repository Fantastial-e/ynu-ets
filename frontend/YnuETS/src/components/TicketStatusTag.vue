<template>
  <el-tag :type="statusConfig[status]?.type || 'info'" effect="light">
    {{ statusConfig[status]?.label || status }}
  </el-tag>
</template>

<script setup>

defineProps({
  status: String
})

const statusConfig = {
  'CREATED': { label: '待分配', type: 'info' },
  'ASSIGNED': { label: '处理中', type: 'warning' },
  'RESOLVED': { label: '待审批', type: 'success' },
  'REJECTED': { label: '已驳回', type: 'danger' },
  'APPROVED': { label: '已结单', type: 'success' },
  'CLOSED': { label: '已结单', type: 'info' },
  'CANCELLED': { label: '已撤回', type: 'info' },
  'REVOKED': { label: '已撤回', type: 'info' }
}
</script>