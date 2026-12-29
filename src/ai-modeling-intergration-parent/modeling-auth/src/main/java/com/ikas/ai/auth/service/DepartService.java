package com.ikas.ai.auth.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.dto.SysDepartQueryDTO;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.vo.SysDepartTreeVO;
import com.ikas.ai.auth.model.vo.SysDepartUserTreeVO;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.auth.model.vo.DepartIdModel;
import com.ikas.ai.common.model.SysUser;

import java.util.List;

/**
 * <p>
 * 部门表 服务实现类
 * <p>
 * @Author:   dbh
 */
public interface DepartService extends IService<SysDepart>{

    /**
     * 分页查询
     * @param sysDepart
     * @return
     */
    List<SysDepartTreeVO> pageQuery(SysDepartQueryDTO sysDepart);

    /**
     * 查询我的部门信息,并分节点进行显示
     * @param departId 部门id
     * @return
     */
    List<SysDepartTreeVO> queryMyDeptTreeList(Long departId);

    /**
     * 查询所有部门信息,并分节点进行显示
     * @return
     */
    List<SysDepartTreeVO> queryTreeList();

    /**
     * 查下组织集合和人员集合树形列表
     * @return
     */
    List<SysDepartUserTreeVO> queryDepartUserTreeList();


    /**
     * 查询所有部门信息,并分节点进行显示
     * @param ids 多个部门id
     * @return
     */
    List<SysDepartTreeVO> queryTreeList(List<Long> ids);

    /**
     * 查询所有部门DepartId信息,并分节点进行显示
     * @return
     */
    public List<DepartIdModel> queryDepartIdTreeList();

    /**
     * 保存部门数据
     * @param sysDepart
     */
    void saveDepartData(SysDepart sysDepart);

    /**
     * 更新depart数据
     * @param sysDepart
     * @return
     */
    Boolean updateDepartDataById(SysDepart sysDepart);

    void isActive(Long id, Boolean isActive);

    /**
     * 根据关键字搜索相关的部门数据
     * @param keyWord
     * @param myDeptSearch
     * @param departId 多个部门id
     * @return
     */
    List<SysDepartTreeVO> searchByKeyWord(String keyWord, String myDeptSearch, Long departId);

    /**
     * 根据部门id删除并删除其可能存在的子级部门
     * @param id
     * @return
     */
    boolean delete(List<Long> id);

    /**
     * 查询SysDepart集合
     * @param userId
     * @return
     */
	public List<SysDepart> queryUserDeparts(String userId);

    /**
     * 根据用户名查询部门
     *
     * @param username
     * @return
     */
    List<SysDepart> queryDepartsByUsername(String username);

	 /**
     * 根据部门id批量删除并删除其可能存在的子级部门
     * @param ids 多个部门id
     * @return
     */
	void deleteBatchWithChildren(List<Long> ids);

    /**
     *  根据部门Id查询,当前和下级所有部门IDS
     * @param departId
     * @return
     */
    List<Long> getSubDepIdsByDepId(Long departId);

    /**
     * 获取我的部门下级所有部门IDS
     * @param departId 多个部门id
     * @return
     */
    List<String> getMySubDepIdsByDepId(Long departId);
    /**
     * 根据关键字获取部门信息（通讯录）
     * @param keyWord 搜索词
     * @return
     */
    List<SysDepartTreeVO> queryTreeByKeyWord(String keyWord);
    /**
     * 获取我的部门下级所有部门
     * @param parentId 父id
     * @param ids 多个部门id
     * @param primaryKey 主键字段（id或者orgCode）
     * @return
     */
    List<SysDepartTreeVO> queryTreeListByPid(String parentId, String ids, String primaryKey);

    /**
     * 获取某个部门的所有父级部门的ID
     *
     * @param departId 根据departId查
     * @return JSONObject
     */
    JSONObject queryAllParentIdByDepartId(String departId);

    /**
     * 获取某个部门的所有父级部门的ID
     *
     * @param orgCode 根据orgCode查
     * @return JSONObject
     */
    JSONObject queryAllParentIdByOrgCode(String orgCode);
    /**
     * 获取公司信息
     * @param orgCode 部门编码
     * @return
     */
    SysDepart queryCompByOrgCode(String orgCode);
    /**
     * 获取下级部门
     * @param pid
     * @return
     */
    List<SysDepart> queryDeptByPid(Long pid);


    /**
     * 根据部门id查询部门下所有未禁用的员工列表
     * @param deptId
     * @return
     */
    List<SysUser> queryUserByDepId(String deptId, String queryParam);


    void setUserDepart(UserDepartDTO userDepartDTO);

}
