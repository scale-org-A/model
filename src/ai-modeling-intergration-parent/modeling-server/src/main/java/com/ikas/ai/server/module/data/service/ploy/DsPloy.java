package com.ikas.ai.server.module.data.service.ploy;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.utils.NumUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.entity.DatasourceConfig;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSourceTypeEnum;
import com.ikas.ai.server.module.flow.enums.HandleType;
import com.ikas.ai.server.module.flow.model.ReSaveParam;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 数据源策略
 *
 * @author lv.yi
 */
@SuppressWarnings("all")
public interface DsPloy {

    /**
     * clickhouse列可能允许为空，eg : Nullable(Float64)
     */
    public Pattern COLUMN_TYPE_PATTERN = Pattern.compile("Nullable\\((.+)\\)");
    /**
     * 匹配精度的正则表达式
     */
    public Pattern COLUMN_PRECISION_PATTERN = Pattern.compile("(.+)\\(.+\\)");

    /**
     * key
     *
     * @return com.ikas.ai.server.module.data.enums.DataSourceTypeEnum
     */
    DataSourceTypeEnum key();

    /**
     * 测试连接
     *
     * @param config 配置信息
     * @return java.lang.Boolean
     * @author ly
     */
    Boolean test(DatasourceConfig config);

    /***
     * 获取url连接
     *
     * @author ly
     * @param config    配置信息
     * @return java.lang.String
     */
    String url(DatasourceConfig config);

    /**
     * 获取所有列名
     *
     * @param config 配置信息
     * @return java.util.List<java.lang.String>
     * @author ly
     */
    List<String> columns(DatasourceConfig config);

    /**
     * 获取所有的列类型
     *
     * @return
     */
    LinkedHashMap<String, CHDataTypeEnum> columnsType(DatasourceConfig config);

    /**
     * 获取列是否为空
     *
     * @return
     */
    LinkedHashMap<String, Boolean> columnNullable(DatasourceConfig config);

    /**
     * 循环复制表
     * @param config   配置信息
     * @param ifToNext 是否需要下一批
     * @param done     完成回调
     * @param type     0 为全量同步 1为断点续传
     * @author ly
     */
    default void copy(DatasourceConfig config, BiPredicate<JSONArray, Long> ifToNext, BiConsumer<DatasourceConfig,Long> done, Integer type){

    }

    /**
     * 循环复制表 - 多线程处理全量数据
     * @param config   配置信息
     * @param ifToNext 是否需要下一批
     * @param done     完成回调
     */
    void parallelCopy(ReSaveParam reSaveParam, DatasourceConfig config, BiPredicate<JSONArray, Long> ifToNext, BiConsumer<DatasourceConfig,Long> done);

