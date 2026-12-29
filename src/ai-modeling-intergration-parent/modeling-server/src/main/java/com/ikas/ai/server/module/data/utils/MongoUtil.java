package com.ikas.ai.server.module.data.utils;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.exception.BusinessException;
import com.mongodb.client.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * hubowei
 */
@Slf4j
public class MongoUtil {

    private MongoUtil(){}
    /**
     * 获取一个连接
     *
     * @return
     * @throws Exception
     */
    public static MongoClient getMongoClient(JSONObject jsonObject) {
        try {
            String host = jsonObject.getString("host");
            Integer port = jsonObject.getIntValue("port");
            String dbname = jsonObject.getString("dbname");
            String username = jsonObject.getString("userName");
            String password = jsonObject.getString("password");
            String uri = jsonObject.getString("uri");
            StringBuilder stringBuilder = new StringBuilder("mongodb://");
            if (!StringUtils.isBlank(username) && !StringUtils.isBlank(password)) {
                stringBuilder.append(username).append(":").append(password).append("@");
            }
            if ((null != port && port > 0)
                    && !StringUtils.isBlank(host) && !StringUtils.isBlank(dbname)) {
                stringBuilder.append(host).append(":").append(port).append("/").append(dbname);

            } else if (!StringUtils.isBlank(uri) && !StringUtils.isBlank(dbname)) {
                stringBuilder.append(uri).append("/").append(dbname);
            }
            log.info("mongodb连接地址为:{}", stringBuilder);
            MongoClient mongoClient = MongoClients.create(stringBuilder.toString());
            return mongoClient;
        } catch (Exception e) {
            log.error("初始化数据库连接异常," + e.getMessage());
            return null;
        }
    }

    public static MongoDatabase getMongoDatabase(JSONObject jsonObject) {
        MongoClient mongoClient = getMongoClient(jsonObject);
        if(null==mongoClient){
            throw new BusinessException("初始化mongoclient错误");
        }
        String dbname = jsonObject.getString("dbname");
        MongoDatabase mongoDatabase = mongoClient.getDatabase(dbname);
        log.info("数据库连接成功!");
        return mongoDatabase;
    }

    public static boolean collectionExists(final String collectionName, MongoIterable<String> collectionNames) {
        for (final String name : collectionNames) {
            if (name.equalsIgnoreCase(collectionName)) {
                return true;
            }
        }
        return false;
    }

    public static MongoIterable<String> getAllDatabase(JSONObject jsonObject) {
        MongoClient mongoClient = MongoUtil.getMongoClient(jsonObject);
        if(null==mongoClient){
            throw new BusinessException("初始化mongoclient错误");
        }
        MongoIterable<String> databaseNames = mongoClient.listDatabaseNames();
        return databaseNames;
    }

    public static MongoIterable<String> getCollectionList(JSONObject jsonObject) {
        MongoDatabase mongoDatabase = MongoUtil.getMongoDatabase(jsonObject);
        MongoIterable<String> collectionNames = mongoDatabase.listCollectionNames();
        return collectionNames;
    }

    public static MongoCollection getCollection(JSONObject jsonObject) {
        MongoCollection mongoCollection = null;
        try {
            String dbname = jsonObject.getString("dbtable");
            mongoCollection = MongoUtil.getMongoDatabase(jsonObject)
                    .getCollection(dbname);
        } catch (Exception e) {
            log.error("连接mongodb错误:", e);
            throw new BusinessException(e.getMessage());
        }
        return mongoCollection;
    }
}