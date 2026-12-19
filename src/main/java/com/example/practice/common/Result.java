package com.example.practice.common;

public class Result<T> {
    private Integer code;    // 状态码
    private String message;  // 提示信息
    private T data;          // 具体数据（类型由 T 决定）

    // 1. 无参构造方法
    public Result() {}

    // 2. 全参构造方法（方便一次性把三个属性塞进盒子里）
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    // ✅ 快捷生成“成功”快递盒（自动填好 200 和 "操作成功"）
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // ❌ 快捷生成“失败”快递盒（状态码比如用 400 或 404，数据固定为 null）
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    // 💡 别忘了：在下方用 IDEA 快捷键（右键 -> Generate -> Getter and Setter）
    // 为 code、message、data 这三个属性生成 Getter 和 Setter 方法！
}