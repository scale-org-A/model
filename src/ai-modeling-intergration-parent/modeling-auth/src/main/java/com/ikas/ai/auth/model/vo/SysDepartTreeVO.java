package com.ikas.ai.auth.model.vo;


import com.ikas.ai.common.model.SysDepart;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 部门表 存储树结构数据的实体类
 * <p>
 * @Author dbh
 */
@Data
@Builder
@Accessors(chain = true)
@SuppressWarnings("all")
public class SysDepartTreeVO {

    private Long id;
    /** 对应SysDepart中的id字段,前端数据树中的key*/
    private String key;
    /** 对应SysDepart中的id字段,前端数据树中的value*/
    private String value;
    /** 对应depart_name字段,前端数据树中的title*/
    private String title;
    // 是否是叶子节点
    private boolean isLeaf;
    //父级id
    private Long parentId;
    //部门名称
    private String departName;
    //排序
    private Integer departOrder;
    //描述信息
    private String description;
    //组织编码
    private String orgCode;
    //电话
    private String mobile;
    //传真
    private String fax;
    //地址
    private String address;
    //状态
    private Integer status;
    //是否是组织结构
    private Boolean isDepart = true;
    //负责人id
    private Long directorUserId;
    //负责人姓名
    private String directorUser;
    //子部门
    private List<SysDepartTreeVO> children = new ArrayList<>();


    /**
     * 将SysDepart对象转换成SysDepartTreeModel对象
     * @param sysDepart
     */
   public SysDepartTreeVO setSysDepartTreeModel(SysDepart sysDepart) {
        this.key = sysDepart.getId() + "";
        this.value = sysDepart.getId() + "";
        this.title = sysDepart.getDepartName();
        this.id = sysDepart.getId();
        this.parentId = sysDepart.getParentId();
        this.departName = sysDepart.getDepartName();
        this.departOrder = sysDepart.getDepartOrder();
        this.orgCode = sysDepart.getOrgCode();
        this.mobile = sysDepart.getMobile();
        this.fax = sysDepart.getFax();
        this.address = sysDepart.getAddress();
        this.status = sysDepart.getStatus();
        this.directorUserId = sysDepart.getDirectorUser();
        this.isDepart = sysDepart.getIsDepart();
        this.description = sysDepart.getRemark();
        return this;
    }

    public void setChildren(List<SysDepartTreeVO> children) {
        if (children == null){
            this.isLeaf = true;
        }
        this.children = children;
    }

    /**
     * 重写equals方法
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
			return true;
		}
        if (o == null || getClass() != o.getClass()) {
			return false;
		}
        SysDepartTreeVO model = (SysDepartTreeVO) o;
        return Objects.equals(id, model.id) &&
                Objects.equals(parentId, model.parentId) &&
                Objects.equals(departName, model.departName) &&
                Objects.equals(departOrder, model.departOrder) &&
                Objects.equals(description, model.description) &&
                Objects.equals(orgCode, model.orgCode) &&
                Objects.equals(mobile, model.mobile) &&
                Objects.equals(fax, model.fax) &&
                Objects.equals(address, model.address) &&
                Objects.equals(status, model.status) &&
                Objects.equals(children, model.children);
    }
    


}
