<template>
  <div class="user-container page-container">
    <el-card shadow="never" class="mb-4">
      <div class="flex justify-between items-start flex-wrap">
        <el-form :inline="true" :model="searchForm" class="search-form-inline">
          <el-form-item label="用户名">
            <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="searchForm.phoneNumber" placeholder="请输入手机号" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="searchForm.roleId" placeholder="请选择角色" clearable style="width: 150px">
              <el-option label="超级管理员" :value="1" />
              <el-option label="普通员工" :value="2" />
              <el-option label="技术工程师" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">搜索</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>

        <div class="action-btn-group">
          <el-button type="primary" icon="Plus" @click="handleOpenDialog('add')">新增用户</el-button>
        </div>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="flex items-center">
          <span class="text-lg font-bold">系统用户数据列表</span>
        </div>
      </template>

      <el-table :data="pagedUsers" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="登录账号" />
        <el-table-column prop="nickName" label="用户昵称" />
        <el-table-column label="角色身份" width="120">
          <template #default="{ row }">
            <el-tag :type="roleConfig[row.roleId]?.tag">
              {{ roleConfig[row.roleId]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phoneNumber" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'danger'">
              {{ row.status === '0' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleOpenDialog('edit', row)">编辑</el-button>
            <el-button link type="danger" @click="confirmDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container mt-4 flex justify-end">
        <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[5, 10, 15]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredUsers.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.type === 'add' ? '新增用户' : '编辑用户'" width="500px">
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="登录账号">
          <el-input v-model="userForm.username" :disabled="dialog.type === 'edit'" />
        </el-form-item>
        <el-form-item label="登录密码">
          <el-input v-model="userForm.password" type="password" show-password :placeholder="dialog.type === 'edit' ? '留空表示不修改密码' : '请输入初始密码'" />
        </el-form-item>
        <el-form-item label="用户昵称">
          <el-input v-model="userForm.nickName" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="userForm.phoneNumber" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="电子邮箱">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色权限">
          <el-select v-model="userForm.roleId" class="w-full">
            <el-option label="超级管理员" :value="1" />
            <el-option label="普通员工" :value="2" />
            <el-option label="技术工程师" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="userForm.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { getUserList, addUser, updateUser, deleteUser } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const users = ref([])


const pagination = reactive({
  currentPage: 1,
  pageSize: 10
})


const searchForm = reactive({
  username: '',
  phoneNumber: '',
  roleId: null
})

const roleConfig = {
  1: { label: '管理员', tag: 'danger' },
  2: { label: '普通员工', tag: 'success' },
  3: { label: '技术员', tag: 'warning' }
}

const dialog = reactive({ visible: false, type: 'add' })
const userForm = reactive({
  id: null, username: '', password: '', nickName: '', phoneNumber: '', email: '', roleId: 2, status: '0'
})


const filteredUsers = computed(() => {
  return users.value.filter(user => {
    const matchUsername = !searchForm.username ||
        user.username.toLowerCase().includes(searchForm.username.toLowerCase())
    const matchPhone = !searchForm.phoneNumber ||
        (user.phoneNumber && user.phoneNumber.includes(searchForm.phoneNumber))
    const matchRole = !searchForm.roleId ||
        user.roleId === searchForm.roleId
    return matchUsername && matchPhone && matchRole
  })
})

const pagedUsers = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize
  const end = pagination.currentPage * pagination.pageSize
  return filteredUsers.value.slice(start, end)
})


watch([() => searchForm.username, () => searchForm.phoneNumber, () => searchForm.roleId], () => {
  pagination.currentPage = 1
})

const handleSearch = () => {
  pagination.currentPage = 1
  ElMessage({ message: '筛选已应用', type: 'info', duration: 1000 })
}

const resetSearch = () => {
  searchForm.username = ''
  searchForm.phoneNumber = ''
  searchForm.roleId = null
  pagination.currentPage = 1
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.currentPage = 1
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
}

const handleOpenDialog = (type, row) => {
  dialog.type = type
  if (type === 'edit') {
    Object.assign(userForm, row)
    userForm.password = ''
  } else {
    Object.assign(userForm, {
      id: null, username: '', password: '', nickName: '',
      phoneNumber: '', email: '', roleId: 2, status: '0'
    })
  }
  dialog.visible = true
}

const submitUser = async () => {
  submitting.value = true
  try {
    const data = { ...userForm }
    if (dialog.type === 'edit' && !data.password) {
      delete data.password
    }

    if (dialog.type === 'add') {
      await addUser(data)
    } else {
      await updateUser(data)
    }
    ElMessage.success('操作成功')
    dialog.visible = false
    fetchData()
  } finally {
    submitting.value = false
  }
}

const confirmDelete = (row) => {
  ElMessageBox.confirm(`确定删除用户 ${row.username} 吗？`, '警告', { type: 'error' }).then(async () => {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchData()
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserList()
    users.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.user-container {
  padding: 20px;
}
.w-full { width: 100%; }
.search-form-inline {
  display: flex;
  flex-wrap: wrap;
}
.search-form-inline .el-form-item {
  margin-bottom: 0;
}
.action-btn-group {
  padding-top: 4px;
}
.mb-4 {
  margin-bottom: 16px;
}
.mt-4 {
  margin-top: 16px;
}
.flex { display: flex; }
.justify-between { justify-content: space-between; }
.justify-end { justify-content: flex-end; }
.items-center { align-items: center; }
.items-start { align-items: flex-start; }
.flex-wrap { flex-wrap: wrap; }
</style>