package com.example.computerscience.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 通用分页响应对象
 * 用于替代Spring Data JPA的Page对象，解决Redis序列化问题
 */
public class PageResponse<T> implements Serializable {
    private List<T> content;
    private long totalElements;
    private int totalPages;
    private int number; // 当前页码
    private int size; // 每页大小

    public PageResponse() {
    }

    public PageResponse(List<T> content, long totalElements, int totalPages, int number, int size) {
        this.content = content;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.number = number;
        this.size = size;
    }

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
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

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
