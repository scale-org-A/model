package com.ikas.ai.common.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.Date;

/**
 * @author: xu.yi
 * @create time: 2023/11/28
 * @Description: TODO
 */
@Data
public class ModelProcDefDto {
    private Long id;

    private String name;

    private Long modelProjectId;

    private String content;

    private Long currentProcInstanceId;

    private JSONObject flowResource;

    private String mode;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long tenantId;
}