package com.ikas.ai.resourcecenter.module.authorization.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.MyAuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.ObjectAuthorizationLogDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.ObjectAuthorizationLog;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizationDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizedDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationRecordsVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationResultVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizedVO;
import com.ikas.ai.resourcecenter.module.authorization.service.MyAuthorizationService;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.authorization.strategy.factory.AuthDataFactory;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MyAuthorizationServiceImpl implements MyAuthorizationService {

    @Resource
    private AuthDataFactory authDataFactory;
    @Resource
    private MyAuthorizationDao myAuthorizationDao;
    @Resource
    private SysWorkGroupDao sysWorkGroupDao;
    @Resource
    private ObjectAuthorizationLogDao objectAuthorizationLogDao;
    @Resource
    private RemoteUserService remoteUserService;

    /**
     * 我授权的分页记录
     * @param myAuthorizationDTO
     * @return
     */
    @Override
    public List<MyAuthorizationResultVO> list(MyAuthorizationDTO myAuthorizationDTO) {
        PageHelper.startPage(myAuthorizationDTO.getPage(), myAuthorizationDTO.getSize());
        List<MyAuthorizationResultVO> list = myAuthorizationDao.list(myAuthorizationDTO);
        return list;
    }

    /**
     * 授权记录明细
     * @param objectId
     * @return
     */
    @Override
    public List<MyAuthorizationRecordsVO> records(Long objectId, String type) {
        List<ObjectAuthorizationLog> authorizationLogs = objectAuthorizationLogDao.selectLogList(objectId, type);
        List<ObjectAuthorizationLog> logList = authorizationLogs.stream().collect(Collectors.toList());
        if(CollUtil.isEmpty(logList)){
            return Lists.newArrayList();
        }
        List<MyAuthorizationRecordsVO> list = logList.stream().map(item -> {
            MyAuthorizationRecordsVO vo = new MyAuthorizationRecordsVO();
            vo.setAuthRange(item.getAuthRange());
            vo.setAuthTime(item.getAuthTime());
            return vo;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<MyAuthorizedVO> listAuthorized(MyAuthorizedDTO myAuthorizedDTO) {
        //查询当前用户所关联的用户id, 角色id, 工作组id
        Long userId = LoginHelper.getUserId();
        myAuthorizedDTO.setUserId(userId);
        List<WorkGroup> userGroupList = sysWorkGroupDao.getUserGroupList(userId);
        List<Long> groupIdList = userGroupList.stream().map(WorkGroup::getId).collect(Collectors.toList());
        if(!CollectionUtil.isEmpty(groupIdList)) {
            myAuthorizedDTO.setGroupIds(groupIdList);
        }
        JSONObject jsonObject = remoteUserService.getRoleListByUserId(userId);
        JSONArray data = jsonObject.getJSONArray("data");
        if(data != null && !data.isEmpty()){
            List<SysRole> sysRoles = data.toJavaList(SysRole.class);
            myAuthorizedDTO.setRoleIds(sysRoles.stream().map(SysRole::getId).collect(Collectors.toList()));
        }
        PageHelper.startPage(myAuthorizedDTO.getPage(), myAuthorizedDTO.getSize());
        List<MyAuthorizedVO> list = myAuthorizationDao.listAuthorized(myAuthorizedDTO);
        return list;
    }



}
