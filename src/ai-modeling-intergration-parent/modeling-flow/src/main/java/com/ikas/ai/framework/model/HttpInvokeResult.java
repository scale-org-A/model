package com.ikas.ai.framework.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

/**
 * @Description: http接口返回
 * @Author: qi.yilai
 * @Date: 2022/8/17 18:41
 * @Version: 1.0.0
 **/
@Data
@AllArgsConstructor
@Builder
public class HttpInvokeResult<T> {
    public static final HttpInvokeResult<Void> DEFAULT_INVOKE_ERROR = new HttpInvokeResult<>(HttpStatus.BAD_REQUEST.value(), null, "调用接口异常");
    public static final HttpInvokeResult<Boolean> DEFAULT_NODE_EXECUTE_ERROR = new HttpInvokeResult<>(HttpStatus.BAD_REQUEST.value(), false, "调用检测算法异常");
    public static final HttpInvokeResult<Boolean> DEFAULT_STOP_NODE_ERROR = new HttpInvokeResult<>(HttpStatus.BAD_REQUEST.value(), false, "调用停止算法异常");
    public static final String UN_KNOW = "未检测到节点正在执行，未知原因";

    private Integer code;

    private T data;

    private String message;
}
