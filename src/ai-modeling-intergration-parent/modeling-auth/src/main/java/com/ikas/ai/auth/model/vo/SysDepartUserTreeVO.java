package com.ikas.ai.auth.model.vo;


import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.common.model.SysUser;
import com.tangzc.mpe.bind.metadata.annotation.BindField;
import com.tangzc.mpe.bind.metadata.annotation.JoinCondition;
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
public class SysDepartUserTreeVO {

    private Long id;
    /** 对应SysDepart中的id字段,前端数据树中的key*/
    private String key;

    /** 对应SysDepart中的id字段,前端数据树中的value*/
    private String value;

    /** 对应depart_name字段,前端数据树中的title*/
    private String title;

    //是否叶子节点
    private boolean isLeaf;

    private Long parentId;

    private String departName;

    private Integer departOrder;

    private String description;
    
    private String orgCode;

    private String mobile;

    private String fax;

    private String address;

    private Integer status;
    //是否是组织结构 默认是true
    @Builder.Default private Boolean isDepart = true;

    //负责人
    private Long directorUserId;

    @BindField(entity = SysUser.class,field = "realName",conditions = @JoinCondition(selfField = "directorUserId",joinField = "id"))
    private String directorUser;
    //子菜单集合
    private List<SysDepartUserTreeVO> children = new ArrayList<>();
    //用户集合
    private List<SysDepartUserTreeVO> userList = new ArrayList<>();
    /**
     * 将SysDepart对象转换成SysDepartTreeModel对象
     * @param sysDepart
     */
   public SysDepartUserTreeVO setSysDepartTreeModel(SysDepart sysDepart) {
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
        return this;
    }

    public void setChildren(List<SysDepartUserTreeVO> children) {
        if (children == null){
            this.isLeaf=true;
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
        SysDepartUserTreeVO model = (SysDepartUserTreeVO) o;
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
