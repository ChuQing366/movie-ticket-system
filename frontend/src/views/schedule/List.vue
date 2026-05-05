<template>
  <div class="schedule-page">
    <h2>选择场次</h2>
    <div class="date-bar">
      <el-button v-for="date in dates" :key="date.value" :type="selectedDate === date.value ? 'primary' : ''" @click="selectedDate = date.value">
        {{ date.label }}
      </el-button>
    </div>
    <el-table :data="schedules" style="width: 100%">
      <el-table-column prop="startTime" label="放映时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="hallId" label="影厅" />
      <el-table-column prop="language" label="语言" width="100" />
      <el-table-column prop="price" label="票价" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" text @click="$router.push(`/seat/${row.id}`)">选座</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getSchedules } from '../../api/schedule'

const route = useRoute()
const schedules = ref([])
const selectedDate = ref(new Date().toISOString().split('T')[0])

const dates = computed(() => {
  const result = []
  for (let i = 0; i < 7; i++) {
    const date = new Date()
    date.setDate(date.getDate() + i)
    const value = date.toISOString().split('T')[0]
    const label = i === 0 ? '今天' : i === 1 ? '明天' : date.toLocaleDateString()
    result.push({ value, label })
  }
  return result
})

const fetchSchedules = async () => {
  const res = await getSchedules({ movieId: route.params.movieId, date: selectedDate.value })
  schedules.value = res.data
}

const formatTime = (time) => {
  return new Date(time).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

onMounted(fetchSchedules)
</script>

<style scoped>
.schedule-page {
  max-width: 800px;
  margin: 0 auto;
}

.date-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  overflow-x: auto;
  padding-bottom: 10px;
}
</style>
