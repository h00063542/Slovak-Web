package com.spionsvet.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.config.AsyncTaskLifecycle;
import com.spionsvet.entity.Product;
import com.spionsvet.repository.ProductRepository;
import com.spionsvet.util.Scraper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 爬取服务
 * <p>
 * 负责从 SpionSvet.sk 爬取产品数据
 * 实现速率限制（5-10秒间隔）、重试机制（3次）
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class ScrapingService {

    private static final Logger logger = LoggerFactory.getLogger(ScrapingService.class);
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final int RETRY_DELAY_MS = 10000;

    private final Scraper scraper;
    private final TranslationService translationService;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;
    private final AsyncTaskLifecycle asyncTaskLifecycle;

    public ScrapingService(
            Scraper scraper,
            TranslationService translationService,
            ProductRepository productRepository,
            ObjectMapper objectMapper,
            AsyncTaskLifecycle asyncTaskLifecycle) {
        this.scraper = scraper;
        this.translationService = translationService;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
        this.asyncTaskLifecycle = asyncTaskLifecycle;
    }

    /**
     * 异步爬取所有产品
     *
     * @param force 是否强制重新爬取（忽略每日限制）
     */
    @Async
    public void scrapeAllProducts(boolean force) {
        asyncTaskLifecycle.markTaskStart();
        logger.info("开始爬取所有产品（强制模式: {}）", force);

        // 用于跟踪唯一产品 URL 的集合
        Set<String> processedProductUrls = new HashSet<>();
        Set<String> newProductUrls = new HashSet<>();

        int totalEncountered = 0;  // 遇到的产品总数（包含重复）
        int errors = 0;

        try {
            // 获取所有分类链接
            List<String> categoryUrls = scraper.fetchCategoryLinks();
            logger.info("找到 {} 个分类", categoryUrls.size());

            for (String categoryUrl : categoryUrls) {
                try {
                    CategoryScrapeResult result = scrapeCategory(categoryUrl, processedProductUrls, newProductUrls, force);
                    totalEncountered += result.totalEncountered;
                    errors += result.errors;

                    // 每10个分类输出一次进度
                    if (categoryUrls.indexOf(categoryUrl) % 10 == 0) {
                        logger.info("进度: {}/{}, 唯一产品: {}, 新增: {}",
                            categoryUrls.indexOf(categoryUrl),
                            categoryUrls.size(),
                            processedProductUrls.size(),
                            newProductUrls.size());
                    }
                } catch (Exception e) {
                    logger.error("爬取分类失败: {}", categoryUrl, e);
                    errors++;
                }
            }

            int totalUnique = processedProductUrls.size();
            int totalNew = newProductUrls.size();
            int totalUpdated = totalUnique - totalNew;

            logger.info("爬取完成 - 遇到产品: {}, 唯一产品: {}, 新增: {}, 更新: {}, 错误: {}",
                totalEncountered, totalUnique, totalNew, totalUpdated, errors);
        } catch (Exception e) {
            logger.error("爬取过程发生错误", e);
        } finally {
            asyncTaskLifecycle.markTaskEnd();
        }
    }

    /**
     * 爬取指定分类的产品
     *
     * @param categoryUrl 分类 URL
     * @param processedUrls 已处理的产品 URL 集合
     * @param newUrls 新增产品的 URL 集合
     * @param force 是否强制重新爬取（忽略每日限制）
     * @return 爬取结果
     */
    @Transactional
    public CategoryScrapeResult scrapeCategory(String categoryUrl, Set<String> processedUrls, Set<String> newUrls, boolean force) {
        CategoryScrapeResult result = new CategoryScrapeResult();

        try {
            // 获取分类下的所有产品链接
            List<String> productUrls = scraper.fetchProductList(categoryUrl);
            result.totalEncountered = productUrls.size();

            for (String productUrl : productUrls) {
                try {
                    // 只处理未处理过的产品 URL
                    if (!processedUrls.contains(productUrl)) {
                        // 检查今天是否已爬取过（非强制模式）
                        if (!force) {
                            Product existingProduct = productRepository.findByProductUrl(productUrl).orElse(null);
                            if (existingProduct != null && existingProduct.isScrapedToday()) {
                                logger.debug("跳过今天已爬取的产品: {}", existingProduct.getNameSk());
                                result.skipped++;
                                processedUrls.add(productUrl);
                                continue;
                            }
                        }

                        ScrapeProductResult productResult = scrapeProductWithRetry(productUrl, force);
                        processedUrls.add(productUrl);

                        if (productResult.created) {
                            newUrls.add(productUrl);
                            result.newProducts++;
                            logger.info("新增产品: {}", productResult.product.getNameSk());
                        } else {
                            result.updatedProducts++;
                            logger.debug("更新产品: {}", productResult.product.getNameSk());
                        }
                    } else {
                        // 产品已处理过，跳过
                        result.skipped++;
                    }
                } catch (Exception e) {
                    logger.error("爬取产品失败: {}", productUrl, e);
                    result.errors++;
                }
            }

        } catch (Exception e) {
            logger.error("爬取分类失败: {}", categoryUrl, e);
        }

        return result;
    }

    /**
     * 爬取单个产品（带重试）
     *
     * @param productUrl 产品 URL
     * @param force 是否强制重新爬取
     * @return 爬取结果
     */
    private ScrapeProductResult scrapeProductWithRetry(String productUrl, boolean force) {
        int attempts = 0;
        Exception lastException = null;

        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                return scrapeProduct(productUrl, force);
            } catch (Exception e) {
                lastException = e;
                attempts++;
                if (attempts < MAX_RETRY_ATTEMPTS) {
                    logger.warn("爬取失败，重试 ({}/{}): {}", attempts, MAX_RETRY_ATTEMPTS, productUrl);
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        logger.error("爬取失败，已达最大重试次数: {}", productUrl, lastException);
        throw new RuntimeException("爬取失败: " + productUrl, lastException);
    }

    /**
     * 爬取单个产品
     *
     * @param productUrl 产品 URL
     * @param force 是否强制重新爬取
     * @return 爬取结果
     */
    @Transactional
    private ScrapeProductResult scrapeProduct(String productUrl, boolean force) throws java.io.IOException {
        // 检查产品是否已存在
        Product existingProduct = productRepository.findByProductUrl(productUrl).orElse(null);

        // 爬取产品数据
        Map<String, Object> productData = scraper.fetchProductDetail(productUrl);

        String nameSk = (String) productData.get("nameSk");
        Double price = (Double) productData.get("price");
        String imageUrl = (String) productData.get("imageUrl");
        String stockStatus = (String) productData.get("stockStatus");
        String manufacturer = (String) productData.get("manufacturer");
        String productCode = (String) productData.get("productCode");
        String availability = (String) productData.get("availability");

        // 翻译分类路径
        @SuppressWarnings("unchecked")
        List<Map<String, String>> categoryPath = (List<Map<String, String>>) productData.get("categoryPath");
        String categoryPathJson = translateAndSerializeCategoryPath(categoryPath);

        // 翻译并序列化属性
        @SuppressWarnings("unchecked")
        Map<String, List<String>> attributes = (Map<String, List<String>>) productData.get("attributes");
        String attributesJson = translateAndSerializeAttributes(attributes);

        if (existingProduct != null) {
            // 更新现有产品
            existingProduct.setNameSk(nameSk);
            existingProduct.setNameCn(translationService.translateProductName(nameSk));
            existingProduct.setPrice(price);
            existingProduct.setCategoryPath(categoryPathJson);
            existingProduct.setAttributes(attributesJson);
            existingProduct.setImageUrl(imageUrl);
            existingProduct.setStockStatus(stockStatus);
            existingProduct.setManufacturer(manufacturer);
            existingProduct.setProductCode(productCode);
            existingProduct.setAvailability(availability);
            existingProduct.setLastUpdated(LocalDateTime.now());

            Product saved = productRepository.save(existingProduct);
            logger.debug("更新产品: {}", nameSk);
            return new ScrapeProductResult(saved, false);
        } else {
            // 创建新产品
            Product product = new Product();
            product.setNameSk(nameSk);
            product.setNameCn(translationService.translateProductName(nameSk));
            product.setPrice(price);
            product.setCategoryPath(categoryPathJson);
            product.setAttributes(attributesJson);
            product.setProductUrl(productUrl);
            product.setImageUrl(imageUrl);
            product.setStockStatus(stockStatus);
            product.setManufacturer(manufacturer);
            product.setProductCode(productCode);
            product.setAvailability(availability);
            product.setLastUpdated(LocalDateTime.now());

            Product saved = productRepository.save(product);
            logger.info("新增产品: {}", nameSk);
            return new ScrapeProductResult(saved, true);
        }
    }

    /**
     * 翻译并序列化分类路径
     */
    private String translateAndSerializeCategoryPath(List<Map<String, String>> categoryPath) {
        if (categoryPath == null || categoryPath.isEmpty()) {
            return null;
        }

        List<Map<String, String>> translatedPath = new ArrayList<>();
        for (Map<String, String> category : categoryPath) {
            Map<String, String> translated = new HashMap<>();
            translated.put("sk", category.get("sk"));
            translated.put("cn", translationService.translateCategoryName(category.get("sk")));
            translatedPath.add(translated);
        }

        try {
            return objectMapper.writeValueAsString(translatedPath);
        } catch (JsonProcessingException e) {
            logger.error("序列化分类路径失败", e);
            return null;
        }
    }

    /**
     * 翻译并序列化属性
     */
    private String translateAndSerializeAttributes(Map<String, List<String>> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return null;
        }

        Map<String, Object> translatedAttributes = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : attributes.entrySet()) {
            String keyCn = translationService.translateAttributeName(entry.getKey());
            translatedAttributes.put(keyCn, entry.getValue());
        }

        try {
            return objectMapper.writeValueAsString(translatedAttributes);
        } catch (JsonProcessingException e) {
            logger.error("序列化属性失败", e);
            return null;
        }
    }

    /**
     * 测试爬虫连接
     */
    public boolean testConnection() {
        return scraper.testConnection();
    }

    /**
     * 爬取产品结果
     */
    public static class ScrapeProductResult {
        public final Product product;
        public final boolean created;

        public ScrapeProductResult(Product product, boolean created) {
            this.product = product;
            this.created = created;
        }
    }

    /**
     * 分类爬取结果（新版本 - 跟踪唯一产品）
     */
    public static class CategoryScrapeResult {
        public int totalEncountered = 0;  // 该分类遇到的产品总数
        public int newProducts = 0;       // 该分类新增的产品数
        public int updatedProducts = 0;   // 该分类更新的产品数
        public int skipped = 0;           // 跳过的重复产品数
        public int errors = 0;            // 错误数
    }

    /**
     * 分类爬取结果（旧版本 - 用于向后兼容）
     * @deprecated 使用 CategoryScrapeResult 代替
     */
    @Deprecated
    public static class ScrapeResult {
        public int total = 0;
        public int newProducts = 0;
        public int updatedProducts = 0;
        public int errors = 0;
    }
}
