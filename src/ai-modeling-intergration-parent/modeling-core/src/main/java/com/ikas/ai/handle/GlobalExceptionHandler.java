package com.ikas.ai.handle;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SameTokenInvalidException;
import com.fasterxml.jackson.core.exc.InputCoercionException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.ikas.ai.enums.JsonResultType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 能拦截抛异常、参数类型异常等情况，404无法拦截
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final Pattern DUPLICATE_ENTRY_PATTERN = Pattern.compile("^Duplicate entry '([^']+)' for key '([^']+)'$");

    /**
     * 处理自定义异常信息
     *
     * @param e 异常
     * @return jsonResult
     */
    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException e) {
        logger.error("系统异常", e);
        // 获取所有异常
        String message = "系统异常，请稍后再试";
        JsonResult jsonResult = JsonResult.error(JsonResultType.ERROR);
        String error = e.getMessage();
        if (StringUtils.isBlank(error)) {
            jsonResult.setMessage(message);
        } else {
            message = error;
        }
        jsonResult.setMessage(message);
        return jsonResult.toJSON();
    }

    /**
     * 捕捉404异常
     *
     * @return
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public String handleNoHandlerFoundException(NoHandlerFoundException e) {
        return JsonResult.error(JsonResultType.NOTFOUND, "访问路径出错," + e.getMessage()).toJSON();
    }

    /**
     * 方法参数验证异常处理
     *
     * @param e 方法参数异常
     * @return jsonResult
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handlerMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        JsonResult jsonResult = JsonResult.error(JsonResultType.BADREQUEST);
        List<String> errors = e.getBindingResult().getFieldErrors().stream().map(fieldError -> {
            String messageKey = fieldError.getDefaultMessage();
            return messageKey;
        }).collect(Collectors.toList());
        jsonResult.setMessage(StringUtils.join(errors, ","));
        return jsonResult.toJSON();
    }

    /**
     * 重复记录异常捕获
     *
     * @param e
     * @return
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public String handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("数据库中已存在该记录," + e.getMessage(), e);
        JsonResult jsonResult = JsonResult.error("数据已存在，请勿重复提交");
        return jsonResult.toJSON();
    }

    /**
     * 处理所有参数校验时抛出的异常
     *
     * @param e 校验异常
     * @return jsonResult
     */
    @ExceptionHandler(value = ValidationException.class)
    public String handleBindException(ValidationException e) {
        String msg = "";
        // 获取所有异常
        List<String> errors = new LinkedList<>();
        JsonResult jsonResult = JsonResult.error(JsonResultType.BADREQUEST);
        if (e instanceof ConstraintViolationException) {
            ConstraintViolationException exs = (ConstraintViolationException) e;
            Set<ConstraintViolation<?>> violations = exs.getConstraintViolations();
            for (ConstraintViolation<?> item : violations) {
                String message = item.getMessage();
                errors.add(message);
            }
            msg = StringUtils.join(errors, ",");
        } else {
            msg = e.getMessage();
        }
        log.error(msg);
        jsonResult.setMessage(msg);
        return jsonResult.toJSON();
    }

    /**
     * 处理绑定异常
     *
     * @param e 绑定异常
     * @return jsonResult
     */
    @ExceptionHandler(value = BindException.class)
    public String handleBindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        // 获取所有异常
        List<String> errors = new LinkedList<>();
        JsonResult jsonResult = JsonResult.error(JsonResultType.BADREQUEST);
        List<ObjectError> allErrors = bindingResult.getAllErrors();
        if (CollectionUtils.isEmpty(allErrors)) {
            jsonResult.setMessage("参数异常");
        } else {
            for (ObjectError error : allErrors) {
                StringBuilder msg = new StringBuilder();
                if (error instanceof FieldError) {
                    msg.append(((FieldError) error).getField()).append(": ");
                }
                String messageKey = error.getDefaultMessage() == null ? "" : error.getDefaultMessage();
                msg.append(messageKey);
                errors.add(msg.toString());
            }
        }
        jsonResult.setMessage(StringUtils.join(errors, ","));
        return jsonResult.toJSON();
    }


    /**
     * IllegalArgumentException异常捕获
     *
     * @param e
     * @return
     */
    @ExceptionHandler(value = {IllegalArgumentException.class})
    public String handleIllegalArgumentException(IllegalArgumentException e) {
        logger.error("参数不合法，请检查", e);
        // 获取所有异常
        String message = "参数不合法，请检查";
        JsonResult jsonResult = JsonResult.error(JsonResultType.INVALIDPARAM);
        String error = e.getMessage();
        if (StringUtils.isBlank(error)) {
            jsonResult.setMessage(message);
        } else {
            message = message + "：" + error;
        }
        jsonResult.setMessage(message);
        return jsonResult.toJSON();
    }

    /**
     * 系统异常处理
     *
     * @param e
     * @return
     */
    @ExceptionHandler(value = {Exception.class})
    public String handleException(Exception e) {
        logger.error("系统异常", e);
        // 获取所有异常
        String message = "系统异常";
        JsonResult jsonResult = JsonResult.error(JsonResultType.ERROR);
        String error = e.getMessage();
        if (StringUtils.isBlank(error)) {
            jsonResult.setMessage(message);
        } else {
            if (error.indexOf(":") != -1) {
                message = error.substring(error.indexOf(":") + 1);
            } else {
                message = error;
            }
        }
        jsonResult.setMessage(message);
        return jsonResult.toJSON();
    }

    /**
     * 权限码异常
     */
    @ExceptionHandler(NotPermissionException.class)
    public String handleNotPermissionException(NotPermissionException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限码校验失败'{}'", requestURI, e.getMessage());
        return JsonResult.fail(JsonResultType.FORBIDDEN, "访问失败，请联系管理员授权");
    }

    /**
     * 角色权限异常
     */
    @ExceptionHandler(NotRoleException.class)
    public String handleNotRoleException(NotRoleException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',角色权限校验失败'{}'", requestURI, e.getMessage());
        return JsonResult.fail(JsonResultType.FORBIDDEN, "访问失败，请联系管理员授权");
    }

    /**
     * 认证失败
     */
    @ExceptionHandler(NotLoginException.class)
    public String handleNotLoginException(NotLoginException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',认证失败'{}',无法访问系统资源", requestURI, e.getMessage());
        return JsonResult.fail(JsonResultType.UNAUTHORIZED, "认证失败，无法访问系统资源");
    }

    /**
     * 无效认证
     */
    @ExceptionHandler(SameTokenInvalidException.class)
    public String handleSameTokenInvalidException(SameTokenInvalidException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',内网认证失败'{}',无法访问系统资源", requestURI, e.getMessage());
        return JsonResult.fail(JsonResultType.UNAUTHORIZED, "认证失败，无法访问系统资源");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public String handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        if (cause != null) {
            if (cause instanceof JsonMappingException) {
                return handleJsonMappingException((JsonMappingException) cause);
            }
            log.error("请求参数错误", cause);
        } else {
            logger.error(ex.getMessage(), ex);
        }
        return JsonResult.fail(JsonResultType.INVALIDPARAM, "请求参数错误");
    }

    @ExceptionHandler(JsonMappingException.class)
    public String handleJsonMappingException(JsonMappingException ex) {
        Throwable cause = ex.getCause();
        if (cause != null) {
            log.error("请求参数错误", cause);
            if (cause instanceof InputCoercionException) {
                return JsonResult.fail(JsonResultType.INVALIDPARAM, "请求参数值超出允许的范围: " + ex.getMessage());
            }
        } else {
            logger.error(ex.getMessage(), ex);
        }
        return JsonResult.fail(JsonResultType.INVALIDPARAM, "请求参数错误");
    }

    /*@ExceptionHandler(DataAccessException.class)
    public String handleDataAccessException(DataAccessException ex) {
        Throwable cause = ex.getCause();
        if (cause instanceof SQLIntegrityConstraintViolationException) {
            SQLException sqlException = (SQLException) cause;
            logger.error(sqlException.getMessage());
            Matcher matcher = DUPLICATE_ENTRY_PATTERN.matcher(sqlException.getMessage());
            if (matcher.matches()) {
                return JsonResult.fail(JsonResultType.INVALIDPARAM, String.format("传入了重复数据：%s", matcher.group(1)));
            }
            return JsonResult.fail(JsonResultType.INVALIDPARAM, "传入了重复的属性");
        } else {
            logger.error(ex.getMessage(), ex);
        }
        return JsonResult.fail(JsonResultType.INVALIDPARAM, "数据访问异常");
    }*/

}
