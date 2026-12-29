package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 字典项管理
 * @author dbh
 */
@Data
@Builder
@Accessors(chain = true)
@TableName(value = "t_sys_dict_item")
@AllArgsConstructor
@NoArgsConstructor
public class SysDictItem implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    @TableField(value = "dict_id")
    private String dictId;
    @TableField(value = "item_text")
    private String itemText;
    @TableField(value = "item_value")
    private String  itemValue;
    //描述信息
    private String  description;
    //排序
    @TableField(value = "sort_order")
    private Integer sortOrder;
    //状态 1启用 0禁用
    private Integer status = 1;
    @TableField(value = "create_by")
    private String createBy;
    @TableField(value = "create_time")
    private Date createTime;
    @TableField(value = "update_by")
    private String updateBy;
    @TableField(value = "update_time")
    private Date updateTime;

}
