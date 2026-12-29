package com.ikas.ai.gateway.handler;

import com.ikas.ai.gateway.util.ServletUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关统一异常处理
 * @author dbh
 */
@Slf4j
@Order(-1)
@Configuration
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        int code = HttpStatus.INTERNAL_SERVER_ERROR.value();
        ServerHttpResponse response = exchange.getResponse();
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }
        String msg = "内部服务器错误";
        if (ex instanceof NotFoundException) {
            msg = "服务未找到或服务未上线";
        } else if(ex instanceof IllegalArgumentException){
            if(ex.getMessage().indexOf("[1003]")!=-1){
                msg = "用户登录信息过期，请重新登录";
                code = 1003;
            }
        } else if (ex instanceof ResponseStatusException) {
            ResponseStatusException responseStatusException = (ResponseStatusException) ex;
            msg = responseStatusException.getMessage();
        }
        log.error("[网关异常处理]请求路径:{},异常信息:{}", exchange.getRequest().getPath(), ex.getMessage(), ex);
        return ServletUtils.webFluxResponseWriter(response, msg, code);
    }

}