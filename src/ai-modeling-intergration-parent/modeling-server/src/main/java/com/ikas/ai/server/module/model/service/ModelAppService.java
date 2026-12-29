package com.ikas.ai.server.module.model.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteFlowClient;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.enums.YesNoEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.ratelimit.RateLimiter;
import com.ikas.ai.ratelimit.impl.SliderWindowRateLimiter;
import com.ikas.ai.server.common.core.SyncResultCountDownLatch;
import com.ikas.ai.server.common.enums.NodeTypeEnum;
import com.ikas.ai.server.module.flow.dto.ModelProcDefVersionDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcPublishDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.enums.ModelRunModeEnum;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.*;
import com.ikas.ai.server.module.flow.service.*;
import com.ikas.ai.server.module.model.dao.ModelAppDao;
import com.ikas.ai.server.module.model.enums.ModelAppStatusEnum;
import com.ikas.ai.server.module.model.enums.ResourceTypeEnum;
import com.ikas.ai.server.module.model.http.CloseSessionInvoker;
import com.ikas.ai.server.module.model.http.LightResourceInvoker;
import com.ikas.ai.server.module.model.http.OpenSessionInvoker;
import com.ikas.ai.server.module.model.http.SessionCheckInvoker;
import com.ikas.ai.server.module.model.model.AppFinishLog;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppParams;
import com.ikas.ai.server.module.model.model.ModelAppUsage;
import com.ikas.ai.server.module.model.model.dto.*;
import com.ikas.ai.server.module.model.model.entity.SysTenantResource;
import com.ikas.ai.server.module.model.model.vo.ModelTenantResourceVo;
import com.ikas.ai.server.module.model.utils.AppSchedulerUtil;
import com.ikas.ai.server.module.project.service.ModelProjectService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 针对表【t_model_app(模型应用)】的数据库操作Service实现
 *
 * @author lv.yi
 */
