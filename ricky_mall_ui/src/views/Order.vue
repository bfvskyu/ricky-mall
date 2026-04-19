<template>
  <div class="order-container">
    <el-card class="order-box" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>💳 瑞奇商城收银台</span><span class="order-id">订单号: {{ orderId }}</span>
        </div>
      </template>
      <div class="countdown-area" v-if="orderStatus === 'pending'">
        <div class="time-text">支付剩余时间</div>
        <div class="time-number" :class="{ 'danger': timeLeft <= 3 }">
          00:00:{{ timeLeft < 10 ? '0' + timeLeft : timeLeft }}
        </div>
      </div>
      <div class="status-area" v-else-if="orderStatus === 'paid'">
        <el-result icon="success" title="支付成功" sub-title="您的订单已进入打包队列" />
      </div>
      <div class="status-area" v-else-if="orderStatus === 'expired'">
        <el-result icon="error" title="订单已关闭" sub-title="超时未支付，死信队列已回收该订单" />
      </div>
      <div class="action-area" v-if="orderStatus === 'pending'">
        <div class="price">¥ 399.00</div>
        <el-button type="primary" size="large" @click="handlePay" :loading="loading" class="pay-btn">立即支付</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { payOrder } from '@/api/order'

const route = useRoute()
const orderId = route.params.id
const timeLeft = ref(10) 
const orderStatus = ref('pending') 
const loading = ref(false)
let timer = null 

const startCountdown = () => {
  timer = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      orderStatus.value = 'expired'
      clearInterval(timer) 
      ElMessage.warning('订单超时，已自动取消！')
    }
  }, 1000)
}

const handlePay = async () => {
  try {
    loading.value = true
    await payOrder(orderId)
    orderStatus.value = 'paid'
    clearInterval(timer) 
    ElMessage.success('支付成功，Redis 销量准备飙升！')
  } catch (error) {
    console.error('支付失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => { startCountdown() })
onUnmounted(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.order-container { min-height: 100vh; display: flex; justify-content: center; align-items: center; background-color: var(--el-bg-color-page); }
.order-box { width: 500px; border-radius: 8px; border: none; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: bold; color: #1A1C1F; }
.order-id { font-size: 13px; color: #909399; font-weight: normal; }
.countdown-area { text-align: center; padding: 50px 0; }
.time-text { font-size: 16px; color: #909399; margin-bottom: 15px; }
.time-number { font-size: 56px; font-weight: bold; color: #1A1C1F; font-variant-numeric: tabular-nums; transition: color 0.3s; }
.time-number.danger { color: #F56C6C; }
.action-area { display: flex; justify-content: space-between; align-items: center; margin-top: 10px; padding-top: 25px; border-top: 1px solid var(--el-border-color-light); }
.price { font-size: 28px; font-weight: bold; color: #1A1C1F; }
.pay-btn { background-color: var(--el-color-primary); border-color: var(--el-color-primary); padding: 0 30px; }
.pay-btn:hover { background-color: var(--el-color-primary-light-3); border-color: var(--el-color-primary-light-3); }
</style>