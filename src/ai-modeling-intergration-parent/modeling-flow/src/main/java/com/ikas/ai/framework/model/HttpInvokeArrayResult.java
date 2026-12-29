package com.ikas.ai.framework.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.util.List;


/**
 * @Description: http接口返回
 * @Author: qi.yilai
 * @Date: 2022/8/17 18:41
 * @Version: 1.0.0
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HttpInvokeArrayResult<T> {
    public static final HttpInvokeArrayResult<Void> DEFAULT_INVOKE_ERROR = new HttpInvokeArrayResult<>(HttpStatus.BAD_REQUEST.value(), null, "调用接口异常");
    public static final String UN_KNOW = "未检测到节点正在执行，未知原因";

    private Integer code;

    private List<T> data;

    private String message;
}
