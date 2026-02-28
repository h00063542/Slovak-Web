package com.spionsvet.dto.shoppingList;

import jakarta.validation.constraints.Min;

import java.util.Map;

/**
 * 更新项目请求 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class UpdateItemRequest {

    private Map<String, String> selectedAttributes;

    @Min(value = 1, message = "数量必须大于 0")
    private Integer quantity;

    private String notes;

    public UpdateItemRequest() {
    }

    public UpdateItemRequest(Map<String, String> selectedAttributes, Integer quantity, String notes) {
        this.selectedAttributes = selectedAttributes;
        this.quantity = quantity;
        this.notes = notes;
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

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
