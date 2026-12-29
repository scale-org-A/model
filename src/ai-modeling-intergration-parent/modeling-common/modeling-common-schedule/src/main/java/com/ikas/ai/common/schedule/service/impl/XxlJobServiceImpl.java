package com.ikas.ai.common.schedule.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.schedule.entity.DefaultXxlJobAddParam;
import com.ikas.ai.common.schedule.entity.XxlJobInfo;
import com.ikas.ai.common.schedule.entity.XxlJobInfoAddParam;
import com.ikas.ai.common.schedule.enums.*;
import com.ikas.ai.common.schedule.prop.XxlJobProperties;
import com.ikas.ai.common.schedule.service.XxlJobService;
import com.ikas.ai.common.schedule.util.XxlJobUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.httpclient.HttpException;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;

@Slf4j
@Service
public class XxlJobServiceImpl implements XxlJobService {

    @Resource
    private XxlJobProperties xxlJobProperties;

    private String url;

    @PostConstruct
    public void init() {
        this.url = "http://" + xxlJobProperties.getIp() + ":" + xxlJobProperties.getPort() + "/xxl-job-admin";
        log.info("--------> init xxl-job url is : {}", url);
    }

    @Override
    public String login(String userName, String password) throws HttpException, IOException {
        String cookie = XxlJobUtil.login(url, userName, password);
        return cookie;
    }

    @Override
    public JSONObject pageList(JSONObject requestInfo) throws HttpException, IOException {
        JSONObject jsonObject = XxlJobUtil.pageList(url, requestInfo);
        return jsonObject;
    }

    @Override
    public JSONObject add(XxlJobInfo xxlJobInfo) throws IOException {
        JSONObject requestInfo = JSONObject.parseObject(JSONObject.toJSONString(xxlJobInfo));
        JSONObject jsonObject = XxlJobUtil.addJob(url, requestInfo);
        return jsonObject;
    }

    @Override
    public Integer add(XxlJobInfoAddParam addParam) throws IOException {
        DefaultXxlJobAddParam defaultXxlJobAddParam = new DefaultXxlJobAddParam();
        BeanUtil.copyProperties(addParam, defaultXxlJobAddParam);
        Integer jobId = this.add(defaultXxlJobAddParam);
        return jobId;
    }

    @Override
    public Integer add(DefaultXxlJobAddParam defaultXxlJobAddParam) throws IOException {
        XxlJobInfo jobInfo = new XxlJobInfo();
        ScheduleTypeEnum scheduleType = defaultXxlJobAddParam.getScheduleType();
        if (scheduleType != null) {
            jobInfo.setScheduleType(scheduleType.name());
        }
        MisfireStrategyEnum misfireStrategy = defaultXxlJobAddParam.getMisfireStrategy();
        if (misfireStrategy != null) {
            jobInfo.setMisfireStrategy(misfireStrategy.name());
        }
        ExecutorRouteStrategyEnum executorRouteStrategy = defaultXxlJobAddParam.getExecutorRouteStrategy();
        if (executorRouteStrategy != null) {
            jobInfo.setExecutorRouteStrategy(executorRouteStrategy.name());
        }
        ExecutorBlockStrategyEnum executorBlockStrategy = defaultXxlJobAddParam.getExecutorBlockStrategy();
        if (executorBlockStrategy != null) {
            jobInfo.setExecutorBlockStrategy(executorBlockStrategy.name());
        }
        GlueTypeEnum glueType = defaultXxlJobAddParam.getGlueType();
        if (glueType != null) {
            jobInfo.setGlueType(glueType.name());
        }
        BeanUtil.copyProperties(defaultXxlJobAddParam, jobInfo);
        JSONObject jsonObject = this.add(jobInfo);
        Integer jobId = jsonObject.getInteger("jobId");
        return jobId;
    }

    @Override
    public JSONObject deleteJob(int id) throws HttpException, IOException {
        JSONObject jsonObject = XxlJobUtil.deleteJob(url, id);
        return jsonObject;
    }

    @Override
    public JSONObject startJob(int id) throws HttpException, IOException {
        JSONObject jsonObject = XxlJobUtil.startJob(url, id);
        return jsonObject;
    }

    @Override
    public JSONObject stopJob(int id) throws HttpException, IOException {
        JSONObject jsonObject = XxlJobUtil.stopJob(url, id);
        return jsonObject;
    }
}
