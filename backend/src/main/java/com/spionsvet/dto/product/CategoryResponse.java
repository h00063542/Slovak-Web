package com.spionsvet.dto.product;

import com.spionsvet.service.ProductService;

import java.util.List;
import java.util.Map;

/**
 * 分类响应 DTO
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class CategoryResponse {

    private String path;
    private String nameSk;
    private String nameCn;
    private String displayName;
    private List<CategoryPathItem> fullPath;

    public CategoryResponse() {
    }

    /**
     * 从服务层 CategoryInfo 创建响应 DTO
     */
    public static CategoryResponse fromInfo(ProductService.CategoryInfo info) {
        CategoryResponse response = new CategoryResponse();
        response.setPath(info.path);
        response.setNameSk(info.nameSk);
        response.setNameCn(info.nameCn);

        // 构建显示名称
        if (info.nameCn != null && !info.nameCn.isEmpty()) {
            response.setDisplayName(info.nameSk + " (" + info.nameCn + ")");
        } else {
            response.setDisplayName(info.nameSk);
        }

        // 转换完整路径
        if (info.fullPath != null) {
            List<CategoryPathItem> pathItems = info.fullPath.stream()
                    .map(map -> new CategoryPathItem(map.get("sk"), map.get("cn")))
                    .toList();
            response.setFullPath(pathItems);
        }

        return response;
    }

    // =============================================================================
    // Getters and Setters
    // =============================================================================

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getNameSk() {
        return nameSk;
    }

    public void setNameSk(String nameSk) {
        this.nameSk = nameSk;
    }

    public String getNameCn() {
        return nameCn;
    }

    public void setNameCn(String nameCn) {
        this.nameCn = nameCn;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<CategoryPathItem> getFullPath() {
        return fullPath;
    }

    public void setFullPath(List<CategoryPathItem> fullPath) {
        this.fullPath = fullPath;
    }

    /**
     * 分类路径项
     */
    public static class CategoryPathItem {
        private final String sk;
        private final String cn;

        public CategoryPathItem(String sk, String cn) {
            this.sk = sk;
            this.cn = cn;
        }

        public String getSk() {
            return sk;
        }

        public String getCn() {
            return cn;
        }
    }
}
