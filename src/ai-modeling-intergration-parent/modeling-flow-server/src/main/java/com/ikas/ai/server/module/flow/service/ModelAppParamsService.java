package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.server.module.flow.dao.ModelAppParamsDao;
import com.ikas.ai.server.module.flow.model.ModelApp;
import com.ikas.ai.server.module.flow.model.ModelAppParams;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @ClassName: ModelAppParamsService
 * @description: 应用流程参数Service
 * @author: qi.yilai
 * @create: 2025-02-24 15:15
 */
@Service
public class ModelAppParamsService extends ServiceImpl<ModelAppParamsDao, ModelAppParams> {

    @Resource
    private ModelAppService modelAppService;

    /**
     * 持久化应用的流程参数
     *
     * @param appId
     * @param globalProperties
     * @return
     */
    public void updateModelAppParams(Long flowId, Long appId, Map<String, Object> globalProperties) {
        ModelApp modelApp = modelAppService.getApp(flowId, appId);
        if (Objects.isNull(modelApp)) {
            return;
        }
        List<ModelAppParams> params = getModelAppParamsByAppId(modelApp.getId());
        Map<String, ModelAppParams> name2param = params.stream().collect(Collectors.toMap(ModelAppParams::getColumn, Function.identity()));
        List<ModelAppParams> updates = Lists.newArrayList();
        globalProperties.forEach((k, v) -> {
            if (name2param.containsKey(k)) {
                ModelAppParams update = name2param.get(k);
                update.setValue(v.toString());
                update.setUpdateTime(new Date());
                updates.add(update);
            }
        });
        if (!CollectionUtil.isEmpty(updates)) {
            updateBatchById(updates);
        }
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
}