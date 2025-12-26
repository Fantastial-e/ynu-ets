<template>
  <div class="profile-container page-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="mb-4 user-profile-card">
          <div class="profile-header-section">
            <div class="avatar-box">
              <el-upload
                  action=""
                  :show-file-list="false"
                  :http-request="handleAvatarUpload"
                  class="avatar-uploader"
              >
                <el-avatar :size="110" :src="profileForm.avatar">
                  <el-icon :size="40"><UserFilled /></el-icon>
                </el-avatar>
                <div class="mask">
                  <el-icon><Camera /></el-icon>
                  <span>更换头像</span>
                </div>
              </el-upload>
            </div>

            <h2 class="mt-4 mb-2 text-center">{{ profileForm.nickName || profileForm.username }}</h2>
            <div class="tag-wrapper">
              <el-tag :type="profileForm.roleId === 1 ? 'danger' : (profileForm.roleId === 3 ? 'warning' : 'success')" effect="dark">
                {{ profileForm.roleId === 1 ? '系统管理员' : (profileForm.roleId === 3 ? '技术工程师' : '普通用户') }}
              </el-tag>
            </div>
          </div>

          <div class="profile-detail-list mt-6">
            <div class="detail-item">
              <el-icon><User /></el-icon>
              <span class="label">账户名：</span>
              <span class="value">{{ profileForm.username }}</span>
            </div>
            <div class="detail-item">
              <el-icon><Postcard /></el-icon>
              <span class="label">真实姓名：</span>
              <span class="value">{{ profileForm.realName || '未填写' }}</span>
            </div>
            <div class="detail-item">
              <el-icon><Message /></el-icon>
              <span class="label">电子邮箱：</span>
              <span class="value text-truncate">{{ profileForm.email || '未绑定' }}</span>
            </div>
            <div class="detail-item">
              <el-icon><Iphone /></el-icon>
              <span class="label">联系电话：</span>
              <span class="value">{{ profileForm.phoneNumber || '未绑定' }}</span>
            </div>
          </div>

          <div class="user-stats mt-6">
            <div class="stat-item">
              <span><el-icon><Calendar /></el-icon> 注册日期</span>
              <span class="val">{{ formatDate(profileForm.createTime) }}</span>
            </div>
            <div class="stat-item">
              <span><el-icon><RefreshRight /></el-icon> 最后更新</span>
              <span class="val">{{ formatDate(profileForm.updateTime) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="detail-tabs-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="修改资料" name="info">
              <el-form :model="profileForm" label-width="100px" class="mt-6">
                <el-form-item label="登录账号">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
                <el-form-item label="用户昵称">
                  <el-input v-model="profileForm.nickName" placeholder="起个好听的名字吧" />
                </el-form-item>
                <el-form-item label="真实姓名">
                  <el-input v-model="profileForm.realName" placeholder="输入真实姓名" />
                </el-form-item>
                <el-form-item label="联系邮箱">
                  <el-input v-model="profileForm.email" placeholder="example@ynu.edu.cn" />
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input v-model="profileForm.phoneNumber" placeholder="常用手机号" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="profileForm.sex">
                    <el-radio label="0">男</el-radio>
                    <el-radio label="1">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="loading" @click="saveProfile" icon="Check">保存个人资料</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="安全设置" name="security">
              <div class="security-info-box mt-4">
                <el-alert title="安全提示" type="info" description="建议您定期更换密码以保护账号安全" show-icon :closable="false" class="mb-6" />

                <el-form :model="pwdForm" label-width="100px">
                  <el-form-item label="新密码">
                    <el-input v-model="pwdForm.password" type="password" show-password placeholder="输入新密码" />
                  </el-form-item>
                  <el-form-item label="确认密码">
                    <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="danger" @click="savePassword" icon="Lock">提交修改</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getUserDetail, updateUser } from '@/api/user'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import {
  UserFilled, Camera, User, Postcard, Message, Iphone, Calendar, RefreshRight, Check, Lock
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const activeTab = ref('info')
const loading = ref(false)

const profileForm = reactive({
  id: null, username: '', nickName: '', realName: '', email: '', phoneNumber: '', sex: '0', avatar: '', createTime: '', updateTime: '', roleId: null
})

const pwdForm = reactive({ password: '', confirmPassword: '' })

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return '-'
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}年${pad(date.getMonth() + 1)}月${pad(date.getDate())}日 ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}


const handleAvatarUpload = async (options) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await request({
      url: '/file/upload',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    const newAvatarUrl = res.data
    profileForm.avatar = newAvatarUrl

    userStore.updateUserInfo({ avatar: newAvatarUrl })

    ElMessage.success('头像预览已更新，保存资料后将永久生效')
  } catch (e) {
    console.error('上传失败', e)
  }
}


const saveProfile = async () => {
  loading.value = true
  try {
    const { password, createTime, updateTime, ...submitData } = profileForm
    await updateUser(submitData)

    userStore.updateUserInfo(submitData)

    ElMessage.success('个人资料已成功同步到系统')
    init()
  } finally {
    loading.value = false
  }
}

const savePassword = async () => {
  if (!pwdForm.password || pwdForm.password !== pwdForm.confirmPassword) {
    return ElMessage.error('密码为空或两次输入不一致')
  }
  await updateUser({ id: profileForm.id, password: pwdForm.password })
  ElMessage.success('密码修改成功')
  pwdForm.password = ''
  pwdForm.confirmPassword = ''
}

const init = async () => {
  try {
    const res = await getUserDetail(userStore.userInfo.id)
    Object.assign(profileForm, res.data)
  } catch (err) {
    console.error('初始化加载失败', err)
  }
}

onMounted(init)
</script>

<style scoped lang="scss">
.user-profile-card { padding-bottom: 20px; }
.profile-header-section {
  display: flex; flex-direction: column; align-items: center; justify-content: center; width: 100%;
  .profile-nickname { margin-top: 15px; margin-bottom: 8px; font-weight: 600; color: #303133; text-align: center; }
}
.avatar-box {
  position: relative; width: 110px;
  .avatar-uploader {
    cursor: pointer; border-radius: 50%; overflow: hidden; display: block; position: relative;
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    .mask {
      position: absolute; top: 0; left: 0; width: 100%; height: 100%;
      background: rgba(0,0,0,0.45); color: white; display: flex; flex-direction: column;
      justify-content: center; align-items: center; opacity: 0; transition: 0.3s;
      span { font-size: 12px; margin-top: 4px; }
    }
    &:hover .mask { opacity: 1; }
  }
}
.tag-wrapper { display: flex; justify-content: center; width: 100%; }
.profile-detail-list {
  text-align: left; padding: 0 15px;
  .detail-item {
    display: flex; align-items: center; padding: 12px 0; border-bottom: 1px dashed #ebeef5; font-size: 14px;
    .el-icon { margin-right: 12px; color: #909399; font-size: 16px; }
    .label { color: #606266; width: 80px; flex-shrink: 0; }
    .value { color: #303133; font-weight: 500; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    &:last-child { border-bottom: none; }
  }
}
.user-stats {
  border-top: 1px solid #f2f6fc; padding-top: 20px; padding-left: 15px; padding-right: 15px;
  .stat-item {
    display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 12px; color: #909399;
    .el-icon { margin-right: 6px; vertical-align: middle; }
    .val { color: #303133; }
  }
}
.mt-6 { margin-top: 1.5rem; }
.text-truncate { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>