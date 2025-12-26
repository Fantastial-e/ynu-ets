<template>
  <div class="register-container">
    <el-card class="register-card">
      <h2>账号注册</h2>
      <el-form :model="regForm" :rules="rules" ref="regRef" label-position="top">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="regForm.username" placeholder="登录账号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="regForm.realName" placeholder="真实姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="密码" prop="password">
          <el-input v-model="regForm.password" type="password" show-password />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="regForm.email" placeholder="example@ynu.edu.cn" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="sex">
              <el-select v-model="regForm.sex" placeholder="选择性别">
                <el-option label="男" value="0" />
                <el-option label="女" value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色类型" prop="roleId">
              <el-select v-model="regForm.roleId" placeholder="注册身份">
                <el-option label="普通员工" :value="2" />
                <el-option label="技术人员" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-button type="success" :loading="loading" @click="handleRegister" class="submit-btn">
          提交注册
        </el-button>

        <div class="footer-links">
          <router-link to="/login">返回登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const regRef = ref(null)
const loading = ref(false)

const regForm = reactive({
  username: '',
  password: '',
  realName: '',
  email: '',
  sex: '0',
  roleId: 2,
  status: '0'
})

const rules = {
  username: [{ required: true, message: '必填项', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

const handleRegister = async () => {
  const valid = await regRef.value.validate()
  if (!valid) return

  loading.value = true
  try {
    await register(regForm)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
  padding: 20px;
}
.register-card {
  width: 500px;
}
.register-card h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #67c23a;
}
.submit-btn { width: 100%; margin-top: 10px; }
.footer-links { margin-top: 15px; text-align: center; }
</style>