package com.ikas.ai.resourcecenter.config;

import com.ikas.ai.resourcecenter.module.mete.websocket.TrendWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new TrendWebSocketHandler(), "/ws/mete/trend").setAllowedOrigins("*");
    }

}