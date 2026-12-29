package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.google.common.base.Objects;
import com.ikas.ai.common.model.base.BaseEntity;
import com.tangzc.mpe.bind.metadata.annotation.BindField;
import com.tangzc.mpe.bind.metadata.annotation.JoinCondition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 部门表
 * @author dbh
 * @Since  2019-01-22
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_depart")
@AllArgsConstructor
@NoArgsConstructor
public class SysDepart extends BaseEntity<Long,SysDepart> {


	/**父机构ID*/
	@TableField(value = "parent_id")
	@NotNull(message = "父级ID必填")
	private Long parentId;
	/**机构/部门名称*/
	@TableField(value = "depart_name")
	@NotBlank(message = "部门名称必填")
	private String departName;
	/**机构编码*/
	@TableField(value = "org_code")
	//@NotBlank(message = "部门编码必填")
	private String orgCode;
	/**手机号*/
	private String mobile;
	/**传真*/
	private String fax;
	/**地址*/
	private String address;
	/**备注*/
	/**状态（1启用，0不启用）*/
	private Integer status;
	/**
	 * 负责人用户ID
	 */
	@TableField(value = "director_user")
	private Long directorUser;
	/**排序*/
	@TableField(value = "depart_order")
	private Integer departOrder;
	//备注信息
	private String remark;
	//部门负责人姓名
	@TableField(exist = false)
	@BindField(entity = SysUser.class,field = "realName",conditions = @JoinCondition(selfField = "directorUser",joinField = "id"))
	private String directorUserName;
	/**部门负责人的ids*/
	@TableField(exist = false)
	private String directorUserIds;
    /**旧的部门负责人的ids(用于比较删除和新增)*/
	@TableField(exist = false)
    private String oldDirectorUserIds;
	//是否是组织结构 默认是true
	@TableField(exist = false)
	@Builder.Default private Boolean isDepart = true;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		if (!super.equals(o)) return false;
		SysDepart sysDepart = (SysDepart) o;
		return Objects.equal(id, sysDepart.id) && com.google.common.base.Objects.equal(departName, sysDepart.departName) && com.google.common.base.Objects.equal(orgCode, sysDepart.orgCode) && com.google.common.base.Objects.equal(status, sysDepart.status);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(super.hashCode(), id, departName, orgCode, status);
	}
}
