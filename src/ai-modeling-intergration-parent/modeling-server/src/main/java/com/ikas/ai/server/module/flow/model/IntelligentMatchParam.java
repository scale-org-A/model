package com.ikas.ai.server.module.flow.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * TdEngine智能匹配请求参数
 *
 * @author tang.xuandong
 * @version 1.0.0
 * @date 2025/2/20 13:49
 */
@Data
public class IntelligentMatchParam implements Serializable {

    // 数据库链接配置信息
    @NotNull(message = "参数必填")
    private JSONObject config;

    // 标签名
    @NotNull(message = "参数必填")
    private String tagName;

    // 字段名
    @NotNull(message = "参数必填")
    private List<String> fieldNames;
}
