package com.spionsvet.repository;

import com.spionsvet.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产品数据访问接口
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 根据产品 ID 查找产品
     */
    Optional<Product> findById(Long id);

    /**
     * 根据产品 URL 查找产品（用于爬取去重）
     */
    Optional<Product> findByProductUrl(String productUrl);

    /**
     * 搜索产品（斯洛伐克语或中文名称包含关键词）
     */
    @Query("SELECT p FROM Product p WHERE " +
           "p.nameSk LIKE %:keyword% OR " +
           "p.nameCn LIKE %:keyword%")
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 按分类路径筛选产品
     */
    @Query("SELECT p FROM Product p WHERE p.categoryPath LIKE %:categoryPath%")
    Page<Product> findByCategoryPath(@Param("categoryPath") String categoryPath, Pageable pageable);

    /**
     * 获取所有不同的分类路径
     */
    @Query("SELECT DISTINCT p.categoryPath FROM Product p WHERE p.categoryPath IS NOT NULL")
    List<String> findDistinctCategoryPaths();

    /**
     * 检查产品 URL 是否存在
     */
    boolean existsByProductUrl(String productUrl);

    /**
     * 统计总产品数
     */
    @Query("SELECT COUNT(p) FROM Product p")
    long countAll();
}
