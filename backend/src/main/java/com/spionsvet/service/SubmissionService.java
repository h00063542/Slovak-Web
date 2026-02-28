package com.spionsvet.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spionsvet.dto.submission.SubmissionData;
import com.spionsvet.entity.Product;
import com.spionsvet.entity.ShoppingList;
import com.spionsvet.entity.ShoppingListItem;
import com.spionsvet.entity.SubmissionRecord;
import com.spionsvet.repository.SubmissionRepository;
import com.spionsvet.repository.UserRepository;
import com.spionsvet.util.ExcelExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 提交服务
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Service
public class SubmissionService {

    private static final Logger logger = LoggerFactory.getLogger(SubmissionService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SubmissionRepository submissionRepository;
    private final ShoppingListService shoppingListService;
    private final UserRepository userRepository;
    private final ExcelExporter excelExporter;
    private final ObjectMapper objectMapper;

    private final AtomicInteger sequenceNumber = new AtomicInteger(1);

    public SubmissionService(
            SubmissionRepository submissionRepository,
            ShoppingListService shoppingListService,
            UserRepository userRepository,
            ExcelExporter excelExporter,
            ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.shoppingListService = shoppingListService;
        this.userRepository = userRepository;
        this.excelExporter = excelExporter;
        this.objectMapper = objectMapper;
    }

    /**
     * 提交购物清单
     *
     * @param shoppingListId 购物清单 ID
     * @param userId         用户 ID
     * @param submissionName 提交名称
     * @param format         文件格式（EXCEL, CSV）
     * @return 提交记录
     */
    @Transactional
    public SubmissionRecord submitShoppingList(
            Long shoppingListId,
            Long userId,
            String submissionName,
            String format) {

        // 获取购物清单详情
        ShoppingListService.ShoppingListDetail detail =
                shoppingListService.getShoppingListDetail(shoppingListId, userId);

        // 生成参考编号
        String referenceId = generateReferenceId();

        // 构建提交数据
        SubmissionData submissionData = buildSubmissionData(
                referenceId,
                submissionName,
                userId,
                detail
        );

        // 创建提交记录
        SubmissionRecord record = new SubmissionRecord();
        record.setReferenceId(referenceId);
        record.setName(submissionName);
        record.setUserId(userId);
        record.setItemCount(detail.items.size());
        record.setFormat(format);

        try {
            // 序列化 JSON 数据
            record.setJsonData(objectMapper.writeValueAsString(submissionData));
        } catch (Exception e) {
            logger.error("序列化提交数据失败", e);
            throw new RuntimeException("序列化提交数据失败", e);
        }

        SubmissionRecord saved = submissionRepository.save(record);
        logger.info("提交购物清单成功: referenceId={}, itemCount={}", referenceId, detail.items.size());

        return saved;
    }

    /**
     * 获取用户的提交记录
     */
    public java.util.List<SubmissionRecord> getUserSubmissions(Long userId) {
        return submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId);
    }

    /**
     * 根据用户 ID 和 ID 获取提交记录
     */
    public SubmissionRecord getSubmission(Long id, Long userId) {
        return submissionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("提交记录不存在"));
    }

    /**
     * 管理员获取提交记录（不分页）
     */
    public java.util.List<SubmissionRecord> getSubmissionsForAdmin(
            String referenceId,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        if (referenceId == null && startDate == null && endDate == null) {
            return submissionRepository.findAllByOrderBySubmittedAtDesc();
        }
        return submissionRepository.searchRecords(referenceId, startDate, endDate)
                .stream().toList();
    }

    /**
     * 管理员分页获取提交记录
     */
    public org.springframework.data.domain.Page<SubmissionRecord> getSubmissionsForAdminPaged(
            String referenceId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            org.springframework.data.domain.Pageable pageable) {
        return submissionRepository.searchRecords(referenceId, startDate, endDate, pageable);
    }

    /**
     * 管理员获取提交记录详情
     */
    public SubmissionRecord getSubmissionForAdmin(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("提交记录不存在"));
    }

    /**
     * 管理员生成下载文件
     */
    public byte[] generateDownloadFileForAdmin(Long id) throws IOException {
        SubmissionRecord record = getSubmissionForAdmin(id);

        SubmissionData submissionData = objectMapper.readValue(
                record.getJsonData(),
                SubmissionData.class
        );

        return switch (record.getFormat()) {
            case "EXCEL" -> excelExporter.generateExcel(submissionData);
            case "CSV" -> excelExporter.generateCsv(submissionData);
            default -> throw new RuntimeException("不支持的文件格式: " + record.getFormat());
        };
    }

    /**
     * 生成下载文件
     *
     * @param id     提交记录 ID
     * @param userId 用户 ID
     * @return 文件字节数组
     */
    public byte[] generateDownloadFile(Long id, Long userId) throws IOException {
        SubmissionRecord record = getSubmission(id, userId);

        SubmissionData submissionData = objectMapper.readValue(
                record.getJsonData(),
                SubmissionData.class
        );

        return switch (record.getFormat()) {
            case "EXCEL" -> excelExporter.generateExcel(submissionData);
            case "CSV" -> excelExporter.generateCsv(submissionData);
            default -> throw new RuntimeException("不支持的文件格式: " + record.getFormat());
        };
    }

    /**
     * 获取文件名
     *
     * @param id     提交记录 ID
     * @param userId 用户 ID
     * @return 文件名
     */
    public String getFileName(Long id, Long userId) {
        SubmissionRecord record = getSubmission(id, userId);
        String extension = switch (record.getFormat()) {
            case "EXCEL" -> "xlsx";
            case "CSV" -> "csv";
            default -> "txt";
        };
        return "%s_%s.%s".formatted(
                record.getReferenceId(),
                record.getName().replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5]", "_"),
                extension
        );
    }

    /**
     * 生成参考编号
     * 格式：PR-YYYYMMDD-XXX
     */
    private String generateReferenceId() {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        int sequence = sequenceNumber.getAndUpdate(i -> i >= 999 ? 1 : i + 1);
        return "PR-%s-%03d".formatted(datePart, sequence);
    }

    /**
     * 构建提交数据
     */
    private SubmissionData buildSubmissionData(
            String referenceId,
            String submissionName,
            Long userId,
            ShoppingListService.ShoppingListDetail detail) {

        String userName = userRepository.findById(userId)
                .map(user -> user.getUsername())
                .orElse("未知用户");

        java.util.List<SubmissionData.SubmissionItem> items = detail.items.stream()
                .map(this::mapToSubmissionItem)
                .toList();

        return new SubmissionData(
                referenceId,
                submissionName,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                userId,
                userName,
                items
        );
    }

    /**
     * 映射购物清单项目到提交项目
     */
    private SubmissionData.SubmissionItem mapToSubmissionItem(ShoppingListItem item) {
        Product product = item.getProduct();

        String nameSk = product != null ? product.getNameSk() : "未知产品";
        String nameCn = product != null ? product.getNameCn() : "";
        String productUrl = product != null ? product.getProductUrl() : null;
        String imageUrl = product != null ? product.getImageUrl() : null;

        // 解析属性
        Object selectedAttributes = null;
        if (item.getSelectedAttributes() != null) {
            try {
                selectedAttributes = objectMapper.readValue(
                        item.getSelectedAttributes(),
                        Object.class
                );
            } catch (Exception e) {
                selectedAttributes = item.getSelectedAttributes();
            }
        }

        return new SubmissionData.SubmissionItem(
                item.getProductId(),
                nameSk,
                nameCn,
                selectedAttributes,
                item.getQuantity(),
                item.getNotes(),
                productUrl,
                imageUrl
        );
    }
}
