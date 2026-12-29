package com.ikas.file.test;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.taosdata.jdbc.TSDBDriver;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class TDengineDataHandler {

    private static final String USER = "root";
    private static final String PASS = "taosdata";
    private static final String DB_URL = "jdbc:TAOS-RS://10.25.50.201:6041/ai_model_prod?user="+USER+"&password="+PASS+"&timezone=Asia/Shanghai";
    private static final String DB_NAME = "ai_model_prod";


    private static Set<Timestamp> timestamps = new ConcurrentSkipListSet<>();
    private static List<List<Object>> allData = Lists.newArrayList();
    private static ConcurrentHashMap<Timestamp, List<JSONObject>> dataMap = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        List<String> titleCols = Lists.newArrayList();
        titleCols.add("Time");
        //读取源点数据
        List<JSONObject> list = FileParseHandler.excelReader();
        for (int i = 0; i < list.size(); i++) {
            JSONObject dataObject = list.get(i);
            String meteName = dataObject.getString("name");
            String meteCode = dataObject.getString("meteCode");
            if (!"SUCTION_LVL_DIFF_CV".equals(meteCode)) {
                titleCols.add(meteCode);
                //从时序数据库中取数据
                List<JSONObject> jsonObjectList = selectDataFromTDengine(meteName, meteCode);
                jsonObjectList.parallelStream().forEach(jsonObject -> {
                    Timestamp timestamp = (Timestamp)jsonObject.getTimestamp("TM");
                    dataMap.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(jsonObject);
                });
                //生成单个csv文件
                //FileParseHandler.generateCSV(meteCode.concat(".csv"),  jsonObjectList);
            }
        }

        // 输出处理后的数据
        System.out.println(" timestamps.size = " + timestamps.size());
        for (Timestamp time : timestamps) {
            List<JSONObject> values = dataMap.getOrDefault(time, new ArrayList<>());
            if(CollUtil.isNotEmpty(values)){
                List<Object> listObject = values.stream().filter(Objects::nonNull).map(item -> item.get("AV")).collect(Collectors.toList());
                listObject.add(0, getDateTimeString(time));
                if(listObject.size() == titleCols.size()){
                    allData.add(listObject);
                } else {
                    System.out.println(listObject.stream().map(item -> item + "").collect(Collectors.joining(",")));
                }
            }
        }
        //写入汇总文件
        FileParseHandler.generateBigCSV("1号B泵-汇总文件.csv", titleCols, allData);
        //打成压缩包
        FileParseHandler.zipFile();
        //清空数据
        allData.clear();
        dataMap.clear();
    }



    //获取连接
    private static Connection getConnection() throws SQLException {
        System.out.println("连接数据库地址:" + DB_URL);
        Properties connProps = new Properties();
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_CHARSET, "UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_LOCALE, "en_US.UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_TIME_ZONE, "UTC-8");
        Connection conn = DriverManager.getConnection(DB_URL, connProps);
        return conn;
    }

    //从时序数据库中读取数据
    private static List<JSONObject> selectDataFromTDengine(String meteName, String meteCode){
        List<JSONObject> list = new CopyOnWriteArrayList<>();
        Arrays.stream(FileParseHandler.TIMESTAMP_ARRAY).parallel().forEach(timeStr -> {
            String start = timeStr.split("~")[0];
            start = start.replace("/","-");
            String end = timeStr.split("~")[1];
            end = end.replace("/","-");

            String sql = "select first(tm) as `TM`,'" + meteCode + "' as `GN`,av as `AV` from " + DB_NAME.concat(".").concat(meteCode.toLowerCase()) + " where 1=1 "
                    + " and tm between '"+start+"' and '"+end+"' interval(60s) FILL(PREV)";
            try(Connection connection = getConnection()){
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery();
                while (resultSet.next()) {
                    JSONObject jsonObject = new JSONObject(true);
                    Timestamp tm = resultSet.getTimestamp("TM");
                    if(tm != null){
                        timestamps.add(tm);
                        jsonObject.put("TM",tm);
                        jsonObject.put("GN",resultSet.getString("GN"));
                        jsonObject.put("AV",resultSet.getDouble("AV"));
                        list.add(jsonObject);
                    }
                }
            } catch (Exception e){
                e.printStackTrace();
            }
        });
        return list;
    }

    private static String getDateTimeString(Date date) {
        String DATETIMEFORMATTPL = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIMEFORMATTPL);
        return sdf.format(date);
    }

}
