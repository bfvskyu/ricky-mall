<template>
  <div class="register-container">
    <el-card class="register-box">
      <h2 class="title">加入瑞奇商城</h2>
      <el-form :model="registerForm" label-width="80px">
        <el-form-item label="账号"><el-input v-model="registerForm.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="registerForm.password" type="password" show-password /></el-form-item>
        <el-form-item label="确认密码"><el-input v-model="registerForm.confirmPassword" type="password" show-password /></el-form-item>
        <el-form-item><el-button type="success" style="width: 100%;" @click="handleRegister" :loading="loading">立即注册</el-button></el-form-item>
        <div class="bottom-link"><el-link type="info" @click="goToLogin">已有账号？去登录</el-link></div>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/user' 
const router = useRouter(), loading = ref(false)
const registerForm = reactive({ username: '', password: '', confirmPassword: '' })
const handleRegister = async () => {
  if (registerForm.password !== registerForm.confirmPassword) { ElMessage.error('两次输入的密码不一致！'); return }
  try {
    loading.value = true
    await register({ username: registerForm.username, password: registerForm.password })
    ElMessage.success('注册成功，请登录！')
    router.push('/login')
  } catch (error) {} finally { loading.value = false }
}
const goToLogin = () => router.push('/login')
</script>
<style scoped>
.register-container { height: 100vh; display: flex; justify-content: center; align-items: center; background-color: #3b4d54; }
.register-box { width: 400px; padding: 20px; border-radius: 8px; }
.title { text-align: center; margin-bottom: 30px; color: #333; }
.bottom-link { text-align: right; margin-top: 15px; }
</style>