package com.spionsvet.dto.shoppingList;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 批量导入项目请求
 */
public class ImportItemsRequest {

    @NotEmpty(message = "导入项目列表不能为空")
    @Valid
    private List<ImportItem> items;

    public List<ImportItem> getItems() {
        return items;
    }

    public void setItems(List<ImportItem> items) {
        this.items = items;
    }

    /**
     * 单个导入项目
     */
    public static class ImportItem {
        private String productUrl;
        private Integer quantity = 1;
        private String notes;

        public String getProductUrl() {
            return productUrl;
        }

        public void setProductUrl(String productUrl) {
            this.productUrl = productUrl;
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
}
