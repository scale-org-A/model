package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @Classname ModelAuthorizeRangeDTO
 * @Description 模型授权范围
 * @Version 1.0.0
 * @Date 2023/7/13 11:31
 * @Created by chen.junhong
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ModelAuthorizeRangeDTO {

    /**
     * 授权范围类型 -1:公共授权, 0：用户授权,1:工作组授权，2：组织授权，3：角色授权
     */
    private Integer type;

    /**
     * 根据授权范围，对应具体的id
     */
    private Long id;

    /**
     * 根据type显示具体授权的名称
     */
    private String name;

}
