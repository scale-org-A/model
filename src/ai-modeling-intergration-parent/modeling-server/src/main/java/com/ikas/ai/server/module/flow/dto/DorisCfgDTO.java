package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * @Description: doris配置DTO
 *
 * @Author: qi.yilai
 * @Date: 2023/2/13 16:25
 * @Version: 1.0.0
 **/
@Data
public class DorisCfgDTO {

    private Long modelProcDefId;

    private String dorisIp;

    private Integer queryPort;

    private String userName;

    private String password;

    private String databaseName;

    private String sqlStatement;

    /**
     * 前置节点的运行时流程参数
     */
    private JSONObject runtimeFlowParam;
}
