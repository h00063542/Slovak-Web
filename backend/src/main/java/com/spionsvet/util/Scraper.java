package com.spionsvet.util;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 网页爬虫工具类
 * <p>
 * 使用 jsoup 解析 HTML，从 SpionSvet.sk 网站爬取产品信息
 * 实现保守爬取策略（5-10秒间隔）以避免对目标网站造成压力
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Component
public class Scraper {

    private static final Logger logger = LoggerFactory.getLogger(Scraper.class);
    private static final String BASE_URL = "https://www.spionsvet.sk";
    private static final int MIN_DELAY_MS = 5000;
    private static final int MAX_DELAY_MS = 10000;
    private static final int REQUEST_TIMEOUT_SECONDS = 30;
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";

    private final OkHttpClient httpClient;
    private long lastRequestTime = 0;

    public Scraper() {
        // 配置连接池，避免 HTTP/2 连接复用问题
        okhttp3.ConnectionPool connectionPool = new okhttp3.ConnectionPool(
            5, // 最大空闲连接数
            5,  // 保持活跃时间（分钟）
            java.util.concurrent.TimeUnit.MINUTES
        );

        this.httpClient = new OkHttpClient.Builder()
                .connectionPool(connectionPool)
                .connectTimeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                .readTimeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                .retryOnConnectionFailure(true)
                .build();
    }

    /**
     * 爬取产品列表页，获取产品链接（支持分页）
     *
     * @param url 分类页面 URL
     * @return 产品 URL 列表
     */
    public List<String> fetchProductList(String url) throws IOException {
        List<String> allProductUrls = new ArrayList<>();
        int pageNum = 1;
        String originalUrl = url; // 保存原始URL用于构造分页URL

        while (url != null && !url.isEmpty()) {
            sleep();

            logger.info("正在爬取第 {} 页: {}", pageNum, url);
            Document doc = fetchDocument(url);

            // 获取当前页的产品链接
            Elements productElements = doc.select(".image-box a");
            for (Element element : productElements) {
                String productUrl = element.attr("href");
                if (productUrl != null && !productUrl.equals("#" ) && !productUrl.isEmpty()) {
                    if (productUrl.startsWith("/")) {
                        productUrl = BASE_URL + productUrl;
                    }
                    if (!allProductUrls.contains(productUrl)) {
                        allProductUrls.add(productUrl);
                    }
                }
            }

            logger.info("第 {} 页获取到 {} 个产品链接", pageNum, productElements.size());

            // 如果当前页没有产品，停止爬取
            if (productElements.isEmpty()) {
                logger.info("第 {} 页没有产品，停止分页", pageNum);
                break;
            }

            // 查找下一页链接 - 尝试多种模式
            url = null;

            // 模式1: strana=N 参数
            Elements paginationElements = doc.select("a[href~=/.*strana=\\d+.*]");

            // 模式2: page=N 参数
            if (paginationElements.isEmpty()) {
                paginationElements = doc.select("a[href~=/.*page=\\d+.*]");
            }

            // 模式3: p=N 参数
            if (paginationElements.isEmpty()) {
                paginationElements = doc.select("a[href~=/.*[?&]p=\\d+.*]");
            }

            // 查找页码为 pageNum + 1 的链接
            int nextPageNum = pageNum + 1;
            for (Element elem : paginationElements) {
                String text = elem.text().trim();
                String href = elem.attr("href");

                // 检查是否是下一页的链接（文本匹配或href包含下一页码）
                if (text.equals(String.valueOf(nextPageNum)) ||
                    text.equals("Ďalej") || text.equals("Next") || text.equals("next") ||
                    (href != null && (
                        href.contains("strana=" + nextPageNum) ||
                        href.contains("page=" + nextPageNum) ||
                        href.contains("[?&]p=" + nextPageNum)))) {
                    if (href.startsWith("/")) {
                        url = BASE_URL + href;
                    } else if (href.startsWith("http")) {
                        url = href;
                    } else {
                        // 相对路径，基于原始URL构造
                        if (originalUrl.contains("?")) {
                            url = originalUrl.substring(0, originalUrl.indexOf('?')) + href;
                        } else {
                            url = originalUrl + href;
                        }
                    }
                    logger.debug("找到下一页链接: {}", url);
                    break;
                }
            }

            pageNum++;
            if (pageNum > 100) { // 防止无限循环
                logger.warn("达到最大页数限制，停止爬取");
                break;
            }
        }

        logger.info("从分类页共获取到 {} 个产品链接", allProductUrls.size());
        return allProductUrls;
    }

