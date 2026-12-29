package com.ikas.ai.server.module.model.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class WebApiResp {
    /**
     * 同步输出参数
     */
    JSONObject data;
}
