package com.ikas.ai.server.module.dashboard.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.feign.RemoteTenantService;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.DateTimeUtil;
import com.ikas.ai.common.utils.ObjectUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.dashboard.constants.QueryTagConst;
import com.ikas.ai.server.module.dashboard.dao.PortalDao;
import com.ikas.ai.server.module.dashboard.model.*;
import com.ikas.ai.server.module.dashboard.service.PortalService;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.model.service.ModelAppResourceService;
import com.ikas.ai.server.module.resource.model.vo.ResourceUseRespVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 驾驶舱服务类
 * @author dbh
 */
@Service
@SuppressWarnings("all")
public class PortalServiceImpl implements PortalService {


    @Resource
    private ModelAppResourceService modelAppResourceService;
    @Resource
    private RemoteTenantService remoteTenantService;
    @Resource
    private HdfsService hdfsService;
    @Resource
    private PortalDao portalDao;

    /**
     * cpu核心数和内存统计
     * @return
     */
    @Override
    public TenantResourceVO statisticByTenant(String queryType) {
        TenantResourceVO resourceVO = new TenantResourceVO();
        JSONObject data = modelAppResourceService.totalResource();
        if (data == null) {
            throw new BusinessException("获取总资源失败，请联系管理员");
        }
        Long memoryMB = data.getLong("memoryMB");
        Long memoryGB = data.getLong("memoryGB");
        int cores = data.getIntValue("cores");
        resourceVO.setCpuMax(cores);
        resourceVO.setMemorymax(memoryGB);

        Long fsCapacity = hdfsService.getFsCapacity();
        if(fsCapacity == null){
            throw new BusinessException("获取HDFS容量出错, 值：" + fsCapacity);
        }
        BigDecimal disk_num = new BigDecimal(fsCapacity.doubleValue()/1024/1024/1024);
        double maxDisk = disk_num.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        resourceVO.setDiskMax(maxDisk);

        List<ResourceUseRespVO> listResourceUse = (List<ResourceUseRespVO>)JedisUtil.getObject(CacheConstants.RESOURCE_USE_PREFIX + "index_" + LoginHelper.getTenantId());
        if(CollectionUtil.isEmpty(listResourceUse)) {
            listResourceUse = portalDao.listTenantProjectInfo();
            JedisUtil.setObject(CacheConstants.RESOURCE_USE_PREFIX + "index_" + LoginHelper.getTenantId(), listResourceUse, 15);
        }
        //计算汇总数据
        if (!CollectionUtil.isEmpty(listResourceUse)) {
            Set<Long> tenantIdSet = listResourceUse.stream().map(ResourceUseRespVO::getTenantId).collect(Collectors.toSet());
            List<AppResource> dtos = tenantIdSet.stream().map(tenantId -> {
                JSONObject jsonObject = modelAppResourceService.totalResourceByTenant(tenantId);
                return jsonObject.toJavaObject(AppResource.class);
            }).collect(Collectors.toList());
            switch (queryType) {
                case "cpu":
                    int coreSum = dtos.stream().mapToInt(item -> item.getCores() != null? item.getCores() : 0).sum();
                    resourceVO.setCpuNum(coreSum);
                    resourceVO.setTotal(coreSum);
                    resourceVO.setUnit("核");
                    break;
                case "memory":
                    Long memorySum = dtos.stream().mapToLong(item -> !ObjectUtil.isNull(item.getMemoryMB()) ? item.getMemoryMB() : 0L).sum();
                    resourceVO.setMemoryNum(memorySum / 1024);
                    resourceVO.setTotal(memorySum / 1024);
                    resourceVO.setUnit("G");
                    break;
                case "disk":
                    //遍历各appId 获取磁盘占用，并相加
                    double dd = 0.0;
                    Set<Long> longSet = listResourceUse.stream().map(ResourceUseRespVO::getTenantId).collect(Collectors.toSet());
                    for (Long tenantId : longSet) {
                        Long diskConsumeds = modelAppResourceService.getTenantDiskConsumed(tenantId);
                        dd += diskConsumeds != null ? diskConsumeds.doubleValue()/1024/1024/1024 : 0.0;
                        double doubleValue = new BigDecimal(dd).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                        resourceVO.setDiskNum(doubleValue);
                        resourceVO.setTotal(doubleValue);
                    }
                    resourceVO.setUnit("G");
                    break;
                default:
                    throw new BusinessException("参数不合法");
            }

            //查询各租户总资源- 取租户初始化配置的资源信息
            JSONObject jsonObject = remoteTenantService.listAll("self");
            JSONArray dataArray = jsonObject.getJSONArray("data");
            if(dataArray == null || dataArray.isEmpty()){
                throw new BusinessException("获取租户资源失败， 请联系管理员");
            }
            List<SysTenantResourceConfigVO> listResult = dataArray.toJavaList(SysTenantResourceConfigVO.class);
            Map<Long, List<SysTenantResourceConfigVO>> listMap = listResult.stream().collect(Collectors.groupingBy(SysTenantResourceConfigVO::getTenantId));
            //处理柱状图数据
            List<ResourceChildVO> list = list(queryType, listResourceUse, listMap);
            resourceVO.setList(list);
        }
        return resourceVO;
    }

