package com.example.practice.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "通用分页响应对象")
public class PageResult<T> {
    @Schema(description = "符合条件的总记录数", example = "15")
    private long total;
    @Schema(description = "当前页码", example = "1")
    private int pageNum;
    @Schema(description = "每页条数", example = "10")
    private int pageSize;
    @Schema(description = "当前页数据列表")
    private List<T> list;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public PageResult() {}

    public PageResult(long total, int pageNum, int pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
    }
}
