<template>
  <div class="register-container">
    <el-card class="register-box">
      <h2 class="title">加入瑞奇商城</h2>
      
      <el-form :model="registerForm" label-width="80px">
        
        <el-form-item label="账号">
          <el-input v-model="registerForm.username" placeholder="请输入想要注册的账号" />
        </el-form-item>
        
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>

        <el-form-item label="确认密码">
          <el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
        </el-form-item>

        <el-form-item>
          <el-button type="success" style="width: 100%;" @click="handleRegister" :loading="loading">
            立即注册
          </el-button>
        </el-form-item>

        <div class="bottom-link">
          <el-link type="info" @click="goToLogin">已有账号？去登录</el-link>
        </div>

      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/user' // 引入第一步写好的接口

const router = useRouter()
const loading = ref(false)

// 表单数据 (你可以根据你的 RegisterDto 增删字段)
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '' 
})

// 执行注册逻辑
const handleRegister = async () => {
  // 1. 前端第一道防线：非空校验
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('账号和密码不能为空！')
    return
  }
  // 2. 前端第二道防线：密码一致性校验
  if (registerForm.password !== registerForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致！')
    return
  }

  try {
    loading.value = true
    
    // 💡 剔除掉纯前端用的 confirmPassword，只把后端需要的扔过去
    const payload = {
      username: registerForm.username,
      password: registerForm.password
    }

    // 3. 呼叫后端！
    await register(payload)
    
    // 4. 注册成功后的极致体验：提示 + 自动跳回登录页
    ElMessage.success('注册成功，请登录！')
    router.push('/login')
    
  } catch (error) {
    console.error("注册失败", error)
  } finally {
    loading.value = false
  }
}

// 路由跳转
const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
/* 偷懒大法：直接复用登录页的冷淡风样式，改下背景色区分一下 */
.register-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #3b4d54; 
}

.register-box {
  width: 400px;
  padding: 20px;
  border-radius: 8px;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.bottom-link {
  text-align: right;
  margin-top: 15px;
}
</style>