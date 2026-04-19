<template>
  <div class="login-container">
    <el-card class="login-box">
      <h2 class="title">瑞奇商城后台登录</h2>
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="账号"><el-input v-model="loginForm.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="loginForm.password" type="password" show-password /></el-form-item>
        <el-form-item label="验证码">
          <div class="captcha-box">
            <el-input v-model="loginForm.code" style="width: 140px;" />
            <img :src="captchaImg" @click="fetchCaptcha" class="captcha-img" />
          </div>
        </el-form-item>
        <el-form-item><el-button type="primary" style="width: 100%;" @click="handleLogin" :loading="loading">登 录</el-button></el-form-item>
        <div style="text-align: right; margin-top: 10px;"><el-link type="primary" @click="$router.push('/register')">去注册</el-link></div>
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
const router = useRouter(), userStore = useUserStore()
const loginForm = reactive({ username: '', password: '', code: '', uuid: '' })
const captchaImg = ref(''), loading = ref(false)
const fetchCaptcha = async () => {
  try { const res = await getCaptcha(); captchaImg.value = res.image; loginForm.uuid = res.uuid } catch(err) {}
}
const handleLogin = async () => {
  try {
    loading.value = true
    const token = await login(loginForm)
    ElMessage.success('登录成功！')
    userStore.setToken(token)
    router.push('/')
  } catch (error) { fetchCaptcha() } finally { loading.value = false }
}
onMounted(() => fetchCaptcha())
</script>
<style scoped>
.login-container { height: 100vh; display: flex; justify-content: center; align-items: center; background-color: #2b3a42; }
.login-box { width: 400px; padding: 20px; border-radius: 8px; }
.title { text-align: center; margin-bottom: 30px; color: #333; }
.captcha-box { display: flex; align-items: center; gap: 10px; }
.captcha-img { height: 32px; cursor: pointer; border-radius: 4px; border: 1px solid #dcdfe6; }
</style>