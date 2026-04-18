<template>
    <div class="login-container">
    <el-card class="login-box">
      <h2 class="title">瑞奇商城后台登录</h2>
      
      <el-form :model="loginForm" label-width="80px">
        
        <el-form-item label="账号">
          <el-input v-model="loginForm.username" placeholder="请输入账号" />
        </el-form-item>
        
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>

        <el-form-item label="验证码">
          <div class="captcha-box">
            <el-input v-model="loginForm.code" placeholder="验证码" style="width: 140px;" />
            <img :src="captchaImg" @click="fetchCaptcha" class="captcha-img" alt="验证码" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" style="width: 100%;" @click="handleLogin" :loading="loading">
            登 录
          </el-button>
        </el-form-item>
        <div style="text-align: right; margin-top: 10px;">
          <el-link type="primary" @click="$router.push('/register')">没有账号？去注册</el-link>
        </div>

      </el-form>
    </el-card>
  </div>
</template>
<script setup>
  import { ref, reactive, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { useUserStore } from '@/stores/user'
  import { getCaptcha, login } from '@/api/user'
  const router = useRouter()
  const userStore = useUserStore()
  // 表单数据绑定 (严格对应后端的 LoginDto)
  const loginForm = reactive({
    username: '',
    password: '',
    code: '',
    uuid: ''
  })
  // 验证码图片 Base64 字符串
  const captchaImg = ref('')
  // 按钮 loading 状态，防止用户疯狂连击
  const loading = ref(false)
  // 💡 1：去后端拿验证码
  const fetchCaptcha = async () => {
    try{
      const res = await getCaptcha()
    // 后端返回了 base64 图片数据和 uuid
    // 注意前端展示 base64 图片需要加上前缀
    captchaImg.value = res.image
    loginForm.uuid = res.uuid
    }catch(error){
      console.error("获取验证码失败", error)
    }
  }
    // 💡 2：执行登录
const handleLogin = async () => {
  // 简单的非空校验
  if (!loginForm.username || !loginForm.password || !loginForm.code) {
    ElMessage.warning('请填写完整登录信息')
    return
  }

  try {
    loading.value = true
    // 调用登录 API，把表单扔给后端
    const token = await login(loginForm)
    
    // 如果走到这里，说明拦截器没有报错，登录成功了！
    ElMessage.success('登录成功，欢迎回来！')
    
    // 存入全局金库！(海关以后发请求就靠它了)
    userStore.setToken(token)
    
    // 交通警察指挥：跳转到首页！
    router.push('/')
    
  } catch (error) {
    // 如果报错了（比如密码错误），刷新一下验证码
    fetchCaptcha()
  } finally {
    loading.value = false
  }
}
onMounted(() => {
  fetchCaptcha()
})
</script>
<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #2b3a42; /* 深色背景更显高级 */
}

.login-box {
  width: 400px;
  padding: 20px;
  border-radius: 8px;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.captcha-box {
  display: flex;
  align-items: center;
  gap: 10px; /* 输入框和图片之间的间距 */
}

.captcha-img {
  height: 32px;
  cursor: pointer; /* 鼠标放上去变成小手，提示可以点击 */
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}
</style>