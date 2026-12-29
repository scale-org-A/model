package com.ikas.ai.resourcecenter.module.dataset.configs;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;

import java.util.List;

/**
 * @author: wang.qining
 * @date: 2023/11/15 15:00
 */
public class DataXJobConfig {
    public static JSONObject buildConfig(JSONObject config, List<String> querySqlList, String primaryKey,
                                         JSONObject writerConfig, String writerTableName) {
        JSONObject job = new JSONObject();
        // setting
        JSONObject speed = new JSONObject();
        speed.put("channel", 4);
        JSONObject setting = new JSONObject();
        setting.put("speed", speed);
        job.put("setting", setting);

        // content
        // reader
        JSONArray readerConnectionArr = new JSONArray();
        JSONObject readerConnection = new JSONObject();
        JSONArray readerJdbcUrlArr = new JSONArray();
        readerJdbcUrlArr.add(config.get("url"));
        readerConnection.put("jdbcUrl", readerJdbcUrlArr);
        readerConnection.put("querySql", querySqlList);
        readerConnectionArr.add(readerConnection);
        JSONObject readerParameter = new JSONObject();
        readerParameter.put("username", config.get("user"));
        readerParameter.put("password", config.get("password"));
        readerParameter.put("connection", readerConnectionArr);
        readerParameter.put("fetchSize", 50000);
        readerParameter.put("splitPk", primaryKey);
        JSONObject reader = new JSONObject();
        reader.put("name", "tdenginereader");
        reader.put("parameter", readerParameter);
        // writer
        JSONArray writerConnectionArr = new JSONArray();
        JSONObject writerConnection = new JSONObject();
        writerConnection.put("jdbcUrl", writerConfig.get("url"));
        JSONArray tableArr = new JSONArray();
        tableArr.add(writerTableName);
        writerConnection.put("table", tableArr);
        writerConnectionArr.add(writerConnection);
        JSONObject writerParameter = new JSONObject();
        writerParameter.put("username", writerConfig.get("user"));
        writerParameter.put("password", writerConfig.get("password"));
        JSONArray column = new JSONArray();
        column.add("*");
        writerParameter.put("column", column);
        writerParameter.put("connection", writerConnectionArr);
        JSONObject writer = new JSONObject();
        writer.put("name", "clickhousewriter");
        writer.put("parameter", writerParameter);

        JSONObject content = new JSONObject();
        content.put("reader", reader);
        content.put("writer", writer);

        JSONArray contentArr = new JSONArray();
        contentArr.add(content);

        job.put("content", contentArr);

        JSONObject result = new JSONObject();
        result.put("job", job);

        return result;
    }
}
