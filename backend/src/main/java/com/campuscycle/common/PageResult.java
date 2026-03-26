package com.campuscycle.common;

import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 分页响应结果类
 */
@Data
public class PageResult<T> {
    
    /**
     * 总记录数
     */
    private long total;
    
    /**
     * 总页数
     */
    private int pages;
    
    /**
     * 当前页码
     */
    private int page;
    
    /**
     * 每页记录数
     */
    private int size;
    
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 构造方法
     * @param page Spring Data JPA的Page对象
     */
    public PageResult(Page<T> page) {
        this.total = page.getTotalElements();
        this.pages = page.getTotalPages();
        this.page = page.getNumber() + 1;
        this.size = page.getSize();
        this.list = page.getContent();
    }
    
    /**
     * 构造方法
     * @param total 总记录数
     * @param pages 总页数
     * @param page 当前页码
     * @param size 每页记录数
     * @param list 数据列表
     */
    public PageResult(long total, int pages, int page, int size, List<T> list) {
        this.total = total;
        this.pages = pages;
        this.page = page;
        this.size = size;
        this.list = list;
    }
}