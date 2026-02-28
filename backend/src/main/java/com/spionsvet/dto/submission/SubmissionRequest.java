package com.spionsvet.dto.submission;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 提交请求 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class SubmissionRequest {

    @NotBlank(message = "购物清单 ID 不能为空")
    private String shoppingListId;

    @NotBlank(message = "提交名称不能为空")
    @Pattern(regexp = "^[\\s\\S]{1,200}$", message = "提交名称长度必须在 1-200 个字符之间")
    private String submissionName;

    @NotBlank(message = "文件格式不能为空")
    @Pattern(regexp = "^(EXCEL|CSV)$", message = "文件格式必须是 EXCEL 或 CSV")
    private String format;

    public SubmissionRequest() {
    }

    public SubmissionRequest(String shoppingListId, String submissionName, String format) {
        this.shoppingListId = shoppingListId;
        this.submissionName = submissionName;
        this.format = format;
    }

    public Long getShoppingListId() {
        return Long.parseLong(shoppingListId);
    }

    public void setShoppingListId(String shoppingListId) {
        this.shoppingListId = shoppingListId;
    }

    public String getSubmissionName() {
        return submissionName;
    }

    public void setSubmissionName(String submissionName) {
        this.submissionName = submissionName;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}
