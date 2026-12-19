package com.example.practice.service;

import com.example.practice.common.PageResult;
import com.example.practice.entity.Todo;
import com.example.practice.exception.BusinessException;
import com.example.practice.mapper.TodoMapper;
import com.example.practice.util.UserContext;
import com.example.practice.vo.TodoVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TodoMapper todoMapper;

    @InjectMocks
    private TodoService todoService;

    @BeforeEach
    void setUp() {
        UserContext.setUserId(1);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    // 1. 分页正常查询：验证 offset 换算与 PageResult 组装
    @Test
    void getAllTodos_shouldReturnPagedResult() {
        Integer userId = UserContext.getUserId();
        // Arrange（准备假数据与打桩）
        Todo todo = new Todo();
        todo.setId(1);
        todo.setContent("学习 Mockito");
        todo.setCompleted(false);
        todo.setUserId(userId);

        when(todoMapper.countByCondition("Mockito", false,userId)).thenReturn(5L);
        // 第 2 页、每页 2 条 -> 预期传给 Mapper 的 offset 必须是 (2 - 1) * 2 = 2
        when(todoMapper.findByCondition("Mockito", false, 2, 2,userId)).thenReturn(List.of(todo));

        // Act（执行真实 Service 方法）
        PageResult<TodoVO> result = todoService.getAllTodos("Mockito", false, 2, 2);

        // Assert（断言返回值）
        assertEquals(5L, result.getTotal());
        assertEquals(2, result.getPageNum());
        assertEquals(2, result.getPageSize());
        assertEquals(1, result.getList().size());
        assertEquals("学习 Mockito", result.getList().get(0).getContent());
    }

    // 2. 分页 total == 0 短路：证明不会触发第二次查库
    @Test
    void getAllTodos_shouldShortCircuitWhenTotalIsZero() {
        Integer userId = UserContext.getUserId();
        when(todoMapper.countByCondition("不存在", null,userId)).thenReturn(0L);

        PageResult<TodoVO> result = todoService.getAllTodos("不存在", null, 1, 10);

        assertEquals(0L, result.getTotal());
        assertTrue(result.getList().isEmpty());
        // 关键验证：findByCondition 一次都不该被调用
        verify(todoMapper, never()).findByCondition(any(), any(), anyInt(), anyInt(),eq(userId));
    }

    // 3. 分页参数越界：验证卫语句抛 400 且不查库
    @Test
    void getAllTodos_shouldThrow400WhenPageNumInvalid() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> todoService.getAllTodos(null, null, 0, 10)
        );

        assertEquals(400, ex.getCode());
        verifyNoInteractions(todoMapper);
    }

    // 4. 完成任务：任务不存在 -> 抛 404
    @Test
    void completeTodo_shouldThrow404WhenNotFound() {
        Integer userId = UserContext.getUserId();
        when(todoMapper.findById(999,userId)).thenReturn(null);

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> todoService.completeTodo(999)
        );

        assertEquals(404, ex.getCode());
        verify(todoMapper, never()).update(any());
    }

    // 5. 完成任务：重复完成 -> 抛 400
    @Test
    void completeTodo_shouldThrow400WhenAlreadyCompleted() {
        Integer userId = UserContext.getUserId();
        Todo todo = new Todo();
        todo.setId(1);
        todo.setCompleted(true);
        todo.setUserId(userId);
        when(todoMapper.findById(1,userId)).thenReturn(todo);

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> todoService.completeTodo(1)
        );

        assertEquals(400, ex.getCode());
        verify(todoMapper, never()).update(any());
    }

    // 6. 批量删除：空列表 -> 抛 400，绝不触达 Mapper 的 <foreach>
    @Test
    void batchDeleteTodos_shouldThrow400WhenIdsEmpty() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> todoService.batchDeleteTodos(Collections.emptyList())
        );

        assertEquals(400, ex.getCode());
        verifyNoInteractions(todoMapper);
    }

    @Test
    void completeTodos_shouldSucceed() {
        Integer userId = UserContext.getUserId();
        Todo todo = new Todo();
        todo.setId(1);
        todo.setCompleted(false);
        todo.setUserId(userId);
        when(todoMapper.findById(1,userId)).thenReturn(todo);

        String msg = todoService.completeTodo(1);

        assertEquals("任务已完成",msg);
        assertTrue(todo.getCompleted());
        verify(todoMapper, times(1)).update(todo);
    }

    @Test
    void batchDeleteTodos_shouldThrow404WhenDeleteCountIsZero() {
        // Arrange：传入非空列表绕过 400 卫语句，并模拟数据库影响行数为 0
        Integer userId = UserContext.getUserId();
        List<Integer> ids = List.of(998, 999);
        when(todoMapper.deleteByIds(ids,userId)).thenReturn(0);

        // Act & Assert：验证抛出 404 业务异常
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> todoService.batchDeleteTodos(ids)
        );

        assertEquals(404, ex.getCode());
        // 验证 Mapper 确实被调用了 1 次
        verify(todoMapper, times(1)).deleteByIds(ids,userId);
    }
}