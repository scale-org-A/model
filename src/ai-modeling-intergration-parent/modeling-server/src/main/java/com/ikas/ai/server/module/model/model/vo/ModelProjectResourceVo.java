package com.ikas.ai.server.module.model.model.vo;

import lombok.Data;

/**
 * @Description: 工程资源
 * @Author: qi.yilai
 * @Date: 2023/11/24 15:08
 * @Version: 1.0.0
 **/
@Data
public class ModelProjectResourceVo {

    private Long tenantId;

    private Long projectId;

    private Long memoryMB;

    private Long cores;

    private ResourceItemVo local;
    
    private ResourceItemVo cluster;

    @Data
    public static class ResourceItemVo {
        private Long memoryMB;

        private Long cores;
    }
}
