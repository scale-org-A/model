package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName("t_sys_gateway_route")
@AllArgsConstructor
@NoArgsConstructor
public class SysGatewayRoute extends BaseEntity<Long,SysGatewayRoute> {

    /**routerKEy*/
    @TableField(value = "router_id")
    private String routerId;

    /**服务名*/
    private String name;

    /**服务地址*/
    private String uri;

    /**
     * 断言配置
     */
    private String predicates;

    /**
     * 过滤配置
     */
    private String filters;

    /**是否重试0-否 1-是*/
    private Integer retryable;

    /**是否忽略前缀0-否 1-是*/
    @TableField(value = "strip_prefix")
    private Integer stripPrefix;

    /**是否为保留数据:0-否 1-是*/
    private Integer persistable;

    /**是否在接口文档中展示:0-否 1-是*/
    @TableField(value = "show_api")
    private Integer showApi;

    /**状态 1有效 0无效*/
    private Integer status;

    /**所属部门*/
    @TableField(value = "sys_org_code")
    private String sysOrgCode;

}
