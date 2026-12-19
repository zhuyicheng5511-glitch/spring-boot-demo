package com.example.practice.vo;

import com.example.practice.entity.Todo;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "待办任务返回对象")
public class TodoVO {
    @Schema(description = "任务 ID", example = "1")
    private Integer id;
    @Schema(description = "任务内容", example = "接入 SpringDoc 接口文档")
    private String content;
    @Schema(description = "是否已完成", example = "false")
    private Boolean completed;
    @Schema(description = "完成状态文案", example = "进行中")
    private String statusText;
    @Schema(description = "创建时间", example = "2026-12-09 21:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "最后更新时间", example = "2026-12-09 21:05:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public static TodoVO fromEntity(Todo todo) {
        TodoVO vo = new TodoVO();
        vo.setStatusText(todo.getCompleted() ? "已完成" : "进行中");
        vo.setId(todo.getId());
        vo.setContent(todo.getContent());
        vo.setCompleted(todo.getCompleted());
        vo.setCreateTime(todo.getCreateTime());
        vo.setUpdateTime(todo.getUpdateTime());
        return vo;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
