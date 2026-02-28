package com.spionsvet.dto.product;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.entity.Product;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 产品响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class ProductResponse {

    private Long id;
    private String nameSk;
    private String nameCn;
    private String displayName;
    private Double price;
    private String categoryPath;
    private List<CategoryItem> categories;
    private String attributes;
    private Map<String, List<String>> attributeMap;
    private String productUrl;
    private String imageUrl;
    private String stockStatus;
    private LocalDateTime lastUpdated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductResponse() {
    }

    /**
     * 从实体创建响应 DTO
     */
    public static ProductResponse fromEntity(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setNameSk(product.getNameSk());
        response.setNameCn(product.getNameCn());
        response.setDisplayName(product.getDisplayName());
        response.setPrice(product.getPrice());
        response.setCategoryPath(product.getCategoryPath());
        response.setAttributes(product.getAttributes());
        response.setProductUrl(product.getProductUrl());
        response.setImageUrl(product.getImageUrl());
        response.setStockStatus(product.getStockStatus());
        response.setLastUpdated(product.getLastUpdated());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        // 解析分类路径
        if (product.getCategoryPath() != null) {
            response.setCategories(parseCategoryPath(product.getCategoryPath()));
        }

        // 解析属性
        if (product.getAttributes() != null) {
            response.setAttributeMap(parseAttributes(product.getAttributes()));
        }

        return response;
    }

    private static List<CategoryItem> parseCategoryPath(String categoryPathJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, String>> path = mapper.readValue(
                    categoryPathJson,
                    new TypeReference<List<Map<String, String>>>() {}
            );
            return path.stream()
                    .map(map -> new CategoryItem(map.get("sk"), map.get("cn")))
                    .toList();
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private static Map<String, List<String>> parseAttributes(String attributesJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(attributesJson, new TypeReference<Map<String, List<String>>>() {});
        } catch (JsonProcessingException e) {
            return null;
        }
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

    public String getNameSk() {
        return nameSk;
    }

    public void setNameSk(String nameSk) {
        this.nameSk = nameSk;
    }

    public String getNameCn() {
        return nameCn;
    }

    public void setNameCn(String nameCn) {
        this.nameCn = nameCn;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getCategoryPath() {
        return categoryPath;
    }

    public void setCategoryPath(String categoryPath) {
        this.categoryPath = categoryPath;
    }

    public List<CategoryItem> getCategories() {
        return categories;
    }

    public void setCategories(List<CategoryItem> categories) {
        this.categories = categories;
    }

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }

    public Map<String, List<String>> getAttributeMap() {
        return attributeMap;
    }

    public void setAttributeMap(Map<String, List<String>> attributeMap) {
        this.attributeMap = attributeMap;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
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

    /**
     * 分类项
     */
    public static class CategoryItem {
        private final String sk;
        private final String cn;

        public CategoryItem(String sk, String cn) {
            this.sk = sk;
            this.cn = cn;
        }

        public String getSk() {
            return sk;
        }

        public String getCn() {
            return cn;
        }
    }
}
