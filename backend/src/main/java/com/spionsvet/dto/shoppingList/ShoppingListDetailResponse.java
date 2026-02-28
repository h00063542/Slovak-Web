package com.spionsvet.dto.shoppingList;

import com.spionsvet.entity.ShoppingList;
import com.spionsvet.entity.ShoppingListItem;

import java.util.List;

/**
 * 购物清单详情响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class ShoppingListDetailResponse {

    private ShoppingListResponse shoppingList;
    private List<ShoppingListItemResponse> items;

    public ShoppingListDetailResponse() {
    }

    /**
     * 从服务层详情创建响应 DTO
     */
    public static ShoppingListDetailResponse fromDetail(
            ShoppingList shoppingList,
            List<ShoppingListItem> items) {
        ShoppingListDetailResponse response = new ShoppingListDetailResponse();
        response.setShoppingList(ShoppingListResponse.fromEntity(shoppingList));
        response.setItems(items.stream()
                .map(ShoppingListItemResponse::fromEntity)
                .toList());
        return response;
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

    public ShoppingListResponse getShoppingList() {
        return shoppingList;
    }

    public void setShoppingList(ShoppingListResponse shoppingList) {
        this.shoppingList = shoppingList;
    }

    public List<ShoppingListItemResponse> getItems() {
        return items;
    }

    public void setItems(List<ShoppingListItemResponse> items) {
        this.items = items;
    }
}
