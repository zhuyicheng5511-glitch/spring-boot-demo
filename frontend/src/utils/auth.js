// 极简登录状态管理：使用 Vue reactive + localStorage 持久化（无需引入 Pinia）
import { reactive } from 'vue'

const TOKEN_KEY = 'todo_token'
const USERNAME_KEY = 'todo_username'

export const authState = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  username: localStorage.getItem(USERNAME_KEY) || '',
})

export function setAuth(token, username) {
  authState.token = token || ''
  authState.username = username || ''
  localStorage.setItem(TOKEN_KEY, authState.token)
  localStorage.setItem(USERNAME_KEY, authState.username)
}

export function clearAuth() {
  authState.token = ''
  authState.username = ''
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USERNAME_KEY)
}
