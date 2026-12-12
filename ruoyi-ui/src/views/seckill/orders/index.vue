<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="订单号" prop="orderNo">
        <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="用户" prop="userName">
        <el-input v-model="queryParams.userName" placeholder="请输入用户名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="订单状态" clearable style="width: 140px">
          <el-option label="待支付" value="0" />
          <el-option label="已支付" value="1" />
          <el-option label="已取消" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="orderList">
      <el-table-column label="订单号" prop="orderNo" min-width="190" show-overflow-tooltip />
      <el-table-column label="商品" prop="seckillName" min-width="140" show-overflow-tooltip />
      <el-table-column label="用户" prop="userName" width="110" />
      <el-table-column label="金额" width="110">
        <template #default="scope"><span class="amount">¥{{ scope.row.amount }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="scope">
          <el-tag :type="statusType(scope.row.status)" size="small">{{ statusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" prop="createTime" width="165" />
      <el-table-column label="过期时间" prop="expireTime" width="165" />
      <el-table-column label="支付时间" prop="payTime" width="165" />
      <el-table-column label="操作" width="110" align="center">
        <template #default="scope">
          <el-button v-if="scope.row.status === '0'" link type="danger" icon="Close" @click="handleCancel(scope.row)" v-hasPermi="['seckill:order:cancel']">取消</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script setup name="SeckillOrders">
import { ref, getCurrentInstance, onMounted } from 'vue'
import { listOrders, cancelOrder } from '@/api/seckill/seckill'

const { proxy } = getCurrentInstance()
const orderList = ref([])
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const queryParams = ref({ pageNum: 1, pageSize: 10, orderNo: undefined, userName: undefined, status: undefined })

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

function getList() {
  loading.value = true
  listOrders(queryParams.value).then(res => {
    orderList.value = res.rows
    total.value = res.total
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

function handleCancel(row) {
  proxy.$modal.confirm('取消订单「' + row.orderNo + '」后将回补库存，确认取消？').then(() => {
    return cancelOrder(row.orderNo)
  }).then(() => {
    proxy.$modal.msgSuccess('订单已取消')
    getList()
  }).catch(() => {})
}

onMounted(getList)
</script>

<style scoped>
.amount {
  color: #ff5a1f;
  font-weight: 700;
}
.muted {
  color: #cbd5e1;
}
</style>
