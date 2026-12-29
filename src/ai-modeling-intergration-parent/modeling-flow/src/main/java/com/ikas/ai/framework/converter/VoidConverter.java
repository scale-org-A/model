package com.ikas.ai.framework.converter;


import com.alibaba.fastjson.JSONObject;

/**
 * @Description: json -> void 实际上用不到
 * @Author: qi.yilai
 * @Date: 2022/8/13 18:37
 * @Version: 1.0.0
 **/
public class VoidConverter implements Converter<JSONObject, Void> {
    @Override
    public Void convert(JSONObject jsonObject) {
        return null;
    }

    @Override
    public Void concat(Void unused, JSONObject jsonObject) {
        return null;
    }
}
