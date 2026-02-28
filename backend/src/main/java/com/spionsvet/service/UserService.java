package com.spionsvet.service;

import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import com.spionsvet.dto.auth.LoginRequest;
import com.spionsvet.dto.auth.LoginResponse;
import com.spionsvet.dto.auth.LoginResponse.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户服务类
 *
 * 处理用户相关的业务逻辑，包括登录、登出、用户查询等
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应
     * @throws RuntimeException 登录失败时抛出
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();

        log.info("用户尝试登录: {}, username length: {}, quoted: \"{}\"", username, username.length(), username);

        // 查找用户 - 使用简单查询方法
        Optional<User> userOpt = userRepository.findByUsername(username);
        log.info("Repository findByUsername returned: {}, isEmpty: {}", userOpt, userOpt.isEmpty());

        User user = userOpt
            .filter(u -> !"DELETED".equals(u.getStatus()))
            .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        log.info("Step 1: user = {}", user);
        log.info("Step 2: user.getUsername() = {}", user.getUsername());
        log.info("Step 3: user.isLocked() = {}", user.isLocked());

        // 检查账号是否被锁定
        if (user.isLocked()) {
            log.warn("账号已锁定: {}", username);
            throw new RuntimeException("账号已被锁定，请 15 分钟后再试");
        }

        // 直接验证密码
        log.info("输入密码: {}, 数据库密码: {}", request.getPassword(), user.getPassword());
        boolean matches = passwordEncoder.matches(request.getPassword(), user.getPassword());
        log.info("密码匹配结果: {}", matches);

        if (!matches) {
            log.warn("密码验证失败: {}", username);
            handleFailedLogin(user);
            throw new RuntimeException("PASSWORD_MISMATCH");
        }

        // 登录成功，重置失败次数
        user.resetFailedAttempts();
        user.updateLastLoginTime();
        userRepository.save(user);

        log.info("用户登录成功: {}", username);

        // 生成简单的 session token（实际生产环境应使用 JWT）
        String token = generateSessionToken(user);

        // 将token添加到认证过滤器（包含用户名和角色）
        com.spionsvet.config.TokenAuthenticationFilter.addToken(token, user.getUsername(), user.getRole());

        UserResponse userResponse = new UserResponse(user);
        return new LoginResponse(userResponse, token);
    }

    /**
     * 处理登录失败
     */
    private void handleFailedLogin(User user) {
        user.incrementFailedAttempts();

        // 失败次数达到阈值，锁定账号
        if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
            user.lock();
            log.warn("账号因多次登录失败被锁定: {}", user.getUsername());
        }

        userRepository.save(user);
    }

    /**
     * 用户登出
     */
    @Transactional
    public void logout(String username) {
        log.info("用户登出: {}", username);
        // Session 认证模式下，登出由 Spring Security 自动处理
        // JWT 模式下，需要将 token 加入黑名单（此处简化处理）
    }

    /**
     * 获取当前用户信息
     *
     * @param username 用户名
     * @return 用户信息
     */
    public User getCurrentUser(String username) {
        return userRepository.findByUsernameAndStatusNotDeleted(username)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 生成会话令牌
     * 注意：生产环境应使用 JWT，此处简化为 session token
     */
    private String generateSessionToken(User user) {
        // 简化处理：使用用户 ID 和时间戳生成临时 token
        // 实际生产环境应使用 JWT
        return "SESSION-" + user.getId() + "-" + System.currentTimeMillis();
    }
}
