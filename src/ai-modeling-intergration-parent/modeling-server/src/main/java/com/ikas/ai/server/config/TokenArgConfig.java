package com.ikas.ai.server.config;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.temp.SaTempUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.ikas.ai.anno.FromToken;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Nonnull;
import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * Token参数配置解析器
 *
 * @author ly
 */
@Configuration
@Slf4j
public class TokenArgConfig implements WebMvcConfigurer, HandlerMethodArgumentResolver {

    private static final String[] OPEN_API_PATHS = {"/model/app/webapi/call"};

    @Resource
    @Lazy
    private RemoteUserService remoteUserService;

    private static final Cache<String, SysUser> INFO_CACHE = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.of(30, ChronoUnit.SECONDS))
            .build();

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(this);
    }

    /**
     * Whether the given {@linkplain MethodParameter method parameter} is
     * supported by this resolver.
     *
     * @param parameter the method parameter to check
     * @return {@code true} if this resolver supports the supplied parameter;
     * {@code false} otherwise
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterAnnotation(FromToken.class) != null;
    }

    /**
     * Resolves a method parameter into an argument value from a given request.
     * A {@link ModelAndViewContainer} provides access to the model for the
     * request. A {@link WebDataBinderFactory} provides a way to create
     * a {@link WebDataBinder} instance when needed for data binding and
     * type conversion purposes.
     *
     * @param parameter     the method parameter to resolve. This parameter must
     *                      have previously been passed to {@link #supportsParameter} which must
     *                      have returned {@code true}.
     * @param mavContainer  the ModelAndViewContainer for the current request
     * @param webRequest    the current request
     * @param binderFactory a factory for creating {@link WebDataBinder} instances
     * @return the resolved argument value, or {@code null} if not resolvable
     */
    @Override
    public Object resolveArgument(@Nonnull MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  @Nonnull NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        FromToken fromToken = parameter.getParameterAnnotation(FromToken.class);
        if (fromToken == null) {
            return null;
        }

        Long userId = null;
        String userName = null;
        Long tenantId = null;
        String token = null;
        SysUser sysUser = null;

        String contextPath = ((ServletWebRequest) webRequest).getRequest().getRequestURI();
        if (openApi(contextPath)) {
            Object value = null;
            switch (fromToken.source()) {
                case URL:
                    value = webRequest.getParameter("token");
                    break;
                case HEAD:
                    value = webRequest.getHeader("token");
                    break;
                case COOKIE:
                    Cookie[] cookies = ((ServletWebRequest) webRequest).getRequest().getCookies();
                    if (Objects.isNull(cookies) || cookies.length == 0) {
                        break;
                    }
                    Optional optional = Arrays.stream(cookies).filter(cookie -> cookie.getName().equals("token")).findFirst();
                    if (optional.isPresent()) {
                        value = ((Cookie) optional.get()).getValue();
                    }
                    break;
                default:
                    throw new BusinessException("不支持的来源");
            }
            if (Objects.nonNull(value)) {
                token = value.toString();
                log.info("临时认证token:{}", token);
                // TOKEN解析userName
                String tokenVal = SaTempUtil.parseToken(token, String.class);
                if (StringUtils.isEmpty(tokenVal)) {
                    throw new BusinessException("请输入合法的token");
                }
                String[] tokenArr = tokenVal.split(",");
                userId = "null".equals(tokenArr[0]) ? null : Long.parseLong(tokenArr[0]);
                userName = tokenArr[1];
                tenantId = Long.parseLong(tokenArr[2]);
            }
        } else {
            switch (fromToken.source()) {
                case URL:
                    token = webRequest.getParameter(StpUtil.getTokenName());
                    break;
                case HEAD:
                    token = webRequest.getHeader(StpUtil.getTokenName());
                    break;
                case COOKIE:
                    Cookie[] cookies = ((ServletWebRequest) webRequest).getRequest().getCookies();
                    if (Objects.isNull(cookies) || cookies.length == 0) {
                        break;
                    }
                    Optional optional = Arrays.stream(cookies).filter(cookie -> cookie.getName().equals(StpUtil.getTokenName())).findFirst();
                    if (optional.isPresent()) {
                        token = ((Cookie) optional.get()).getValue();
                    }
                    break;
                default:
                    throw new BusinessException("不支持的来源");
            }
            if (StringUtils.isNotEmpty(token)) {
                SaSession saSession = StpUtil.getTokenSession();
                sysUser = (SysUser) saSession.get(GlobalConstants.LOGIN_USER_KEY);
                userId = sysUser.getId();
                userName = sysUser.getUserName();
                tenantId = sysUser.getTenantId();
            }
        }

        log.info("Method Param Get Token Info --- token is {}, userName is {}", token, userName);

        // 用户信息
        switch (fromToken.user()) {
            case TOKEN:
                return token;
            case IP:
                return Optional.ofNullable(webRequest.getNativeRequest(HttpServletRequest.class))
                        .map(r -> CharSequenceUtil.emptyToDefault(r.getHeader("X-Real-IP"), r.getRemoteHost()))
                        .orElse("-");
            case NAME:
                return userName;
            case INFO:
                return Objects.nonNull(sysUser) ? sysUser : getUser(userName, tenantId);
            case ID:
                return userId;
            case TENANT_ID:
                return tenantId;
            default:
                return null;
        }
    }

    private boolean openApi(String contextPath) {
        for (String path : OPEN_API_PATHS) {
            if (contextPath.contains(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 将当且请求的用户信息缓存后返回
     *
     * @param userName 用户名
     * @return com.ikas.pe.server.module.system.model.User
     * @author ly
     */
    private SysUser getUser(String userName, long tenantId) {
        try {
            return INFO_CACHE.get(userName, () -> {
                JSONObject jsonObject = remoteUserService.getUserInfo(userName, tenantId);
                if (jsonObject.getInteger("code") == HttpStatus.OK.value()) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    data.remove("menuList");
                    data.remove("paramsMap");
                    data.remove("permissionList");
                    data.remove("dataRules");
                    return data.toJavaObject(SysUser.class);
                }
                return null;
            });
        } catch (ExecutionException e) {
            log.error("获取用户{}失败", userName, e);
            return null;
        }
    }
}
