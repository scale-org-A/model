package com.ikas.ai.server.module.flow.listener;

import com.ikas.ai.server.module.flow.service.ModelProcNodeExecService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 删除流程，异步监听删除t_model_proc_node_exec表数据
 *
 * @author qi.yilai
 */
@Component
@Slf4j
public class ModelFlowDropProcExecListener {

    @Resource
    private ModelProcNodeExecService modelProcNodeExecService;

    /**
     * @param modelDefId 具体的消息体
     */
    @RabbitListener(queues = "${proc.async.delete.exec.topic}")
    private void onFinish(@Payload Long modelDefId, Channel channel, Message message) {
        try {
            while (true) {
                try {
                    int deleteCount =modelProcNodeExecService.deleteByDefIdLimit(modelDefId);
                    log.info("【ModelFlowDropProcExecListener】删除1千条 t_model_proc_node_exec 记录成功");
                    if (deleteCount <= 0) {
                        break;
                    }
                } catch (Exception e) {
                    log.error("删除t_model_proc_node_exec表数据 defId={} error !", modelDefId, e);
                }
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            log.error("ModelFlowDropProcExecListener handler modelDefId {} error !", modelDefId, e);
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), true, true);
            } catch (Exception ignored) {
                log.error("Topic [proc.async.delete.exec.topic] Accept message nack error !!!", e);
            }
        }
    }
}
