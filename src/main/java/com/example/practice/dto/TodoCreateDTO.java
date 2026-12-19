package com.example.practice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "新增待办任务请求参数")
public class TodoCreateDTO {
    @Schema(description = "任务内容", example = "接入 SpringDoc 接口文档", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "任务内容不能为空！")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
