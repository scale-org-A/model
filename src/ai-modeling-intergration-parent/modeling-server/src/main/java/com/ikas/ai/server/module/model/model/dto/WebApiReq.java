package com.ikas.ai.server.module.model.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class WebApiReq {

    /**
     * start: 启动应用, status: 查询应用状态, stop: 停止应用
     */
    String method;


    /**
     * 传递的数据 同步输入参数
     */
    JSONObject data;

    /**
     * 流程参数
     */
    JSONObject flowParams;

    String appId;

    String flowInstanceId;

    Long userId;

    String ip;

    String token;

    Long tenantId;
}
