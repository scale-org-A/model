package com.ikas.ai.gateway.filter;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.core.lang.Assert;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.gateway.config.properties.IgnoreWhiteProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;


/**
 * [Sa-Token 权限认证] 拦截器
 *
 * @author dbh
 */
@Slf4j
@Configuration
public class AuthFilter {

    @Value("${sa-token.token-name}")
    private String tokenPrefix;

    /**
     * 注册 Sa-Token 全局过滤器
     */
    @Bean
    public SaReactorFilter getSaReactorFilter(IgnoreWhiteProperties ignoreWhite) {
        return new SaReactorFilter()
                // 拦截地址
                .addInclude("/**")
                .addExclude("/favicon.ico", "/ws/**", "/wss/**")
                // 鉴权方法：每次访问进入
                .setAuth(obj -> {
                    // 登录校验 -- 拦截所有路由
                    SaRouter.match("/**")
                            .notMatch(ignoreWhite.getWhites())
                            .check(r -> {
                                //校验tenantId是否合法
                                String headerId = SaHolder.getRequest().getHeader(GlobalConstants.LOGIN_USER_TENANT_ID);
                                Assert.notNull(headerId,"Header需携带租户ID");
                                // 检查是否登录 是否有token
                                StpUtil.checkLogin();
                                //校验租户id是否合法
                                String tenantId = StpUtil.getTokenSession().getString(GlobalConstants.LOGIN_USER_TENANT_ID);
                                Assert.isTrue(headerId.equals(tenantId), "租户ID不合法");
                                //检查租户是否过期
                                if(!TokenConstants.USER_TENANT_ID_VALUE.toString().equals(tenantId)){
                                    Assert.isTrue(RedisUtil.haskey(tokenPrefix + ":tenant:" + tenantId), "租户已过期");
                                }

                                // 有效率影响 用于临时测试
                                /*if (ignoreWhite.getDebugEnabled()) {
                                    log.info("剩余有效时间: {}", StpUtil.getTokenTimeout());
                                    log.info("临时有效时间: {}", StpUtil.getTokenActivityTimeout());
                                }*/
                            });
                }).setError(e -> SaResult.error("认证失败，无法访问系统资源，" + e.getMessage()).setCode(HttpStatus.UNAUTHORIZED.value()));
    }
}
