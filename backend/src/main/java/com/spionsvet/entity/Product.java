package com.spionsvet.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 产品实体类
 *
 * 表示从 SpionSvet.sk 爬取的产品信息
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 产品名称（斯洛伐克语）
     */
    @Column(name = "name_sk", nullable = false, length = 500)
    private String nameSk;

    /**
     * 产品名称（中文翻译）
     */
    @Column(name = "name_cn", length = 500)
    private String nameCn;

    /**
     * 价格（欧元）
     */
    @Column(nullable = false)
    private Double price;

    /**
     * 分类路径（JSON 格式：[{"sk": "...", "cn": "..."}]）
     */
    @Column(name = "category_path", columnDefinition = "JSON")
    private String categoryPath;

    /**
     * 产品属性（JSON 格式：{"颜色": ["黑色", "白色"], "版本": ["标准版", "增强版"]}）
     */
    @Column(name = "attributes", columnDefinition = "JSON")
    private String attributes;

    /**
     * 产品 URL
     */
    @Column(name = "product_url", length = 1000)
    private String productUrl;

    /**
     * 产品图片 URL
     */
    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    /**
     * 库存状态
     */
    @Column(name = "stock_status", length = 50)
    private String stockStatus;

    /**
     * 制造商（Výrobca）
     */
    @Column(name = "manufacturer", length = 255)
    private String manufacturer;

    /**
     * 产品代码（Kód）
     */
    @Column(name = "product_code", length = 255)
    private String productCode;

    /**
     * 可用性（ostupnosť）
     */
    @Column(name = "availability", length = 255)
    private String availability;

    /**
     * 最后更新时间（源网站）
     */
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 创建前回调
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * 更新前回调
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // =============================================================================
    // 业务方法
    // =============================================================================

    /**
     * 获取显示名称（双语格式）
     */
    public String getDisplayName() {
        if (nameCn != null && !nameCn.isEmpty()) {
            return nameSk + " (" + nameCn + ")";
        }
        return nameSk;
    }

    /**
     * 检查是否有库存
     */
    public boolean inStock() {
        return "in_stock".equals(stockStatus);
    }

    /**
     * 检查是否已停产
     */
    public boolean isDiscontinued() {
        return "discontinued".equals(stockStatus);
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

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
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

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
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
     * 检查今天是否已爬取过（基于 updatedAt 判断）
     */
    public boolean isScrapedToday() {
        return updatedAt != null && updatedAt.toLocalDate().equals(java.time.LocalDate.now());
    }
}
