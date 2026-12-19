package com.example.practice.mapper;

import com.example.practice.entity.Todo;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface TodoMapper {

    // 1. 查全部
    @Select("SELECT * FROM todo WHERE deleted = 0")
    List<Todo> findAll();

    // 2. 根据 id 查单条（#{id} 会自动取方法参数 id 的值填入 SQL）
    @Select("SELECT * FROM todo WHERE id = #{id} AND user_id = #{userId} AND deleted = 0")
    Todo findById(@Param("id") Integer id, @Param("userId") Integer userId);

    // 3. 新增任务（数据库主键设置了 AUTO_INCREMENT，所以不需要插入 id）
    // @Options 注解的作用：数据插入后，让 MyBatis 把数据库自动生成的自增 id 回填到 todo 对象的 id 属性里
    @Insert("INSERT INTO todo (content, completed, user_id) VALUES (#{content}, #{completed}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Todo todo);

    // 4. 修改任务（根据 id 更新 content 和 completed）
    @Update("UPDATE todo SET content = #{content}, completed = #{completed} WHERE id = #{id} AND user_id = #{userId} AND deleted = 0")
    void update(Todo todo);

    // 5. 根据 id 删除单条任务
    int deleteById(@Param("id")Integer id, @Param("userId") Integer userId);

    // 6. 清空当前用户的所有任务
    @Update("UPDATE todo SET deleted = 1 WHERE user_id = #{userId} AND deleted = 0")
    void deleteAll(@Param("userId") Integer userId);

    // 7.复合条件查询
    List<Todo> findByCondition(@Param("keyword")String keyword,@Param("completed") Boolean completed,@Param("offset") int offset,@Param("pageSize") int pagesize,@Param("userId")Integer userId);

    // 8.批量删除任务
    int deleteByIds(@Param("ids") List<Integer> ids,@Param("userId") Integer userId);

    // 9.新增统计总数方法
    long countByCondition(@Param("keyword")String keyword,@Param("completed")Boolean completed,@Param("userId")Integer userId);
}