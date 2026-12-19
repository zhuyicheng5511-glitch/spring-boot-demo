package com.example.practice.entity;

import java.time.LocalDateTime;

public class Todo {
        private Integer id;
        private String content;
        private Boolean completed = false;// true 代表已完成，false 代表未完成
        private Integer deleted;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
        private Integer userId;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Boolean getCompleted() {
            return completed;
        }

        public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // 💡 提示：在 IDEA 的空白处右键 -> 点击 Generate... -> 选择 Getter and Setter
    // 按住 Shift 全选这三个属性点 OK，就能一键生成所有 get/set 方法！
}