    /**
     * 爬取单个产品详情
     *
     * @param productUrl 产品页面 URL
     * @return 产品数据 Map
     */
    public Map<String, Object> fetchProductDetail(String productUrl) throws IOException {
        sleep();

        Document doc = fetchDocument(productUrl);
        Map<String, Object> productData = new HashMap<>();

        // 产品名称（斯洛伐克语） - 使用 h1 标签
        Element nameElement = doc.select("h1").first();
        String nameSk = nameElement != null ? nameElement.text().trim() : "";
        productData.put("nameSk", nameSk);

        // 价格 - 使用 #main_price 的 content 属性
        Element priceElement = doc.select("#main_price").first();
        String priceValue = "0";
        if (priceElement != null) {
            // 优先使用 content 属性中的数值
            priceValue = priceElement.attr("content");
            if (priceValue.isEmpty()) {
                priceValue = priceElement.text().trim();
            }
        }
        productData.put("price", parsePrice(priceValue));

        // 产品图片 - 尝试多个选择器
        String imageUrl = "";
        Element imageElement = null;

        // 尝试多种选择器策略
        String[] imageSelectors = {
            "img.big-image-picture",                  // img标签本身有big-image-picture类
            ".big-image-picture",                      // big-image-picture元素
            "img[itemprop=image]",                     // 带itemprop属性的图片
            "img[src*=/gallery/products/detail/]",    // 包含产品详情图路径
            "img[src*=/gallery/products/]",            // 包含产品图片路径
            "img[src^=/gallery/]",                     // 以gallery开头
            "#detail_photo img",                       // 详情照片区域
            ".product-image img",                      // 产品图片
            ".detail-image img",                       // 详情图片
            "h1 + div img",                            // h1标题后的图片
            "img[data-src]"                            // 懒加载图片
        };

        for (String selector : imageSelectors) {
            imageElement = doc.select(selector).first();
            if (imageElement != null) {
                // 优先检查 src 属性
                imageUrl = imageElement.attr("src");
                // 如果 src 为空，尝试 data-src（懒加载）
                if (imageUrl == null || imageUrl.isEmpty()) {
                    imageUrl = imageElement.attr("data-src");
                }
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    break;
                }
            }
        }

        // 处理相对路径
        if (imageUrl != null && imageUrl.startsWith("/")) {
            imageUrl = BASE_URL + imageUrl;
        }
        productData.put("imageUrl", imageUrl);

        // 分类路径
        List<Map<String, String>> categoryPath = extractCategoryPath(doc);
        productData.put("categoryPath", categoryPath);

        // 产品属性
        Map<String, List<String>> attributes = extractAttributes(doc);
        productData.put("attributes", attributes);

        // 库存状态
        String stockStatus = extractStockStatus(doc);
        productData.put("stockStatus", stockStatus);

        // 产品详情属性（从 .info 区域提取）
        Map<String, String> infoAttributes = extractInfoAttributes(doc);
        productData.put("manufacturer", infoAttributes.get("Výrobca"));
        productData.put("productCode", infoAttributes.get("Kód"));
        productData.put("availability", infoAttributes.get("ostupnosť"));

        // 产品 URL
        productData.put("productUrl", productUrl);

