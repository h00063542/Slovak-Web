package com.spionsvet.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 提交记录实体类
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Entity
@Table(name = "submission_records")
public class SubmissionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 参考编号（格式：PR-YYYYMMDD-XXX）
     */
    @Column(name = "reference_id", nullable = false, unique = true, length = 50)
    private String referenceId;

    /**
     * 提交名称
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * 所属用户 ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 项目数量
     */
    @Column(name = "item_count", nullable = false)
    private Integer itemCount;

    /**
     * JSON 数据（包含所有提交信息）
     */
    @Column(name = "json_data", columnDefinition = "JSON")
    private String jsonData;

    /**
     * 文件格式（EXCEL, CSV）
     */
    @Column(name = "format", nullable = false, length = 10)
    private String format;

    /**
     * 提交时间
     */
    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    /**
     * 创建前回调
     */
    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }

    public String getJsonData() {
        return jsonData;
    }

    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
