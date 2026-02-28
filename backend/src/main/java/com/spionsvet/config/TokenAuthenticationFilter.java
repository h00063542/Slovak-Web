package com.spionsvet.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.spionsvet.service.CustomUserDetailsService;

import java.io.IOException;
import java.util.Collections;

/**
 * 简单的Token认证过滤器
 * <p>
 * 验证请求头中的简单token（用于开发环境）
 * 生产环境应使用JWT
 */
@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TokenAuthenticationFilter.class);
    private static final String TOKEN_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    // 简单的token存储（生产环境应使用Redis或JWT）
    private static final java.util.Set<String> validTokens = Collections.synchronizedSet(new java.util.HashSet<>());
    // Token与用户信息的映射
    private static final java.util.Map<String, TokenInfo> tokenInfoMap = Collections.synchronizedMap(new java.util.HashMap<>());

    private final CustomUserDetailsService customUserDetailsService;

    public TokenAuthenticationFilter(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    /**
     * Token 信息
     */
    public static class TokenInfo {
        private final String username;
        private final String role;
        private final long createdAt;

        public TokenInfo(String username, String role) {
            this.username = username;
            this.role = role;
            this.createdAt = System.currentTimeMillis();
        }

        public String getUsername() {
            return username;
        }

        public String getRole() {
            return role;
        }

        public long getCreatedAt() {
            return createdAt;
        }
    }

    /**
     * 添加有效token
     */
    public static void addToken(String token, String username, String role) {
        validTokens.add(token);
        tokenInfoMap.put(token, new TokenInfo(username, role));
        log.debug("Token已添加: {}, 用户: {}, 角色: {}", token, username, role);
    }

    /**
     * 移除token
     */
    public static void removeToken(String token) {
        validTokens.remove(token);
        TokenInfo info = tokenInfoMap.remove(token);
        if (info != null) {
            log.debug("Token已移除: {}, 用户: {}", token, info.getUsername());
        }
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null && validTokens.contains(token)) {
            TokenInfo info = tokenInfoMap.get(token);
            if (info != null) {
                log.debug("Token验证成功: {}, 用户: {}", token, info.getUsername());

                try {
                    // 加载完整的 UserDetails 对象
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(info.getUsername());

                    // 创建认证对象，使用 UserDetails 作为 principal
                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                        );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 设置到SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (Exception e) {
                    log.warn("加载用户详情失败: {}, 移除无效token", info.getUsername(), e);
                    // 如果加载失败，移除无效的token
                    removeToken(token);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求中提取token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(TOKEN_HEADER);
        if (bearerToken != null && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
