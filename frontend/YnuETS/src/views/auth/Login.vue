<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>YnuETS 工单系统</h2>
          <p>请输入您的账号密码登录</p>
        </div>
      </template>

      <el-form :model="loginForm" :rules="rules" ref="loginRef" label-position="top">
        <el-form-item label="账号" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="loading" @click="handleLogin" class="submit-btn">
            立即登录
          </el-button>
        </div>

        <div class="footer-links">
          <span>还没有账号？<router-link to="/register">立即注册</router-link></span>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'


const router = useRouter()
const userStore = useUserStore()
const loginRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '账号不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await loginRef.value.validate()
  if (!valid) return

  loading.ref = true
  try {
    const res = await login(loginForm)
    userStore.setAuth(res.data.token, {
      username: res.data.username,
      nickName: res.data.nickName,
      roleId: res.data.roleId || (res.data.username === 'admin' ? 1 : 2)
    })
    ElMessage.success('登录成功')
    router.push('/')
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
  background-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  width: 400px;
  border-radius: 12px;
}
.card-header {
  text-align: center;
}
.card-header h2 {
  margin: 0;
  color: #409eff;
}
.submit-btn {
  width: 100%;
  margin-top: 10px;
}
.footer-links {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
}
</style>