package com.medical.appointment.service.impl;

import com.medical.appointment.common.BusinessException;
import com.medical.appointment.dto.LoginRequest;
import com.medical.appointment.dto.LoginResponse;
import com.medical.appointment.dto.RegisterRequest;
import com.medical.appointment.entity.User;
import com.medical.appointment.mapper.UserMapper;
import com.medical.appointment.service.UserService;
import com.medical.appointment.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userMapper.countByUsername(request.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查角色是否合法
        String role = request.getRole();
        if (role == null || role.isEmpty()) {
            role = "patient";
        }
        if (!"patient".equals(role) && !"doctor".equals(role)) {
            throw new BusinessException("角色只能是 patient 或 doctor");
        }

        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setRole(role);
        user.setStatus(1);
        // 使用MD5加密密码（实际项目推荐BCrypt）
        user.setPassword(md5Encrypt(request.getPassword()));

        userMapper.insert(user);

        log.info("用户注册成功: username={}, role={}", user.getUsername(), user.getRole());

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .build();
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 验证密码
        if (!user.getPassword().equals(md5Encrypt(request.getPassword()))) {
            throw new BusinessException("用户名或密码错误");
        }

        log.info("用户登录成功: username={}, role={}", user.getUsername(), user.getRole());

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .role(user.getRole())
                .build();
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    /**
     * MD5加密（简单实现，生产环境建议用BCrypt）
     */
    private String md5Encrypt(String password) {
        return DigestUtils.md5DigestAsHex((password + "medical_salt").getBytes());
    }
}
