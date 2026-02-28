package com.spionsvet.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.entity.Product;
import com.spionsvet.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 产品服务
 * <p>
 * 提供产品查询、搜索、筛选等功能
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ScrapingService scrapingService;
    private final ObjectMapper objectMapper;

    public ProductService(
            ProductRepository productRepository,
            ScrapingService scrapingService,
            ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.scrapingService = scrapingService;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取产品列表（支持分页、搜索、筛选）
     *
     * @param keyword      搜索关键词
     * @param categoryPath 分类路径筛选
     * @param pageable     分页参数
     * @return 产品分页列表
     */
    public Page<Product> getProducts(String keyword, String categoryPath, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return productRepository.searchByName(keyword.trim(), pageable);
        }

        if (categoryPath != null && !categoryPath.trim().isEmpty()) {
            return productRepository.findByCategoryPath(categoryPath.trim(), pageable);
        }

        return productRepository.findAll(pageable);
    }

    /**
     * 根据 ID 获取产品详情
     *
     * @param id 产品 ID
     * @return 产品详情
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在: " + id));
    }

    /**
     * 根据产品 URL 获取产品
     *
     * @param productUrl 产品 URL
     * @return 产品详情，如果不存在返回 null
     */
    public Product getProductByUrl(String productUrl) {
        if (productUrl == null || productUrl.trim().isEmpty()) {
            return null;
        }
        // 尝试精确匹配
        return productRepository.findByProductUrl(productUrl.trim()).orElse(null);
    }

    /**
     * 获取所有不同的分类路径
     *
     * @return 分类路径列表
     */
    public List<CategoryInfo> getCategories() {
        List<String> categoryPaths = productRepository.findDistinctCategoryPaths();
        return categoryPaths.stream()
                .map(this::parseCategoryPath)
                .filter(info -> info != null && !info.path.isEmpty())
                .distinct()
                .toList();
    }

    /**
     * 解析分类路径 JSON
     */
    private CategoryInfo parseCategoryPath(String categoryPathJson) {
        if (categoryPathJson == null || categoryPathJson.isEmpty()) {
            return null;
        }

        try {
            List<Map<String, String>> path = objectMapper.readValue(
                    categoryPathJson,
                    new TypeReference<List<Map<String, String>>>() {}
            );

            // 获取最后一级分类名称
            String lastName = "";
            String lastCnName = "";
            if (!path.isEmpty()) {
                Map<String, String> lastCategory = path.get(path.size() - 1);
                lastName = lastCategory.getOrDefault("sk", "");
                lastCnName = lastCategory.getOrDefault("cn", "");
            }

            return new CategoryInfo(categoryPathJson, lastName, lastCnName, path);
        } catch (JsonProcessingException e) {
            logger.warn("解析分类路径失败: {}", categoryPathJson, e);
            return null;
        }
    }

    /**
     * 触发产品数据刷新（仅管理员）
     *
     * @param force 是否强制重新爬取（忽略每日限制）
     */
    @Transactional
    public void refreshProducts(boolean force) {
        logger.info("开始刷新产品数据（强制模式: {}）", force);
        scrapingService.scrapeAllProducts(force);
    }

    /**
     * 获取产品统计信息
     */
    public ProductStats getStats() {
        long totalProducts = productRepository.countAll();
        return new ProductStats(totalProducts);
    }

    /**
     * 分类信息
     */
    public static class CategoryInfo {
        public final String path;
        public final String nameSk;
        public final String nameCn;
        public final List<Map<String, String>> fullPath;

        public CategoryInfo(String path, String nameSk, String nameCn, List<Map<String, String>> fullPath) {
            this.path = path;
            this.nameSk = nameSk;
            this.nameCn = nameCn;
            this.fullPath = fullPath;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CategoryInfo that = (CategoryInfo) o;
            return path.equals(that.path);
        }

        @Override
        public int hashCode() {
            return path.hashCode();
        }
    }

    /**
     * 产品统计信息
     */
    public static class ProductStats {
        public final long totalProducts;

        public ProductStats(long totalProducts) {
            this.totalProducts = totalProducts;
        }
    }
}
