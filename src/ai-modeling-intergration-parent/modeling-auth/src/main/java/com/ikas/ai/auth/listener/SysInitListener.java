package com.ikas.ai.auth.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.auth.condition.SpringCloudCondition;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.service.SysGatewayRouteService;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.utils.AppContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Conditional;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@Conditional(SpringCloudCondition.class)
public class SysInitListener implements ApplicationListener<ApplicationReadyEvent> {

    @Value("${sa-token.token-name}")
    private String tokenPrefix;
    @Resource
    private SysTenantService sysTenantService;
    @Resource
    private SysGatewayRouteService sysGatewayRouteService;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent applicationReadyEvent) {
        log.info("=================检测租户过期时间是否存在start===================");
        LambdaQueryWrapper<SysTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysTenant::getStatus, GlobalConstants.STATUS_1);
        List<SysTenant> tenants = sysTenantService.list(queryWrapper);
        if(!CollectionUtil.isEmpty(tenants)){
            tenants.forEach(tenant ->{
                Long tenantId = tenant.getId();
                Date expireTime = tenant.getExpireTime();
                String key = tokenPrefix + ":tenant:" + tenantId;
                if(!RedisUtil.haskey(key)){
                    //设置过期缓存，用于网关请求验证
                    long seconds = (expireTime.getTime() - System.currentTimeMillis())/1000;
                    if(seconds > 0) {
                        RedisUtil.set(key, expireTime, seconds);
                    }
                }
            });
        }
        log.info("=================检测租户过期时间是否存在 end ===================");
        log.info("===================初始化路由配置==================");
        String context = "AnnotationConfigServletWebServerApplicationContext";
        if (AppContextUtil.getContext().getDisplayName().indexOf(context) > -1) {
            sysGatewayRouteService.addRoute2Redis(CacheConstants.GATEWAY_ROUTES);
        }
        log.info("=================初始化路由配置完成=================");
    }
}
