package com.ikas.ai.resourcecenter.module.mete.websocket;

import java.util.HashSet;
import java.util.Set;

public class UserSession {

    private final Long userId;
    private Long plantStationId;
    private final Set<String> meteIds = new HashSet<>();
    private long lastPongTime;

    public UserSession(Long userId) {
        this.userId = userId;
        this.lastPongTime = System.currentTimeMillis();
    }

    public Long getUserId() {
        return userId;
    }

    public Set<String> getMeteIds() {
        return meteIds;
    }

    public Long getPlantStationId() {
        return plantStationId;
    }

    public void setPlantStationId(Long plantStationId) {
        this.plantStationId = plantStationId;
    }

    public long getLastPongTime() {
        return lastPongTime;
    }

    public void setLastPongTime(long lastPongTime) {
        this.lastPongTime = lastPongTime;
    }
}