import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user',() => {
    // 1. State (状态数据) —— 相当于金库里的现金

    // 初始化 Token 时，优先去浏览器的物理口袋 (localStorage) 里摸一下
    // 为什么要这样？因为如果用户按了 F5 刷新网页，Vue 内存里的数据会清空！
    // 但是 localStorage 里的数据不会丢，这样就能保持登录状态。
    const token = ref(localStorage.getItem('sa-token') || '')

    // 2. Actions (业务方法) —— 相当于金库的存取款窗口

    // 存入/更新 Token 的方法
    const setToken = (newToken) =>{
        // 存入 Vue 响应式内存 (让页面能监听到)
        token.value = newToken
        // 同步存入浏览器物理口袋 (让request.js能拿到)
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