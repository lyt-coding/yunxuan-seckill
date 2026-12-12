<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Refresh" @click="getList">刷新</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button plain icon="ShoppingCart" @click="$router.push('/mall/hall')">去秒杀</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="orderList">
      <el-table-column label="订单号" prop="orderNo" min-width="190" show-overflow-tooltip />
      <el-table-column label="商品" prop="seckillName" min-width="160" show-overflow-tooltip />
      <el-table-column label="金额" width="110">
        <template #default="scope"><span class="amount">¥{{ scope.row.amount }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="scope">
          <el-tag :type="statusType(scope.row.status)" size="small">{{ statusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" prop="createTime" width="165" />
      <el-table-column label="支付截止" width="180">
        <template #default="scope">
          <span v-if="scope.row.status === '0'">{{ scope.row.expireTime }}</span>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="支付倒计时" width="130">
        <template #default="scope">
          <span v-if="scope.row.status === '0'" :class="remainClass(scope.row)">
            {{ remainText(scope.row) }}
          </span>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="scope">
          <el-button v-if="scope.row.status === '0'" link type="primary" icon="Wallet" @click="handlePay(scope.row)" v-hasPermi="['seckill:myOrder:pay']">模拟支付</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && !orderList.length" description="还没有秒杀订单，去大厅看看吧" />
  </div>
</template>

<script setup name="MySeckillOrders">
import { ref, getCurrentInstance, onMounted, onBeforeUnmount } from 'vue'
import { myOrders, payOrder } from '@/api/seckill/seckill'

const { proxy } = getCurrentInstance()
const orderList = ref([])
const loading = ref(true)
const now = ref(Date.now())
let timer = null

function statusText(status) {
  if (status === '1') return '已支付'
  if (status === '2') return '已取消'
  return '待支付'
}

function statusType(status) {
  if (status === '1') return 'success'
  if (status === '2') return 'info'
  return 'warning'
}

function parseTime(value) {
  return value ? new Date(String(value).replace(/-/g, '/')).getTime() : 0
}

function remainText(row) {
  const remain = parseTime(row.expireTime) - now.value
  if (remain <= 0) return '已超时'
  const total = Math.floor(remain / 1000)
  const m = Math.floor(total / 60)
  const s = total % 60
  return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0')
}

function remainClass(row) {
  return parseTime(row.expireTime) - now.value <= 0 ? 'timeout' : 'remaining'
}

function getList() {
  loading.value = true
  myOrders().then(res => {
    orderList.value = res.data || []
  }).finally(() => {
    loading.value = false
  })
}

function handlePay(row) {
  proxy.$modal.confirm('确认支付订单「' + row.orderNo + '」吗？').then(() => {
    return payOrder(row.orderNo)
  }).then(() => {
    proxy.$modal.msgSuccess('支付成功')
    getList()
  }).catch(() => {})
}

onMounted(() => {
  getList()
  timer = setInterval(() => {
    now.value = Date.now()
  }, 1000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.amount {
  color: #ff5a1f;
  font-weight: 700;
}
.muted {
  color: #cbd5e1;
}
.remaining {
  color: #d97706;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}
.timeout {
  color: #ef4444;
  font-weight: 600;
}
</style>
