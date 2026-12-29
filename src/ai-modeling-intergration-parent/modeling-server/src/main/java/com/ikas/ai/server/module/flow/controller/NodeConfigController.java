package com.ikas.ai.server.module.flow.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.enums.DatePatternEnum;
import com.ikas.ai.enums.DateTimePatternEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.*;
import com.ikas.ai.server.module.flow.model.IntelligentMatchParam;
import com.ikas.ai.server.module.flow.service.NodeConfigFunctionService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 建模中心-建模平台-节点配置相关操作
 *
 * @Author: qi.yilai
 * @Date: 2022/11/3 11:13
 * @Version: 1.0.0
 **/
@RestController
@RequestMapping("/nodeConfig")
public class NodeConfigController {

    @Autowired
    private NodeConfigFunctionService nodeConfigFunctionService;

    /**
     * 数据源支持的类型列表
     *
     * @return
     */
    @PostMapping("/common/dataType")
    public JsonResult dataType() {
        DataTypeEnum[] types = DataTypeEnum.values();
        List<String> list = Arrays.asList(types).stream().filter(d -> d != DataTypeEnum.NONE).map(DataTypeEnum::getCode).collect(Collectors.toList());
        return JsonResult.ok(list);
    }

    /**
     * 获取所有的支持的日期格式
     *
     * @return
     */
    @PostMapping("/common/datePattern")
    public JsonResult datePattern() {
        DatePatternEnum[] patterns = DatePatternEnum.values();
        List<String> list = Arrays.asList(patterns).stream().map(DatePatternEnum::getPattern).collect(Collectors.toList());
        return JsonResult.ok(list);
    }

    /**
     * 获取所有的支持的时间格式
     *
     * @return
     */
    @PostMapping("/common/dateTimePattern")
    public JsonResult timestampPattern() {
        DateTimePatternEnum[] patterns = DateTimePatternEnum.values();
        List<String> list = Arrays.asList(patterns).stream().map(DateTimePatternEnum::getPattern).collect(Collectors.toList());
        return JsonResult.ok(list);
    }

    /**
     * kafka连接测试
     *
     * @return
     */
    @PostMapping("/kafka/testKafkaConnect")
    public JsonResult testKafkaConnect(@RequestBody KafkaCfgDTO kafkaCfgDTO) {
        return JsonResult.ok(nodeConfigFunctionService.connectKafka(kafkaCfgDTO));
    }

    /**
     * 获取kafka一行数据
     *
     * @return
     */
    @PostMapping("/kafka/peekKafkaData")
    public JsonResult peekKafkaData(@RequestBody KafkaCfgDTO kafkaCfgDTO) {
        return JsonResult.ok(nodeConfigFunctionService.peekDataFromKafka(kafkaCfgDTO));
    }

    /**
     * 测试doris连接
     *
     * @return
     */
    @PostMapping("/doris/testDorisConnect")
    public JsonResult testDorisConnect(@RequestBody DorisCfgDTO dorisCfgDTO) {
        return JsonResult.ok(nodeConfigFunctionService.peekDataFromDoris(dorisCfgDTO));
    }

    /**
     * 过滤列, 验证是否符合通配符（变量设定）
     *
     * @return
     */
    @PostMapping("/variableset/testWildCard")
    public JsonResult testWildCard(@RequestBody JSONObject body) {
        List<String> columns = body.getObject("columns", List.class);
        String wildcard = body.getString("wildcard");
        Boolean caseSensitive = body.getBoolean("caseSensitive");
        return JsonResult.ok(nodeConfigFunctionService.testWildCard(columns, wildcard, caseSensitive));
    }

    /**
     * 过滤列, 验证是否符合正则表达式（变量设定）
     *
     * @return
     */
    @PostMapping("/variableset/testRegex")
    public JsonResult testRegex(@RequestBody JSONObject body) {
        List<String> columns = body.getObject("columns", List.class);
        String regex = body.getString("regex");
        Boolean caseSensitive = body.getBoolean("caseSensitive");
        return JsonResult.ok(nodeConfigFunctionService.testRegex(columns, regex, caseSensitive));
    }

    /**
     * 将表连接关系翻译成sql语句 (多输入横向合并)
     *
     * @param body
     * @return
     */
    @PostMapping("/horizontalMerge/translate")
    public JsonResult translate(@RequestBody JSONObject body) {
        return JsonResult.ok(nodeConfigFunctionService.translate(body));
    }


    /**
     * 公式计算验证表达式是否合法
     *
     * @param expression（base64编码）
     * @return
     */
    @PostMapping("/formulaCalculate/validSparkExpression")
    public JsonResult validSparkExpression(@RequestBody ExpressionDTO expression) {
        nodeConfigFunctionService.replaceExpression(expression);
        Map<String, Object> result = Maps.newHashMap();
        BinaryTuple binaryTuple = nodeConfigFunctionService.validSparkExpression(expression.getExpression());
        result.put("valid", binaryTuple.getData1());
        result.put("errMsg", binaryTuple.getData2());

        // 尝试模拟计算
        List<JSONObject> list = nodeConfigFunctionService.mockCalculate(Lists.newArrayList(expression.getExpression()));
        if (!CollectionUtils.isEmpty(list)) {
            JSONObject object = list.get(0);
            if (!object.getBoolean("status")) {
                result.put("warning", object.getString("msg"));
            } else {
                result.put("warning", "");
            }
        }
        return JsonResult.ok(result);
    }

