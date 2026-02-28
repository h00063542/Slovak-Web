package com.spionsvet.dto.submission;

import java.util.List;
import java.util.Map;

/**
 * 提交数据 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public record SubmissionData(
        String referenceId,
        String name,
        String submittedAt,
        Long userId,
        String userName,
        List<SubmissionItem> items
) {
    /**
     * 提交项目
     */
    public record SubmissionItem(
            Long productId,
            String nameSk,
            String nameCn,
            Object selectedAttributes,
            Integer quantity,
            String notes,
            String productUrl,
            String imageUrl
    ) {
        /**
         * 获取属性字符串
         */
        public String getAttributesString() {
            if (selectedAttributes == null) {
                return "";
            }
            if (selectedAttributes instanceof String) {
                return (String) selectedAttributes;
            }
            if (selectedAttributes instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) selectedAttributes;
                StringBuilder sb = new StringBuilder();
                for (var entry : map.entrySet()) {
                    if (sb.length() > 0) sb.append("; ");
                    sb.append(entry.getKey()).append(": ").append(entry.getValue());
                }
                return sb.toString();
            }
            return selectedAttributes.toString();
        }
    }
}
