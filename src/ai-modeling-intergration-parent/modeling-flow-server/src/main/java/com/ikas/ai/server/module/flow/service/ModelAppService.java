package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelAppDao;
import com.ikas.ai.server.module.flow.model.ModelApp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 针对表【t_model_app(模型应用)】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppService extends ServiceImpl<ModelAppDao, ModelApp>
        implements IService<ModelApp> {

    /**
     * 获取应用
     *
     * @param flowId
     * @param appId
     * @return
     */
    public ModelApp getApp(Long flowId, Long appId) {
        return lambdaQuery().eq(ModelApp::getFlowId, flowId).eq(ModelApp::getVersionId, appId).one();
    }
}