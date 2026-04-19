import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
    baseURL: '/api',
    timeout: 10000
})

request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('sa-token')
        if (token) {
            // 💡 这里已经帮你改好了暗号
            config.headers['Authorization'] = token
        }
        return config
    },
    error => Promise.reject(error)
)

request.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code === 200) {
            return res.data
        } else {
            if (res.code === 401) {
                ElMessage.error('登录已失效，请重新登录！')
                localStorage.removeItem('sa-token')
                router.push('/login')
            } else {
                ElMessage.error(res.message || '系统异常')
            }
            return Promise.reject(new Error(res.message || 'Error'))
        }
    },
    error => {
        ElMessage.error('网络异常或服务器宕机！')
        return Promise.reject(error)
    }
)

export default request