    /**
     * 公式计算验证表达式是否合法
     *
     * @param expressionsDTO（base64编码）
     * @return
     */
    @PostMapping("/formulaCalculate/validSparkExpressions")
    public JsonResult validSparkExpressions(@RequestBody ExpressionsDTO expressionsDTO) {
        nodeConfigFunctionService.replaceExpression(expressionsDTO);
        JSONArray array = new JSONArray();
        expressionsDTO.getExpressions().forEach(expression -> {
            JSONObject result = new JSONObject();
            BinaryTuple binaryTuple = nodeConfigFunctionService.validSparkExpression(expression);
            result.put("valid", binaryTuple.getData1());
            result.put("errMsg", binaryTuple.getData2());
            result.put("warning", null);
            array.add(result);
        });

        // 尝试模拟计算
        List<JSONObject> list = nodeConfigFunctionService.mockCalculate(expressionsDTO.getExpressions());
        if (!CollectionUtils.isEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                JSONObject object = list.get(i);
                JSONObject tmp = array.getJSONObject(i);
                if (!object.getBoolean("status")) {
                    tmp.put("warning", object.getString("msg"));
                } else {
                    tmp.put("warning", "");
                }
            }
        }
        return JsonResult.ok(array);
    }

    /**
     * 条件判断验证表达式是否合法
     *
     * @param expressionsDTO（base64编码）
     * @return
     */
    @PostMapping("/predict/validSparkExpressionsForPredict")
    public JsonResult validSparkExpressionsForPredict(@RequestBody ExpressionsDTO expressionsDTO) {
        nodeConfigFunctionService.replaceExpression(expressionsDTO);
        JSONArray array = new JSONArray();
        expressionsDTO.getExpressions().forEach(expression -> {
            JSONObject result = new JSONObject();
            BinaryTuple binaryTuple = nodeConfigFunctionService.validSparkExpression(expression);
            result.put("valid", binaryTuple.getData1());
            result.put("errMsg", binaryTuple.getData2());
            result.put("warning", null);
            array.add(result);
        });

        // 尝试模拟计算
        List<JSONObject> list = nodeConfigFunctionService.mockCalculateForPredict(expressionsDTO.getExpressions());
        if (!CollectionUtils.isEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                JSONObject object = list.get(i);
                JSONObject tmp = array.getJSONObject(i);
                if (!object.getBoolean("status")) {
                    tmp.put("warning", object.getString("msg"));
                } else {
                    tmp.put("warning", "");
                }
            }
        }
        return JsonResult.ok(array);
    }

    /**
     * 测试数据源
     *
     * @return
     */
    @PostMapping("/dataSource/testDataSource")
    public JsonResult testDataSource(@RequestBody DataSourceQueryDataDTO dataSourceQueryDataDTO) {
        return JsonResult.ok(nodeConfigFunctionService.testDataSource(dataSourceQueryDataDTO));
    }

    /**
     * 时序数据源输出组件-获取超级表
     *
     * @param config
     * @return
     */
    @PostMapping("/dataSource/getTdEngineSuperTableNames")
    public JsonResult getTdEngineSuperTableNames(@RequestBody JSONObject config) {
        return JsonResult.ok(nodeConfigFunctionService.getTdEngineSuperTableNames(config));
    }

    /**
     * 时序数据源输出组件-根据超级表查询时间列
     *
     * @param config
     * @param superTableName
     * @return
     */
    @PostMapping("/dataSource/getTdEngineSuperTableTimeColumn/{superTableName}")
    public JsonResult getTdEngineSuperTableTimeColumn(@RequestBody JSONObject config, @PathVariable("superTableName") String superTableName) {
        return JsonResult.ok(nodeConfigFunctionService.getTdEngineSuperTableTimeColumn(config, superTableName));
    }

    /**
     * 时序数据源输出组件-根据超级表获得字表列表
     *
     * @param config
     * @param superTableName
     * @return
     */
    @PostMapping("/dataSource/getTdEngineSubTableNames/{superTableName}")
    public JsonResult getTdEngineSubTableNames(@RequestBody JSONObject config, @PathVariable("superTableName") String superTableName) {
        return JsonResult.ok(nodeConfigFunctionService.getTdEngineSubTableNames(config, superTableName));
    }

    /**
     * 根据超级表获取的tag标签
     *
     * @return
     */
    @PostMapping("/dataSource/getTdEngineTagsBySuperTable/{superTableName}")
    public JsonResult getTdEngineTagsBySuperTable(@RequestBody JSONObject config, @PathVariable("superTableName") String superTableName) {
        return JsonResult.ok(nodeConfigFunctionService.getTdEngineTagsBySuperTable(config, superTableName));
    }


    /**
     * TdEngine智能匹配
     *
     * @return JsonResult
     */
    @PostMapping("/dataSource/getTdEngineIntelligentMatch/{superTableName}")
    public JsonResult getTdEngineIntelligentMatch(@RequestBody IntelligentMatchParam param, @PathVariable("superTableName") String superTableName) {
        JSONObject config = param.getConfig();
        String tagName = param.getTagName();
        List<String> fieldNames = param.getFieldNames();
        return JsonResult.ok(nodeConfigFunctionService.getTdEngineIntelligentMatch(config, superTableName, tagName, fieldNames));
    }

}
