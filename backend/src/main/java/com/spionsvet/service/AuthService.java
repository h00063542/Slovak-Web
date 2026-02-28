package com.spionsvet.service;

import com.spionsvet.dto.auth.LoginRequest;
import com.spionsvet.dto.auth.LoginResponse;
import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务类
 *
 * 处理认证相关的业务逻辑，包括密码验证、用户认证等
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 验证用户凭据
     *
     * @param request 登录请求
     * @return 认证成功的用户
     * @throws RuntimeException 认证失败时抛出
     */
    public User authenticate(LoginRequest request) {
        log.debug("验证用户凭据: {}", request.getUsername());

        User user = userRepository.findByUsernameAndStatusNotDeleted(request.getUsername())
            .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查账号状态
        if (!user.isActive()) {
            throw new RuntimeException("账号状态异常：" + user.getStatus());
        }

        // 检查账号锁定
        if (user.isLocked()) {
            throw new RuntimeException("账号已被锁定，请稍后再试");
        }

        return user;
    }

    /**
     * 创建新用户（管理员功能）
     *
     * @param username 用户名
     * @param password 密码
     * @param role 角色
     * @return 创建的用户
     */
    public User createUser(String username, String password, String role) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus("ACTIVE");

        return userRepository.save(user);
    }
}
