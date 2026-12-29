package com.kias.ai.flow;

import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.ikas.ai.framework.flow.http.HttpInvoker;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.util.ArrayList;

/**
 * @Description: 测试invoker
 * @Author: qi.yilai
 * @Date: 2022/10/21 17:03
 * @Version: 1.0.0
 **/
@Slf4j
public class InvokerTest {

    @Test
    public void testListInvoker() {
        ArrayListInvoker arrayListInvoker = new ArrayListInvoker();
        ArrayList<Integer> list = arrayListInvoker.convert(new JSONArray(Lists.newArrayList(1, 9, 3)));
        System.out.println(list);

        BooleanInvoker booleanInvoker = new BooleanInvoker();
        Boolean flag = booleanInvoker.convert(false);
        System.out.println(flag);
    }

    private class ArrayListInvoker implements HttpInvoker<ArrayList<Integer>> {

        @Override
        public String requestUrl() {
            return null;
        }
    }

    private class BooleanInvoker implements HttpInvoker<Boolean> {

        @Override
        public String requestUrl() {
            return null;
        }
    }
}
