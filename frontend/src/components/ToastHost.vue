<!-- 全局提示容器：固定在右上角渲染成功/错误消息 -->
<script setup>
import { toastState } from '../utils/toast'
</script>

<template>
  <div class="toast-host" aria-live="polite">
    <div
      v-for="item in toastState.list"
      :key="item.id"
      class="toast-item"
      :class="item.type === 'error' ? 'toast-error' : 'toast-success'"
    >
      {{ item.message }}
    </div>
  </div>
</template>
