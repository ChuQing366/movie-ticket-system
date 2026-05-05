<template>
  <div class="order-detail-page" v-if="order">
    <el-card>
      <template #header>
        <h2>订单详情</h2>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(order.status)">{{ statusText(order.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="电影">{{ order.movieTitle }}</el-descriptions-item>
        <el-descriptions-item label="影厅">{{ order.hallName }}</el-descriptions-item>
        <el-descriptions-item label="放映时间">{{ order.startTime }}</el-descriptions-item>
        <el-descriptions-item label="座位">{{ order.seatInfos?.join(', ') }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ order.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ order.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ order.payAmount }}</el-descriptions-item>
        <el-descriptions-item label="取票码">{{ order.ticketCode }}</el-descriptions-item>
      </el-descriptions>
      <div class="actions" v-if="order.status === 0">
        <el-button type="primary" @click="handlePay">立即支付</el-button>
        <el-button @click="handleCancel">取消订单</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, payOrder, cancelOrder } from '../../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const order = ref(null)

const statusText = (s) => {
  const map = { 0: '待支付', 1: '已支付', 2: '已取消', 3: '已退票', 4: '已完成' }
  return map[s] || '未知'
}

const statusTagType = (s) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger', 4: 'success' }
  return map[s] || 'info'
}

const handlePay = async () => {
  await payOrder({ orderId: route.params.id, payType: 1 })
  ElMessage.success('支付成功')
  fetchDetail()
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确定取消订单吗？', '提示')
  await cancelOrder(route.params.id)
  ElMessage.success('订单已取消')
  fetchDetail()
}

const fetchDetail = async () => {
  const res = await getOrderDetail(route.params.id)
  order.value = res.data
}

onMounted(fetchDetail)
</script>

<style scoped>
.order-detail-page {
  max-width: 800px;
  margin: 0 auto;
}

.actions {
  margin-top: 20px;
  text-align: center;
}
</style>
