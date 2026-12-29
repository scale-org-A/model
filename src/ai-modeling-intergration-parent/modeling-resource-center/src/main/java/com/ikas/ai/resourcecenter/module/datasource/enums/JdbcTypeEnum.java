package com.ikas.ai.resourcecenter.module.datasource.enums;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DBInfoDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @desc: jdbc数据库类型枚举
 * @author: tanrenchao
 * @date: 2023/6/29 10:52
 * @version: V1.0
 */
public enum JdbcTypeEnum {
    MySQL(true, Pattern.compile("jdbc:mysql://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    Oracle(true, Pattern.compile("jdbc:oracle:thin:@(?://)?(?<ip>[^:]+):(?<port>[0-9]+)(?:/|:)(?<database>[^?]+).*")),
    PgSQL(true, Pattern.compile("jdbc:postgresql://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    SqlServer(true, Pattern.compile("jdbc:sqlserver://(?<ip>[^:]+):(?<port>[0-9]+);databaseName=(?<database>[^;]+).*")),
    //达梦
    DM(true, Pattern.compile("jdbc:dm://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    //神通
    ShenTong(true, null),
    //人大金仓
    KingBase(true, Pattern.compile("jdbc:kingbase8://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    DB2(true, Pattern.compile("jdbc:db2://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?:]+).*")),
    ACCESS(true, null),
    ClickHouse(true, Pattern.compile("jdbc:clickhouse://(?<ip>[^:]+):(?<port>[0-9]+)[^/]*/(?<database>[^?]+).*")),
//    TDEngine3(true, Pattern.compile("jdbc:TAOS-RS://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+)")),
TDEngine3(true, Pattern.compile("jdbc:TAOS-RS://(?<ips>([0-9]{1,3}\\.){3}[0-9]{1,3}:[0-9]+(?:,([0-9]{1,3}\\.){3}[0-9]{1,3}:[0-9]+)*)/(?<database>[^?]+).*")),
    Presto(true, Pattern.compile("jdbc:presto://(?<ip>[^:]+):(?<port>[0-9]+)[^/]*/(?<database>[^?\\.]+).*")),
    Doris(true, Pattern.compile("jdbc:mysql://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    openPlant(true, Pattern.compile("jdbc:openplant://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    GaussDB(true, Pattern.compile("jdbc:postgresql://(?<ip>[^:]+):(?<port>[0-9]+)/(?<database>[^?]+).*")),
    ;

    private final boolean supportJDBC;
    private final Pattern urlPattern;

    JdbcTypeEnum(boolean supportJDBC, Pattern urlPattern) {
        this.supportJDBC = supportJDBC;
        this.urlPattern = urlPattern;
    }

    public static JdbcTypeEnum getByName(String name) {
        try {
            return JdbcTypeEnum.valueOf(name);
        } catch (Exception e) {
            throw new BusinessException("不支持的数据库类型：" + name);
        }
    }

    public boolean isSupportJDBC() {
        return supportJDBC;
    }

    public Pattern getUrlPattern() {
        return urlPattern;
    }

    /**
     * 根据数据库URL获取链接信息
     * @param url
     * @return
     * @author: wx
     */
    public DBInfoDTO getDBInfo(String url) {
        Matcher matcher = urlPattern.matcher(url);
        if (matcher.find()) {
            if (this == TDEngine3 || this == openPlant) { // 处理多个IP的情况
                String ips = matcher.group("ips");
                String database = matcher.group("database");
                // 解析所有 ip:port
                String[] ipPortPairs = ips.split(",");
                List<String> ipList = new ArrayList<>();
                List<Integer> portList = new ArrayList<>();
                for (String pair : ipPortPairs) {
                    String[] parts = pair.split(":");
                    if (parts.length == 2) { // 确保格式正确
                        ipList.add(parts[0]);
                        portList.add(Integer.parseInt(parts[1]));
                    }
                }
                // 选择第一个IP和端口作为代表值（或者根据实际需求处理）
                String ip = ipList.get(0);
                int port = portList.get(0);
                return new DBInfoDTO(ip, port, database, ipList, portList);
            } else { // 处理单个IP的情况
                String ip = matcher.group("ip");
                int port = Integer.parseInt(matcher.group("port"));
                String database = matcher.group("database");
                return new DBInfoDTO(ip, port, database);
            }
        }
        return null;
    }

    public static DBInfoDTO getDBInfo(DataSource dataSource) {
        String config = dataSource.getConfig();
        if (StrUtil.isNotBlank(config)) {
            JSONObject json = JSONObject.parseObject(config);
            String url = json.getString("url");
            if (StrUtil.isNotBlank(url)) {
                JdbcTypeEnum dbType = JdbcTypeEnum.getByName(dataSource.getSubType());
                return dbType.getDBInfo(url);
            }
        }
        return null;
    }

}
