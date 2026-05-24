package com.revature.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * DTO that mirrors the original {@code Page<E>} util class so that
 * paginated API responses keep the same JSON shape:
 * <pre>
 * {
 *   "pageNumber"   : 1,
 *   "pageSize"     : 10,
 *   "totalPages"   : 3,
 *   "totalElements": 25,
 *   "items"        : [ ... ]
 * }
 * </pre>
 *
 * Spring's own {@link Page} uses 0-based page numbers internally;
 * this class converts to the 1-based numbering the original used.
 */
public class PageResponse<T> {

    private int pageNumber;
    private int pageSize;
    private int totalPages;
    private long totalElements;
    private List<T> items;

    /** Build from a Spring Data {@link Page}. */
    public static <T> PageResponse<T> from(Page<T> springPage) {
        PageResponse<T> response = new PageResponse<>();
        response.pageNumber   = springPage.getNumber() + 1;   // 0-based → 1-based
        response.pageSize     = springPage.getSize();
        response.totalPages   = springPage.getTotalPages();
        response.totalElements = springPage.getTotalElements();
        response.items        = springPage.getContent();
        return response;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int getPageNumber()    { return pageNumber; }
    public int getPageSize()      { return pageSize; }
    public int getTotalPages()    { return totalPages; }
    public long getTotalElements(){ return totalElements; }
    public List<T> getItems()     { return items; }
}
