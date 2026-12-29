package com.ikas.ai.auth.model;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.ikas.ai.auth.model.enums.ProcessType;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;


/**
 * 租户初始化过程记录表(SysTenantInitProcess)表实体类
 *
 * @author makejava
 * @since 2023-06-26 17:49:18
 */
@Data
@Builder
@Accessors(chain = true)
@TableName(value = "t_sys_tenant_init_process")
public class SysTenantInitProcess extends Model<SysTenantInitProcess> {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    //租户id
    @TableField(value = "tenant_id")
    private Long tenantId;
    //分类 miniIO, HDFS, RateLimit
    @TableField(value = "process_type")
    private ProcessType processType;
    //过程描述
    @TableField(value = "process_desc")
    private String processDesc;
    //0：失败， 1：成功
    private Integer status;
    //创建人
    @TableField(value = "create_by")
    private String createBy;
    //创建时间
    @TableField(value = "create_time")
    private Date createTime;

}

