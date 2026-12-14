import axios from 'axios'
import { ElMessage } from 'element-plus'
import { authState, clearAuth } from './auth'
import router from '@/router'

// 统一 Axios 实例：开发环境由 Vite 代理 /api，上线后由 Nginx 反向代理
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  if (authState.token) {
    config.headers.Authorization = `Bearer ${authState.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    ElMessage.error(res.message || '请求失败')
    if (res.code === 40100) {
      clearAuth()
      router.push('/login')
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.response?.data?.message || '网络异常，请检查后端服务是否已启动')
    return Promise.reject(error)
  }
)

export default request
