package com.spionsvet.controller;

import com.spionsvet.dto.ApiResponse;
import com.spionsvet.dto.PaginationResponse;
import com.spionsvet.dto.product.CategoryResponse;
import com.spionsvet.dto.product.ProductResponse;
import com.spionsvet.entity.Product;
import com.spionsvet.service.ProductService;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

/**
 * 产品控制器
 * <p>
 * 处理产品相关的 HTTP 请求
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    private final ProductService productService;
    private final RestTemplate restTemplate;

    public ProductController(ProductService productService) {
        this.productService = productService;
        this.restTemplate = new RestTemplate();
    }

    /**
     * GET /api/products
     * <p>
     * 获取产品列表，支持分页、搜索和分类筛选
     *
     * @param page         页码（从 0 开始）
     * @param size         每页大小
     * @param keyword      搜索关键词
     * @param categoryPath 分类路径
     * @return 产品分页列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryPath
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Product> products = productService.getProducts(keyword, categoryPath, pageable);

        List<ProductResponse> productResponses = products.stream()
                .map(ProductResponse::fromEntity)
                .toList();

        PaginationResponse<ProductResponse> response = PaginationResponse.of(
                productResponses,
                products.getNumber(),
                products.getSize(),
                products.getTotalElements()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/products/{id}
     * <p>
     * 获取产品详情
     *
     * @param id 产品 ID
     * @return 产品详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductResponse response = ProductResponse.fromEntity(product);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/products/categories
     * <p>
     * 获取所有产品分类
     *
     * @return 分类列表
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        List<ProductService.CategoryInfo> categories = productService.getCategories();
        List<CategoryResponse> responses = categories.stream()
                .map(CategoryResponse::fromInfo)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    /**
     * POST /api/products/refresh
     * <p>
     * 触发产品数据刷新（仅管理员）
     *
     * @param force 是否强制重新爬取（忽略每日限制）
     * @return 成功响应
     */
    @PostMapping("/refresh")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> refreshProducts(
            @RequestParam(defaultValue = "false") boolean force) {
        productService.refreshProducts(force);
        return ResponseEntity.ok(ApiResponse.success("产品刷新任务已启动"));
    }

    /**
     * GET /api/products/image-proxy
     * <p>
     * 图片代理端点，用于解决外部图片的 CORS 问题
     *
     * @param imageUrl 外部图片 URL
     * @return 图片数据
     */
    @GetMapping("/image-proxy")
    public ResponseEntity<byte[]> proxyImage(@RequestParam String imageUrl) {
        try {
            logger.debug("代理图片请求: {}", imageUrl);

            // 请求外部图片
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    imageUrl,
                    HttpMethod.GET,
                    requestEntity,
                    byte[].class
            );

            // 获取图片内容类型
            MediaType contentType = response.getHeaders().getContentType();
            if (contentType == null) {
                contentType = MediaType.IMAGE_JPEG;
            }

            // 设置缓存头
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.setContentType(contentType);
            responseHeaders.setCacheControl("public, max-age=86400"); // 缓存 24 小时

            return new ResponseEntity<>(response.getBody(), responseHeaders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("代理图片失败: {}", imageUrl, e);
            return ResponseEntity.notFound().build();
        }
    }
}
