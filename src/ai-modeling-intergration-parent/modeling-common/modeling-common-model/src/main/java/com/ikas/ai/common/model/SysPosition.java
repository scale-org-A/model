package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.tangzc.mpe.bind.metadata.annotation.BindField;
import com.tangzc.mpe.bind.metadata.annotation.JoinCondition;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

/**
 * @Description: 职务表
 * @Author: dbh
 */
@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_sys_position")
@AllArgsConstructor
@NoArgsConstructor
public class SysPosition extends BaseEntity<Long,SysPosition> {


    /**
     * 职务编码
     */
    @TableField(value = "code", insertStrategy = FieldStrategy.NOT_EMPTY)
    private String code;
    /**
     * 职务名称
     */
    @TableField(value = "name", insertStrategy = FieldStrategy.NOT_EMPTY)
    private String name;
    /**
     * 职级
     */
    @TableField(value = "post_rank", insertStrategy = FieldStrategy.NOT_EMPTY)
    @BindField(entity = SysPositionLevel.class,field = "name",conditions = @JoinCondition(selfField = "postRank",joinField = "id"))
    private String postRank;
    /**
     * 组织机构编码
     */
    @TableField(value = "org_id", insertStrategy = FieldStrategy.NOT_EMPTY)
    private String orgId;
    /**
     * 部门名称
     */
    @TableField(exist = false)
    @BindField(entity = SysDepart.class, field = "departName", conditions = @JoinCondition(selfField = "orgId",joinField = "id"))
    private String orgName;
    /**
     * 岗位状态
     */
    private Integer status;
    /**
     * 排序
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;


}
