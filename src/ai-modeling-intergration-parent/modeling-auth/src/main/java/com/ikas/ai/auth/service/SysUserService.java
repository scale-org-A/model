package com.ikas.ai.auth.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.dto.SysUserReqDTO;
import com.ikas.ai.auth.model.dto.UserListReqDTO;
import com.ikas.ai.auth.model.dto.UserRoleReqDTO;
import com.ikas.ai.auth.model.vo.SysUserVO;
import com.ikas.ai.common.model.SysUser;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

public interface SysUserService extends IService<SysUser> {

    /**
     * 查询用户分页列表
     * @param userListReqDTO
     * @return
     */
    public List<SysUserVO> pageQuery(UserListReqDTO userListReqDTO);

    /**
     * 查询与当前角色没有绑定的用户列表
     * @param roleId
     * @param queryParam
     * @param status
     * @return
     */
    List<SysUserVO> pageQueryByRoleId(String roleId, String queryParam, Integer status);

    /**
     * 获取当前租户下的用户
     *
     * @param tenantId
     * @return
     */
    List<SysUserVO> queryAllUserByTenant(Long tenantId);

    public SysUser getUserById(Long userId);

    public SysUser getUserByUserName(String userName);

    SysUser getUserInfo(String userName);

    public SysUserVO getUserVo(String userName);

    public void saveUser(SysUser sysUser);

    public void saveLdapUser(SysUser sysUser);

    public void updateUser(SysUserReqDTO sysUserReqDTO);

    public void setUserInfo(SysUserReqDTO sysUserReqDTO);

    public void updateUserLoginTimeById(Long id);

    public void updateUserAvatar(SysUser sysUser);

    public void deleteUsers(Long tenantId,String id);

    public void setUserRole(UserRoleReqDTO userRoleReqDTO);

    public List<JSONObject> getUserList();

    public List<Long> listUserIdByUserName(String[] userNames);

    public List<SysUser> selectByRoleId(Long roleId);

    public Map<Long, String> nameMap(Collection<Long> userIds);

    List<SysUser> selectUserListByTenantId(Long tenantId, boolean isTenantAdmin);

    void isActive(Long userId, Boolean state);

    void batchDelete(List<Long> userIdList, Long tenantId);

    SysUser getLoginUser(String userName, Long tenantId);

    void resetPwd(Long userId, String password, String uuid);

    void updatePassword(String oldpwd, String newpwd, String uuid);

    Map<Long, Long> tenantIdMap(Set<Long> userIds);

    String uploadAvatar(MultipartFile file);

    HashMap<String, List<String>> getAuthOfNameInfo(List<Long> userIds, List<Long> roleIds, List<Long> groupIds);

}
