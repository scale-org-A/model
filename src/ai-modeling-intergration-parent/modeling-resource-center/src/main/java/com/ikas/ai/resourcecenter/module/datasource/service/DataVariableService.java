package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.VariableCreateParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.VariableUpdateParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataVariable;

import java.util.List;

public interface DataVariableService extends IService<DataVariable> {

    List<DataVariable> listByOrg(String orgId);

    List<DataVariable> listByView(String viewId);

    boolean update(VariableUpdateParamDTO updateParam, String userName);

    boolean deleteByIds(List<String> variableIds, String userName);

    boolean batchUpdate(List<VariableUpdateParamDTO> updateParams, String userName);

    List<DataVariable> batchInsert(List<VariableCreateParamDTO> createParams, String userName);

    boolean delViewVariables(String viewId);

    DataVariable create(VariableCreateParamDTO createParam, String userName);

    boolean checkUnique(String orgId, String name);
}

