package com.ikas.ai.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.auth.dao.*;
import com.ikas.ai.auth.handler.CacheEvictHandler;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.dto.SysUserReqDTO;
import com.ikas.ai.auth.model.dto.UserListReqDTO;
import com.ikas.ai.auth.model.dto.UserRoleReqDTO;
import com.ikas.ai.auth.model.vo.SysUserVO;
import com.ikas.ai.auth.service.SysPermissionService;
import com.ikas.ai.auth.service.SysRoleService;
import com.ikas.ai.auth.service.SysTenantComponentService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.*;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.*;
import com.ikas.ai.enums.FileOwnerEnum;
import com.ikas.ai.enums.MimeTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.utils.FileUtil;
import com.tangzc.mpe.bind.Binder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings("all")
public class SysUserServiceImpl extends ServiceImpl<SysUserDao, SysUser> implements SysUserService {


    @Resource
    private SysPermissionService sysPermissionService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SysUserDao sysUserDAO;
    @Resource
    private SysDepartDao sysDepartDAO;
    @Resource
    private SysRoleDao sysRoleDao;
    @Resource
    private WorkGroupDao workGroupDao;
    @Resource
    private SysTenantDao sysTenantDao;
    @Resource
    private CacheEvictHandler cacheEvictHandler;
    @Resource
    private SysTenantComponentService sysTenantComponentService;

