<template>
  <div class="home-container">
    <header class="mall-header">
      <div class="logo">Ricky Mall</div>
      <div class="user-info">
        <el-button type="info" plain @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="main-content">
      <el-row :gutter="30">
        <el-col :span="16">
          <div class="section-title">最新上架</div>
          <div class="product-grid">
            <el-card v-for="item in mockProducts" :key="item.id" class="product-card" shadow="hover">
              <div class="product-placeholder">商品图片区</div>
              <div class="product-info">
                <h3 class="name">{{ item.name }}</h3>
                <div class="bottom-bar">
                  <span class="price">¥ {{ item.price }}</span>
                  <el-button type="primary" size="small" @click="openOrderDialog(item)">去抢购</el-button>
                </div>
              </div>
            </el-card>
          </div>
        </el-col>

        <el-col :span="8">
          <el-card class="ranking-card" shadow="never">
            <template #header>
              <div class="ranking-header">
                <span class="fire-icon">🔥</span><span class="title">瑞奇热玩榜</span>
              </div>
            </template>
            <div class="ranking-list" v-loading="loading">
              <div v-for="(item, index) in top10List" :key="item.id" class="ranking-item">
                <div class="rank-num" :class="{'top-3': index < 3}">{{ index + 1 }}</div>
                <div class="rank-name">{{ item.name }}</div>
                <div class="rank-score">{{ item.heatScore }} 热度</div>
              </div>
              <el-empty v-if="top10List.length === 0 && !loading" description="暂无热榜数据" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </main>

    <el-dialog v-model="dialogVisible" title="确认下单信息" width="400px">
      <div v-if="selectedProduct" class="order-confirm-box">
        <h3 style="margin-top: 0; color: #1A1C1F;">{{ selectedProduct.name }}</h3>
        <p style="font-size: 18px; font-weight: bold; color: #F56C6C;">单价: ¥ {{ selectedProduct.price }}</p>
        <div style="display: flex; align-items: center; margin-top: 20px;">
          <span style="margin-right: 15px; color: #606266;">购买数量：</span>
          <el-input-number v-model="buyCount" :min="1" :max="10" />
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="confirmOrder">提交订单</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getTop10Products } from '@/api/product'
import { ElMessage } from 'element-plus'
import { createOrder } from '@/api/order'

const router = useRouter()
const userStore = useUserStore()
const dialogVisible = ref(false)
const selectedProduct = ref(null)
const buyCount = ref(1)
const submitLoading = ref(false)
const top10List = ref([])
const loading = ref(false)

const openOrderDialog = (item) => {
  selectedProduct.value = item
  buyCount.value = 1 
  dialogVisible.value = true
}

const confirmOrder = async () => {
  try {
    submitLoading.value = true
    const payload = { productId: selectedProduct.value.id, buyQuantity: buyCount.value }
    const realOrderId = await createOrder(payload)
    dialogVisible.value = false
    ElMessage.success('订单创建成功，正在前往收银台...')
    router.push(`/order/${realOrderId}`)
  } catch (error) {
    console.error('建单失败', error)
  } finally {
    submitLoading.value = false
  }
}

const mockProducts = ref([
  { id: 1, name: '瑞奇绝版纪念徽章', price: '99.00' },
  { id: 2, name: '瑞奇机械键盘Pro', price: '399.00' },
  { id: 3, name: 'IoT 极客开发板', price: '129.00' },
  { id: 4, name: 'Blender 3D 建模秘籍', price: '49.00' }
])

const fetchTop10 = async () => {
  try {
    loading.value = true
    const res = await getTop10Products()
    top10List.value = res 
  } catch (error) {
    console.error("获取排行榜失败", error)
  } finally {
    loading.value = false
  }
}

const handleLogout = () => {
  userStore.clearToken()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(() => { fetchTop10() })
</script>

<style scoped>
.home-container { min-height: 100vh; background-color: var(--el-bg-color-page); }
.mall-header { height: 60px; background-color: #1A1C1F; display: flex; justify-content: space-between; align-items: center; padding: 0 40px; color: #fff; }
.mall-header .logo { font-size: 20px; font-weight: bold; letter-spacing: 2px; }
.main-content { max-width: 1200px; margin: 40px auto; padding: 0 20px; }
.section-title { font-size: 24px; font-weight: bold; color: #2C2E33; margin-bottom: 20px; }
.product-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 20px; }
.product-card { border: none; border-radius: 8px; }
.product-placeholder { height: 160px; background-color: #F0F2F5; display: flex; align-items: center; justify-content: center; color: #909399; font-size: 14px; }
.product-info { padding: 15px 5px 5px; }
.product-info .name { font-size: 16px; margin: 0 0 15px 0; color: #303133; }
.bottom-bar { display: flex; justify-content: space-between; align-items: center; }
.bottom-bar .price { font-size: 18px; font-weight: bold; color: #1A1C1F; }
.ranking-card { border-radius: 8px; border: none; background-color: #fff; }
.ranking-header { font-size: 18px; font-weight: bold; color: #1A1C1F; }
.ranking-item { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px solid #F0F2F5; }
.ranking-item:last-child { border-bottom: none; }
.rank-num { width: 24px; height: 24px; background-color: #F0F2F5; color: #909399; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: bold; margin-right: 12px; }
.rank-num.top-3 { background-color: #2C2E33; color: #fff; }
.rank-name { flex: 1; font-size: 14px; color: #303133; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rank-score { font-size: 12px; color: #909399; }
</style>