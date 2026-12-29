package com.ikas.ai.common.model.base;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PageInfo implements Serializable {

    /**
     * 每页显示条数
     */
    private Integer pageSize = 10;
    //每页显示条数
    private Integer size = 10;

    /**
     * 分页页码
     */
    private Integer pageNum = 1;
    //分页页码
    private Integer page = 1;
    /**
     * 总条数
     */
    private Integer total;

    /**
     * TODO
     */
    private boolean countTotal;

    /**
     * 排序
     */
    private String orderBy;

    @Override
    public String toString() {
        return "PageInfo{" +
                "pageSize=" + pageSize +
                ", pageNo=" + pageNum +
                ", total=" + total +
                '}';
    }

}