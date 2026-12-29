package com.ikas.ai.server.module.model.model.vo;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author tang.xuandong
 * @version 1.0.0
 * @date 2023/8/14 11:08
 */
@Getter
@Setter
public class ModelAppResourceVo {

    private Long appId;

    private String appName;

    private Long memoryMB;

    private String cores;

    private String type;

    private Long projectId;

    private Long flowId;

    private Long objectId;

    private Long diskMB;

    private Integer qps;
    //告警级别
    private String level;

    private ResourceItemVo local;

    private ResourceItemVo cluster;

    @Data
    public static class ResourceItemVo {
        private Long memoryMB;

        private Long cores;
    }

    public void setAppName(String appName){
        this.appName = appName;
        String[] s = appName.split("_");
        if( s.length ==3 ){
            this.projectId = Long.valueOf(s[0]);
            this.flowId = Long.valueOf(s[1]);
            this.objectId = Long.valueOf(s[2]);
        }
    }
}
