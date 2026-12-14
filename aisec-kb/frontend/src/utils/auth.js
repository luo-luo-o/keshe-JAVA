import { reactive } from 'vue'

// 基于 localStorage + Vue reactive 的极简登录态管理（不引入 Pinia）
const TOKEN_KEY = 'aisec_token'
const USER_KEY = 'aisec_user'

export const authState = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  userInfo: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
})

export function setAuth(token, userInfo) {
  authState.token = token
  authState.userInfo = userInfo
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(userInfo))
}

export function clearAuth() {
  authState.token = ''
  authState.userInfo = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export const isLoggedIn = () => Boolean(authState.token)
export const isAdmin = () => authState.userInfo?.role === 'ADMIN'
