package com.ikas.ai.server.module.model.model.dto;

import jnr.ffi.annotations.In;
import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2023/10/25 11:10
 */
@Data
public class BusinessSystemPageDto {
    private String name;
    /**
     * 根据什么排序：name or updateTime
     */
    private String orderByProp;
    /**
     * 排序方式：升序asc，降序desc
     */
    private String sortMode;
    private Integer pageNum;
    private Integer pageSize;
}