    /**
     * 柱状图统计数据组装
     * @param queryType 查询类型
     * @param listResourceUse 资源对象
     * @return
     */
    private List<ResourceChildVO> list(String queryType, List<ResourceUseRespVO> listResourceUse, Map<Long, List<SysTenantResourceConfigVO>> configMap){
        //计算明细数据
        List<ResourceChildVO> list = new ArrayList<>();
        Map<String, List<ResourceUseRespVO>> map = listResourceUse.stream().collect(Collectors.groupingBy(item -> (item.getTenantId() + "_"+ item.getTenantName())));
        switch (queryType){
            case "cpu":
                for (Map.Entry<String, List<ResourceUseRespVO>> entry: map.entrySet()) {
                    String entryKey = entry.getKey();
                    String tenant_id = entryKey.split("_")[0];
                    String tenant_name = entryKey.split("_")[1];
                    ResourceChildVO chartVO = ResourceChildVO.builder().build();
                    Long tenantId = Long.valueOf(tenant_id);
                    chartVO.setTenantId(tenantId);
                    chartVO.setTenantName(tenant_name);
                    Map<String,Object> keyValue = new HashMap<>();
                    List<ResourceUseRespVO> res = entry.getValue();
                    //查询租户已使用资源
                    int cpuNum = 0;
                    JSONObject jsonObject = modelAppResourceService.totalResourceByTenant(tenantId);
                    AppResource appResource = jsonObject.toJavaObject(AppResource.class);
                    cpuNum = appResource.getCores();
                    keyValue.put("已使用", cpuNum);
                    //获取租户总资源
                    int sumCores = 0;
                    List<SysTenantResourceConfigVO> voList = configMap.get(tenantId);
                    if(!CollectionUtil.isEmpty(voList)){
                        sumCores = voList.stream().mapToInt(item -> {
                            if(item != null){
                                String sparkCpu = item.getSparkCpu();
                                String executeCpu = item.getExecuteCpu();
                                return Integer.parseInt(sparkCpu.split("-")[0]) + Integer.parseInt(executeCpu.split("-")[0]);
                            }
                            return 0;
                        }).sum();
                    }
                    keyValue.put("未使用", sumCores - cpuNum <= 0 ? 0 : sumCores - cpuNum);
                    chartVO.setKeyValue(keyValue);
                    list.add(chartVO);
                }
                break;
            case "memory":
                for (Map.Entry<String, List<ResourceUseRespVO>> entry: map.entrySet()) {
                    long memoryUse = 0;
                    String entryKey = entry.getKey();
                    String tenant_id = entryKey.split("_")[0];
                    String tenant_name = entryKey.split("_")[1];
                    ResourceChildVO chartVO = ResourceChildVO.builder().build();
                    long tenantId = Long.parseLong(tenant_id);
                    chartVO.setTenantId(tenantId);
                    chartVO.setTenantName(tenant_name);
                    Map<String,Object> keyValue = new HashMap<>();
                    List<ResourceUseRespVO> res = entry.getValue();
                    JSONObject jsonObject = modelAppResourceService.totalResourceByTenant(tenantId);
                    AppResource appResource = jsonObject.toJavaObject(AppResource.class);
                    memoryUse = appResource.getMemoryMB()/1024;
                    keyValue.put("已使用", memoryUse);
                    //获取租户总资源
                    int sumMemory = 0;
                    List<SysTenantResourceConfigVO> voList = configMap.get(tenantId);
                    if(!CollectionUtil.isEmpty(voList)){
                        sumMemory = voList.stream().mapToInt(item -> {
                            if(item != null){
                                String sparkCpu = item.getSparkCpu();
                                String executeCpu = item.getExecuteCpu();
                                return Integer.parseInt(sparkCpu.split("-")[1]) + Integer.parseInt(executeCpu.split("-")[1]);
                            }
                            return 0;
                        }).sum();
                    }
                    keyValue.put("未使用", sumMemory - memoryUse <= 0 ? 0 : sumMemory - memoryUse);
                    chartVO.setKeyValue(keyValue);
                    list.add(chartVO);
                }
                break;
            case "disk":
                for (Map.Entry<String, List<ResourceUseRespVO>> entry : map.entrySet()) {
                    String entryKey = entry.getKey();
                    String tenant_id = entryKey.split("_")[0];
                    String tenant_name = entryKey.split("_")[1];
                    ResourceChildVO chartVO = ResourceChildVO.builder().build();
                    long tenantId = Long.parseLong(tenant_id);
                    chartVO.setTenantId(tenantId);
                    chartVO.setTenantName(tenant_name);
                    Map<String,Object> keyValue = new HashMap<>();
                    double diskUse = 0.0;
                    Long diskConsumeds = modelAppResourceService.getTenantDiskConsumed(tenantId);
                    diskUse += diskConsumeds != null ? diskConsumeds.doubleValue()/1024/1024/1024 : 0;
                    double doubleValue = new BigDecimal(diskUse).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    keyValue.put("已使用", doubleValue);
                    //获取租户总资源
                    double sumDisk = 0.0;
                    List<SysTenantResourceConfigVO> voList = configMap.get(tenantId);
                    if(!CollectionUtil.isEmpty(voList)){
                        sumDisk = voList.stream().mapToDouble(item -> {
                            if(item != null){
                                String diskSize = item.getDiskSize();
                                return Double.parseDouble(diskSize);
                            }
                            return 0.0;
                        }).sum();
                    }
                    double value = new BigDecimal(sumDisk - diskUse).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    keyValue.put("未使用", value <= 0 ? 0 : value);
                    chartVO.setKeyValue(keyValue);
                    list.add(chartVO);
                }
                break;
            default:
                throw new BusinessException("参数不合法");
        }
        return list;
    }


