package com.ikas.ai.interceptor;

import cn.hutool.core.util.IdUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 日志追踪链拦截器，基于MDC
 */
@Slf4j
@Order(1)
public class LogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o) throws Exception {
        String tenantId = httpServletRequest.getHeader(GlobalConstants.LOGIN_USER_TENANT_ID);
        MDC.put(GlobalConstants.LOGIN_USER_TENANT_ID, tenantId);
        MDC.put(JsonResult.TRACE_ID, TraceContext.traceId());
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) throws Exception {
        preHandle(httpServletRequest,httpServletResponse, o);
    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) throws Exception {
        MDC.remove(GlobalConstants.LOGIN_USER_TENANT_ID);
        MDC.remove(JsonResult.TRACE_ID);
    }
}

