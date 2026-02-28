package com.spionsvet.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * 表示系统中的用户，包含认证和授权信息
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Entity
@Table(name = "users")
public class User {

    /**
     * 用户状态枚举
     */
    public static class Status {
        public static final String ACTIVE = "ACTIVE";
        public static final String LOCKED = "LOCKED";
        public static final String DELETED = "DELETED";
    }

    /**
     * 用户角色枚举
     */
    public static class Role {
        public static final String ADMIN = "ADMIN";
        public static final String USER = "USER";
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名（唯一）
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * 密码（BCrypt 加密）
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * 用户角色
     */
    @Column(name = "role", nullable = false, length = 20)
    private String role;

    /**
     * 用户状态
     */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /**
     * 失败登录次数
     */
    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;

    /**
     * 锁定到期时间
     */
    @Column(name = "lock_until")
    private LocalDateTime lockUntil;

    /**
     * 最后登录时间
     */
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 创建前回调
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * 更新前回调
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // =============================================================================
    // 业务方法
    // =============================================================================

    /**
     * 检查账号是否被锁定
     */
    public boolean isLocked() {
        return lockUntil != null && lockUntil.isAfter(LocalDateTime.now());
    }

    /**
     * 检查账号是否活跃
     */
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    /**
     * 检查是否为管理员
     */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /**
     * 增加失败登录次数
     */
    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
    }

    /**
     * 重置失败登录次数
     */
    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
        this.lockUntil = null;
    }

    /**
     * 锁定账号（15分钟）
     */
    public void lock() {
        this.lockUntil = LocalDateTime.now().plusMinutes(15);
    }

    /**
     * 更新最后登录时间
     */
    public void updateLastLoginTime() {
        this.lastLoginTime = LocalDateTime.now();
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(Integer failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getLockUntil() {
        return lockUntil;
    }

    public void setLockUntil(LocalDateTime lockUntil) {
        this.lockUntil = lockUntil;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
