<template>
  <div class="app-container seckill-home" v-loading="loading">
    <section class="hero">
      <div class="hero-text">
        <span class="hero-tag">YUNXUAN SECKILL</span>
        <h1>云选秒杀 · {{ isAdmin ? '运营概览' : '限时抢购' }}</h1>
        <p>{{ isAdmin ? 'Redis 原子预扣库存 · JWT 登录鉴权 · 订单超时自动回补' : '登录即可参与秒杀，抢购成功后请在 15 分钟内完成支付' }}</p>
      </div>
      <div class="hero-actions">
        <template v-if="isAdmin">
          <el-button type="primary" @click="go('/seckill/goods')">商品管理</el-button>
          <el-button @click="go('/seckill/orders')">订单管理</el-button>
          <el-button plain @click="go('/mall/hall')">秒杀大厅</el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="go('/mall/hall')">进入秒杀大厅</el-button>
          <el-button plain @click="go('/mall/myOrders')">我的订单</el-button>
        </template>
      </div>
    </section>

    <template v-if="isAdmin">
      <el-row :gutter="16" class="stat-row">
        <el-col :xs="12" :sm="12" :md="6" :lg="4">
          <div class="stat-card"><span>秒杀商品</span><b>{{ data.goodsCount || 0 }}</b></div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="5">
          <div class="stat-card blue"><span>总库存</span><b>{{ data.totalStock || 0 }}</b></div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="5">
          <div class="stat-card green"><span>进行中活动</span><b>{{ data.runningCount || 0 }}</b></div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="5">
          <div class="stat-card warning"><span>待支付订单</span><b>{{ data.pendingOrders || 0 }}</b></div>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="5">
          <div class="stat-card danger"><span>已支付金额</span><b>¥{{ data.paidAmount || 0 }}</b></div>
        </el-col>
      </el-row>

      <el-row :gutter="16">
        <el-col :xs="24" :lg="14">
          <el-card shadow="never" class="panel">
            <template #header>
              <div class="panel-head">
                <span>秒杀商品</span>
                <el-link type="primary" :underline="false" @click="go('/seckill/goods')">查看全部</el-link>
              </div>
            </template>
            <el-table :data="data.recentGoods || []" size="small">
              <el-table-column prop="name" label="商品" min-width="140" show-overflow-tooltip />
              <el-table-column label="秒杀价" width="100">
                <template #default="scope"><span class="price">¥{{ scope.row.price }}</span></template>
              </el-table-column>
              <el-table-column prop="inventory" label="库存" width="80" />
              <el-table-column label="活动时间" min-width="190">
                <template #default="scope">
                  <div class="time-line">{{ scope.row.startTime }} ~ {{ scope.row.endTime }}</div>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="90">
                <template #default="scope">
                  <el-tag :type="goodsStatus(scope.row).type" size="small">{{ goodsStatus(scope.row).text }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="10">
          <el-card shadow="never" class="panel">
            <template #header>
              <div class="panel-head">
                <span>最近订单</span>
                <el-link type="primary" :underline="false" @click="go('/seckill/orders')">订单管理</el-link>
              </div>
            </template>
            <el-table :data="data.recentOrders || []" size="small">
              <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
              <el-table-column prop="seckillName" label="商品" min-width="110" show-overflow-tooltip />
              <el-table-column prop="userName" label="用户" width="90" />
              <el-table-column label="状态" width="86">
                <template #default="scope">
                  <el-tag :type="orderStatus(scope.row.status).type" size="small">{{ orderStatus(scope.row.status).text }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!(data.recentOrders || []).length" description="还没有秒杀订单" :image-size="70" />
          </el-card>
        </el-col>
      </el-row>
    </template>

    <el-row v-else :gutter="16" class="user-row">
      <el-col :xs="24" :md="12">
        <div class="entry-card hall" @click="go('/mall/hall')">
          <h2>秒杀大厅</h2>
          <p>查看正在进行和即将开始的秒杀商品，Redis 原子扣减，先到先得。</p>
          <span class="entry-link">立即参与 →</span>
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="entry-card order" @click="go('/mall/myOrders')">
          <h2>我的订单</h2>
          <p>查看抢购记录，待支付订单请在 15 分钟内完成支付，超时自动取消。</p>
          <span class="entry-link">查看订单 →</span>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Index">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from '@/store/modules/user'
import { getDashboard } from '@/api/seckill/seckill'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const data = ref({ recentGoods: [], recentOrders: [] })
const isAdmin = computed(() => (userStore.roles || []).includes('admin'))

function go(path) {
  router.push(path)
}

function goodsStatus(row) {
  const now = Date.now()
  const start = row.startTime ? new Date(row.startTime.replace(/-/g, '/')).getTime() : 0
  const end = row.endTime ? new Date(row.endTime.replace(/-/g, '/')).getTime() : 0
  if (row.status === '1') return { text: '已下架', type: 'info' }
  if (now < start) return { text: '未开始', type: 'warning' }
  if (now > end) return { text: '已结束', type: 'info' }
  return { text: '进行中', type: 'success' }
}

function orderStatus(status) {
  if (status === '1') return { text: '已支付', type: 'success' }
  if (status === '2') return { text: '已取消', type: 'info' }
  return { text: '待支付', type: 'warning' }
}

onMounted(async () => {
  if (!isAdmin.value) return
  loading.value = true
  try {
    const res = await getDashboard()
    data.value = res.data || {}
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
.seckill-home {
  padding-top: 8px;
}
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
  padding: 28px 30px;
  margin-bottom: 18px;
  border-radius: 16px;
  color: #fff;
  background:
    radial-gradient(600px 240px at 8% 0%, rgba(255, 154, 61, .55), transparent 65%),
    linear-gradient(120deg, #1f2937, #111827 60%, #0f172a);
  box-shadow: 0 16px 38px rgba(15, 23, 42, .18);
}
.hero-tag {
  display: inline-block;
  font-size: 11px;
  letter-spacing: 2px;
  color: #ffb37a;
  margin-bottom: 8px;
}
.hero h1 {
  margin: 0 0 8px;
  font-size: 26px;
  font-weight: 800;
}
.hero p {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, .72);
}
.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.stat-row {
  margin-bottom: 4px;
}
.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 16px 18px;
  margin-bottom: 16px;
  border-left: 4px solid #ff5a1f;
  box-shadow: 0 8px 20px rgba(15, 23, 42, .06);
  span {
    display: block;
    font-size: 12px;
    color: #94a3b8;
    margin-bottom: 8px;
  }
  b {
    font-size: 26px;
    color: #0f172a;
    font-variant-numeric: tabular-nums;
  }
  &.blue { border-left-color: #2563eb; }
  &.green { border-left-color: #16a34a; }
  &.warning { border-left-color: #f59e0b; }
  &.danger { border-left-color: #ef4444; }
}
.panel {
  border-radius: 14px;
  margin-bottom: 16px;
}
.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 700;
}
.price {
  color: #ff5a1f;
  font-weight: 700;
}
.time-line {
  font-size: 12px;
  color: #64748b;
}
.user-row {
  margin-top: 6px;
}
.entry-card {
  min-height: 190px;
  padding: 28px;
  border-radius: 18px;
  color: #fff;
  cursor: pointer;
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  transition: transform .2s ease, box-shadow .2s ease;
  box-shadow: 0 14px 32px rgba(15, 23, 42, .12);
  &:hover { transform: translateY(-3px); }
  h2 { margin: 0 0 10px; font-size: 24px; }
  p { margin: 0 0 18px; font-size: 13px; color: rgba(255, 255, 255, .78); line-height: 1.7; }
  .entry-link { font-weight: 700; color: #ffd7bd; }
  &.hall { background: linear-gradient(130deg, #ff7a3d, #ff5a1f 60%, #d9480f); }
  &.order { background: linear-gradient(130deg, #1d4ed8, #2563eb 60%, #0f172a); }
}
</style>
