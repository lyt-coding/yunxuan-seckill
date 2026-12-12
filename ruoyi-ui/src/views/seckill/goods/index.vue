<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="商品状态" clearable style="width: 140px">
          <el-option label="上架" value="0" />
          <el-option label="下架" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['seckill:goods:add']">新增商品</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="goodsList">
      <el-table-column label="编号" prop="seckillId" width="80" />
      <el-table-column label="商品名称" prop="name" min-width="150" show-overflow-tooltip />
      <el-table-column label="秒杀价" width="100">
        <template #default="scope"><span class="seckill-price">¥{{ scope.row.price }}</span></template>
      </el-table-column>
      <el-table-column label="原价" width="100">
        <template #default="scope">¥{{ scope.row.originalPrice }}</template>
      </el-table-column>
      <el-table-column label="库存" prop="inventory" width="80" />
      <el-table-column label="开始时间" prop="startTime" width="165" />
      <el-table-column label="结束时间" prop="endTime" width="165" />
      <el-table-column label="状态" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'info'" size="small">
            {{ scope.row.status === '0' ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['seckill:goods:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['seckill:goods:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="640px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入商品描述" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="秒杀价" prop="price">
              <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="库存" prop="inventory">
              <el-input-number v-model="form.inventory" :min="0" :step="10" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio value="0">上架</el-radio>
                <el-radio value="1">下架</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择结束时间" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="SeckillGoods">
import { ref, getCurrentInstance, onMounted } from 'vue'
import { listGoods, getGoods, addGoods, updateGoods, delGoods } from '@/api/seckill/seckill'

const { proxy } = getCurrentInstance()
const goodsList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const title = ref('')
const queryParams = ref({ pageNum: 1, pageSize: 10, name: undefined, status: undefined })
const form = ref({})

const rules = {
  name: [{ required: true, message: '商品名称不能为空', trigger: 'blur' }],
  price: [{ required: true, message: '秒杀价不能为空', trigger: 'blur' }],
  inventory: [{ required: true, message: '库存不能为空', trigger: 'blur' }],
  startTime: [{ required: true, message: '开始时间不能为空', trigger: 'change' }],
  endTime: [{ required: true, message: '结束时间不能为空', trigger: 'change' }]
}

function getList() {
  loading.value = true
  listGoods(queryParams.value).then(res => {
    goodsList.value = res.rows
    total.value = res.total
  }).finally(() => {
    loading.value = false
  })
}

function resetForm() {
  form.value = {
    seckillId: undefined,
    name: undefined,
    description: undefined,
    price: 0.01,
    originalPrice: 0,
    inventory: 100,
    status: '0',
    startTime: undefined,
    endTime: undefined
  }
  proxy.resetForm('formRef')
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

function handleAdd() {
  resetForm()
  open.value = true
  title.value = '新增秒杀商品'
}

function handleUpdate(row) {
  resetForm()
  getGoods(row.seckillId).then(res => {
    form.value = res.data
    open.value = true
    title.value = '修改秒杀商品'
  })
}

function submitForm() {
  proxy.$refs['formRef'].validate(valid => {
    if (!valid) return
    const request = form.value.seckillId ? updateGoods(form.value) : addGoods(form.value)
    request.then(() => {
      proxy.$modal.msgSuccess(form.value.seckillId ? '修改成功' : '新增成功')
      open.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除商品「' + row.name + '」吗？').then(() => {
    return delGoods(row.seckillId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

onMounted(getList)
</script>

<style scoped>
.seckill-price {
  color: #ff5a1f;
  font-weight: 700;
}
</style>
