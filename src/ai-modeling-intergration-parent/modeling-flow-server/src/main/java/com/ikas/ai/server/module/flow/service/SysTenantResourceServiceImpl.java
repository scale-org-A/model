package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.SysTenantResourceDao;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.SysTenantResource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Objects;

/**
 * @Description: 获取租户资源
 *
 * @Author: qi.yilai
 * @Date: 2023/8/9 17:21
 * @Version: 1.0.0
 **/
@Service
public class SysTenantResourceServiceImpl extends ServiceImpl<SysTenantResourceDao, SysTenantResource> {

    /**
     * 获取租户资源
     *
     * @param modelProcDef
     * @return
     */
    public JSONObject getSysTenantResourceByProcDef(ModelProcDef modelProcDef) {
        JSONObject flowResource = modelProcDef.getFlowResource();
        if (CollectionUtils.isEmpty(flowResource)) {
            LambdaQueryWrapper<SysTenantResource> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(SysTenantResource::getTenantId, modelProcDef.getTenantId());
            lambdaQueryWrapper.eq(SysTenantResource::getType, "appDefault");

            SysTenantResource sysTenantResource = baseMapper.selectOne(lambdaQueryWrapper);
            if (Objects.isNull(sysTenantResource)) {
                return new JSONObject();
            }
            try {
                JSONObject.parseObject(sysTenantResource.getConfigJson());
            }
            catch (JSONException e){
                sysTenantResource.setConfigJson(StringUtils.removeStart(sysTenantResource.getConfigJson(),"\""));
                sysTenantResource.setConfigJson(StringUtils.removeEnd(sysTenantResource.getConfigJson(),"\""));
                sysTenantResource.setConfigJson(sysTenantResource.getConfigJson().replace("\\\"","\""));
            }
            return JSONObject.parseObject(sysTenantResource.getConfigJson());
        }
        return flowResource;
    }
}
