package com.ikas.ai.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.util.HashSet;
import java.util.Set;

/**
 * @Description: 字符串 <-> Set<Long>
 * @Author: qi.yilai
 * @Date: 2023/4/11 19:08
 * @Version: 1.0.0
 **/
@MappedTypes({Set.class})
@MappedJdbcTypes({JdbcType.VARCHAR})
public class SetStringHandler extends AbstractJsonTypeHandler<Set<String>> {
    @Override
    protected Set<String> parse(String json) {
        return JSON.parseObject(json, new TypeReference<HashSet<String>>(){});
    }

    @Override
    protected String toJson(Set<String> obj) {
        return JSON.toJSONString(obj);
    }
}