    /**
     * 各模块汇总统计
     * @param tenantId
     * @return
     */
    @Override
    public DataCountVO statisticCount(Long tenantId) {
        DataCountVO dataCountVO = DataCountVO.builder().build();
        Long count1 = portalDao.countTemplate(tenantId);
        dataCountVO.setAppTemplates(count1);

        Long count2 = portalDao.countAlgorithmModel(tenantId);
        dataCountVO.setAlgorithmModels(count2);

        Long count3 = portalDao.countSysComp(tenantId);
        dataCountVO.setSysComp(count3);

        Long count4 = portalDao.countCustomComp(tenantId);
        dataCountVO.setCustomComp(count4);

        Long count5 = portalDao.countApiNum(tenantId);
        dataCountVO.setApiNum(count5);

        Long count6 = portalDao.countFileNum(tenantId);
        dataCountVO.setFileNum(count6);

        Long count7 = portalDao.countDatabaseNum(tenantId);
        dataCountVO.setDatabaseNum(count7);

        Long count8 = portalDao.countDataSetNum(tenantId);
        dataCountVO.setDataSetNum(count8);

        Long count9 = portalDao.countStreamNum(tenantId);
        dataCountVO.setStreamNum(count9);

        Long count10 = portalDao.countTableNum(tenantId);
        dataCountVO.setTableNum(count10);
        return dataCountVO;
    }

    /**
     * 模型成果总数
     * @return
     */
    @Override
    public Long modelTotal(Long tenantId) {
        Long total = portalDao.modelTotal(tenantId);
        return total;
    }

