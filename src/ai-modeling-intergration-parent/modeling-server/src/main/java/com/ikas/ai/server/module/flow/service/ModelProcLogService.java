package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.server.module.flow.clickHouseDao.ModelProcLogDao;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.model.model.dto.ModelAppLogDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Description: 流程日志服务类
 * @Author: qi.yilai
 * @Date: 2022/8/22 19:10
 * @Version: 1.0.0
 **/
@Service
public class ModelProcLogService extends ServiceImpl<ModelProcLogDao, ModelProcLog> {

    /**
     * 获取流程实例的 日志
     * @param modelProcInstanceId
     * @return
     */
    public List<ModelProcLog> getModelProcLog(long modelProcInstanceId, long previousLogId) {
        return lambdaQuery().eq(ModelProcLog::getModelProcInstanceId, modelProcInstanceId).lt(previousLogId > 0, ModelProcLog::getId, previousLogId).orderByDesc(ModelProcLog::getCreateTime).orderByDesc(ModelProcLog::getId).list();
    }

    /**
     * 获取流程实例的 日志
     * @param modelProcInstanceId
     * @return
     */
    public List<ModelProcLog> getModelAppLog(long modelProcInstanceId, ModelAppLogDTO modelAppLogDTO) {
        return lambdaQuery().eq(ModelProcLog::getModelProcInstanceId, modelProcInstanceId)
                .gt(StringUtil.isNotEmpty(modelAppLogDTO.getStartTime()), ModelProcLog::getCreateTime, modelAppLogDTO.getStartTime())
                .lt(StringUtil.isNotEmpty(modelAppLogDTO.getEndTime()), ModelProcLog::getCreateTime, modelAppLogDTO.getEndTime())
                .like(StringUtil.isNotEmpty(modelAppLogDTO.getContent()), ModelProcLog::getLog, modelAppLogDTO.getContent())
                .and(Objects.nonNull(modelAppLogDTO.getOnlyError()) && modelAppLogDTO.getOnlyError(), query -> {
                    query.eq(ModelProcLog::getType, 1).eq(ModelProcLog::getStatus, FlowStatus.FAILURE.getStatus()).or()
                            .eq(ModelProcLog::getType, 2).eq(ModelProcLog::getStatus, AlgorithmNodeStatus.FAILURE.getStatus());
                }).orderByDesc(ModelProcLog::getId).list();
    }
}
