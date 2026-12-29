package com.ikas.ai.common.model.dto;

import lombok.Data;

/**
 * @Description: 查询数据源数据
 * @Author: qi.yilai
 * @Date: 2023/9/12 17:39
 * @Version: 1.0.0
 **/
@Data
public class DbQueryDataDTO {

    private String sqlQuery;

    /**
     * 每页显示条数
     */
    private Integer pageSize = 10;

    /**
     * 页数
     */
    private Integer page = 1;

    /**
     * 查询数据总量
     */
    private Integer dataTotal;
}
