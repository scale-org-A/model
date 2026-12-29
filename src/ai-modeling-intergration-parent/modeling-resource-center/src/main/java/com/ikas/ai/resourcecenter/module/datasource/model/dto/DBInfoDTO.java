package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @desc: 数据库信息 DTO
 * @author: wx
 * @date: 2024/4/12 11:04
 * @version: V1.0
 */
@Getter
@AllArgsConstructor
public class DBInfoDTO {

    private String ip;

    private int port;

    private String db;

    private List<String> allIps;
    private List<Integer> allPorts;
    public DBInfoDTO(String ip, int port, String database) {
        this.ip = ip;
        this.port = port;
        this.db = database;
    }
}
