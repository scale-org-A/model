package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @Description: 查询数据源数据
 * @Author: qi.yilai
 * @Date: 2023/9/12 17:39
 * @Version: 1.0.0
 **/
@Data
public class DataSourceQueryDataDTO {

    /**
     * 数据源id
     */
    private Long sourceId;

    /**
     * 流程id
     */
    private Long modelProcDefId;

    /**
     * sql语句
     */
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
     * 前置节点的运行时流程参数
     */
    private JSONObject runtimeFlowParam;
}
