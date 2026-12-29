package com.ikas.ai.server.module.model.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.model.enums.WsResultTypeEnum;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppResult;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.model.websocket.ApplicationResultMonitoringWebSocketHandler;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 *  流程结束之后释放同步countDownLatch锁
 *
 */
@Component
@Slf4j
public class CountDownLatchReleaseListener {

    @Resource
    private ModelAppService modelAppService;
    @Autowired
    @Qualifier("applicationResultMonitoringWebSocketHandler")
    private WebSocketHandler applicationResultMonitoringWebSocketHandler;

    /**
     * 接收消息 - com.ikas.ai.server.module.flow.listener.FlowFinishPushMqListener
     *
     * @param object 具体的消息体
     */
    @RabbitListener(bindings = @QueueBinding(value = @Queue(), exchange = @Exchange(value = "${publish.flow.finish.release.lock.exchange}", type = ExchangeTypes.FANOUT)))
    private void onFinish(@Payload JSONObject object, Channel channel, Message message) {
        try {
            Long instanceId = object.getLong("flowInstanceId");
            // 微服务环境防止重复保存数据
            boolean exist = modelAppService.existCountDownLatch(instanceId);
            modelAppService.releaseCountDownLatch(instanceId, object);
            if (exist) {
                pushResultToWebsocketClient(object);
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (IOException e) {
            log.error("消费消息异常", e);
            try {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            } catch (IOException ex) {
                log.error("消息提交异常", ex);
            }
        }
    }

    private void pushResultToWebsocketClient(JSONObject object) throws IOException {
        FlowType flowType = FlowType.of(object.getString("flowType"));
        if(flowType == FlowType.SYNC_FULL_FLOW){
            LambdaQueryWrapper<ModelApp> queryWrapper = new LambdaQueryWrapper<ModelApp>().eq(ModelApp::getVersionId, object.getLong("appId"));
            ModelApp modelApp = modelAppService.getBaseMapper().selectOne(queryWrapper);
            Set<WebSocketSession> webSocketSessionSet = getWebSocketSession(modelApp.getId());
            if (Objects.nonNull(webSocketSessionSet)) {
                ModelAppResult modelAppResult = new ModelAppResult();
                modelAppResult.setType(PublishAppType.SYNC.getType());
                modelAppResult.setResult(object.getJSONArray("std_out").toJSONString());
                ModelApp app = modelAppService.queryModelAppByPublishId(object.getLong("appId"));
                modelAppResult.setAppId(app.getId());
                modelAppResult.setCreateTime(new Date());

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", WsResultTypeEnum.RESULT_DATA.getType());
                jsonObject.put("data", JSON.toJSONString(modelAppResult));
                ((ApplicationResultMonitoringWebSocketHandler) applicationResultMonitoringWebSocketHandler).broadcastMessage(modelApp.getId(),new TextMessage(jsonObject.toJSONString()));
            }
        }
    }

    private Set<WebSocketSession> getWebSocketSession(Long appId){
        return ((ApplicationResultMonitoringWebSocketHandler) applicationResultMonitoringWebSocketHandler).getWebSocketSession(appId);
    }

}
