package com.ikas.ai.common.satoken.aop;

import cn.hutool.core.util.StrUtil;
import com.ikas.ai.common.satoken.aop.anno.AuthFun;
import com.ikas.ai.common.satoken.aop.anno.PreAuth;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 基于 Spring Aop 的注解鉴权
 * @author dbh
 */
@Aspect
@Component
public class PreAuthorizePlusAop {

    private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();


    /**
     * 构建
     */
    public PreAuthorizePlusAop() {
    }

    /**
     * 定义AOP签名 (切入所有使用鉴权注解的方法)
     */
    public static final String POINTCUT_SIGN = "@annotation(com.ikas.ai.common.satoken.aop.anno.PreAuth) || @within(com.ikas.ai.common.satoken.aop.anno.PreAuth)";

    /**
     * 声明AOP签名
     */
    @Pointcut(POINTCUT_SIGN)
    public void pointcut() {
    }

    /**
     * 环绕切入
     * 
     * @param joinPoint 切面对象
     * @return 底层方法执行后的返回值
     * @throws Throwable 底层方法抛出的异常
     */
    @Around("pointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        if (handleAuth(joinPoint)) {
            return joinPoint.proceed();
        }
        throw new RuntimeException("无权操作");
    }

    //权限处理
    private boolean handleAuth(ProceedingJoinPoint point) {
        MethodSignature ms = point.getSignature() instanceof MethodSignature? (MethodSignature) point.getSignature():null;
        Method method = ms.getMethod();
        // 读取权限注解，优先方法上，没有则读取类
        PreAuth preAuth = method.getAnnotation(PreAuth.class);
        // 判断表达式
        String condition = preAuth.value();
        if (StrUtil.isNotBlank(condition)) {
            Expression expression = EXPRESSION_PARSER.parseExpression(condition);
            // 方法参数值
            Object[] args = point.getArgs();
            StandardEvaluationContext context = getEvaluationContext(method, args);
            //获取解析计算的结果
            return expression.getValue(context, Boolean.class);
        }
        return false;
    }
    /**
     * 获取方法上的参数
     *
     * @param method 方法
     * @param args   变量
     * @return {SimpleEvaluationContext}
     */
    private StandardEvaluationContext getEvaluationContext(Method method, Object[] args) {
        // 创建一个AnnotationConfigApplicationContext对象
        AnnotationConfigApplicationContext applicationContext = new AnnotationConfigApplicationContext();
        // 初始化Sp el表达式上下文，并设置 AuthFun
        StandardEvaluationContext context = new StandardEvaluationContext(new AuthFun());
        // 设置表达式支持spring bean
        context.setBeanResolver(new BeanFactoryResolver(applicationContext.getBeanFactory()));
        for (int i = 0; i < args.length; i++) {
            // 读取方法参数
            Parameter[] parameterAnnotations = method.getParameters();
            Parameter parameter = parameterAnnotations[i];
            // 设置方法 参数名和值 为spel变量
            context.setVariable(parameter.getName(), args[i]);
        }
        return context;
    }

}
