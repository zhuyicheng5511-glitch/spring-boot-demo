// 待办任务（Todo）接口封装，覆盖后端全部 10 个接口
import request from './request'

// GET /todos 条件分页查询（空 keyword 与空 completed 不传，避免无效筛选）
export function fetchTodos({ keyword = '', completed = '', pageNum = 1, pageSize = 10 } = {}) {
  const params = { pageNum, pageSize }
  const trimmedKeyword = keyword.trim()
  if (trimmedKeyword) {
    params.keyword = trimmedKeyword
  }
  if (completed !== '' && completed !== null && completed !== undefined) {
    params.completed = completed
  }
  return request.get('/todos', { params })
}

// GET /todos/{id} 查询单条任务详情
export function getTodo(id) {
  return request.get(`/todos/${id}`)
}

// POST /todos 新增任务
export function createTodo(content) {
  return request.post('/todos', { content })
}

// PUT /todos/{id} 修改任务内容
export function updateTodo(id, content) {
  return request.put(`/todos/${id}`, { content })
}

// PUT /todos/{id}/complete 标记任务为已完成
export function completeTodo(id) {
  return request.put(`/todos/${id}/complete`)
}

// DELETE /todos/{id} 删除单条任务
export function deleteTodo(id) {
  return request.delete(`/todos/${id}`)
}

// DELETE /todos 清空当前用户全部任务
export function clearTodos() {
  return request.delete('/todos')
}

// POST /todos/batch 批量新增任务
export function batchCreate(contents) {
  const payload = contents.map((content) => ({ content }))
  return request.post('/todos/batch', payload)
}

// PUT /todos/replace 全量替换任务（后端会先清空再导入）
export function replaceAll(contents) {
  const payload = contents.map((content) => ({ content }))
  return request.put('/todos/replace', payload)
}

// DELETE /todos/batch 批量删除任务（Axios 的 DELETE 请求体需放在 config.data 中）
export function batchDelete(ids) {
  return request.delete('/todos/batch', { data: ids })
}
