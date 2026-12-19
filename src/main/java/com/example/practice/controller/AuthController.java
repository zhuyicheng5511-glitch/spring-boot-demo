package com.example.practice.controller;

import com.example.practice.dto.AuthDTO;
import com.example.practice.vo.LoginVO;
import com.example.practice.common.Result;
import com.example.practice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户认证", description = "用户注册与 JWT 登录接口")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody AuthDTO dto) {
        return Result.success(userService.register(dto));
    }

    @Operation(summary = "用户登录", description = "验证用户名与密码，成功后返回 JWT Token")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody AuthDTO dto) {
        return Result.success(userService.login(dto));
    }
}
