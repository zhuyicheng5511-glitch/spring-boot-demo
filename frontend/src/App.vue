<!-- 根组件：依据 authState.token 切换登录页与任务主面板 -->
<script setup>
import { authState, clearAuth } from './utils/auth'
import { toast } from './utils/toast'
import LoginPanel from './components/LoginPanel.vue'
import TodoBoard from './components/TodoBoard.vue'
import ToastHost from './components/ToastHost.vue'

function handleLogout() {
  clearAuth()
  toast.success('已退出登录')
}
</script>

<template>
  <div class="app-shell">
    <header v-if="authState.token" class="topbar">
      <div class="brand">
        <span class="brand-dot"></span>
        <span>Todo 待办清单</span>
      </div>
      <div class="user-bar">
        <span class="username" :title="authState.username || '当前用户'">
          {{ authState.username || '当前用户' }}
        </span>
        <button type="button" class="btn btn-ghost btn-sm" @click="handleLogout">
          退出登录
        </button>
      </div>
    </header>

    <main class="main-container">
      <LoginPanel v-if="!authState.token" />
      <TodoBoard v-else />
    </main>

    <ToastHost />
  </div>
</template>
