package com.ikas.ai.server.module.model.service;

import cn.hutool.core.codec.Base64Decoder;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.server.module.flow.model.ModelProcParams;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.model.dao.ModelAppParamsDao;
import com.ikas.ai.server.module.model.model.ModelAppParams;
import com.ikas.ai.server.module.model.model.dto.ModelAppParamsDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @ClassName: ModelAppParamsService
 * @description: 应用流程参数Service
 * @author: qi.yilai
 * @create: 2025-02-24 15:15
 */
@Service
public class ModelAppParamsService extends ServiceImpl<ModelAppParamsDao, ModelAppParams> {

    @Transactional
    public void update(List<ModelAppParamsDTO> list) {
        List<ModelAppParams> params = BeanUtils.convert(list, ModelAppParams.class);
        params.stream().forEach(param -> {
            param.setUpdateTime(new Date());
            // 避免参数值含有 <, >, >=, <=等特殊符号，避免转义
            if (StringUtils.isNotEmpty(param.getValue())) {
                param.setValue(Base64Decoder.decodeStr(param.getValue()));
            }
        });
        updateBatchById(params);
    }

    /**
     * 获取应用的流程参数
     *
     * @param appId
     * @return
     */
    public List<ModelAppParams> getModelAppParamsByAppId(Long appId) {
        LambdaQueryWrapper<ModelAppParams> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelAppParams::getAppId, appId);
        return list(queryWrapper);
    }

    /**
     * 保存流程参数
     *
     * @param proc
     * @param appId
     * @return
     */
    public List<ModelAppParams> saveModelAppParams(PublishModelProc proc, Long appId) {
        List<ModelProcParams> procParams = JSON.parseArray(proc.getFlowParam(), ModelProcParams.class);
        List<ModelAppParams> modelAppParams = BeanUtils.convert(procParams, ModelAppParams.class);
        modelAppParams.stream().forEach(param -> {
            param.setId(null);
            param.setAppId(appId);
            param.setCreateTime(new Date());
            param.setUpdateTime(null);
        });
        saveBatch(modelAppParams);
        return modelAppParams;
    }

    /**
     * 删除应用参数
     *
     * @param appId
     */
    public void deleteModelAppParams(Long appId) {
        LambdaQueryWrapper<ModelAppParams> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelAppParams::getAppId, appId);
        remove(queryWrapper);
    }

    /**
     * 删除应用参数
     *
     * @param appIds
     */
    public void deleteModelAppParams(List<Long> appIds) {
        LambdaQueryWrapper<ModelAppParams> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ModelAppParams::getAppId, appIds);
        remove(queryWrapper);
    }
}