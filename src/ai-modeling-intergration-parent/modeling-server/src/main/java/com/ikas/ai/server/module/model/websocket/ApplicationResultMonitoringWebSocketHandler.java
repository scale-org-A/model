package com.ikas.ai.server.module.model.websocket;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.common.enums.NodeTypeEnum;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.model.ModelProcNodeLine;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.PublishModelProcService;
import com.ikas.ai.server.module.model.enums.ResultMonitoringEnum;
import com.ikas.ai.server.module.model.enums.WsResultTypeEnum;
import com.ikas.ai.server.module.model.listener.DynamicKafkaConsumer;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.ModelAppResult;
import com.ikas.ai.server.module.model.service.ModelAppService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.record.TimestampType;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author: xu.yi
 * @create time: 2023/11/29
 * @Description: TODO
 */
@Slf4j
@Data
@AllArgsConstructor
public class ApplicationResultMonitoringWebSocketHandler extends TextWebSocketHandler {
    private static final int DEFAULT_CORE_SIZE = 200;
    private static final int DEFAULT_POOL_SIZE = 300;
    private static final int DEFAULT_KEEP_ALIVE = 30;
    private static final int DEFAULT_BLOCKING_CAPACITY = 1024;

    private static final String KAFKA_RESULT_CONSUME_GROUP = "model.app.flow.result";
    private final ConcurrentHashMap<Long, KafkaConsumer<String, String>> kafkaConsumerMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String,WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long,Set<String>> appId2sessionKeys = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<Long, Future<Integer>> taskMap = new ConcurrentHashMap<>();
    private final ExecutorService executorService = new ThreadPoolExecutor(DEFAULT_CORE_SIZE,DEFAULT_POOL_SIZE,DEFAULT_KEEP_ALIVE, TimeUnit.SECONDS,new ArrayBlockingQueue<>(DEFAULT_BLOCKING_CAPACITY));


