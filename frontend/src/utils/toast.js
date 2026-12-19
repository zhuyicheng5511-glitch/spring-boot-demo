// 全局轻提示（Toast）状态与快捷方法
import { reactive } from 'vue'

let seed = 1

export const toastState = reactive({
  list: [],
})

function pushToast(message, type = 'success', duration = 2500) {
  const id = seed++
  toastState.list.push({ id, message, type })
  window.setTimeout(() => {
    const index = toastState.list.findIndex((item) => item.id === id)
    if (index !== -1) {
      toastState.list.splice(index, 1)
    }
  }, duration)
}

export const toast = {
  success(message) {
    pushToast(message, 'success')
  },
  error(message) {
    pushToast(message, 'error', 3200)
  },
}
