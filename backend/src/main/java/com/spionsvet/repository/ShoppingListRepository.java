package com.spionsvet.repository;

import com.spionsvet.entity.ShoppingList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 购物清单数据访问接口
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Repository
public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    /**
     * 根据用户 ID 查找所有购物清单
     */
    List<ShoppingList> findByUserIdOrderByUpdatedAtDesc(Long userId);

    /**
     * 根据用户 ID 和 ID 查找购物清单
     */
    Optional<ShoppingList> findByIdAndUserId(Long id, Long userId);

    /**
     * 检查用户是否拥有指定清单
     */
    boolean existsByIdAndUserId(Long id, Long userId);

    /**
     * 统计用户的购物清单数量
     */
    long countByUserId(Long userId);
}