        logger.info("成功爬取产品: {}", nameSk);
        return productData;
    }

    /**
     * 提取产品属性
     *
     * @param doc HTML 文档
     * @return 属性 Map
     */
    private Map<String, List<String>> extractAttributes(Document doc) {
        Map<String, List<String>> attributes = new HashMap<>();

        // 选择属性表格或列表
        Elements attributeRows = doc.select(".product-attributes tr, .specifications tr, .attributes tr");

        for (Element row : attributeRows) {
            Element keyElement = row.select("td:first-child, th").first();
            Element valueElement = row.select("td:last-child, .value").first();

            if (keyElement != null && valueElement != null) {
                String key = keyElement.text().trim();
                String value = valueElement.text().trim();

                if (!key.isEmpty() && !value.isEmpty()) {
                    attributes.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
                }
            }
        }

        // 检查颜色选择器
        Elements colorElements = doc.select(".color-option, .variant-color");
        if (!colorElements.isEmpty()) {
            List<String> colors = new ArrayList<>();
            for (Element colorElement : colorElements) {
                String color = colorElement.attr("title");
                if (color == null || color.isEmpty()) {
                    color = colorElement.text();
                }
                if (!color.isEmpty()) {
                    colors.add(color);
                }
            }
            if (!colors.isEmpty()) {
                attributes.put("Farba", colors);
            }
        }

        return attributes;
    }

    /**
     * 提取库存状态
     *
     * @param doc HTML 文档
     * @return 库存状态
     */
    private String extractStockStatus(Document doc) {
        // 查找包含库存信息的元素 - 优先使用 #detail_store.availability
        Element stockElement = doc.select("#detail_store.availability, .availability, .stock-status, .product-stock").first();
        if (stockElement != null) {
            String stockText = stockElement.text().toLowerCase();
            // 斯洛伐克语和捷克语的库存状态
            if (stockText.contains("skladom") || stockText.contains("na sklade") || stockText.contains("skladem") || stockText.contains("in stock") || stockText.contains("dostupné")) {
                return "in_stock";
            } else if (stockText.contains("nie je skladom") || stockText.contains("není skladem") || stockText.contains("out of stock") || stockText.contains("nedostupné")) {
                return "out_of_stock";
            } else if (stockText.contains("ukončené") || stockText.contains("discontinued") || stockText.contains("výpredané")) {
                return "discontinued";
            }
        }
        return "unknown";
    }

    /**
     * 提取产品详情属性（从 .info 区域）
     *
     * @param doc HTML 文档
     * @return 属性 Map，包含 Výrobca、Kód、ostupnosť 等
     */
    private Map<String, String> extractInfoAttributes(Document doc) {
        Map<String, String> attributes = new HashMap<>();

        // 选择 .info 区域内的所有属性行
        Elements infoRows = doc.select(".info tr, .info table tr, .info .attribute-row, div.info div.row");

        for (Element row : infoRows) {
            // 尝试多种选择器模式来获取键值对
            Element keyElement = row.select("td:first-child, th:first-child, .label, .attr-name").first();
            Element valueElement = row.select("td:last-child, .value, .attr-value").first();

            if (keyElement != null && valueElement != null) {
                String key = keyElement.text().trim();
                String value = valueElement.text().trim();

                // 提取我们需要的特定属性
                if ("Výrobca".equals(key)) {
                    attributes.put("Výrobca", value);
                } else if ("Kód".equals(key)) {
                    attributes.put("Kód", value);
                } else if ("ostupnosť".equals(key) || "Dostupnosť".equals(key)) {
                    attributes.put("ostupnosť", value);
                }
            }
        }

        // 如果上述方法未找到，尝试更宽松的选择器
        if (attributes.isEmpty()) {
            // 尝试直接查找包含特定文本的元素
            Elements allElements = doc.select(".info *");
            for (int i = 0; i < allElements.size() - 1; i++) {
                Element current = allElements.get(i);
                String currentText = current.text().trim();

                if ("Výrobca:".equals(currentText) || "Výrobca".equals(currentText)) {
                    Element next = allElements.get(i + 1);
                    attributes.put("Výrobca", next.text().trim());
                } else if ("Kód:".equals(currentText) || "Kód".equals(currentText)) {
                    Element next = allElements.get(i + 1);
                    attributes.put("Kód", next.text().trim());
                } else if ("Dostupnosť:".equals(currentText) || "Dostupnosť".equals(currentText)) {
                    Element next = allElements.get(i + 1);
                    attributes.put("ostupnosť", next.text().trim());
                }
            }
        }

        return attributes;
    }

    /**
     * 提取分类路径
     *
     * @param doc HTML 文档
     * @return 分类路径列表
     */
    private List<Map<String, String>> extractCategoryPath(Document doc) {
        List<Map<String, String>> categoryPath = new ArrayList<>();

        // 面包屑导航
        Elements breadcrumbElements = doc.select(".breadcrumb a, .breadcrumbs a, nav.breadcrumb li a");

        for (Element element : breadcrumbElements) {
            String categorySk = element.text().trim();
            if (!categorySk.isEmpty() && !categorySk.equalsIgnoreCase("Úvod")) {
                Map<String, String> category = new HashMap<>();
                category.put("sk", categorySk);
                category.put("cn", ""); // 稍后翻译
                categoryPath.add(category);
            }
        }

        return categoryPath;
    }

    /**
     * 获取所有分类链接（从导航菜单中提取所有分类）
     * 使用渐进式选择器策略，从通用到具体
     *
     * @return 分类 URL 列表
     */
    public List<String> fetchCategoryLinks() throws IOException {
        sleep();

        Document doc = fetchDocument(BASE_URL);
        List<String> categoryUrls = new ArrayList<>();

        // 策略1: 使用更灵活的通用选择器
        Elements menuLinks = doc.select("ul li a[href], nav li a[href], .menu a[href]");

        // 策略2: 尝试从可能的导航容器中查找
        if (menuLinks.isEmpty()) {
            menuLinks = doc.select("div[class*='menu'] a[href], div[class*='nav'] a[href], div[id*='menu'] a[href]");
        }

        // 策略3: 最后尝试查找所有链接
        if (menuLinks.isEmpty()) {
            menuLinks = doc.select("a[href]");
        }

        logger.info("从页面找到 {} 个潜在链接", menuLinks.size());

        for (Element element : menuLinks) {
            String href = element.attr("href");
            String text = element.text().trim();

            // 跳过空链接和特殊链接
            if (href == null || href.isEmpty()) {
                continue;
            }

            // 跳过"Zobraziť všetko v kategórii"（查看类别中的所有项）
            if (text.contains("Zobraziť všetko v kategórii")) {
                continue;
            }

            // 跳过非类别链接（如首页、联系等）
            if (href.equals("/") || href.equals("#")) {
                continue;
            }

            // 跳过网站根URL（不带路径）
            if (href.equals("https://www.spionsvet.sk") ||
                href.equals("https://www.spionsvet.sk/") ||
                href.equals("http://www.spionsvet.sk") ||
                href.equals("http://www.spionsvet.sk/")) {
                continue;
            }

            // 跳过特定的非分类页面（基于URL路径）
            String lowerHref = href.toLowerCase();
            String lowerText = text.toLowerCase();

            // 排除信息类页面
            if (lowerHref.contains("/info-") ||
                lowerHref.contains("/kontakt") ||
                lowerHref.contains("/preco-") ||
                lowerHref.contains("/o-nas")) {
                continue;
            }

            // 排除购物相关页面
            if (lowerHref.contains("/kozik") ||
                lowerHref.contains("/cart") ||
                lowerHref.contains("/basket") ||
                lowerHref.contains("/checkout")) {
                continue;
            }

            // 排除用户账户相关页面
            if (lowerHref.contains("/login") ||
                lowerHref.contains("/registracia") ||
                lowerHref.contains("/forgot-password") ||
                lowerHref.contains("/zabudnute-heslo")) {
                continue;
            }

            // 排除博客和文章页面
            if (lowerHref.contains("/blog/") ||
                lowerHref.contains("/clanky/") ||
                lowerHref.contains("/article")) {
                continue;
            }

            // 排除商业条款和帮助页面（基于文本和URL）
            if (lowerText.contains("sposob dopravy") ||
                lowerText.contains("obchodné podmienky") ||
                lowerText.contains("reklamačný poriadok") ||
                lowerText.contains("ochrana osobných") ||
                lowerText.contains("zásady súborov") ||
                lowerText.contains("telefonicka objednavka") ||
                lowerText.contains("informácie o stave") ||
                lowerText.contains("ako vrátiť") ||
                lowerHref.contains("/sposob-dopravy") ||
                lowerHref.contains("/obchodne-podmienky") ||
                lowerHref.contains("/reklamacny-poriadok") ||
                lowerHref.contains("/ochrana-osobnych") ||
                lowerHref.contains("/zasady-suborov") ||
                lowerHref.contains("/telefonicka-objednavka") ||
                lowerHref.contains("/informacie-o-stave") ||
                lowerHref.contains("/ako-vratit")) {
                continue;
            }

            // 排除产品详情页面（.p数字.html 格式）
            if (lowerHref.matches(".*\\.p\\d+\\.html.*")) {
                continue;
            }

            // 只保留可能是分类的链接：
            // 1. 包含 .k数字.html 格式（分类页）
            // 2. 包含 /-/ 或是目录路径格式
            // 3. 特定的分类关键词
            boolean isLikelyCategory = lowerHref.matches(".*\\.k\\d+\\.html.*") ||
                                    lowerHref.matches(".*/[-/].*") ||
                                    lowerHref.contains("/spionazne") ||
                                    lowerHref.contains("/gps") ||
                                    lowerHref.contains("/diktafon") ||
                                    lowerHref.contains("/kamera") ||
                                    lowerHref.contains("/odposluch") ||
                                    lowerHref.contains("/detektor") ||
                                    lowerHref.contains("/paralyzer") ||
                                    lowerHref.contains("/fotopas") ||
                                    lowerHref.contains("/rusick") ||
                                    lowerHref.contains("/sluchadl") ||
                                    lowerHref.contains("/gadget");

            if (!isLikelyCategory && !lowerHref.endsWith("/")) {
                // 如果不是明显的分类且不是目录路径，跳过
                continue;
            }

            // 处理相对路径
            if (href.startsWith("/")) {
                href = BASE_URL + href;
            } else if (!href.startsWith("http")) {
                // 其他相对路径
                href = BASE_URL + "/" + href;
            }

            // 只保留 spionsvet.sk 域名下的链接
            if (!href.contains("spionsvet.sk")) {
                continue;
            }

            // 排除首页
            if (href.equals(BASE_URL) || href.equals(BASE_URL + "/")) {
                continue;
            }

            // 添加到列表（去重）
            if (!categoryUrls.contains(href)) {
                categoryUrls.add(href);
                logger.debug("添加分类链接: {} - {}", text, href);
            }
        }

        logger.info("从菜单中获取到 {} 个分类链接", categoryUrls.size());

        // 输出所有链接用于调试
        logger.info("所有分类链接列表:");
        for (int i = 0; i < categoryUrls.size(); i++) {
            logger.info("  {}: {}", i + 1, categoryUrls.get(i));
        }

        return categoryUrls;
    }

    /**
     * 解析价格字符串
     *
     * @param priceText 价格文本
     * @return 双精度价格值
     */
    private Double parsePrice(String priceText) {
        // 移除货币符号和空格
        String cleaned = priceText.replaceAll("[^0-9,.-]", "").replace(",", ".");
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            logger.warn("无法解析价格: {}", priceText);
            return 0.0;
        }
    }

    /**
     * 获取 HTML 文档（带重试）
     *
     * @param url 页面 URL
     * @return Jsoup Document
     */
    private Document fetchDocument(String url) throws IOException {
        int maxRetries = 3;
        int attempt = 0;
        IOException lastException = null;

        while (attempt < maxRetries) {
            try {
                Request request = new Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "text/html,application/xhtml+xml,application/xml")
                        .header("Accept-Language", "sk-SK,sk;q=0.9,en-US;q=0.8,en;q=0.7")
                        .header("Connection", "close") // 避免连接复用问题
                        .get()
                        .build();

                try (okhttp3.Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        throw new IOException("HTTP 错误: " + response.code());
                    }

                    String html = response.body() != null ? response.body().string() : "";
                    if (html.isEmpty()) {
                        throw new IOException("空响应");
                    }
                    return Jsoup.parse(html, url);
                }
            } catch (IOException e) {
                lastException = e;
                attempt++;
                if (attempt < maxRetries) {
                    logger.warn("请求失败，重试 ({}/{}): {} - {}", attempt, maxRetries, url, e.getMessage());
                    try {
                        Thread.sleep(2000 * attempt); // 递增延迟
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IOException("重试被中断", ie);
                    }
                }
            }
        }

        throw new IOException("请求失败，已达最大重试次数: " + url, lastException);
    }

    /**
     * 保守爬取延迟（5-10秒）
     */
    private void sleep() {
        if (lastRequestTime > 0) {
            long elapsed = System.currentTimeMillis() - lastRequestTime;
            long remainingDelay = MIN_DELAY_MS - elapsed;

            if (remainingDelay > 0) {
                try {
                    // 添加随机延迟（5-10秒）
                    long delay = remainingDelay + (long) (Math.random() * (MAX_DELAY_MS - MIN_DELAY_MS));
                    logger.debug("爬取延迟: {} ms", delay);
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("爬取延迟被中断");
                }
            }
        }
        lastRequestTime = System.currentTimeMillis();
    }

    /**
     * 测试连接
     *
     * @return 是否成功连接
     */
    public boolean testConnection() {
        try {
            Document doc = fetchDocument(BASE_URL);
            return doc != null;
        } catch (IOException e) {
            logger.error("连接测试失败: {}", e.getMessage());
            return false;
        }
    }
}
