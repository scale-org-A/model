package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.server.module.flow.dao.ModelProcParamsDao;
import com.ikas.ai.server.module.flow.model.ModelProcParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service("modelProcParamsService")
public class ModelProcParamsService extends ServiceImpl<ModelProcParamsDao, ModelProcParams> {


    @Autowired
    private ModelProcParamsDao modelProcParamsDao;

    /**
     * 根据流程id 获取流程对应所有的参数值
     *
     * @param modelProcDefId
     * @return
     */
    public List<ModelProcParams> getProcDefParams(long modelProcDefId) {
        return lambdaQuery().eq(ModelProcParams::getModelProcDefId, modelProcDefId).list();
    }


    public Map<String, Object> getParams(long modelProcDefId) {
        List<ModelProcParams> list = getProcDefParams(modelProcDefId);
        if (CollectionUtils.isEmpty(list)) {
            return Maps.newHashMap();
        }
        Map<String, Object> globalProperties = Maps.newHashMap();
        list.stream().forEach(param -> {
            if (param.getType().equals(DataTypeEnum.INT.getCode())) {
                globalProperties.put(param.getColumn(), DataTypeEnum.INT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.BIGINT.getCode())) {
                globalProperties.put(param.getColumn(), DataTypeEnum.BIGINT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.BOOLEAN.getCode())) {
                globalProperties.put(param.getColumn(), DataTypeEnum.BOOLEAN.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.FLOAT.getCode())) {
                globalProperties.put(param.getColumn(), DataTypeEnum.FLOAT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.DOUBLE.getCode())) {
                globalProperties.put(param.getColumn(), DataTypeEnum.DOUBLE.convert(param.getValue()));
            } else {
                globalProperties.put(param.getColumn(), param.getValue());
            }
        });
        return globalProperties;
    }
}