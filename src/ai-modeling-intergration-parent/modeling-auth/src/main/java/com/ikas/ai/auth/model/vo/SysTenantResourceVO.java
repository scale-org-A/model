package com.ikas.ai.auth.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class SysTenantResourceVO implements Serializable {
    private Long id;
    //租户id
    private Long tenantId;
    //资源配置类型， self: 租户本身，app: 应用程序
    private String configType;
    //json配置信息
    private String configJson;
    //json配置里的类型字段
    private String type;
    //创建人
    private String createBy;
    //创建时间
    private Date createTime;
}
