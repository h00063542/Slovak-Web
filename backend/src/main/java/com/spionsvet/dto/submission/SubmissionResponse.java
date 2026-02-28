package com.spionsvet.dto.submission;

/**
 * 提交响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class SubmissionResponse {

    private final String referenceId;
    private final String downloadUrl;

    public SubmissionResponse(String referenceId, String downloadUrl) {
        this.referenceId = referenceId;
        this.downloadUrl = downloadUrl;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }
}
