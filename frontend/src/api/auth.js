// 用户认证接口封装
import request from './request'

// POST /auth/register 用户注册
export function register(data) {
  return request.post('/auth/register', data)
}

// POST /auth/login 用户登录，返回 { token, username }
export function login(data) {
  return request.post('/auth/login', data)
}
