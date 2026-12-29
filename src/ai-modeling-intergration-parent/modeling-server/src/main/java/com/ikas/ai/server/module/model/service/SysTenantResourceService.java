package com.ikas.ai.server.module.model.service;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.model.dao.SysTenantResourceDao;
import com.ikas.ai.server.module.model.model.entity.SysTenantResource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author: xu.yi
 * @create time: 2023/12/4
 * @Description: TODO
 */
@Service
public class SysTenantResourceService extends ServiceImpl<SysTenantResourceDao, SysTenantResource> {

    public List<SysTenantResourceConfigVO> listConfig(Long tenantId, String configType) {
        LambdaQueryWrapper<SysTenantResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(tenantId != null , SysTenantResource::getTenantId, tenantId);
        queryWrapper.eq(StringUtil.isNotBlank(configType), SysTenantResource::getConfigType, configType);
        List<SysTenantResource> list = list(queryWrapper);
        List<String> strList = list.stream().map(SysTenantResource::getConfigJson).collect(Collectors.toList());
        return strList.stream().map(item -> JSONObject.parseObject(JSONObject.parse(item).toString(), SysTenantResourceConfigVO.class)).collect(Collectors.toList());
    }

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