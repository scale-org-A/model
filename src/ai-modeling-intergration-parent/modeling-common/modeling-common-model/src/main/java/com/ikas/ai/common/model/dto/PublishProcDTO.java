package com.ikas.ai.common.model.dto;

import com.ikas.ai.common.model.NodeConfig;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 发布流程DTO
 * @Author: qi.yilai
 * @Date: 2023/2/17 18:10
 * @Version: 1.0.0
 **/
@Data
public class PublishProcDTO {

    private Map<String, Object> flowParams;

    //key nodeId
    //inputNode config值 替换
    private Map<Long, List<NodeConfig>> replaceNodeConfigs;

    private Long userId;

    private String mode;

    private String jsonConfig;

    private String calcType;
}
