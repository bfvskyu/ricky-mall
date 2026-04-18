import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
// 1. 创建 Axios 实例
const request = axios.create({
    // 基础路径：只要用了这个 request，所有网址前面自动加上 /api
    baseURL:'/api',
    // 极限超时时间：10秒钟后端不理我，直接掐断报错
    timeout: 10000
})
// 2. 请求拦截器
request.interceptors.request.use(
    config =>{
        // 💡 核心动作：从浏览器本地仓库 (localStorage) 里拿出 Token
        const token = localStorage.getItem('sa-token')
        if(token){
            config.headers['satoken'] = token
        }
        return config
    },
    error =>{
        // 几乎不会触发，除非浏览器断网或者极其极端的请求拼装错误
        return Promise.reject(error)
    }
)


//3. 响应拦截器
request.interceptors.response.use(
    response =>{
        // 💡 这里的 response 包含了极其臃肿的 HTTP 信息，我们只要后端传回来的数据实体 (Result对象)
        const res = response.data
        if(res.code === 200){
            return res.data
        }
        else{
            if(res.code === 401){
                ElMessage.error('登录已失效，请重新登录！')
                // 清除旧的过期 Token
                localStorage.removeItem('sa-token')
                router.push('/login')
            }else{
                // 其他业务报错 (如：库存不足、密码错误)，直接把后端给的 message 弹出来
                ElMessage.error(res.message || '系统异常')
            }
            // 截断这个请求，Vue 页面里的 try-catch 就能捕获到异常了
            return Promise.reject(new Error(res.message || 'Error'))
        }
    },
    error =>{
        // 这是极其严重的错误：比如 Spring Boot 死机了、跨域拦截了、网络断了
        console.error('入境安检发生灾难级错误：', error)
        ElMessage.error('网络异常或服务器宕机！')
        return Promise.reject(error)
    }
)



// 把配置好的海关暴露出去，供其他文件使用
export default request