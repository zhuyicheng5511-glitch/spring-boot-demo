package com.example.practice.controller;
import com.example.practice.service.TodoService;
import com.example.practice.common.PageResult;
import com.example.practice.common.Result;
import com.example.practice.dto.TodoCreateDTO;
import com.example.practice.dto.TodoUpdateDTO;
import com.example.practice.vo.TodoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@Tag(name = "待办任务管理", description = "Todo 的增删改查、分页筛选与批量操作接口")
public class TodoController {

    // 🛎️ 服务员只对接主厨（TodoService），不再直接找库管员（TodoMapper）
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @Operation(summary = "条件分页查询任务", description = "支持按关键词模糊搜索、按完成状态筛选，按 ID 倒序分页返回")
    @GetMapping("/todos")
    public Result<PageResult<TodoVO>> getAllTodos(@RequestParam(required = false)@Parameter(description = "关键词", example = "任务")String keyword,
                                                  @RequestParam(required = false)@Parameter(description = "完成状态", example = "true")Boolean completed,
                                                  @RequestParam(defaultValue = "1")@Parameter(description = "页号", example = "1")int pageNum,
                                                  @RequestParam(defaultValue = "10")@Parameter(description = "页面大小", example = "10")int pageSize) {
        return Result.success(todoService.getAllTodos(keyword, completed, pageNum, pageSize));// 直接让主厨去处理并返回
    }

    @Operation(summary = "新增待办任务")
    @PostMapping("/todos")
    public Result<TodoVO> createTodo(@Valid @RequestBody TodoCreateDTO dto) {
        return Result.success(todoService.createTodo(dto)); // 把收到的 newTodo 交给 todoService
    }

    @Operation(summary = "修改待办任务内容")
    @PutMapping("/todos/{id}")
    public Result<String> updateTodo(@PathVariable@Parameter(description = "任务 ID", required = true, example = "1") Integer id,@Valid @RequestBody TodoUpdateDTO dto) {
        return Result.success(todoService.updateTodo(id, dto));
    }

    @Operation(summary = "根据 ID 查询任务详情")
    @GetMapping("/todos/{id}")
    public Result<TodoVO>getTodoById(@PathVariable@Parameter(description = "任务 ID", required = true, example = "1") Integer id) {
        return Result.success(todoService.getTodoById(id));
    }

    @Operation(summary = "删除单条任务")
    @DeleteMapping("/todos/{id}")
    public Result<String>deleteTodo(@PathVariable@Parameter(description = "任务 ID", required = true, example = "1") Integer id) {
        return Result.success(todoService.deleteTodo(id));
    }

    @Operation(summary = "标记任务为已完成")
    @PutMapping("/todos/{id}/complete")
    public Result<String>completeTodo(@PathVariable@Parameter(description = "任务 ID", required = true, example = "1") Integer id) {
        return Result.success(todoService.completeTodo(id));
    }

    @Operation(summary = "清空所有任务")
    @DeleteMapping("/todos")
    public Result<String>deleteAll(){
        return Result.success(todoService.cleanAllTodos());
    }

    @Operation(summary = "批量新增任务")
    @PostMapping("/todos/batch")
    public Result<String>batchCreateTodos(@RequestBody List<TodoCreateDTO> dtos) {return Result.success(todoService.batchCreateTodos(dtos));}

    @Operation(summary = "全量替换任务")
    @PutMapping("/todos/replace")
    public Result<String>replaceAllTodos(@RequestBody List<TodoCreateDTO> dtos){
        return Result.success(todoService.replaceAllTodos(dtos));
    }

    @Operation(summary = "批量删除任务")
    @DeleteMapping("/todos/batch")
    public Result<String>batchDeleteTodos(@RequestBody List<Integer> ids) {return Result.success(todoService.batchDeleteTodos(ids));}
}