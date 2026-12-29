package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户对象实体类
 * @author dbh
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_user")
@AllArgsConstructor
@NoArgsConstructor
public class SysUser extends BaseEntity<Long,SysUser> {


    /**
     * 用户名
     */
    @TableField(value = "user_name")
    private String userName;
    /**
     * 密码 md5加密
     */
    private String password;
    /**
     * MD5密码盐值
     */
    private String salt;
    /**
     * 用户姓名
     */
    @TableField(value = "real_name")
    private String realName;

    /**
     * 用户组织
     */
    @TableField(value = "org_id")
    private Long orgId;

    /**
     * 工作组
     */
    @TableField(value = "group_id")
    private Long groupId;

    /**
     * 部门编码
     */
    @TableField(value = "org_code")
    private String orgCode;

    /**
     * 所属职位
     */
    @TableField(value = "post_id")
    private Long postId;


    /**
     * 性别
     */
    private Integer gender;
    /**
     * 手机
     */
    //脱敏处理
//    @Desensitize(rule = DesensitizeRuleEnum.MOBILE_PHONE)
    private String phone;
    /**
     * 邮箱
     */
    //邮箱脱敏
//    @Desensitize(rule = DesensitizeRuleEnum.EMAIL)
    private String email;
    /**
     * 住址
     */
    private String address;
    /**
     * 描述信息
     */
    private String description;
    /**
     * 用户区域权限
     */
    @TableField(value = "precinct_rights")
    private String precinctRights;
    /**
     * 用户状态 : 用户状态, 0禁用 1正常 2删除
     */
    private Integer status = 1;
    /**
    最后一次登录时间
     */
    @TableField(value = "last_login_time")
    private Date lastLoginTime;
    /**
    头像
     */
    private String avatar;
    /**
     * 身份（0普通成员 1上级）
     */
    @TableField(value = "user_identity")
    private Integer userIdentity = 0;
    /**
     * 是否是租户管理员（0：否  1：是）
     */
    @TableField(value = "is_tenant_admin")
    private Integer isTenantAdmin = 0;

    ///////////////////////临时接收数据参数字段//////////////////////
    //组织名称
    @TableField(exist = false)
    private String orgName;
    //角色名称
    @TableField(exist = false)
    private String roleName;
    @TableField(exist = false)
    private String uuid;
    /**
     * 查询开始时间
     */
    @TableField(exist = false)
    private Date sTime;
    /**
     * 查询结束时间
     */
    @TableField(exist = false)
    private Date eTime;

    /**
     * 多个条件组合情况
     */
    @TableField(exist = false)
    private String queryParam;
    /**
     * 数据角色id-数据权限集合
     */
    @TableField(exist = false)
    private Map<Long, String> dataRules;
    /**
     * 角色ID集合 ,必须用String 类型，否则会引起精度丢失
     */
    @TableField(exist = false)
    private List<String> roleIds;
    /**
     * 角色集合
     */
    @TableField(exist = false)
    private List<String> roleList;
    /**
     * 权限标志集合
     */
    @TableField(exist = false)
    List<String> permissionList;
    /**
     * 菜单集合列表
     */
    @TableField(exist = false)
    private List<SysPermission> menuList;
    /**
     * 内置组件集合
     */
    @TableField(exist = false)
    private List<TemplateNodeDto> componentList;
}