    /**
     * 应用模板统计
     * @return
     */
    @Override
    public ModelTelplateVO modelTelplate(Long tenantId) {
        ModelTelplateVO modelTelplateVO = new ModelTelplateVO();
        List<ModelTelplateChild> list = portalDao.modelTelplate(tenantId);
        modelTelplateVO.setList(list);
        LongSummaryStatistics summaryStatistics = list.stream().collect(Collectors.summarizingLong(ModelTelplateChild::getCount));
        Long total = summaryStatistics!=null ? summaryStatistics.getSum(): 0L;
        modelTelplateVO.setTotal(total);
        return modelTelplateVO;
    }

    @Override
    public AlgorithmModelVO modelAlgorithm(Long tenantId) {
        AlgorithmModelVO algorithmModelVO = new AlgorithmModelVO();
        List<AlgorithmModelChild> list = portalDao.modelAlgorithm(tenantId);
        algorithmModelVO.setList(list);
        LongSummaryStatistics summaryStatistics = list.stream().collect(Collectors.summarizingLong(AlgorithmModelChild::getCount));
        Long total = summaryStatistics!=null ? summaryStatistics.getSum() : 0L;
        algorithmModelVO.setTotal(total);
        return algorithmModelVO;
    }

    @Override
    public List<ResultSourceVO> resultSource(Long tenantId) {
        List<ResultSourceVO> result = portalDao.resultSource(tenantId);
        return result;
    }

    /**
     * 模型调用趋势接口
     * @param queryTag
     * @param tenantId
     * @return
     */
    @Override
    public List<InvocationTrendVO> invocationTrend(String queryTag, Long tenantId) {
        Date curDate = DateTimeUtil.getCurDate();
        List<String> dateBetween = null;
        switch (queryTag){
            case QueryTagConst.WEEK:
                //按周统计
                dateBetween = DateTimeUtil.listDateBetween(DateTimeUtil.getCustomDate(-7), curDate);
                break;
            case QueryTagConst.MONTH:
                //按月统计
                dateBetween = DateTimeUtil.listDateBetween(DateTimeUtil.getCustomDate(-30), curDate);
                break;
            case QueryTagConst.HALF:
                //半年统计
                dateBetween = DateTimeUtil.listDateBetween(DateTimeUtil.getCustomDate(-180), curDate);
            case QueryTagConst.YEAR:
                //1年统计
                dateBetween = DateTimeUtil.listDateBetween(DateTimeUtil.getCustomDate(-365), curDate);
                break;
            default:
                throw new BusinessException("参数不合法");
        }
        List<InvocationTrendVO> list = portalDao.invocationTrend(queryTag,tenantId);
        Map<String, List<InvocationTrendVO>> listMap = list.stream().collect(Collectors.groupingBy(item -> item.getDate()));
        dateBetween.forEach(key -> {
            List<InvocationTrendVO> trendVOList = listMap.get(key);
            if(trendVOList == null){
                list.add(InvocationTrendVO.builder().date(key).count(0L).build());
            } else {
                List<String> dates = trendVOList.stream().map(InvocationTrendVO::getDate).collect(Collectors.toList());
                Long count = trendVOList.get(0).getCount();
                if(!dates.contains(key)) {
                    list.add(InvocationTrendVO.builder().date(key).count(count).build());
                }
            }
        });
        List<InvocationTrendVO> result = list.stream().sorted(Comparator.comparing(InvocationTrendVO::getDate)).collect(Collectors.toList());
        return result;
    }

    /**
     * 模型调用top5接口
     * @param queryTag
     * @param tenantId
     * @return
     */
    @Override
    public List<InvocationTopVO> invocationTop(String queryTag, Long tenantId) {
        Assert.isTrue(QueryTagConst.ONE_DAY.equals(queryTag) || QueryTagConst.THREE_DAY.equals(queryTag) || QueryTagConst.WEEK.equals(queryTag), "参数不合法");

        List<InvocationTopVO> list = new ArrayList<>();
        List<InvocationTopVO> result =  portalDao.invocationTop10(queryTag, tenantId);
        Map<String, List<InvocationTopVO>> group = result.stream().collect(Collectors.groupingBy(InvocationTopVO::getServiceName));
        group.entrySet().stream().forEach(entry -> {
            List<InvocationTopVO> tmpList = entry.getValue();
            int allCount = tmpList.stream().map(InvocationTopVO::getCount).reduce(0, (t1, t2) -> t1 + t2);
            int successCount = tmpList.stream().filter(t -> t.getSuccess() == 1).map(InvocationTopVO::getCount).reduce(0, (t1, t2) -> t1 + t2);
            double rate = successCount * 100.00 / allCount;

            InvocationTopVO invocationTopVO = new InvocationTopVO();
            invocationTopVO.setServiceName(entry.getKey());
            invocationTopVO.setServiceType(tmpList.get(0).getServiceType());
            invocationTopVO.setPublisher(tmpList.get(0).getPublisher());
            invocationTopVO.setCount(allCount);
            invocationTopVO.setRate(rate);
            list.add(invocationTopVO);
        });
        return list.stream().sorted((t1, t2) -> t1.getCount() > t2.getCount() ? -1 : 1).limit(10).collect(Collectors.toList());
    }

