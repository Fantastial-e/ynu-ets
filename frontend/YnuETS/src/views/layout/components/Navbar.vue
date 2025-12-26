<template>
  <div class="navbar">
    <div class="left">
      <el-icon class="collapse-btn" @click="toggleCollapse">
        <Expand v-if="collapse" />
        <Fold v-else />
      </el-icon>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="right">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <!-- 关键修正：添加 :key，当 Store 中的 avatarUrl 变化时，强制此组件重新渲染 -->
          <el-avatar
              :key="userStore.avatarUrl"
              :size="32"
              :src="userStore.avatarUrl"
          >
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <!-- 响应式获取昵称 -->
          <span class="username">{{ userStore.displayName }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Expand, Fold, UserFilled, ArrowDown } from '@element-plus/icons-vue'

const props = defineProps({ collapse: Boolean })
const emit = defineEmits(['update:collapse'])
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentTitle = computed(() => route.meta.title || '')
const toggleCollapse = () => { emit('update:collapse', !props.collapse) }

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.clearAuth()
      ElMessage.success('已安全退出')
      router.push('/login')
    })
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.navbar { height: 100%; display: flex; justify-content: space-between; align-items: center; padding: 0 15px; background: #fff; }
.left { display: flex; align-items: center; gap: 20px; }
.collapse-btn { font-size: 20px; cursor: pointer; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; font-weight: 500; margin-left: 4px; }
</style>