import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      const message = res.message || res.msg || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }
    return res
  },
  (error) => {
    const message = error.response?.data?.message || error.response?.data?.msg
    if (error.response?.status === 401) {
      ElMessage.error(message || '请先登录')
      window.location.href = '/login'
    } else {
      ElMessage.error(message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
