package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DistributedSparkSqlNode extends AbstractAlgorithmNode<JSONObject, JSONObject>{

    private static final String CONTEXT_URL = "/api/algorithm/data/spark_sql";
    private static final String DF_TABLE_RENAME_DICT = "df_table_rename_dict";
    private static final String SQL_STATEMENT = "sql_statement";
    private static final String INPUT_PARAMS = "input_params";

    private JSONObject dfTableRenameDict;
    private String sqlStatement;

    public DistributedSparkSqlNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.DISTRIBUTED_SPARK_SQL;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long,String> map = Maps.newHashMap();
        map.put(1l,DF_TABLE_RENAME_DICT);
        map.put(2l,SQL_STATEMENT);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.dfTableRenameDict = JSONObject.parseObject(configMap.get(DF_TABLE_RENAME_DICT).getParamValue());
        this.sqlStatement = configMap.get(SQL_STATEMENT).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        HashMap<String,Object> map = Maps.newHashMap();
        map.put(DF_TABLE_RENAME_DICT,this.dfTableRenameDict);
        map.put(SQL_STATEMENT,this.sqlStatement);
        return map;
    }

    @Override
    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);;
        } else {
            JSONObject oldInputParams = (JSONObject) previousResult.remove(INPUT_PARAMS);
            if (Objects.isNull(oldInputParams)) {
                oldInputParams = new JSONObject();
            }
            JSONObject newInputParams = (JSONObject) result.remove(INPUT_PARAMS);
            if (Objects.nonNull(newInputParams)) {
                oldInputParams.putAll(newInputParams);
            }

            previousResult = converter.concat(previousResult, result);
            previousResult.put(INPUT_PARAMS, oldInputParams);
        }
        removeUselessProperties();
    }

    /**
     *  1：DF1 ~ DF100 最多100个数据集作为入参
     *  2：M1 ~ M100 最多100个模型作为入参
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        String tableName = (String)jsonObject.remove(TABLE_NAME);
        String dataFrameName = (String)jsonObject.remove(DATA_FRAME_NAME);
        String modelPath = (String)jsonObject.remove(MODEL_PATH);

        // python扩展编程输入数据集
        if (FlowDirection.isInputDEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForD(inFlowDirection, jsonObject, tableName, dataFrameName);
        } else if (FlowDirection.isInputMEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForM(inFlowDirection, jsonObject, modelPath);
        }
    }
}
