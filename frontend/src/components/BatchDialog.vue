<!-- 批量导入弹窗：支持追加导入（POST /todos/batch）和全量替换（PUT /todos/replace） -->
<script setup>
import { ref } from 'vue'

const props = defineProps({
  submitting: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['submit', 'close'])

const text = ref('')
const mode = ref('append')
const errorMsg = ref('')

function handleClose() {
  if (props.submitting) return
  emit('close')
}

function handleSubmit() {
  errorMsg.value = ''
  const contents = text.value
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line.length > 0)

  if (contents.length === 0) {
    errorMsg.value = '请至少输入一条有效任务'
    return
  }

  const overLimitIndex = contents.findIndex((line) => line.length > 255)
  if (overLimitIndex !== -1) {
    errorMsg.value = `第 ${overLimitIndex + 1} 条有效任务超过 255 个字符限制`
    return
  }

  if (mode.value === 'replace') {
    const confirmed = window.confirm(
      `全量替换会先清空你现有的全部任务，再导入这 ${contents.length} 条新任务，确定继续吗？`,
    )
    if (!confirmed) return
  }

  emit('submit', { mode: mode.value, contents })
}
</script>

<template>
  <div class="modal-mask" @click.self="handleClose">
    <div class="modal-card" role="dialog" aria-modal="true" aria-label="批量导入任务">
      <div class="modal-header">
        <h3>批量导入任务</h3>
        <button type="button" class="btn btn-ghost btn-sm" :disabled="submitting" @click="handleClose">
          关闭
        </button>
      </div>

      <div class="modal-body">
        <div class="radio-group">
          <label class="radio-option">
            <input v-model="mode" type="radio" value="append" :disabled="submitting" />
            <span>追加导入（POST /todos/batch）</span>
          </label>
          <label class="radio-option radio-danger">
            <input v-model="mode" type="radio" value="replace" :disabled="submitting" />
            <span>全量替换（PUT /todos/replace，会先清空现有任务）</span>
          </label>
        </div>

        <label class="field">
          <span>每行一条任务（单条最多 255 字）</span>
          <textarea
            v-model="text"
            class="textarea"
            rows="7"
            placeholder="例如：&#10;复习 MyBatis 动态 SQL&#10;完成 Vue 前端联调&#10;整理学习复盘"
            :disabled="submitting"
          ></textarea>
        </label>

        <p v-if="errorMsg" class="form-error">{{ errorMsg }}</p>
      </div>

      <div class="modal-footer">
        <button type="button" class="btn btn-ghost" :disabled="submitting" @click="handleClose">
          取消
        </button>
        <button
          type="button"
          class="btn"
          :class="mode === 'replace' ? 'btn-danger' : 'btn-primary'"
          :disabled="submitting"
          @click="handleSubmit"
        >
          {{ submitting ? '导入中…' : mode === 'replace' ? '确认替换' : '确认导入' }}
        </button>
      </div>
    </div>
  </div>
</template>
