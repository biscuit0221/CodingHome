package com.codinghome.service.impl;

import com.codinghome.common.ResultCode;
import com.codinghome.dto.LoginRequest;
import com.codinghome.dto.RegisterRequest;
import com.codinghome.entity.User;
import com.codinghome.exception.BusinessException;
import com.codinghome.mapper.UserMapper;
import com.codinghome.service.AuthService;
import com.codinghome.vo.LoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginRequest request) {
        // 1. 根据用户名查用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "用户名或密码错误");
        }

        // 2. 校验密码（BCrypt 比对）
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "用户名或密码错误");
        }

        log.info("用户登录成功: id={}, username={}", user.getId(), user.getUsername());
        return new LoginVO(user.getId(), user.getUsername());
    }

    @Override
    @Transactional
    public LoginVO register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "用户名已存在");
        }

        // 2. BCrypt 加密密码
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 3. 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encodedPassword);
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        userMapper.insert(user);

        log.info("用户注册成功: id={}, username={}", user.getId(), user.getUsername());
        return new LoginVO(user.getId(), user.getUsername());
    }
}
