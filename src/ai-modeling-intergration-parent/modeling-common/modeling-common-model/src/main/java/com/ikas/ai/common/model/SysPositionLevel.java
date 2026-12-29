package com.ikas.ai.common.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Builder
@Accessors(chain = true)
@TableName("t_sys_position_level")
public class SysPositionLevel extends Model<SysPositionLevel> {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String type;

    @TableField(value = "type_cn")
    private String typeCN;
    //名称
    private String name;
    //级别
    private String level;

    @TableField(value = "tenant_id")
    private String tenantId;
}
