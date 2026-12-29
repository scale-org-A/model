package com.ikas.ai.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysDepartDao;
import com.ikas.ai.auth.dao.SysUserDao;
import com.ikas.ai.auth.model.dto.SysDepartQueryDTO;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.vo.DepartIdModel;
import com.ikas.ai.auth.model.vo.SysDepartTreeVO;
import com.ikas.ai.auth.model.vo.SysDepartUserTreeVO;
import com.ikas.ai.auth.service.DepartService;
import com.ikas.ai.auth.util.FillRuleUtil;
import com.ikas.ai.auth.util.FindsDepartsChildrenUtil;
import com.ikas.ai.auth.util.YouBianCodeUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.SymbolConstant;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * <p>
 * 部门表 服务实现类
 *
 * @Author dbh
 */
@Service(value = "sysDepartService")
public class SysDepartServiceImpl extends ServiceImpl<SysDepartDao, SysDepart> implements DepartService {


    @Resource
    private SysDepartDao sysDepartDAO;
    /*@Resource
    private SysDepartRoleMapper sysDepartRoleMapper;
    @Resource
    private SysDepartPermissionMapper departPermissionMapper;
    @Resource
    private SysDepartRolePermissionMapper departRolePermissionMapper;
    @Resource
    private SysDepartRoleUserMapper departRoleUserMapper;*/
    @Resource
    private SysUserDao sysUserDAO;

    /**
     * 分页查询
     *
     * @param sysDepart
     * @return
     */
    @Override
    public List<SysDepartTreeVO> pageQuery(SysDepartQueryDTO sysDepart) {
        List<SysDepart> sysDeparts = new ArrayList<>();
        sysDepart.setTenantId(LoginHelper.getTenantId());
        List<SysDepart> list = sysDepartDAO.selectDepartList(sysDepart);
        for (int i = 0; i < list.size(); i++) {
            SysDepart depart = list.get(i);
            sysDeparts = queryParentList(depart.getParentId(), list);
        }
        List<Long> tempList = new ArrayList<>();
        List<SysDepart> distinctList = sysDeparts.stream().filter(item -> {
            if (tempList.contains(item.getId())) {
                return false;
            } else {
                tempList.add(item.getId());
                return true;
            }
        }).collect(Collectors.toList());
        tempList.clear();
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(distinctList);
        //递归去查询名称
        listResult.forEach(item -> {
            recursiveQuery(item);
        });
        sortChildrenByOrgCode(listResult);
        return listResult;
    }

