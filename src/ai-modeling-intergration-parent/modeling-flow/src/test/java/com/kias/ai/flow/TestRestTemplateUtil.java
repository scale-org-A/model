package com.kias.ai.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.utils.FlowRestTemplateUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.http.HttpHeaders;

import java.util.Map;

/**
 * @Description: 测试FlowTemplateUtil
 * @Author: qi.yilai
 * @Date: 2022/12/28 16:34
 * @Version: 1.0.0
 **/
@Slf4j
public class TestRestTemplateUtil {

    @Test
    public void testGetRealUrl1() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("100"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl2() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("101"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl3() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        JSONObject body = new JSONObject();
        body.put("flow_id", 101);
        body.put("project_1", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, body, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl4() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow";
        JSONObject body = new JSONObject();
        body.put("flow_id", 101);
        body.put("project_1", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, body, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl5() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}";
        Map<String, Object> uriVariableMap = Maps.newHashMap();
        uriVariableMap.put("1", 101);
        uriVariableMap.put("2", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, null, uriVariableMap, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl6() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}";
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, null, null, "100", 1);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl7() {
        String url = "http://192.168.11.138:5000/api/flow?flow_id={1}&project_id={2}";
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, null, null, "100", 1);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl8() {
        for (int i = 0; i < 10; i++) {
            String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&weight=%7B%22192.168.11.138%3A5000%22%3A1%2C%22192.168.11.139%3A5000%22%3A2%7D";
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.put("flow_id", Lists.newArrayList("101"));
            httpHeaders.put("project_1", Lists.newArrayList("1"));
            String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
            log.info("realUrl = {}", realUrl);
        }
    }

    @Test
    public void testGetRealUrl9() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&weight=%7B%22192.168.11.138%3A5000%22%3A1%2C%22192.168.11.139%3A5000%22%3A2%7D";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("102"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl10() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&weight=%7B%22192.168.11.138%3A5000%22%3A1%2C%22192.168.11.139%3A5000%22%3A2%7D";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("103"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl11() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        JSONObject body = new JSONObject();
        body.put("flow_id", 101);
        body.put("app_id", 1);
        body.put("project_1", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, body, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl12() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        JSONObject body = new JSONObject();
        body.put("flow_id", 101);
        body.put("app_id", 2);
        body.put("project_1", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, body, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl13() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("100"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        httpHeaders.put("app_id", Lists.newArrayList("1"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl14() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("100"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        httpHeaders.put("app_id", Lists.newArrayList("2"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl15() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&app_id={3}";
        Map<String, Object> uriVariableMap = Maps.newHashMap();
        uriVariableMap.put("1", 101);
        uriVariableMap.put("2", 1);
        uriVariableMap.put("3", 1);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, null, uriVariableMap, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl16() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&app_id={3}";
        Map<String, Object> uriVariableMap = Maps.newHashMap();
        uriVariableMap.put("1", 101);
        uriVariableMap.put("2", 1);
        uriVariableMap.put("3", -18);
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, null, null, uriVariableMap, null);
        log.info("realUrl = {}", realUrl);
    }

    @Test
    public void testGetRealUrl17() {
        String url = "http://192.168.11.138:5000,192.168.11.139:5000/api/flow?flow_id={1}&project_id={2}&weight=%7B%22192.168.11.138%3A5000%22%3A1%2C%22192.168.11.139%3A5000%22%3A2%7D";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.put("flow_id", Lists.newArrayList("106"));
        httpHeaders.put("project_1", Lists.newArrayList("1"));
        httpHeaders.put("app_id", Lists.newArrayList("-9"));
        String realUrl = FlowRestTemplateUtil.getRealUrl(url, httpHeaders, null, null, null);
        log.info("realUrl = {}", realUrl);
    }
}
