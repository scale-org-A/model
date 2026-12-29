package com.ikas.ai.aspectj;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.NotWebContextException;
import cn.dev33.satoken.stp.StpUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.config.properties.IgnoreTablesProperties;
import com.ikas.ai.config.properties.IgnoreWhiteProperties;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 租户切面,根据登录用户的租户ID，自动填充到请求中
 * @author dbh
 */
@Slf4j
//@Aspect
//@Component
public class TenantIdAspect {


    @Resource
    private IgnoreWhiteProperties ignoreWhiteProperties;
    @Resource
    private IgnoreTablesProperties ignoreTablesProperties;

    /**
     * 定义切点Pointcut
     */
    @Pointcut("execution(public * com.ikas.ai.*.service..*.*(..)) || execution(public * com.ikas.ai.*.module.*.service..*.*(..))")
    public void pointCut() {
    }

    /**
     * 切面执行方法
     *
     * @param point 切面
     * @return 执行结果
     * @throws Throwable 异常
     */
    @Around("pointCut()")
    public Object doAround(ProceedingJoinPoint point) throws Throwable {
        List<String> whites = ignoreWhiteProperties.getWhites();
        //白名单内的请求不做切面拦截
        try {
            for (int i = 0; i < whites.size(); i++) {
                String url = whites.get(i);
                String requestUrl = SaHolder.getRequest().getRequestPath();
                String newURL = "/" + Arrays.stream(StringUtils.tokenizeToStringArray(url, "/")).skip(1L).collect(Collectors.joining("/"));
                if(newURL.startsWith(requestUrl)){
                    return point.proceed();
                }
            }
            Long tenantId = (Long) StpUtil.getTokenSession().get(GlobalConstants.LOGIN_USER_TENANT_ID);
            //追加到mybatisplus SQL中

        } catch (Exception ex){
            if(ex instanceof NotWebContextException){
                return point.proceed();
            }
        }
        return point.proceed();
    }
}