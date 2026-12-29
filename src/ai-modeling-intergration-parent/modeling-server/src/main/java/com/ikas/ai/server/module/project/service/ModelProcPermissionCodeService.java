package com.ikas.ai.server.module.project.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.project.dao.ModelProcPermissionCodeDAO;
import com.ikas.ai.server.module.project.model.entity.ModelProcPermissionCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ModelProcPermissionCodeService extends ServiceImpl<ModelProcPermissionCodeDAO, ModelProcPermissionCode> {

    @Autowired
    private ModelProcPermissionCodeDAO modelProcPermissionCodeDAO;
}