    private void sortChildrenByOrgCode(List<SysDepartTreeVO> treeList) {
        if (treeList != null && !treeList.isEmpty()) {
            treeList.sort(Comparator.comparing(SysDepartTreeVO::getOrgCode));
            for (SysDepartTreeVO node : treeList) {
                if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                    // 递归调用，对每个子节点的子列表也进行排序
                    sortChildrenByOrgCode(node.getChildren());
                }
            }
        }
    }

    /**
     * 递归查询
     *
     * @param sysDepartTreeVO
     */
    private void recursiveQuery(SysDepartTreeVO sysDepartTreeVO) {
        if (sysDepartTreeVO.getParentId() == null || sysDepartTreeVO.getParentId() == 0) {
            SysUser sysUser = sysUserDAO.selectById(sysDepartTreeVO.getDirectorUserId());
            if (sysUser != null) {
                sysDepartTreeVO.setDirectorUser(sysUser.getRealName());
            }
        }
        List<SysDepartTreeVO> children = sysDepartTreeVO.getChildren();
        if (!CollectionUtil.isEmpty(children)) {
            children.forEach(item -> {
                List<SysDepartTreeVO> itemChildren = item.getChildren();
                if (!CollectionUtil.isEmpty(itemChildren)) {
                    recursiveQuery(item);
                }
                SysUser sysUser = sysUserDAO.selectById(item.getDirectorUserId());
                if (sysUser != null) {
                    item.setDirectorUser(sysUser.getRealName());
                }
            });
        }
    }


    /**
     * 递归查询父级列表数据
     *
     * @param id
     * @param idList
     * @return
     */
    private List<SysDepart> queryParentList(Long id, List<SysDepart> idList) {
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        query.eq(SysDepart::getId, id);
        List<SysDepart> departList = sysDepartDAO.selectList(query);
        if (departList != null && departList.size() > 0) {
            for (SysDepart depart : departList) {
                idList.add(depart);
                this.queryParentList(depart.getParentId(), idList);
            }
        }
        return idList;
    }


    /**
     * 根据部门id查询 所有未禁用的用户列表
     *
     * @param deptId
     * @param queryParam 用户名或者 姓名 或者手机号 或者邮箱
     * @return
     */
    @Override
    public List<SysUser> queryUserByDepId(String deptId, String queryParam) {
        //先通过部门id 查询部门信息 ，如果是根目录则代表公司，然后通过部门关联的租户id  关联查询所有用户信息
        SysDepart sysDepart = sysDepartDAO.selectById(deptId);
        Assert.notNull(sysDepart, "部门信息不存在");
        Assert.isTrue(sysDepart.getTenantId().equals(LoginHelper.getTenantId()), "非法操作");
        List<SysUser> list = sysUserDAO.listByDepartId(deptId, queryParam);
        return list.stream().map(item -> item.setPassword(null)).collect(Collectors.toList());
    }

    /**
     * 设置部门用户之间的关系
     *
     * @param userDepartDTO
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void setUserDepart(UserDepartDTO userDepartDTO) {
        SysDepart sysDepart = sysDepartDAO.selectById(userDepartDTO.getDepartId());
        Assert.notNull(sysDepart, "组织架构数据不存在");
        //清除部门用户之间的关系
        Long deptId = userDepartDTO.getDepartId();
        sysUserDAO.delUserDept(deptId);

        userDepartDTO.setDeptCode(sysDepart.getOrgCode());
        sysUserDAO.updateUserDept(userDepartDTO);
    }


    /**
     * 查询我的部门信息
     *
     * @param departId 部门id
     * @return
     */
    @Override
    public List<SysDepartTreeVO> queryMyDeptTreeList(Long departId) {
        //根据部门id获取所负责部门
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        String[] codeArr = this.getMyDeptParentOrgCode(departId);
        for (int i = 0; i < codeArr.length; i++) {
            query.or().likeRight(SysDepart::getOrgCode, codeArr[i]);
        }
        query.orderByAsc(SysDepart::getDepartOrder);
        //将父节点ParentId设为null
        List<SysDepart> listDepts = this.list(query);
        for (int i = 0; i < codeArr.length; i++) {
            for (SysDepart dept : listDepts) {
                if (dept.getOrgCode().equals(codeArr[i])) {
                    dept.setParentId(null);
                }
            }
        }
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(listDepts);
        return listResult;
    }

    /**
     * 公共获取部门的数据集合
     *
     * @return
     */
    private List<SysDepart> listDepart() {
        Long tenantId = LoginHelper.getTenantId();
        LambdaQueryWrapper<SysDepart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDepart::getTenantId, tenantId);
        queryWrapper.eq(SysDepart::getStatus, GlobalConstants.STATUS_1);
        queryWrapper.orderByAsc(SysDepart::getDepartOrder);
        List<SysDepart> list = sysDepartDAO.selectList(queryWrapper);
        return list;
    }

    private List<SysUser> listUser() {
        Long tenantId = LoginHelper.getTenantId();
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getTenantId, tenantId);
        queryWrapper.eq(SysUser::getStatus, GlobalConstants.STATUS_1);
        queryWrapper.isNull(SysUser::getOrgId);
        queryWrapper.orderByAsc(SysUser::getId);
        return sysUserDAO.selectList(queryWrapper);
    }

    /**
     * 通过部门集合为部门设置用户id，用于前台展示
     *
     * @param departList 部门集合
     */
    private void setUserIdsByDepList(List<SysDepart> departList) {
        //查询负责部门不为空的情况
        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
        query.isNotNull(SysUser::getOrgId);
        List<SysUser> users = sysUserDAO.selectList(query);
        Map<Long, Object> map = new HashMap(8);
        //先循环一遍找到不同的负责部门id
        for (SysUser user : users) {
            Long departId = user.getOrgId();
            if (departId != null) {
                map.put(departId, user.getId());
            }
        }
        //循环部门集合找到部门id对应的负责用户
        if (CollectionUtil.isEmpty(departList)) {
            for (SysDepart sysDepart : departList) {
                if (map.containsKey(sysDepart.getId())) {
                    sysDepart.setDirectorUserIds(map.get(sysDepart.getId()) + "");
                }
            }
        }
    }

    /**
     * queryTreeList 对应 queryTreeList 查询所有的部门数据,以树结构形式响应给前端
     */
    @Override
    public List<SysDepartTreeVO> queryTreeList() {
        List<SysDepart> list = listDepart();
        //设置用户id,让前台显示
        this.setUserIdsByDepList(list);
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(list);
        return listResult;
    }

    @Override
    public List<SysDepartUserTreeVO> queryDepartUserTreeList() {
        List<SysDepart> list = listDepart();
        //设置用户id,让前台显示
        this.setUserIdsByDepList(list);
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(list);
        List<SysDepartUserTreeVO> sysDepartTreeVOS = listResult.stream().map(item -> {
            SysDepartUserTreeVO userTreeVO = SysDepartUserTreeVO.builder().build();
            BeanUtil.copyProperties(item, userTreeVO);
            return userTreeVO;
        }).collect(Collectors.toList());
        //拼接用户到子节点上
        sysDepartTreeVOS = appendUsers(sysDepartTreeVOS);
        //获取同一租户下没有加入部门的用户
        List<SysUser> sysUsers = listUser();
        List<SysDepartUserTreeVO> sysDepartUserTreeVOS = buildUsers(sysUsers);
        SysDepartUserTreeVO sysDepartUserTreeVO = SysDepartUserTreeVO.builder().departOrder(sysDepartTreeVOS.size()).userList(sysDepartUserTreeVOS).departName("未加入部门的用户").isDepart(true).isLeaf(false).status(1).title("未加入部门的用户").build();
        sysDepartTreeVOS.add(sysDepartUserTreeVO);
        return sysDepartTreeVOS;
    }

    /**
     * 在组织叶子节点追加用户操作
     *
     * @return
     */
    private List<SysDepartUserTreeVO> appendUsers(List<SysDepartUserTreeVO> sysDepartTreeVOS) {
        sysDepartTreeVOS.forEach(item -> {
            recursionLeaf(item);
        });
        return sysDepartTreeVOS;
    }

    private List<SysDepartUserTreeVO> buildUsers(List<SysUser> sysUsers) {
        return sysUsers.stream().map(item -> SysDepartUserTreeVO.builder().isDepart(false).departName(item.getRealName()).id(item.getId()).isLeaf(true).build()).collect(Collectors.toList());
    }

    private void recursionLeaf(SysDepartUserTreeVO sysDepartUserTreeVO) {
        //如果不是叶子节点则继续下钻下级
        if (!sysDepartUserTreeVO.isLeaf()) {
            handleUsers(sysDepartUserTreeVO);
            List<SysDepartUserTreeVO> childrens = sysDepartUserTreeVO.getChildren();
            if (!CollectionUtil.isEmpty(childrens)) {
                for (SysDepartUserTreeVO departUserTreeVO : childrens) {
                    handleUsers(departUserTreeVO);
                    if (!departUserTreeVO.isLeaf()) {
                        recursionLeaf(departUserTreeVO);
                    }
                }
            }
        } else {
            handleUsers(sysDepartUserTreeVO);
        }
    }

    private void handleUsers(SysDepartUserTreeVO sysDepartUserTreeVO) {
        Long departId = sysDepartUserTreeVO.getId();
        //查询该组织下所有的有效用户集合
        List<SysUser> users = sysUserDAO.selectUsersByTenantId(departId, LoginHelper.getTenantId());
        List<SysDepartUserTreeVO> userList = users.stream().map(item -> SysDepartUserTreeVO.builder().id(item.getId()).departName(item.getRealName()).isDepart(false).isLeaf(true).build()).collect(Collectors.toList());
        sysDepartUserTreeVO.setUserList(userList);
    }


    /**
     * queryTreeList 根据部门id查询,前端回显调用
     */
    @Override
    public List<SysDepartTreeVO> queryTreeList(List<Long> ids) {
        LambdaQueryWrapper<SysDepart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDepart::getTenantId, LoginHelper.getTenantId());
        queryWrapper.in(ObjectUtil.isNotEmpty(ids), SysDepart::getId, ids);
        queryWrapper.orderByAsc(SysDepart::getDepartOrder);
        List<SysDepart> list = sysDepartDAO.selectList(queryWrapper);
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(list);
        return listResult;
    }

    //	@Cacheable(value = CacheConstants.SYS_DEPART_IDS_CACHE)
    @Override
    public List<DepartIdModel> queryDepartIdTreeList() {
        List<SysDepart> list = this.listDepart();
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<DepartIdModel> listResult = FindsDepartsChildrenUtil.wrapTreeDataToDepartIdTreeList(list);
        return listResult;
    }

    /**
     * 校验用户操作
     * 最顶层部门只能admin用户可以操作
     */
    private void validateOperator(Long nodeId) {
        if ((nodeId == null || nodeId.equals(GlobalConstants.STATUS_0)) && !LoginHelper.isTenantAdmin()) {
            throw new BusinessException("您无权操作根组织(根部门)");
        }
    }

    /**
     * saveDepartData 对应 add 保存用户在页面添加的新的部门对象数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDepartData(SysDepart sysDepart) {
        validateOperator(sysDepart.getParentId());
        if (sysDepart != null) {
            //校验唯一编码
            LambdaQueryWrapper<SysDepart> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysDepart::getTenantId, LoginHelper.getTenantId());
            queryWrapper.eq(SysDepart::getOrgCode, sysDepart.getOrgCode());
            SysDepart depart = sysDepartDAO.selectOne(queryWrapper);
            Assert.isNull(depart, "组织编码已存在");
            try {
                // 获取父级ID
                Long parentId = sysDepart.getParentId();
                //部门编码规则生成器做成公用配置
                JSONObject formData = new JSONObject();
                formData.put("parentId", parentId);
                formData.put("tenantId", LoginHelper.getTenantId());
                //部门编码规则生成器做成公用配置
                String[] codeArray = (String[]) FillRuleUtil.executeRule(GlobalConstants.DEPART, formData);
                sysDepart.setOrgCode(codeArray != null ? codeArray[0] : sysDepart.getOrgCode());
                this.save(sysDepart);
                //新增部门的时候新增负责部门人
                if (ObjectUtil.isNotEmpty(sysDepart.getDirectorUser())) {
                    this.updateUserByDept(sysDepart, sysDepart.getDirectorUser());
                }
            } catch (Exception e) {
                throw new BusinessException("保存数据失败," + e.getMessage());
            }
        }
    }

    /**
     * updateDepartDataById 对应 edit 根据部门主键来更新对应的部门数据
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Boolean updateDepartDataById(SysDepart sysDepart) {
        SysDepart sysDepartEntity = sysDepartDAO.selectById(sysDepart.getId());
        Assert.notNull(sysDepartEntity, "未找到对应实体");
        validateOperator(sysDepart.getParentId());
        if (sysDepart != null) {
            LambdaQueryWrapper<SysDepart> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysDepart::getOrgCode, sysDepart.getOrgCode());
            queryWrapper.eq(SysDepart::getTenantId, LoginHelper.getTenantId());
            SysDepart depart = getOne(queryWrapper);
            if (depart != null && !depart.getId().equals(sysDepart.getId())) {
                throw new BusinessException("组织编码已占用");
            }
            if (StringUtil.isNotBlank(sysDepart.getDepartName())) {
                depart.setDepartName(sysDepart.getDepartName());
            }
            if (null != sysDepart.getDirectorUser()) {
                depart.setDirectorUser(sysDepart.getDirectorUser());
            }
            if (StringUtil.isNotBlank(sysDepart.getMobile())) {
                depart.setMobile(sysDepart.getMobile());
            }
            if (StringUtil.isNotBlank(sysDepart.getRemark())) {
                depart.setRemark(sysDepart.getRemark());
            }
            this.updateById(depart);
            //修改部门管理的时候，修改负责部门
            this.updateChargeDepart(sysDepart);
        }
        return true;
    }

    /**
     * 启用，禁用操作
     *
     * @param id
     * @param isActive
     */
    @Override
    public void isActive(Long id, Boolean isActive) {
        SysDepart sysDepart = sysDepartDAO.selectById(id);
        Assert.notNull(sysDepart, "部门记录未找到");
        sysDepart.setStatus(isActive.equals(true) ? GlobalConstants.STATUS_1 : GlobalConstants.STATUS_0);
        sysDepartDAO.updateById(sysDepart);
    }

    @Override
    public List<Long> getSubDepIdsByDepId(Long departId) {
        return sysDepartDAO.getSubDepIdsByDepId(Long.valueOf(departId));
    }

    @Override
    public List<String> getMySubDepIdsByDepId(Long departId) {
        //根据部门id获取所负责部门
        String[] codeArr = this.getMyDeptParentOrgCode(departId);
        if (codeArr == null || codeArr.length == 0) {
            return null;
        }
        return sysDepartDAO.getSubDepIdsByOrgCodes(codeArr);
    }

    /**
     * <p>
     * 根据关键字搜索相关的部门数据
     * </p>
     */
    @Override
    public List<SysDepartTreeVO> searchByKeyWord(String keyWord, String myDeptSearch, Long departId) {
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        List<SysDepartTreeVO> newList = new ArrayList<>();
        //myDeptSearch不为空时为我的部门搜索，只搜索所负责部门
        if (StringUtil.isNotBlank(myDeptSearch)) {
            //departIds 为空普通用户或没有管理部门
            if (departId == null) {
                return newList;
            }
            //根据部门id获取所负责部门
            String[] codeArr = this.getMyDeptParentOrgCode(departId);
            if (codeArr != null && codeArr.length > 0) {
                query.nested(i -> {
                    for (String s : codeArr) {
                        i.or().likeRight(SysDepart::getOrgCode, s);
                    }
                });
            }
        }
        query.like(SysDepart::getDepartName, keyWord);
        SysDepartTreeVO model = SysDepartTreeVO.builder().build();
        List<SysDepart> departList = this.list(query);
        if (departList.size() > 0) {
            for (SysDepart depart : departList) {
                model = model.setSysDepartTreeModel(depart);
                model.setChildren(null);
                newList.add(model);
            }
            return newList;
        }
        return null;
    }


    /**
     * delete 方法调用
     *
     * @param id
     * @param idList
     */
    private void checkChildrenExists(Long id, List<Long> idList) {
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        query.eq(SysDepart::getParentId, id);
        List<SysDepart> departList = this.list(query);
        if (departList != null && departList.size() > 0) {
            for (SysDepart depart : departList) {
                idList.add(depart.getId());
                this.checkChildrenExists(depart.getId(), idList);
            }
        }
    }

    @Override
    public List<SysDepart> queryUserDeparts(String userId) {
        Long tenantId = LoginHelper.getTenantId();
        return sysDepartDAO.queryUserDeparts(userId, tenantId);
    }

    @Override
    public List<SysDepart> queryDepartsByUsername(String username) {
        return sysDepartDAO.queryDepartsByUsername(username);
    }

    /**
     * 获取负责部门父节点
     *
     * @param list
     * @return
     */
    private String getMyDeptParentNode(List<SysDepart> list) {
        Map<String, String> map = new HashMap(8);
        //1.先将同一公司归类
        for (SysDepart dept : list) {
            String code = dept.getOrgCode().substring(0, 3);
            if (map.containsKey(code)) {
                String mapCode = map.get(code) + "," + dept.getOrgCode();
                map.put(code, mapCode);
            } else {
                map.put(code, dept.getOrgCode());
            }
        }
        StringBuffer parentOrgCode = new StringBuffer();
        //2.获取同一公司的根节点
        for (String str : map.values()) {
            String[] arrStr = str.split(",");
            parentOrgCode.append(",").append(this.getMinLengthNode(arrStr));
        }
        String result = parentOrgCode.substring(1);
        return result;
    }

    /**
     * 根据用户所负责部门ids获取父级部门编码
     *
     * @param departId
     * @return
     */
    private String[] getMyDeptParentOrgCode(Long departId) {
        //根据部门id查询所负责部门
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<SysDepart>();
        query.eq(SysDepart::getId, departId);
        query.orderByAsc(SysDepart::getOrgCode);
        List<SysDepart> list = this.list(query);
        //查找根部门
        if (list == null || list.size() == 0) {
            return null;
        }
        String orgCode = this.getMyDeptParentNode(list);
        String[] codeArr = orgCode.split(",");
        return codeArr;
    }


    /**
     * 获取同一公司中部门编码长度最小的部门
     *
     * @param str
     * @return
     */
    private String getMinLengthNode(String[] str) {
        int min = str[0].length();
        StringBuilder orgCodeBuilder = new StringBuilder(str[0]);
        for (int i = 1; i < str.length; i++) {
            if (str[i].length() <= min) {
                min = str[i].length();
                orgCodeBuilder.append(SymbolConstant.COMMA).append(str[i]);
            }
        }
        return orgCodeBuilder.toString();
    }

    /**
     * 获取部门树信息根据关键字
     *
     * @param keyWord
     * @return
     */
    @Override
    public List<SysDepartTreeVO> queryTreeByKeyWord(String keyWord) {
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<SysDepart>();
        query.orderByAsc(SysDepart::getDepartOrder);
        List<SysDepart> list = this.list(query);
        // 调用wrapTreeDataToTreeList方法生成树状数据
        List<SysDepartTreeVO> listResult = FindsDepartsChildrenUtil.wrapTreeDataToTreeList(list);
        List<SysDepartTreeVO> treelist = new ArrayList<>();
        if (StringUtils.isNotBlank(keyWord)) {
            this.getTreeByKeyWord(keyWord, listResult, treelist);
        } else {
            return listResult;
        }
        return treelist;
    }

    /**
     * 根据parentId查询部门树
     *
     * @param parentId
     * @param ids        前端回显传递
     * @param primaryKey 主键字段（id或者orgCode）
     * @return
     */
    @Override
    public List<SysDepartTreeVO> queryTreeListByPid(String parentId, String ids, String primaryKey) {
        Consumer<LambdaQueryWrapper<SysDepart>> square = i -> {
            if (ObjectUtil.isNotEmpty(ids)) {
                if ("orgCode".equals(primaryKey)) {
                    i.in(SysDepart::getOrgCode, ids.split(SymbolConstant.COMMA));
                } else {
                    i.in(SysDepart::getId, ids.split(SymbolConstant.COMMA));
                }
            } else {
                if (ObjectUtil.isEmpty(parentId)) {
                    i.and(q -> q.isNull(true, SysDepart::getParentId).or().eq(true, SysDepart::getParentId, ""));
                } else {
                    i.eq(true, SysDepart::getParentId, parentId);
                }
            }
        };
        LambdaQueryWrapper<SysDepart> lqw = new LambdaQueryWrapper<>();
        lqw.func(square);
        lqw.orderByAsc(SysDepart::getDepartOrder);
        List<SysDepart> list = list(lqw);
        //设置用户id,让前台显示
        this.setUserIdsByDepList(list);
        List<SysDepartTreeVO> records = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            SysDepart depart = list.get(i);
            SysDepartTreeVO treeModel = SysDepartTreeVO.builder().build().setSysDepartTreeModel(depart);
            //异步树加载key拼接__+时间戳,以便于每次展开节点会刷新数据
            treeModel.setKey(treeModel.getKey() + "__" + System.currentTimeMillis());
            //treeModel.setKey(treeModel.getKey());
            Integer count = sysDepartDAO.queryCountByPid(depart.getId());
            if (count > 0) {
                treeModel.setLeaf(false);
            } else {
                treeModel.setLeaf(true);
            }
            records.add(treeModel);
        }
        return records;
    }

    @Override
    public JSONObject queryAllParentIdByDepartId(String departId) {
        JSONObject result = new JSONObject();
        for (String id : departId.split(SymbolConstant.COMMA)) {
            JSONObject all = this.queryAllParentId("id", id);
            result.put(id, all);
        }
        return result;
    }

    @Override
    public JSONObject queryAllParentIdByOrgCode(String orgCode) {
        JSONObject result = new JSONObject();
        for (String code : orgCode.split(SymbolConstant.COMMA)) {
            JSONObject all = this.queryAllParentId("org_code", code);
            result.put(code, all);
        }
        return result;
    }

    /**
     * 查询某个部门的所有父ID信息
     *
     * @param fieldName 字段名
     * @param value     值
     */
    private JSONObject queryAllParentId(String fieldName, Object value) {
        JSONObject data = new JSONObject();
        // 父ID集合，有序
        data.put("parentIds", new JSONArray());
        // 父ID的部门数据，key是id，value是数据
        data.put("parentMap", new JSONObject());
        this.queryAllParentIdRecursion(fieldName, value, data);
        return data;
    }

    /**
     * 递归调用查询父部门接口
     */
    private void queryAllParentIdRecursion(String fieldName, Object value, JSONObject data) {
        QueryWrapper<SysDepart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(fieldName, value);
        SysDepart depart = super.getOne(queryWrapper);
        if (depart != null) {
            data.getJSONArray("parentIds").add(0, depart.getId());
            data.getJSONObject("parentMap").put(String.valueOf(depart.getId()), depart);
            if (ObjectUtil.isNotEmpty(depart.getParentId())) {
                this.queryAllParentIdRecursion("id", depart.getParentId(), data);
            }
        }
    }

    @Override
    public SysDepart queryCompByOrgCode(String orgCode) {
        int length = YouBianCodeUtil.ZHANWEI_LENGTH;
        String compyOrgCode = orgCode.substring(0, length);
        return this.baseMapper.queryCompByOrgCode(compyOrgCode);
    }

    /**
     * 根据id查询下级部门
     *
     * @param pid
     * @return
     */
    @Override
    public List<SysDepart> queryDeptByPid(Long pid) {
        return this.baseMapper.queryDeptByPid(pid, Integer.valueOf(GlobalConstants.STATUS_1));
    }

    /**
     * 根据关键字筛选部门信息
     *
     * @param keyWord
     * @return
     */
    public void getTreeByKeyWord(String keyWord, List<SysDepartTreeVO> allResult, List<SysDepartTreeVO> newResult) {
        for (SysDepartTreeVO model : allResult) {
            if (model.getDepartName().contains(keyWord)) {
                newResult.add(model);
                continue;
            } else if (model.getChildren() != null) {
                getTreeByKeyWord(keyWord, model.getChildren(), newResult);
            }
        }
    }

    /**
     * 通过用户id设置负责部门
     *
     * @param sysDepart SysDepart部门对象
     * @param userId    用户名ID
     */
    public void updateUserByDept(SysDepart sysDepart, Long userId) {
        //获取部门id,保存到用户
        Long departId = sysDepart.getId();
        //查询用户表增加负责部门
        SysUser sysUser = sysUserDAO.selectById(userId);
        Assert.notNull(sysUser, "用户信息不存在");
        sysUser.setOrgId(departId);
        sysUser.setOrgCode(sysDepart.getOrgCode());
        //设置身份为上级
        sysUser.setUserIdentity(GlobalConstants.STATUS_1);
        //更新用户表
        sysUserDAO.updateById(sysUser);
    }

    /**
     * 修改用户负责部门
     *
     * @param sysDepart SysDepart对象
     */
    private void updateChargeDepart(SysDepart sysDepart) {
        //新的用户id
        Long userId = sysDepart.getDirectorUser();
        //找到原来负责部门的用户id与新的负责部门用户id，进行新增
        if (null != userId) {
            this.updateUserByDept(sysDepart, userId);
        }
    }

    /**
     * 删除用户负责部门
     *
     * @param departId 部门id
     * @param userId   用户id
     */
    private void deleteChargeDepId(String departId, String userId) {
        //先查询负责部门的用户id,因为负责部门的id使用逗号拼接起来的
        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
        query.like(SysUser::getOrgCode, departId);
        //删除全部的情况下用户id不存在
        if (ObjectUtil.isNotEmpty(userId)) {
            query.eq(SysUser::getId, userId);
        }
        List<SysUser> userList = sysUserDAO.selectList(query);
        for (SysUser sysUser : userList) {
            //将不存在的部门id删除掉
            Long orgId = sysUser.getOrgId();
            sysUser.setOrgId(orgId);
            sysUserDAO.updateById(sysUser);
        }
    }


    /**
     * 根据部门id删除并且删除其可能存在的子级任何部门
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(List<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            throw new BusinessException("请勾选需要删除的记录");
        }
        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            SysDepart sysDepart = sysDepartDAO.selectById(id);
            Assert.notNull(sysDepart, "数据不存在");
            Assert.isTrue(sysDepart.getTenantId().equals(LoginHelper.getTenantId()), "非法操作");
            validateOperator(sysDepart.getParentId());
            this.checkChildrenExists(id, ids);
        }
        //删除授权相关的数据
        ids.forEach(id -> {
            sysDepartDAO.deleteAuth(id, LoginHelper.getTenantId());
        });
        //根据部门id删除用户与部门/工作组关系
        sysUserDAO.updateUser(ids);
        this.removeByIds(ids);
        return true;
    }

    /**
     * 批量删除数据
     *
     * @param ids 多个部门id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatchWithChildren(List<Long> ids) {
        List<Long> idList = new ArrayList<>();
        for (Long id : ids) {
            //校验数据
            SysDepart sysDepart = sysDepartDAO.selectById(id);
            Assert.notNull(sysDepart, "数据不存在");
            validateOperator(sysDepart.getParentId());
            idList.add(Long.valueOf(id));
            this.checkChildrenExists(Long.valueOf(id), idList);
        }
        this.removeByIds(idList);
        /**
         //根据部门id获取部门角色id
         List<String> roleIdList = new ArrayList<>();
         LambdaQueryWrapper<SysDepartRole> query = new LambdaQueryWrapper<>();
         query.select(SysDepartRole::getId).in(SysDepartRole::getDepartId, idList);
         List<SysDepartRole> depRoleList = sysDepartRoleMapper.selectList(query);
         for(SysDepartRole deptRole : depRoleList){
         roleIdList.add(deptRole.getId());
         }
         //根据部门id删除用户与部门关系
         userDepartMapper.delete(new LambdaQueryWrapper<SysUserDepart>().in(SysUserDepart::getDepId,idList));
         //根据部门id删除部门授权
         departPermissionMapper.delete(new LambdaQueryWrapper<SysDepartPermission>().in(SysDepartPermission::getDepartId,idList));
         //根据部门id删除部门角色
         sysDepartRoleMapper.delete(new LambdaQueryWrapper<SysDepartRole>().in(SysDepartRole::getDepartId,idList));
         if(roleIdList != null && roleIdList.size()>0){
         //根据角色id删除部门角色授权
         departRolePermissionMapper.delete(new LambdaQueryWrapper<SysDepartRolePermission>().in(SysDepartRolePermission::getRoleId,roleIdList));
         //根据角色id删除部门角色用户信息
         departRoleUserMapper.delete(new LambdaQueryWrapper<SysDepartRoleUser>().in(SysDepartRoleUser::getDroleId,roleIdList));
         }*/
    }

}
