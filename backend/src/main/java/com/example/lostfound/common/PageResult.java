package com.example.lostfound.common;

import lombok.Data;
import java.util.List;

/**
 * 分页返回结果
 */
@Data
public class PageResult<T> {
    private Long total;
    private Long page;
    private Long pageSize;
    private List<T> records;

    public static <T> PageResult<T> of(Long total, Long page, Long pageSize, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setPage(page);
        result.setPageSize(pageSize);
        result.setRecords(records);
        return result;
    }
}
