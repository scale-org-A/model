package com.ikas.ai.server.module.flow.dto;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;

/**
 * @Description: 流程发布相关DTO
 * @Author: qi.yilai
 * @Date: 2022/11/1 11:46
 * @Version: 1.0.0
 **/
@Data
public class ModelProcPublishDTO {

    // 工程id
    private Long projectId;

    // 工程名称
    private String projectName;

    // 流程id
    private Long procDefId;

    //流程名称
    private String procDefName;

    // 应用名称
    private String appName;

    // 应用描述
    private String appDesc;

    private PublishAppType type;

    private SysUser user;

    private JSONObject flowResource;

    private String mode;

    private String calcType;

    private ModelProcDefVersionDTO modelProcDefVersionDTO;

    private Date createTime;
}
