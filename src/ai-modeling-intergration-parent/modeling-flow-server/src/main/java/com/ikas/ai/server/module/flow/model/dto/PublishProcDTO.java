package com.ikas.ai.server.module.flow.model.dto;

import com.ikas.ai.server.module.flow.model.NodeConfig;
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

    private Map<Long, List<NodeConfig>> replaceNodeConfigs;

    private Long userId;

    private String mode;

    private String jsonConfig;

    private String calcType;

}
