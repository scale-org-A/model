package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppMonitorAlarm;

import java.util.Date;
import java.util.List;

/**
 * @author lv.yi
 * @see ModelApp
 */
public interface ModelAppMonitorAlarmDao extends BaseMapper<ModelAppMonitorAlarm> {

    List<ModelAppMonitorAlarm> page(String name, Integer publishStatus, Date startTime, Date endTime, Integer appType, String projectName, Long tenantId);

}




