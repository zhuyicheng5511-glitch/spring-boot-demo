package com.example.practice.exception;

import com.example.practice.common.Result;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // 🏷️ 告诉 Spring：这是一个全局异常拦截器，返回结果会自动转成 JSON
public class GlobalExceptionHandler {

    // 1. 拦截 @Valid 参数校验失败（例如 @NotBlank 触发的报错）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationException(MethodArgumentNotValidException e) {
        // 取出我们在 Todo.java 的 @NotBlank(message = "...") 里写的提示文字
        String errorMessage = "参数校验失败";
        if (e.getBindingResult().getFieldError() != null) {
            errorMessage = e.getBindingResult().getFieldError().getDefaultMessage();
        }
        // 统一包装成我们自己的 Result 格式返回
        return Result.error(400, errorMessage);
    }

    // 2. 拦截请求体缺失或 JSON 格式错误（就是你之前 PUT /todos/1 没传 Body 时遇到的报错）
    // TODO: 请模仿上面第 1 个方法的格式，写出 @ExceptionHandler 注解和方法签名
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handleJsonParseException(HttpMessageNotReadableException e) {
        String errorMessage = "请求体不能为空或json格式错误！";
        return Result.error(400, errorMessage);
    }
    // 要求：捕获 HttpMessageNotReadableException，直接返回 Result.error(400, "请求体不能为空或 JSON 格式错误！")

    //3. 捕获所有未知异常
    @ExceptionHandler(Exception.class)
    public  Result<String> handleException(Exception e) {
        String errorMessage = "服务器内部错误，请稍后再试！";
        e.printStackTrace();
        return Result.error(500, errorMessage);
    }

    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
}