package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.server.module.flow.clickHouseDao.ModelProcLogDao;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @Description: 流程日志服务类
 * @Author: qi.yilai
 * @Date: 2022/8/22 19:10
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcLogService extends ServiceImpl<ModelProcLogDao, ModelProcLog> implements InitializingBean {

    private BlockingQueue<JSONObject> logQueue = new LinkedBlockingQueue<>();

    @Resource
    private ClickHouseService clickHouseService;

    public void addModelProcLog(ModelProcLog modelProcLog) {
        JSONObject log = new JSONObject();
        log.put("id", IdUtil.getSnowflakeNextId());
        log.put("model_proc_instance_id", modelProcLog.getModelProcInstanceId());
        log.put("model_proc_def_id", modelProcLog.getModelProcDefId());
        log.put("model_proc_node_id", modelProcLog.getModelProcNodeId());
        log.put("model_proc_node_instance_id", modelProcLog.getModelProcNodeInstanceId());
        log.put("type", modelProcLog.getType());
        log.put("log", modelProcLog.getLog());
        log.put("invoke_params", modelProcLog.getInvokeParams());
        log.put("result", modelProcLog.getResult());
        log.put("status", modelProcLog.getStatus());
        log.put("create_time", modelProcLog.getCreateTime());
        logQueue.add(log);
    }

    @Override
    public void afterPropertiesSet() {
        new Thread(() -> {
            while(true) {
                try {
                    JSONArray logs = new JSONArray();
                    long size = logQueue.drainTo(logs, 1000);
                    if (!CollectionUtil.isEmpty(logs) && size > 0) {
                        long start = System.currentTimeMillis();
                        List<String> columns = Lists.newArrayList("id","model_proc_instance_id","model_proc_def_id","model_proc_node_id","model_proc_node_instance_id","type","log","invoke_params","result","status","create_time");
                        // 使用mybatis-plus批量插入性能差，所以采用原生插入方法
                        clickHouseService.batchInsert("t_model_proc_log_all", columns, logs);
                        long end = System.currentTimeMillis();
                        log.info("saveBatch size={}, spend={}", size, end - start);
                        log.info("批量插入流程日志，数量{}", logs.size());
                    }
                    Thread.sleep(300);
                } catch (Exception e) {
                    log.error("sleep error", e);
                }
            }
        }).start();
    }
}
