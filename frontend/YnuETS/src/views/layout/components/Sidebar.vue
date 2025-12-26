<template>
  <el-menu
      :default-active="activeMenu"
      :collapse="isCollapse"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      router
      class="el-menu-vertical"
  >
    <el-menu-item index="/dashboard">
      <el-icon><Odometer /></el-icon>
      <template #title>工作台首页</template>
    </el-menu-item>

    <el-sub-menu index="ticket">
      <template #title>
        <el-icon><Ticket /></el-icon>
        <span>工单业务</span>
      </template>
      <el-menu-item index="/ticket/my">我的申请记录</el-menu-item>

      <el-menu-item v-if="userStore.userInfo.roleId === 3" index="/ticket/tasks">
        待办任务处理
      </el-menu-item>

      <el-menu-item v-if="userStore.userInfo.roleId === 1" index="/ticket/all">全量工单监控</el-menu-item>
    </el-sub-menu>

    <el-sub-menu v-if="userStore.userInfo.roleId === 1" index="system">
      <template #title>
        <el-icon><Setting /></el-icon>
        <span>系统管理</span>
      </template>
      <el-menu-item index="/system/kanban">数据统计看板</el-menu-item>
      <el-menu-item index="/user-manager">用户账户管理</el-menu-item>
      <el-menu-item index="/system-logs">操作审计日志</el-menu-item>
    </el-sub-menu>

    <!-- 4. 个人中心 -->
    <el-menu-item index="/profile">
      <el-icon><User /></el-icon>
      <template #title>个人中心设置</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'

import { Odometer, Ticket, Setting, User } from '@element-plus/icons-vue'

defineProps({ isCollapse: Boolean })
const route = useRoute()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)
</script>

<style scoped>

.el-menu-vertical {
  height: 100%;
  border-right: none;
}


.el-menu-vertical:not(.el-menu--collapse) {
  width: 100%;
}


:deep(.el-sub-menu__title) {
  display: flex !important;
  align-items: center;
  width: 100%;
}

:deep(.el-icon) {
  margin-right: 12px;
  flex-shrink: 0 !important;
  width: 24px;
  text-align: center;
}


.el-menu--collapse :deep(.el-icon) {
  margin-right: 0;
}


:deep(.el-menu-item), :deep(.el-sub-menu__title) {
  height: 56px;
  line-height: 56px;
}
</style>