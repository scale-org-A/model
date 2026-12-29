package com.ikas.ai.server;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.framework.model.HttpInvokeResult;
import com.ikas.ai.server.module.model.http.WildcardMatchInvoker;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.util.List;

/**
 * @ClassName: 测试Invoker实现
 * @description: 请输入描述
 * @author: qi.yilai
 * @create: 2024-12-25 17:25
 */
@Slf4j
public class TestInvoker {

    @Test
    public void test() {
        WildcardMatchInvoker wildcardMatchInvoker = new WildcardMatchInvoker("http://192.168.13.35:5000,192.168.13.47:5000");
        List<String> columns = Lists.newArrayList(
        "时间",
                "燃机转速",
                "燃机负荷",
                "压气机排气温度",
                "转子冷却空气温度均值",
                "TCA冷却器进口给水压力",
                "TCA冷却器进口给水温度",
                "TCA进口冷却水流量",
                "TCA出口给水压力",
                "TCA出口给水温度");
        HttpInvokeResult<JSONObject> result =  wildcardMatchInvoker.invoke(columns, "^\\b{5,8}$", true);
        log.info("result: {}", JSONObject.toJSONString(result));
    }
}