    /**
     * 分页查询
     * @param userListReqDTO 查询对象
     * @return
     */
    @Override
    public List<SysUserVO> pageQuery(UserListReqDTO userListReqDTO) {
        List<SysUserVO> result = new ArrayList<>();
        try {
            SysUser sysUser = SysUser.builder().build();
            sysUser.setTenantId(LoginHelper.getTenantId());
            if(!LoginHelper.isTenantAdmin() && !LoginHelper.isAdmin()) {
                sysUser.setCreateBy(LoginHelper.getUsername());
            }
            sysUser.setUserName(userListReqDTO.getUserName());
            sysUser.setRealName(userListReqDTO.getRealName());
            sysUser.setPhone(userListReqDTO.getPhone());
            sysUser.setEmail(userListReqDTO.getEmail());
            sysUser.setOrgId(userListReqDTO.getOrgId());
            sysUser.setGroupId(userListReqDTO.getGroupId());
            if(StringUtil.isNotBlank(userListReqDTO.getStartTime())) {
                sysUser.setSTime(DateTimeUtil.getDate(userListReqDTO.getStartTime()));
            }
            if(StringUtil.isNotBlank(userListReqDTO.getEndTime())) {
                sysUser.setETime(DateTimeUtil.getDate(userListReqDTO.getEndTime()));
            }
            result = sysUserDAO.listPage(sysUser);
            Binder.bind(result);
        } catch (Exception e) {
            log.error("查询用户分页数据出错," + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 查询与当前角色id未绑定的用户列表
     * @param roleId
     * @param queryParam
     * @param status
     * @return
     */
    @Override
    public List<SysUserVO> pageQueryByRoleId(String roleId, String queryParam, Integer status) {
        List<SysUserVO> result = sysUserDAO.pageQueryByRoleId(roleId, queryParam, status, LoginHelper.getTenantId());
        Binder.bind(result);
        return result;
    }

    @Override
    public List<SysUserVO> queryAllUserByTenant(Long tenantId) {
        LambdaQueryWrapper<SysUser> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(SysUser::getTenantId, tenantId);
        lambdaQueryWrapper.eq(SysUser::getStatus, GlobalConstants.STATUS_1);
        List<SysUser> list = list(lambdaQueryWrapper);
        return list.stream().map(u -> {
            SysUserVO sysUserVO = BeanUtils.convert(u, SysUserVO.class);
            sysUserVO.setId(u.getId());
            return sysUserVO;
        }).collect(Collectors.toList());
    }


    /**
     * 获取用户信息
     * @param userId 用户id
     * @return
     */
    @Override
    public SysUser getUserById(Long userId) {
        Long tenantId = LoginHelper.getTenantId();
        SysUser sysUser = sysUserDAO.selectById(userId);
        if(sysUser != null){
            //查询用户角色信息
            List<SysRole> listSysRole = this.getRoleListByUserId(tenantId , userId);
            List<String> idList = listSysRole.stream().filter(item -> item != null).map(item -> String.valueOf(item.getId())).collect(Collectors.toList());
            sysUser.setRoleIds(idList);
        }
        return sysUser;
    }

    private List<SysRole> getRoleListByUserId(Long tenantId, Long userId) {
        List<SysRole> sysRoles = sysRoleService.getRoleListByUserId(tenantId, userId);
        return sysRoles;
    }

    /**
     * 获取用户信息
     * @param userName
     * @return
     */
    @Override
    public SysUser getUserByUserName(String userName) {
        if(StringUtil.isBlank(userName)){
            return null;
        }
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getTenantId, LoginHelper.getTenantId());
        queryWrapper.eq(SysUser::getUserName, userName);
        SysUser sysUser = sysUserDAO.selectOne(queryWrapper);
        if(sysUser == null){
            return null;
        }
        checkUserStatus(sysUser);
        return buidlSysUser(sysUser);
    }

    //检查用户状态信息
    public void checkUserStatus(SysUser sysUser){
        //判断租户状态
        Long tenantId = sysUser.getTenantId();
        if(tenantId.equals(TokenConstants.USER_TENANT_ID_VALUE) || LoginHelper.isAdmin()){
            //内置系统root租户跳过检查
            return;
        }
        SysTenant sysTenant = sysTenantDao.selectById(tenantId);
        if(sysTenant == null){
            throw new BusinessException("当前租户已被删除，请联系管理员");
        }
        switch (sysTenant.getStatus()){
            case 2:
                throw new BusinessException("当前租户已被锁定，请联系管理员");
            case 99:
                throw new BusinessException("当前租户已被删除，请联系管理员");
        }
        //判断用户是否禁用
        switch (sysUser.getStatus()){
            case 0:
                throw new BusinessException("您的账号已被锁定，请联系管理员");
            case 2:
                throw new BusinessException("您的账号已被删除，请联系管理员");
        }
    }

    //补充用户信息
    private SysUser buidlSysUser(SysUser sysUser){
        Long tenantId = sysUser.getTenantId();
        Long orgId = sysUser.getOrgId();
        if(orgId != null){
            SysDepart sysDepart = sysDepartDAO.selectById(orgId);
            String departName = Optional.ofNullable(sysDepart).map(SysDepart::getDepartName).orElse(null);
            sysUser.setOrgName(departName);
        }
        //查询用户拥有的角色集合
        List<SysRole> list = getRoleListByUserId(tenantId , sysUser.getId());
        if(CollUtil.isNotEmpty(list)){
            sysUser.setRoleIds(list.stream().map(item -> String.valueOf(item.getId())).collect(Collectors.toList()));
            sysUser.setRoleList(list.stream().map(SysRole::getPermission).collect(Collectors.toList()));
            sysUser.setRoleName(list.stream().map(SysRole::getName).collect(Collectors.joining(",")));
        }
        //获取菜单路由集合
        List<SysPermission> menuStrList = sysPermissionService.getUserResources(tenantId ,sysUser.getId());
        sysUser.setMenuList(menuStrList);
        List<String> permissions = new ArrayList<>();
        //超级管理员直接拥有全部权限
        if(LoginHelper.isAdmin()){
            List<String>  all = sysPermissionService.selectAll();
            for (int i = 0; i < all.size(); i++) {
                String str = all.get(i);
                if(StringUtil.isBlank(str)){
                    continue;
                }
                if(str.contains(",")){
                    List<String> asList = Arrays.asList(str.split(","));
                    permissions.addAll(asList);
                } else {
                    permissions.add(str);
                }
            }
            sysUser.setPermissionList(permissions);
            return sysUser;
        }
        //查询用户菜单权限集合
        List<String> permissionList = sysPermissionService.getUserPermissions(sysUser);
        if(CollUtil.isNotEmpty(permissionList)) {
            permissionList.stream().filter(item -> StringUtil.isNotBlank(item)).forEach(item -> {
                List<String> permissList = Arrays.asList(item.trim().split(","));
                permissions.addAll(permissList);
            });
            sysUser.setPermissionList(permissions);
        }
        // 查询用户内置组件权限集合
        List<TemplateNodeDto> componentList = sysTenantComponentService.getUserComponents(sysUser);
        if (CollUtil.isNotEmpty(componentList)) {
            sysUser.setComponentList(componentList);
        }
        return sysUser;
    }

    /**
     * 获取用户信息--包含角色信息
     * @param userName
     * @return
     */
    @Override
    public SysUserVO getUserVo(String userName) {
        return sysUserDAO.getUser(userName, LoginHelper.getTenantId());
    }

    //获取部门orgCode
    private String getOrgCode(Long deptId){
        SysDepart sysDepart = sysDepartDAO.selectById(deptId);
        String orgCpde = Optional.ofNullable(sysDepart).orElseGet(() -> SysDepart.builder().build()).getOrgCode();
        return orgCpde;
    }

    /**
     * rsa解密
     * @param uuid
     * @param tenantId
     * @param userName
     * @param salt
     * @return
     */
    private String decodePWD(String uuid, Long tenantId,String userName, String password, String salt){
        //生成密码
        String pwd = null;
        try {
            Assert.isTrue(RedisUtil.haskey(uuid), "公钥已失效，请刷新页面重新获取");
            String privateKey = RedisUtil.get(uuid);
            tenantId = tenantId == null ? LoginHelper.getTenantId() : tenantId;
            String plainText = CryptoUtils.decryptByRSA(privateKey, password);
            pwd = PasswordUtil.encrypt(tenantId + "_" + userName, EncryptUtil.md5(plainText), salt);
        } catch (Exception e){
            log.error("密码解密失败, " + e.getMessage());
            throw new BusinessException("密码解密失败, " + e.getMessage());
        }
        return pwd;
    }

    /**
     * 保存用户信息
     *
     * @param sysUser
     */
    @Override
    @Transactional
    public void saveUser(SysUser sysUser) {
        if (StringUtils.isBlank(sysUser.getPassword())) {
            sysUser.setPassword("#Abc123456");
        }
        //如果不传值 默认则是禁用状态
        if (sysUser.getStatus() == null) {
            sysUser.setStatus(GlobalConstants.STATUS_0);
        }
        //生成盐值
        String salt = StringUtil.randomGen(8);
        sysUser.setSalt(salt);
        salt = StringUtil.isNotBlank(salt) ? salt : StringUtil.randomGen(8);
        sysUser.setSalt(salt);
        String decodePWD = decodePWD(sysUser.getUuid(), sysUser.getTenantId(), sysUser.getUserName(), sysUser.getPassword(), salt);
        sysUser.setPassword(decodePWD);
        sysUser.setOrgCode(getOrgCode(sysUser.getOrgId()));
        sysUser.setIsTenantAdmin(GlobalConstants.STATUS_0);
        sysUserDAO.insert(sysUser);
        checkRole(sysUser.getRoleIds());

        //插入用户于角色之间的关系
        List<Long> userRoleIds = sysUser.getRoleIds() != null ? sysUser.getRoleIds().stream().map(item-> Long.valueOf(item)).collect(Collectors.toList()) : null;
        if (!CollectionUtil.isEmpty(userRoleIds)) {
            sysRoleDao.insertUserRole(sysUser.getTenantId(), sysUser.getId(), userRoleIds);
            //更新redis 用户权限信息
            List<String> userNames = Lists.newArrayList();
            userNames.add(sysUser.getUserName());
            cacheEvictHandler.clearCacheByUserName(userNames);
        }
    }

    //校验角色是否合法
    private void checkRole(List<String> roleIds){
        List<SysRole> list = sysRoleDao.selectBatchIds(roleIds.stream().map(Long::valueOf).collect(Collectors.toList()));
        if(CollectionUtil.isEmpty(list)) {
            return;
        }
        List<String> permissions = list.stream().map(SysRole::getPermission).collect(Collectors.toList());
        Assert.isFalse( !TokenConstants.USER_TENANT_ID_VALUE.equals(LoginHelper.getTenantId()) && permissions.contains(UserConstants.SYS_SUPER_ROLE_KEY) , "非法操作，系统管理角色禁止授权");
    }

    @Override
    public void saveLdapUser(SysUser sysUser) {
        //如果不传值 默认则是禁用状态
        if (sysUser.getStatus() == null) {
            sysUser.setStatus(GlobalConstants.STATUS_0);
        }
        //生成盐值
        String salt = StringUtil.randomGen(8);
        sysUser.setSalt(salt);
        salt = StringUtil.isNotBlank(salt) ? salt : StringUtil.randomGen(8);
        sysUser.setSalt(salt);
        String decodePWD = decodePWD(sysUser.getUuid(), sysUser.getTenantId(), sysUser.getUserName(), sysUser.getPassword(), salt);
        sysUser.setPassword(decodePWD);
        sysUser.setOrgCode(getOrgCode(sysUser.getOrgId()));
        sysUser.setIsTenantAdmin(GlobalConstants.STATUS_0);
        sysUserDAO.insert(sysUser);

        //插入用户于角色之间的关系
        List<Long> userRoleIds = sysUser.getRoleIds() != null ? sysUser.getRoleIds().stream().map(item-> Long.valueOf(item)).collect(Collectors.toList()) : null;
        if (!CollectionUtil.isEmpty(userRoleIds)) {
            sysRoleDao.insertUserRole(sysUser.getTenantId(), sysUser.getId(), userRoleIds);
        }
    }

    /**
     * 修改用户信息
     * 删除用于redis权限缓存信息
     * @param sysUserReqDTO
     */
    @Override
    @Transactional
    public void updateUser(SysUserReqDTO sysUserReqDTO) {
        Assert.isTrue(sysUserReqDTO.getId() != null, "用户ID必填");
        SysUser sysUser = this.getById(sysUserReqDTO.getId());
        Assert.notNull(sysUser, "该用户不存在");
        Assert.isFalse(TokenConstants.ADMIN.equals(sysUser.getUserName()) ,"您无权操作root用户");
        String userName = sysUser.getUserName();
        String password = sysUser.getPassword();
        sysUser.setUserName(userName).setRealName(sysUserReqDTO.getRealName())
                .setPassword(sysUserReqDTO.getPassword())
                .setGender(sysUserReqDTO.getGender())
                .setPhone(sysUserReqDTO.getPhone())
                .setOrgId(sysUserReqDTO.getOrgId())
                .setEmail(sysUserReqDTO.getEmail())
                .setGroupId(sysUserReqDTO.getGroupId())
                .setPostId(sysUserReqDTO.getPostId())
                .setRoleIds(sysUserReqDTO.getRoleIds())
                .setStatus(sysUserReqDTO.getStatus() == null ? sysUser.getStatus() : sysUserReqDTO.getStatus())
                .setAddress(sysUserReqDTO.getAddress())
                .setUuid(sysUserReqDTO.getUuid())
                .setDescription(sysUserReqDTO.getDescription());
        if (StringUtils.isNotBlank(sysUserReqDTO.getPassword())) {
            String salt = sysUser.getSalt();
            salt = StringUtil.isNotBlank(salt) ? salt : StringUtil.randomGen(8);
            sysUser.setSalt(salt);
            String decodePWD = decodePWD(sysUser.getUuid(), sysUser.getTenantId(), userName , password, salt);
            sysUser.setPassword(decodePWD);
        } else {
            //不做修改
            sysUser.setPassword(password);
        }
        sysUser.setOrgCode(getOrgCode(sysUser.getOrgId()));
        sysUserDAO.updateById(sysUser);
        //自定义实现方式
        //this.update(WrappersFactory.updateWithNullField(sysUser).eq(SysUser::getId, sysUser.getId()));

        checkRole(sysUser.getRoleIds());
        //更新用户所对应的角色
        List<Long> roles = sysUser.getRoleIds() != null ? sysUser.getRoleIds().stream().map(id -> Long.valueOf(id)).collect(Collectors.toList()) : null;
        if (CollUtil.isNotEmpty(roles)) {
            Long tenantId = sysUser.getTenantId();
            Long userId = sysUser.getId();
            //先删除原来的用户角色关系，然后再插入新的用户角色关系
            sysRoleDao.deleteRoleByUserId(tenantId, userId);
            sysRoleDao.insertUserRole(tenantId, userId, roles);
            //更新redis 用户权限信息
            List<String> userNames = Lists.newArrayList();
            userNames.add(sysUser.getUserName());
            cacheEvictHandler.clearCacheByUserName(userNames);
        }
        //如果修改了密码 需要重新登录
        if (StringUtils.isNotBlank(sysUserReqDTO.getPassword())) {
            StpUtil.kickout(sysUser.getId());
        }
    }

    @Override
    public void setUserInfo(SysUserReqDTO sysUserReqDTO) {
        Assert.isTrue(sysUserReqDTO.getId() != null, "用户ID必填");
        Assert.isTrue(LoginHelper.getUserId().equals(sysUserReqDTO.getId()), "您无权操作他人数据");
        updateUser(sysUserReqDTO);
    }

    /**
     * 更改用户登录时间
     * @param id
     */
    @Override
    @Async
    public void updateUserLoginTimeById(Long id) {
        sysUserDAO.updateLastLoginTime(id);
    }

    /**
     * 更新用户头像
     *
     * @param sysUser
     */
    @Override
    public void updateUserAvatar(SysUser sysUser) {
        sysUserDAO.updateUserAvatar(sysUser);
    }


    /**
     * 删除用户
     * 需要删除redis当前用户权限信息
     * @param id 用户id
     */
    @Override
    @Transactional
    public void deleteUsers(Long tenantId, String id) {
        List<String> ids = Arrays.asList(id.split(","));
        List<String> userNames = sysUserDAO.selectByIds(ids);
        if (userNames.contains(TokenConstants.ADMIN)) {
            throw new BusinessException("root账户禁止删除");
        }
        if (ids.size() == 1) {
            this.removeById(Long.parseLong(id));
            sysRoleDao.deleteRoleByUserId(tenantId, Long.parseLong(id));
        } else {
            this.removeByIds(ids);
            for (int i = 0; i < ids.size(); i++) {
                sysRoleDao.deleteRoleByUserId(tenantId, Long.parseLong(ids.get(i)));
            }
        }
        for (int i = 0; i < ids.size(); i++) {
            StpUtil.kickout(ids.get(i));
        }
        //删除用户权限缓存
        cacheEvictHandler.clearCacheByUserName(userNames);
    }

    /**
     * 插入用户和角色之间的关系
     * 需要更新redis 当前用户权限信息
     * @param userRoleReqDTO
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void setUserRole(UserRoleReqDTO userRoleReqDTO) {
        List<Long> userList = userRoleReqDTO.getUserId();
        List<Long> roleList = userRoleReqDTO.getRoleId();
        //删除redis用户关联的权限信息
        List<SysUser> sysUsers = sysUserDAO.selectBatchIds(userList);
        for (int i = 0; i < sysUsers.size(); i++) {
            SysUser user = sysUsers.get(i);
            Long userId = user.getId();
            Long tenantId = userRoleReqDTO.getTenantId();
            String userName = user.getUserName();
            //先删除用户已有得角色列表
            sysRoleDao.deleteRoleByUserId(tenantId,userId);
            //再插入新的角色关系
            sysRoleDao.insertUserRole(tenantId, userId, roleList);
        }
        //更新缓存
        List<String> keys = sysUsers.stream().map(SysUser::getUserName).collect(Collectors.toList());
        cacheEvictHandler.clearCacheByUserName(keys);
    }

    /**
     * 获取用户列表 0禁用，1启用
     * @return
     */
    @Override
    public List<JSONObject> getUserList() {
        List<JSONObject> list = new ArrayList<>();
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status",1);
        List<SysUser> sysUsers = sysUserDAO.selectList(queryWrapper);
        sysUsers.forEach(item->{
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userName",item.getUserName());
            jsonObject.put("realName",item.getRealName());
            list.add(jsonObject);
        });
        return list;
    }

    @Override
    public List<Long> listUserIdByUserName(String[] userNames) {
        List<Long> list = lambdaQuery()
                .select(SysUser::getId)
                .in(SysUser::getUserName, userNames)
                .list().stream()
                .map(SysUser::getId).collect(Collectors.toList());
        return list;
    }

    /**
     * 根据角色id查询用户集合信息
     * @param roleId
     * @return
     */
    @Override
    public List<SysUser> selectByRoleId(Long roleId) {
        return sysUserDAO.selectByRoleId(Arrays.asList(roleId), LoginHelper.getTenantId());
    }

    /**
     * 获取用户名
     * @param userIds 用户id集合
     * @return 结果集
     */
    @Override
    public Map<Long, String> nameMap(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().in(SysUser::getId, userIds).list().stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUserName));
    }

