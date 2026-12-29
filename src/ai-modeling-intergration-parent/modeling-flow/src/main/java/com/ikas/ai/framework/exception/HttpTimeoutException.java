package com.ikas.ai.framework.exception;

/**
 * @Description: http调用超时异常
 * @Author: qi.yilai
 * @Date: 2022/7/14 14:54
 * @Version: 1.0.0
 **/
public class HttpTimeoutException extends Exception {

    public HttpTimeoutException(String message) {
        super(message);
    }
}
