package com.ikas.ai.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.*;
import com.ikas.ai.auth.model.*;
import com.ikas.ai.auth.model.dto.*;
import com.ikas.ai.auth.model.enums.ProcessType;
import com.ikas.ai.auth.model.vo.ResidualResourcesVO;
import com.ikas.ai.auth.model.vo.SysTenantResourceVO;
import com.ikas.ai.auth.model.vo.SysTenantSingleVO;
import com.ikas.ai.auth.model.vo.SysTenantVO;
import com.ikas.ai.auth.service.*;
import com.ikas.ai.auth.util.FillRuleUtil;
import com.ikas.ai.base.BaseLogDao;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.feign.RemoteAppService;
import com.ikas.ai.common.feign.RemoteHdfsService;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.*;
import com.ikas.ai.enums.SystemType;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.task.Task;
import com.ikas.ai.task.TaskHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @Description: 租户实现类
 * @author: dbh
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class SysTenantServiceImpl extends ServiceImpl<SysTenantDao, SysTenant> implements SysTenantService {

    private final static String ORG_PREFIX = "ORG";

    @Value("${sa-token.token-name}")
    private String tokenPrefix;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysTenantResourceService sysTenantResourceService;
    @Resource
    private SysTenantMenuService sysTenantMenuService;
    @Resource
    private SysTenantComponentService sysTenantComponentService;
    @Resource
    private SysTenantDao sysTenantDAO;
    @Resource
    private SysTenantInitProcessDao sysTenantInitProcessDao;
    @Resource
    private SysTenantResourceDao sysTenantResourceDao;
    @Resource
    private SysTenantMenuDao sysTenantMenuDao;
    @Resource
    private SysRoleMenuDao sysRoleMenuDao;
    @Resource
    private SysTenantComponentDao sysTenantComponentDao;
    @Resource
    private SysRoleComponentDao sysRoleComponentDao;
    @Resource
    private BaseLogDao baseLogDao;
    @Resource
    private LoginLogDao loginLogDao;
    @Resource
    private WorkGroupDao workGroupDao;
    @Resource
    private WorkGroupUserDao workGroupUserDao;
    @Resource
    private SysUserDao sysUserDao;
    @Resource
    private SysRoleDao sysRoleDao;
    @Resource
    private SysUserRoleDao sysUserRoleDao;
    @Resource
    private SysDepartDao sysDepartDao;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private RemoteHdfsService remoteHdfsService;
    @Resource
    private RemoteAppService remoteAppService;
    @Resource
    private TaskHelper taskHelper;

    /**
     * 分页查询
     *
     * @param sysTenant
     * @return
     */
    @Override
    public List<SysTenant> pageQuery(SysTenant sysTenant) {
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtil.isNotBlank(sysTenant.getName()), SysTenant::getName, sysTenant.getName());
        queryWrapper.like(StringUtil.isNotBlank(sysTenant.getTenantNo()), SysTenant::getTenantNo, sysTenant.getTenantNo());
        queryWrapper.eq(sysTenant.getStatus() != null, SysTenant::getStatus, sysTenant.getStatus());
        return sysTenantDAO.selectList(queryWrapper);
    }

    @Override
    public List<SysTenant> queryEffectiveTenant(Collection<Long> idList) {
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysTenant::getId, idList);
        queryWrapper.eq(SysTenant::getStatus, GlobalConstants.STATUS_1);
        //此处查询忽略时间条件
        return super.list(queryWrapper);
    }

    //生成唯一编号
    private static String nextItemNo() {
        JSONObject formData = new JSONObject();
        formData.put("parentId", "TN001");
        //部门编码规则生成器做成公用配置
        String[] codeArray = (String[]) FillRuleUtil.executeRule(GlobalConstants.DEPART, formData);
        return codeArray != null ? codeArray[0] : "TN1000" + System.currentTimeMillis();
    }

    @Override
    public SysTenant getTenantByName(String tenantname) {
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTenant::getName, tenantname);
        SysTenant sysTenant = sysTenantDAO.selectOne(queryWrapper);
        if (ObjectUtil.isNull(sysTenant)) {
            throw new BusinessException("未找到对租户");
        }
        return sysTenant;
    }

    /**
     * 获取租户剩余资源配置
     *
     * @param tenantId
     * @return
     */
    @Override
    public ResidualResourcesVO residualResourcesByTenant(Long tenantId) {
        ResidualResourcesVO residualResourcesVO = new ResidualResourcesVO();
        //获取当前cpu核数和内存总资源
        JSONObject jsonObject = remoteAppService.totalResource(null);
        if (jsonObject == null || jsonObject.isEmpty()) {
            throw new BusinessException("获取系统资源失败，请联系管理员");
        }
        //获取租户的磁盘总资源
        JSONObject diskObject = remoteAppService.totalDiskCapacity();
        if (diskObject == null || diskObject.isEmpty()) {
            throw new BusinessException("获取磁盘容量资源失败，请联系管理员");
        }
        JSONObject dataObject = jsonObject.getJSONObject("data");
        if (dataObject != null && !dataObject.isEmpty()) {
            long coresAll = dataObject.getLongValue("cores");
            long memoryAll = dataObject.getLongValue("memoryGB");
            double diskNumAll = diskObject.getDoubleValue("data");
            long totalCore = 0;
            long totalCpu = 0;
            double totalDisk = 0.0;
            //获取平台已经分配的给租户的资源-只统计启用的租户
            List<SysTenantResource> sysTenantResources = sysTenantResourceDao.selectUseResources();
            if (!CollectionUtil.isEmpty(sysTenantResources)) {
                totalCore = sysTenantResources.stream().map(item -> {
                    String configJson = item.getConfigJson();
                    JSONObject parseObject = JSON.parseObject(configJson);
                    String sparkCpu = parseObject.getString("sparkCpu");
                    String executeCpu = parseObject.getString("executeCpu");
                    String sparkCores = sparkCpu.split("-")[0];
                    String executeCores = executeCpu.split("-")[0];
                    int totalCores = Integer.parseInt(StringUtil.isNotBlank(sparkCores) ? sparkCores : "0") + Integer.parseInt(StringUtil.isNotBlank(executeCores) ? executeCores : "0");
                    return totalCores;
                }).collect(Collectors.summarizingInt(t -> t)).getSum();
                totalCpu = sysTenantResources.stream().map(item -> {
                    String configJson = item.getConfigJson();
                    JSONObject parseObject = JSON.parseObject(configJson);
                    String sparkCpu = parseObject.getString("sparkCpu");
                    String executeCpu = parseObject.getString("executeCpu");
                    String sparkCores = sparkCpu.split("-")[1];
                    String executeCores = executeCpu.split("-")[1];
                    int totalCores = Integer.parseInt(StringUtil.isNotBlank(sparkCores) ? sparkCores : "0") + Integer.parseInt(StringUtil.isNotBlank(executeCores) ? executeCores : "0");
                    return totalCores;
                }).collect(Collectors.summarizingInt(t -> t)).getSum();
                totalDisk = sysTenantResources.stream().map(item -> {
                    String configJson = item.getConfigJson();
                    JSONObject parseObject = JSON.parseObject(configJson);
                    double diskSize = parseObject.getDoubleValue("diskSize");
                    return diskSize;
                }).collect(Collectors.summarizingDouble(t -> t)).getSum();
            }
            residualResourcesVO.setCores(coresAll - totalCore > 0 ? (coresAll - totalCore) : 0);
            residualResourcesVO.setMemory(memoryAll - totalCpu > 0 ? (memoryAll - totalCpu) : 0);
            residualResourcesVO.setDiskCapacity(diskNumAll - totalDisk > 0 ? (diskNumAll - totalDisk) : 0.0);
        }
        return residualResourcesVO;
    }

    @Override
    public SysTenantSingleVO getTenantAdminList(Long tenantId) {
        SysTenant sysTenant = sysTenantDAO.selectById(tenantId);
        if (Objects.isNull(sysTenant)) {
            throw new BusinessException("租户不存在!");
        }
        return BeanUtils.convert(sysTenant, SysTenantSingleVO.class);
    }

    /**
     * 设置租户失效时间
     *
     * @param tenantId
     * @param expireTime
     */
    private void setTenantTokenExpireTime(Long tenantId, Date expireTime) {
        //设置过期缓存，用于网关请求验证
        long seconds = (expireTime.getTime() - System.currentTimeMillis()) / 1000;
        RedisUtil.set(tokenPrefix + ":tenant:" + tenantId, expireTime, seconds);
    }

    //初始化组织数据
    private Long initDepart(SysTenantReqDTO sysTenantReqDTO, Long tenantId) {
        List<SysTenantReqDTO.Admin> list = sysTenantReqDTO.getList();
        LambdaQueryWrapper<SysDepart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDepart::getTenantId, tenantId).and(qw -> qw.eq(SysDepart::getParentId, 0).or().isNull(SysDepart::getParentId));
        SysDepart selectOne = sysDepartDao.selectOne(queryWrapper);
        if (selectOne == null) {
            String account = list.get(0).getTenantAccount();
            JSONObject formData = new JSONObject();
            formData.put("parentId", null);
            formData.put("tenantId", tenantId);
            String[] codeArray = (String[]) FillRuleUtil.executeRule(GlobalConstants.DEPART, formData);
            String orgCode = codeArray != null ? codeArray[0] : "D01";
            SysDepart sysDepart = SysDepart.builder().parentId(0L).departName(sysTenantReqDTO.getName()).tenantId(tenantId).status(GlobalConstants.STATUS_1).orgCode(orgCode).createBy(account).build();
            sysDepartDao.insert(sysDepart);
            return sysDepart.getId();
        } else {
            return selectOne.getId();
        }
    }

    /**
     * 四步汇总提交
     *
     * @param sysTenantSubmitAllReqDTO
     */
    @Override
    @Transactional
    public void submit(SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO) {
        //校验参数
        SysTenantResourceDTO sysTenantResourceDTO = sysTenantSubmitAllReqDTO.getSysTenantResourceDTO();
        sysTenantResourceService.validateParams(sysTenantResourceDTO);
        //保存租户
        Long tenantId = saveTenant(sysTenantSubmitAllReqDTO.getSysTenant());
        //资源配置
        sysTenantResourceDTO.setTenantId(tenantId);
        sysTenantResourceService.resourceSetting(sysTenantResourceDTO);
        //菜单授权
        SysTenantMenuAuthDTO sysTenantMenuAuthDTO = sysTenantSubmitAllReqDTO.getSysTenantMenuAuthDTO();
        sysTenantMenuAuthDTO.setTenantId(tenantId);
        sysTenantMenuService.menuAuth(sysTenantMenuAuthDTO);
        // 组件授权
        SysTenantComponentDTO sysTenantComponentDTO = sysTenantSubmitAllReqDTO.getSysTenantComponentDTO();
        sysTenantComponentDTO.setTenantId(tenantId);
        sysTenantComponentService.componentAuth(sysTenantComponentDTO);
        //初始化租户
        String userName = LoginHelper.getUsername();
        Task task = () -> {
            initTenantResource(tenantId, userName);
        };
        taskHelper.doTask(task);
    }

    /**
     * 校验租户名称唯一性
     *
     * @param tenantName
     * @param tenantId
     */
    private void validateTenantName(String tenantName, Long tenantId) {
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTenant::getName, tenantName);
        SysTenant sysTenant = sysTenantDAO.selectOne(queryWrapper);
        if (sysTenant != null) {
            if (tenantId == null) {
                throw new BusinessException("当前租户名称被占用，请更换租户名称");
            } else {
                if (!sysTenant.getId().equals(tenantId)) {
                    throw new BusinessException("当前租户名称被占用，请更换租户名称");
                }
            }
        }
    }

    @Override
    @Transactional
    public Long saveTenant(SysTenantReqDTO sysTenantReqDTO) {
        validateTenantName(sysTenantReqDTO.getName(), null);
        Date expireDate = new Date();
        //租户有效期
        String usefulLife = sysTenantReqDTO.getUsefulLife();
        Date expireTime = sysTenantReqDTO.getExpireTime();
        switch (usefulLife) {
            case "custom":
                //自定义年限
                if (expireTime == null) {
                    throw new BusinessException("自定义日期必填");
                }
                expireDate = sysTenantReqDTO.getExpireTime();
                break;
            case "3":
                //计算失效时间
                expireDate = DateTimeUtil.getCustomYear(3);
                break;
            case "5":
                //计算失效时间
                expireDate = DateTimeUtil.getCustomYear(5);
                break;
            default:
                throw new BusinessException("有效期参数不合法");
        }
        SysTenant tenant = SysTenant.builder().build();
        BeanUtil.copyProperties(sysTenantReqDTO, tenant);
        tenant.setExpireTime(expireDate);
        //系统生产租户编号
        tenant.setTenantNo(nextItemNo());
        save(tenant);
        Long teantId = tenant.getId();
        //设置默认资源配置信息
        sysTenantResourceService.addTenantResource(teantId);
        //初试化一条组织结构数据
        Long departId = initDepart(sysTenantReqDTO, teantId);
        //新增租户与账号数据
        sysTenantReqDTO.setDepartId(departId);
        sysTenantReqDTO.setId(teantId);
        handleTenantAccount(sysTenantReqDTO, true);
        //设置缓存
        setTenantTokenExpireTime(teantId, expireDate);
        return teantId;
    }

    @Override
    public SysTenantVO getTenantById(Long tenantId) {
        SysTenant sysTenant = getById(tenantId);
        if (ObjectUtil.isNull(sysTenant)) {
            throw new BusinessException("未找到对应实体");
        }
        List<SysUser> list = sysUserService.selectUserListByTenantId(tenantId, true);
        SysTenantVO sysTenantVO = SysTenantVO.builder().build();
        BeanUtil.copyProperties(sysTenant, sysTenantVO);
        List<SysTenantVO.SysTenantAccount> accountList = list.stream().map(sysUser -> {
            SysTenantVO.SysTenantAccount tenantAccount = sysTenantVO.new SysTenantAccount();
            tenantAccount.setUserId(sysUser.getId());
            tenantAccount.setTenantAccount(sysUser.getUserName());
            tenantAccount.setTenantPwd(sysUser.getPassword());
            tenantAccount.setTenantTel(sysUser.getPhone());
            return tenantAccount;
        }).collect(Collectors.toList());
        sysTenantVO.setList(accountList);
        List<SysTenantResourceVO> resources = sysTenantResourceDao.selectListByTenantId(tenantId);
        Map<String, List<SysTenantResourceVO>> listMap = resources.stream().collect(Collectors.groupingBy(SysTenantResourceVO::getConfigType));
        sysTenantVO.setResources(listMap);
        List<SysTenantMenu> menuList = sysTenantMenuDao.selectListByTenantId(tenantId);
        sysTenantVO.setAuthList(menuList);
        List<TemplateNodeDto> componentList = sysTenantComponentService.selectComponentByTenant(null, tenantId);
        sysTenantVO.setComponentAuthList(componentList.stream().map(TemplateNodeDto::getTypeName).collect(Collectors.toList()));
        return sysTenantVO;
    }


    /**
     * 修改接口， 租户编号不允许修改
     *
     * @param tenant
     */
    @Override
    @Transactional
    public void updateTenantById(SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO) {
        Date expireDate = null;
        Long tenantId = sysTenantSubmitAllReqDTO.getId();
        SysTenant tenant = sysTenantDAO.selectById(tenantId);
        Assert.notNull(tenant, "未找到租户数据");
        SysTenantReqDTO sysTenantReqDTO = sysTenantSubmitAllReqDTO.getSysTenant();
        sysTenantReqDTO.setId(tenantId);
        validateTenantName(sysTenantReqDTO.getName(), tenantId);
        //租户有效期
        String usefulLife = sysTenantReqDTO.getUsefulLife();
        Date expireTime = sysTenantReqDTO.getExpireTime();
        switch (usefulLife) {
            case "custom":
                //自定义年限
                if (expireTime == null) {
                    throw new BusinessException("自定义日期必填");
                }
                expireDate = sysTenantReqDTO.getExpireTime();
                if (expireDate.getTime() <= System.currentTimeMillis()) {
                    throw new BusinessException("参数不合法：所选时间需大于当前服务器时间");
                }
                break;
            case "3":
                //计算失效时间
                expireDate = DateTimeUtil.getCustomYear(3);
                break;
            case "5":
                //计算失效时间
                expireDate = DateTimeUtil.getCustomYear(5);
                break;
            default:
                throw new BusinessException("有效期参数不合法");
        }
        BeanUtil.copyProperties(sysTenantReqDTO, tenant, "tenantNo", "status", "createBy", "createTime");
        tenant.setExpireTime(expireDate);
        updateById(tenant);
        SysTenantResourceDTO sysTenantResourceDTO = sysTenantSubmitAllReqDTO.getSysTenantResourceDTO();
        if (sysTenantResourceDTO != null) {
            if (sysTenantResourceDTO.getConfig() == null) {
                //设置默认资源配置信息
                sysTenantResourceService.addTenantResource(tenantId);
            } else {
                sysTenantResourceDTO.setTenantId(tenantId);
                sysTenantResourceService.updateTenantResource(sysTenantResourceDTO);
            }
        }
        //菜单授权
        SysTenantMenuAuthDTO sysTenantMenuAuthDTO = sysTenantSubmitAllReqDTO.getSysTenantMenuAuthDTO();
        sysTenantMenuAuthDTO.setTenantId(tenantId);
        sysTenantMenuService.menuAuth(sysTenantMenuAuthDTO);
        // 组件授权
        SysTenantComponentDTO sysTenantComponentDTO = sysTenantSubmitAllReqDTO.getSysTenantComponentDTO();
        sysTenantComponentDTO.setTenantId(tenantId);
        sysTenantComponentService.componentAuth(sysTenantComponentDTO);
        //初始化一条组织结构数据
        Long departId = initDepart(sysTenantReqDTO, tenantId);
        //新增租户与账号数据
        sysTenantReqDTO.setDepartId(departId);
        handleTenantAccount(sysTenantReqDTO, false);
        //设置缓存
        setTenantTokenExpireTime(tenantId, expireDate);
    }

    /**
     * @param sysTenant 租户数据
     * @param tenantId  租户id
     * @param isAdd     是否是新增租户操作
     */
    //处理租户账号数据
    private void handleTenantAccount(SysTenantReqDTO sysTenant, Boolean isAdd) {
        Long tenantId = sysTenant.getId();
        String uuid = sysTenant.getUuid();
        //前端获取数据
        List<SysTenantReqDTO.Admin> tenantUserList = sysTenant.getList();
        if (isAdd) {
            //写入关联账号数据
            List<SysUser> tenantAccounts = tenantUserList.stream()
                    .map(item -> {
                        String account = item.getTenantAccount();
                        String salt = StringUtil.randomGen(8);
                        String cipherText = item.getTenantPwd();
                        String password = decodePWD(uuid, tenantId, account, cipherText, salt);
                        SysUser sysUser = SysUser.builder()
                                .id(IdUtil.getSnowflakeNextId())
                                .userName(account)
                                .realName(account)
                                .password(password)
                                .phone(item.getTenantTel())
                                .salt(salt)
                                .orgId(sysTenant.getDepartId())
                                .orgCode(ORG_PREFIX + tenantId)
                                .status(GlobalConstants.STATUS_1)
                                .userIdentity(GlobalConstants.STATUS_1)
                                .tenantId(tenantId)
                                .isTenantAdmin(GlobalConstants.STATUS_1)
                                .build();
                        return sysUser;
                    }).collect(Collectors.toList());
            sysUserService.saveBatch(tenantAccounts);
        } else {
            //后台查询租户下所有用户数据
            List<SysUser> list = sysUserService.selectUserListByTenantId(tenantId, false);
            List<Long> userIdList = list.stream().filter(item -> item.getIsTenantAdmin() == 1).map(SysUser::getId).collect(Collectors.toList());
            Map<Long, SysUser> userListMap = list.stream().collect(Collectors.toMap(SysUser::getId, t -> t));
            //新增用户
            tenantUserList.stream().filter(item -> item.getUserId() == null).forEach(item -> {
                addUser(sysTenant, item);
            });
            //修改删除用户
            Map<Long, SysTenantReqDTO.Admin> map = tenantUserList.stream().filter(item -> item.getUserId() != null).collect(Collectors.toMap(SysTenantReqDTO.Admin::getUserId, t -> t));
            tenantUserList.forEach(item -> {
                Long userId = item.getUserId();
                SysTenantReqDTO.Admin admin = map.get(userId);
                if (userIdList.contains(userId)) {
                    SysUser user = selectUser(admin, tenantId);
                    Assert.isTrue(user != null && userId.equals(user.getId()), "当前租户,账号[" + admin.getTenantAccount() + "]已被占用");

                    SysUser sysUser = userListMap.get(userId);
                    sysUser.setUserName(admin.getTenantAccount());
                    String pwd = item.getTenantPwd();
                    try {
                        Assert.isTrue(RedisUtil.haskey(uuid), "公钥已失效，请刷新页面重新获取");
                        String privateKey = RedisUtil.get(uuid);
                        String plainText = CryptoUtils.decryptByRSA(privateKey, pwd);
                        if (!sysUser.getPassword().equals(plainText)) {
                            String salt = StringUtil.randomGen(8);
                            String password = decodePWD(uuid, tenantId, admin.getTenantAccount(), pwd, salt);
                            sysUser.setPassword(password);
                            sysUser.setSalt(salt);
                        }
                        sysUser.setPhone(item.getTenantTel());
                    } catch (Exception e) {
                        log.error("密码解密失败, " + e.getMessage());
                        throw new BusinessException(e.getMessage());
                    }
                    sysUserService.updateById(sysUser);
                    userIdList.remove(userId);
                }
            });
            //删除操作
            if (!CollectionUtil.isEmpty(userIdList)) {
                sysUserService.batchDelete(userIdList, tenantId);
            }
        }
    }

    private SysUser selectUser(SysTenantReqDTO.Admin admin, Long tenantId) {
        //先校验用户名是否占用
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUserName, admin.getTenantAccount());
        queryWrapper.eq(SysUser::getTenantId, tenantId);
        SysUser user = sysUserDao.selectOne(queryWrapper);
        return user;
    }

    //新增用户
    private void addUser(SysTenantReqDTO sysTenant, SysTenantReqDTO.Admin admin) {
        Long tenantId = sysTenant.getId();
        String userName = admin.getTenantAccount();
        String pwd = admin.getTenantPwd();
        String uuid = sysTenant.getUuid();
        //新增操作
        SysUser user = selectUser(admin, tenantId);
        Assert.isNull(user, "当前租户下,账号[" + userName + "]已被占用");
        String salt = StringUtil.randomGen(8);
        String cipherText = admin.getTenantPwd();
        String password = decodePWD(uuid, tenantId, userName, pwd, salt);
        SysUser sysUser = SysUser.builder()
                .id(IdUtil.getSnowflakeNextId())
                .userName(userName)
                .realName(userName)
                .password(password)
                .orgId(sysTenant.getDepartId())
                .orgCode(ORG_PREFIX + tenantId)
                .phone(admin.getTenantTel())
                .salt(salt)
                .status(GlobalConstants.STATUS_1)
                .userIdentity(GlobalConstants.STATUS_1)
                .tenantId(tenantId)
                .isTenantAdmin(GlobalConstants.STATUS_1)
                .build();
        sysUserDao.insert(sysUser);
        //插入用户角色数据
        LambdaQueryWrapper<SysRole> query = new LambdaQueryWrapper<>();
        query.eq(SysRole::getType, SystemType.SYSTEM.value());
        query.eq(SysRole::getTenantId, tenantId);
        SysRole sysRole = sysRoleDao.selectOne(query);
        if (sysRole != null) {
            SysUserRole userRole = SysUserRole.builder().id(IdUtil.getSnowflakeNextId()).userId(sysUser.getId()).roleId(sysRole.getId()).tenantId(tenantId).build();
            sysUserRoleDao.insert(userRole);
        }
    }

    /**
     * rsa解密
     *
     * @param uuid
     * @param tenantId
     * @param userName
     * @param salt
     * @return
     */
    private String decodePWD(String uuid, Long tenantId, String userName, String password, String salt) {
        //生成密码
        String pwd = null;
        try {
            Assert.isTrue(RedisUtil.haskey(uuid), "公钥已失效，请刷新页面重新获取");
            String privateKey = RedisUtil.get(uuid);
            tenantId = tenantId == null ? LoginHelper.getTenantId() : tenantId;
            String plainText = CryptoUtils.decryptByRSA(privateKey, password);
            pwd = PasswordUtil.encrypt(tenantId + "_" + userName, EncryptUtil.md5(plainText), salt);
        } catch (Exception e) {
            log.error("密码解密失败, " + e.getMessage());
            throw new BusinessException("密码解密失败, " + e.getMessage());
        }
        return pwd;
    }


    @Override
    public Integer countUserLinkTenant(Long id) {
        LambdaQueryWrapper<SysUser> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(SysUser::getTenantId, id);
        // 查找出已被关联的用户数量
        return sysUserService.count(userQueryWrapper);
    }

    /**
     * 初始化租户资源
     *
     * @param tenantId
     */
    @Override
    public void initTenantResource(Long tenantId, String userName) {
        RedisUtil.Lock.lock("Lock-" + tenantId, new Thread(() -> {
            SysTenant sysTenant = sysTenantDAO.selectById(tenantId);
            Assert.notNull(sysTenant, "租户数据不存在");
            //已经初始化成功或者已启用
            if (sysTenant.getStatus() == GlobalConstants.STATUS_1) {
                return;
            }
            int status = GlobalConstants.STATUS_1;
            try {
                LambdaQueryWrapper<SysTenantInitProcess> queryWrapper = new LambdaQueryWrapper();
                queryWrapper.eq(SysTenantInitProcess::getTenantId, tenantId);
                List<SysTenantInitProcess> sysTenantInitProcessList = sysTenantInitProcessDao.selectList(queryWrapper);
                status = initMiniIO(sysTenantInitProcessList, tenantId, userName);
                status = initQPS(sysTenantInitProcessList, tenantId, userName);
                status = initHDFS(sysTenantInitProcessList, tenantId, userName);
            } catch (Exception e) {
                //初始化失败
                status = GlobalConstants.STATUS_3;
                log.error("初始化失败, " + e.getMessage(), e);
            }
            //更新状态
            sysTenant.setStatus(status);
            updateById(sysTenant);
        }), () -> new BusinessException("获取锁失败，稍后重试"));
    }

    private int initMiniIO(List<SysTenantInitProcess> tenantInitProcessList, Long tenantId, String userName) {
        String msg = "初始化成功";
        int status = GlobalConstants.STATUS_1;
        List<SysTenantInitProcess> sysTenantInitProcessList = tenantInitProcessList.stream().filter(item -> ProcessType.MiniIO.equals(item.getProcessType())).collect(Collectors.toList());
        SysTenantInitProcess tenantInitProcess = null;
        if (!CollectionUtil.isEmpty(sysTenantInitProcessList)) {
            tenantInitProcess = sysTenantInitProcessList.get(0);
            //兼容历史脏数据，把脏数据给删掉
            if (sysTenantInitProcessList.size() > 1) {
                sysTenantInitProcessList.remove(0);
                sysTenantInitProcessDao.deleteBatchIds(sysTenantInitProcessList.stream().map(SysTenantInitProcess::getId).collect(Collectors.toList()));
            }
        }
        if (tenantInitProcess == null || (tenantInitProcess != null && tenantInitProcess.getStatus() == GlobalConstants.STATUS_3)) {
            try {
                //初始化miniIO分布式存储路径
                status = GlobalConstants.STATUS_1;
                myMinioClient.createBucket(String.valueOf(tenantId));
                msg = "成功";
            } catch (Exception e1) {
                status = GlobalConstants.STATUS_3;
                msg = e1.getMessage();
                log.error("初始化miniIO失败, " + msg);
            }
            if (tenantInitProcess == null) {
                //写入初始化执行记录表
                tenantInitProcess = SysTenantInitProcess.builder()
                        .tenantId(tenantId)
                        .processType(ProcessType.MiniIO)
                        .processDesc("初始化MiniIO" + (status == GlobalConstants.STATUS_1 ? msg : "失败,原因是:" + msg))
                        .status(status)
                        .createBy(userName)
                        .createTime(new Date())
                        .build();
                sysTenantInitProcessDao.insert(tenantInitProcess);
            } else {
                tenantInitProcess.setStatus(status);
                tenantInitProcess.setProcessDesc("初始化RateLimit" + (status == GlobalConstants.STATUS_1 ? msg : "失败,原因是:" + msg));
                sysTenantInitProcessDao.updateById(tenantInitProcess);
            }
        }
        return status;
    }

    private int initQPS(List<SysTenantInitProcess> tenantInitProcessList, Long tenantId, String userName) {
        String msg = "初始化成功";
        int status = GlobalConstants.STATUS_1;
        List<SysTenantInitProcess> sysTenantInitProcessList = tenantInitProcessList.stream().filter(item -> ProcessType.RateLimit.equals(item.getProcessType())).collect(Collectors.toList());
        SysTenantInitProcess tenantInitProcess = null;
        if (!CollectionUtil.isEmpty(sysTenantInitProcessList)) {
            tenantInitProcess = sysTenantInitProcessList.get(0);
            //兼容历史脏数据，把脏数据给删掉
            if (sysTenantInitProcessList.size() > 1) {
                sysTenantInitProcessList.remove(0);
                sysTenantInitProcessDao.deleteBatchIds(sysTenantInitProcessList.stream().map(SysTenantInitProcess::getId).collect(Collectors.toList()));
            }
        }
        if (tenantInitProcess == null || (tenantInitProcess != null && tenantInitProcess.getStatus() == GlobalConstants.STATUS_3)) {
            try {
                //初始化限流配置参数 TODO
                status = GlobalConstants.STATUS_1;
                msg = "成功";
            } catch (Exception e2) {
                //写入初始化执行记录表
                status = GlobalConstants.STATUS_3;
                msg = e2.getMessage();
                log.error("初始化限流失败, " + msg);
            }
            if (tenantInitProcess == null) {
                //写入初始化执行记录表
                tenantInitProcess = SysTenantInitProcess.builder()
                        .tenantId(tenantId)
                        .processType(ProcessType.RateLimit)
                        .processDesc("初始化RateLimit" + (status == GlobalConstants.STATUS_1 ? msg : "失败,原因是:" + msg))
                        .status(status)
                        .createBy(userName)
                        .createTime(new Date())
                        .build();
                sysTenantInitProcessDao.insert(tenantInitProcess);
            } else {
                tenantInitProcess.setStatus(status);
                tenantInitProcess.setProcessDesc("初始化RateLimit" + (status == GlobalConstants.STATUS_1 ? msg : "失败,原因是:" + msg));
                sysTenantInitProcessDao.updateById(tenantInitProcess);
            }
        }
        return status;
    }

    private int initHDFS(List<SysTenantInitProcess> tenantInitProcessList, Long tenantId, String userName) {
        String msg = "初始化成功";
        int status = GlobalConstants.STATUS_1;
        List<SysTenantInitProcess> sysTenantInitProcessList = tenantInitProcessList.stream().filter(item -> ProcessType.HDFS.equals(item.getProcessType())).collect(Collectors.toList());
        SysTenantInitProcess tenantInitProcess = null;
        if (!CollectionUtil.isEmpty(sysTenantInitProcessList)) {
            tenantInitProcess = sysTenantInitProcessList.get(0);
            //兼容历史脏数据，把脏数据给删掉
            if (sysTenantInitProcessList.size() > 1) {
                sysTenantInitProcessList.remove(0);
                sysTenantInitProcessDao.deleteBatchIds(sysTenantInitProcessList.stream().map(SysTenantInitProcess::getId).collect(Collectors.toList()));
            }
        }
        if (tenantInitProcess == null || (tenantInitProcess != null && tenantInitProcess.getStatus() == GlobalConstants.STATUS_3)) {
            try {
                //初始化租户HDFS目录结构 调用远程接口
                JSONObject jsonObject = remoteHdfsService.initModelLibraryPath(tenantId);
                if (!jsonObject.isEmpty() && jsonObject.getIntValue("code") == 200) {
                    status = GlobalConstants.STATUS_1;
                    msg = jsonObject.getString("data");
                } else {
                    status = GlobalConstants.STATUS_3;
                    msg = jsonObject.getString("msg");
                }
            } catch (Exception e3) {
                //写入初始化执行记录表
                status = GlobalConstants.STATUS_3;
                msg = e3.getMessage();
                log.error("初始化HDFS失败, " + e3.getMessage());
                e3.printStackTrace();
            }
            if (tenantInitProcess == null) {
                //写入初始化执行记录表
                tenantInitProcess = SysTenantInitProcess.builder()
                        .tenantId(tenantId)
                        .processType(ProcessType.HDFS)
                        .processDesc("初始化HDFS" + (status == GlobalConstants.STATUS_1 ? "成功,路径：" + msg : "失败,原因是:" + msg))
                        .status(status)
                        .createBy(userName)
                        .createTime(new Date())
                        .build();
                sysTenantInitProcessDao.insert(tenantInitProcess);
            } else {
                tenantInitProcess.setStatus(status);
                tenantInitProcess.setProcessDesc("初始化HDFS" + (status == GlobalConstants.STATUS_1 ? "成功,路径：" + msg : "失败,原因是:" + msg));
                sysTenantInitProcessDao.updateById(tenantInitProcess);
            }
        }
        return status;
    }


    /**
     * 删除租户
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTenantById(String id) {
        List<String> ids = new ArrayList<>();
        if (id.contains(",")) {
            String[] split = id.split(",");
            ids.addAll(Arrays.stream(split).collect(Collectors.toList()));
        } else {
            ids.add(id);
        }
        ids.forEach(tenantId -> {
            SysTenant sysTenant = sysTenantDAO.selectById(tenantId);
            if (sysTenant != null) {
                //销毁
                destroyTenantById(sysTenant);
                //删除
                removeById(tenantId);
                //踢出租户下所有用户
                kickOut(Long.parseLong(tenantId));
                //删除租户相关系统数据
                delRelatedSystemData(sysTenant);
                //删除租户过期时间缓存
                RedisUtil.del(tokenPrefix + ":tenant:" + tenantId);
            }
        });
    }

    /**
     * 删除租户相关系统数据
     *
     * @param sysTenant
     */
    private void delRelatedSystemData(SysTenant sysTenant) {
        //删除租户菜单 t_sys_tenant_menu t_sys_role_menu
        sysTenantMenuDao.deleteByTenantId(sysTenant.getId());
        sysRoleMenuDao.deleteByTenantId(sysTenant.getId());
        //删除租户资源 t_sys_tenant_resource
        sysTenantResourceDao.deleteByTenantId(sysTenant.getId());
        //删除租户初始进程 t_sys_tenant_init_process
        sysTenantInitProcessDao.deleteByTenantId(sysTenant.getId());
        //删除租户组件 t_sys_tenant_component、t_sys_role_component
        sysTenantComponentDao.deleteByTenantId(sysTenant.getId());
        sysRoleComponentDao.deleteByTenantId(sysTenant.getId());
        //删除租户用户对应角色 t_sys_role t_sys_user_role
        sysRoleDao.deleteByTenantId(sysTenant.getId());
        sysUserRoleDao.deleteByTenantId(sysTenant.getId());
        //删除组 t_sys_work_group t_sys_work_group_user
        workGroupDao.deleteByTenantId(sysTenant.getId());
        workGroupUserDao.deleteByTenantId(sysTenant.getId());
        //删除机构 t_sys_depart
        sysDepartDao.deleteByTenantId(sysTenant.getId());
        //删除登录、操作日志 t_sys_operate_log t_sys_login_log
        baseLogDao.deleteByTenantId(sysTenant.getId());
        loginLogDao.deleteByTenantId(sysTenant.getId());
        //删除关联用户数据
        sysUserDao.deleteUserByTenantId(sysTenant.getId());
    }

    /**
     * 销毁租户
     *
     * @param sysTenant
     * @return
     */
    @Transactional
    private void destroyTenantById(SysTenant sysTenant) {
        Long tenantId = sysTenant.getId();
        try {
            //删除资源数据
            JSONObject jsonObject = remoteHdfsService.deleteModelLibraryPath(tenantId);
            if (jsonObject == null || jsonObject.isEmpty() || jsonObject.getIntValue("code") != 200) {
                throw new BusinessException("删除hdfs资源目录失败，" + jsonObject.getString("msg"));
            }
            //删除miniIo路径
            myMinioClient.removeBucket(sysTenant.getId() + "");
            //更新租户状态为99 标记删除
            sysTenantDAO.deleteTenant(tenantId, GlobalConstants.STATUS_99);
            kickOut(tenantId);
        } catch (Exception e) {
            //删除失败，更新状态并记录日志数据 TODO
            sysTenant.setStatus(GlobalConstants.STATUS_99);
            sysTenantDAO.updateById(sysTenant);
        }
    }

    @Override
    public SysTenant getByNo(String tenantNo) {
        return sysTenantDAO.getByNo(tenantNo);
    }

    /**
     * 启用或禁用状态
     *
     * @param tenantId
     */
    @Override
    @Transactional
    public void isActivate(Long tenantId, Boolean isActivate) {
        SysTenant sysTenant = sysTenantDAO.selectById(tenantId);
        Assert.notNull(sysTenant, "租户数据不存在");
        Integer status = sysTenant.getStatus();
        if (isActivate && status == GlobalConstants.STATUS_1) {
            return;
        }
        if (!isActivate && status == GlobalConstants.STATUS_2) {
            return;
        }
        if (status != GlobalConstants.STATUS_1 && status != GlobalConstants.STATUS_2) {
            throw new BusinessException("请先初始化租户");
        }
        sysTenant.setStatus(isActivate ? GlobalConstants.STATUS_1 : GlobalConstants.STATUS_2);
        updateById(sysTenant);
        //禁用 全部踢下线
        if (!isActivate) {
            kickOut(sysTenant.getId());
        }
    }

    /**
     * 踢出当前租户下所有用户
     *
     * @param tenantId
     */
    private void kickOut(Long tenantId) {
        List<SysUser> sysUserList = sysUserService.selectUserListByTenantId(tenantId, false);
        if (sysUserList == null || sysUserList.isEmpty()) {
            return;
        }
        sysUserList.stream().forEach(sysUser -> StpUtil.kickout(sysUser.getId()));
    }

}
