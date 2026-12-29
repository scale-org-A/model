package com.ikas.ai.server.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Aspect
@Component
@Order(1)
@Slf4j
public class OperateLogInterceptor {


    /**
     * 定义切点Pointcut 第一个*号：表示返回类型， *号表示所有的类型 第二个*号：表示类名，*号表示所有的类
     * 第三个*号：表示方法名，*号表示所有的方法 后面括弧里面表示方法的参数，两个句点表示任何参数
     */
    @Pointcut("execution(*  com.ikas.ai.server.module.*.controller.*.*(..))")
    public void executionService() {
    }

    /**
     * 方法调用之前调用
     */
    @Around(value = "executionService()")
    public Object doAroundMethod(ProceedingJoinPoint pjd) throws Throwable {
        long startTime = System.currentTimeMillis();
        // 获取请求参数
        Object[] arguments = pjd.getArgs();
        StringBuffer paramSb = new StringBuffer();
        ObjectMapper obj = new ObjectMapper().disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        paramSb.append(pjd.getTarget().getClass().getName()).append(".");
        paramSb.append(pjd.getSignature().getName()).append("(), ");
        String method = paramSb.toString();
        paramSb.append("请求参数:");
        paramSb.append("body=[");
        int index = 0;
        for (Object param : arguments) {
            if (!(param instanceof HttpServletRequest)
                    && !(param instanceof javax.servlet.http.HttpServletResponse)
                    && !(param instanceof org.springframework.validation.support.BindingAwareModelMap)
                    && !(param instanceof MultipartFile)
                    && !(param instanceof MethodArgumentNotValidException)
                    && !(param instanceof org.springframework.validation.BeanPropertyBindingResult)) {
                try {
                    index++;
                    paramSb.append(String.format("param%d:%s", index, obj.writeValueAsString((param)))).append(",");
                } catch (Exception e1) {
                    if (e1.getMessage().length() > 1001) {
                        log.error("OperateLogInterceptor.doAroundMethod序列化异常:{}", e1.getMessage().substring(0, 1000));
                    } else {
                        log.error("OperateLogInterceptor.doAroundMethod序列化异常", e1);
                    }
                }
            }
        }
        if (index > 0) {
            paramSb.deleteCharAt(paramSb.length() - 1);
        }
        paramSb.append("]");
        log.info(paramSb.toString());
        // 执行方法，获取返回参数
        Object result = pjd.proceed(arguments);
        // 结束时间
        long endTime = System.currentTimeMillis();
        float excTime = (float) (endTime - startTime) / 1000;
        try {
            log.info("{} 响应参数:{}, 执行时间:{}s", method, obj.writeValueAsString(result), excTime);
        } catch (Exception e1) {
            log.error("OperateLogInterceptor.doAroundMethod序列化异常", e1);
        }
        return result;

    }
}
