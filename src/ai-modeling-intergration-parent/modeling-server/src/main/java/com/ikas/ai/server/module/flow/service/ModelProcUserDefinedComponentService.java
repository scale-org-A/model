package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.dao.ModelProcUserDefinedComponentDao;
import com.ikas.ai.server.module.flow.dto.ModelProcUserDefinedComponentDTO;
import com.ikas.ai.server.module.flow.enums.ModelAuditStatusEnum;
import com.ikas.ai.server.module.flow.enums.UserDefinedComponentType;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelProcShareComponent;
import com.ikas.ai.server.module.flow.model.ModelProcUserDefinedComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.List;
import java.util.Objects;

/**
 * @Description: 自定义组件服务Service
 * @Author: qi.yilai
 * @Date: 2023/7/6 15:19
 * @Version: 1.0.0
 **/
@Service
public class ModelProcUserDefinedComponentService extends ServiceImpl<ModelProcUserDefinedComponentDao, ModelProcUserDefinedComponent> {

    @Autowired
    private ModelProcNodeService modelProcNodeService;
    @Autowired
    private ModelProcShareComponentService modelProcShareComponentService;

    /**
     * 保存自定义组件
     *
     * @param modelProcUserDefinedComponentDTO
     * @return
     */
    public ModelProcUserDefinedComponent saveModelProcUserDefinedComponent(ModelProcUserDefinedComponentDTO modelProcUserDefinedComponentDTO) {
        ModelProcUserDefinedComponent.ModelProcUserDefinedComponentBuilder modelProcUserDefinedComponentBuilder = ModelProcUserDefinedComponent.builder();
        modelProcUserDefinedComponentBuilder.modelProjectId(modelProcUserDefinedComponentDTO.getModelProjectId())
                .modelProcDefId(modelProcUserDefinedComponentDTO.getModelProcDefId())
                .componentContent(modelProcUserDefinedComponentDTO.getComponentContent())
                .name(modelProcUserDefinedComponentDTO.getName());

        ModelProcNode modelProcNode = modelProcNodeService.getById(modelProcUserDefinedComponentDTO.getModelProcNodeId());
        if (Objects.isNull(modelProcNode)) {
            throw new BusinessException("自定义组件不存在");
        }
        modelProcUserDefinedComponentBuilder.modelProcNodeTypeId(modelProcNode.getModelProcNodeTypeId())
                .modelProcNodeTypeName(modelProcNode.getModelProcNodeTypeName())
        .description(modelProcUserDefinedComponentDTO.getDesc());
        ModelProcUserDefinedComponent modelProcUserDefinedComponent = modelProcUserDefinedComponentBuilder.build();
        save(modelProcUserDefinedComponent);
        return modelProcUserDefinedComponent;
    }


    /**
     * 通过工程获取自定义组件
     *
     * @param modelProjectId
     * @return
     */
    public List<ModelProcUserDefinedComponent> getModelProcUserDefinedComponent(Long modelProjectId) {
        List<ModelProcUserDefinedComponent> components = null;
        if(modelProjectId == -1){
            components = baseMapper.getResuorceTemplateByUser(LoginHelper.getLoginUser().getUserName(), LoginHelper.getLoginUser().getTenantId(), LoginHelper.getLoginUser().getId());
        }else {
            components = baseMapper.getAllComponentByProjectId(modelProjectId,
                    LoginHelper.getLoginUser().getUserName(),
                    LoginHelper.getLoginUser().getId(),
                    LoginHelper.getLoginUser().getTenantId());
        }
        components.stream().filter(component -> component.getCompFuncDesc() != null).forEach(component -> {
            component.setCompFuncDesc(HtmlUtils.htmlUnescape(component.getCompFuncDesc()));
        });
        return components;
    }

    /**
     * 自定义组件分享
     *
     * @param id
     */
    public void shareModelProcUserDefinedComponent(Long id) {
        ModelProcUserDefinedComponent modelProcUserDefinedComponent = getById(id);
        if (modelProcUserDefinedComponent==null) {
            throw new BusinessException("组件不存在");
        }

        //复制modelProcUserDefinedComponent的值到ModelProcShareComponent
        ModelProcShareComponent.ModelProcShareComponentBuilder modelProcShareComponentBuilder = ModelProcShareComponent.builder();
        modelProcShareComponentBuilder.componentContent(modelProcUserDefinedComponent.getComponentContent())
                .name(modelProcUserDefinedComponent.getName())
                .type(UserDefinedComponentType.SHARED.getType())
                .status(ModelAuditStatusEnum.AUDIT_WAIT.getType())
                .description(modelProcUserDefinedComponent.getDescription());
        ModelProcShareComponent modelProcShareComponent = modelProcShareComponentBuilder.build();

        checkUnique(modelProcShareComponent.getName());

        //保存分享组件
        modelProcShareComponentService.save(modelProcShareComponent);
    }

    private void checkUnique(String name){
        long count = modelProcShareComponentService.count(
                new LambdaQueryWrapper<ModelProcShareComponent>()
                        .eq(ModelProcShareComponent::getName,name)
                        .eq(ModelProcShareComponent::getTenantId,LoginHelper.getLoginUser().getTenantId())
        );

        if (count!=0) throw new BusinessException("该用户创建的组件内，已经有该名称存在");
    }

    /**
     * 删除自定义组件
     *
     * @param id
     * @return
     */
    public boolean deleteProcUserDefinedComponent(Long id) {
        ModelProcUserDefinedComponent modelProcUserDefinedComponent = getById(id);
        return removeById(id);
    }
}
