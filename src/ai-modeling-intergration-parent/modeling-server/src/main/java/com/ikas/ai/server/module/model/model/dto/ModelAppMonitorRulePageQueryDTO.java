package com.ikas.ai.server.module.model.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ikas.ai.server.module.model.enums.BindParamEnum;
import com.ikas.ai.server.module.model.enums.BindTypeEnum;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class ModelAppMonitorRulePageQueryDTO {

    private Long id;

    /**
     * 规则编码
     */
    private String ruleNo;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 阈值规则说明
     */
    private String ruleDesc;

    /**
     * 关联对象
     */
    private BindTypeEnum bindType;

    /**
     * 关联参数名称
     */
    private BindParamEnum bindParamName;

    /**
     * 关联租户id
     */
    private Long bindTenantId;

    /**
     * 是否启用 0未启用 1启用
     */
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

}
