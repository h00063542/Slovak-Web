package com.spionsvet.controller;

import com.spionsvet.dto.ApiResponse;
import com.spionsvet.dto.shoppingList.*;
import com.spionsvet.entity.User;
import com.spionsvet.repository.UserRepository;
import com.spionsvet.service.ShoppingListService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物清单控制器
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/shopping-lists")
public class ShoppingListController {

    private final ShoppingListService shoppingListService;
    private final UserRepository userRepository;

    public ShoppingListController(
            ShoppingListService shoppingListService,
            UserRepository userRepository) {
        this.shoppingListService = shoppingListService;
        this.userRepository = userRepository;
    }

    /**
     * 获取当前用户的所有购物清单
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ShoppingListResponse>>> getShoppingLists(
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        List<com.spionsvet.entity.ShoppingList> lists = shoppingListService.getUserShoppingLists(userId);
        List<ShoppingListResponse> responses = lists.stream()
                .map(ShoppingListResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    /**
     * 创建购物清单
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ShoppingListResponse>> createShoppingList(
            @Valid @RequestBody CreateShoppingListRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        com.spionsvet.entity.ShoppingList shoppingList = shoppingListService.createShoppingList(userId, request.getName());
        return ResponseEntity.ok(ApiResponse.success(ShoppingListResponse.fromEntity(shoppingList)));
    }

    /**
     * 获取购物清单详情（包含项目）
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShoppingListDetailResponse>> getShoppingListDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        ShoppingListService.ShoppingListDetail detail = shoppingListService.getShoppingListDetail(id, userId);
        ShoppingListDetailResponse response = ShoppingListDetailResponse.fromDetail(
                detail.shoppingList,
                detail.items
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * 添加项目到购物清单
     */
    @PostMapping("/{id}/items")
    public ResponseEntity<ApiResponse<ShoppingListItemResponse>> addItem(
            @PathVariable Long id,
            @Valid @RequestBody AddItemRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        ShoppingListService.AddItemRequest serviceRequest = new ShoppingListService.AddItemRequest(
                request.getProductId(),
                request.getSelectedAttributes(),
                request.getQuantity(),
                request.getNotes()
        );
        com.spionsvet.entity.ShoppingListItem item = shoppingListService.addItem(id, userId, serviceRequest);
        return ResponseEntity.ok(ApiResponse.success(ShoppingListItemResponse.fromEntity(item)));
    }

    /**
     * 更新购物清单项目
     */
    @PutMapping("/{listId}/items/{itemId}")
    public ResponseEntity<ApiResponse<ShoppingListItemResponse>> updateItem(
            @PathVariable Long listId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateItemRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        ShoppingListService.UpdateItemRequest serviceRequest = new ShoppingListService.UpdateItemRequest(
                request.getSelectedAttributes(),
                request.getQuantity(),
                request.getNotes()
        );
        com.spionsvet.entity.ShoppingListItem item = shoppingListService.updateItem(listId, itemId, userId, serviceRequest);
        return ResponseEntity.ok(ApiResponse.success(ShoppingListItemResponse.fromEntity(item)));
    }

    /**
     * 删除购物清单项目
     */
    @DeleteMapping("/{listId}/items/{itemId}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable Long listId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        shoppingListService.deleteItem(listId, itemId, userId);
        return ResponseEntity.ok(ApiResponse.success("项目已删除"));
    }

    /**
     * 删除购物清单
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteShoppingList(
            @PathVariable Long id,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        shoppingListService.deleteShoppingList(id, userId);
        return ResponseEntity.ok(ApiResponse.success("购物清单已删除"));
    }

    /**
     * 批量导入项目到购物清单
     */
    @PostMapping("/{id}/import")
    public ResponseEntity<ApiResponse<ImportResultResponse>> importItems(
            @PathVariable Long id,
            @Valid @RequestBody ImportItemsRequest request,
            @AuthenticationPrincipal(errorOnInvalidType = true) UserDetails userDetails) {
        Long userId = getUserIdFromUserDetails(userDetails);
        List<ShoppingListService.ImportItemRequest> serviceItems = request.getItems().stream()
                .map(item -> new ShoppingListService.ImportItemRequest(
                        item.getProductUrl(),
                        item.getQuantity(),
                        item.getNotes()
                ))
                .toList();
        ShoppingListService.ImportResult result = shoppingListService.importItems(id, userId, serviceItems);
        return ResponseEntity.ok(ApiResponse.success(new ImportResultResponse(
                result.successCount(),
                result.failCount(),
                result.failMessages()
        )));
    }

    /**
     * 从 UserDetails 获取用户 ID
     */
    private Long getUserIdFromUserDetails(UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("用户未登录，请先登录");
        }
        String username = userDetails.getUsername();
        User user = userRepository.findByUsernameAndStatusNotDeleted(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }
}
