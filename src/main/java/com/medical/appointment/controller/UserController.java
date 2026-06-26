package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.LoginRequest;
import com.medical.appointment.dto.LoginResponse;
import com.medical.appointment.dto.RegisterRequest;
import com.medical.appointment.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户注册、登录接口")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = userService.register(request);
        return Result.success("注册成功", response);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.success("登录成功", response);
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<?> getUserInfo(@RequestAttribute Long userId,
                                 @RequestAttribute String username,
                                 @RequestAttribute String role) {
        return Result.success(java.util.Map.of(
                "userId", userId,
                "username", username,
                "role", role
        ));
    }
}
