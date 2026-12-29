package com.ikas.ai.auth.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysTenantDao;
import com.ikas.ai.auth.dao.SysTenantResourceDao;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.SysTenantResource;
import com.ikas.ai.auth.model.dto.SysTenantAppConfig;
import com.ikas.ai.auth.model.dto.SysTenantResourceConfig;
import com.ikas.ai.auth.model.dto.SysTenantResourceDTO;
import com.ikas.ai.auth.service.SysTenantResourceService;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.ObjectUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 租户资源表(SysTenantResource)表服务实现类
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
@Service
public class SysTenantResourceServiceImpl extends ServiceImpl<SysTenantResourceDao, SysTenantResource> implements SysTenantResourceService {

    @Resource
    private SysTenantResourceDao sysTenantResourceDao;
    @Resource
    private SysTenantDao sysTenantDao;


    /**
     * 校验租户资源参数配置
     * @param sysTenantResourceDTO
     */
    @Override
    public void validateParams(SysTenantResourceDTO sysTenantResourceDTO) {
        List<SysTenantResourceDTO.Config> list = sysTenantResourceDTO.getList();
        SysTenantResourceDTO.Config config = sysTenantResourceDTO.getConfig();
        JSONObject configJson = config.getConfigJson();

        SysTenantResourceConfig resourceConfig = JSON.toJavaObject(configJson, SysTenantResourceConfig.class);
        List<SysTenantAppConfig> appConfigList = list.stream().map(item -> {
            String configType = item.getConfigType();
            JSONObject jsonObject = item.getConfigJson();
            SysTenantAppConfig appConfig = jsonObject.toJavaObject(SysTenantAppConfig.class);
            appConfig.setConfigType(configType);
            return appConfig;
        }).collect(Collectors.toList());
        validateResourceParams(resourceConfig, appConfigList);
    }