    /**
     * 获取租户ID集合
     *
     * @param userIds
     * @return
     */
    @Override
    public Map<Long, Long> tenantIdMap(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().in(SysUser::getId, userIds).list().stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getTenantId));
    }

    /**
     * 上传图片头像
     * @param file
     * @return
     */
    @Override
    public String uploadAvatar(MultipartFile file) {
        try {
            Assert.state(file!=null && !file.isEmpty() , "图片不能为空");
            // 获取文件名
            long fileSize = file.getSize();
            Assert.state(fileSize / 1024 / 1024 <= 2, "图片大小不能大于2M");

            //获取文件类型
            String suffixName = ImageTypeUtil.getImageType(file.getInputStream());
            String[] imgTypes = new String[]{"jpeg", "jpg", "png", "svg"};
            String contentType = file.getContentType();
            if(contentType.equals(MimeTypeEnum.SVG.getMimeType())){
                suffixName = MimeTypeEnum.SVG.getExtension();
            } else {
                Assert.state(Arrays.asList(imgTypes).indexOf(suffixName) != -1, "只支持jpeg,jpg,png,svg几种图片格式");
            }
            log.info("上传图片类型是:{}", suffixName);
            // 设置文件存储路径
            String uuid = IdUtil.fastUUID();
            String dateDir = DateTimeUtil.getSimpleDateString();
            String path = FileUtil.concatPath(FileOwnerEnum.USER_AVATAR.getPath(),dateDir,uuid + "." + suffixName);
            String fullPath = FileUtil.withBasePath(path);
            log.info("--------->服务器存储图片路径:" + fullPath);
            //图片访问路径
            String realPath = FileUtil.concatPath(GlobalConstants.VIEW_FILE_URL , dateDir,uuid + "." + suffixName);
            log.info("--------->网络访问图片路径:"+realPath);

            File dest = new File(fullPath);
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                // 新建文件夹
                dest.getParentFile().mkdirs();
            }
            //文件写入
            file.transferTo(dest);
            return realPath;
        } catch (Exception e) {
            log.error("上传文件失败:" + e.getMessage());
            throw new BusinessException("图片上传失败,"+e.getMessage());
        }
    }


    @Override
    public HashMap<String, List<String>> getAuthOfNameInfo(List<Long> userIds, List<Long> roleIds, List<Long> groupIds) {
        HashMap<String, List<String>> map = new HashMap<>();
        List<String> userNames = new ArrayList<>();
        List<String> roleNames = new ArrayList<>();
        List<String> groupNames = new ArrayList<>();

        if (!CollectionUtils.isEmpty(userIds)) {
            List<SysUser> sysUsers = this.listByIds(userIds);
            userNames = sysUsers.stream().map(SysUser::getRealName).collect(Collectors.toList());
        }

        if (!CollectionUtils.isEmpty(roleIds)) {
            List<SysRole> sysRoles = sysRoleDao.selectBatchIds(roleIds);
            roleNames = sysRoles.stream().map(SysRole::getName).collect(Collectors.toList());
        }

        if (!CollectionUtils.isEmpty(groupIds)) {
            List<WorkGroup> workGroups = workGroupDao.selectBatchIds(groupIds);
            groupNames = workGroups.stream().map(WorkGroup::getName).collect(Collectors.toList());
        }
        map.put("userIds", userNames);
        map.put("roleIds", roleNames);
        map.put("groupIds", groupNames);
        return map;
    }

    @Override
    public SysUser getUserInfo(String userName) {
        SysUser sysUser = this.getUserByUserName(userName);
        StpUtil.getTokenSession().set(GlobalConstants.LOGIN_USER_KEY, sysUser);
        return sysUser;
    }

    /**
     * 获取租户下所有用户信息 --- 只查询有效用户
     * @param tenantId 租户id
     * @param isTenantAdmin 是否只查询属于租户管理员的用户
     * @return
     */
    @Override
    public List<SysUser> selectUserListByTenantId(Long tenantId, boolean isTenantAdmin) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getStatus, GlobalConstants.STATUS_1);
        queryWrapper.eq(true == isTenantAdmin, SysUser::getIsTenantAdmin , isTenantAdmin);
        queryWrapper.eq(SysUser::getTenantId, tenantId);
        return list(queryWrapper);
    }

    /**
     * 启用，禁用用户
     * @param userId
     * @param state
     */
    @Override
    public void isActive(Long userId, Boolean state) {
        SysUser sysUser = sysUserDAO.selectById(userId);
        Assert.notNull(sysUser, "用户不存在");
        boolean tenantAdmin = LoginHelper.isTenantAdmin();
        if(!tenantAdmin && !userId.equals(sysUser.getId())){
            throw new BusinessException("无权操作他人数据");
        }
        sysUser.setStatus(state.equals(true) ? GlobalConstants.STATUS_1 : GlobalConstants.STATUS_0);
        sysUserDAO.updateById(sysUser);
        if(!state) {
            StpUtil.kickout(userId);
        }
    }

    /**
     * 批量删除用户数据
     * @param userIdList
     * @param tenantId
     */
    @Override
    public void batchDelete(List<Long> userIdList, Long tenantId) {
        sysUserDAO.deleteBatchByIds(tenantId,userIdList);
    }

    /**
     * 获取登录用户信息
     * @param userName
     * @param tenantId
     * @return
     */
    @Override
    public SysUser getLoginUser(String userName, Long tenantId) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUserName, userName);
        queryWrapper.eq(SysUser::getTenantId, tenantId);
        SysUser sysUser = getOne(queryWrapper);
        Assert.notNull(sysUser, ()-> new BusinessException("用户名或密码错误"));
        return sysUser;
    }

    /**
     * 重置密码
     * @param userId
     * @param password
     * @param uuid
     */
    @Override
    public void resetPwd(Long userId, String password, String uuid) {
        /*if(!LoginHelper.isTenantAdmin()){
            Assert.isTrue(LoginHelper.getUserId().equals(userId) ,"非法操作, 无权操作他人数据");
        }*/
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getTenantId, LoginHelper.getTenantId());
        queryWrapper.eq(SysUser::getId, userId);
        SysUser sysUser = sysUserDAO.selectOne(queryWrapper);
        Assert.notNull(sysUser, "用户数据不存在");
        String pwd = decodePWD(uuid, sysUser.getTenantId(), sysUser.getUserName(), password, sysUser.getSalt());
        sysUser.setPassword(pwd);
        sysUserDAO.updateById(sysUser);
        //解除锁定
        String key = CacheConstants.PWD_ERR_CNT_KEY + sysUser.getUserName();
        RedisUtil.deleteObject(key);
        //踢掉下线
        StpUtil.kickout(userId);
    }

    /**
     * 修改用户密码
     * @param oldpwd
     * @param newpwd
     * @param uuid
     */
    @Override
    public void updatePassword(String oldpwd, String newpwd, String uuid) {
        SysUser sysUser = this.getById(LoginHelper.getUserId());
        Assert.notNull(sysUser,"用户不存在");
        String pwd = decodePWD(uuid, sysUser.getTenantId(), sysUser.getUserName(), oldpwd, sysUser.getSalt());
        if(!sysUser.getPassword().equals(pwd)){
            throw new BusinessException("原始密码输入错误");
        }
        String decodepwd = decodePWD(uuid, sysUser.getTenantId(), sysUser.getUserName(), newpwd, sysUser.getSalt());
        sysUser.setPassword(decodepwd);
        updateById(sysUser);
        //重新登录
        StpUtil.kickout(sysUser.getId());
    }



}
