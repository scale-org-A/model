package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import java.util.Date;

/**
 * @Description: 流程简要信息
 * @Author: qi.yilai
 * @Date: 2023/10/25 17:48
 * @Version: 1.0.0
 **/
@Data
public class ModelProcDefSimplyDTO {

    private Long id;

    private String name;

    private Date createTime;

    private Date updateTime;
}
