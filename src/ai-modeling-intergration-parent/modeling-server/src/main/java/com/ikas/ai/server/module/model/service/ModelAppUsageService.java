package com.ikas.ai.server.module.model.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.aspectj.PageableAop;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.enums.YesNoEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.service.FlowService;
import com.ikas.ai.server.module.flow.service.ModelProcLogService;
import com.ikas.ai.server.module.model.dao.ModelAppUsageDao;
import com.ikas.ai.server.module.model.enums.ModelAppStatusEnum;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppUsage;
import com.ikas.ai.server.module.model.model.dto.ModelAppLogDTO;
import com.ikas.ai.server.module.model.model.dto.ModelUsageDTO;
import com.ikas.ai.server.module.model.model.dto.ModelUsageViewerDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Nonnull;
import javax.annotation.Resource;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * 针对表【t_model_app_usage(模型应用使用记录)】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppUsageService extends ServiceImpl<ModelAppUsageDao, ModelAppUsage>
        implements IService<ModelAppUsage> {

    @Resource
    private ModelProcLogService modelProcLogService;
    @Resource
    private RemoteUserService remoteUserService;

    @Resource
    private FlowService flowService;

    @Resource
    @Lazy
    private ModelAppService modelAppService;


    /**
     * 删除使用记录
     *
     * @param appIds 应用id集合
     */
    public void removeByAppIds(List<Long> appIds) {
        lambdaUpdate().in(ModelAppUsage::getAppId, appIds).remove();
    }

    /**
     * 查询使用记录
     *
     * @param appIds 应用id集合
     */
    public List<ModelAppUsage> listByAppId(List<Long> appIds) {
        if (CollUtil.isEmpty(appIds)) {
            return Collections.emptyList();
        }
        return lambdaQuery().in(ModelAppUsage::getAppId, appIds).list();
    }

    /**
     * 根据成功过状态获取某个应用的使用记录
     *
     * @param appId
     * @param success
     * @return
     */
    public List<ModelAppUsage> listByAppId(Long appId, Integer success) {
        return lambdaQuery().eq(ModelAppUsage::getAppId, appId).eq(ModelAppUsage::getSuccess, success).list();
    }

    /**
     * 使用乐观锁更新时间
     *
     * @param appId      appId
     * @param instanceId versionId
     * @param runTime    运行时间
     * @return 是否更新成功
     */
    public boolean updateTime(Long appId, Long instanceId, long runTime) {
        return baseMapper.updateTime(appId, instanceId, runTime);
    }

    /**
     * 根据版本号及实例id获取调用记录
     *
     * @param appId      appId
     * @param instanceId 实例id
     * @return 记录
     */
    public ModelAppUsage get(Long appId, Long instanceId) {
        return lambdaQuery().eq(ModelAppUsage::getAppId, appId).eq(ModelAppUsage::getInstanceId, instanceId).one();
    }

    /**
     * 分组获取服务调用次数
     *
     * @param appId   服务id
     * @param groupBy 按什么分组 1: 天(默认) 2: 周 3: 月
     * @return 统计结果
     */
    public Collection<ModelUsageViewerDTO> countByGroup(Long appId, Integer groupBy) {
        // 统计数量
        return convertByGroup(appId, groupBy, (time, list) -> {
            long success = list.stream().filter(app -> YesNoEnum.yes(app.getSuccess())).count();
            long error = list.size() - success;
            ModelUsageViewerDTO dto = new ModelUsageViewerDTO();
            dto.setTime(DateUtil.parse(time).getTime());
            dto.setSuccess(success);
            dto.setError(error);
            return dto;
        });
    }

    /**
     * 分组后转化
     *
     * @param appId   服务id
     * @param groupBy 按什么分组 1: 天(默认) 2: 周 3: 月
     * @param convert 转换器
     * @return 统计结果
     */
    public <T> Collection<T> convertByGroup(
            Long appId, Integer groupBy, BiFunction<String, List<ModelAppUsage>, T> convert) {
        Date end = new Date();
        Date start;
        switch (groupBy) {
            case 2:
                // 周
                start = DateUtil.beginOfWeek(end);
                break;
            case 3:
                // 月
                start = DateUtil.beginOfMonth(end);
                break;
            default:
                // 天
                start = DateUtil.beginOfDay(end);
        }

        String formatter = groupBy != 1 ? DatePattern.NORM_DATE_PATTERN : "yyyy-MM-dd HH:00:00";
        List<ModelAppUsage> usages = listDoneByAppId(appId, start, end);
        Map<String, List<ModelAppUsage>> group = usages.stream().collect(Collectors.groupingBy(
                app -> DateUtil.format(app.getCreateTime(), formatter)));

        // 分组统计
        Map<String, T> map = new TreeMap<>();
        group.forEach((k, v) -> map.put(k, convert.apply(k, v)));
        return map.values();
    }

    /**
     * 获取对应appId相关的所有调用信息
     *
     * @param appId 应用id
     * @param start 起始日期
     * @param end   结束日期
     * @return 结果集
     */
    private List<ModelAppUsage> listDoneByAppId(@Nonnull Long appId, @Nonnull Date start, @Nonnull Date end) {
        return lambdaQuery()
                // 未运行完则不计入统计
                .ne(ModelAppUsage::getRunTime, -1)
                .eq(ModelAppUsage::getAppId, appId)
                .between(ModelAppUsage::getCreateTime, start, end)
                .list();
    }

    /**
     * 分组获取服务调用时长
     *
     * @param appId   服务id
     * @param groupBy 按什么分组 1: 天(默认) 2: 周 3: 月
     * @return 统计结果
     */
    public Collection<ModelUsageViewerDTO> timeByGroup(Long appId, Integer groupBy) {
        // 统计数量
        return convertByGroup(appId, groupBy, (time, list) -> {
            long max = list.stream().map(ModelAppUsage::getRunTime).max(Long::compare).orElse(-1L);
            long min = list.stream().map(ModelAppUsage::getRunTime).min(Long::compare).orElse(-1L);
            double avg = list.stream().collect(Collectors.averagingDouble(ModelAppUsage::getRunTime));

            ModelUsageViewerDTO dto = new ModelUsageViewerDTO();
            dto.setTime(DateUtil.parse(time).getTime());
            dto.setMax(max);
            dto.setMin(min);
            dto.setAvg(avg);
            return dto;
        });
    }

    /**
     * 统计分组数据
     *
     * @param appId  应用id
     * @param userId 用户id
     * @param start  起始时间
     * @param end    结束时间
     * @return 结果集
     */
    public List<ModelUsageDTO> groupByUserId(Long appId, Long userId, Date start, Date end) {
        List<ModelAppUsage> list = baseMapper.groupByUserId(appId, userId, start, end);
        Set<Long> userIds = list.stream().map(ModelAppUsage::getUserId).collect(Collectors.toSet());
        JSONObject jsonObject = remoteUserService.nameMap(userIds);
        if(jsonObject!=null && !jsonObject.isEmpty()){
            JSONObject data = jsonObject.getJSONObject("data");
            Map<Long, String> nameMap = JSON.parseObject(data.toJSONString(), new TypeReference<Map<Long, String>>() {});
            return list.stream().map(app -> {
                ModelUsageDTO dto = new ModelUsageDTO();
                dto.setUsername(nameMap.getOrDefault(app.getUserId(), CharSequenceUtil.EMPTY));
                dto.setIp(app.getIp());
                dto.setTotal(app.getTotal());
                dto.setSuccess(app.getSuccessCount());
                dto.setError(dto.getTotal() - dto.getSuccess());
                dto.setSuccessRate(1D * dto.getSuccess() / dto.getTotal());
                dto.setErrorRate(1D * dto.getError() / dto.getTotal());
                return dto;
            }).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 获取调用日志
     *
     * @param id 记录id
     * @return 结果集
     */
    public List<ModelProcLog> allLogs(Long id, ModelAppLogDTO modelAppLogDTO) {
        ModelAppUsage usage = getById(id);
        if (usage == null) {
            throw new BusinessException("调用信息不存在");
        }

        return PageableAop.page(() -> modelProcLogService.getModelAppLog(usage.getInstanceId(), modelAppLogDTO));
    }

    /**
     * 根据筛选条件获取列表
     *
     * @param usage 条件
     * @param start 起始时间
     * @param end   结束时间
     * @param min   最小运行时间
     * @param max   最大运行时间
     * @return 结果集
     */
    public List<ModelAppUsage> list(ModelAppUsage usage, Date start, Date end, Long min, Long max) {
        List<ModelAppUsage> usages = lambdaQuery()
                .eq(ModelAppUsage::getAppId, usage.getAppId())
                .eq(usage.getUserId() != null, ModelAppUsage::getUserId, usage.getUserId())
                .eq(usage.getIp() != null, ModelAppUsage::getIp, usage.getIp())
                .eq(usage.getSuccess() != null, ModelAppUsage::getSuccess, usage.getSuccess())
                .ge(min != null, ModelAppUsage::getRunTime, min)
                .le(max != null, ModelAppUsage::getRunTime, max)
                .ge(start != null, ModelAppUsage::getCreateTime, start)
                .le(end != null, ModelAppUsage::getCreateTime, end)
                .list();
        // 查询用户
        Set<Long> userIds = usages.stream().map(ModelAppUsage::getUserId).collect(Collectors.toSet());
        JSONObject jsonObject = remoteUserService.nameMap(userIds);
        if(jsonObject!=null && !jsonObject.isEmpty()) {
            JSONObject data = jsonObject.getJSONObject("data");
            Map<Long, String> nameMap = JSON.parseObject(data.toJSONString(), new TypeReference<Map<Long, String>>() {});
            usages.forEach(u -> u.setUsername(nameMap.getOrDefault(u.getUserId(), CharSequenceUtil.EMPTY)));
            return usages;
        }
        return null;
    }

    public void cleanupModelAppUsage() {
        DateTime dateTime = DateUtil.offsetDay(new Date(), -31);
        while (true) {
            try {
                long count = baseMapper.deleteModelAppUsageBeforeTime(dateTime);
                log.info("删除模型调用记录成功，共删除{}条记录", count);
                if (count <=0) {
                    break;
                }
            } catch (Exception e) {
                log.error("删除模型调用记录失败", e);
            }
        }
    }

    public void fixedModelAppUsage() {
        Date date = DateUtil.offsetHour(new Date(), -3);
        List<ModelAppUsage> list = baseMapper.getDoingModelAppUsage(date);
        for (ModelAppUsage usage : list) {
            try {
                if (Objects.isNull(usage.getFlowId())) {
                    continue;
                }
                boolean flag = flowService.isPublishExecuting(usage.getFlowId(), usage.getInstanceId());
                if (!flag) {
                    Long runTime = Objects.nonNull(usage.getCreateTime()) ? DateUtil.between(usage.getCreateTime(), new Date(), DateUnit.MS) : -1L;
                    usage.setSuccess(0);
                    usage.setRunTime(runTime);
                    usage.setRemark("未检测到应用调用，应用调用记录被修复");
                    updateById(usage);
                    log.info("应用调用记录修复成功，应用id:{},实例id:{}", usage.getAppId(), usage.getInstanceId());
                    ModelApp app = modelAppService.getById(usage.getAppId());
                    if (Objects.nonNull(app) && Objects.equals(app.getType(), PublishAppType.FLOW.getType())) {
                        app.setStatus(ModelAppStatusEnum.ERROR.code());
                        app.setEnabled(YesNoEnum.N.code());
                        modelAppService.updateById(app);
                    }
                }
            } catch (Exception ex) {
                log.error("fixedModelAppUsage error", ex);
            }
        }
    }
}




