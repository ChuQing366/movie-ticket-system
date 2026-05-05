<template>
  <div class="order-list-page">
    <h2>我的订单</h2>
    <el-tabs v-model="status" @tab-change="fetchOrders">
      <el-tab-pane label="全部" :name="null" />
      <el-tab-pane label="待支付" :name="0" />
      <el-tab-pane label="已支付" :name="1" />
      <el-tab-pane label="已取消" :name="2" />
      <el-tab-pane label="已完成" :name="4" />
    </el-tabs>
    <el-table :data="orders" style="width: 100%">
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="movieTitle" label="电影" />
      <el-table-column label="场次" width="180">
        <template #default="{ row }">{{ row.startTime }}</template>
      </el-table-column>
      <el-table-column label="座位" width="120">
        <template #default="{ row }">{{ row.seatInfos?.join(', ') }}</template>
      </el-table-column>
      <el-table-column label="金额" width="100">
        <template #default="{ row }">¥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" text @click="$router.push(`/user/orders/${row.id}`)">详情</el-button>
          <el-button v-if="row.status === 0" type="danger" size="small" text @click="handlePay(row.id)">去支付</el-button>
          <el-button v-if="row.status === 0" size="small" text @click="handleCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchOrders"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrderList, payOrder, cancelOrder } from '../../api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const status = ref(null)

const statusText = (s) => {
  const map = { 0: '待支付', 1: '已支付', 2: '已取消', 3: '已退票', 4: '已完成' }
  return map[s] || '未知'
}

const statusTagType = (s) => {
  const map = { 0: 'warning', 1: 'success', 2: 'info', 3: 'danger', 4: 'success' }
  return map[s] || 'info'
}

const fetchOrders = async () => {
  const res = await getOrderList({ page: page.value, size: size.value, status: status.value })
  orders.value = res.data.records
  total.value = res.data.total
}

const handlePay = async (id) => {
  try {
    await payOrder({ orderId: id, payType: 1 })
    ElMessage.success('支付成功')
    fetchOrders()
  } catch (e) {
    // handled
  }
}

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确定取消订单吗？', '提示')
  await cancelOrder(id)
  ElMessage.success('订单已取消')
  fetchOrders()
}

onMounted(fetchOrders)
</script>

<style scoped>
.order-list-page {
  max-width: 1000px;
  margin: 0 auto;
}

.el-pagination {
  margin-top: 20px;
  justify-content: center;
}
</style>
