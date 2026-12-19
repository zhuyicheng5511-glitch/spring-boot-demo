package com.example.practice.service;

import com.example.practice.util.UserContext;
import com.example.practice.common.PageResult;
import com.example.practice.dto.TodoCreateDTO;
import com.example.practice.dto.TodoUpdateDTO;
import com.example.practice.entity.Todo;
import com.example.practice.exception.BusinessException;
import com.example.practice.mapper.TodoMapper;
import com.example.practice.vo.TodoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service // 🏷️ 告诉 Spring：这是负责核心业务的“主厨”
public class TodoService {

    // 1. 声明需要用到库管员
    private final TodoMapper todoMapper;

    // 2. 构造方法注入：Spring 会自动把 TodoMapper 实例传进来
    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    // 🔍 业务 1：查全部
    public PageResult<TodoVO> getAllTodos(String keyword, Boolean completed, int pageNum, int pageSize) {
       //卫语句校验
        if(pageNum < 1){
            throw new BusinessException(400,"页码不能小于1");
        }
        if(pageSize < 1||pageSize > 100){
            throw new BusinessException(400,"每页条数必须在1到100之间");
        }
        Integer userId = UserContext.getUserId();
        int offset = (pageNum-1)*pageSize;
        long total = todoMapper.countByCondition(keyword, completed, userId);
        if (total == 0) {
            return new PageResult<>(0, pageNum, pageSize, List.of());
        }
        List<Todo> todos = todoMapper.findByCondition(keyword,completed,offset,pageSize,userId);
        List<TodoVO> voList = todos.stream().map(TodoVO::fromEntity).toList();
        return new PageResult<>(total,pageNum,pageSize,voList);
    }

    // 🎯 业务 2：查单条（卫语句示例）
    public TodoVO getTodoById(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.findById(id, userId);
        if (todo == null) {
            throw new BusinessException(404, "任务 " + id + " 不存在！");
        }
        return TodoVO.fromEntity(todo);
    }

    public TodoVO createTodo(TodoCreateDTO dto) {
        Integer userId = UserContext.getUserId();
        Todo todo = new Todo();
        todo.setContent(dto.getContent());
        todo.setUserId(userId);
        todoMapper.insert(todo);
        return TodoVO.fromEntity(todo);
    }

    public String deleteTodo(Integer id) {
        Integer userId = UserContext.getUserId();
        if (todoMapper.deleteById(id,userId) == 0) {
            throw new BusinessException(404, "任务" + id + "不存在！");
        }
        return "已成功删除编号为 " + id + " 的任务！";
    }

    public String completeTodo(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.findById(id,userId);
        if(todo == null) {
            throw new BusinessException(404, "任务不存在");
        }

        if(Boolean.TRUE.equals(todo.getCompleted())) {
            throw new BusinessException(400, "该任务已完成，请勿重复操作！");
        }

        todo.setCompleted(true);
        todoMapper.update(todo);
        return "任务已完成";
    }

    public String updateTodo(Integer id, TodoUpdateDTO dto) {
        Integer userId = UserContext.getUserId();
        Todo existingTodo = todoMapper.findById(id, userId);
        if (existingTodo == null) {
            throw new BusinessException(404, "任务 " + id + " 不存在，无法修改！");
        }
        existingTodo.setContent(dto.getContent());
        todoMapper.update(existingTodo);
        return "已成功修改编号为 " + id + " 的任务！";
    }

    public String cleanAllTodos(){
        Integer userId = UserContext.getUserId();
        todoMapper.deleteAll(userId);
        return "所有任务已清空！";
    }

    @Transactional(rollbackFor = Exception.class)
    public String batchCreateTodos(List<TodoCreateDTO> dtos) {
        if (dtos == null||dtos.isEmpty()) {
            throw new BusinessException(400, "批量导入失败！");
        }
        Integer userId = UserContext.getUserId();
        for (TodoCreateDTO dto : dtos) {
            if(dto.getContent() == null||dto.getContent().isBlank()){
                throw new BusinessException(400, "批量导入失败：存在空的任务内容！");
            }
            Todo todo = new Todo();
            todo.setContent(dto.getContent());
            todo.setUserId(userId);
            todoMapper.insert(todo);
        }
        return "成功批量导入" + dtos.size() + "条任务！";
    }

    @Transactional(rollbackFor = Exception.class)
    public String replaceAllTodos(List<TodoCreateDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new BusinessException(400, "全量覆盖导入失败！");
        }
        Integer userId = UserContext.getUserId();
        todoMapper.deleteAll(userId);
        for (TodoCreateDTO dto : dtos) {
            if(dto.getContent() == null||dto.getContent().isBlank()){
                throw new BusinessException(400, "全量覆盖导入失败：存在空的任务！");
            }
            Todo todo = new Todo();
            todo.setContent(dto.getContent());
            todo.setUserId(userId);
            todoMapper.insert(todo);
        }
        return "成功全量覆盖导入" + dtos.size() + "条任务！";
    }

    public String batchDeleteTodos(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "请选择要删除的任务！");
        }
        Integer userId = UserContext.getUserId();
        int deleteCount = todoMapper.deleteByIds(ids, userId);
        if (deleteCount == 0) {
            throw new BusinessException(404, "未找到任何可删除的任务！");
        }
        return "成功删除" + deleteCount + "条任务！";
    }
}