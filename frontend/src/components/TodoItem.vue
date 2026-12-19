<!-- 单条待办任务组件：负责展示、行内编辑与事件透传 -->
<script setup>
import { nextTick, ref } from 'vue'
import { toast } from '../utils/toast'

const props = defineProps({
  todo: {
    type: Object,
    required: true,
  },
  selected: {
    type: Boolean,
    default: false,
  },
  busy: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['toggle-select', 'complete', 'save', 'detail', 'remove'])

const editing = ref(false)
const draft = ref('')
const editInput = ref(null)

async function startEdit() {
  if (props.busy) return
  draft.value = props.todo.content
  editing.value = true
  await nextTick()
  editInput.value?.focus()
}

function cancelEdit() {
  editing.value = false
  draft.value = ''
}

function submitEdit() {
  const value = draft.value.trim()
  if (!value) {
    editInput.value?.focus()
    return
  }
  if (value.length > 255) {
    toast.error('任务内容最多 255 个字符')
    editInput.value?.focus()
    return
  }
  if (value === props.todo.content) {
    cancelEdit()
    return
  }
  emit('save', props.todo.id, value)
  editing.value = false
}

function handleRemove() {
  if (window.confirm(`确定删除任务「${props.todo.content}」吗？`)) {
    emit('remove', props.todo.id)
  }
}
</script>

<template>
  <li class="todo-item" :class="{ 'is-completed': todo.completed }">
    <input
      type="checkbox"
      class="todo-checkbox"
      :checked="selected"
      :disabled="busy"
      :aria-label="`选择任务 ${todo.id}`"
      @change="emit('toggle-select', todo.id)"
    />

    <div class="todo-main">
      <div v-if="editing" class="todo-edit-row">
        <input
          ref="editInput"
          v-model="draft"
          type="text"
          class="input input-sm"
          maxlength="255"
          placeholder="任务内容不能为空（最多 255 字）"
          @keyup.enter="submitEdit"
          @keyup.esc="cancelEdit"
        />
        <button type="button" class="btn btn-primary btn-sm" :disabled="!draft.trim()" @click="submitEdit">
          保存
        </button>
        <button type="button" class="btn btn-ghost btn-sm" @click="cancelEdit">
          取消
        </button>
      </div>

      <template v-else>
        <div class="todo-title-row">
          <span class="todo-content">{{ todo.content }}</span>
          <span class="badge" :class="todo.completed ? 'badge-done' : 'badge-pending'">
            {{ todo.statusText || (todo.completed ? '已完成' : '进行中') }}
          </span>
        </div>
        <div class="todo-meta">
          <span>ID: {{ todo.id }}</span>
          <span v-if="todo.createTime">创建于 {{ todo.createTime }}</span>
        </div>
      </template>
    </div>

    <div v-if="!editing" class="todo-actions">
      <!-- 后端没有“取消完成”接口，因此已完成任务不展示完成按钮 -->
      <button
        v-if="!todo.completed"
        type="button"
        class="btn btn-ghost btn-sm btn-accent"
        :disabled="busy"
        @click="emit('complete', todo.id)"
      >
        完成
      </button>
      <button type="button" class="btn btn-ghost btn-sm" :disabled="busy" @click="startEdit">
        编辑
      </button>
      <button type="button" class="btn btn-ghost btn-sm" :disabled="busy" @click="emit('detail', todo.id)">
        详情
      </button>
      <button type="button" class="btn btn-ghost btn-sm btn-danger-text" :disabled="busy" @click="handleRemove">
        删除
      </button>
    </div>
  </li>
</template>
