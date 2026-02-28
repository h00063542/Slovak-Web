package com.spionsvet.dto.shoppingList;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 创建购物清单请求 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class CreateShoppingListRequest {

    @NotBlank(message = "清单名称不能为空")
    @Size(max = 200, message = "清单名称不能超过 200 个字符")
    private String name;

    public CreateShoppingListRequest() {
    }

    public CreateShoppingListRequest(String name) {
        this.name = name;
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
