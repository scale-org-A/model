package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.codec.Base64Decoder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.dao.ModelProcParamsDao;
import com.ikas.ai.server.module.flow.dto.ModelProcParamsAddDTO;
import com.ikas.ai.server.module.flow.model.ModelProcParams;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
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

    @Transactional
    public boolean saveOrUpdate(ModelProcParamsAddDTO dto, SysUser user) {
        if(null==dto.getModelProcDefId()){
            throw new BusinessException("请先指定流程");
        }
        LambdaQueryWrapper<ModelProcParams> delWrapper = new LambdaQueryWrapper();
        delWrapper.eq(ModelProcParams::getModelProcDefId, dto.getModelProcDefId());
        modelProcParamsDao.delete(delWrapper);
        List<ModelProcParams> list = dto.getList().stream().map(p -> {
            ModelProcParams params = new ModelProcParams();
            BeanUtils.copyProperties(p, params);
            params.setModelProcDefId(dto.getModelProcDefId());
            // 避免参数值含有 <, >, >=, <=等特殊符号，避免转义
            if (StringUtils.isNotEmpty(params.getValue())) {
                params.setValue(Base64Decoder.decodeStr(params.getValue()));
            }
            params.setUpdateTime(new Date());
            params.setCreator(user.getUserName());
            return params;
        }).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(list)){
            saveOrUpdateBatch(list);
        }
        return true;
    }

    public void copyModelProcParams(long oldModelProcDefId, long newModelProcDefId) {
        LambdaQueryWrapper<ModelProcParams> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(ModelProcParams::getModelProcDefId, oldModelProcDefId);
        List<ModelProcParams> list = list(lambdaQueryWrapper);
        list.forEach(param -> {
            param.setModelProcDefId(newModelProcDefId);
            param.setId(null);
            param.setCreateTime(new Date());
            param.setUpdateTime(new Date());
            param.setCreator(LoginHelper.getUsername());
        });
        saveBatch(list);
    }

    public void deleteModelProcParams(long modelProcDefId) {
        LambdaQueryWrapper<ModelProcParams> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(ModelProcParams::getModelProcDefId, modelProcDefId);
        remove(lambdaQueryWrapper);
    }
}