<!-- 主待办面板：集中管理查询条件、分页、勾选集合及全部任务操作 -->
<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  batchCreate,
  batchDelete,
  clearTodos,
  completeTodo,
  createTodo,
  deleteTodo,
  fetchTodos,
  getTodo,
  replaceAll,
  updateTodo,
} from '../api/todo'
import { toast } from '../utils/toast'
import BatchDialog from './BatchDialog.vue'
import TodoDetailDialog from './TodoDetailDialog.vue'
import TodoItem from './TodoItem.vue'

const newContent = ref('')
const keyword = ref('')
const statusFilter = ref('')
const pageNum = ref(1)
const pageSize = ref(10)

const total = ref(0)
const todos = ref([])
const loading = ref(false)
const operating = ref(false)
const selectedIds = ref([])

const showBatchDialog = ref(false)
const batchSubmitting = ref(false)
const detailTodo = ref(null)

let latestRequestId = 0

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

const allChecked = computed(() => {
  if (todos.value.length === 0) return false
  return todos.value.every((item) => selectedIds.value.includes(item.id))
})

// 拉取列表数据；只接受最后一次查询响应（防止快速切换筛选时旧请求覆盖新结果）
// 如果删光了最后一页导致当前页为空，则自动回退一页重查
async function loadTodos({ allowStepBack = true } = {}) {
  const requestId = ++latestRequestId
  loading.value = true
  try {
    const data = await fetchTodos({
      keyword: keyword.value,
      completed: statusFilter.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    })
    if (requestId !== latestRequestId) return

    const list = Array.isArray(data?.list) ? data.list : []
    total.value = Number(data?.total ?? 0)

    if (allowStepBack && list.length === 0 && pageNum.value > 1) {
      pageNum.value -= 1
      await loadTodos({ allowStepBack: false })
      return
    }

    todos.value = list
    selectedIds.value = []
  } catch (err) {
    if (requestId !== latestRequestId) return
    toast.error(err.message || '加载任务失败')
  } finally {
    if (requestId === latestRequestId) {
      loading.value = false
    }
  }
}

function handleSearch() {
  pageNum.value = 1
  loadTodos()
}

function handleFilterChange() {
  pageNum.value = 1
  loadTodos()
}

function handleResetFilters() {
  keyword.value = ''
  statusFilter.value = ''
  pageSize.value = 10
  pageNum.value = 1
  loadTodos()
}

function toggleSelect(id) {
  const idx = selectedIds.value.indexOf(id)
  if (idx === -1) {
    selectedIds.value.push(id)
  } else {
    selectedIds.value.splice(idx, 1)
  }
}

function toggleSelectAll(event) {
  if (event.target.checked) {
    selectedIds.value = todos.value.map((item) => item.id)
  } else {
    selectedIds.value = []
  }
}

function changePage(nextPage) {
  if (nextPage < 1 || nextPage > totalPages.value || nextPage === pageNum.value) return
  pageNum.value = nextPage
  loadTodos()
}

async function handleAdd() {
  const content = newContent.value.trim()
  if (!content) {
    toast.error('任务内容不能为空')
    return
  }
  if (content.length > 255) {
    toast.error('任务内容最多 255 个字符')
    return
  }
  operating.value = true
  try {
    await createTodo(content)
    newContent.value = ''
    toast.success('新增任务成功')
    pageNum.value = 1
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '新增失败')
  } finally {
    operating.value = false
  }
}

async function handleComplete(id) {
  operating.value = true
  try {
    const msg = await completeTodo(id)
    toast.success(typeof msg === 'string' && msg ? msg : '任务已完成')
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '操作失败')
  } finally {
    operating.value = false
  }
}

async function handleSave(id, content) {
  operating.value = true
  try {
    const msg = await updateTodo(id, content)
    toast.success(typeof msg === 'string' && msg ? msg : '修改成功')
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '修改失败')
  } finally {
    operating.value = false
  }
}

async function handleDetail(id) {
  operating.value = true
  try {
    detailTodo.value = await getTodo(id)
  } catch (err) {
    toast.error(err.message || '获取详情失败')
  } finally {
    operating.value = false
  }
}

async function handleRemove(id) {
  operating.value = true
  try {
    const msg = await deleteTodo(id)
    toast.success(typeof msg === 'string' && msg ? msg : '删除成功')
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '删除失败')
  } finally {
    operating.value = false
  }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  if (!window.confirm(`确定删除已选中的 ${selectedIds.value.length} 条任务吗？`)) return

  operating.value = true
  try {
    const msg = await batchDelete([...selectedIds.value])
    toast.success(typeof msg === 'string' && msg ? msg : '批量删除成功')
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '批量删除失败')
  } finally {
    operating.value = false
  }
}

