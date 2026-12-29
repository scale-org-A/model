package com.ikas.ai.framework.converter;


import com.alibaba.fastjson.JSONObject;

/**
 * @Description: 不做任何操作
 * @Author: qi.yilai
 * @Date: 2022/8/13 18:26
 * @Version: 1.0.0
 **/
public class EmptyConverter implements Converter<JSONObject, JSONObject>{
    @Override
    public JSONObject convert(JSONObject jsonObject) {
        return jsonObject;
    }

    @Override
    public JSONObject concat(JSONObject jsonObject, JSONObject jsonObject2) {
        jsonObject.putAll(jsonObject2);
        return jsonObject;
    }
}