    /**
     * 资源分配
     * @param sysTenantResourceDTO
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void resourceSetting(SysTenantResourceDTO sysTenantResourceDTO) {
        SysTenantResourceDTO.Config config = sysTenantResourceDTO.getConfig();
        List<SysTenantResourceDTO.Config> list = sysTenantResourceDTO.getList();
        String username = LoginHelper.getUsername();
        if(!ObjectUtil.isNull(config) && config.getConfigJson() != null){
            LambdaQueryWrapper<SysTenantResource> oneQuery = new LambdaQueryWrapper();
            oneQuery.eq(SysTenantResource::getTenantId,sysTenantResourceDTO.getTenantId());
            oneQuery.eq(SysTenantResource::getConfigType,config.getConfigType());
            SysTenantResource sysTenantResource = sysTenantResourceDao.selectOne(oneQuery);
            if(!ObjectUtil.isNull(sysTenantResource)){
                sysTenantResourceDao.deleteById(sysTenantResource.getId());
            }
            SysTenantResource tenantResource = SysTenantResource.builder().tenantId(sysTenantResourceDTO.getTenantId())
                    .configType(config.getConfigType())
                    .configJson(JSON.toJSONString(config.getConfigJson()))
                    .createBy(username)
                    .createTime(new Date())
                    .build();
            sysTenantResourceDao.insert(tenantResource);
        }
        //批量保存应用的参数
        if(!CollectionUtil.isEmpty(list)){
            LambdaQueryWrapper<SysTenantResource> queryWrapper = new LambdaQueryWrapper();
            queryWrapper.eq(SysTenantResource::getTenantId,sysTenantResourceDTO.getTenantId());
            queryWrapper.eq(SysTenantResource::getConfigType,list.get(0).getConfigType());
            List<SysTenantResource> sysTenantResource = sysTenantResourceDao.selectList(queryWrapper);
            if(!CollectionUtil.isEmpty(sysTenantResource)){
                sysTenantResourceDao.deleteBatchIds(sysTenantResource.stream().map(SysTenantResource::getId).collect(Collectors.toList()));
            }
            List<SysTenantResource> resources = list.stream().map(item -> {
                JSONObject jsonObject =  item.getConfigJson();
                SysTenantResource resource = SysTenantResource.builder().tenantId(sysTenantResourceDTO.getTenantId())
                        .configType(item.getConfigType())
                        .configJson(jsonObject.toJSONString())
                        .type(jsonObject.getString("type"))
                        .createBy(username)
                        .createTime(new Date())
                        .build();
                return resource;
            }).collect(Collectors.toList());
            saveBatch(resources);
        }
    }

    //校验参数
    @SuppressWarnings("all")
    private void validateResourceParams(SysTenantResourceConfig config, List<SysTenantAppConfig> list){
        String executeCpu = config.getExecuteCpu();
        String sparkCpu = config.getSparkCpu();
        Integer diskSize = config.getDiskSize();
        int executeCores = Integer.parseInt(executeCpu.split("-")[0]);
        int sparkCores = Integer.parseInt(sparkCpu.split("-")[0]);
        int executeMem = Integer.parseInt(executeCpu.split("-")[1]);
        int sparkMem = Integer.parseInt(sparkCpu.split("-")[1]);
        list.forEach(item->{
            String type = item.getType();
            String itemExecuteCpu = item.getExecuteCpu();
            String itemSparkCpu = item.getSparkCpu();
            Integer itemDiskSize = item.getDiskSize();

            int itemExCores = Integer.parseInt(itemExecuteCpu.split("-")[0]);
            int itemExMem = Integer.parseInt(itemExecuteCpu.split("-")[1]);
            int itemSpCores = Integer.parseInt(itemSparkCpu.split("-")[0]);
            int itemSpMem = Integer.parseInt(itemSparkCpu.split("-")[1]);
            if(itemSpCores > sparkCores){
                throw new BusinessException((type.equals("appDefault")? "应用默认Spark集群Driver核数" : "应用最大Spark集群Driver核数") + "不能大于租户配置资源");
            }
            if(itemExCores > executeCores){
                throw new BusinessException((type.equals("appDefault")? "应用默认Spark集群Executor核数" : "应用最大Spark集群Executor核数") + "不能大于租户配置资源");
            }
            if(itemSpMem > sparkMem){
                throw new BusinessException((type.equals("appDefault")? "应用默认Spark集群Driver内存" : "应用最大Spark集群Driver内存") + "不能大于租户配置资源");
            }
            if(itemExMem > executeMem){
                throw new BusinessException((type.equals("appDefault")? "应用默认Spark集群Executor内存" : "应用最大Spark集群Executor内存") + "不能大于租户配置资源");
            }
            if(itemDiskSize > diskSize){
                throw new BusinessException((type.equals("appDefault")? "应用默认磁盘资源" : "应用最大磁盘资源") + "不能大于租户配置资源");
            }
        });
    }


    @Override
    public List<SysTenantResourceConfigVO> listConfig(Long tenantId, String configType) {
        LambdaQueryWrapper<SysTenantResource> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(tenantId != null, SysTenantResource::getTenantId, tenantId);
        queryWrapper.eq(StringUtil.isNotBlank(configType),SysTenantResource::getConfigType, configType );
        List<SysTenantResource> list = list(queryWrapper);
        List<String> strList = list.stream().map(item -> item.getTenantId() + "_" + item.getConfigJson()).collect(Collectors.toList());
        List<SysTenantResourceConfigVO> configVOList = strList.stream().map(item -> {
            String tenant_id = item.split("_")[0];
            String json_config = item.split("_")[1];
            SysTenantResourceConfigVO resourceConfigVO = JSON.parseObject(json_config, SysTenantResourceConfigVO.class);
            resourceConfigVO.setTenantId(Long.valueOf(tenant_id));
            return resourceConfigVO;
        }).collect(Collectors.toList());
        return configVOList;
    }

    private final static String CONFIG_SLEF = "{\"diskSize\":\"100\",\"sparkCpu\":\"8-16\",\"qps\":\"500\",\"executeCpu\":\"64-128\"}";
    private final static String CONFIG_APP_DEFAULT = "{\"actuator\":\"2\",\"diskSize\":\"1\",\"sparkCpu\":\"2-4\",\"qps\":\"50\",\"executeCpu\":\"2-4\",\"type\":\"appDefault\"}";
    private final static String CONFIG_APP_MAX = "{\"actuator\":\"8\",\"diskSize\":\"5\",\"sparkCpu\":\"8-32\",\"qps\":\"100\",\"executeCpu\":\"4-16\",\"type\":\"appMax\"}";

    /**
     * 写入默认资源配置信息
     * @param tenantId
     */
    @Override
    public void addTenantResource(Long tenantId) {
        SysTenant sysTenant = sysTenantDao.selectById(tenantId);
        Assert.notNull(sysTenant,"当前租户不存在");
        SysTenantResourceDTO sysTenantResourceDTO = new SysTenantResourceDTO();
        sysTenantResourceDTO.setTenantId(tenantId);
        SysTenantResourceDTO.Config config = new SysTenantResourceDTO().new Config();
        config.setConfigType("self");
        JSONObject selfJsonObejct = JSONObject.parseObject(CONFIG_SLEF);
        config.setConfigJson(selfJsonObejct);
        sysTenantResourceDTO.setConfig(config);
        List<SysTenantResourceDTO.Config> list = new ArrayList<>();
        SysTenantResourceDTO.Config config1 = new SysTenantResourceDTO().new Config();
        config1.setConfigType("app");
        JSONObject appJsonObejct = JSONObject.parseObject(CONFIG_APP_DEFAULT);
        config1.setConfigJson(appJsonObejct);
        list.add(config1);
        SysTenantResourceDTO.Config config2 = new SysTenantResourceDTO().new Config();
        config2.setConfigType("app");
        JSONObject appJsonObejctMax = JSONObject.parseObject(CONFIG_APP_MAX);
        config2.setConfigJson(appJsonObejctMax);
        list.add(config2);
        sysTenantResourceDTO.setList(list);
        resourceSetting(sysTenantResourceDTO);
    }


    /**
     * 更新租户配置信息
     * @param sysTenantResourceDTO
     */
    @Override
    public void updateTenantResource(SysTenantResourceDTO sysTenantResourceDTO) {
        SysTenantResourceDTO.Config config = sysTenantResourceDTO.getConfig();
        if(config != null){
            Long tenantId = sysTenantResourceDTO.getTenantId();
            sysTenantResourceDTO.setTenantId(tenantId);
            resourceSetting(sysTenantResourceDTO);
        }
    }

}

