package com.ikas.ai.server.module.model.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.Objects;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.model.HttpInvokeArrayResult;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import com.ikas.ai.server.module.filesystem.service.ModelFileService;
import com.ikas.ai.server.module.model.dao.ModelAppDao;
import com.ikas.ai.server.module.model.dao.ModelAppUsageDao;
import com.ikas.ai.server.module.model.http.AppResourceInvoker;
import com.ikas.ai.server.module.model.http.ProjectResourceInvoker;
import com.ikas.ai.server.module.model.http.TenantResourceInvoker;
import com.ikas.ai.server.module.model.http.TotalResourceInvoker;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.model.model.vo.ModelProjectResourceVo;
import com.ikas.ai.server.module.model.model.vo.ModelTenantResourceVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 针对表【t_model_app(模型应用)】的资源Service实现
 */
@Service
@Slf4j
public class ModelAppResourceService extends ServiceImpl<ModelAppDao, ModelApp>
        implements IService<ModelApp> {


    @Resource
    private ModelFileService modelFileService;

    @Resource
    private HdfsService hdfsService;

    @Resource
    private ModelAppUsageDao modelAppUsageDao;

    @Value(value = "${flow.algorithm.node.remoteHost}")
    private String remoteHost;

    private static final int MINUTE = 1;


    /**
     * 获取汇总资源信息-集群
     * @return
     */
    public JSONObject totalResource() {
        TotalResourceInvoker totalResourceInvoker = new TotalResourceInvoker(remoteHost);
        HttpInvokeArrayResult<JSONObject> httpInvokeResult = totalResourceInvoker.invoke();
        if (httpInvokeResult.getCode() != org.apache.http.HttpStatus.SC_OK) {
            throw new BusinessException("获取数据异常");
        }
        JSONObject merge = new JSONObject();
        List<JSONObject> datas = httpInvokeResult.getData();

        long memoryMB = 0L;
        long memoryGB = 0L;
        long cores = 0L;

        for (JSONObject data : datas) {
            JSONObject total = data.getJSONObject("total");
            if (Objects.nonNull(total)) {
                memoryMB += total.getLong("memoryMB");
                memoryGB += total.getLong("memoryGB");
                cores += total.getLong("cores");
            }
        }
        merge.put("memoryMB", memoryMB);
        merge.put("memoryGB", memoryGB);
        merge.put("cores", cores);
        return merge;
    }

    /**
     * 获取租户的实时汇总资源---已使用的
     * @return
     */
    public ModelTenantResourceVo getRealTimeTenantResource(Long tenantId) {
        Assert.notNull(tenantId, "租户ID必填");
        TenantResourceInvoker tenantResourceInvoker = new TenantResourceInvoker(remoteHost);
        HttpInvokeArrayResult<ModelTenantResourceVo> httpInvokeResult = tenantResourceInvoker.invoke(tenantId);
        if(httpInvokeResult.getCode() != org.apache.http.HttpStatus.SC_OK){
            throw new BusinessException("获取数据异常");
        }
        ModelTenantResourceVo allResourceVo = new ModelTenantResourceVo(tenantId);

        List<ModelTenantResourceVo> modelTenantResourceVos = httpInvokeResult.getData();
        if (Objects.nonNull(modelTenantResourceVos) && !modelTenantResourceVos.isEmpty()) {
            long cores = 0l;
            long memoryMb = 0l;
            ModelTenantResourceVo.ResourceItemVo local = new ModelTenantResourceVo.ResourceItemVo();
            ModelTenantResourceVo.ResourceItemVo cluster = new ModelTenantResourceVo.ResourceItemVo();

            for (ModelTenantResourceVo vo : modelTenantResourceVos) {
                cores += vo.getCores();
                memoryMb += vo.getMemoryMB();
                if (Objects.nonNull(vo.getLocal())) {
                    local.setCores(local.getCores() + vo.getLocal().getCores());
                    local.setMemoryMB(local.getMemoryMB() + vo.getLocal().getMemoryMB());
                }
                if (Objects.nonNull(vo.getCluster())) {
                    cluster.setCores(cluster.getCores() + vo.getCluster().getCores());
                    cluster.setMemoryMB(cluster.getMemoryMB() + vo.getCluster().getMemoryMB());
                }
            }
            allResourceVo.setCores(cores);
            allResourceVo.setMemoryMB(memoryMb);
            allResourceVo.setLocal(local);
            allResourceVo.setCluster(cluster);
        }
        return allResourceVo;
    }

    /**
     * 获取租户的汇总资源---已使用的
     * @return
     */
    public JSONObject totalResourceByTenant(Long tenantId){
        JSONObject jsonObject = new JSONObject(true);
        ModelTenantResourceVo modelTenantResourceVo = getRealTimeTenantResource(tenantId);
        if(Objects.nonNull(modelTenantResourceVo)){
            jsonObject.put("cores", modelTenantResourceVo.getCores());
            jsonObject.put("memoryMB", modelTenantResourceVo.getMemoryMB());
        }
        return jsonObject;
    }

    /**
     * 获取租户下某个项目project的汇总资源
     * @return
     */
    public JSONObject getRealTimeResourceByProject(Long tenantId, Long projectId){
        JSONObject jsonObject = new JSONObject(true);
        jsonObject.put("cores", 0);
        jsonObject.put("memoryMB", 0);

        Assert.notNull(tenantId, "租户ID必填");
        Assert.notNull(projectId, "租户项目ID必填");
        ProjectResourceInvoker projectResourceInvoker = new ProjectResourceInvoker(remoteHost);
        HttpInvokeArrayResult<ModelProjectResourceVo> httpInvokeResult = projectResourceInvoker.invoke(tenantId, projectId);
        if (httpInvokeResult.getCode() != HttpStatus.SC_OK) {
            throw new BusinessException("获取数据异常");
        }
        List<ModelProjectResourceVo> modelProjectResourceVo = httpInvokeResult.getData();
        if(Objects.nonNull(modelProjectResourceVo)){
            modelProjectResourceVo.stream().forEach(vo -> {
                jsonObject.put("cores", jsonObject.getLong("cores") + vo.getCores());
                jsonObject.put("memoryMB", jsonObject.getLong("memoryMB") + vo.getMemoryMB());
            });
        }
        return jsonObject;
    }

    /**
     * 获取app资源
     * @param appNames apps
     * @return list
     */
    public List<ModelAppResourceVo> getAppResourceByNames(List<String> appNames) {
        try {
            AppResourceInvoker appResourceInvoker = new AppResourceInvoker(remoteHost);
            HttpInvokeArrayResult<ModelAppResourceVo> httpInvokeResult = appResourceInvoker.invoke(appNames);
            if (httpInvokeResult.getCode() == org.apache.http.HttpStatus.SC_OK) {
                List<ModelAppResourceVo> data = httpInvokeResult.getData();
                return data;
            }
        } catch (Exception tx) {
            throw new BusinessException("请求spark接口异常, " + tx.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * 获取app资源
     * @param dtos dto
     * @return list
     */
    public List<ModelAppResourceVo> getAppResources(List<ModelAppResourceDTO> dtos) {
        List<String> appNames = new ArrayList<>();
        if (CollUtil.isEmpty(dtos)) {
            return new ArrayList<>();
        }
        for (ModelAppResourceDTO dto : dtos) {
            appNames.add(dto.getAppNames());
            log.info("appNames={}", dto.getAppNames());
        }
       return getAppResourceByNames(appNames);
    }

    /**
     * 获取app资源
     * @param dto
     * @return ModelAppResourceVo
     */
    public ModelAppResourceVo getAppResource(ModelAppResourceDTO dto) {
        if (dto == null) {
            return null;
        }
        List<String> list = new ArrayList();
        String appName = dto.getAppNames();
        list.add(appName);
        List<ModelAppResourceVo> result = getAppResourceByNames(list);
        return result.stream().findFirst().orElse(null);
    }


    /**
     * 获取应用使用的磁盘大小
     * @param appId 发布之后用应用的id， 没发布用流程id
     * @return byte
     */
    public long getaAppDiskConsumed(Long appId) {
        final SysUser loginUser = LoginHelper.getLoginUser();
        // 这里只计算了模型存储空间大小
        String modelPath = modelFileService.getModelPath(loginUser.getTenantId()) + File.separator + appId;
        return hdfsService.getSpaceConsumed(modelPath);
    }


    /**
     * 获取租户使用的磁盘大小
     * @return byte
     */
    public long getTenantDiskConsumed(Long tenantId) {
        // 这里只计算了模型存储空间大小
        String modelPath = modelFileService.getModelPath(tenantId);
        return hdfsService.getSpaceConsumed(modelPath);
    }

    public long getAppDiskConsumed(Long tenantId, Long appId) {
        // 这里只计算了模型存储空间大小
        String modelPath = modelFileService.getModelPath(tenantId) + "/" + appId;
        return hdfsService.getSpaceConsumed(modelPath);
    }

    public long getAppDiskConsumeds(Long tenantId, List<Long> appIds) {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Long> results = new ArrayList<>();
        long sum = 0;

        CountDownLatch latch = new CountDownLatch(appIds.size());
        Object lock = new Object();

        for (int i = 0; i < appIds.size(); i++) {
            Long appId = appIds.get(i);
            executor.execute(() -> {
                try {
                    long result = getAppDiskConsumed(tenantId, appId);
                    synchronized (lock) {
                        results.add(result);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        try {
            latch.await();
            executor.shutdown();
        } catch (InterruptedException e) {
            log.error("getAppDiskConsumeds error", e);
        }
        synchronized (lock) {
            sum = results.stream().mapToLong(t -> t).sum();
        }
        return sum;
    }


    /**
     * 获取单个应用的QPS
     * @param appId appId
     * @return Double
     */
    public Double getQpsByAppId(Long appId) {
        return modelAppUsageDao.getQpsByAppId(appId, MINUTE);
    }

    /**
     * 获取多个应用的QPS
     *
     * @param appIds appIds
     * @return Map<Long, Double>
     */
    public Map<Long, Double> getQpsByAppIds(List<Long> appIds) {
        List<Map<String, Object>> result = modelAppUsageDao.getQpsByAppIds(appIds, MINUTE);
        Map<Long, Double> resultMap = new HashMap<>();
        result.stream().forEach(map -> {
            Long appId = (Long)(map.get("appId"));
            Double qps = Double.parseDouble(map.get("qps").toString());
            resultMap.put(appId, qps);
        });
        return resultMap;
    }

    /**
     * 获取单个租户的QPS
     *
     * @return Double
     */
    public Double getQpsTenantId(Long tenantId) {
        return modelAppUsageDao.getQpsTenantId(tenantId, MINUTE);
    }

    /**
     * 获取租户的QPS
     *
     * @param tenantIds tenantIds
     * @return Map<Long, Double>
     */
    public Map<Long, Double> getQpsByTenantIds(List<Long> tenantIds) {
        List<Map<String, Object>> result = modelAppUsageDao.getQpsByTenantIds(tenantIds, MINUTE);
        Map<Long, Double> resultMap = new HashMap<>();
        result.stream().forEach(map -> {
            Long tenantId = (Long)(map.get("tenantId"));
            Double qps = Double.parseDouble(map.get("qps").toString());
            resultMap.put(tenantId, qps);
        });
        return resultMap;
    }
}