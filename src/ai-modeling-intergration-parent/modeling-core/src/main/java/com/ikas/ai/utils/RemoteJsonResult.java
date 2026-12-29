package com.ikas.ai.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jodd.net.HttpStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * @author wuyf
 * @date 2023/9/7 16:29
 */
@Slf4j
public class RemoteJsonResult {

    public static <T> T handle(JSONObject result, Class<T> clazz) {
        int code = result.getIntValue("code");
        if (code != HttpStatus.ok().status()) {
            log.info(String.format("result code is %s not 200", code));
            log.info(String.format("result msg %s", result.getString("msg")));
            return null;
        }
        JSONObject dataObj = result.getJSONObject("data");
        if (dataObj==null || dataObj.isEmpty()) {
            log.info("result data is Empty");
            return null;
        }
        return JSON.parseObject(dataObj.toJSONString(), clazz);
    }
}
