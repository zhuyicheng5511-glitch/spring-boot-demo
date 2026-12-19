package com.example.practice.service;

import com.example.practice.dto.AuthDTO;
import com.example.practice.entity.User;
import com.example.practice.exception.BusinessException;
import com.example.practice.mapper.UserMapper;
import com.example.practice.util.JwtUtil;
import com.example.practice.vo.LoginVO;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public String register(AuthDTO dto) {
        // 1. 卫语句：检查用户名是否已被占用
        if (userMapper.findByUsername(dto.getUsername()) != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 2. 使用 BCrypt 加密密码（默认工作因子 10，自动生成随机盐）
        String hashedPassword = BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt(10));

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(hashedPassword);
        userMapper.insert(user);
        return "注册成功";
    }

    public LoginVO login(AuthDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());

        // 安全细节：用户不存在和密码错误统一返回相同提示，防止黑客枚举已注册的用户名
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId());
        return new LoginVO(token, user.getUsername());
    }
}