package com.ikas.ai.resourcecenter.module.authorization.model.vo;


import lombok.Data;

import java.io.Serializable;


/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表实体类
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Data
public class AuthorizationVO implements Serializable {
    private Long id;
    //授权类型: datasource, model, component, dataset, template
    private String type;
    //对象主键id (包括datasource, model, component)
    private Long objectId;
    //是否为公共授权
    private Boolean isPublic;
}

