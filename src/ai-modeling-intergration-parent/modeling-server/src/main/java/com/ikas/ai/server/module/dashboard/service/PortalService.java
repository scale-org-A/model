package com.ikas.ai.server.module.dashboard.service;

import com.ikas.ai.server.module.dashboard.model.*;

import java.util.List;

public interface PortalService {

    TenantResourceVO statisticByTenant(String queryType);

    DataCountVO statisticCount(Long tenantId);

    Long modelTotal(Long tenantId);

    ModelTelplateVO modelTelplate(Long tenantId);

    AlgorithmModelVO modelAlgorithm(Long tenantId);

    List<ResultSourceVO> resultSource(Long tenantId);

    List<InvocationTrendVO> invocationTrend(String queryTag,Long tenantId);

    List<InvocationTopVO> invocationTop(String queryTag, Long tenantId);

    ResourceUseTopVO resourceUseTop5(String queryTag, Long tenantId);

    List<DataAccessVO> dataAccess(Long tenantId);

    DataStoreVO dataStore(Long tenantId);

    ModelComponentVO modelingComponent(Long tenantId);

}
