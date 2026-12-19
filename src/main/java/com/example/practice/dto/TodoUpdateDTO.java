package com.example.practice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "修改待办任务请求参数")
public class TodoUpdateDTO {
    @Schema(description = "修改后的任务内容", example = "完成接口文档注释", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "任务内容不能为空！")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
