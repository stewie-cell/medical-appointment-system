package com.medical.appointment.service;

import com.medical.appointment.dto.LoginRequest;
import com.medical.appointment.dto.LoginResponse;
import com.medical.appointment.dto.RegisterRequest;
import com.medical.appointment.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    LoginResponse register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 根据ID获取用户
     */
    User getUserById(Long id);

    /**
     * 更新用户信息
     */
    void updateUser(User user);
}
