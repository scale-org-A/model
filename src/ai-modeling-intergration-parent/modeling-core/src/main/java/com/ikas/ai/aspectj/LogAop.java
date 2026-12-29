package com.ikas.ai.aspectj;

import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.servlet.ServletUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.anno.Log;
import com.ikas.ai.base.BaseLogDao;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.model.OperationLog;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.task.TaskHelper;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class LogAop {

    @Resource
    private BaseLogDao baseLogDao;
    @Resource
    private TaskHelper taskHelper;
    @Resource
    private ApplicationContext applicationContext;

    private final ExpressionParser parser = new SpelExpressionParser();

    @Pointcut("@annotation(com.ikas.ai.anno.Log)")
    public void logPointCut() {
    }

    @Before("logPointCut() && @annotation(operationLog)")
    public void doBefore(JoinPoint joinPoint, Log operationLog) {
        handleLog(joinPoint, null, operationLog);
    }

    @AfterThrowing(value = "logPointCut() && @annotation(operationLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e, Log operationLog) {
        handleLog(joinPoint, e, operationLog);
    }

    private void handleLog(final JoinPoint joinPoint, final Exception e, Log logAnno) {
        try {
            // 1. 处理动态描述
            String actionDescription = buildActionDescription(joinPoint, logAnno);

            // 2. 构建基础日志信息
            OperationLog operationLog = buildBaseLogInfo(joinPoint, e, logAnno);
            operationLog.setContent(actionDescription);

            // 3. 处理请求参数
            processRequestParams(joinPoint, logAnno, operationLog);

            // 4. 异步保存
            saveLogAsync(operationLog);
        } catch (Exception ex) {
            log.error("操作日志记录失败", ex);
        }
    }

    private String buildActionDescription(JoinPoint joinPoint, Log logAnno) throws Exception {
        String rawDesc = logAnno.desc();
        String[] paramExpressions = logAnno.paramExpression();

        // 情况1：无参数表达式 -> 直接返回原始描述
        if (paramExpressions.length == 0) {
            return processEnableStatus(rawDesc, joinPoint, logAnno);
        }

        // 情况2：处理参数替换（即使desc中没有占位符，也强制拼接字段值）
        Object[] dynamicValues = resolveMultiValues(joinPoint, logAnno);
        String contentWithParams;

        if (dynamicValues.length == 1 && dynamicValues[0] instanceof String) {
            // 如果desc中没有占位符，直接拼接字段值
            contentWithParams = rawDesc.contains("{0}")
                    ? rawDesc.replace("{0}", (String) dynamicValues[0])
                    : rawDesc + "【" + dynamicValues[0] + "】";
        } else {
            contentWithParams = MessageFormat.format(rawDesc, dynamicValues);
        }

        // 统一处理启用/禁用状态
        return processEnableStatus(contentWithParams, joinPoint, logAnno);
    }

    private String processEnableStatus(String content, JoinPoint joinPoint, Log logAnno) {
        if (!logAnno.enableOperation()) {
            return content;
        }

        try {
            Integer enabled = getEnabledStatus(joinPoint);
            if (enabled != null) {
                return content.replace("操作", enabled == 1 ? "启用" : "禁用");
            }
        } catch (Exception e) {
            log.error("处理启用状态失败", e);
        }

        return content;
    }

    private Integer getEnabledStatus(JoinPoint joinPoint) {
        try {
            Object dto = joinPoint.getArgs()[0]; // 获取第一个参数
            Class<?> dtoClass = dto.getClass();

            // 尝试获取enabled字段（兼容不同DTO结构）
            try {
                Field enabledField = dtoClass.getDeclaredField("enabled");
                enabledField.setAccessible(true);
                return (Integer) enabledField.get(dto);
            } catch (NoSuchFieldException e) {
                // 如果字段不存在，尝试通过get方法
                Method getEnabled = dtoClass.getMethod("getEnabled");
                return (Integer) getEnabled.invoke(dto);
            }
        } catch (Exception e) {
            log.warn("获取enabled状态失败", e);
            return null; // 默认返回null，由调用方处理
        }
    }

    /**
     * 构建基础日志信息
     */
    private OperationLog buildBaseLogInfo(JoinPoint joinPoint, Exception e, Log logAnno) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes()).getRequest();
        SysUser currentUser = null;
        try {
            currentUser = LoginHelper.getLoginUser();
        } catch (NullPointerException ex) {
            log.error("获取用户失败");
        }
        UserAgent userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));

        OperationLog log = new OperationLog();
        log.setId(IdUtil.getSnowflakeNextId());
        log.setTenantId(currentUser != null ? currentUser.getTenantId() : null);
        log.setStatus(e != null ? OperationLog.OPERATION_LOG_FAIL : OperationLog.OPERATION_LOG_SUCCESS);
        log.setFunction(logAnno.function());
        log.setBrowser(userAgent.getBrowser().getName());
        log.setOs(userAgent.getOperatingSystem().getName());
        log.setOperationIp(ServletUtil.getClientIP(request));
        log.setRequestUri(request.getRequestURI());
        log.setRequestAction(request.getMethod());

        if (currentUser != null) {
            log.setOperationName(currentUser.getRealName());
            log.setOperationUsername(currentUser.getUserName());
            log.setCreateBy(currentUser.getUserName());
        } else {
            log.setOperationName(TokenConstants.ADMIN);
            log.setOperationUsername(TokenConstants.ADMIN);
            log.setCreateBy(TokenConstants.ADMIN);
        }

        log.setCreateTime(new Date());
        if (e != null) {
            log.setMsg(StringUtils.substring(e.getMessage(), 0, 1000));
        }

        // 方法信息
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        log.setMethod(className + "." + methodName + "()");
        log.setTitle(logAnno.title());
        log.setLogType(StringUtils.lowerCase(logAnno.logType().name()));

        return log;
    }

    /**
     * 处理请求参数
     */
    private void processRequestParams(JoinPoint joinPoint, Log logAnno, OperationLog operationLog) {
        if (!logAnno.requestParam()) return;

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes()).getRequest();

        try {
            Map<String, String[]> paramMap = request.getParameterMap();
            if (!paramMap.isEmpty()) {
                operationLog.setParams(JSON.toJSONString(paramMap));
            } else {
                Object[] args = joinPoint.getArgs();
                String jsonString = args.length > 1 ?
                        JSON.toJSONString(args[0]) :
                        JSON.toJSONString(args);
                operationLog.setParams(jsonString);
            }
        } catch (Exception e) {
            log.warn("请求参数记录失败", e);
        }
    }

    /**
     * 异步保存日志
     */
    private void saveLogAsync(OperationLog operationLog) {
        taskHelper.doTask(() -> baseLogDao.saveLog(operationLog));
    }

    // ============== 动态值解析核心方法 ==============
    private Object[] resolveMultiValues(JoinPoint joinPoint, Log logAnno) throws Exception {
        String[] paramExps = logAnno.paramExpression();
        Class<?>[] serviceClasses = logAnno.serviceClass();
        String[] methods = logAnno.method();
        String[] fields = logAnno.field();

        Object[] results = new Object[paramExps.length];
        for (int i = 0; i < paramExps.length; i++) {
            Object param = evaluateSpEl(paramExps[i], joinPoint);
            // 兼容性修复：当 serviceClass 未配置（或为 Void.class）时，直接使用参数值
            if (serviceClasses == null || serviceClasses.length <= i || serviceClasses[i] == Void.class) {
                results[i] = param;
            } else {
                // 只有明确配置了 serviceClass 时才调用服务方法
                String method = (methods != null && methods.length > i) ? methods[i] : "";
                String field = (fields != null && fields.length > i) ? fields[i] : "";
                results[i] = callServiceMethod(serviceClasses[i], method, field, param);
            }
        }
        return results;
    }

    private String resolveSingleValue(Log logAnno, Object param) throws Exception {
        // 1. 获取第一个有效配置（兼容单参数场景）
        Class<?> serviceClass = logAnno.serviceClass().length > 0 ?
                logAnno.serviceClass()[0] : Void.class;
        String method = logAnno.method().length > 0 ?
                logAnno.method()[0] : "";
        String field = logAnno.field().length > 0 ?
                logAnno.field()[0] : "";
        String paramExpression = logAnno.paramExpression().length > 0 ?
                logAnno.paramExpression()[0] : "";

        // 2. 需要服务调用的场景
        if (serviceClass != Void.class && StringUtils.isNotBlank(method)) {
            return callServiceMethod(
                    serviceClass,
                    method,
                    StringUtils.isNotBlank(field) ? field : null,
                    param
            );
        }

        // 3. 直接使用参数值的场景
        return param != null ? param.toString() : "";
    }

    private String callServiceMethod(Class<?> serviceClass, String methodName,
                                     String fieldName, Object param) throws Exception {
        Object service = applicationContext.getBean(serviceClass);
        Method method = findBestMatchMethod(serviceClass, methodName, param);
        Object result = method.invoke(service, param);

        // 处理字段提取
        if (StringUtils.isNotBlank(fieldName)) {
            if (result instanceof Collection) {
                return ((Collection<?>) result).stream()
                        .map(item -> extractFieldValue(item, fieldName))
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(","));
            }
            return extractFieldValue(result, fieldName);
        }
        return result != null ? result.toString() : null;
    }

    private Method findBestMatchMethod(Class<?> serviceClass, String methodName, Object param)
            throws NoSuchMethodException {

        if (param instanceof Collection) {
            return serviceClass.getMethod(methodName, Collection.class);
        }

        try {
            // 1. 优先尝试直接获取方法（包括父类方法）
            return serviceClass.getDeclaredMethod(methodName, param != null ? param.getClass() : Serializable.class);
        } catch (NoSuchMethodException e) {
            // 2. 处理 IService 接口的方法（MyBatis-Plus 的默认方法）
            if (IService.class.isAssignableFrom(serviceClass)) {
                try {
                    // 由于 MyBatis-Plus 的 getById 方法使用的是 Serializable 类型，尝试用 Serializable 来获取方法
                    return IService.class.getMethod(methodName, Serializable.class);
                } catch (NoSuchMethodException ex) {
                    throw new NoSuchMethodException(
                            String.format("在 %s 及其父接口中未找到 %s(Serializable) 方法",
                                    serviceClass.getName(), methodName)
                    );
                }
            }
            throw e;
        }
    }

    private String extractFieldValue(Object target, String fieldPath) {
        if (target == null || StringUtils.isEmpty(fieldPath)) {
            return null;
        }

        try {
            Object current = target;
            for (String field : fieldPath.split("\\.")) {
                Field f = current.getClass().getDeclaredField(field);
                f.setAccessible(true);
                current = f.get(current);
                if (current == null) break;
            }
            return current != null ? current.toString() : null;
        } catch (Exception e) {
            log.warn("字段提取失败: {}.{}", target.getClass().getSimpleName(), fieldPath, e);
            return null;
        }
    }

    private Object evaluateSpEl(String expression, JoinPoint joinPoint) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        Object[] args = joinPoint.getArgs();
        String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();

        for (int i = 0; i < args.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }
        return parser.parseExpression(expression).getValue(context);
    }
}