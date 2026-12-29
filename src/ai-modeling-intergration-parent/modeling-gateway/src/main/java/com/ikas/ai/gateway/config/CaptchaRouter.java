package com.ikas.ai.gateway.config;

import com.ikas.ai.gateway.handler.ValidateCodeHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * 生成验证码路由
 */
@Configuration
public class CaptchaRouter {

    @Bean
    public RouterFunction<ServerResponse> routerFunction(ValidateCodeHandler captchaHandler) {
        return RouterFunctions
                .route(RequestPredicates.GET("/captcha")
                        .and(RequestPredicates.accept(MediaType.TEXT_PLAIN)),
                        captchaHandler::handle);
    }

}