    /**
     * 资源使用top5统计
     * @param queryTag
     * @param tenantId
     * @return
     */
    @Override
    public ResourceUseTopVO resourceUseTop5(String queryTag, Long tenantId) {
        ResourceUseTopVO resourceUseTopVO = ResourceUseTopVO.builder().build();
        resourceUseTopVO.setType(queryTag);
        JSONObject jsonObject = remoteTenantService.list(tenantId, "self");
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "获取租户资源接口异常, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONArray dataObject = jsonObject.getJSONArray(JsonResult.TAGDATA);
        List<SysTenantResourceConfigVO> resourceConfigVOS = dataObject.toJavaList(SysTenantResourceConfigVO.class);
        if(CollUtil.isNotEmpty(resourceConfigVOS)){
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().orElseThrow(()-> new BusinessException("未获取到租户资源配置"));
            String sparkCpu = resourceConfigVO.getSparkCpu();
            String executeCpu = resourceConfigVO.getExecuteCpu();
            String diskSize = resourceConfigVO.getDiskSize();
            if(StringUtil.isNotBlank(sparkCpu) && StringUtil.isNotBlank(executeCpu)){
                String s1 = sparkCpu.split("-")[0];
                String s2 = sparkCpu.split("-")[1];
                String s3 = executeCpu.split("-")[0];
                String s4 = executeCpu.split("-")[1];
                if("cpu".equals(queryTag)) {
                    resourceUseTopVO.setMaxNum((Integer.parseInt(StringUtil.isNotBlank(s1)?s1:"0") >= Integer.parseInt(StringUtil.isNotBlank(s3)?s3:"0")? Integer.parseInt(StringUtil.isNotBlank(s1)?s1:"0"):Integer.parseInt(StringUtil.isNotBlank(s3)?s3:"0")) + "核");
                    resourceUseTopVO.setUnit("核");
                }
                if("memory".equals(queryTag)) {
                    resourceUseTopVO.setMaxNum((Integer.parseInt(StringUtil.isNotBlank(s2)?s2:"0") >= Integer.parseInt(StringUtil.isNotBlank(s4)?s4:"0")?Integer.parseInt(StringUtil.isNotBlank(s2)?s2:"0"):Integer.parseInt(StringUtil.isNotBlank(s4)?s4:"0")) + "G");
                    resourceUseTopVO.setUnit("G");
                }
            }
            if ("disk".equals(queryTag)) {
                resourceUseTopVO.setMaxNum(StringUtil.isNotBlank(diskSize)? diskSize + "G" : "0G");
                resourceUseTopVO.setUnit("G");
            }
        }
        List<ModelAppResourceVo> appResources = Lists.newArrayList();
        //查询工程信息并统计总资源数
        List<ResourceUseRespVO> listResourceUse = portalDao.listProjectInfo(tenantId);
        if (CollUtil.isNotEmpty(listResourceUse)) {
            List<ModelAppResourceDTO> dtos = listResourceUse.stream().map(item -> {
                // 应用共享资源，flowInstance = 0;
                Long instance;
                if (item.getAppId() > 0) {
                    instance = 0L;
                } else {
                    instance = item.getObjectId();
                }
                return ModelAppResourceDTO.builder().tenantId(tenantId).appId(item.getVersionId()).projectId(item.getProjectId()).flowInstanceId(instance).build();
            }).collect(Collectors.toList());
            appResources = modelAppResourceService.getAppResources(dtos);
            if (CollUtil.isNotEmpty(appResources)) {
                switch (queryTag) {
                    case "cpu":
                        double coreSum = appResources.stream().mapToDouble(item -> StringUtil.isNotBlank(item.getCores()) ? Long.parseLong(item.getCores()) : 0).sum();
                        resourceUseTopVO.setTotal(coreSum);
                        resourceUseTopVO.setUnit("核");
                        break;
                    case "memory":
                        double memorySum = appResources.stream().mapToDouble(item -> !ObjectUtil.isNull(item.getMemoryMB()) ? item.getMemoryMB() : 0).sum();
                        BigDecimal num1 = new BigDecimal(memorySum/1024);
                        double dd1 = num1.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                        resourceUseTopVO.setTotal(dd1);
                        resourceUseTopVO.setUnit("G");
                        break;
                    case "disk":
                        //遍历各appId 获取磁盘占用，并相加
                        List<Long> appIds = listResourceUse.stream().filter(item -> item.getAppId().longValue() > 0).map(ResourceUseRespVO::getAppId).collect(Collectors.toList());
                        long diskSum = modelAppResourceService.getAppDiskConsumeds(tenantId, appIds);
                        BigDecimal num2 = new BigDecimal((double)diskSum/1024/1024/1024);
                        double dd2 = num2.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                        resourceUseTopVO.setTotal(dd2);
                        resourceUseTopVO.setUnit("G");
                        break;
                    default:
                        throw new BusinessException("参数不合法");
                }
            }
        }
        //处理柱状图所需数据
        List<ResourceUseChild> list = new ArrayList<>();
        Map<Long, List<ModelAppResourceVo>> groupData = appResources.stream().collect(Collectors.groupingBy(item -> {
            String appName = item.getAppName();
            String array[] = StringUtil.split(appName, "_");
            return Long.parseLong(array[1]);
        }));

        for (Map.Entry<Long, List<ModelAppResourceVo>> entry : groupData.entrySet()) {
            ResourceUseChild chartVO = ResourceUseChild.builder().build();
            Map<String,Object> keyValue = new HashMap<>();

            List<ModelAppResourceVo> resources = entry.getValue();
            long projectId = entry.getKey();
            String projectName = getProjectName(listResourceUse, projectId);
            chartVO.setProjectName(projectName);
            chartVO.setProjectId(projectId);

            // 推理
            List<ModelAppResourceVo> resources1 = resources.stream().filter(t -> {
                String appName = t.getAppName();
                String array[] = StringUtil.split(appName, "_");
                return Long.parseLong(array[3]) > 0;
            }).collect(Collectors.toList());
            // 训练
            List<ModelAppResourceVo> resources2 = resources.stream().filter(t -> {
                String appName = t.getAppName();
                String array[] = StringUtil.split(appName, "_");
                return Long.parseLong(array[3]) <= 0;
            }).collect(Collectors.toList());

            Object num1 = null;
            Object num2 = null;
            switch (queryTag) {
                case "cpu":
                    num1 = resources1.stream().mapToLong(i -> Long.parseLong(i.getCores())).sum();
                    num2 = resources2.stream().mapToLong(i -> Long.parseLong(i.getCores())).sum();
                    break;
                case "memory":
                    double value1 =  resources1.stream().mapToLong(i -> i.getMemoryMB()).sum()/1024.0f;
                    num1 = new BigDecimal(value1).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
                    double value2 = resources2.stream().mapToLong(i -> i.getMemoryMB()).sum()/1024.0f;
                    num2 =  new BigDecimal(value2).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
                     break;
                case "disk":
                    Long diskConsumeds = modelAppResourceService.getAppDiskConsumeds(tenantId, Lists.newArrayList(-1l));
                    double diskNum = diskConsumeds != null ? diskConsumeds.doubleValue()/1024/1024/1024 : 0;
                    num1 = new BigDecimal(diskNum).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();

                    List<Long> appIds = resources2.stream().map(ModelAppResourceVo::getAppId).distinct().collect(Collectors.toList());
                    Long diskConsumeds1 = modelAppResourceService.getAppDiskConsumeds(tenantId, appIds);
                    double diskNum1 = diskConsumeds1 != null ? diskConsumeds1.doubleValue()/1024/1024/1024 : 0;
                    num2 = new BigDecimal(diskNum1).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
                    break;
                default:
                    new BusinessException("参数不合法");
            }

            if (Objects.nonNull(num1)) {
                keyValue.put("应用服务", num1);
            }
            if (Objects.nonNull(num2)) {
                keyValue.put("建模服务", num2);
            }

            Set<String> keySet = keyValue.keySet();
            if (keySet.isEmpty()) {
                keyValue.put("应用服务",0);
                keyValue.put("建模服务",0);
            } else if(!keySet.contains("应用服务")) {
                keyValue.put("应用服务",0);
            } else if(!keySet.contains("建模服务")) {
                keyValue.put("建模服务",0);
            }
            chartVO.setKeyValue(keyValue);
            list.add(chartVO);
        }
        if (!CollectionUtil.isEmpty(list)) {
            //排序取前5个
            list = list.stream().sorted((o,o1) -> {
                Map<String, Object> keyValue1 = o.getKeyValue();
                Map<String, Object> keyValue2 = o1.getKeyValue();
                Double sum1 = keyValue1.values().stream().mapToDouble(i -> Double.valueOf(i+"")).sum();
                Double sum2 = keyValue2.values().stream().mapToDouble(i -> Double.valueOf(i+"")).sum();
                return sum2.compareTo(sum1);
            }).limit(5).collect(Collectors.toList());
        }
        resourceUseTopVO.setList(list);
        return resourceUseTopVO;
    }

