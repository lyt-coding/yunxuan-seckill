<template>
  <div class="app-container hall-page">
    <section class="hall-hero">
      <div>
        <span class="hero-tag">FLASH SALE</span>
        <h1>云选秒杀大厅</h1>
        <p>Redis 原子预扣库存，同一商品每人限购一件，抢购成功后请在 15 分钟内支付。</p>
      </div>
      <el-button plain icon="Document" @click="$router.push('/mall/myOrders')">我的订单</el-button>
    </section>

    <el-row :gutter="16" v-if="goodsList.length">
      <el-col v-for="item in goodsList" :key="item.seckillId" :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="goods-card">
          <div class="card-top">
            <span class="goods-badge">{{ activityText(item) }}</span>
            <span class="goods-id">#{{ item.seckillId }}</span>
          </div>
          <h3>{{ item.name }}</h3>
          <p class="desc">{{ item.description }}</p>
          <div class="price-row">
            <strong>¥{{ item.price }}</strong>
            <del v-if="item.originalPrice">¥{{ item.originalPrice }}</del>
          </div>
          <div class="meta-row">
            <span>库存 {{ item.inventory }}</span>
            <span>{{ item.startTime }} ~ {{ item.endTime }}</span>
          </div>
          <div class="countdown" :class="countdownClass(item)">{{ countdownText(item) }}</div>
          <el-button type="primary" class="buy-btn" :loading="buyingId === item.seckillId" :disabled="!canBuy(item)" @click="handleBuy(item)">
            {{ canBuy(item) ? '立即秒杀' : (now < parseTime(item.startTime) ? '即将开始' : '已结束') }}
          </el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-else description="暂无进行中的秒杀商品" />

    <el-dialog v-model="resultVisible" title="秒杀成功" width="440px">
      <div class="result-box" v-if="resultOrder">
        <p class="result-tip">订单已创建，请在 15 分钟内完成支付</p>
        <div class="result-row"><span>订单号</span><b>{{ resultOrder.orderNo }}</b></div>
        <div class="result-row"><span>商品</span><b>{{ resultOrder.seckillName }}</b></div>
        <div class="result-row"><span>金额</span><b class="price">¥{{ resultOrder.amount }}</b></div>
        <div class="result-row"><span>支付截止</span><b>{{ resultOrder.expireTime }}</b></div>
      </div>
      <template #footer>
        <el-button @click="$router.push('/mall/myOrders')">查看我的订单</el-button>
        <el-button type="primary" :loading="paying" @click="handlePay" v-hasPermi="['seckill:myOrder:pay']">模拟支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="SeckillHall">
import { ref, getCurrentInstance, onMounted, onBeforeUnmount } from 'vue'
import { mallList, executeSeckill, payOrder } from '@/api/seckill/seckill'

const { proxy } = getCurrentInstance()
const goodsList = ref([])
const buyingId = ref(null)
const resultVisible = ref(false)
const resultOrder = ref(null)
const paying = ref(false)
const now = ref(Date.now())
let timer = null

function loadList() {
  mallList().then(res => {
    goodsList.value = res.data || []
  })
}

function parseTime(value) {
  return value ? new Date(String(value).replace(/-/g, '/')).getTime() : 0
}

function canBuy(item) {
  const current = now.value
  return current >= parseTime(item.startTime) && current < parseTime(item.endTime)
}

function activityText(item) {
  if (now.value < parseTime(item.startTime)) return '即将开始'
  if (now.value >= parseTime(item.endTime)) return '已结束'
  return '抢购中'
}

function pad(n) {
  return String(n).padStart(2, '0')
}

function countdownText(item) {
  const start = parseTime(item.startTime)
  const end = parseTime(item.endTime)
  if (now.value < start) return '距开始 ' + formatDuration(start - now.value)
  if (now.value < end) return '距结束 ' + formatDuration(end - now.value)
  return '本场已结束'
}

function formatDuration(ms) {
  let total = Math.max(0, Math.floor(ms / 1000))
  const h = Math.floor(total / 3600)
  const m = Math.floor((total % 3600) / 60)
  const s = total % 60
  return pad(h) + ':' + pad(m) + ':' + pad(s)
}

function countdownClass(item) {
  return canBuy(item) ? 'running' : 'ended'
}

function handleBuy(item) {
  buyingId.value = item.seckillId
  executeSeckill(item.seckillId).then(res => {
    resultOrder.value = res.data
    resultVisible.value = true
    proxy.$modal.msgSuccess('抢购成功，请尽快支付')
    loadList()
  }).finally(() => {
    buyingId.value = null
  })
}

function handlePay() {
  if (!resultOrder.value) return
  paying.value = true
  payOrder(resultOrder.value.orderNo).then(() => {
    proxy.$modal.msgSuccess('支付成功')
    resultVisible.value = false
  }).finally(() => {
    paying.value = false
  })
}

onMounted(() => {
  loadList()
  timer = setInterval(() => {
    now.value = Date.now()
  }, 1000)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped lang="scss">
.hall-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 26px 30px;
  border-radius: 16px;
  color: #fff;
  margin-bottom: 18px;
  background:
    radial-gradient(520px 220px at 10% 0%, rgba(255, 154, 61, .6), transparent 65%),
    linear-gradient(120deg, #ff5a1f, #d9480f 55%, #7c2d12);
  box-shadow: 0 16px 36px rgba(255, 90, 31, .22);
}
.hero-tag {
  font-size: 11px;
  letter-spacing: 2px;
  color: #ffe0d0;
}
.hall-hero h1 {
  margin: 6px 0 8px;
  font-size: 26px;
}
.hall-hero p {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, .8);
}
.goods-card {
  border-radius: 16px;
  margin-bottom: 16px;
  h3 {
    margin: 8px 0 6px;
    font-size: 18px;
  }
  .desc {
    min-height: 40px;
    margin: 0 0 10px;
    color: #64748b;
    font-size: 13px;
    line-height: 1.6;
  }
}
.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.goods-badge {
  font-size: 11px;
  color: #ff5a1f;
  background: rgba(255, 90, 31, .08);
  border: 1px solid rgba(255, 90, 31, .2);
  border-radius: 999px;
  padding: 2px 9px;
}
.goods-id {
  color: #cbd5e1;
  font-size: 12px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 8px;
  strong {
    color: #ff5a1f;
    font-size: 24px;
  }
  del {
    color: #94a3b8;
    font-size: 13px;
  }
}
.meta-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #94a3b8;
  font-size: 12px;
}
.countdown {
  margin: 12px 0;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  &.running { color: #16a34a; }
  &.ended { color: #94a3b8; }
}
.buy-btn {
  width: 100%;
}
.result-box {
  padding: 4px 2px;
}
.result-tip {
  margin: 0 0 16px;
  color: #64748b;
  font-size: 13px;
}
.result-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px dashed #e2e8f0;
  color: #64748b;
  font-size: 13px;
  b { color: #0f172a; font-weight: 600; }
  .price { color: #ff5a1f; }
}
</style>
