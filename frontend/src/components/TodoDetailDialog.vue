<!-- 任务详情弹窗：展示单条任务的完整字段 -->
<script setup>
defineProps({
  todo: {
    type: Object,
    required: true,
  },
})

const emit = defineEmits(['close'])
</script>

<template>
  <div class="modal-mask" @click.self="emit('close')">
    <div class="modal-card" role="dialog" aria-modal="true" aria-label="任务详情">
      <div class="modal-header">
        <h3>任务详情</h3>
        <button type="button" class="btn btn-ghost btn-sm" @click="emit('close')">
          关闭
        </button>
      </div>

      <div class="modal-body">
        <dl class="detail-list">
          <div class="detail-row">
            <dt>任务 ID</dt>
            <dd>{{ todo.id }}</dd>
          </div>
          <div class="detail-row">
            <dt>状态</dt>
            <dd>
              <span class="badge" :class="todo.completed ? 'badge-done' : 'badge-pending'">
                {{ todo.statusText || (todo.completed ? '已完成' : '进行中') }}
              </span>
            </dd>
          </div>
          <div class="detail-row">
            <dt>任务内容</dt>
            <dd class="detail-content">{{ todo.content }}</dd>
          </div>
          <div class="detail-row">
            <dt>创建时间</dt>
            <dd>{{ todo.createTime || '—' }}</dd>
          </div>
          <div class="detail-row">
            <dt>更新时间</dt>
            <dd>{{ todo.updateTime || '—' }}</dd>
          </div>
        </dl>
      </div>

      <div class="modal-footer">
        <button type="button" class="btn btn-primary" @click="emit('close')">
          关闭
        </button>
      </div>
    </div>
  </div>
</template>
