package com.spionsvet.config;

import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据初始化器
 * 在应用启动时自动创建默认管理员用户（如果不存在）
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            // 检查是否已有 admin 用户
            User admin = userRepository.findByUsername("admin").orElse(null);

            if (admin == null) {
                log.info("数据库中没有 admin 用户，创建默认管理员账号...");

                // 创建默认管理员
                admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(User.Role.ADMIN);
                admin.setStatus(User.Status.ACTIVE);

                userRepository.save(admin);

                log.info("默认管理员账号创建成功！");
            } else {
                // 检查密码是否有效（尝试验证）
                if (!passwordEncoder.matches("admin123", admin.getPassword())) {
                    log.info("admin 用户密码无效，重置为默认密码...");
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    userRepository.save(admin);
                    log.info("admin 密码已重置！");
                } else {
                    log.info("admin 用户已存在且密码有效，跳过初始化");
                }
            }

            log.info("管理员账号信息：");
            log.info("  用户名: admin");
            log.info("  密码: admin123");
            log.warn("  请在生产环境中修改默认密码！");

        } catch (Exception e) {
            log.error("数据初始化失败: {}", e.getMessage(), e);
        }
    }
}
