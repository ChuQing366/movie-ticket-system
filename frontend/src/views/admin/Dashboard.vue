<template>
  <div class="admin-dashboard">
    <h2>管理后台</h2>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">0</div>
          <div class="stat-label">今日票房</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">0</div>
          <div class="stat-label">今日订单</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">0</div>
          <div class="stat-label">总用户数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-value">0</div>
          <div class="stat-label">总场次</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card>
      <template #header>快捷操作</template>
      <el-button type="primary" @click="activeTab = 'movie'">电影管理</el-button>
      <el-button type="success" @click="activeTab = 'schedule'">排片管理</el-button>
      <el-button type="warning" @click="activeTab = 'order'">订单管理</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const activeTab = ref('movie')
</script>

<style scoped>
.admin-dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  color: #409eff;
  font-weight: bold;
}

.stat-label {
  color: #909399;
  margin-top: 10px;
}
</style>
