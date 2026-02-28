package com.spionsvet.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.entity.Product;
import com.spionsvet.entity.ShoppingList;
import com.spionsvet.entity.ShoppingListItem;
import com.spionsvet.repository.ShoppingListRepository;
import com.spionsvet.repository.ShoppingListItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 购物清单服务
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class ShoppingListService {

    private static final Logger logger = LoggerFactory.getLogger(ShoppingListService.class);

    private final ShoppingListRepository shoppingListRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;
    private final ProductService productService;
    private final ObjectMapper objectMapper;

    public ShoppingListService(
            ShoppingListRepository shoppingListRepository,
            ShoppingListItemRepository shoppingListItemRepository,
            ProductService productService,
            ObjectMapper objectMapper) {
        this.shoppingListRepository = shoppingListRepository;
        this.shoppingListItemRepository = shoppingListItemRepository;
        this.productService = productService;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取用户的所有购物清单
     */
    public List<ShoppingList> getUserShoppingLists(Long userId) {
        return shoppingListRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    /**
     * 根据用户 ID 和清单 ID 获取清单详情（包含项目）
     */
    public ShoppingListDetail getShoppingListDetail(Long id, Long userId) {
        ShoppingList shoppingList = shoppingListRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        List<ShoppingListItem> items = shoppingListItemRepository.findByShoppingListIdOrderByCreatedAtAsc(id);

        // 加载产品信息
        items.forEach(item -> {
            try {
                Product product = productService.getProductById(item.getProductId());
                item.setProduct(product);
            } catch (Exception e) {
                logger.warn("加载产品信息失败: productId={}", item.getProductId(), e);
            }
        });

        return new ShoppingListDetail(shoppingList, items);
    }

    /**
     * 创建购物清单
     */
    @Transactional
    public ShoppingList createShoppingList(Long userId, String name) {
        ShoppingList shoppingList = new ShoppingList();
        shoppingList.setUserId(userId);
        shoppingList.setName(name);
        shoppingList.setItemCount(0);

        ShoppingList saved = shoppingListRepository.save(shoppingList);
        logger.info("创建购物清单: userId={}, name={}", userId, name);
        return saved;
    }

    /**
     * 添加项目到购物清单
     */
    @Transactional
    public ShoppingListItem addItem(Long shoppingListId, Long userId, AddItemRequest request) {
        // 验证清单所有权
        ShoppingList shoppingList = shoppingListRepository.findByIdAndUserId(shoppingListId, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        // 验证产品存在
        Product product = productService.getProductById(request.productId());

        // 创建项目
        ShoppingListItem item = new ShoppingListItem();
        item.setShoppingListId(shoppingListId);
        item.setProductId(request.productId());
        item.setQuantity(request.quantity());
        item.setNotes(request.notes());

        // 序列化属性
        if (request.selectedAttributes() != null && !request.selectedAttributes().isEmpty()) {
            try {
                String attributesJson = objectMapper.writeValueAsString(request.selectedAttributes());
                item.setSelectedAttributes(attributesJson);
            } catch (JsonProcessingException e) {
                logger.error("序列化属性失败", e);
            }
        }

        ShoppingListItem saved = shoppingListItemRepository.save(item);

        // 更新项目计数
        updateItemCount(shoppingListId);

        logger.info("添加项目到购物清单: shoppingListId={}, productId={}", shoppingListId, request.productId());
        return saved;
    }

    /**
     * 更新购物清单项目
     */
    @Transactional
    public ShoppingListItem updateItem(Long shoppingListId, Long itemId, Long userId, UpdateItemRequest request) {
        // 验证清单所有权
        shoppingListRepository.findByIdAndUserId(shoppingListId, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        // 查找项目
        ShoppingListItem item = shoppingListItemRepository.findByIdAndShoppingListId(itemId, shoppingListId)
                .orElseThrow(() -> new RuntimeException("项目不存在"));

        // 更新字段
        if (request.quantity() != null) {
            item.setQuantity(request.quantity());
        }
        if (request.notes() != null) {
            item.setNotes(request.notes());
        }
        if (request.selectedAttributes() != null) {
            try {
                String attributesJson = objectMapper.writeValueAsString(request.selectedAttributes());
                item.setSelectedAttributes(attributesJson);
            } catch (JsonProcessingException e) {
                logger.error("序列化属性失败", e);
            }
        }

        ShoppingListItem saved = shoppingListItemRepository.save(item);
        logger.info("更新购物清单项目: itemId={}", itemId);
        return saved;
    }

    /**
     * 删除购物清单项目
     */
    @Transactional
    public void deleteItem(Long shoppingListId, Long itemId, Long userId) {
        // 验证清单所有权
        shoppingListRepository.findByIdAndUserId(shoppingListId, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        // 验证项目属于该清单
        if (!shoppingListItemRepository.existsByIdAndShoppingListId(itemId, shoppingListId)) {
            throw new RuntimeException("项目不存在");
        }

        shoppingListItemRepository.deleteById(itemId);
        updateItemCount(shoppingListId);

        logger.info("删除购物清单项目: itemId={}", itemId);
    }

    /**
     * 删除购物清单
     */
    @Transactional
    public void deleteShoppingList(Long id, Long userId) {
        ShoppingList shoppingList = shoppingListRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        // 先删除所有项目
        shoppingListItemRepository.deleteByShoppingListId(id);

        // 删除清单
        shoppingListRepository.delete(shoppingList);

        logger.info("删除购物清单: id={}", id);
    }

    /**
     * 更新项目计数
     */
    private void updateItemCount(Long shoppingListId) {
        long count = shoppingListItemRepository.countByShoppingListId(shoppingListId);
        ShoppingList shoppingList = shoppingListRepository.findById(shoppingListId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));
        shoppingList.setItemCount((int) count);
        shoppingListRepository.save(shoppingList);
    }

    /**
     * 批量导入项目到购物清单
     * @param shoppingListId 购物清单 ID
     * @param userId 用户 ID
     * @param importItems 导入项目列表
     * @return 导入结果
     */
    @Transactional
    public ImportResult importItems(Long shoppingListId, Long userId, List<ImportItemRequest> importItems) {
        // 验证清单所有权
        ShoppingList shoppingList = shoppingListRepository.findByIdAndUserId(shoppingListId, userId)
                .orElseThrow(() -> new RuntimeException("购物清单不存在"));

        int successCount = 0;
        int failCount = 0;
        StringBuilder failMessages = new StringBuilder();

        for (ImportItemRequest item : importItems) {
            try {
                // 根据 URL 查找产品
                Product product = productService.getProductByUrl(item.productUrl());
                if (product == null) {
                    failCount++;
                    failMessages.append("产品不存在: ").append(item.productUrl()).append("\n");
                    continue;
                }

                // 检查是否已存在该产品
                boolean exists = shoppingListItemRepository.existsByShoppingListIdAndProductId(shoppingListId, product.getId());
                if (exists) {
                    // 更新数量
                    ShoppingListItem existingItem = shoppingListItemRepository.findByShoppingListIdAndProductId(shoppingListId, product.getId())
                            .orElse(null);
                    if (existingItem != null) {
                        existingItem.setQuantity(existingItem.getQuantity() + item.quantity());
                        shoppingListItemRepository.save(existingItem);
                        successCount++;
                        continue;
                    }
                }

                // 创建新项目
                ShoppingListItem newItem = new ShoppingListItem();
                newItem.setShoppingListId(shoppingListId);
                newItem.setProductId(product.getId());
                newItem.setQuantity(item.quantity());
                newItem.setNotes(item.notes());
                shoppingListItemRepository.save(newItem);
                successCount++;

            } catch (Exception e) {
                failCount++;
                failMessages.append("导入失败: ").append(item.productUrl()).append(" - ").append(e.getMessage()).append("\n");
                logger.warn("导入项目失败: url={}", item.productUrl(), e);
            }
        }

        // 更新项目计数
        updateItemCount(shoppingListId);

        logger.info("批量导入完成: shoppingListId={}, success={}, fail={}", shoppingListId, successCount, failCount);
        return new ImportResult(successCount, failCount, failMessages.toString());
    }

    /**
     * 导入项目请求
     */
    public record ImportItemRequest(
            String productUrl,
            Integer quantity,
            String notes
    ) {
        public ImportItemRequest {
            if (quantity == null || quantity <= 0) {
                quantity = 1;
            }
        }
    }

    /**
     * 导入结果
     */
    public record ImportResult(
            int successCount,
            int failCount,
            String failMessages
    ) {}

    // =============================================================================
    // 内部类
    // =============================================================================

    /**
     * 添加项目请求
     */
    public record AddItemRequest(
            Long productId,
            Map<String, String> selectedAttributes,
            Integer quantity,
            String notes
    ) {
        public AddItemRequest {
            if (quantity == null || quantity <= 0) {
                quantity = 1;
            }
        }
    }

    /**
     * 更新项目请求
     */
    public record UpdateItemRequest(
            Map<String, String> selectedAttributes,
            Integer quantity,
            String notes
    ) {}

    /**
     * 购物清单详情（包含项目）
     */
    public static class ShoppingListDetail {
        public final ShoppingList shoppingList;
        public final List<ShoppingListItem> items;

        public ShoppingListDetail(ShoppingList shoppingList, List<ShoppingListItem> items) {
            this.shoppingList = shoppingList;
            this.items = items;
        }
    }
}
