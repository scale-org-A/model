package com.ikas.ai.resourcecenter.module.authorization.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.DataSourceAuthorizationDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.DataAuthorizationReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthSetVO;

import java.util.List;
import java.util.Map;

/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表服务接口
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
public interface AuthorizationService extends IService<Authorization> {

    AuthDetailVO getAuthDetailById(Long id);

    AuthSetVO getDataAuthById(Long id, String type);

    void setDataSourceAuth(DataAuthorizationReqDTO dataAuthorizationReqDTO);

    void setAuth(DataAuthorizationReqDTO dataAuthorizationReqDTO);

    void removeAuthByIds(AuthTypeEnum authTypeEnumm,List<Long> idList);

    void deleteAuth(Long authId);

    Map<AuthTypeEnum, Object> listMap(SysUser sysUser);

    String getAuthScope(Long objectId, String type);

}

