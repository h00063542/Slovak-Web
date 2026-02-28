package com.spionsvet.dto.shoppingList;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.entity.ShoppingList;
import com.spionsvet.entity.ShoppingListItem;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 购物清单响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class ShoppingListResponse {

    private Long id;
    private String name;
    private Long userId;
    private Integer itemCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ShoppingListResponse() {
    }

    /**
     * 从实体创建响应 DTO
     */
    public static ShoppingListResponse fromEntity(ShoppingList shoppingList) {
        ShoppingListResponse response = new ShoppingListResponse();
        response.setId(shoppingList.getId());
        response.setName(shoppingList.getName());
        response.setUserId(shoppingList.getUserId());
        response.setItemCount(shoppingList.getItemCount());
        response.setCreatedAt(shoppingList.getCreatedAt());
        response.setUpdatedAt(shoppingList.getUpdatedAt());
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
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
}