    private String getProjectName(List<ResourceUseRespVO> listResourceUse, long projectId) {
        for (ResourceUseRespVO item : listResourceUse) {
            if (item.getProjectId() == projectId) {
                return item.getProjectName();
            }
        }
        return String.valueOf(projectId);
    }

    @Override
    public List<DataAccessVO> dataAccess(Long tenantId) {
        List<DataAccessVO> list = new ArrayList<>();
        List<DataAccessChildVO> childList = portalDao.dataAccess(tenantId);
        childList = childList.stream().filter(item -> item.getType().equalsIgnoreCase("jdbc") || item.getType().equalsIgnoreCase("api") || item.getType().equalsIgnoreCase("stream")).collect(Collectors.toList());
        Map<String, List<DataAccessChildVO>> listMap = childList.stream().collect(Collectors.groupingBy(item -> item.getType()));
        for (Map.Entry<String, List<DataAccessChildVO>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            //查询总数
            List<DataAccessChildVO> value = entry.getValue();
            DataAccessVO dataAccessVO = DataAccessVO.builder()
                    .dataType(key)
                    .dataTypeName(key.equalsIgnoreCase("jdbc")? "数据库接入":(key.equalsIgnoreCase("api")? "API接入" : "数据流接入"))
                    .dataTotal(value != null ? portalDao.countByType(key.toUpperCase(), tenantId) : 0)
                    .list(value)
                    .build();
            list.add(dataAccessVO);
        }
        return list;
    }

