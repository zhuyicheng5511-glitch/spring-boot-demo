// Axios 请求实例与拦截器：统一携带 JWT Token，并按后端 Result{code, message, data} 规范解包
import axios from 'axios'
import { authState, clearAuth } from '../utils/auth'

const request = axios.create({
  baseURL: '',
  timeout: 10000,
})

// 请求拦截器：若已登录，自动在请求头附带 Bearer Token
request.interceptors.request.use(
  (config) => {
    if (authState.token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${authState.token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 响应拦截器：后端业务错误和鉴权 401 同样返回 HTTP 200，因此必须检查 res.code
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res.code === 'number') {
      if (res.code === 200) {
        return res.data
      }
      if (res.code === 401) {
        // 清理本地凭证，App.vue 监听到 token 为空会自动切回登录页
        clearAuth()
        return Promise.reject(new Error(res.message || '登录已失效，请重新登录'))
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new Error('请求超时，请稍后重试'))
    }
    const resp = error.response
    if (resp && resp.data && typeof resp.data.message === 'string' && resp.data.message) {
      if (resp.status === 401 || resp.data.code === 401) {
        clearAuth()
      }
      return Promise.reject(new Error(resp.data.message))
    }
    if (!resp || [500, 502, 503, 504].includes(resp.status)) {
      return Promise.reject(new Error('无法连接后端，请确认 Spring Boot 已在 8080 端口启动'))
    }
    return Promise.reject(new Error(error.message || '网络请求失败'))
  },
)

export default request