    private ModelAppService modelAppService;
    private DynamicKafkaConsumer dynamicKafkaConsumer;
    private PublishModelProcService publishModelProcService;


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        Long appId = (Long) attributes.get("appId");
        Assert.notNull(appId, "appId 不能为空");
        log.info("websocket connected with appId: {}", appId);
        addSession(appId,session);
        //返回结果字段类型
        String resultColumnInfo = modelAppService.getById(appId).getResultColumnInfo();
        if(StringUtil.isEmpty(resultColumnInfo)){
            ModelApp app = modelAppService.getById(appId);
            PublishModelProc publishModelProc = publishModelProcService.getById(app.getVersionId());
            app.setResultColumnInfo(getResultColunmType(publishModelProc));
            modelAppService.updateById(app);
            resultColumnInfo = app.getResultColumnInfo();
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", WsResultTypeEnum.RESULT_TYPE.getType());
        jsonObject.put("data", resultColumnInfo);
        session.sendMessage(new TextMessage(jsonObject.toJSONString()));

        // 进行 应用/流程 结果实时监控和推送
        String key = getKey(appId, session.getId());
        getResultData(appId,key);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("websocket error: {}", exception.getMessage());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        Map<String, Object> attributes = session.getAttributes();
        Long appId = (Long) attributes.get("appId");
        Assert.notNull(appId, "appId 不能为空");

        try {
            String key = getKey(appId, session.getId());
            clearCache(appId, key);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    /**
     * 实时监控和推送结果数据
     * Todo 可能需要定时清理 taskMap 与 kafkaConsumerMap，避免内存泄漏
     * @param appId
     */
    private void getResultData(Long appId,String key) {
        //对于同一个app的多个websocket，只有第一个会启动结果监测的相关资源，防止资源浪费
        if (taskMap.get(appId) == null || taskMap.get(appId).isDone()) {
            int res = prepareData(appId,key);
            // 按需处理错误，暂无处理
        }
    }

    private int prepareData(Long appId,String key) {
        Future<Integer> task = taskMap.get(appId);
        // 启动“准备结果数据”任务线程 并 将返回的任务回调缓存
        synchronized (taskMap) {
            if (task == null || task.isDone()) {
                // 1、启动线程执行“准备结果数据”任务
                task = executorService.submit(() -> {
                    while (!Thread.interrupted()) {
                        // 执行业务逻辑
                        try {
                            return doPrepareData(appId,key);
                        } catch (Exception e) {
                            e.printStackTrace();
                            return ResultMonitoringEnum.FAILED.getType();
                        } finally {
                            // 清除中断标记，防止其它操作被中断影响
                            Thread.interrupted();
                            taskMap.remove(appId);
                            clearKafkaCache(appId,key);
                            clearSessionCache(appId,key);
                        }
                    }
                    // 检查线程中断，如果线程中断,则停止线程
                    return ResultMonitoringEnum.CANCELLED.getType();
                });
                // 2、将任务放入map缓存
                taskMap.put(appId, task);
            }
        }
        return ResultMonitoringEnum.RUNNING.getType();
    }

    private int doPrepareData(Long appId,String key) throws IOException {
        if (Thread.interrupted()) {
            return ResultMonitoringEnum.CANCELLED.getType();
        }
        ModelApp app = modelAppService.getById(appId);
        if (app.getType().equals(PublishAppType.SYNC.getType())) {
            // 准备同步结果数据，此处默认为空（已在CountDownLatchReleaseListener进行处理）
            while (!Thread.interrupted()) {
                // 等待CountDownLatchReleaseListener进行处理
                try {
                    Thread.sleep(1000);
                }catch (Exception e){
                    if(e instanceof InterruptedException){
                        return ResultMonitoringEnum.CANCELLED.getType();
                    }
                }
            }
            return ResultMonitoringEnum.CANCELLED.getType();
        } else if (app.getType().equals(PublishAppType.FLOW.getType())) {
            // 新建kakka消费者
            KafkaConsumer<String, String> consumer = kafkaConsumerMap.get(appId);
            if(consumer == null){
                String kafkaOutputNodeConfig = app.getKafkaOutputNodeConfig();
                if(StringUtil.isEmpty(kafkaOutputNodeConfig)){
                    PublishModelProc publishModelProc = publishModelProcService.getById(app.getVersionId());
                    app.setKafkaOutputNodeConfig(getKafkaOutNodeConfig(publishModelProc));
                    modelAppService.updateById(app);
                    kafkaOutputNodeConfig = app.getKafkaOutputNodeConfig();
                }
                List<NodeConfig> nodeConfigs = JSON.parseArray(kafkaOutputNodeConfig, NodeConfig.class);
                String kafkaHost = nodeConfigs.stream().filter(nodeConfig -> nodeConfig.getParamName().equals("kafka_host")).map(NodeConfig::getParamValue).findFirst().get();
                String kafkaTopic = nodeConfigs.stream().filter(nodeConfig -> nodeConfig.getParamName().equals("kafka_topic")).map(NodeConfig::getParamValue).findFirst().get();
                consumer = dynamicKafkaConsumer.createConsumer(kafkaHost, KAFKA_RESULT_CONSUME_GROUP, kafkaTopic);
                kafkaConsumerMap.put(appId, consumer);
            }

            //开始消费数据
            while (!Thread.interrupted()) {
                processMessage(consumer, appId);
            }
            return ResultMonitoringEnum.CANCELLED.getType();
        } else {
            // 批处理应用无法进行结果监测
            return ResultMonitoringEnum.NOT_SUPPORTED.getType();
        }
    }

    /**
     * 处理kafka消息
     * 每次消费一条数据 {@link DynamicKafkaConsumer}
     * @param kafkaConsumer
     * @param appId
     */
    private ModelAppResult processMessage(KafkaConsumer<String, String> kafkaConsumer, Long appId) throws IOException {
        ConsumerRecords<String, String> records = kafkaConsumer.poll(Duration.ofMillis(100));
        if (!records.isEmpty()) {
            log.info("consumer records size: {}", records.count());
            ConsumerRecord<String, String> record = records.iterator().next();
            String res = record.value();
            log.info("res: {}", res);
            // 使用StringEscapeUtils.unescapeJava方法解码字符串
            String decodedRes = StringEscapeUtils.unescapeJava(res);
            log.info("decodedRes: {}", decodedRes);

            ModelAppResult modelAppResult = new ModelAppResult();
            Date createTime = TimestampType.NO_TIMESTAMP_TYPE == record.timestampType() ? new Date() : new Date(record.timestamp());
            modelAppResult.setCreateTime(createTime);
            modelAppResult.setAppId(appId);
            modelAppResult.setType(PublishAppType.FLOW.getType());
            modelAppResult.setResult(decodedRes);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("type", WsResultTypeEnum.RESULT_DATA.getType());
            jsonObject.put("data", JSON.toJSONString(modelAppResult));
            broadcastMessage(appId,new TextMessage(jsonObject.toJSONString()));
            return modelAppResult;
        }
        return null;
    }

    private void clearCache(Long appId,String key) throws IOException {
        clearSessionCache(appId,key);
        if (appId2sessionKeys.get(appId) == null || appId2sessionKeys.get(appId).isEmpty()) {
            appId2sessionKeys.remove(appId);
            Future<Integer> task = taskMap.remove(appId);
            if (task != null && !task.isDone()) {
                // 释放线程并清理 kafka消费者缓存
                task.cancel(true);
            }else {
                // 清理kafka消费者缓存
                clearKafkaCache(appId,key);
            }
        }
    }


    private void clearKafkaCache(Long appId,String key) {
        ModelApp app = modelAppService.getById(appId);
        log.info("app type: {}", app.getType());
        if (app.getType().equals(PublishAppType.SYNC.getType())) {
            // 此处无需进行处理
        } else if (app.getType().equals(PublishAppType.FLOW.getType())) {
            KafkaConsumer<String, String> consumer = kafkaConsumerMap.remove(appId);
            if(consumer != null){
                consumer.close();
            }
        } else {
            // 此处无需进行处理
        }
    }

    private void addSession(Long appId,WebSocketSession session){
        String key = getKey(appId, session.getId());
        sessions.put(key,session);
        appId2sessionKeys.computeIfAbsent(appId,k -> Collections.synchronizedSet(new HashSet<>())).add(key);
    }

    private void clearSessionCache(Long appId,String key) throws IOException {
        WebSocketSession session = sessions.remove(key);
        if (session != null) {
            session.getAttributes().clear();
            session.close();
        }
        appId2sessionKeys.get(appId).remove(key);
        if ( appId2sessionKeys.get(appId) != null && appId2sessionKeys.get(appId).isEmpty()){
            appId2sessionKeys.remove(appId);
        }
    }

    public Set<WebSocketSession> getWebSocketSession(Long appId) {
        Set<String> keys = appId2sessionKeys.get(appId);
        if (keys == null) {
            return Collections.emptySet();
        }
        Set<WebSocketSession> sessionSet = new HashSet<>();
        for (String key : keys) {
            sessionSet.add(sessions.get(key));
        }
        return sessionSet;
    }



    /**
     * 线程安全地向特定 key 的所有 WebSocketSession 推送消息
     *
     * @param appId     用于查找 WebSocketSession 集合的 key
     * @param message 要发送的消息内容
     */
    public void broadcastMessage(Long appId, TextMessage message) {
        Set<WebSocketSession> sessionSet = getWebSocketSession(appId);

        if (sessionSet != null && !sessionSet.isEmpty()) {
            synchronized (sessionSet) { // 对 Set 进行同步
                for (WebSocketSession session : sessionSet) {
                    try {
                        if (session.isOpen()) {
                            session.sendMessage(message);
                        }
                    } catch (IOException e) {
                        // 异常处理，比如日志记录
                        System.err.println("Error sending message to WebSocketSession: " + e.getMessage());
                    }
                }
            }
        }
    }

    public String getKey(Long appId, String sessionId){
        return appId + "_" + sessionId;
    }

    private String getResultColunmType(PublishModelProc proc){
        String columnType = null;

        if(proc.getType().intValue() == PublishAppType.BATCH.getType()){
            return null;
        }else if(proc.getType().intValue() == PublishAppType.SYNC.getType()){
            ModelProcNode syncOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(proc.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(syncOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(proc.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            columnType = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).findFirst().get();
        }else{
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if(!optionKafkaOutNode.isPresent()){
                log.info("没有kafka输出组件，无法获取结果的字段类型信息");
                return null;
            }

            ModelProcNode kafkaOutNode = optionKafkaOutNode.get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(proc.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(kafkaOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(proc.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            columnType = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).findFirst().get();
        }
        return columnType;
    }

    /**
     * @param proc 发布的流程
     * @return 流处理应用的kafka输出节点的配置对象列表
     * 对于批处理和同步处理应用，返回null
     * 对于流处理应用，返回其kafka输出节点的配置对象列表
     */
    private String getKafkaOutNodeConfig(PublishModelProc proc){
        String kafkaOutNodeConfigs = null;

        if (proc.getType().intValue() == PublishAppType.BATCH.getType() || proc.getType().intValue() == PublishAppType.SYNC.getType()) {
            return null;
        } else {
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(proc.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if(!optionKafkaOutNode.isPresent()){
                log.info("没有kafka输出组件，无法获取kafka输出节点的配置信息");
                return null;
            }

            Long kafkaNodeId = optionKafkaOutNode.get().getId();
            List<NodeConfig> kafkaOutNodeConfigList = JSON.parseArray(proc.getConfigs(), NodeConfig.class).stream().filter(nodeConfig -> nodeConfig.getModelProcNodeId().equals(kafkaNodeId)).collect(Collectors.toList());
            kafkaOutNodeConfigs = JSON.toJSONString(kafkaOutNodeConfigList);
        }
        return kafkaOutNodeConfigs;
    }
}