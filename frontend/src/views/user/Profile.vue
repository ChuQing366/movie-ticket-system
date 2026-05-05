<template>
  <div class="profile-page">
    <el-card>
      <template #header><h2>个人信息</h2></template>
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" disabled /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="余额">
          <span class="balance">¥{{ form.balance }}</span>
          <el-button type="primary" size="small" style="margin-left: 10px" @click="handleRecharge">充值</el-button>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getUserInfo } from '../../api/user'
import { ElMessage } from 'element-plus'

const form = ref({})

const handleSave = () => {
  ElMessage.success('保存成功')
}

const handleRecharge = () => {
  ElMessage.info('充值功能开发中')
}

onMounted(async () => {
  const res = await getUserInfo()
  form.value = res.data
})
</script>

<style scoped>
.profile-page {
  max-width: 600px;
  margin: 0 auto;
}

.balance {
  font-size: 20px;
  color: #e50914;
  font-weight: bold;
}
</style>
