package com.ikas.ai.server.module.model.model.vo;

import lombok.Data;

/**
 * @Description: 租户资源
 * @Author: qi.yilai
 * @Date: 2023/11/24 15:08
 * @Version: 1.0.0
 **/
@Data
public class ModelTenantResourceVo {

    private Long tenantId;

    // 租户的总资源使用量，包括dirver和executor
    private Long cores;

    private Long memoryMB;

    // 对应的是driver的资源使用量部分
    private ResourceItemVo local;

    // 对应的是executor的资源使用量部分
    private ResourceItemVo cluster;

    @Data
    public static class ResourceItemVo {
        private Long memoryMB;

        private Long cores;

        public ResourceItemVo() {
            this.memoryMB = 0L;
            this.cores = 0L;
        }
    }

    public ModelTenantResourceVo(Long tenantId) {
        this.tenantId = tenantId;
        this.cores = 0L;
        this.memoryMB = 0L;
        this.local = new ResourceItemVo();
        local.setMemoryMB(0L);
        local.setCores(0L);
        this.cluster = new ResourceItemVo();
        cluster.setMemoryMB(0L);
        cluster.setCores(0L);
    }

    public ModelTenantResourceVo() {
        this.tenantId = 0l;
        this.cores = 0L;
        this.memoryMB = 0L;
        this.local = new ResourceItemVo();
        local.setMemoryMB(0L);
        local.setCores(0L);
        this.cluster = new ResourceItemVo();
        cluster.setMemoryMB(0L);
        cluster.setCores(0L);
    }
}
