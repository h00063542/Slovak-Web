package com.spionsvet.repository;

import com.spionsvet.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据用户名和未删除状态查找用户
     */
    @Query(value = "SELECT * FROM users WHERE username = ?1 AND status != 'DELETED'", nativeQuery = true)
    Optional<User> findByUsernameAndStatusNotDeleted(String username);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据用户名搜索用户（模糊查询）
     */
    Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);
}
