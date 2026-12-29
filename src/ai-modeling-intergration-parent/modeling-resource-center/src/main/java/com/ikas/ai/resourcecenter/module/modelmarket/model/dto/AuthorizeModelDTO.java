package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;

import lombok.Data;

import java.util.Date;

/**
 * @Classname AuthorizeModelDTO
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/8/21 10:16
 * @Created by chen.junhong
 */
@Data
public class AuthorizeModelDTO {

    /**
     * 工作组id
     */
    private Long groupId;

    /**
     * 模型id
     */
    private Long modelId;

    //创建时间
    private Date createTime;


}
