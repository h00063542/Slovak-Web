package com.spionsvet.dto.auth;

import com.spionsvet.entity.User;

/**
 * 登录响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class LoginResponse {

    private UserResponse user;
    private String token;

    public LoginResponse() {
    }

    public LoginResponse(UserResponse user, String token) {
        this.user = user;
        this.token = token;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    /**
     * 用户响应 DTO（简化版，用于登录响应）
     */
    public static class UserResponse {
        private Long id;
        private String username;
        private String role;
        private String lastLoginTime;

        public UserResponse() {
        }

        public UserResponse(User user) {
            this.id = user.getId();
            this.username = user.getUsername();
            this.role = user.getRole();
            this.lastLoginTime = user.getLastLoginTime() != null
                ? user.getLastLoginTime().toString()
                : null;
        }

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

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getLastLoginTime() {
            return lastLoginTime;
        }

        public void setLastLoginTime(String lastLoginTime) {
            this.lastLoginTime = lastLoginTime;
        }
    }
}