@Service
@Slf4j
public class ModelAppService extends ServiceImpl<ModelAppDao, ModelApp>
        implements IService<ModelApp> {

    @Resource
    private ModelProcDefService modelProcDefService;
    @Resource
    private SysTenantResourceService sysTenantResourceService;
    @Resource
    private ModelProjectService modelProjectService;
    @Resource
    private PublishModelProcService publishModelProcService;
    @Resource
    private ModelAppUsageService modelAppUsageService;
    @Resource
    private FlowService flowService;
    @Resource
    private RemoteUserService remoteUserService;
    @Autowired
    private ModelTableReferenceService modelTableReferenceService;
    @Autowired
    private AppFinishLogService appFinishLogService;
    @Autowired
    private RemoteFlowClient remoteFlowClient;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private BusinessSystemService businessSystemService;

    @Resource
    private ModelProcDefVersionService modelProcDefVersionService;

    @Resource
    private ModelAppParamsService modelAppParamsService;

    private static final String NODE_CONFIG_PARAM_NAME = "data";

    private Map<Long, SyncResultCountDownLatch> countDownLatchMap = Maps.newConcurrentMap();
    /**
     * CRON表达式 - 仅一次
     */
    private static final DateTimeFormatter ONCE = DateTimeFormatter.ofPattern("ss mm HH dd MM ? yyyy");

    /**
     * CRON表达式 - 每秒
     */
    private static final String SECOND = "*/%d * * * * ?";

    /**
     * CRON表达式 - 每天
     */
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("ss mm HH * * ?");

    /**
     * CRON表达式 - 周
     */
    private static final DateTimeFormatter WEEK = DateTimeFormatter.ofPattern("ss mm HH * * ");

    /**
     * CRON表达式 - 月
     */
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("ss mm HH -- * ?");

    @Value("${flow.algorithm.node.remoteHost}")
    private String sparkSessionUrl;

    private static final String DEFAULT_RATE_LIMIT_VALUE_KEY = "app:ratelimiter:num";
    private static final String DEFAULT_RATE_LIMIT_KEY_PREFIX = "app:ratelimiter:key:prefix:";

    @Resource
    private RedisTemplate<String, Object> template;

    // 限流器
    private Map<Long, RateLimiter> rateLimiterMap = Maps.newConcurrentMap();

    @Autowired
    private ModelProcNodeService modelProcNodeService;

    @Autowired
    private ModelProcNodeTypeService modelProcNodeTypeService;

    @Autowired
    private ModelAppResourceService modelAppResourceService;

    private static final String MODEL_APP_CALL = "model:appcall:";

    @Value("${app.usage.delete.topic}")
    private String deleteModelAppUsageTopic;

    @PostConstruct
    private void init() {
        // 设置支持秒级定时任务 - 启动定时任务
        CronUtil.getScheduler().setMatchSecond(true);
        CronUtil.getScheduler().start();

        // 添加定时任务
        List<ModelApp> timers = lambdaQuery().eq(ModelApp::getIsTimer, YesNoEnum.Y.code()).eq(ModelApp::getEnabled, YesNoEnum.Y.code()).list();
        timers.forEach(t -> resetTimer(t.getId(), t.getTimer()));
    }

    /**
     * 保存模型流程为应用
     *
     * @param proc
     * @param procDefVersionId
     * @param modelProcPublishDTO
     * @return
     */
    public ModelApp save(PublishModelProc proc, Long procDefVersionId, ModelProcPublishDTO modelProcPublishDTO) {
        // 尝试更新名称
        ModelApp app = new ModelApp();
        app.setName(modelProcPublishDTO.getAppName());
        app.setDesc(modelProcPublishDTO.getAppDesc());
        app.setCreator(proc.getUserId());
        app.setTenantId(modelProcPublishDTO.getUser().getTenantId());
        app.setCreateTime(proc.getCreateTime());
        app.setProjectId(proc.getProjectId());
        app.setFlowId(proc.getModelProcDefId());
        app.setVersionId(proc.getId());
        app.setType(proc.getType().intValue());
        app.setIsTimer(YesNoEnum.N.code());
        app.setCanTimer(YesNoEnum.yes(PublishAppType.BATCH.getType().equals(app.getType())));
        app.setAppId(UUID.fastUUID().toString(true));
        app.setHasApi(YesNoEnum.N.code());
        app.setMode(modelProcPublishDTO.getMode());
        app.setCalcType(modelProcPublishDTO.getCalcType());
        app.setConfigJson(Objects.nonNull(modelProcPublishDTO.getFlowResource()) ? JSON.toJSONString(modelProcPublishDTO.getFlowResource()) : null);
        app.setResultColumnInfo(getResultColumnType(proc));
        app.setKafkaOutputNodeConfig(getKafkaOutNodeConfig(proc));
        app.setLinkVersionId(procDefVersionId);
        try {
            // 名称重复的情况
            save(app);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("名称<" + modelProcPublishDTO.getAppName() + ">已被使用, 请重新命名");
        }
        return app;
    }

    /**
     * @param proc 发布的流程
     * @return 流程结果的字段类型
     * 对于批处理，返回null
     * 对于同步处理和流处理，返回最后一个节点的前驱节点结果的字段类型
     */
    private String getResultColumnType(PublishModelProc proc) {
        String columnType = null;

        if (proc.getType().intValue() == PublishAppType.BATCH.getType()) {
            return null;
        } else if (proc.getType().intValue() == PublishAppType.SYNC.getType()) {
            ModelProcNode syncOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(proc.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(syncOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(proc.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            List<String> columnTypes = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(columnTypes)) {
                columnType = columnTypes.get(0);
            }
        } else {
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if (!optionKafkaOutNode.isPresent()) {
                log.info("没有kafka输出组件，无法获取结果的字段类型信息");
                return null;
            }

            ModelProcNode kafkaOutNode = optionKafkaOutNode.get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(proc.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(kafkaOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(proc.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            List<String> columnTypes = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(columnTypes)) {
                columnType = columnTypes.get(0);
            }
        }
        return columnType;
    }

    /**
     * @param proc 发布的流程
     * @return 流处理应用的kafka输出节点的配置对象列表
     * 对于批处理和同步处理应用，返回null
     * 对于流处理应用，返回其kafka输出节点的配置对象列表
     */
    private String getKafkaOutNodeConfig(PublishModelProc proc) {
        String kafkaOutNodeConfigs = null;

        if (proc.getType().intValue() == PublishAppType.BATCH.getType() || proc.getType().intValue() == PublishAppType.SYNC.getType()) {
            return null;
        } else {
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if (!optionKafkaOutNode.isPresent()) {
                log.info("没有kafka输出组件，无法获取kafka输出节点的配置信息");
                return null;
            }

            Long kafkaNodeId = optionKafkaOutNode.get().getId();
            List<NodeConfig> kafkaOutNodeConfigList = JSON.parseArray(proc.getConfigs(), NodeConfig.class).stream().filter(nodeConfig -> nodeConfig.getModelProcNodeId().equals(kafkaNodeId)).collect(Collectors.toList());
            kafkaOutNodeConfigs = JSON.toJSONString(kafkaOutNodeConfigList);
        }
        return kafkaOutNodeConfigs;
    }

    /**
     * 批量启停
     *
     * @param appDTO dto
     * @param ip     访问ip
     * @param token  访问token
     * @param userId 访问用户
     */
    public JSONArray enabled(ModelAppEnableDTO appDTO, String ip, String token, Long userId, Long tenantId) {
        if (appDTO == null || CollUtil.isEmpty(appDTO.getModelAppConfig())) {
            return new JSONArray();
        }
        Integer enabled = appDTO.getEnabled();    // 是否启用
        List<Long> ids = new ArrayList<>();       // id集合
        List<ModelAppConfig> appConfig = appDTO.getModelAppConfig();
        SysTenantResource resources = getDefaultResourceByTenantId(); // 批量时配置信息可能没有，取默认值
        Map<Long, String> defaultModeMap = getDefaultMode(appDTO); // 批量获取默认值

        for (ModelAppConfig app : appConfig) {
            boolean updateMode = false;
            ids.add(app.getId());
            if (StringUtils.isBlank(app.getMode())) {
                app.setMode(defaultModeMap.get(app.getId()));
                updateMode = true;
            }
            if (updateMode || StringUtils.isBlank(app.getConfigJson())) {
                if (Objects.isNull(resources)) {
                    throw new BusinessException("租户未配置应用相关资源，请切换到管理员租户进行APP资源配置");
                }
                if (app.getMode().equals(ModelRunModeEnum.LIGHT.getMode()) || app.getMode().equals(ModelRunModeEnum.LOCAL.getMode())) {
                    JSONObject jsonObject = getDefaultLightOrLocalResource(app.getId());
                    app.setConfigJson(jsonObject.toJSONString());
                } else {
                    app.setConfigJson(resources.getConfigJson());
                }
            }
            if (StringUtils.isBlank(app.getCalcType())) {
                app.setCalcType(CalculateType.SPARK.name());
            }
        }

        if (CollUtil.isEmpty(ids)) {
            return new JSONArray();
        }
        // 进行资源检查，过滤掉不合格的appConfig
        if (YesNoEnum.yes(enabled)) {
            if (!resourceCheck(appConfig, LoginHelper.getLoginUser())) {
                throw new BusinessException("租户资源已用完，无法启动");
            }
            configTimer(ids, ip, token, userId, tenantId);
        } else {
            // 停止定时器
            removeCronTask(ids);
        }
        ids = appConfig.stream().map(ModelAppConfig::getId).collect(Collectors.toList());
        // 更新配置
        baseMapper.updateModelAppConfigBatch(appConfig);

        // 特殊处理同步和批处理流程（仅修改发布应用状态，不直接参与流程调用和停止）
        processSyncAndBatchModeApp(ids, enabled);
        if (CollUtil.isEmpty(ids)) {
            return new JSONArray();
        }

        // 剩下的都是流处理应用处理enable
        // 启停流程
        if (!YesNoEnum.yes(enabled)) {
            lambdaUpdate().set(ModelApp::getEnabled, enabled).set(ModelApp::getStatus, ModelAppStatusEnum.NOT_RUN.code()).in(ModelApp::getId, ids).update();
            stopFlows(ids);
            return new JSONArray();
        } else {
            lambdaUpdate().set(ModelApp::getEnabled, enabled).in(ModelApp::getId, ids).update();
        }

        BinaryTuple<List<Long>, List<Long>> binaryTuple = startFlowAppFlows(ids, ip, token, userId, tenantId);
        List<Long> success = binaryTuple.getData1();
        List<Long> fails = binaryTuple.getData2();

        if (!fails.isEmpty()) {
            lambdaUpdate().set(ModelApp::getStatus, ModelAppStatusEnum.ERROR.code())
                    .set(ModelApp::getEnabled, YesNoEnum.N.code()).in(ModelApp::getId, fails).update();
        }
        if (!success.isEmpty()) {
            baseMapper.updateRunning(CharSequenceUtil.join(",", success), ModelAppStatusEnum.RUNNING.code());
        }

        if (success.isEmpty()) {
            throw new BusinessException("应用启动失败");
        }
        return new JSONArray();
    }

    /**
     * 批量启用定时任务
     *
     * @param ids
     */
    private void configTimer(List<Long> ids, String ip, String token, Long userId, Long tenantId) {
        List<ModelApp> modelAppList = listByIds(ids);
        modelAppList = modelAppList.stream().filter(app -> app.getType() == 1 && app.getIsTimer() == 1 && app.getCanTimer() == 1).collect(Collectors.toList());
        modelAppList.forEach(app -> {
            JSONObject timer = app.getTimer();
            if (Objects.nonNull(timer) && timer.containsKey("type") && (timer.containsKey("cron") || timer.containsKey("seconds"))) {
                if (!timer.containsKey("userId")) {
                    timer.put("userId", userId);
                }
                if (!timer.containsKey("token")) {
                    timer.put("token", token);
                }
                if (!timer.containsKey("tenantId")) {
                    timer.put("tenantId", tenantId);
                }
                if (!timer.containsKey("ip")) {
                    timer.put("ip", ip);
                }
                timer.put("enabled", YesNoEnum.Y.code().toString());
                resetTimer(app.getId(), timer);
            }
        });
    }

    /**
     * 移除定时任务
     *
     * @param ids
     */
    private void removeCronTask(List<Long> ids) {
        ids.stream().forEach(id -> {
            ModelApp app = lambdaQuery().eq(ModelApp::getId, id).one();
            if (app.getIsTimer().equals(YesNoEnum.Y.code())) {
                Integer type = app.getTimer().getInteger("type");
                if (type != 5) {
                    CronUtil.getScheduler().deschedule(id.toString());
                } else {
                    AppSchedulerUtil.removeTask(id);
                }
            }
        });
    }

    private JSONObject getDefaultLightOrLocalResource(Long appId) {
        ModelApp app = getById(appId);
        ResourceConfigDTO resourceConfigDTO = getListByTenantId();
        JSONObject lightResource = resourceConfigDTO.getLightResources();
        JSONObject resource = new JSONObject();
        resource.put("cores", String.valueOf(lightResource.getIntValue("cores")));
        resource.put("memoryGB", String.valueOf(lightResource.getIntValue("memoryGB")));
        resource.put("diskSize", "1");
        if (app.getType() == PublishAppType.SYNC.getType()) {
            resource.put("qps", "50");
        }
        return resource;
    }

    /**
     * 对于不同的启动模式，执行不同的检查方案
     * 轻量模式无需检查
     * local模式只检查spark driver相关参数限制
     * cluster模式需检查spark driver和executor相关参数限制
     *
     * @param appConfig
     * @param user
     * @return
     */
    private boolean resourceCheck(List<ModelAppConfig> appConfig, SysUser user) {
        ModelTenantResourceVo realTimeTenantResource = modelAppResourceService.getRealTimeTenantResource(user.getTenantId());
        if (Objects.isNull(realTimeTenantResource)) {
            realTimeTenantResource = new ModelTenantResourceVo(user.getTenantId());
        }
        List<SysTenantResourceConfigVO> tenantMaxResource = sysTenantResourceService.listConfig(user.getTenantId(), "self");
        // tenantMaxResource 可能为空
        if (tenantMaxResource.isEmpty()) {
            throw new BusinessException("无法获取租户的最大资源限制，租户id：" + user.getTenantId());
        }
        List<SysTenantResourceConfigVO> appMaxResource = sysTenantResourceService.listConfig(user.getTenantId(), "app");
        // appMaxResource 可能为空
        if (appMaxResource.isEmpty()) {
            throw new BusinessException("无法获取app的最大资源限制，租户id：" + user.getTenantId());
        }
// 暂时不做资源监测
//        ModelTenantResourceVo templeRealTimeTenantResource = realTimeTenantResource;
//        return appConfig.stream().allMatch(app -> doResourceCheck(app, app.getMode(), templeRealTimeTenantResource, tenantMaxResource, appMaxResource));
        return true;
    }

    /**
     * 检测应用是否满足资源限制
     * 1、检测是否满足app资源限制
     * 2、检测是否满足tenant资源限制
     * 资源计算规则（+1 applicationMaster占用1个执行器）：
     *  cpu总数 =（执行器+1） * executorCPU数 + DriverCPU数
     *  内存总数=（执行器+1）* （executor内存+堆外内存） + Driver内存
     *  堆外内存默认1G
     *
     * @param appConfig
     * @param mode                   启动模式：light、local、cluster
     * @param realTimeTenantResource 已经使用的tenant资源量，包括cpu和内存
     * @param tenantMaxResource      租户的最大资源量限制，包括cpu和内存
     * @param appMaxResource         app的最大资源量限制，包括cpu和内存
     * @return
     */
    private boolean doResourceCheck(ModelAppConfig appConfig, String mode, ModelTenantResourceVo realTimeTenantResource, List<SysTenantResourceConfigVO> tenantMaxResource, List<SysTenantResourceConfigVO> appMaxResource) {
        // light模式无需检测
        if ("light".equals(mode)) {
            return true;
        } else {
            //1.现获取流程需要的资源量，包括cpu和内存,以及执行器数量
            int[] sparkCpuNeedRes = getSparkCpuNeedRes(JSON.parseObject(appConfig.getConfigJson()), mode);
            int[] executorCpuNeedRes = getExecuteCpuNeedRes(JSON.parseObject(appConfig.getConfigJson()), mode);
            int acutorNeedRes = getAcutorNeedRes(JSON.parseObject(appConfig.getConfigJson()), mode);

            //2.获取租户的最大资源量限制，包括cpu和内存
            int[] sparkCpuMaxResInTenant = getSparkCpuMaxResInTenant(tenantMaxResource);
            int[] executeCpuMaxResInTenant = getExecuteCpuMaxResInTenant(tenantMaxResource);

            //3.获取app的最大资源量限制，包括cpu和内存
            int[] sparkCpuMaxResInApp = getSparkCpuMaxResInApp(appMaxResource);
            int[] executeCpuMaxResInApp = getExecuteCpuMaxResInApp(appMaxResource);

            //4.检测资源限制
            if ("local".equals(mode)) {
                //local模式只需检测spark driver相关参数限制
                // 记录应用配置信息
                log.info("app：{} 需要的DRIVER CPU:{}核，内存:{} MB", appConfig.getId(), sparkCpuNeedRes[0], sparkCpuNeedRes[1] * 1024);

                // 记录租户当前使用的资源信息
                log.info("租户已经使用的DRIVER CPU：{}核 和内存:{} MB", realTimeTenantResource.getLocal().getCores(), realTimeTenantResource.getLocal().getMemoryMB());

                // 记录APP和租户的资源限制情况
                log.info("APP的限制资源情况，DRIVER CPU为：{}核，内存：{} MB；租户的限制资源情况，DRIVER CPU为：{}核，内存：{} MB",
                        sparkCpuMaxResInApp[0],
                        sparkCpuMaxResInApp[1] * 1024,
                        sparkCpuMaxResInTenant[0],
                        sparkCpuMaxResInTenant[1] * 1024);

                if (sparkCpuNeedRes[0] <= sparkCpuMaxResInApp[0] && sparkCpuNeedRes[1] <= sparkCpuMaxResInApp[1]
                        && realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0] <= sparkCpuMaxResInTenant[0] && realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024 <= sparkCpuMaxResInTenant[1] * 1024) {
                    // 更新租户已经使用的资源信息
                    realTimeTenantResource.getLocal().setCores(realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0]);
                    realTimeTenantResource.getLocal().setMemoryMB(realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024);
                    realTimeTenantResource.setCores(realTimeTenantResource.getCores() + sparkCpuNeedRes[0]);
                    realTimeTenantResource.setMemoryMB(realTimeTenantResource.getMemoryMB() + sparkCpuNeedRes[1] * 1024);
                    return true;
                } else {
                    return false;
                }
            } else {
                //cluster模式需检测spark driver和executor相关参数限制
                //记录应用需求的资源信息
                log.info("app：{} 需要的DRIVER CPU:{}核和内存:{} MB,EXECUTOR CPU:{}核和内存:{} MB",
                        appConfig.getId(),
                        sparkCpuNeedRes[0],
                        sparkCpuNeedRes[1] * 1024,
                        executorCpuNeedRes[0] * (acutorNeedRes + 1),
                        (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1));

                // 记录租户实际使用的资源信息
                log.info("租户已经使用的DRIVER CPU:{}核和内存:{} MB,EXECUTOR CPU:{}核和内存:{} MB",
                        realTimeTenantResource.getLocal().getCores(),
                        realTimeTenantResource.getLocal().getMemoryMB(),
                        realTimeTenantResource.getCluster().getCores(),
                        realTimeTenantResource.getCluster().getMemoryMB());

                // 记录APP的限制资源情况
                log.info("APP的限制资源情况，DRIVER CPU为：{}核，内存：{} MB,EXECUTOR CPU为：{}核，内存：{} MB",
                        sparkCpuMaxResInApp[0],
                        sparkCpuMaxResInApp[1] * 1024,
                        executeCpuMaxResInApp[0],
                        executeCpuMaxResInApp[1] * 1024);

                // 记录租户的限制资源情况
                log.info("租户的限制资源情况，DRIVER CPU为：{}核，内存：{} MB,EXECUTOR CPU为：{}核，内存：{} MB",
                        sparkCpuMaxResInTenant[0],
                        sparkCpuMaxResInTenant[1] * 1024,
                        executeCpuMaxResInTenant[0],
                        executeCpuMaxResInTenant[1] * 1024);

                if (executorCpuNeedRes[0] * (acutorNeedRes + 1) <= executeCpuMaxResInApp[0] && (executorCpuNeedRes[1] + 1) * (acutorNeedRes + 1) <= executeCpuMaxResInApp[1]
                        && sparkCpuNeedRes[0] <= sparkCpuMaxResInApp[0] && sparkCpuNeedRes[1] <= sparkCpuMaxResInApp[1]
                        && realTimeTenantResource.getCluster().getCores() + executorCpuNeedRes[0] * (acutorNeedRes + 1) <= executeCpuMaxResInTenant[0] && realTimeTenantResource.getCluster().getMemoryMB() + (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1) <= executeCpuMaxResInTenant[1] * 1024
                        && realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0] <= sparkCpuMaxResInTenant[0] && realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024 <= sparkCpuMaxResInTenant[1] * 1024) {
                    // 更新租户已经使用的资源信息
                    realTimeTenantResource.getLocal().setCores(realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0]);
                    realTimeTenantResource.getLocal().setMemoryMB(realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024);
                    realTimeTenantResource.getCluster().setCores(realTimeTenantResource.getCluster().getCores() + executorCpuNeedRes[0] * (acutorNeedRes + 1));
                    realTimeTenantResource.getCluster().setMemoryMB(realTimeTenantResource.getCluster().getMemoryMB() + (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1));
                    realTimeTenantResource.setCores(realTimeTenantResource.getCores() + sparkCpuNeedRes[0] +executorCpuNeedRes[0] * (acutorNeedRes + 1));
                    realTimeTenantResource.setMemoryMB(realTimeTenantResource.getMemoryMB() + sparkCpuNeedRes[1] * 1024 + (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1));
                    return true;
                } else {
                    return false;
                }
            }
        }
    }


    private int[] getSparkCpuNeedRes(JSONObject needResource, String mode) {
        int[] sparkCpuNeedRes = null;
        //获取流程需要的资源量，包括cpu和内存
        if ("local".equals(mode)) {
            int cores = needResource.getIntValue("cores");
            int memoryGB = needResource.getIntValue("memoryGB");
            sparkCpuNeedRes = new int[]{cores, memoryGB};
        } else {
            String sparkCpuNeed = needResource.getString("sparkCpu");
            if (StringUtil.isNotBlank(sparkCpuNeed)) {
                sparkCpuNeedRes = Arrays.stream(sparkCpuNeed.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return sparkCpuNeedRes;
    }

    private int[] getExecuteCpuNeedRes(JSONObject needResource, String mode) {
        int[] executeCpuNeedRes = null;
        //获取流程需要的资源量，包括cpu和内存
        if ("local".equals(mode)) {
            return null;
        } else {
            String executeCpuNeed = needResource.getString("executeCpu");
            if (StringUtil.isNotBlank(executeCpuNeed)) {
                executeCpuNeedRes = Arrays.stream(executeCpuNeed.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return executeCpuNeedRes;
    }

    private int getAcutorNeedRes(JSONObject needResource, String mode) {
        //获取流程需要的执行器数量
        if ("local".equals(mode)) {
            return 0;
        } else {
            return needResource.getIntValue("actuator");
        }
    }

    private int[] getSparkCpuMaxResInTenant(List<SysTenantResourceConfigVO> resourceConfigVOS) {
        int[] sparkCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String sparkCpuMax = resourceConfigVO.getSparkCpu();
            if (StringUtil.isNotBlank(sparkCpuMax)) {
                sparkCpuMaxRes = Arrays.stream(sparkCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return sparkCpuMaxRes;
    }

    private int[] getExecuteCpuMaxResInTenant(List<SysTenantResourceConfigVO> resourceConfigVOS) {
        int[] executeCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String executeCpuMax = resourceConfigVO.getExecuteCpu();
            if (StringUtil.isNotBlank(executeCpuMax)) {
                executeCpuMaxRes = Arrays.stream(executeCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return executeCpuMaxRes;
    }

    private int[] getSparkCpuMaxResInApp(List<SysTenantResourceConfigVO> resourceConfigVOS) {
        int[] sparkCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().filter(resource -> resource.getType().equals("appMax")).findFirst().get();
            String sparkCpuMax = resourceConfigVO.getSparkCpu();
            if (StringUtil.isNotBlank(sparkCpuMax)) {
                sparkCpuMaxRes = Arrays.stream(sparkCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return sparkCpuMaxRes;
    }

    private int[] getExecuteCpuMaxResInApp(List<SysTenantResourceConfigVO> resourceConfigVOS) {
        int[] executeCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().filter(resource -> resource.getType().equals("appMax")).findFirst().get();
            String executeCpuMax = resourceConfigVO.getExecuteCpu();
            if (StringUtil.isNotBlank(executeCpuMax)) {
                executeCpuMaxRes = Arrays.stream(executeCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return executeCpuMaxRes;
    }

    private Map<Long, String> getDefaultMode(ModelAppEnableDTO appDTO) {
        List<Long> appIds = appDTO.getModelAppConfig().stream().map(ModelAppConfig::getId).collect(Collectors.toList());
        List<ModelApp> apps = listByIds(appIds);
        Map<Long, String> modeMap = apps.stream().collect(Collectors.toMap(ModelApp::getId, app -> {
            if (app.getType() == PublishAppType.BATCH.getType() || app.getType() == PublishAppType.FLOW.getType()) {
                return ModelRunModeEnum.LOCAL.getMode();
            } else {
                return ModelRunModeEnum.LIGHT.getMode();
            }
        }));
        return modeMap;
    }

    /**
     * 应用启停
     *
     * @param req     请求参数
     * @param app     单个应用
     * @param enabled 是否启用
     */
    public JSONArray call(WebApiReq req, ModelApp app, Integer enabled) {
        if (Objects.equals(PublishAppType.SYNC.getType(), app.getType())) {
            if (!YesNoEnum.yes(enabled)) {
                throw new BusinessException("同步应用不允许停止操作");
            }
            String code = DigestUtil.md5Hex(JSONObject.toJSONString(req));
            String key = MODEL_APP_CALL + ":" + code;
            JSONArray jsonArray = RedisUtil.get(key);
            if (null != jsonArray) {
                return jsonArray;
            }
            jsonArray = startSyncAppFlow(req, app);
            RedisUtil.set(key, jsonArray, 30, TimeUnit.SECONDS);
            return jsonArray;
        } else if (Objects.equals(PublishAppType.BATCH.getType(), app.getType())) {
            if (!YesNoEnum.yes(enabled)) {
                throw new BusinessException("批处理应用不允许停止操作");
            }
            return startBatchAppFlow(req, app);
        } else {
            if (!YesNoEnum.yes(enabled)) {
                stopFlows(Collections.singletonList(app.getId()));
                lambdaUpdate().set(ModelApp::getEnabled, enabled).set(ModelApp::getStatus, ModelAppStatusEnum.NOT_RUN.code()).eq(ModelApp::getId, app.getId()).update();
                return new JSONArray();
            } else {
                lambdaUpdate().set(ModelApp::getEnabled, enabled).eq(ModelApp::getId, app.getId()).update();
            }
            List<ModelAppParams> modelAppParams = modelAppParamsService.getModelAppParamsByAppId(app.getId());
            saveModelAppParams(app, req);
            boolean success = startFlowAppFlow(app.getId(), req.getIp(), req.getToken(), req.getUserId(), req.getTenantId());
            if (!success) {
                lambdaUpdate().set(ModelApp::getStatus, ModelAppStatusEnum.ERROR.code()).set(ModelApp::getEnabled, YesNoEnum.N.code()).eq(ModelApp::getId, app.getId()).update();
                rollback(modelAppParams, app);
                throw new BusinessException("应用启动失败");
            } else {
                baseMapper.updateRunning(CharSequenceUtil.join(",", Collections.singletonList(app.getId())), ModelAppStatusEnum.RUNNING.code());
            }
            return new JSONArray();
        }
    }

    private void saveModelAppParams(ModelApp app, WebApiReq req) {
        Long versionId = app.getVersionId();
        PublishModelProc publishModelProc = publishModelProcService.getById(versionId);
        if (Objects.isNull(publishModelProc)) {
            return;
        }
        List<ModelProcParams> flowParams = JSON.parseArray(publishModelProc.getFlowParam(), ModelProcParams.class);
        Map<String, ModelProcParams> flowParamsMap = flowParams.stream().collect(Collectors.toMap(ModelProcParams::getName, Function.identity()));
        JSONObject paramsMap = req.getFlowParams();
        List<ModelAppParams> modelAppParams = modelAppParamsService.getModelAppParamsByAppId(app.getId());
        Map<String, ModelAppParams> name2ModelAppParamMap = modelAppParams.stream().collect(Collectors.toMap(ModelAppParams::getName, Function.identity()));
        List<ModelAppParams> update = Lists.newArrayList();
        List<ModelAppParams> insert = Lists.newArrayList();

        if (!CollectionUtil.isEmpty(paramsMap)) {
            paramsMap.forEach((k, v) -> {
                if (name2ModelAppParamMap.containsKey(k)) {
                    ModelAppParams param = name2ModelAppParamMap.get(k);
                    param.setValue(v.toString());
                    update.add(param);
                } else {
                    ModelProcParams param = flowParamsMap.get(k);
                    if (Objects.nonNull(param)) {
                        ModelAppParams insertParam = BeanUtils.convert(param, ModelAppParams.class);
                        insertParam.setAppId(app.getId());
                        insertParam.setCreateTime(new Date());
                        insertParam.setValue(v.toString());
                        insert.add(insertParam);
                    }
                }
            });
        }
        if (!CollectionUtil.isEmpty(update)) {
            modelAppParamsService.updateBatchById(update);
        }
        if (!CollectionUtil.isEmpty(insert)) {
            modelAppParamsService.saveBatch(insert);
        }
    }

    /**
     * 回滚应用参数
     *
     * @param modelAppParams
     * @param app
     */
    private void rollback(List<ModelAppParams> modelAppParams, ModelApp app) {
        modelAppParamsService.deleteModelAppParams(app.getId());
        modelAppParams.forEach(param -> {
            param.setId(null);
        });
        modelAppParamsService.saveBatch(modelAppParams);
    }

    private JSONArray startBatchAppFlow(WebApiReq req, ModelApp modelApp) {
        RateLimiter rateLimiter = rateLimiterMap.get(modelApp.getId());
        if (Objects.isNull(rateLimiter)) {
            rateLimiter = new SliderWindowRateLimiter(template, DEFAULT_RATE_LIMIT_VALUE_KEY, DEFAULT_RATE_LIMIT_KEY_PREFIX);
            RateLimiter old = rateLimiterMap.putIfAbsent(modelApp.getId(), rateLimiter);
            if (Objects.nonNull(old)) {
                rateLimiter = old;
            }
        }
        // 判断限流
        if (!rateLimiter.tryAcquire(modelApp.getId().toString())) {
            throw new BusinessException("应用调用超过最大限流次数，请降低频率");
        }
        long flowInstanceId = invokeFlow(req, modelApp);
        return new JSONArray(Collections.singletonList(Collections.singletonMap("flowInstanceId", flowInstanceId)));
    }

    private void processSyncAndBatchModeApp(List<Long> ids, Integer enabled) {
        List<ModelApp> modelAppList = listByIds(ids);
        List<ModelApp> targetApps = modelAppList.stream().filter(app -> app.getType() == PublishAppType.SYNC.getType() || app.getType() == PublishAppType.BATCH.getType()).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(targetApps)) {
            for (ModelApp modelApp : targetApps) {
                PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());
                boolean result;
                if (YesNoEnum.yes(enabled)) {
                    result = callOpenSparkSession(publishModelProc, modelApp, JSON.parseObject(modelApp.getConfigJson()));
                    // 设置限流器
                    settingRateLimit(modelApp);
                } else {
                    stopModelAppFlowInstanceId(modelApp);
                    result = callCloseSparkSession(publishModelProc);
                    removeRateLimit(modelApp);
                }
                if (result) {
                    lambdaUpdate().set(ModelApp::getEnabled, enabled).eq(ModelApp::getId, modelApp.getId()).update();
                    ids.remove(modelApp.getId());
                } else {
                    throw new BusinessException(String.format("初始化应用%s失败", modelApp.getName()));
                }
            }
        }
    }

    public void stopModelAppFlowInstanceId(ModelApp app) {
        List<ModelAppUsage> usages = modelAppUsageService.listByAppId(app.getId(), ModelAppStatusEnum.RUNNING.code());
        usages.forEach(usage -> {
            flowService.stopPublishFlow(app.getFlowId(), usage.getInstanceId());
        });
    }

    private void settingRateLimit(ModelApp modelApp) {
        JSONObject jsonObject = JSON.parseObject(modelApp.getConfigJson());
        int qps = Integer.parseInt(jsonObject.getString("qps"));
        if (qps < 1) {
            throw new BusinessException("qps有效值必须为大于0的正整数");
        }
        RedisUtil.Hash.put(DEFAULT_RATE_LIMIT_VALUE_KEY, modelApp.getId().toString(), qps);
        RateLimiter rateLimiter = new SliderWindowRateLimiter(template, DEFAULT_RATE_LIMIT_VALUE_KEY, DEFAULT_RATE_LIMIT_KEY_PREFIX);
        rateLimiterMap.putIfAbsent(modelApp.getId(), rateLimiter);
    }

    private void removeRateLimit(ModelApp modelApp) {
        RedisUtil.Hash.del(DEFAULT_RATE_LIMIT_VALUE_KEY, modelApp.getId().toString());
        rateLimiterMap.remove(modelApp.getId());
    }

    /**
     * 获取租户资源
     *
     * @return 资源
     */
    public ResourceConfigDTO getListByTenantId() {
        SysUser loginUser = LoginHelper.getLoginUser();
        List<SysTenantResource> list = baseMapper.getListByTenantId(loginUser.getTenantId());
        JSONObject lightResource;
        JSONArray supportModes;
        try {
            LightResourceDTO lightResourceDto = getResidentResource();
            lightResource = lightResourceDto.getLightResource();
            supportModes = lightResourceDto.getSupportModes();
        } catch (Exception exception) {
            log.error("getResidentResource error", exception);
            lightResource = new JSONObject();
            lightResource.put("appName", "resident");
            lightResource.put("memoryMB", 1024);
            lightResource.put("memoryGB", 1);
            lightResource.put("cores", "1");
            lightResource.put("type", "light");

            supportModes = new JSONArray(Lists.newArrayList(ModelRunModeEnum.LIGHT.getMode()));
        }
        ResourceConfigDTO resourceConfigDTO = new ResourceConfigDTO();
        resourceConfigDTO.setTenantResources(list);
        resourceConfigDTO.setLightResources(lightResource);
        resourceConfigDTO.setSupportModes(supportModes);
        return resourceConfigDTO;
    }

    /**
     * 获取租户默认资源
     */
    public SysTenantResource getDefaultResourceByTenantId() {
        SysUser loginUser = LoginHelper.getLoginUser();
        String type = ResourceTypeEnum.APP_DEFAULT.getType();
        return baseMapper.getDefaultResourceByTenantId(loginUser.getTenantId(), type);
    }


    /**
     * 批量流处理应用
     *
     * @param ids
     * @param ip
     * @param token
     * @param userId
     * @param tenantId
     * @return
     */
    public synchronized BinaryTuple<List<Long>, List<Long>> startFlowAppFlows(List<Long> ids, String ip, String token, Long userId, Long tenantId) {
        List<ModelApp> apps = listByIds(ids);
        Set<Long> version = apps.stream().map(ModelApp::getVersionId).collect(Collectors.toSet());
        Map<Long, PublishModelProc> process = publishModelProcService.listByIds(version).stream()
                .collect(Collectors.toMap(PublishModelProc::getId, Function.identity(), (v1, v2) -> v2));

        List<ModelAppUsage> usages = new ArrayList<>();
        List<Long> success = Lists.newArrayList();
        List<Long> fail = Lists.newArrayList();

        Date date = new Date();
        apps.stream().filter(app -> !Objects.equals(ModelAppStatusEnum.RUNNING.code(), app.getStatus())).forEach(app -> {
            PublishModelProc proc = process.get(app.getVersionId());
            if (proc == null) {
                return;
            }
            try {
                List<ModelAppParams> appParams = modelAppParamsService.getModelAppParamsByAppId(app.getId());
                Map<String, Object> flowParams = CollectionUtil.isEmpty(appParams) ? Maps.newHashMap() : handlerModelAppParams(appParams);
                // 可能启动失败
                long id = flowService.startPublishFlow(proc, app.getConfigJson(), app.getMode(), flowParams, Maps.newHashMap(), app.getCalcType());
                ModelAppUsage usage = new ModelAppUsage();
                usage.setInstanceId(id);
                usage.setCreateTime(date);
                usage.setUserId(userId);
                usage.setFlowId(proc.getModelProcDefId());
                usage.setAppId(app.getId());
                usage.setIp(ip);
                usage.setToken(token);
                usage.setSuccess(ModelAppStatusEnum.RUNNING.code());
                usage.setRemark(ModelAppStatusEnum.RUNNING.desc());
                usage.setTenantId(tenantId);
                usages.add(usage);
                success.add(app.getId());
            } catch (Exception exception) {
                fail.add(app.getId());
                log.error("启动流程失败, appid={}", app.getId(), exception);
            }
        });

        // 保存记录
        if (!CollectionUtils.isEmpty(usages)) {
            modelAppUsageService.saveBatch(usages);
        }
        return BinaryTuple.of(success, fail);
    }

    private Map<String, Object> handlerModelAppParams(List<ModelAppParams> appParams) {
        Map<String, Object> result = Maps.newHashMap();
        appParams.forEach(param -> {
            if (param.getType().equals(DataTypeEnum.INT.getCode())) {
                result.put(param.getColumn(), DataTypeEnum.INT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.BIGINT.getCode())) {
                result.put(param.getColumn(), DataTypeEnum.BIGINT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.BOOLEAN.getCode())) {
                result.put(param.getColumn(), DataTypeEnum.BOOLEAN.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.FLOAT.getCode())) {
                result.put(param.getColumn(), DataTypeEnum.FLOAT.convert(param.getValue()));
            } else if (param.getType().equals(DataTypeEnum.DOUBLE.getCode())) {
                result.put(param.getColumn(), DataTypeEnum.DOUBLE.convert(param.getValue()));
            } else {
                result.put(param.getColumn(), param.getValue());
            }
        });
        return result;
    }

    private Map<String, Object> mergeModelAppParams(JSONObject flowParams, List<ModelAppParams> appParams) {
        Map<String, Object> params = handlerModelAppParams(appParams);
        params.putAll(flowParams);
        return params;
    }

    /**
     * 启动单个流处理应用
     *
     * @param id    id
     * @param ip     ip
     * @param token  token
     * @param userId 用户Id
     */
    public synchronized boolean startFlowAppFlow(Long id, String ip, String token, Long userId, Long tenantId) {
        try {
            return startFlow(id, ip, token, userId, tenantId);
        } catch (Exception e) {
            log.error("启动流程失败, appid={}", id, e);
        }
        return false;
    }

    /**
     * 一个应用只能启动一个流程实例
     *
     * @param id    id
     * @param ip     ip
     * @param token  token
     * @param userId 用户Id
     */
    private boolean startFlow(Long id, String ip, String token, Long userId, Long tenantId) {
        ModelApp app = getById(id);
        PublishModelProc process = publishModelProcService.getById(app.getVersionId());
        if (Objects.equals(ModelAppStatusEnum.RUNNING.code(), app.getStatus())) {
            return false;
        }
        List<ModelAppParams> appParams = modelAppParamsService.getModelAppParamsByAppId(app.getId());
        Map<String, Object> flowParams = CollectionUtil.isEmpty(appParams) ? Maps.newHashMap() : handlerModelAppParams(appParams);
        // 可能启动失败
        long flowInstanceId = flowService.startPublishFlow(process, app.getConfigJson(), app.getMode(), flowParams, Maps.newHashMap(), app.getCalcType());
        ModelAppUsage usage = new ModelAppUsage();
        usage.setInstanceId(flowInstanceId);
        usage.setCreateTime(new Date());
        usage.setUserId(userId);
        usage.setAppId(app.getId());
        usage.setFlowId(process.getModelProcDefId());
        usage.setIp(ip);
        usage.setToken(token);
        usage.setSuccess(ModelAppStatusEnum.RUNNING.code());
        usage.setRemark(ModelAppStatusEnum.RUNNING.desc());
        usage.setTenantId(tenantId);
        modelAppUsageService.save(usage);
        return true;
    }

    /**
     * 调用应用同步获取结果
     *
     * @param req
     * @param modelApp
     * @return
     */
    public JSONArray startSyncAppFlow(WebApiReq req, ModelApp modelApp) {
        RateLimiter rateLimiter = rateLimiterMap.get(modelApp.getId());
        if (Objects.isNull(rateLimiter)) {
            rateLimiter = new SliderWindowRateLimiter(template, DEFAULT_RATE_LIMIT_VALUE_KEY, DEFAULT_RATE_LIMIT_KEY_PREFIX);
            RateLimiter old = rateLimiterMap.putIfAbsent(modelApp.getId(), rateLimiter);
            if (Objects.nonNull(old)) {
                rateLimiter = old;
            }
        }
        // 判断限流
        if (!rateLimiter.tryAcquire(modelApp.getId().toString())) {
            throw new BusinessException("应用调用超过最大限流次数，请降低频率");
        }
        long flowInstanceId = invokeFlow(req, modelApp);
        SyncResultCountDownLatch countDownLatch = new SyncResultCountDownLatch(1);
        try {
            countDownLatchMap.put(flowInstanceId, countDownLatch);
            countDownLatch.await(55, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.error("invokeModelApp error", e);
            flowService.stopPublishFlow(modelApp.getFlowId(), flowInstanceId);
            countDownLatchMap.remove(flowInstanceId);
            throw new BusinessException(String.format("调用应用{}异常", modelApp.getName()));
        }
        try {
            JSONObject result = (JSONObject) countDownLatch.getAttachment();
            if (Objects.isNull(result)) {
                flowService.stopPublishFlow(modelApp.getFlowId(), flowInstanceId);
                throw new BusinessException("获取应用执行结果超时");
            } else {
                Integer status = result.getInteger("status");
                if (status > FlowStatus.SUCCESS.getStatus()) {
                    throw new BusinessException("应用执行失败");
                }
                return result.getJSONArray("std_out");
            }
        } finally {
            countDownLatchMap.remove(flowInstanceId);
        }
    }

    public long invokeFlow(WebApiReq req, ModelApp modelApp) {
        PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());
        List<NodeConfig> syncInputList = StringUtils.isNotEmpty(publishModelProc.getSyncInput()) ? JSON.parseArray(publishModelProc.getSyncInput(), NodeConfig.class) : Lists.newArrayList();
        Map<Long, List<NodeConfig>> replaceNodeConfigs = new HashMap<>();
        syncInputList.forEach(p -> {
            List<NodeConfigParamValueVO> paramValueList = StringUtils.isNotEmpty(p.getParamValue()) ? JSON.parseArray(p.getParamValue(), NodeConfigParamValueVO.class) : Lists.newArrayList();
            JSONObject object = req.getData();
            if (Objects.isNull(object)) {
                throw new BusinessException("输入参数data不能为空");
            }
            //重置替换值
            paramValueList.forEach(par -> par.setDefault_value(object.getString(par.getColumn())));
            p.setParamValue(JSON.toJSONString(paramValueList));
            replaceNodeConfigs.put(p.getModelProcNodeId(), Lists.newArrayList(p));
        });
        List<ModelAppParams> flowParams = modelAppParamsService.getModelAppParamsByAppId(modelApp.getId());
        Map<String, Object> mergeParams = mergeModelAppParams(req.getFlowParams(), flowParams);
        long flowInstanceId = flowService.startPublishFlow(publishModelProc, modelApp.getConfigJson(), modelApp.getMode(), mergeParams, replaceNodeConfigs, modelApp.getCalcType());
        log.info("flowInstanceId:{}", flowInstanceId);
        saveModelAppUsage(req, publishModelProc, modelApp, flowInstanceId);
        return flowInstanceId;
    }

    private void saveModelAppUsage(WebApiReq req, PublishModelProc publishModelProc, ModelApp modelApp, long flowInstanceId) {
        ModelAppUsage usage = new ModelAppUsage();
        usage.setInstanceId(flowInstanceId);
        usage.setCreateTime(new Date());
        usage.setUserId(req.getUserId());
        usage.setAppId(modelApp.getId());
        usage.setFlowId(publishModelProc.getModelProcDefId());
        usage.setIp(req.getIp());
        usage.setToken(req.getToken());
        usage.setSuccess(ModelAppStatusEnum.RUNNING.code());
        usage.setRemark(ModelAppStatusEnum.RUNNING.desc());
        usage.setTenantId(req.getTenantId());
        modelAppUsageService.save(usage);
    }


    /**
     * 释放countdownlatch, 解除阻塞
     *
     * @param instanceId
     */
    public void releaseCountDownLatch(Long instanceId, JSONObject result) {
        log.info("releaseCountDownLatch for flowInstanceId={}", instanceId);
        SyncResultCountDownLatch countDownLatch = countDownLatchMap.get(instanceId);
        if (Objects.nonNull(countDownLatch)) {
            countDownLatch.attach(result);
            countDownLatch.countDown();
            log.info("release countDownLatch success for flowInstanceId={}", instanceId);
        }
    }

    public boolean existCountDownLatch(Long instanceId) {
        SyncResultCountDownLatch countDownLatch = countDownLatchMap.get(instanceId);
        return Objects.nonNull(countDownLatch);
    }

    /**
     * 批量停止流程
     *
     * @param ids id集合
     */
    private void stopFlows(List<Long> ids) {
        List<ModelApp> apps = listByIds(ids);
        List<PublishModelProc> publish = publishModelProcService.listByIds(apps.stream().map(ModelApp::getVersionId).collect(Collectors.toList()));
        publish.forEach(usage -> flowService.stopPublishFlow(usage.getModelProcDefId(), usage.getCurrentProcInstanceId()));
    }

    /**
     * 批量删除
     *
     * @param ids    id集合
     * @param userId 用户id
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids, Long userId) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        List<ModelApp> apps = listByIds(ids);

        // 校验
        Consumer<LambdaQueryWrapper<ModelApp>> otherOrRunning = c -> c.ne(ModelApp::getCreator, userId)
                .and(lambda -> {
                    lambda.in(ModelApp::getType, Lists.newArrayList(PublishAppType.SYNC.getType(), PublishAppType.BATCH.getType())).eq(ModelApp::getEnabled, 1)
                            .or()
                            .eq(ModelApp::getType,PublishAppType.FLOW.getType()).eq(ModelApp::getStatus, ModelAppStatusEnum.RUNNING.code());
                });
        Integer count = lambdaQuery().in(ModelApp::getId, ids).and(otherOrRunning).count();
        if (count > 0) {
            throw new BusinessException("只能删除自己创建且非运行中的应用");
        }

        // 移除
        removeByIds(ids);
        long usageCount = modelAppUsageService.count(new LambdaQueryWrapper<ModelAppUsage>().in(ModelAppUsage::getAppId, ids));
        if (usageCount < 1000) {
            modelAppUsageService.removeByAppIds(ids);
        } else {
            // 记录太多，事务太大，造成卡主采用rabbitmq异步删除
            rabbitTemplate.convertAndSend(deleteModelAppUsageTopic, JSON.toJSONString(ids));
        }
        List<Long> publishModelIds = apps.stream().map(ModelApp::getVersionId).collect(Collectors.toList());
        publishModelProcService.removeByIds(publishModelIds);
        modelTableReferenceService.deleteReferenceByPublish(publishModelIds);
        businessSystemService.deleteApps(ids);
        modelAppParamsService.deleteModelAppParams(ids);
    }

    /**
     * @param filter
     * @param start
     * @param end
     * @return
     */
    public List<ModelAppStatusDto> pageInfoStatus(ModelApp filter, Date start, Date end) {
        // 查询
        List<ModelApp> page = list(filter, start, end);
        return page.stream().map(modelApp -> BeanUtils.copy(modelApp, ModelAppStatusDto.class)).collect(Collectors.toList());
    }

    /**
     * 分页查询
     *
     * @param filter 查询对象
     * @param start  起始时间
     * @param end    结束时间
     * @return 结果集
     */
    public List<ModelApp> pageInfo(ModelApp filter, Date start, Date end) {
        // 查询
        List<ModelApp> page = list(filter, start, end);

        // 获取id
        Set<Long> projectIds = new HashSet<>();
        Set<Long> flowIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        Set<Long> versionIds = new HashSet<>();
        page.forEach(app -> {
            projectIds.add(app.getProjectId());
            flowIds.add(app.getFlowId());
            userIds.add(app.getCreator());
            versionIds.add(app.getVersionId());
        });

        // 组装其他信息
        Map<Long, String> projName = modelProjectService.nameMap(projectIds);
        Map<Long, String> flowName = modelProcDefService.nameMap(flowIds);
        JSONObject jsonResult = remoteUserService.nameMap(userIds);
        int code = jsonResult.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonResult.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            throw new BusinessException("获取用户异常:" + msg);
        }
        Map<String, String> userName = jsonResult.getObject(Consts.JSON_RESULT_DATA, Map.class);
        page.forEach(app -> {
            app.setProjectName(projName.getOrDefault(app.getProjectId(), CharSequenceUtil.EMPTY));
            app.setFlowName(flowName.getOrDefault(app.getFlowId(), CharSequenceUtil.EMPTY));
            app.setCreatorName(userName.getOrDefault(String.valueOf(app.getCreator()), CharSequenceUtil.EMPTY));
        });
        return page;
    }

    public List<ModelApp> getAppByFlowId(Long flowId) {
        return lambdaQuery().eq(ModelApp::getFlowId, flowId).list();
    }

    /**
     * 获取app详情(画布和建模的运行结果)
     *
     * @param appId
     */
    public ModelAppSimplyDTO getAppDetail(Long appId) {
        ModelApp modelApp = getById(appId);
        ModelAppSimplyDTO modelAppSimplyDTO = new ModelAppSimplyDTO();
        PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());
        modelAppSimplyDTO.setId(appId);
        modelAppSimplyDTO.setFlow(publishModelProc.getContent());
        modelAppSimplyDTO.setExecInfo(publishModelProc.getExecInfo());
        modelAppSimplyDTO.setFlowParam(publishModelProc.getFlowParam());
        return modelAppSimplyDTO;
    }

    /**
     * 获取app流程content
     *
     * @param appId
     */
    public TemplateDTO getFlowContent(Long appId) {
        ModelApp modelApp = getById(appId);
        TemplateDTO templateDTO = new TemplateDTO();
        PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());

        List<ModelProcNode> modelProcNodes = modelProcNodeService.lambdaQuery().eq(ModelProcNode::getModelProcDefId, publishModelProc.getModelProcDefId()).list();
        List<Long> nodeTypeIds = modelProcNodes.stream().map(ModelProcNode::getModelProcNodeTypeId).distinct().collect(Collectors.toList());
        List<ModelProcNodeType> nodeTypes = modelProcNodeTypeService.listByIds(nodeTypeIds);

        templateDTO.setContent(publishModelProc.getContent());
        templateDTO.setNodeType(createTemplateNode(nodeTypes));
        return templateDTO;
    }

    private List<TemplateNodeDto> createTemplateNode(List<ModelProcNodeType> nodeTypes) {
        return nodeTypes.stream().map(nodeType -> {
            TemplateNodeDto templateNodeDto = new TemplateNodeDto();
            templateNodeDto.setId(nodeType.getId().intValue());
            templateNodeDto.setTypeName(nodeType.getTypeName());
            templateNodeDto.setDescription(nodeType.getDescription());
            templateNodeDto.setFunctionDesc(nodeType.getFunctionDesc());
            return templateNodeDto;
        }).collect(Collectors.toList());
    }

    /**
     * 根据条件过滤查询
     *
     * @param filter 过滤条件
     * @param start  起始时间
     * @param end    结束时间
     * @return 结果集
     */
    private List<ModelApp> list(ModelApp filter, Date start, Date end) {
        return lambdaQuery()
                .like(CharSequenceUtil.isNotBlank(filter.getName()), ModelApp::getName, filter.getName())
                .eq(filter.getType() != null, ModelApp::getType, filter.getType())
                .eq(filter.getStatus() != null, ModelApp::getStatus, filter.getStatus())
                .eq(filter.getEnabled() != null, ModelApp::getEnabled, filter.getEnabled())
                .eq(filter.getFlowId() != null, ModelApp::getFlowId, filter.getFlowId())
                .eq(filter.getProjectId() != null, ModelApp::getProjectId, filter.getProjectId())
                .eq(filter.getTenantId() != null, ModelApp::getTenantId, filter.getTenantId())
                .eq(filter.getCreator() != null, ModelApp::getCreator, filter.getCreator())
                .ge(start != null, ModelApp::getCreateTime, start)
                .lt(end != null, ModelApp::getCreateTime, end)
                .eq(ModelApp::getTenantId, LoginHelper.getTenantId())
                .orderByDesc(ModelApp::getId)
                .list();
    }

    /**
     * 获取开启的流处理应用
     *
     * @return
     */
    public List<ModelApp> getFlowApp() {
        return lambdaQuery()
                .eq(ModelApp::getType, PublishAppType.FLOW.getType())
                .eq(ModelApp::getEnabled, YesNoEnum.Y.code())
                .ne(ModelApp::getStatus, ModelAppStatusEnum.RUNNING)
                .list();
    }


    /**
     * 重命名及详情
     *
     * @param id     id
     * @param name   新名称
     * @param desc   新详情
     * @param userId 用户id
     */
    public void rename(Long id, String name, String desc, Long userId) {
        // 尝试更新 - 名称重复的情况
        try {
            boolean updated = lambdaUpdate().set(CharSequenceUtil.isNotBlank(name), ModelApp::getName, name)
                    .set(CharSequenceUtil.isNotBlank(desc), ModelApp::getDesc, desc)
                    .eq(ModelApp::getId, id)
                    .eq(ModelApp::getCreator, userId)
                    .update();

            if (!updated) {
                throw new BusinessException("只允许修改自己创建的应用");
            }

        } catch (DuplicateKeyException e) {
            throw new BusinessException("名称<" + name + ">已被使用, 请重新命名");
        }
    }

    /**
     * 启动定时任务
     *
     * @param id     应用id
     * @param config 配置信息
     */
    public void configTimer(Long id, JSONObject config) {
        ModelApp app = getById(id);
        if (app == null || !YesNoEnum.yes(app.getCanTimer())) {
            throw new BusinessException("该应用不存在或无法设置定时任务");
        }
        Integer enabled = config.getInteger("enabled");
        if (YesNoEnum.yes(enabled) && !YesNoEnum.yes(app.getEnabled())) {
            throw new BusinessException("应用已禁用，无法启动定时任务");
        }

        // 将cron表达式存储后更新
        config.put("cron", cronTime(config));

        ModelApp update = new ModelApp();
        update.setId(id);
        update.setTimer(config);
        update.setIsTimer(enabled);
        updateById(update);

        // 移除旧任务
        CronUtil.getScheduler().deschedule(id.toString());
        AppSchedulerUtil.removeTask(id);

        if (YesNoEnum.yes(enabled)) {
            resetTimer(id, config);
        }
    }

    /**
     * 解析定时任务 - 并加入定时队列中
     *
     * @param id     任务id
     * @param config 配置信息
     */
    private void resetTimer(Long id, JSONObject config) {
        String ipStr = "ip";
        String userIdStr = "userId";
        String tokenStr = "token";
        String typeStr = "type";
        String tenantIdStr = "tenantId";
        String ip = config.getString(ipStr);
        Long userId = config.getLong(userIdStr);
        String token = config.getString(tokenStr);
        Integer type = config.getInteger(typeStr);
        Long tenantId = config.getLong(tenantIdStr);

        if (type != 5) {
            String cron = config.getString("cron");
            if (CharSequenceUtil.isEmpty(cron)) {
                return;
            }

            CronUtil.getScheduler().schedule(id.toString(), cron, (Task) () -> {
                timerStartFlow(id, ip, token, userId, tenantId, config);
            });
        } else {
            Long seconds = config.getLong("seconds");
            if (seconds == null || seconds <= 1) {
                return;
            }

            AppSchedulerUtil.addTaskAsFixedRate(id, () -> {
                timerStartFlow(id, ip, token, userId, tenantId, config);
            }, seconds);
        }
    }

    private void timerStartFlow(Long id, String ip, String token, Long userId, Long tenantId, JSONObject config) {
        log.info("Model app timer is start, config = {}", config);
        ModelApp modelApp = getById(id);
        if (Objects.equals(modelApp.getStatus(), ModelAppStatusEnum.RUNNING.code())) {
            checkModelAppStatus(modelApp);
        }
        boolean success = startFlow(id, ip, token, userId, tenantId);
        if (success) {
            log.info("Model app timer is running, appId = {}", id);
            baseMapper.updateRunning(id.toString(), ModelAppStatusEnum.RUNNING.code());
            return;
        }
        log.warn("Model app timer is skip, appId = {}", id);
    }

    private void checkModelAppStatus(ModelApp modelApp) {
        PublishModelProc publishModelProc = publishModelProcService.getById(modelApp.getVersionId());
        Long flowInstanceId = publishModelProc.getCurrentProcInstanceId();
        if (Objects.nonNull(flowInstanceId)) {
            try {
                JSONObject result = remoteFlowClient.isPublishExecuting(publishModelProc.getModelProcDefId(), flowInstanceId);
                int code = result.getIntValue(Consts.JSON_RESULT_CODE);
                if (code != HttpStatus.OK.value()) {
                    log.error("get flow execute status failure:{}");
                } else {
                    boolean executing = result.getBoolean(Consts.JSON_RESULT_DATA);
                    if (!executing) {
                        baseMapper.updateRunning(modelApp.getId().toString(), ModelAppStatusEnum.ERROR.code());
                    }
                }
            } catch (Exception exception) {
                log.error("invoke isPublishExecuting failure", exception);
            }
        } else {
            baseMapper.updateRunning(modelApp.getId().toString(), ModelAppStatusEnum.ERROR.code());
        }
    }

    /**
     * 转成cron表达式
     *
     * @param config config
     * @return cron
     */
    private String cronTime(JSONObject config) {
        String timeStr = "time";
        String typeStr = "type";
        String dayStr = "days";
        Integer type = config.getInteger(typeStr);
        List<String> days = config.getJSONArray(dayStr).toJavaList(String.class);
        LocalTime time = LocalTime.parse(config.getString(timeStr));


        // 获取类型
        switch (type) {
            case 2:
                // 每天
                return time.format(DAY);
            case 3:
                // 每周
                return time.format(WEEK) + CharSequenceUtil.join(",", days);
            case 4:
                // 每月 - 如果是L则代表最后一天
                return time.format(MONTH).replace("--", CharSequenceUtil.join(",", days));
            case 5:
                return "";
            default:
                // 默认今天
                LocalDateTime date = LocalDate.now().atTime(time);
                return date.format(ONCE);
        }
    }

    /**
     * 运行完成回调
     *
     * @param flowId     流程id
     * @param versionId  快照id
     * @param instanceId 实例id
     * @param status     状态 - com.ikas.ai.framework.enums.FlowStatus
     * @param start      起始时间
     * @param end        结束时间
     * @param cause      原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void onFinish(Long flowId, Long versionId, Long instanceId, Integer status, Date start, Date end, String cause) {
        log.info("RabbitListener： flowId = {}, versionId = {}, instanceId = {}, status = {}",
                flowId, versionId, instanceId, status);
        ModelApp app = lambdaQuery().eq(ModelApp::getFlowId, flowId).eq(ModelApp::getVersionId, versionId).one();
        if (app == null) {
            log.error("Model App is not exists");
            return;
        }

        Long appId = app.getId();
        long time = DateUtil.between(start, end, DateUnit.MS, true);
        // 使用乐观锁同步更新时间
        if (!modelAppUsageService.updateTime(appId, instanceId, time)) {
            log.error("Model App is updated app is = {}, versionId = {}, status = {}", app.getId(), versionId, status);
            return;
        }

        ModelAppUsage usage = modelAppUsageService.get(appId, instanceId);
        usage.setSuccess(YesNoEnum.yes(status == 3));
        usage.setRemark(cause);
        usage.setCreateTime(start);
        modelAppUsageService.updateById(usage);
        log.info("Model Usage Info is updated = {}", usage);

        // 更新运行状态
        Integer appStatus = ModelAppStatusEnum.flowRunStatus(app, status).code();
        if (!Objects.equals(app.getType(), PublishAppType.SYNC.getType())) {
            lambdaUpdate().set(ModelApp::getStatus, appStatus).eq(ModelApp::getId, appId).update();
        }
    }

    /**
     * 根据调用方法返回相应信息
     *
     * @param req 请求参数
     * @return 结果
     */
    public JSON call(WebApiReq req) {
        ModelApp app = lambdaQuery().eq(ModelApp::getAppId, req.getAppId()).one();
        if (app == null) {
            throw new BusinessException("请输入正确的服务ID");
        }
        if ((Objects.equals(app.getType(), PublishAppType.SYNC.getType()) || Objects.equals(app.getType(), PublishAppType.BATCH.getType()))
                && app.getEnabled() == 0) {
            throw new BusinessException("请先联系管理开启服务");
        }
        switch (req.getMethod()) {
            case "start":
                // 启动
                return call(req, app, YesNoEnum.Y.code());
            case "status":
                // 查询应用状态
                return new JSONArray(Collections.singletonList(Collections.singletonMap("status", app.getStatus())));
            case "stop":
                // 停止应用
                return call(req, app, YesNoEnum.N.code());
            case "instanceStatus":
                // 查询实例状态
                if (app.getType() != PublishAppType.BATCH.getType()) {
                    throw new BusinessException(String.format("该应用类型【%s】不支持查询实例状态", PublishAppType.valueOf(app.getType()).getDesc()));
                }
                AppFinishLog finishLog = appFinishLogService.getById(Long.parseLong(req.getFlowInstanceId()));
                if (finishLog == null) {
                    // 处理 finishLog 为 null 的情况，例如抛出异常或返回错误消息
                    throw new BusinessException("未找到对应的实例状态记录");
                }
                HashMap<String, Object> map = new HashMap<>();
                map.put("status", "" + finishLog.getStatus());
                map.put("errMsg", finishLog.getErrMsg() != null ? finishLog.getErrMsg() : "");
                map.put("errorMsgDetails", finishLog.getErrorMsgDetails() != null ? finishLog.getErrorMsgDetails() : Lists.<String>newArrayList());
                return new JSONArray(Collections.singletonList(map));
            case "api":
                // 调用应用的Restful API
                break;
            default:
                throw new BusinessException("目前还不支持调用方法" + req.getMethod());
        }
        return new JSONArray();
    }

    /**
     * 调用信息获取
     *
     * @param id        id
     * @param urlFormat url模板
     * @return 调用信息
     */
    public ModelAppCallInfoDTO callInfo(Long id, String urlFormat) {
        ModelApp app = getById(id);
        if (app == null) {
            throw new BusinessException("应用不存在或已删除");
        }

        // 设置基本信息
        ModelAppCallInfoDTO dto = BeanUtils.copy(app, ModelAppCallInfoDTO.class);
        dto.setUrl(String.format(urlFormat, app.getAppId()));

        Optional.ofNullable(modelProjectService.getById(app.getProjectId()))
                .ifPresent(p -> dto.setProjectName(p.getName()));


        ModelProcDef modelProcDef = modelProcDefService.getById(app.getFlowId());
        if (null == modelProcDef) {
            throw new BusinessException("建模流程不存在");
        }
        dto.setFlowName(modelProcDef.getName());
        // 设置Head参数
        dto.setHead(ModelAppCallInfoDTO.Param.headerParam());

        //设置请求参数
        String commonMethodDesc = "start: 启动(流处理)/调用(同步处理和批处理), status: 查询应用状态, stop: 停止应用(流处理)";
        if (YesNoEnum.yes(app.getHasApi())) {
            commonMethodDesc += ", api: 调用应用的RESTful API";
        }
        ModelAppCallInfoDTO.Param commonMethod =
                ModelAppCallInfoDTO.Param.param("当前API提供的方法", "method", "string", 1, "start", commonMethodDesc);
        PublishModelProc publishModelProc = publishModelProcService.getById(app.getVersionId());
        if (Objects.isNull(publishModelProc)) {
            throw new BusinessException(String.format("发布流程不存在，id=%d", app.getVersionId()));
        }
        if (PublishAppType.SYNC.getType() == app.getType()) {
            buildSyncModelAppData(dto, commonMethod, publishModelProc);
        } else if (PublishAppType.BATCH.getType() == app.getType()) {
            buildBatchModelAppData(dto, publishModelProc);
        } else {
            buildFlowModelAppData(dto, publishModelProc);
        }
        return dto;
    }


    private void buildFlowModelAppData(ModelAppCallInfoDTO dto, PublishModelProc publishModelProc) {
        String batchMethodDesc = "start: 启动(流处理和批处理)/调用(同步处理), status: 查询应用状态, instanceStatus: 查询实例状态,stop: 停止应用(流处理)";
        ModelAppCallInfoDTO.Param batchMethod1 = ModelAppCallInfoDTO.Param.param("当前API提供的方法", "method", "string", 1, "start", batchMethodDesc);
        ModelAppCallInfoDTO.Param batchMethod2 = ModelAppCallInfoDTO.Param.param("批处理流程实例ID", "flowInstanceId", "string", 0, "xxxxxxxxxxxxx", "该参数只能和instanceStatus方法一起使用，例如 {\n" +
                "    \"method\":\"instanceStatus\",\n" +
                "    \"flowInstanceId\":\"1744276205049405442\"\n" +
                "}");

        ModelAppCallInfoDTO.Param flowParam =
                ModelAppCallInfoDTO.Param.param("传递的数据", "flowParams", "object", 0, "", "flowParams");
        //流程参数
        List<ModelProcParams> paramsList = StringUtils.isNotEmpty(publishModelProc.getFlowParam()) ? JSON.parseArray(publishModelProc.getFlowParam(), ModelProcParams.class) : Lists.newArrayList();
        List<ModelAppCallInfoDTO.Param> flowParams = paramsList.stream().map(p -> {
            return ModelAppCallInfoDTO.Param.param(p.getName(), p.getColumn(), p.getType(), 1, p.getValue(), p.getDesc());
        }).collect(Collectors.toList());
        flowParam.setSub(flowParams);

        dto.setInput(Arrays.asList(batchMethod1, flowParam, batchMethod2));
        ModelAppCallInfoDTO.Param errMsg = ModelAppCallInfoDTO.Param.param("错误信息", "errMsg", "string", 0, "", "");
        ModelAppCallInfoDTO.Param status = ModelAppCallInfoDTO.Param.param("状态", "status", "string", 0, "", "0=创建，1=准备，2=开始执行，3=成功执行，4=执行失败，5=暂停，6=停止");
        ModelAppCallInfoDTO.Param flowInstanceId = ModelAppCallInfoDTO.Param.param("批处理流程实例ID", "flowInstanceId", "string", 0, "xxxxxxxxxxxxx", "");
        List<ModelAppCallInfoDTO.Param> returnData = Arrays.asList(status, errMsg, flowInstanceId);
        dto.setOutput(ModelAppCallInfoDTO.Param.returnParam(returnData));
    }

    private void buildBatchModelAppData(ModelAppCallInfoDTO dto, PublishModelProc publishModelProc) {
        String batchMethodDesc = "start: 启动(流处理和批处理)/调用(同步处理), status: 查询应用状态, instanceStatus: 查询实例状态,stop: 停止应用(流处理)";
        ModelAppCallInfoDTO.Param batchMethod1 = ModelAppCallInfoDTO.Param.param("当前API提供的方法", "method", "string", 1, "start", batchMethodDesc);
        ModelAppCallInfoDTO.Param batchMethod2 = ModelAppCallInfoDTO.Param.param("批处理流程实例ID", "flowInstanceId", "string", 0, "xxxxxxxxxxxxx", "该参数只能和instanceStatus方法一起使用，例如 {\n" +
                "    \"method\":\"instanceStatus\",\n" +
                "    \"flowInstanceId\":\"1744276205049405442\"\n" +
                "}");

        ModelAppCallInfoDTO.Param flowParam =
                ModelAppCallInfoDTO.Param.param("传递的数据", "flowParams", "object", 0, "", "flowParams");
        //流程参数
        List<ModelProcParams> paramsList = StringUtils.isNotEmpty(publishModelProc.getFlowParam()) ? JSON.parseArray(publishModelProc.getFlowParam(), ModelProcParams.class) : Lists.newArrayList();
        List<ModelAppCallInfoDTO.Param> flowParams = paramsList.stream().map(p -> {
            return ModelAppCallInfoDTO.Param.param(p.getName(), p.getColumn(), p.getType(), 1, p.getValue(), p.getDesc());
        }).collect(Collectors.toList());
        flowParam.setSub(flowParams);

        //同步输入接口参数
        List<NodeConfig> syncInputList = StringUtils.isNotEmpty(publishModelProc.getSyncInput()) ? JSON.parseArray(publishModelProc.getSyncInput(), NodeConfig.class) : Lists.newArrayList();
        ModelAppCallInfoDTO.Param inputParams =
                ModelAppCallInfoDTO.Param.param("同步输入参数", "data", "object", 0, "", "data");

        Optional<NodeConfig> inputOptional = syncInputList.stream().filter(p -> NODE_CONFIG_PARAM_NAME.equals(p.getParamName())).findFirst();
        if (inputOptional.isPresent()) {
            NodeConfig p = inputOptional.get();
            List<NodeConfigParamValueVO> paramValueList = StringUtils.isNotEmpty(p.getParamValue()) ? JSON.parseArray(p.getParamValue(), NodeConfigParamValueVO.class) : Lists.newArrayList();
            List<ModelAppCallInfoDTO.Param> inputsub = paramValueList.stream().map(paramValue -> {
                return ModelAppCallInfoDTO.Param.param(paramValue.getColumn(), paramValue.getColumn(), paramValue.getType(), 1, paramValue.getDefault_value(), paramValue.getDesc());
            }).collect(Collectors.toList());
            inputParams.setSub(inputsub);
        }

        dto.setInput(Arrays.asList(batchMethod1, flowParam, inputParams, batchMethod2));
        ModelAppCallInfoDTO.Param errMsg = ModelAppCallInfoDTO.Param.param("错误信息", "errMsg", "string", 0, "", "");
        ModelAppCallInfoDTO.Param errorMsgDetails = ModelAppCallInfoDTO.Param.param("错误信息详情", "errorMsgDetails", "List<string>", 0, "", "");
        ModelAppCallInfoDTO.Param status = ModelAppCallInfoDTO.Param.param("状态", "status", "string", 0, "", "0=创建，1=准备 2=开始执行，3=成功执行 4=执行失败，5=暂停，6=停止");
        ModelAppCallInfoDTO.Param flowInstanceId = ModelAppCallInfoDTO.Param.param("批处理流程实例ID", "flowInstanceId", "string", 0, "xxxxxxxxxxxxx", "");
        List<ModelAppCallInfoDTO.Param> returnData = Arrays.asList(status, errMsg, errorMsgDetails, flowInstanceId);
        dto.setOutput(ModelAppCallInfoDTO.Param.returnParam(returnData));
    }

    private void buildSyncModelAppData(ModelAppCallInfoDTO dto, ModelAppCallInfoDTO.Param method, PublishModelProc publishModelProc) {
        ModelAppCallInfoDTO.Param flowParam =
                ModelAppCallInfoDTO.Param.param("传递的数据", "flowParams", "object", 0, "", "flowParams");
        //流程参数
        List<ModelProcParams> paramsList = StringUtils.isNotEmpty(publishModelProc.getFlowParam()) ? JSON.parseArray(publishModelProc.getFlowParam(), ModelProcParams.class) : Lists.newArrayList();
        List<ModelAppCallInfoDTO.Param> flowParams = paramsList.stream().map(p -> {
            return ModelAppCallInfoDTO.Param.param(p.getName(), p.getColumn(), p.getType(), 1, p.getValue(), p.getDesc());
        }).collect(Collectors.toList());
        flowParam.setSub(flowParams);
        //同步输入接口参数
        List<NodeConfig> syncInputList = StringUtils.isNotEmpty(publishModelProc.getSyncInput()) ? JSON.parseArray(publishModelProc.getSyncInput(), NodeConfig.class) : Lists.newArrayList();
        ModelAppCallInfoDTO.Param inputParams =
                ModelAppCallInfoDTO.Param.param("同步输入参数", "data", "object", 0, "", "data");

        Optional<NodeConfig> inputOptional = syncInputList.stream().filter(p -> NODE_CONFIG_PARAM_NAME.equals(p.getParamName())).findFirst();
        if (inputOptional.isPresent()) {
            NodeConfig p = inputOptional.get();
            List<NodeConfigParamValueVO> paramValueList = StringUtils.isNotEmpty(p.getParamValue()) ? JSON.parseArray(p.getParamValue(), NodeConfigParamValueVO.class) : Lists.newArrayList();
            List<ModelAppCallInfoDTO.Param> inputsub = paramValueList.stream().map(paramValue -> {
                return ModelAppCallInfoDTO.Param.param(paramValue.getColumn(), paramValue.getColumn(), paramValue.getType(), 1, paramValue.getDefault_value(), paramValue.getDesc());
            }).collect(Collectors.toList());
            inputParams.setSub(inputsub);
        }
        dto.setInput(Arrays.asList(method, flowParam, inputParams));
        List<NodeConfig> syncOutPutList = StringUtils.isNotEmpty(publishModelProc.getSyncOutput()) ? JSON.parseArray(publishModelProc.getSyncOutput(), NodeConfig.class) : Lists.newArrayList();
        //同步输出节点参数
        Optional<NodeConfig> outputOptional = syncOutPutList.stream().filter(p -> NODE_CONFIG_PARAM_NAME.equals(p.getParamName())).findFirst();
        if (outputOptional.isPresent()) {
            NodeConfig p = outputOptional.get();
            List<NodeConfigParamValueVO> paramValueList = StringUtils.isNotEmpty(p.getParamValue()) ? JSON.parseArray(p.getParamValue(), NodeConfigParamValueVO.class) : Lists.newArrayList();
            List<ModelAppCallInfoDTO.Param> output = paramValueList.stream().map(paramValue -> {
                return ModelAppCallInfoDTO.Param.param(paramValue.getColumn(), paramValue.getColumn(), paramValue.getType(), 1, paramValue.getDefault_value(), paramValue.getDesc());
            }).collect(Collectors.toList());
            dto.setOutput(ModelAppCallInfoDTO.Param.returnParam(output));
        }
    }

    /**
     * 获取所有应用名称
     *
     * @return 结果集
     */
    public List<ModelAppNameDTO> names() {
        return lambdaQuery().eq(ModelApp::getTenantId, LoginHelper.getTenantId()).select(ModelApp::getId, ModelApp::getName, ModelApp::getType).list()
                .stream().map(app -> {
                    ModelAppNameDTO modelAppNameDTO = new ModelAppNameDTO();
                    modelAppNameDTO.setId(app.getId());
                    modelAppNameDTO.setAppType(app.getType());
                    modelAppNameDTO.setName(app.getName());
                    return modelAppNameDTO;
                }).collect(Collectors.toList());
    }

    @Transactional
    public void processRunStatusTimeOut() {
        List<ModelApp> modelAppList = baseMapper.getProcessRunStatusTimeOutList(ModelAppStatusEnum.RUNNING.code(), PublishAppType.SYNC.getType());
        modelAppList.forEach(p -> {
            p.setStatus(ModelAppStatusEnum.ERROR.code());
        });
        if (!CollectionUtils.isEmpty(modelAppList)) {
            super.updateBatchById(modelAppList);

        }
    }

    /**
     * 标记为是否正式运行
     *
     * @param id         id
     * @param isOfficial 是否正式运行
     */
    public int updateIsOfficial(Long id, Boolean isOfficial) {
        ModelApp app = new ModelApp();
        app.setId(id);
        app.setIsOfficial(isOfficial);
        return baseMapper.updateById(app);
    }

    /**
     * 初始化应用的spark-session
     *
     * @param modelProc
     */
    public boolean callOpenSparkSession(PublishModelProc modelProc, ModelApp modelApp, JSONObject resource) {
        JSONObject body = new JSONObject();
        body.put("tenant_id", modelProc.getTenantId());
        body.put("project_id", modelProc.getProjectId());
        body.put("flow_id", modelProc.getModelProcDefId());
        body.put("app_id", modelProc.getId());
        body.put("flow_instance_id", 0);
        body.put("mode", modelApp.getMode());
        body.put("flow_resource", resource);
        body.put("calc_type", modelApp.getCalcType());

        OpenSessionInvoker openSessionInvoker = new OpenSessionInvoker(sparkSessionUrl);
        HttpInvokeResult<Boolean> httpInvokeResult = openSessionInvoker.invoke(body);

        if (httpInvokeResult.getCode() != org.apache.http.HttpStatus.SC_OK) {
            log.error("callOpenSparkSession error, msg ={}", httpInvokeResult.getMessage());
            return false;
        }
        return httpInvokeResult.getData();
    }

    /**
     * 检查应用的spark-session
     *
     * @param modelProc
     */
    public boolean sessionCheck(PublishModelProc modelProc, ModelApp modelApp) {
        JSONObject body = new JSONObject();
        body.put("tenant_id", modelProc.getTenantId());
        body.put("project_id", modelProc.getProjectId());
        body.put("flow_id", modelProc.getModelProcDefId());
        body.put("app_id", modelProc.getId());
        body.put("flow_instance_id", modelProc.getCurrentProcInstanceId());
        String flowType = null;
        if (Objects.equals(modelApp.getType(), PublishAppType.BATCH.getType())) {
            flowType = FlowType.BATCH_FULL_FLOW.name();
        } else if (Objects.equals(modelApp.getType(), PublishAppType.FLOW.getType())) {
            flowType = FlowType.INFERENCE.name();
        }  else if (Objects.equals(modelApp.getType(), PublishAppType.SYNC.getType())) {
            flowType = FlowType.SYNC_FULL_FLOW.name();
        }
        body.put("flow_type", flowType);

        SessionCheckInvoker sessionCheckInvoker = new SessionCheckInvoker(sparkSessionUrl);
        HttpInvokeResult<Boolean> httpInvokeResult = sessionCheckInvoker.invoke(body);

        if (httpInvokeResult.getCode() != org.apache.http.HttpStatus.SC_OK) {
            log.error("session check error, msg ={}", httpInvokeResult.getMessage());
            return false;
        }
        return httpInvokeResult.getData();
    }

    /**
     * 关闭应用的spark-session
     *
     * @param modelProc
     */
    public boolean callCloseSparkSession(PublishModelProc modelProc) {
        JSONObject body = new JSONObject();
        body.put("tenant_id", modelProc.getTenantId());
        body.put("project_id", modelProc.getProjectId());
        body.put("flow_id", modelProc.getModelProcDefId());
        body.put("app_id", modelProc.getId());
        body.put("flow_instance_id", 0);

        CloseSessionInvoker closeSessionInvoker = new CloseSessionInvoker(sparkSessionUrl);
        HttpInvokeResult<Boolean> httpInvokeResult = closeSessionInvoker.invoke(body);
        if(httpInvokeResult.getCode() != org.apache.http.HttpStatus.SC_OK){
            log.error("callCloseSparkSession error, msg ={}", httpInvokeResult.getMessage());
            return false;
        }
        return httpInvokeResult.getData();
    }

    /**
     * 获取spark 轻量级资源
     *
     * @return
     */
    public LightResourceDTO getResidentResource() {
        LightResourceInvoker lightResourceInvoker = new LightResourceInvoker(sparkSessionUrl);
        HttpInvokeArrayResult<JSONObject> result = lightResourceInvoker.invoke();
        if(result.getCode() != org.apache.http.HttpStatus.SC_OK){
            log.error("getResidentResource error, msg ={}", result.getMessage());
            throw new BusinessException("获取轻量模式资源异常");
        }
        LightResourceDTO mergeResult = new LightResourceDTO();
        if (Objects.nonNull(result.getData())) {
            JSONObject lightResource = new JSONObject();
            lightResource.put("appName", "resident");
            lightResource.put("type", "local");
            lightResource.put("memoryMB", 0);
            lightResource.put("memoryGB", 0);
            lightResource.put("cores", 0);

            Set<String> supportModes = Sets.newHashSet();
            for (JSONObject jsonObject : result.getData()) {
                if (jsonObject.containsKey("light_resources")) {
                    JSONObject tmpObject = jsonObject.getJSONObject("light_resources");
                    lightResource.put("memoryMB", lightResource.getIntValue("memoryMB") + tmpObject.getIntValue("memoryMB"));
                    lightResource.put("memoryGB", lightResource.getIntValue("memoryGB") + tmpObject.getIntValue("memoryGB"));
                    lightResource.put("cores", lightResource.getIntValue("cores") + tmpObject.getIntValue("cores"));
                }
                if (jsonObject.containsKey("support_modes")) {
                    List<String> modes = jsonObject.getJSONArray("support_modes").toJavaList(String.class);
                    supportModes.addAll(modes);
                }
            }
            mergeResult.setLightResource(lightResource);
            mergeResult.setSupportModes(new JSONArray(new ArrayList<>(supportModes)));
        }
        return mergeResult;
    }

    /**
     * 根据PublishModelProc ID获取ModelApp ID
     *
     * @param publishModelProcId
     * @return
     */
    public ModelApp queryModelAppByPublishId(Long publishModelProcId) {
        LambdaQueryWrapper<ModelApp> queryWrapper = new LambdaQueryWrapper<ModelApp>().eq(ModelApp::getVersionId, publishModelProcId);
        ModelApp modelApp = baseMapper.selectOne(queryWrapper);
        return modelApp;
    }

    /**
     * 更新流程状态
     *
     * @param id
     */
    public void updateRunning(Long id) {
        baseMapper.updateRunning(id.toString(), ModelAppStatusEnum.RUNNING.code());
    }

    /**
     * 更新流程status
     *
     * @param ids
     * @param enabled
     */
    public void enableApp(List<Long> ids, Integer enabled) {
        lambdaUpdate().set(ModelApp::getEnabled, enabled).in(ModelApp::getId, ids).update();
    }

    /**
     * 应用切换流程版本
     *
     * @param modelProcDefVersionId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public ModelApp exchangeVersion(Long appId, Long modelProcDefVersionId) throws BusinessException {
        ModelApp app = getById(appId);
        PublishModelProc publishModelProc = publishModelProcService.getById(app.getVersionId());
        ModelProcDefVersion modelProcDefVersion = modelProcDefVersionService.getById(modelProcDefVersionId);
        if (Objects.isNull(modelProcDefVersion)) {
            throw new BusinessException("流程版本不存在");
        }
        if (Objects.equals(app.getEnabled(), YesNoEnum.Y.code())) {
            throw new BusinessException("当前应用正在运行中，不能切换版本");
        }

        app.setResultColumnInfo(modelProcDefVersion.getResultColumnInfo());
        app.setKafkaOutputNodeConfig(modelProcDefVersion.getKafkaOutputNodeConfig());
        app.setLinkVersionId(modelProcDefVersion.getId());
        updateById(app);

        publishModelProc.setNodes(modelProcDefVersion.getNodes());
        publishModelProc.setConfigs(modelProcDefVersion.getConfigs());
        publishModelProc.setLines(modelProcDefVersion.getLines());
        publishModelProc.setContent(modelProcDefVersion.getContent());
        publishModelProc.setSyncInput(modelProcDefVersion.getSyncInput());
        publishModelProc.setSyncOutput(modelProcDefVersion.getSyncOutput());
        publishModelProc.setFlowParam(modelProcDefVersion.getFlowParam());
        publishModelProc.setExecInfo(modelProcDefVersion.getExecInfo());
        publishModelProc.setDataSourceIds(modelProcDefVersion.getDataSourceIds());
        publishModelProc.setDataViewIds(modelProcDefVersion.getDataViewIds());
        publishModelProcService.updateById(publishModelProc);
        modelAppParamsService.deleteModelAppParams(appId);
        modelAppParamsService.saveModelAppParams(publishModelProc, appId);
        return app;
    }

    /**
     * 保存流程版本同时更新应用
     *
     * @param appId
     * @param modelProcDefVersionDTO
     * @return
     * @throws BusinessException
     */
    @Transactional
    public ModelApp saveAndExchangeProcDefVersion(Long appId, ModelProcDefVersionDTO modelProcDefVersionDTO) throws BusinessException {
        ModelProcDefVersion modelProcDefVersion = modelProcDefVersionService.saveModelProcDefVersion(modelProcDefVersionDTO);
        return exchangeVersion(appId, modelProcDefVersion.getId());
    }

    public List<ModelApp> modelAppLinkFlowVersion(Long modelProcVersionId) {
        LambdaQueryWrapper<ModelApp> queryWrapper = new LambdaQueryWrapper<ModelApp>().eq(ModelApp::getLinkVersionId, modelProcVersionId);
        return list(queryWrapper);
    }

    public ModelProcDef getDef(Long id) {
        return modelProcDefService.getById(id);
    }
}