package com.ikas.ai.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.exception.SameTokenInvalidException;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.config.properties.IgnoreWhiteProperties;
import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.List;

/**
 * Sa-Token 权限认证 配置类
 * 内部服务调用验证
 */
@Slf4j
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Resource
    private IgnoreWhiteProperties ignoreWhiteProperties;

    private static final String[] excludes = new String[]{"/favicon.ico", "/static/**"};

    /**
     * 注册 Sa-Token 全局过滤器
     *
     * @return
     */
    @Bean
    public SaServletFilter getSaServletFilter() {
        List<String> whites = ignoreWhiteProperties.getWhites();
        return new SaServletFilter()
                .addInclude("/**")
                .setExcludeList(whites)
                .addExclude(excludes)
                .setAuth(obj -> {
                    // 校验 Same-Token 身份凭证
                    // 以下两句代码可简化为：SaSameUtil.checkCurrentRequestToken();
                    SaRequest saRequest = SaHolder.getRequest();
                    String token = saRequest.getHeader(SaSameUtil.SAME_TOKEN);
                    if(StringUtil.isNotBlank(token)){
                        SaSameUtil.checkToken(token);
                    } else {
                        //此处为了拦截校验绕过网关的请求，只有登录的请求才可以访问
                        try {
                            SaSession tokenSession = StpUtil.getTokenSession();
                            Assert.notNull(tokenSession, "认证失败，无法访问系统资源");
                        } catch (Exception e){
                            log.error(e.getMessage());
                            throw new BusinessException("认证失败，无法访问系统资源");
                        }
                    }
                })
                .setError(e -> {
                    if (e instanceof SameTokenInvalidException) {
                        return SaResult.error("认证失败，无法访问系统资源");
                    }
                    return SaResult.error(e.getMessage());
                })
                .setBeforeAuth(r -> {
                    SaHolder.getResponse()
                            // 服务器名称
                            .setServer("sa-server")
                            // 是否可以在iframe显示视图： DENY=不可以 | SAMEORIGIN=同域下可以 | ALLOW-FROM uri=指定域名下可以
                            .setHeader("Referrer-Policy","no-referrer'")
                            .setHeader("X-Frame-Options", "SAMEORIGIN")
                            // 是否启用浏览器默认XSS防护： 0=禁用 | 1=启用 | 1; mode=block 启用, 并在检查到XSS攻击时，停止渲染页面
                            .setHeader("X-XSS-Protection", "1; mode=block")
                            // 禁用浏览器内容嗅探
                            .setHeader("X-Content-Type-Options", "nosniff")
                            // 删除用户必须打开文件的选项
                            .setHeader("X-Download-Options","noopen")
                            .setHeader("X-Permitted-Cross-Domain-Policies","master-only")
                    ;
                });
    }

    /**
     * 注册 Sa-Token 拦截器，打开注解式鉴权功能
     *
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，打开注解式鉴权功能
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }

}
