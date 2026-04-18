<template>
  <div class="order-container">
    <el-card class="order-box" shadow="hover">
      
      <template #header>
        <div class="card-header">
          <span>💳 瑞奇商城收银台</span>
          <span class="order-id">订单号: {{ orderId }}</span>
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
        <el-button type="primary" size="large" @click="handlePay" :loading="loading" class="pay-btn">
          立即支付
        </el-button>
      </div>

    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { payOrder } from '@/api/order' // 你之前已经写好的海关专线

const route = useRoute()

// 💡 灵魂 1：从交通警察那里拿到网址里的 :id
const orderId = route.params.id

// 页面响应式状态
const timeLeft = ref(10) // 死信倒计时：10秒！
const orderStatus = ref('pending') // 订单状态机：pending待支付, paid已支付, expired已过期
const loading = ref(false)
let timer = null // 用来装定时器的容器

// 💡 灵魂 2：倒计时引擎
const startCountdown = () => {
  // 每隔 1000 毫秒（1秒）执行一次里面的代码
  timer = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      // 时间到 0 了！前端状态机切换到 expired
      orderStatus.value = 'expired'
      clearInterval(timer) // 必须砸碎定时器，不然它还在后台空转
      ElMessage.warning('订单超时，已自动取消！')
    }
  }, 1000)
}

// 💡 灵魂 3：点击支付动作
const handlePay = async () => {
  try {
    loading.value = true
    // 呼叫后端：大爷，我付钱了！
    await payOrder(orderId)

    // 如果没报错，说明后端收到了且验证通过了
    orderStatus.value = 'paid'
    clearInterval(timer) // 抢在倒计时结束前，砸碎定时器！
    ElMessage.success('支付成功，Redis 销量准备飙升！')

  } catch (error) {
    console.error('支付失败', error)
  } finally {
    loading.value = false
  }
}

// Vue 生命周期：大楼刚建好（页面加载完毕）时，启动引擎！
onMounted(() => {
  startCountdown()
})

// 🚨 极其重要的大厂规范：Vue 生命周期之【大楼拆除时】
// 如果用户在倒计时第 5 秒的时候，点浏览器返回键去了首页。
// 页面虽然没了，但那个每秒跑一次的 setInterval 就像幽灵一样会在内存里永远跑下去！
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.order-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  /* 完美继承你在 App.vue 里写的大厂灰背景 */
  background-color: var(--el-bg-color-page); 
}

.order-box {
  width: 500px;
  border-radius: 8px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  color: #1A1C1F;
}

.order-id {
  font-size: 13px;
  color: #909399;
  font-weight: normal;
}

.countdown-area {
  text-align: center;
  padding: 50px 0;
}

.time-text {
  font-size: 16px;
  color: #909399;
  margin-bottom: 15px;
}

.time-number {
  font-size: 56px;
  font-weight: bold;
  color: #1A1C1F;
  /* 极其细节的设计：让数字等宽显示，这样倒计时的时候数字才不会左右乱抖！ */
  font-variant-numeric: tabular-nums; 
  transition: color 0.3s;
}

.time-number.danger {
  color: #F56C6C; /* 最后 3 秒的致命深红 */
}

.action-area {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
  padding-top: 25px;
  border-top: 1px solid var(--el-border-color-light);
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #1A1C1F;
}

/* 按钮也继承你的深灰色高级风 */
.pay-btn {
  background-color: var(--el-color-primary);
  border-color: var(--el-color-primary);
  padding: 0 30px;
}
.pay-btn:hover {
  background-color: var(--el-color-primary-light-3);
  border-color: var(--el-color-primary-light-3);
}
</style>