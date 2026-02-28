package com.spionsvet.dto;

import java.util.List;

/**
 * 分页响应 DTO
 * 兼容 Spring Page 格式
 *
 * @param <T> 分页数据类型
 * @author SpionSvet Team
 * @version 1.0.0
 */
public class PaginationResponse<T> {

    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean empty;

    // 兼容性字段（旧格式）
    private List<T> items;
    private PaginationMeta pagination;

    public PaginationResponse() {
    }

    /**
     * 创建分页响应（兼容格式）
     */
    public static <T> PaginationResponse<T> of(List<T> items, int page, int size, long total) {
        PaginationResponse<T> response = new PaginationResponse<>();
        response.content = items;
        response.items = items; // 兼容旧格式
        response.pageNumber = page;
        response.pageSize = size;
        response.totalElements = total;
        response.totalPages = (int) Math.ceil((double) total / size);
        response.first = page == 0;
        response.last = (page + 1) * size >= total;
        response.empty = items.isEmpty();

        // 旧的分页格式
        PaginationMeta meta = new PaginationMeta(page, size, total);
        response.pagination = meta;

        return response;
    }

    // Getters and Setters
    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
        this.items = content; // 同步更新
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    // 旧格式兼容
    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
        this.content = items; // 同步更新
    }

    public PaginationMeta getPagination() {
        return pagination;
    }

    public void setPagination(PaginationMeta pagination) {
        this.pagination = pagination;
    }

    /**
     * 分页元数据（旧格式）
     */
    public static class PaginationMeta {
        private int page;
        private int size;
        private long total;
        private int totalPages;

        public PaginationMeta() {
        }

        public PaginationMeta(int page, int size, long total) {
            this.page = page;
            this.size = size;
            this.total = total;
            this.totalPages = (int) Math.ceil((double) total / size);
        }

        // Getters and Setters
        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }
    }
}
