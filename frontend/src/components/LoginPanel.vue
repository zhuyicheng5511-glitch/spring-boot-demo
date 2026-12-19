<!-- 登录与注册面板：支持 Tab 切换和前端基础参数校验 -->
<script setup>
import { reactive, ref } from 'vue'
import { login, register } from '../api/auth'
import { setAuth } from '../utils/auth'
import { toast } from '../utils/toast'

const mode = ref('login')
const submitting = ref(false)
const formError = ref('')

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
})

function switchMode(nextMode) {
  if (mode.value === nextMode || submitting.value) return
  mode.value = nextMode
  formError.value = ''
  form.password = ''
  form.confirmPassword = ''
}

function validate() {
  const username = form.username.trim()
  if (!username) return '用户名不能为空'
  if (username.length < 3 || username.length > 20) {
    return '用户名长度需在 3~20 个字符之间'
  }
  if (!form.password) return '密码不能为空'
  if (form.password.length < 6 || form.password.length > 30) {
    return '密码长度需在 6~30 个字符之间'
  }
  if (mode.value === 'register' && form.password !== form.confirmPassword) {
    return '两次输入的密码不一致'
  }
  return ''
}

async function handleSubmit() {
  formError.value = validate()
  if (formError.value) return

  const payload = {
    username: form.username.trim(),
    password: form.password,
  }

  submitting.value = true
  try {
    if (mode.value === 'login') {
      const data = await login(payload)
      setAuth(data.token, data.username)
      toast.success(`欢迎回来，${data.username}`)
    } else {
      const msg = await register(payload)
      toast.success(typeof msg === 'string' && msg ? msg : '注册成功，请登录')
      // 注册成功后切回登录页，保留用户名并清空密码
      mode.value = 'login'
      form.username = payload.username
      form.password = ''
      form.confirmPassword = ''
    }
  } catch (err) {
    formError.value = err.message || '操作失败'
    toast.error(formError.value)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <section class="auth-card card">
    <div class="auth-header">
      <h1>Todo 待办清单</h1>
      <p class="muted">Spring Boot + Vue 3 前后端分离练习</p>
    </div>

    <div class="auth-tabs" role="tablist">
      <button
        type="button"
        class="tab-btn"
        :class="{ active: mode === 'login' }"
        :disabled="submitting"
        @click="switchMode('login')"
      >
        登录
      </button>
      <button
        type="button"
        class="tab-btn"
        :class="{ active: mode === 'register' }"
        :disabled="submitting"
        @click="switchMode('register')"
      >
        注册
      </button>
    </div>

    <form class="auth-form" @submit.prevent="handleSubmit" novalidate>
      <label class="field">
        <span>用户名</span>
        <input
          v-model="form.username"
          type="text"
          class="input"
          placeholder="3~20 个字符"
          autocomplete="username"
          maxlength="20"
          :disabled="submitting"
        />
      </label>

      <label class="field">
        <span>密码</span>
        <input
          v-model="form.password"
          type="password"
          class="input"
          placeholder="6~30 个字符"
          :autocomplete="mode === 'login' ? 'current-password' : 'new-password'"
          maxlength="30"
          :disabled="submitting"
        />
      </label>

      <label v-if="mode === 'register'" class="field">
        <span>确认密码</span>
        <input
          v-model="form.confirmPassword"
          type="password"
          class="input"
          placeholder="请再次输入密码"
          autocomplete="new-password"
          maxlength="30"
          :disabled="submitting"
        />
      </label>

      <p v-if="formError" class="form-error">{{ formError }}</p>

      <button type="submit" class="btn btn-primary btn-block" :disabled="submitting">
        {{ submitting ? '提交中…' : mode === 'login' ? '登录' : '注册账号' }}
      </button>
    </form>
  </section>
</template>
