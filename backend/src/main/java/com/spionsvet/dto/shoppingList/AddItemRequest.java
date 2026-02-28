package com.spionsvet.dto.shoppingList;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 添加项目请求 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class AddItemRequest {

    @NotNull(message = "产品 ID 不能为空")
    private Long productId;

    private Map<String, String> selectedAttributes;

    @Min(value = 1, message = "数量必须大于 0")
    private Integer quantity = 1;

    private String notes;

    public AddItemRequest() {
    }

    public AddItemRequest(Long productId, Map<String, String> selectedAttributes, Integer quantity, String notes) {
        this.productId = productId;
        this.selectedAttributes = selectedAttributes;
        this.quantity = quantity != null ? quantity : 1;
        this.notes = notes;
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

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
}
