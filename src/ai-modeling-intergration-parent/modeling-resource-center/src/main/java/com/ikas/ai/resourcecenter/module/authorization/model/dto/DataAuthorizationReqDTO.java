package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class DataAuthorizationReqDTO implements Serializable {
    private Long id;
    //模型类型
    @NotBlank(message = "类型必填")
    private String type;
    //数据源id
    @NotNull(message = "主键必需")
    private Long objectId;
    //授权为公共
    private Boolean isPublic = false;
    //授权对象集合
    private List<AuthorizationCommonReqDTO> list;

}