async function handleClearAll() {
  if (!window.confirm('确定清空你的全部任务吗？此操作无法撤销。')) return

  operating.value = true
  try {
    const msg = await clearTodos()
    toast.success(typeof msg === 'string' && msg ? msg : '已清空所有任务')
    pageNum.value = 1
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '清空失败')
  } finally {
    operating.value = false
  }
}

async function handleBatchSubmit({ mode, contents }) {
  batchSubmitting.value = true
  try {
    const msg = mode === 'replace' ? await replaceAll(contents) : await batchCreate(contents)
    toast.success(typeof msg === 'string' && msg ? msg : '导入成功')
    showBatchDialog.value = false
    pageNum.value = 1
    await loadTodos()
  } catch (err) {
    toast.error(err.message || '导入失败')
  } finally {
    batchSubmitting.value = false
  }
}

onMounted(() => {
  loadTodos()
})
</script>

<template>
  <section class="card board-card">
    <!-- 新增任务栏 -->
    <form class="add-bar" @submit.prevent="handleAdd">
      <input
        v-model="newContent"
        type="text"
        class="input"
        maxlength="255"
        placeholder="输入新的待办任务（最多 255 字），按 Enter 添加…"
        :disabled="operating"
      />
      <button type="submit" class="btn btn-primary" :disabled="operating">
        添加
      </button>
    </form>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="search-group">
        <input
          v-model="keyword"
          type="text"
          class="input input-sm"
          placeholder="搜索关键词…"
          @keyup.enter="handleSearch"
        />
        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="handleSearch">
          搜索
        </button>
      </div>

      <div class="select-group">
        <select v-model="statusFilter" class="select select-sm" @change="handleFilterChange">
          <option value="">全部状态</option>
          <option value="false">进行中</option>
          <option value="true">已完成</option>
        </select>

        <select v-model.number="pageSize" class="select select-sm" @change="handleFilterChange">
          <option :value="5">每页 5 条</option>
          <option :value="10">每页 10 条</option>
          <option :value="20">每页 20 条</option>
          <option :value="50">每页 50 条</option>
        </select>

        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="handleResetFilters">
          重置
        </button>
      </div>
    </div>

    <!-- 工具栏 -->
    <div class="toolbar">
      <label class="select-all">
        <input
          type="checkbox"
          class="todo-checkbox"
          :checked="allChecked"
          :disabled="todos.length === 0 || operating"
          @change="toggleSelectAll"
        />
        <span>全选本页</span>
      </label>

      <div class="toolbar-actions">
        <button
          type="button"
          class="btn btn-ghost btn-sm btn-danger-text"
          :disabled="selectedIds.length === 0 || operating"
          @click="handleBatchDelete"
        >
          批量删除 ({{ selectedIds.length }})
        </button>
        <button
          type="button"
          class="btn btn-ghost btn-sm"
          :disabled="operating"
          @click="showBatchDialog = true"
        >
          批量导入
        </button>
        <button
          type="button"
          class="btn btn-danger btn-sm"
          :disabled="operating || total === 0"
          @click="handleClearAll"
        >
          清空全部
        </button>
      </div>
    </div>

    <!-- 任务列表 -->
    <div v-if="loading" class="state-box">加载中…</div>

    <div v-else-if="todos.length === 0" class="state-box">
      <p>暂无符合条件的待办任务</p>
      <p class="muted">可在上方新增一条，或点击「批量导入」快速创建</p>
    </div>

    <ul v-else class="todo-list">
      <TodoItem
        v-for="item in todos"
        :key="item.id"
        :todo="item"
        :selected="selectedIds.includes(item.id)"
        :busy="operating"
        @toggle-select="toggleSelect"
        @complete="handleComplete"
        @save="handleSave"
        @detail="handleDetail"
        @remove="handleRemove"
      />
    </ul>

    <!-- 分页 -->
    <div class="pagination">
      <button
        type="button"
        class="btn btn-ghost btn-sm"
        :disabled="pageNum <= 1 || loading"
        @click="changePage(pageNum - 1)"
      >
        上一页
      </button>
      <span class="page-info">
        第 {{ pageNum }} / {{ totalPages }} 页，共 {{ total }} 条
      </span>
      <button
        type="button"
        class="btn btn-ghost btn-sm"
        :disabled="pageNum >= totalPages || loading"
        @click="changePage(pageNum + 1)"
      >
        下一页
      </button>
    </div>

    <BatchDialog
      v-if="showBatchDialog"
      :submitting="batchSubmitting"
      @close="showBatchDialog = false"
      @submit="handleBatchSubmit"
    />

    <TodoDetailDialog
      v-if="detailTodo"
      :todo="detailTodo"
      @close="detailTodo = null"
    />
  </section>
</template>
