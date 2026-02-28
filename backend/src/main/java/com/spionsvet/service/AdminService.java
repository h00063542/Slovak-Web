package com.spionsvet.service;

import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 管理员服务
 * <p>
 * 处理用户管理、提交记录管理等管理员功能
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 获取所有用户（分页）
     */
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * 根据 ID 获取用户
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 创建用户
     */
    @Transactional
    public User createUser(String username, String password, String role) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(User.Status.ACTIVE);
        user.setFailedLoginAttempts(0);

        User saved = userRepository.save(user);
        logger.info("创建用户成功: username={}, role={}", username, role);
        return saved;
    }

    /**
     * 更新用户
     */
    @Transactional
    public User updateUser(Long id, String password, String role, String status) {
        User user = getUserById(id);

        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }

        if (role != null && !role.isEmpty()) {
            user.setRole(role);
        }

        if (status != null && !status.isEmpty()) {
            user.setStatus(status);
        }

        User saved = userRepository.save(user);
        logger.info("更新用户成功: userId={}", id);
        return saved;
    }

    /**
     * 删除用户（软删除）
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);

        // 不允许删除自己
        // if (user.getId().equals(getCurrentAdminId())) {
        //     throw new RuntimeException("不能删除自己的账号");
        // }

        user.setStatus(User.Status.DELETED);
        userRepository.save(user);

        logger.info("删除用户成功: userId={}", id);
    }

    /**
     * 重置用户密码
     */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User user = getUserById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        logger.info("重置用户密码成功: userId={}", id);
    }

    /**
     * 锁定/解锁用户
     */
    @Transactional
    public void toggleUserLock(Long id, boolean locked) {
        User user = getUserById(id);

        if (locked) {
            user.setStatus(User.Status.LOCKED);
            user.setLockUntil(LocalDateTime.now().plusYears(100));
        } else {
            user.setStatus(User.Status.ACTIVE);
            user.setLockUntil(null);
            user.setFailedLoginAttempts(0);
        }

        userRepository.save(user);
        logger.info("{}用户成功: userId={}", locked ? "锁定" : "解锁", id);
    }

    /**
     * 搜索用户
     */
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isEmpty()) {
            return userRepository.findAll(pageable);
        }

        return userRepository.findByUsernameContainingIgnoreCase(keyword, pageable);
    }
}
