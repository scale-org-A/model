package com.ikas.ai.auth.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.auth.dao.SysPermissionDao;
import com.ikas.ai.auth.dao.SysRoleDao;
import com.ikas.ai.auth.dao.SysUserDao;
import com.ikas.ai.auth.handler.CacheEvictHandler;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.auth.model.vo.PermissionVO;
import com.ikas.ai.auth.model.vo.RoleAuthVO;
import com.ikas.ai.auth.service.SysPermissionService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.MenuTypeEnum;
import com.ikas.ai.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.hutool.core.lang.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单权限管理
 * @author dbh
 */
@Service
@SuppressWarnings("all")
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionDao, SysPermission> implements SysPermissionService {


    @Resource
    private CacheEvictHandler cacheEvictHandler;
    @Resource
    private SysPermissionDao sysPermissionDAO;
    @Resource
    private SysRoleDao roleDAO;
    @Resource
    private SysUserDao sysUserDAO;

    /**
     * 查询菜单列表 排除按钮
     *
     * @return
     */
    public List<SysPermission> queryNotButtonList(Long tenantId) {
        QueryWrapper<SysPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysPermission::getTenantId, tenantId)
                .ne(SysPermission::getType, GlobalConstants.STATUS_2)
                .orderByAsc(SysPermission::getOrderby);
        List<SysPermission> sysPermissions = sysPermissionDAO.selectList(queryWrapper);
        return sysPermissions;
    }

    @Override
    public List<String> selectAll() {
        LambdaQueryWrapper<SysPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPermission::getTenantId, LoginHelper.getTenantId());
        return list(queryWrapper).stream().map(SysPermission::getPermissions).collect(Collectors.toList());
    }

    /**
     * 分页查询
     *
     * @param name
     * @param type
     * @param level
     * @return
     */
    @Override
    public List<SysPermission> pageQuery(Long tenantId, String name, Integer type, Integer level) {
        return selectList(tenantId, name, type, level);
    }

    /**
     * 分页查询
     *
     * @param name
     * @param type
     * @param level
     * @return
     */
    public List<SysPermission> selectList(Long tenantId, String name, Integer type, Integer level) {
        LambdaQueryChainWrapper<SysPermission> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(sysPermissionDAO);
        List<SysPermission> list = lambdaQueryChainWrapper.eq(type != null, SysPermission::getType, type)
                .eq(level != null, SysPermission::getMenuLevel, level)
                .like(StringUtils.isNotBlank(name), SysPermission::getName, name)
                .eq(SysPermission::getTenantId, tenantId)
                .orderByAsc(SysPermission::getOrderby)
                .list();
        //处理父节点数据
        Map<Long, SysPermission> menuMap = new HashMap<>(16);
        for (SysPermission s : list) {
            menuMap.put(s.getId(), s);
        }
        for (SysPermission s : list) {
            SysPermission parent = menuMap.get(s.getPid());
            if (Objects.nonNull(parent)) {
                s.setPName(parent.getName());
            }
        }
        return list;
    }

    @Override
    public List<SysPermission> selectMenuListByTenant(Long roleId, Long tenantId) {
        List<SysPermission> list = null;
        if (roleId == null) {
            list = sysPermissionDAO.selectMenuAllByTenant(tenantId);
        } else {
            list = sysPermissionDAO.selectMenuListByTenant(roleId, tenantId);
        }
        //处理父节点数据
        Map<Long, SysPermission> menuMap = new HashMap<>(16);
        for (SysPermission s : list) {
            menuMap.put(s.getId(), s);
        }
        for (SysPermission s : list) {
            SysPermission parent = menuMap.get(s.getPid());
            if (Objects.nonNull(parent)) {
                s.setPName(parent.getName());
            }
        }
        return list;
    }

    /**
     * 注意只能删除三级菜单，大于三级以上的菜单则删除不了
     * 删除菜单操作，如果当前菜单存在子菜单,则将子菜单一并删除,以及按钮数据
     * 1，先删除菜单表数据
     * 2，然后再删除角色表与菜单表关联数据
     *
     * @param id
     */
    @Transactional(rollbackFor = BusinessException.class)
    public void deleteById(Long tenantId, Long id) {
        LambdaQueryWrapper<SysPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPermission::getId, id);
        queryWrapper.eq(SysPermission::getTenantId, tenantId);
        SysPermission sysPermission = sysPermissionDAO.selectOne(queryWrapper);
        Assert.notNull(sysPermission, "菜单不存在");
        List<Long> ids = new ArrayList<>();
        ids.add(id);
        //按钮类型，则直接删除，其他类型需删除下级数据
        if (sysPermission.getType().intValue() == GlobalConstants.STATUS_2.intValue()) {
            sysPermissionDAO.deleteById(sysPermission.getId());
        } else {
            //递归查询菜单集合
            List<Long> idList = sysPermissionDAO.recursionDeleteIds(id);
            ids.addAll(idList);
            sysPermissionDAO.deleteBatchIds(ids);
        }
        //删除权限菜单信息
        sysPermissionDAO.deleteBatchIds(ids);
        //删除关联角色表信息
        sysPermissionDAO.deleteRolePermByIds(ids);
        //获取关联的角色集合
        List<Long> roleIds = sysPermissionDAO.selectRoleIdsByPermId(id, LoginHelper.getTenantId());
        //更新缓存
        this.delCache(roleIds);
    }

    /**
     * 保存或更新权限信息
     *
     * @param sysPermission
     */
    @Transactional(rollbackFor = BusinessException.class)
    public void saveOrUpdatePermission(SysPermission sysPermission) {
        Long tenantId = LoginHelper.getTenantId();
        //校验权限标志, 排除目录类别
        Integer type = sysPermission.getType();
        if (0 != type) {
            Assert.notBlank(sysPermission.getPermissions(), "菜单或按钮权限标志必需");
//            LambdaQueryWrapper<SysPermission> queryWrapper = new LambdaQueryWrapper<>();
//            queryWrapper.eq(SysPermission::getPermissions, sysPermission.getPermissions());
//            SysPermission selectOne = sysPermissionDAO.selectOne(queryWrapper);
//            if (sysPermission.getId() == null) {
//                Assert.isTrue(selectOne == null, ()-> new BusinessException("权限标志已被占用"));
//            } else {
//                if(selectOne != null) {
//                    Assert.isTrue(sysPermission.getId().equals(selectOne.getId()), ()-> new BusinessException("权限标志已被占用"));
//                }
//            }
        }
        this.saveOrUpdate(sysPermission);
        //更新redis权限信息
        List<Long> roleIds = sysPermissionDAO.selectRoleIdsByPermId(sysPermission.getId(), tenantId);
        this.delCache(roleIds);
    }

    /**
     * 删除缓存
     *
     * @param roleIds
     */
    private void delCache(List<Long> roleIds) {
        if (roleIds == null || roleIds.size() == 0) return;
        List<SysUser> userList = sysUserDAO.selectByRoleId(roleIds, LoginHelper.getTenantId());
        List<String> list = userList.stream().map(SysUser::getUserName).collect(Collectors.toList());
        cacheEvictHandler.clearCacheByUserName(list);
    }

    /**
     * 根据角色id查询对应的权限列表
     *
     * @param roleId
     * @return
     */
    public List<SysPermission> getPermissionListByRoleId(Long roleId, Long tenantId) {
        List<SysPermission> sysPermissions = sysPermissionDAO.findPermissionByRole(Arrays.asList(roleId), tenantId);
        return sysPermissions;
    }

    /**
     * 给角色授权
     * 1,先查询出角色所关联的用户
     * 2,再redis删除用户和权限之间的关系
     *
     * @param roleAuthVo
     */
    @Transactional(rollbackFor = BusinessException.class)
    public void setAuth(RoleAuthVO roleAuthVo) {
        List<Long> menuIdList = roleAuthVo.getMenuIdList();
        List<SysPermission> permissionList = selectMenuListByTenant(null, roleAuthVo.getTenantId());
        List<Long> idAll = permissionList.stream().map(SysPermission::getId).collect(Collectors.toList());
        if (!idAll.containsAll(menuIdList)) {
            throw new BusinessException("授权菜单超出租户所有菜单范围");
        }
        //先删除现有拥有菜单
        Long roleId = roleAuthVo.getRoleId();
        sysPermissionDAO.deletePermissionByRoleId(roleId, roleAuthVo.getTenantId());
        sysPermissionDAO.setAuth(roleAuthVo);
        //更新redis下 角色关联用户的权限信息
        List<SysUser> sysUserList = sysUserDAO.selectByRoleId(Arrays.asList(roleId), LoginHelper.getTenantId());
        List<String> list = sysUserList.stream().map(SysUser::getUserName).collect(Collectors.toList());
        cacheEvictHandler.clearCacheByUserName(list);
    }

    /**
     * 生成按钮权限操作
     *
     * @param permissionVo
     */
    @Transactional(rollbackFor = BusinessException.class)
    public void generateButton(PermissionVO permissionVo) {
        //父级菜单id
        Long menuId = permissionVo.getMenuId();
        //父级菜单权限标志
        String parentPermission = permissionVo.getParentPermission();
        List<String> permissions = permissionVo.getPermission();
        String permissionTitles = permissionVo.getPermissionTitles();
        //是否新增
        Integer additional = permissionVo.getAdditional();
        if (additional.intValue() == 1) {
            //删除旧的 再新增新的
            Map<String, Object> map = new HashMap<>(2);
            map.put("pid", menuId);
            sysPermissionDAO.deleteByMap(map);
        }
        String[] titles = permissionTitles.split(",");
        //新增按钮
        for (int index = 0; index < permissions.size(); index++) {
            String title = titles[index];
            String flag = permissions.get(index);
            SysPermission sysPermission = SysPermission.builder().build();
            sysPermission.setName(title);
            sysPermission.setPermissions(parentPermission + ":" + flag);
            sysPermission.setOrderby(index);
            sysPermission.setPid(menuId);
            sysPermission.setType(MenuTypeEnum.BUTTON.getCode());
            sysPermission.setHidden(1);
            sysPermission.setMenuLevel(3);
            sysPermissionDAO.insert(sysPermission);
        }
    }

    @Override
    public List<SysPermission> getUserResources(Long tenantId, Long userId) {
        //2.查询用户权限关联的资源
        List<SysPermission> resourceList = sysPermissionDAO.getResourceByUserName(tenantId, userId);
        if (CollUtil.isNotEmpty(resourceList)) {
            //查询到的资源组装成树节点
            List<SysPermission> permissions = listTreeNodes(resourceList);
            return permissions;
        }
        return null;
    }

    /**
     * 获取当前用户的菜单权限集合
     *
     * @param sysUser
     * @return
     */
    @Override
    public List<String> getUserPermissions(SysUser sysUser) {
        List<SysPermission> resourcesList = new ArrayList<>();
        List<SysRole> roles = roleDAO.getRoleListById(sysUser.getTenantId(), sysUser.getId());
        if (CollUtil.isNotEmpty(roles)) {
            List<Long> roleIds = roles.stream().filter(item -> item != null).map(role -> role.getId()).collect(Collectors.toList());
            List<SysPermission> permissions = sysPermissionDAO.findPermissionByRole(roleIds, sysUser.getTenantId() == null ? LoginHelper.getTenantId() : sysUser.getTenantId());
            resourcesList.addAll(permissions);
        }
        List<String> permissions = new ArrayList<>();
        if (CollUtil.isNotEmpty(resourcesList)) {
            resourcesList.stream().filter(item -> item != null && StringUtil.isNotBlank(item.getPermissions())).forEach(item -> {
                List<String> list = Arrays.asList(item.getPermissions().trim().split(","));
                permissions.addAll(list);
            });
        }
        return permissions;
    }


    /**
     * 获取树结构数据
     *
     * @return
     */
    public List<SysPermission> listTreeNodes(List<SysPermission> allResourceList) {
        //根节点
        List<SysPermission> parentList = new ArrayList<>();
        if (CollUtil.isNotEmpty(allResourceList)) {
            for (SysPermission resource : allResourceList) {
                if (resource.getPid() == 0L || "home".equalsIgnoreCase(resource.getCode())) {
                    parentList.add(resource);
                }
            }
        }
        //返回的树形节点数据
        List<SysPermission> treeNodeList = new ArrayList<>();
        for (SysPermission parent : parentList) {
            //递归查询所有子节点
            SysPermission sysPermission = recursiveTree(parent, allResourceList);
            if (sysPermission != null) {
                treeNodeList.add(sysPermission);
            }
        }
        List<SysPermission> menuList = treeNodeList.stream().collect(Collectors.toList());
        return menuList;
    }

    /**
     * 递归算法解析成树形结构
     */
    public SysPermission recursiveTree(SysPermission parentNode, List<SysPermission> allResourceList) {
        List<SysPermission> childTreeNodes = getChildTree(parentNode.getId(), allResourceList);
        if (CollUtil.isNotEmpty(childTreeNodes)) {
            for (SysPermission child : childTreeNodes) {
                SysPermission permission = recursiveTree(child, allResourceList);
                if(permission != null) {
                    parentNode.getChildrenList().add(permission);
                }
            }
        }
        return parentNode;
    }

    /**
     * 根据父节点ID获取所有子节点
     */
    public List<SysPermission> getChildTree(Long parentId, List<SysPermission> allResourceList) {
        List<SysPermission> childNodes = new ArrayList<>();
        if (CollUtil.isNotEmpty(allResourceList)) {
            for (SysPermission resource : allResourceList) {
                if (parentId.equals(resource.getPid())) {
                    childNodes.add(resource);
                }
            }
        }
        return childNodes;
    }
}
