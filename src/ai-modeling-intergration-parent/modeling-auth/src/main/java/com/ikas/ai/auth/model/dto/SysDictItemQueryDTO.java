package com.ikas.ai.auth.model.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

import java.io.Serializable;

@Data
public class SysDictItemQueryDTO implements Serializable {

    private Long id;
    @NotBlank(message = "字典id不能为空")
    private String dictId;
    //字典项名称
    private String itemText;
    //字典项值
    private String  itemValue;
    //描述信息
    private String  description;
    //排序
    private Integer sortOrder;
    //状态 1启用 0禁用
    private Integer status = 1;


}
