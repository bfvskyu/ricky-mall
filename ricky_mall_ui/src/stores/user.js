import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user',() => {
    // 初始化 Token 时，优先去浏览器的物理口袋 (localStorage) 里摸一下
    const token = ref(localStorage.getItem('sa-token') || '')

    // 存入/更新 Token 的方法
    const setToken = (newToken) =>{
        token.value = newToken
        localStorage.setItem('sa-token',newToken)
    }
    
    // 清除 Token 的方法 (比如用户点击退出登录)
    const clearToken = () =>{
        token.value = ''
        localStorage.removeItem('sa-token')
    }
    
    return {
        token,
        setToken,
        clearToken
    }
})