    /**
     * 统计
     * @param tenantId
     * @return
     */
    @Override
    public DataStoreVO dataStore(Long tenantId) {
        DataStoreVO dataStoreVO = new DataStoreVO();
        DataStoreVO.FileInfo fileInfo = new DataStoreVO().new FileInfo();
        fileInfo.setCount(350L);
        fileInfo.setSize("12.5GB");
        fileInfo.setUnit("个");
        dataStoreVO.setFileInfo(fileInfo);

        DataStoreVO.DataSource dataSource = new DataStoreVO().new DataSource();
        long datasetCount = portalDao.countDataSet(tenantId);
        dataSource.setDsCount(datasetCount);
        dataSource.setDsUnit("个");
        dataSource.setTbCount(88L);
        dataSource.setTbUnit("个");
        dataStoreVO.setDataSource(dataSource);
        return dataStoreVO;
    }

    @Override
    public ModelComponentVO modelingComponent(Long tenantId) {
        ModelComponentVO modelComponentVO = new ModelComponentVO();
        List<ModelComponentChildVO> list = portalDao.modelingComponent(tenantId);
        modelComponentVO.setList(list);
        long sum = list.stream().collect(Collectors.summarizingLong(ModelComponentChildVO::getCount)).getSum();
        modelComponentVO.setTotal(sum);
        return modelComponentVO;
    }

}
