package com.spionsvet.repository;

import com.spionsvet.entity.ShoppingListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 购物清单项目数据访问接口
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Repository
public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {

    /**
     * 根据购物清单 ID 查找所有项目
     */
    List<ShoppingListItem> findByShoppingListIdOrderByCreatedAtAsc(Long shoppingListId);

    /**
     * 根据购物清单 ID 和项目 ID 查找
     */
    Optional<ShoppingListItem> findByIdAndShoppingListId(Long id, Long shoppingListId);

    /**
     * 统计购物清单的项目数量
     */
    long countByShoppingListId(Long shoppingListId);

    /**
     * 检查项目是否属于指定清单
     */
    boolean existsByIdAndShoppingListId(Long id, Long shoppingListId);

    /**
     * 根据购物清单 ID 删除所有项目
     */
    void deleteByShoppingListId(Long shoppingListId);

    /**
     * 检查购物清单中是否已存在该产品
     */
    boolean existsByShoppingListIdAndProductId(Long shoppingListId, Long productId);

    /**
     * 根据购物清单 ID 和产品 ID 查找项目
     */
    Optional<ShoppingListItem> findByShoppingListIdAndProductId(Long shoppingListId, Long productId);
}
