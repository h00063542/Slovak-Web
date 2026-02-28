package com.spionsvet.dto.shoppingList;

/**
 * 批量导入结果响应
 */
public class ImportResultResponse {

    private int successCount;
    private int failCount;
    private String failMessages;

    public ImportResultResponse() {}

    public ImportResultResponse(int successCount, int failCount, String failMessages) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.failMessages = failMessages;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public void setFailCount(int failCount) {
        this.failCount = failCount;
    }

    public String getFailMessages() {
        return failMessages;
    }

    public void setFailMessages(String failMessages) {
        this.failMessages = failMessages;
    }
}
