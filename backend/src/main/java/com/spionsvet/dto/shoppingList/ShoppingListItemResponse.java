package com.spionsvet.dto.shoppingList;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.dto.product.ProductResponse;
import com.spionsvet.entity.ShoppingListItem;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 购物清单项目响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class ShoppingListItemResponse {

    private Long id;
    private Long shoppingListId;
    private Long productId;
    private Map<String, String> selectedAttributes;
    private Integer quantity;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ProductResponse product;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public ShoppingListItemResponse() {
    }

    /**
     * 从实体创建响应 DTO
     */
    public static ShoppingListItemResponse fromEntity(ShoppingListItem item) {
        ShoppingListItemResponse response = new ShoppingListItemResponse();
        response.setId(item.getId());
        response.setShoppingListId(item.getShoppingListId());
        response.setProductId(item.getProductId());
        response.setQuantity(item.getQuantity());
        response.setNotes(item.getNotes());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());

        // 解析属性
        if (item.getSelectedAttributes() != null) {
            try {
                response.setSelectedAttributes(objectMapper.readValue(
                        item.getSelectedAttributes(),
                        new TypeReference<Map<String, String>>() {}
                ));
            } catch (Exception e) {
                // 忽略解析错误
            }
        }

        // 设置产品信息
        if (item.getProduct() != null) {
            response.setProduct(ProductResponse.fromEntity(item.getProduct()));
        }

        return response;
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

    public Long getShoppingListId() {
        return shoppingListId;
    }

    public void setShoppingListId(Long shoppingListId) {
        this.shoppingListId = shoppingListId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Map<String, String> getSelectedAttributes() {
        return selectedAttributes;
    }

    public void setSelectedAttributes(Map<String, String> selectedAttributes) {
        this.selectedAttributes = selectedAttributes;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public ProductResponse getProduct() {
        return product;
    }

    public void setProduct(ProductResponse product) {
        this.product = product;
    }
}
