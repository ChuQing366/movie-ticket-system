<template>
  <div class="seat-page" v-if="seatMap">
    <h2>在线选座 - {{ seatMap.hallName }}</h2>
    <div class="screen">银幕</div>
    <div class="seat-grid">
      <div v-for="row in seatMap.rowCount" :key="row" class="seat-row">
        <span class="row-num">{{ row }}</span>
        <div v-for="col in seatMap.colCount" :key="col">
          <div
            v-if="getSeat(row, col)"
            class="seat"
            :class="getSeatClass(getSeat(row, col))"
            @click="toggleSeat(getSeat(row, col))"
          >
            {{ col }}
          </div>
        </div>
      </div>
    </div>
    <div class="seat-legend">
      <span class="legend-item"><i class="seat available"></i>可选</span>
      <span class="legend-item"><i class="seat selected"></i>已选</span>
      <span class="legend-item"><i class="seat sold"></i>已售</span>
      <span class="legend-item"><i class="seat locked"></i>锁定</span>
    </div>
    <div class="selected-info">
      <p>已选座位: {{ selectedSeats.map(s => s.rowNum + '排' + s.colNum + '座').join(', ') || '暂无' }}</p>
      <p v-if="selectedSeats.length > 0">总计: ¥{{ totalPrice }}</p>
      <el-button type="primary" :disabled="selectedSeats.length === 0" @click="confirmSelection">确认选座</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getSeatMap } from '../../api/schedule'
import { createOrder } from '../../api/order'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const seatMap = ref(null)
const selectedSeats = ref([])
const price = ref(0)

const getSeat = (row, col) => {
  return seatMap.value?.seats.find(s => s.rowNum === row && s.colNum === col)
}

const getSeatClass = (seat) => {
  if (!seat) return ''
  const isSelected = selectedSeats.value.some(s => s.id === seat.id)
  if (isSelected) return 'selected'
  if (seat.status === 0) return 'available'
  if (seat.status === 1) return 'locked'
  return 'sold'
}

const toggleSeat = (seat) => {
  if (seat.status !== 0) return
  const idx = selectedSeats.value.findIndex(s => s.id === seat.id)
  if (idx === -1) {
    selectedSeats.value.push(seat)
  } else {
    selectedSeats.value.splice(idx, 1)
  }
}

const totalPrice = computed(() => (price.value * selectedSeats.value.length).toFixed(2))

const confirmSelection = async () => {
  try {
    const res = await createOrder({
      scheduleId: route.params.scheduleId,
      seatIds: selectedSeats.value.map(s => s.id)
    })
    ElMessage.success('订单创建成功')
    router.push(`/user/orders/${res.data.id}`)
  } catch (e) {
    // Error handled by interceptor
  }
}

onMounted(async () => {
  const res = await getSeatMap(route.params.scheduleId)
  seatMap.value = res.data
  price.value = res.data.price || 0
})
</script>

<style scoped>
.seat-page {
  max-width: 800px;
  margin: 0 auto;
}

.screen {
  background: #e0e0e0;
  text-align: center;
  padding: 10px;
  margin: 20px auto;
  width: 60%;
  border-radius: 50% / 10px;
}

.seat-grid {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  margin-bottom: 20px;
}

.seat-row {
  display: flex;
  align-items: center;
  gap: 5px;
}

.row-num {
  width: 25px;
  text-align: center;
  color: #909399;
}

.seat {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.seat.available {
  background: #d9d9d9;
}

.seat.available:hover {
  background: #409eff;
  color: #fff;
}

.seat.selected {
  background: #409eff;
  color: #fff;
}

.seat.sold {
  background: #f56c6c;
  color: #fff;
  cursor: not-allowed;
}

.seat.locked {
  background: #e6a23c;
  color: #fff;
  cursor: not-allowed;
}

.seat-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.selected-info {
  text-align: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
}
</style>
