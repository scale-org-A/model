package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@Accessors(chain = true)
@TableName(value = "t_sys_dict")
@AllArgsConstructor
@NoArgsConstructor
public class SysDict extends BaseEntity<String,SysDict> {

    /**
     * 编码
     */
    private String code;
    /**
     * 名称
     */
    private String name;
    /**
     * 字典说明
     */
    private String remark;

}
