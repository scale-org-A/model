package com.ikas.ai.server.module.model.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorAlarmDao;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorRuleConfigDao;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorRuleDao;
import com.ikas.ai.server.module.model.enums.BindParamEnum;
import com.ikas.ai.server.module.model.enums.ComparisonSymbolEnum;
import com.ikas.ai.server.module.model.enums.LogicalSymbolEnum;
import com.ikas.ai.server.module.model.enums.RuleLevelEnum;
import com.ikas.ai.server.module.model.model.ModelAppMonitorAlarm;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRule;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRuleConfig;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorAlarmAddDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorAlarmResourceDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 针对表【t_model_app_monitor_alarm】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppMonitorAlarmService extends ServiceImpl<ModelAppMonitorAlarmDao, ModelAppMonitorAlarm> implements IService<ModelAppMonitorAlarm> {

    @Autowired
    private ModelAppMonitorAlarmDao modelAppMonitorAlarmDao;
    @Autowired
    private ModelAppMonitorRuleDao modelAppMonitorRuleDao;
    @Autowired
    private ModelAppMonitorRuleConfigDao modelAppMonitorRuleConfigDao;

    public List<ModelAppMonitorAlarm> page(String alarmName, Integer publishStatus, Date startTime, Date endTime, Integer appType, String projectName, Long tenantId) {
        //起止时间
        startTime = startTime == null ? DateUtil.offsetHour(new Date(), -24) : startTime;
        endTime = endTime == null ? new Date() : endTime;
        LambdaQueryChainWrapper<ModelAppMonitorAlarm> wrapper = new LambdaQueryChainWrapper<>(modelAppMonitorAlarmDao);
        return wrapper.like(StringUtils.isNotBlank(alarmName), ModelAppMonitorAlarm::getAlarmName, alarmName)
                .eq(Objects.nonNull(publishStatus), ModelAppMonitorAlarm::getPublishStatus, publishStatus)
                .gt(ModelAppMonitorAlarm::getAlarmTime, startTime)
                .lt(ModelAppMonitorAlarm::getAlarmTime, endTime)
                .eq(Objects.nonNull(appType), ModelAppMonitorAlarm::getAppType, appType)
                .like(StringUtils.isNotBlank(projectName), ModelAppMonitorAlarm::getProjectName, projectName)
                .eq(Objects.nonNull(tenantId), ModelAppMonitorAlarm::getTenantId, tenantId)
                .list();
    }

    public void add(ModelAppMonitorAlarmAddDTO modelAppMonitorAlarmAddDTO, SysUser user) {
        ModelAppMonitorAlarm modelAppMonitorAlarm = new ModelAppMonitorAlarm();
        BeanUtil.copyProperties(modelAppMonitorAlarmAddDTO, modelAppMonitorAlarm);
        modelAppMonitorAlarm.setCreateBy(user.getUserName());
        modelAppMonitorAlarm.setUpdateBy(user.getUserName());
        modelAppMonitorAlarm.setCreateTime(new Date());
        modelAppMonitorAlarm.setUpdateTime(new Date());
        modelAppMonitorAlarm.setTenantId(user.getTenantId());
        save(modelAppMonitorAlarm);
    }

    public void delete(Long id, String userName) {
        ModelAppMonitorAlarm modelAppMonitorAlarm = modelAppMonitorAlarmDao.selectById(id);
        if (modelAppMonitorAlarm == null) {
            throw new BusinessException("该告警不存在！");
        }
        log.info("delete modelAppMonitorAlarm,name:{},user:{}", modelAppMonitorAlarm.getAlarmName(), userName);
        modelAppMonitorAlarmDao.deleteById(id);
    }

    public void judge(List<ModelAppMonitorAlarmResourceDTO> modelAppMonitorAlarmResourceDTOs) {
        log.info("alarm-list:{}", JSON.toJSONString(modelAppMonitorAlarmResourceDTOs));
        if (CollectionUtils.isEmpty(modelAppMonitorAlarmResourceDTOs)) {
            return;
        }
        List<ModelAppMonitorAlarm> alarmList = getLevel(modelAppMonitorAlarmResourceDTOs);
        log.info("model-app-monitor-alarm:{}",JSON.toJSONString(alarmList));
        saveBatch(alarmList);
    }

    public List<ModelAppMonitorAlarm> getLevel(List<ModelAppMonitorAlarmResourceDTO> modelAppMonitorAlarmResourceDTOs){
        List<Long> tenantIds = modelAppMonitorAlarmResourceDTOs.stream().map(ModelAppMonitorAlarmResourceDTO::getTenantId).collect(Collectors.toList());
        LambdaQueryChainWrapper<ModelAppMonitorRule> queryChainWrapper = new LambdaQueryChainWrapper<>(modelAppMonitorRuleDao);
        List<ModelAppMonitorRule> modelAppMonitorRules = queryChainWrapper.in(ModelAppMonitorRule::getTenantId, tenantIds).list();
        //租户id 对应规则分组
        Map<Long, List<ModelAppMonitorRule>> map = modelAppMonitorRules.stream().collect(Collectors.groupingBy(ModelAppMonitorRule::getTenantId));
        List<ModelAppMonitorAlarm> alarmList = new ArrayList<>();
        modelAppMonitorAlarmResourceDTOs.forEach(modelAppMonitorAlarmResourceDTO -> {
            Integer cpuCoreNum = modelAppMonitorAlarmResourceDTO.getCpuCoreNum();
            Double memory = modelAppMonitorAlarmResourceDTO.getMemory();
            Long diskSize = modelAppMonitorAlarmResourceDTO.getDiskSize();
            Integer qps = modelAppMonitorAlarmResourceDTO.getQps();
            //该租户所有告警规则
            List<ModelAppMonitorRule> ruleList = map.get(modelAppMonitorAlarmResourceDTO.getTenantId());
            if (CollectionUtils.isEmpty(ruleList)) {
                return;
            }
            List<Long> ruleIds = ruleList.stream().map(ModelAppMonitorRule::getId).collect(Collectors.toList());
            LambdaQueryChainWrapper<ModelAppMonitorRuleConfig> wrapper = new LambdaQueryChainWrapper<>(modelAppMonitorRuleConfigDao);
            //对应配置列表
            List<ModelAppMonitorRuleConfig> monitorRuleConfigs = wrapper.in(CollectionUtils.isNotEmpty(ruleIds), ModelAppMonitorRuleConfig::getRuleId, ruleIds).list();
            //根据ruleId分组
            Map<Long, List<ModelAppMonitorRuleConfig>> configMap = monitorRuleConfigs.stream().collect(Collectors.groupingBy(ModelAppMonitorRuleConfig::getRuleId));
            //该租户规则根据绑定参数分组
//            Map<String, ModelAppMonitorRule> paramMap = ruleList.stream().collect(Collectors.toMap(ModelAppMonitorRule::getBindParamName, f -> f));
//            ModelAppMonitorRule cpuModelAppMonitorRule = paramMap.get(BindParamEnum.CPU_CORE_NUM.name());
//            ModelAppMonitorRule memoryModelAppMonitorRule = paramMap.get(BindParamEnum.MEMORY.name());
//            ModelAppMonitorRule diskModelAppMonitorRule = paramMap.get(BindParamEnum.DISK_NUM.name());
//            ModelAppMonitorRule qpsModelAppMonitorRule = paramMap.get(BindParamEnum.QPS.name());
//            //该租户cpu规则对应配置
//            List<ModelAppMonitorRuleConfig> cpuModelAppMonitorRuleConfigs = cpuModelAppMonitorRule != null ? configMap.get(cpuModelAppMonitorRule.getId()) : null;
//            //该租户内存规则对应配置
//            List<ModelAppMonitorRuleConfig> memoryModelAppMonitorRuleConfigs = memoryModelAppMonitorRule != null ? configMap.get(memoryModelAppMonitorRule.getId()) : null;
//            //该租户磁盘规则对应配置
//            List<ModelAppMonitorRuleConfig> diskModelAppMonitorRuleConfigs = diskModelAppMonitorRule != null ? configMap.get(diskModelAppMonitorRule.getId()) : null;
//            //该租户qps规则对应配置
//            List<ModelAppMonitorRuleConfig> qpsModelAppMonitorRuleConfigs = qpsModelAppMonitorRule != null ? configMap.get(qpsModelAppMonitorRule.getId()) : null;
//            //cpu根据报警等级分组
//            if (CollectionUtils.isNotEmpty(cpuModelAppMonitorRuleConfigs) && Objects.nonNull(cpuCoreNum)) {
//                build(cpuCoreNum, cpuModelAppMonitorRuleConfigs, alarmList, BindParamEnum.CPU_CORE_NUM, modelAppMonitorAlarmResourceDTO);
//            }
//            //内存根据报警等级分组
//            if (CollectionUtils.isNotEmpty(memoryModelAppMonitorRuleConfigs) && Objects.nonNull(memory)) {
//                build(memory, memoryModelAppMonitorRuleConfigs, alarmList, BindParamEnum.MEMORY, modelAppMonitorAlarmResourceDTO);
//            }
//            //磁盘根据报警等级分组
//            if (CollectionUtils.isNotEmpty(diskModelAppMonitorRuleConfigs) && Objects.nonNull(diskSize)) {
//                build(diskSize, diskModelAppMonitorRuleConfigs, alarmList, BindParamEnum.DISK_NUM, modelAppMonitorAlarmResourceDTO);
//            }
//            //磁盘根据报警等级分组
//            if (CollectionUtils.isNotEmpty(qpsModelAppMonitorRuleConfigs) && Objects.nonNull(qps)) {
//                build(qps, qpsModelAppMonitorRuleConfigs, alarmList, BindParamEnum.QPS, modelAppMonitorAlarmResourceDTO);
//            }
        });
        return alarmList;
    }

    private <T extends Number> void build(T num, List<ModelAppMonitorRuleConfig> memoryModelAppMonitorRuleConfigs, List<ModelAppMonitorAlarm> alarmList, BindParamEnum paramEnum, ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO) {
        Map<String, List<ModelAppMonitorRuleConfig>> levelMap = memoryModelAppMonitorRuleConfigs.stream().collect(Collectors.groupingBy(ModelAppMonitorRuleConfig::getRuleLevel));
        List<ModelAppMonitorRuleConfig> firstLevels = levelMap.get(RuleLevelEnum.FIRST_LEVEL.name());
        List<ModelAppMonitorRuleConfig> secondLevels = levelMap.get(RuleLevelEnum.SECOND_LEVEL.name());
        List<ModelAppMonitorRuleConfig> thirdLevels = levelMap.get(RuleLevelEnum.THIRD_LEVEL.name());

        ModelAppMonitorAlarm first = buildAlarm(num, firstLevels, RuleLevelEnum.FIRST_LEVEL, paramEnum, modelAppMonitorAlarmResourceDTO);
        ModelAppMonitorAlarm second = buildAlarm(num, secondLevels, RuleLevelEnum.SECOND_LEVEL, paramEnum, modelAppMonitorAlarmResourceDTO);
        ModelAppMonitorAlarm third = buildAlarm(num, thirdLevels, RuleLevelEnum.THIRD_LEVEL, paramEnum, modelAppMonitorAlarmResourceDTO);
        alarmList.addAll(Lists.newArrayList(first, second, third).stream().filter(Objects::nonNull).collect(Collectors.toList()));
    }

    private <T extends Number> ModelAppMonitorAlarm buildAlarm(T num, List<ModelAppMonitorRuleConfig> levels, RuleLevelEnum level, BindParamEnum bindParamEnum, ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO) {
        if (CollectionUtils.isEmpty(levels)) {
            return null;
        }
        List<Boolean> resultList = new ArrayList<>();
        levels.forEach(i -> {
            boolean flag = false;
            if (ComparisonSymbolEnum.EQ.name().equals(i.getComparisonSymbol())) {
                if (i.getValue().doubleValue() == num.doubleValue()) {
                    flag = true;
                }
            }
            if (ComparisonSymbolEnum.LT.name().equals(i.getComparisonSymbol())) {
                if (num.doubleValue() < i.getValue().doubleValue()) {
                    flag = true;
                }
            }
            if (ComparisonSymbolEnum.GT.name().equals(i.getComparisonSymbol())) {
                if (num.doubleValue() > i.getValue().doubleValue()) {
                    flag = true;
                }
            }
            resultList.add(flag);
        });
        boolean result = false;
        ModelAppMonitorRuleConfig logicModelAppMonitorRuleConfig = levels.stream().filter(item -> StringUtils.isNotBlank(item.getLogicalSymbol())).findFirst().orElse(null);
        if (logicModelAppMonitorRuleConfig == null) {
            if (resultList.stream().anyMatch(i -> i)) {
                result = true;
            }
        } else if (LogicalSymbolEnum.AND.name().equals(logicModelAppMonitorRuleConfig.getLogicalSymbol())) {
            if (resultList.stream().filter(i -> i).count() == resultList.size()) {
                result = true;
            }
        } else {
            if (resultList.stream().anyMatch(i -> i)) {
                result = true;
            }
        }
        if (result) {
            ModelAppMonitorAlarm modelAppMonitorAlarm = new ModelAppMonitorAlarm();
            modelAppMonitorAlarm.setAlarmTime(modelAppMonitorAlarmResourceDTO.getAlarmTime());
            modelAppMonitorAlarm.setAlarmLevel(level.getLevel());
            modelAppMonitorAlarm.setAlarmName(bindParamEnum.getDesc() + "告警");
            modelAppMonitorAlarm.setPublishStatus(modelAppMonitorAlarmResourceDTO.getPublishStatus());
            modelAppMonitorAlarm.setAppType(modelAppMonitorAlarmResourceDTO.getAppType());
            modelAppMonitorAlarm.setProjectId(modelAppMonitorAlarmResourceDTO.getProjectId());
            modelAppMonitorAlarm.setProjectName(modelAppMonitorAlarmResourceDTO.getProjectName());
            modelAppMonitorAlarm.setFlowId(modelAppMonitorAlarmResourceDTO.getFlowId());
            modelAppMonitorAlarm.setFlowName(modelAppMonitorAlarmResourceDTO.getFlowName());
            modelAppMonitorAlarm.setCreateTime(new Date());
            modelAppMonitorAlarm.setUpdateTime(new Date());
            modelAppMonitorAlarm.setCreateBy("admin");
            modelAppMonitorAlarm.setUpdateBy("admin");
            modelAppMonitorAlarm.setTenantId(modelAppMonitorAlarmResourceDTO.getTenantId());
            return modelAppMonitorAlarm;
        }
        return null;
    }
}