package com.spionsvet.controller;

import com.spionsvet.dto.ApiResponse;
import com.spionsvet.dto.auth.LoginRequest;
import com.spionsvet.dto.auth.LoginResponse;
import com.spionsvet.dto.auth.LoginResponse.UserResponse;
import com.spionsvet.entity.User;
import com.spionsvet.service.AuthService;
import com.spionsvet.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * 认证控制器
 *
 * 处理用户认证相关的 API 端点
 * - POST /api/auth/login - 用户登录
 * - POST /api/auth/logout - 用户登出
 * - GET /api/auth/me - 获取当前用户信息
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    /**
     * 用户登录
     * POST /api/auth/login
     *
     * @param request 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("登录请求: {}", request.getUsername());

        try {
            LoginResponse response = userService.login(request);
            return ResponseEntity.ok(ApiResponse.success("登录成功", response));
        } catch (RuntimeException e) {
            log.error("登录失败: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.unauthorized(e.getMessage()));
        }
    }

    /**
     * 用户登出
     * POST /api/auth/logout
     *
     * @param principal 当前认证用户
     * @return 登出响应
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Principal principal) {
        if (principal != null) {
            log.info("登出请求: {}", principal.getName());
            userService.logout(principal.getName());
        }
        return ResponseEntity.ok(ApiResponse.success("登出成功"));
    }

    /**
     * 获取当前用户信息
     * GET /api/auth/me
     *
     * @param principal 当前认证用户
     * @return 用户信息响应
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Principal principal) {
        if (principal == null) {
            return ResponseEntity.ok(ApiResponse.unauthorized("未认证"));
        }

        try {
            User user = userService.getCurrentUser(principal.getName());
            UserResponse userResponse = new UserResponse(user);
            return ResponseEntity.ok(ApiResponse.success("获取成功", userResponse));
        } catch (RuntimeException e) {
            log.error("获取用户信息失败: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
}