    /**
     * 处理数据操作
     * @param reSaveParam
     * @param dataList
     * @return
     */
    default List<JSONObject> handleData(ReSaveParam reSaveParam, List<JSONObject> dataList){
        List<Map<String, Object>> mapList = reSaveParam.getMap();
        HandleType handleType = reSaveParam.getHandleType();
        switch (handleType){
            case DELETE:
                if(dataList.size() < 1000){
                    dataList = dataList.stream().filter(jsonObject ->{
                        Map<String,Object> mapObject = jsonObject.toJavaObject(Map.class);
                        if(contains(mapObject, mapList)){
                            return false;
                        }
                        return true;
                    }).collect(Collectors.toList());
                } else {
                    dataList = dataList.parallelStream().filter(jsonObject ->{
                        Map<String,Object> mapObject = jsonObject.toJavaObject(Map.class);
                        if(contains(mapObject, mapList)){
                            return false;
                        }
                        return true;
                    }).collect(Collectors.toList());
                }
                break;
            case UPDATE:
                if(dataList.size() < 1000){
                    dataList = dataList.stream().map(jsonObject -> {
                        Map<String,Object> mapObject = jsonObject.toJavaObject(Map.class);
                        if(contains(mapObject, mapList)){
                            jsonObject.put(DataSetConstants.DEL_FLAG, "true");
                        } else {
                            jsonObject.put(DataSetConstants.DEL_FLAG, "false");
                        }
                        return jsonObject;
                    }).collect(Collectors.toList());
                } else {
                    dataList = dataList.parallelStream().map(jsonObject -> {
                        Map<String,Object> mapObject = jsonObject.toJavaObject(Map.class);
                        if(contains(mapObject, mapList)){
                            jsonObject.put(DataSetConstants.DEL_FLAG, "true");
                        } else {
                            jsonObject.put(DataSetConstants.DEL_FLAG, "false");
                        }
                        return jsonObject;
                    }).collect(Collectors.toList());
                }

                break;
            default:
                throw new BusinessException("参数不合法");
        }
        return dataList;
    }
    /**
     * 判断map是否包含另外一个map， 注意第一个map需是元素最多的map，第二个map则被包含的map
     * @param map1 元素最多map
     * @param map2 元素少的map
     * @return
     */
    default boolean contains(Map<?, ?> map1, Map<?, ?> map2) {
        if(map1 == null || map2 == null || map1.isEmpty() || map2.isEmpty()) {
            return false;
        }
        List<String> strList = new ArrayList<>();
        List<String> strListAll = map1.entrySet().stream().map(entry -> {
            Object entryValue = entry.getValue();
            if(NumUtil.isDouble(entryValue + "")){
                entryValue = NumUtil.formattedNumber(Double.valueOf(entryValue + ""));
            }
            return entry.getKey() + "_" + entryValue;
        }).collect(Collectors.toList());

        AtomicBoolean flag = new AtomicBoolean(false);
        AtomicInteger size = new AtomicInteger(0);
        List<List<String>> list = new ArrayList<>();

        map2.entrySet().forEach(entry -> {
            String entryKey = entry.getKey() + "";
            String entryValue = entry.getValue() + "";
            String[] vals = entryValue.split(",");
            if(vals.length == 1){
                if(NumUtil.isDouble(entryValue)){
                    Double d = Double.valueOf(entryValue);
                    strList.add(entryKey + "_" + NumUtil.formattedNumber(d));
                }
                strList.add(entryKey + "_" + entryValue);
                flag.set(true);
            } else {
                size.set(vals.length);
            }
        });
        for (int i = 0; i < size.get(); i++) {
            List<String> childList = new ArrayList<>();
            int finalI = i;
            map2.keySet().forEach(entryKey ->{
                String entryValue = map2.get(entryKey) + "";
                String[] vals = entryValue.split(",");
                Object str = vals[finalI];
                if(NumUtil.isDouble(str + "")){
                    str = NumUtil.formattedNumber(Double.valueOf(str + ""));
                }
                childList.add(entryKey + "_" + str);
            });
            list.add(childList);
        }
        if(flag.get()){
            return strListAll.containsAll(strList);
        }
        for (int i = 0; i < list.size(); i++) {
            List<String> strs = list.get(i);
            boolean contains = strListAll.containsAll(strs);
            if(contains){
                return contains;
            }
        }
        return false;
    }

    default boolean contains(Map<?, ?> map1, List<Map<String, Object>> mapList) {
        if(map1 == null || mapList == null || map1.isEmpty() || mapList.isEmpty()) {
            return false;
        }

        List<String> strListAll = map1.entrySet().stream().map(entry -> {
            Object entryValue = entry.getValue();
            if(NumUtil.isDouble(entryValue + "")){
                entryValue = NumUtil.formattedNumber(Double.valueOf(entryValue + ""));
            }
            return entry.getKey() + "_" + entryValue;
        }).collect(Collectors.toList());


        for (int i = 0; i < mapList.size(); i++) {
            Map<String, Object> map = mapList.get(i);
            List<String> strs = map.entrySet().stream().map(item-> item.getKey() + "_" + item.getValue()).collect(Collectors.toList());
            boolean contains = strListAll.containsAll(strs);
            if(contains){
                return contains;
            }
        }
        return false;
    }

}
