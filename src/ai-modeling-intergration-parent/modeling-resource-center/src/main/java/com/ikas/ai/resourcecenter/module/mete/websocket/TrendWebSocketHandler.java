package com.ikas.ai.resourcecenter.module.mete.websocket;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointService;
import com.ikas.ai.utils.AppContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * socket处理类
 * dbh
 */
@Slf4j
@Component
public class TrendWebSocketHandler extends TextWebSocketHandler {
    //分片大小
    private static final int MAX_MESSAGE_SIZE = 4096;
    private final static Map<WebSocketSession, UserSession> sessionMap = new ConcurrentHashMap<>();
    private final static ObjectMapper objectMapper = new ObjectMapper();



    /**
     * 发送错误信息给前端
     * @param session
     * @param errorMessage
     */
    private void sendErrorMessage(WebSocketSession session, String errorMessage) {
        try {
            Map<String, String> errorPayload = new HashMap<>();
            errorPayload.put("error", errorMessage);
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(errorPayload)));
            log.info("==============异常信息:["+objectMapper.writeValueAsString(errorPayload)+"]===============");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = session.getUri().getQuery().split("=")[1];
        if(StringUtil.isBlank(token)){
            sendErrorMessage(session, "Missing required parameter: token");
            return;
        }
        Object loginIdByToken = StpUtil.getLoginIdByToken(token);
        if(loginIdByToken == null){
            sendErrorMessage(session, "Invalid required parameter: token");
            return;
        }
        Long userId = Long.valueOf(loginIdByToken.toString());
        sessionMap.put(session, new UserSession(userId));
        log.info("==============连接已经成功建立===============");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Map<String, String> payload = objectMapper.readValue(message.getPayload(), Map.class);
        String action = payload.get("action");
        String plantStationId  = payload.get("plantStationId");
        String meteId = payload.get("meteId");
        if (action == null || action.isEmpty()) {
            sendErrorMessage(session, "Missing required parameter: action");
            return;
        }
        UserSession userSession = sessionMap.get(session);
        Set<String> meteIds = userSession.getMeteIds();
        switch (action){
            case "add":
                if (plantStationId == null || plantStationId.isEmpty()) {
                    sendErrorMessage(session, "Missing required parameter: plantStationId");
                    return;
                }
                if (meteId == null || meteId.isEmpty()) {
                    sendErrorMessage(session, "Missing required parameter: meteId");
                    return;
                }
                userSession.setPlantStationId(Long.valueOf(plantStationId));
                if(meteId.contains(",")){
                    String[] split = meteId.split(",");
                    for (int i = 0; i < split.length; i++) {
                        meteIds.add(split[i]);
                    }
                } else {
                    meteIds.add(meteId);
                }
                //触发推送最近十分钟的测点数据
                pushLatestTenMinuteSensorData(session, userSession);
                break;
            case "remove":
                meteIds.remove(meteId);
                break;
            case "pong":
                userSession.setLastPongTime(System.currentTimeMillis());
                break;
            default:
                sendErrorMessage(session, "Invalid action: " + action);
                break;
        }
    }

    private void pushLatestTenMinuteSensorData(WebSocketSession session, UserSession userSession) {
        DataPointService dataPointService = AppContextUtil.getBean(DataPointService.class);
        Map<String, List<Map<String, Object>>> map = dataPointService.getMeteRealTimeData(userSession);
        if (map != null && !map.isEmpty()) {
            try {
                String jsonString = JSON.toJSONString(map, SerializerFeature.WriteMapNullValue);

                // 分割字符串
                List<String> chunks = splitIntoChunks(jsonString, MAX_MESSAGE_SIZE);

                // 为每个分片加上序号和总分片数
                int totalChunks = chunks.size();
                for (int i = 0; i < totalChunks; i++) {
                    String chunk = chunks.get(i);
                    String framedChunk = String.format("%d/%d %s", i + 1, totalChunks, chunk);

                    // 发送每个分片
                    session.sendMessage(new TextMessage(framedChunk.getBytes(StandardCharsets.UTF_8)));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // 分割字符串的方法
    private List<String> splitIntoChunks(String str, int size) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < str.length(); i += size) {
            result.add(str.substring(i, Math.min(i + size, str.length())));
        }
        return result;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessionMap.remove(session);
        log.info("==============连接已断开===============");
    }

    /**
     * 每隔1秒执行数据推送--只推送最新1条数据
     */
    @Scheduled(cron = "0/1 * * * * ?")
    public void sendMeteData() {
        for (Map.Entry<WebSocketSession, UserSession> entry : sessionMap.entrySet()) {
            WebSocketSession session = entry.getKey();
            if(session.isOpen()){
                UserSession userSession = entry.getValue();
                if(CollectionUtil.isEmpty(userSession.getMeteIds())){
                    return;
                }
                Map<String, List<Map<String, Object>>> recentData = getRecentData(userSession);
                if(recentData!=null && !recentData.isEmpty()){
                    try {
                        String jsonString = JSON.toJSONString(recentData, SerializerFeature.WriteMapNullValue);
                        session.sendMessage(new TextMessage(jsonString));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private Map<String, List<Map<String, Object>>> getRecentData(UserSession userSession) {
        Map<String, List<Map<String, Object>>> result = Maps.newHashMap();
        try {
            DataPointService dataPointService = AppContextUtil.getBean(DataPointService.class);
            userSession.getMeteIds().forEach(meteId -> {
                List<Map<String, Object>> list = Lists.newArrayList();
                Map<String, Object> meteValueMap = dataPointService.getLatestMeteValue(userSession.getPlantStationId(), meteId);
                list.add(meteValueMap);
                result.put(meteId, list);
            });
            return result;
        } catch (Exception e){
            log.info("==============获取数据异常: ["+e.getMessage()+"]===============");
            throw new BusinessException("获取数据异常 : " + e.getMessage());
        }
    }

    /**
     * 心跳检测
     */
    @Scheduled(fixedRate = 30000)
    public void sendHeartbeat() {
        for (WebSocketSession session : sessionMap.keySet()) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage("{\"action\": \"ping\"}"));
                    log.info("==============心跳推送成功===============");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 超过1分钟没有收到心跳就断开连接
     */
    @Scheduled(fixedRate = 60000)
    public void checkHeartbeat() {
        long now = System.currentTimeMillis();
        for (Map.Entry<WebSocketSession, UserSession> entry : sessionMap.entrySet()) {
            WebSocketSession session = entry.getKey();
            UserSession userSession = entry.getValue();
            if (now - userSession.getLastPongTime() > 60000) {
                try {
                    session.close(CloseStatus.GOING_AWAY);
                    log.info("==============未检测到心跳，已断开===============");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


}

