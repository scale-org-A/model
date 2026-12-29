package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

/**
 * @Description: 分类字典
 * @Author: dbh
 * @Date:   2023-05-29
 * @Version: V1.0
 */
@Data
@TableName("t_sys_category")
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class SysCategory extends BaseEntity<Long,SysCategory> implements Comparable<SysCategory>{
    private static final long serialVersionUID = 1L;
    
	/**父级节点*/
	private java.lang.String pid;
	/**类型名称*/
	@Excel(name = "类型名称", width = 15)
	private java.lang.String name;
	/**类型编码*/
	@Excel(name = "类型编码", width = 15)
	private java.lang.String code;
	/**所属部门*/
	private java.lang.String sysOrgCode;
	/**是否有子节点*/
	@Excel(name = "是否有子节点(1:有)", width = 15)
	private java.lang.String hasChild;

	@Override
	public int compareTo(SysCategory o) {
		//比较条件我们定的是按照code的长度升序
		// <0：当前对象比传入对象小。
		// =0：当前对象等于传入对象。
		// >0：当前对象比传入对象大。
		int	 s = this.code.length() - o.code.length();
		return s;
	}
	@Override
	public String toString() {
		return "SysCategory [code=" + code + ", name=" + name + "]";
	}

}
