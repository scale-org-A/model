package com.ikas.ai.framework.model;

import lombok.Data;

/**
 * @Description: 节点配置
 * @Author: qi.yilai
 * @Date: 2022/8/22 13:46
 * @Version: 1.0.0
 **/
@Data
public class NodeConfig {

    private String paramName;

    private Long paramIndex;

    private String paramValue;
}
