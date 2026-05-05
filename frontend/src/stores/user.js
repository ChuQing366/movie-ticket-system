import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo } from '../api/user'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  const isLoggedIn = ref(!!token.value)

  const login = async (loginData) => {
    const res = await loginApi(loginData)
    token.value = res.data.token
    user.value = res.data
    isLoggedIn.value = true
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('refreshToken', res.data.refreshToken)
    return res
  }

  const fetchUserInfo = async () => {
    if (token.value) {
      const res = await getUserInfo()
      user.value = res.data
    }
  }

  const logout = () => {
    user.value = null
    token.value = ''
    isLoggedIn.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
  }

  return { user, token, isLoggedIn, login, fetchUserInfo, logout }
})
