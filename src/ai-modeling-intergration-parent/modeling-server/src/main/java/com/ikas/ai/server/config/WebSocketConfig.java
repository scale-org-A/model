package com.ikas.ai.server.config;

import com.ikas.ai.server.module.flow.service.PublishModelProcService;
import com.ikas.ai.server.module.model.listener.DynamicKafkaConsumer;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.model.websocket.ApplicationResultMonitoringWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/11/29
 * @Description: TODO
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    @Autowired
    private ModelAppService modelAppService;
    @Autowired
    private DynamicKafkaConsumer dynamicKafkaConsumer;
    @Autowired
    private PublishModelProcService publishModelProcService;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(applicationResultMonitoringWebSocketHandler(), "/ws/result/monitor")
                .setAllowedOrigins("*")
                .addInterceptors(new HandshakeInterceptor() {
                    @Override
                    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
                        // 解析查询参数并放入attributes
                        if (request instanceof ServletServerHttpRequest) {
                            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;

                            // 获取查询参数
                            Map<String, String[]> parameterMap = servletRequest.getServletRequest().getParameterMap();
                            String[] appIdParam = parameterMap.get("appId");

                            if (appIdParam != null && appIdParam.length > 0) {
                                attributes.put("appId", Long.parseLong(appIdParam[0]));
                            }
                        }
                        return true;
                    }

                    @Override
                    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
                        // 可以在这里进行清理工作
                    }
                });
    }



    @Bean("applicationResultMonitoringWebSocketHandler")
    public WebSocketHandler applicationResultMonitoringWebSocketHandler() {
        return new ApplicationResultMonitoringWebSocketHandler(modelAppService, dynamicKafkaConsumer,publishModelProcService);
    }

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}