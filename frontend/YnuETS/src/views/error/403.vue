<template>
  <div class="err-page">
    <el-result
        icon="error"
        title="403 访问受限"
        sub-title="抱歉，您的角色权限不足以访问此页面，请联系系统管理员。"
    >
      <template #extra>
        <el-button type="primary" @click="$router.push('/')">返回工作台</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.err-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: white;
}
</style>