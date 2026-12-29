package com.ikas.ai.server.module.model.service;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorRuleConfigDao;
import com.ikas.ai.server.module.model.dao.ModelAppMonitorRuleDao;
import com.ikas.ai.server.module.model.enums.BindParamEnum;
import com.ikas.ai.server.module.model.enums.BindTypeEnum;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRule;
import com.ikas.ai.server.module.model.model.ModelAppMonitorRuleConfig;
import com.ikas.ai.server.module.model.model.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 针对表【t_model_app_monitor_rule】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppMonitorRuleService extends ServiceImpl<ModelAppMonitorRuleDao, ModelAppMonitorRule> implements IService<ModelAppMonitorRule> {

    @Resource
    private ModelAppMonitorRuleDao modelAppMonitorRuleDao;

    @Resource
    private ModelAppMonitorRuleConfigDao modelAppMonitorRuleConfigDao;

    /**
     * 分页
     *
     * @param ruleNo
     * @param ruleName
     * @param status
     * @return
     */
    public List<ModelAppMonitorRulePageQueryDTO> page(String ruleNo, String ruleName, Integer status, Long tenantId) {
        LambdaQueryChainWrapper<ModelAppMonitorRule> wrapper = new LambdaQueryChainWrapper<>(modelAppMonitorRuleDao);
        List<ModelAppMonitorRule> ruleList = wrapper.like(StringUtils.isNotBlank(ruleNo), ModelAppMonitorRule::getRuleNo, ruleNo)
                .like(StringUtils.isNotBlank(ruleName), ModelAppMonitorRule::getRuleName, ruleName)
                .eq(Objects.nonNull(status), ModelAppMonitorRule::getStatus, status)
                .eq(Objects.nonNull(tenantId), ModelAppMonitorRule::getTenantId, tenantId)
                .list();
        return ruleList.stream().map(rule -> {
            ModelAppMonitorRulePageQueryDTO modelAppMonitorRulePageQueryDTO = new ModelAppMonitorRulePageQueryDTO();
            BeanUtil.copyProperties(rule, modelAppMonitorRulePageQueryDTO);
            modelAppMonitorRulePageQueryDTO.setBindType(BindTypeEnum.valueOf(rule.getBindType()));
            modelAppMonitorRulePageQueryDTO.setBindParamName(BindParamEnum.valueOf(rule.getBindParamName()));
            return modelAppMonitorRulePageQueryDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 启用/禁用告警规则
     *
     * @param id
     * @param status
     * @param userName
     */
    public void status(Long id, Integer status, String userName, Long tenantId) {
        ModelAppMonitorRule modelAppMonitorRule = getById(id);
        if (Objects.isNull(modelAppMonitorRule)) {
            throw new BusinessException("该告警规则不存在！");
        }
        if (status == 1 && modelAppMonitorRule.getStatus() == 1) {
            if (BindParamEnum.CPU_CORE_NUM.name().equals(modelAppMonitorRule.getBindParamName())) {
                //cpu核心数如果存在status为1的置为0
                ModelAppMonitorRule monitorRuleDaoByParamAndStatus = modelAppMonitorRuleDao.findByParamAndStatus(BindParamEnum.CPU_CORE_NUM.name(), tenantId);
                monitorRuleDaoByParamAndStatus.setStatus(0);
                updateById(modelAppMonitorRule);
            } else {
                throw new BusinessException("该告警规则已启用！");
            }
        }
        if (status == 1 && modelAppMonitorRuleConfigDao.countByRuleId(id) <= 0) {
            throw new BusinessException("未配置规则，不能启用！");
        }
        modelAppMonitorRule.setStatus(status);
        modelAppMonitorRule.setUpdateTime(new Date());
        modelAppMonitorRule.setUpdateBy(userName);
        updateById(modelAppMonitorRule);
    }

    /**
     * 新增告警规则
     *
     * @param modelAppMonitorRuleAddDTO
     * @param user
     */
    public void add(ModelAppMonitorRuleAddDTO modelAppMonitorRuleAddDTO, SysUser user) {
        ModelAppMonitorRule ruleByParam = modelAppMonitorRuleDao.findByParamAndStatus(modelAppMonitorRuleAddDTO.getBindParamName().name(), user.getTenantId());
        if (ruleByParam != null) {
            throw new BusinessException("该租户已存在该关联参数的规则！");
        }
        if (Objects.nonNull(modelAppMonitorRuleDao.findByRuleName(modelAppMonitorRuleAddDTO.getRuleName(), user.getTenantId()))) {
            throw new BusinessException("告警名称不能重复!");
        }
        if (Objects.nonNull(modelAppMonitorRuleDao.findByRuleNo(modelAppMonitorRuleAddDTO.getRuleNo(), user.getTenantId()))) {
            throw new BusinessException("告警编码不能重复!");
        }
        ModelAppMonitorRule modelAppMonitorRule = BeanUtil.copyProperties(modelAppMonitorRuleAddDTO, ModelAppMonitorRule.class);
        modelAppMonitorRule.setCreateBy(user.getUserName());
        modelAppMonitorRule.setCreateTime(new Date());
        modelAppMonitorRule.setUpdateBy(user.getUserName());
        modelAppMonitorRule.setUpdateTime(new Date());
        modelAppMonitorRule.setBindType(modelAppMonitorRuleAddDTO.getBindType().name());
        modelAppMonitorRule.setBindParamName(modelAppMonitorRuleAddDTO.getBindParamName().name());
        modelAppMonitorRule.setBindTenantId(user.getTenantId());
        //默认未启用
        modelAppMonitorRule.setStatus(0);
        save(modelAppMonitorRule);
    }

    public void update(ModelAppMonitorRuleUpdateDTO modelAppMonitorRuleUpdateDTO, SysUser user) {
        ModelAppMonitorRule monitorRule = getById(modelAppMonitorRuleUpdateDTO.getId());
        if (Objects.isNull(monitorRule)) {
            throw new BusinessException("告警规则不存在!");
        }
        ModelAppMonitorRule ruleByParam;
        if (BindParamEnum.CPU_CORE_NUM.equals(modelAppMonitorRuleUpdateDTO.getBindParamName())) {
            ruleByParam = modelAppMonitorRuleDao.findByParamAndStatus(modelAppMonitorRuleUpdateDTO.getBindParamName().name(), user.getTenantId());
        } else {
            ruleByParam = modelAppMonitorRuleDao.findByParam(modelAppMonitorRuleUpdateDTO.getBindParamName().name(), user.getTenantId());
        }
        if (ruleByParam != null && !ruleByParam.getId().equals(modelAppMonitorRuleUpdateDTO.getId())) {
            throw new BusinessException("该租户已存在该关联参数的规则！");
        }
        ModelAppMonitorRule modelAppMonitorRuleByRuleName = modelAppMonitorRuleDao.findByRuleName(modelAppMonitorRuleUpdateDTO.getRuleName(), user.getTenantId());
        ModelAppMonitorRule modelAppMonitorRuleByRuleNo = modelAppMonitorRuleDao.findByRuleNo(modelAppMonitorRuleUpdateDTO.getRuleNo(), user.getTenantId());
        if (Objects.nonNull(modelAppMonitorRuleByRuleName) && !modelAppMonitorRuleByRuleName.getId().equals(modelAppMonitorRuleUpdateDTO.getId())) {
            throw new BusinessException("告警名称不能重复!");
        }
        if (Objects.nonNull(modelAppMonitorRuleByRuleNo) && !modelAppMonitorRuleByRuleNo.getId().equals(modelAppMonitorRuleUpdateDTO.getId())) {
            throw new BusinessException("告警编码不能重复!");
        }
        BeanUtil.copyProperties(modelAppMonitorRuleUpdateDTO, monitorRule);
        monitorRule.setUpdateBy(user.getUserName());
        monitorRule.setUpdateTime(new Date());
        monitorRule.setBindType(modelAppMonitorRuleUpdateDTO.getBindType().name());
        monitorRule.setBindParamName(modelAppMonitorRuleUpdateDTO.getBindParamName().name());
        updateById(monitorRule);
    }

    @Transactional(rollbackFor = Exception.class)
    public void configRule(ModelAppMonitorRuleConfigDTO modelAppMonitorRuleConfigDTO) {
        //配置规则
        List<ConfigRuleDTO> rules = modelAppMonitorRuleConfigDTO.getRuleConfigs();
        //先删除再重新新增
        modelAppMonitorRuleConfigDao.deleteByRuleId(modelAppMonitorRuleConfigDTO.getRuleId());
        List<ModelAppMonitorRuleConfig> ruleConfigs = rules.stream().map(rule -> {
            ModelAppMonitorRuleConfig modelAppMonitorRuleConfig = new ModelAppMonitorRuleConfig();
            modelAppMonitorRuleConfig.setRuleId(modelAppMonitorRuleConfigDTO.getRuleId());
            modelAppMonitorRuleConfig.setComparisonSymbol(rule.getComparisonSymbol().name());
            modelAppMonitorRuleConfig.setValue(rule.getValue());
            modelAppMonitorRuleConfig.setLogicalSymbol(Objects.nonNull(rule.getLogicalSymbol()) ? rule.getLogicalSymbol().name() : null);
            modelAppMonitorRuleConfig.setRuleLevel(rule.getRuleLevel().name());
            return modelAppMonitorRuleConfig;
        }).collect(Collectors.toList());
        //保存配置
        ruleConfigs.forEach(ruleConfig -> modelAppMonitorRuleConfigDao.insert(ruleConfig));
    }

    public List<ModelAppMonitorRuleConfig> getConfigRule(Long id) {
        LambdaQueryChainWrapper<ModelAppMonitorRuleConfig> wrapper = new LambdaQueryChainWrapper<>(modelAppMonitorRuleConfigDao);
        return wrapper.eq(ModelAppMonitorRuleConfig::getRuleId, id).list();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String userName) {
        ModelAppMonitorRule rule = getById(id);
        if (Objects.isNull(rule)) {
            throw new BusinessException("该规则不存在！");
        }
        if (!userName.equals(rule.getCreateBy())) {
            throw new BusinessException("删除失败！");
        }
        if (1 == rule.getStatus()) {
            throw new BusinessException("删除失败！请先停用该规则");
        }
        log.info("delete monitor rule:{},operator:{}", id, userName);
        //删除规则
        removeById(id);
        //删除规则配置
        modelAppMonitorRuleConfigDao.deleteByRuleId(id);
    }

    public void removeByIds(List<Long> ids, String userName) {
        log.info("delete monitor rule:{},operator:{}", JSON.toJSONString(ids), userName);
        removeByIds(ids);
    }
}