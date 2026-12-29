package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.event.NodeEvent;
import com.ikas.ai.framework.event.listener.AlgorithmNodeLogListener;
import com.ikas.ai.framework.event.listener.NodeListener;
import com.ikas.ai.framework.exception.AlgorithmExecutionException;
import com.ikas.ai.framework.exception.HttpTimeoutException;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.flow.SubFlow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.model.NodePropertiesContainer;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.utils.CharacterReplaceUtils;
import com.ikas.ai.utils.FlowRestTemplateUtil;
import com.ikas.ai.utils.FlowUrlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.util.Base64Utils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Description: 算子节点抽象
 * @Author: qi.yilai
 * @Date: 2022/8/10 17:07
 * @Version: 1.0.0
 **/
@Slf4j
public abstract class AbstractAlgorithmNode<I, R> implements Node<R> {
    private static final String FLOW_ID = "flow_id";
    private static final String FLOW_INSTANCE_ID = "flow_instance_id";
    private static final String NODE_ID = "node_id";
    private static final String NODE_INSTANCE_ID = "node_instance_id";
    private static final String PARENT_NODE_INSTANCE_ID = "parent_node_instance_id";
    private static final String PROJECT_ID = "project_id";
    private static final String PREVIOUS_RESULT = "previous_data";
    private static final String PARAM_DATA = "param_data";
    private static final String CACHE = "cache";
    private static final String FLOW_EVENT_LOOP_TYPE = "flow_event_loop_type";
    private static final String FLOW_TYPE = "flow_type";
    private static final String APP_ID = "app_id";
    private static final String TENANT_ID = "tenant_id";
    private static final String PROP_EXPRESSIONS = "prop_expressions";

    protected static final String TABLE_INFO = "table_info";
    protected static final String COLUMN_INFO = "column_info";
    protected static final String TABLE_NAME = "table_name";
    protected static final String DATA_FRAME_NAME = "data_frame_name";
    protected static final String MODEL_PATH = "model_path";

    protected static final String RETURN_CODE_STDOUT_STDERR = "return_code_stdout_stderr";
    protected static final String ROUTES = "routes";
    protected static final String PROPS = "props";
    protected static final String SPEND = "spend";
    private static final String BASE64_PATTERN = "^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)?$";

    /**
     * spring retry
     */
    private static RetryTemplate retryTemplate = RetryTemplate.builder().maxAttempts(3)
            .exponentialBackoff(3000, 2, 60000)
            .retryOn(Exception.class).build();

    /**
     * 节点状态
     */
    private volatile AlgorithmNodeStatus status = AlgorithmNodeStatus.CREATED;
    /**
     * 事件监听器
     */
    private List<NodeListener> listeners = Lists.newArrayList();

    /**
     * 算法参数配置
     */
    protected Map<String, NodeConfig> nodeConfigMap;

    protected Converter<R, I> converter;

    private String name;

    private long nodeId;

    private long instanceId;

    /**
     * 子流程父节点 > 0, 主流程=-1
     */
    private long parentInstanceId;

    private Flow owner;

    protected ChainNode<I, R> ownerChainNode;

    private String remoteHost;

    protected R result;

    /**
     * 默认开启缓存
     */
    private Byte cache = 1;

    private String exception;

    private String warning;

    protected I previousResult;

    private JSONObject invokeParams;

    private List<String> propExpressions;

    /**
     * 存储前置节点产生流程参数
     */
    protected NodePropertiesContainer nodePropertiesContainer = new NodePropertiesContainer();

    /**
     * 流程参数
     */
    private JSONObject props = new JSONObject();

    private volatile long startTime;

    private volatile long endTime;

    public AbstractAlgorithmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Converter<R, I> converter, Map<String, NodeConfig> configMap) {
        this.name = name;
        this.nodeId = nodeId;
        this.instanceId = instanceId;
        this.remoteHost = remoteHost;
        this.owner = flow;
        this.converter = converter;
        listeners.add(new AlgorithmNodeLogListener());
        parentInstanceId = owner.getOwnerNodeInstanceId();
        nodeConfigMap = configMap;
        checkNodeConfig(configMap.values());
    }

    protected AbstractAlgorithmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Converter<R, I> converter, Map<String, NodeConfig> configMap, Consumer<Node> consumer) {
        this.name = name;
        this.nodeId = nodeId;
        this.instanceId = instanceId;
        this.remoteHost = remoteHost;
        this.owner = flow;
        this.converter = converter;
        listeners.add(new AlgorithmNodeLogListener());
        parentInstanceId = owner.getOwnerNodeInstanceId();
        consumer.accept(this);
        nodeConfigMap = configMap;
        checkNodeConfig(configMap.values());
    }

    private void checkNodeConfig(Collection<NodeConfig> configs) {
        Map<Long, NodeConfig> map = configs.stream().collect(Collectors.toMap(NodeConfig::getParamIndex, Function.identity()));
        Map<Long, String> configMap = nodeConfigs();
        configMap.forEach((index, paramName) -> {
            NodeConfig nodeConfig = map.get(index);
            if (Objects.isNull(nodeConfig) || !nodeConfig.getParamName().equals(paramName)) {
                throw new IllegalArgumentException(String.format("构造节点[%s], paramIndex=%d, paramName=%s 失败，参数位置 或 参数名称不合法", type().getNodeName(), index, paramName));
            }
        });
    }

    public void checkCache(){}

    public abstract Map<Long, String> nodeConfigs();

    @Override
    public synchronized boolean execute() {
        doReady();
        fireEvent(AlgorithmNodeStatus.READY, new JSONObject());
        startTime = System.currentTimeMillis();
        fireEvent(AlgorithmNodeStatus.STARTING, new JSONObject());
        try {
            return doExecute();
        } catch (Exception exception) {
            log.error("doExecute error", exception);
            this.exception = exception.getMessage();
            this.endTime = System.currentTimeMillis();
            fireEvent(AlgorithmNodeStatus.FAILURE, exception);
            return false;
        }
    }

    @Override
    public synchronized Map<FlowDirection, Boolean> finish(Integer statusCode, String message, String warning, R result) {
        endTime = System.currentTimeMillis();
        this.result = result;
        this.exception = message;
        this.warning = warning;
        if (result instanceof JSONObject && ((JSONObject) result).containsKey(PROPS)) {
            this.props = ((JSONObject) result).getJSONObject(PROPS);
        }

        if (statusCode == AlgorithmNodeStatus.SUCCESS.getStatus()) {
            fireEvent(AlgorithmNodeStatus.SUCCESS, result);
        } else {
            fireEvent(AlgorithmNodeStatus.FAILURE, message);
        }
        doFinish(result);
        return Maps.newHashMap();
    }

    public void fillPreviousResult(Node previous, R result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);;
        } else {
            previousResult = converter.concat(previousResult, result);
        }
        removeUselessProperties();
    }

    /**
     * 移除无用的属性
     */
    protected void removeUselessProperties() {
        // TABLE_INFO 对下一个节点入参无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(TABLE_INFO)) {
            ((JSONObject) previousResult).remove(TABLE_INFO);
        }
        // COLUMN_INFO 对下一个节点入参无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(COLUMN_INFO)) {
            ((JSONObject) previousResult).remove(COLUMN_INFO);
        }
        // RETURN_CODE_STDOUT_STDERR 对下一个节点毫无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(RETURN_CODE_STDOUT_STDERR)) {
            ((JSONObject) previousResult).remove(RETURN_CODE_STDOUT_STDERR);
        }
        // ROUTES 对下一个节点毫无意义
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(ROUTES)) {
            ((JSONObject) previousResult).remove(ROUTES);
        }
        if (previousResult instanceof JSONObject && ((JSONObject) previousResult).containsKey(SPEND)) {
            ((JSONObject) previousResult).remove(SPEND);
        }
    }

    public void fillPreviousResult(Node previous, R result, NodeLine nodeLine) {
        if (!result.getClass().isAssignableFrom(JSONObject.class)) {
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.putAll((JSONObject)result);

        // 处理数据或者模型
        FlowDirection lineType = nodeLine.getLineType();
        if (Objects.nonNull(lineType)) {
            handleLineType(lineType, jsonObject);
        }

        // 处理流出
        FlowDirection outFlowDirection = nodeLine.getOut();
        if (Objects.nonNull(outFlowDirection)) {
            previous.handlerOutFlowDirection(outFlowDirection, jsonObject);
        }

        // 处理流入
        FlowDirection inFlowDirection = nodeLine.getIn();
        if (Objects.nonNull(inFlowDirection)) {
            handlerInFlowDirection(inFlowDirection, jsonObject);
        }

        // 处理流程参数
        if (Objects.nonNull(inFlowDirection)) {
            fillPreviousProperties(previous, inFlowDirection, jsonObject);
        } else {
            fillPreviousProperties(previous, lineType, jsonObject);
        }

        // 处理nodeLine绑定值
        Object attachValue = nodeLine.getAttachValue();
        if (Objects.nonNull(attachValue)) {
            handlerNodeLineAttach(nodeLine, jsonObject);
        }

        fillPreviousResult(previous, (R)jsonObject);
    }

    public void handleLineType(FlowDirection lineType, JSONObject object) {
        if (lineType == FlowDirection.MODEL) {
            object.remove(TABLE_NAME);
            object.remove(DATA_FRAME_NAME);
        } else if (lineType == FlowDirection.DATA) {
            object.remove(MODEL_PATH);
        } else if (lineType == FlowDirection.R) {
            object.remove(MODEL_PATH);
            object.remove(TABLE_NAME);
            object.remove(DATA_FRAME_NAME);
        } else if (lineType == FlowDirection.P) {
            object.remove(MODEL_PATH);
            object.remove(TABLE_NAME);
            object.remove(DATA_FRAME_NAME);
        }
    }

    /**
     * 填充流程参数
     *
     * @param previous
     * @param flowDirection
     * @param jsonObject
     */
    private void fillPreviousProperties(Node previous, FlowDirection flowDirection, JSONObject jsonObject) {
        JSONObject previousPros = new JSONObject();
        previousPros.putAll(previous.props());
        JSONObject properties = (JSONObject)jsonObject.remove(PROPS);
        if (!CollectionUtils.isEmpty(properties)) {
            previousPros.putAll(properties);
        }
        if (flowDirection == FlowDirection.DATA) {
            nodePropertiesContainer.setD(previousPros);
        } else if (flowDirection == FlowDirection.MODEL) {
            nodePropertiesContainer.setM(previousPros);
        } else if (flowDirection == FlowDirection.R) {
            nodePropertiesContainer.setR(previousPros);
        } else if (flowDirection == FlowDirection.P) {
            nodePropertiesContainer.setP(previousPros);
        }

        if (FlowDirection.isInputDEnum(flowDirection)) {
            nodePropertiesContainer.putDataMap(flowDirection, previousPros);
        } else if (FlowDirection.isInputMEnum(flowDirection)) {
            nodePropertiesContainer.putModelMap(flowDirection, previousPros);
        } else if (FlowDirection.isInputREnum(flowDirection)) {
            nodePropertiesContainer.putResultMap(flowDirection, previousPros);
        } else if (FlowDirection.isInputLeftOrRightEnum(flowDirection)) {
            nodePropertiesContainer.putDataMap(flowDirection, previousPros);
        }
    }

    public abstract void doReady();

    /**
     * 初始化参数
     */
    public abstract void initParams(Map<String, NodeConfig> configMap);

    public boolean doExecute() throws AlgorithmExecutionException {
        Map<String, NodeConfig> replaceNodeConfigMap = replaceFlowProperty(nodeConfigMap);
        initParams(replaceNodeConfigMap);
        JSONObject result = invokeAlgorithm();
        fireEvent(AlgorithmNodeStatus.INVOKED, result);
        return true;
    }

    public abstract void doFinish(R result);

    public abstract String contextUrl();

    public abstract Map<String, Object> params();

    private NodeEvent createNodeEvent(AlgorithmNodeStatus status, Object target) {
        NodeEvent nodeEvent = new NodeEvent();
        nodeEvent.setTarget(target);
        nodeEvent.setStatus(status);
        nodeEvent.setNow(System.currentTimeMillis());
        nodeEvent.setOwner(this);
        return nodeEvent;
    }

    @Override
    public AlgorithmNodeStatus status() {
        return status;
    }

    /**
     * 触发事件
     *
     * @param status
     * @param target
     */
    protected synchronized void fireEvent(AlgorithmNodeStatus status, Object target) {
        this.status = status;
        NodeEvent nodeEvent = createNodeEvent(status, target);
        this.listeners.forEach(nodeListener -> {
            try {
                long start = System.currentTimeMillis();
                nodeListener.fireEvent(nodeEvent);
                long end = System.currentTimeMillis();
                long spendTime = end - start;
                if (spendTime > 100) {
                    log.warn("node[{}], event[{}] fire event spend={}", getClass().getSimpleName(), nodeListener.getClass().getSimpleName(), spendTime);
                }
            } catch (Exception exception) {
                log.error("fire event error", exception);
            }
        });
    }

    protected JSONObject invokeAlgorithm() throws AlgorithmExecutionException {
        JSONObject body = new JSONObject();
        body.put(PROJECT_ID, projectId());
        body.put(FLOW_ID, flowId());
        body.put(FLOW_INSTANCE_ID, flowInstanceId());
        body.put(NODE_ID, nodeId());
        body.put(NODE_INSTANCE_ID, instanceId());
        body.put(PARENT_NODE_INSTANCE_ID, parentInstanceId());
        body.put(FLOW_EVENT_LOOP_TYPE, owner.getFlowEventLoop().type().getType());
        body.put(FLOW_TYPE, getParentFlow().type().name());
        body.put(CACHE, cache);
        body.put(APP_ID, owner.appId());
        body.put(TENANT_ID, owner.tenantId());
        if (Objects.nonNull(previousResult) && !previousResult.getClass().isAssignableFrom(Void.class)) {
            body.put(PREVIOUS_RESULT, previousResult);
        } else {
            body.put(PREVIOUS_RESULT, new JSONObject());
        }
        body.put(PARAM_DATA, params());
        JSONObject propsJSONObject = new JSONObject();
        propsJSONObject.putAll(props);
        body.put(PROPS, propsJSONObject);
        body.put(PROP_EXPRESSIONS, propExpressions);
        invokeParams = body;
        log.info("invoke algorithm[{}]，params：{}", type().getNodeName(), body.toJSONString());
        try {
            long start = System.currentTimeMillis();
            // 网络调用超时、或者调用异常，直接重试
            ResponseEntity<JSONObject> jsonObjectHttpEntity = retryTemplate.execute((RetryCallback<ResponseEntity<JSONObject>, Exception>) ctx -> {
                log.info("url:{}，body：{}", FlowUrlUtils.getFlowUrl(remoteHost, contextUrl()), body.toJSONString());
                ResponseEntity<JSONObject> responseEntity = FlowRestTemplateUtil.post(FlowUrlUtils.getFlowUrl(remoteHost, contextUrl()), body, JSONObject.class);
                if (responseEntity.getStatusCode() == HttpStatus.REQUEST_TIMEOUT ||
                        responseEntity.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT ||
                        responseEntity.getStatusCode() == HttpStatus.BAD_GATEWAY ||
                        responseEntity.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                    log.info("请求超时，{}, statusCode={}", JSON.toJSON(responseEntity), responseEntity.getStatusCode());
                    throw new HttpTimeoutException("请求超时");
                }
                return responseEntity;
            });
            if (jsonObjectHttpEntity.getStatusCode() != HttpStatus.OK) {
                log.error("执行算法api失败, cause={}", jsonObjectHttpEntity.getBody().toJSONString());
                throw new AlgorithmExecutionException(jsonObjectHttpEntity.getBody().toJSONString());
            }
            long endTime = System.currentTimeMillis();
            log.info("flowInstanceId = {}, nodeInstanceId = {},algorithmNode = {} invoked success, spendTime={}", flowInstanceId(), instanceId(), type().getNodeName(), (endTime - start));
            return jsonObjectHttpEntity.getBody();
        } catch (Exception exception) {
            throw  new AlgorithmExecutionException("调用算法失败, exception=" + exception.getMessage());
        }
    }

    /**
     * 流程参数替换组件遍历
     *
     * @param nodeConfigMap
     * @return
     */
    protected Map<String, NodeConfig> replaceFlowProperty(Map<String, NodeConfig> nodeConfigMap) {
        Map<String, Object> allProps = Maps.newHashMap();
        allProps.putAll(owner.globalProperties());
        allProps.putAll(nodePropertiesContainer.getProperties());
        this.props = new JSONObject(allProps);

        Map<String, NodeConfig> replaceNodeConfigMap = Maps.newHashMap();
        nodeConfigMap.entrySet().forEach(entry -> {
            NodeConfig nodeConfig = entry.getValue();
            String paramValue = nodeConfig.getParamValue();

            NodeConfig newNodeConfig = new NodeConfig();
            newNodeConfig.setParamIndex(nodeConfig.getParamIndex());
            newNodeConfig.setParamName(nodeConfig.getParamName());

            String resolvedString = CharacterReplaceUtils.resolvePlaceholders(paramValue, allProps);
            if (isBase64(paramValue)) {
                String decodedString = new String(Base64Utils.decodeFromString(paramValue));
                if (StringUtils.equals(paramValue, Base64Utils.encodeToString(decodedString.getBytes()))) {
                    String originalString = CharacterReplaceUtils.resolvePlaceholders(decodedString, allProps);
                    resolvedString = Base64Utils.encodeToString(originalString.getBytes());
                }
            }
            newNodeConfig.setParamValue(resolvedString);
            replaceNodeConfigMap.put(entry.getKey(), newNodeConfig);
        });
        return replaceNodeConfigMap;
    }

    public boolean isBase64(String str) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        str = str.trim();
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        Pattern pattern = Pattern.compile(BASE64_PATTERN);
        return pattern.matcher(str).matches();
    }

    /**
     * 有可能是子流程
     *
     * @return
     */
    private Flow getParentFlow() {
        Flow parentFlow = this.owner;
        while(parentFlow instanceof SubFlow) {
            parentFlow = ((SubFlow) parentFlow).getOwner();
        }
        return parentFlow;
    }

    public long hasExecutedTime() {
        return System.currentTimeMillis() - startTime;
    }


    public void addListener(NodeListener nodeListener) {
        if (!listeners.contains(nodeListener)) {
            this.listeners.add(nodeListener);
        }
    }

    @Override
    public long flowId() {
        return owner.getFlowId();
    }

    @Override
    public long flowInstanceId() {
        return owner.getInstanceId();
    }

    @Override
    public long startTime() {
        return startTime;
    }

    @Override
    public long endTime() {
        return endTime;
    }

    @Override
    public long projectId() {
        return owner.getProjectId();
    }

    @Override
    public long nodeId() {
        return nodeId;
    }

    @Override
    public long instanceId() {
        return instanceId;
    }

    @Override
    public long parentInstanceId() {
        return parentInstanceId;
    }

    @Override
    public R result() {
        return result;
    }

    public I previousResult() {
        return this.previousResult;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public JSONObject invokeParams() {
        return invokeParams;
    }

    @Override
    public Collection<String> resultCollections() {
        if (Objects.isNull(result)) {
            return Lists.newArrayList();
        }
        if (result instanceof JSONObject) {
            String tableName = ((JSONObject) result).getString(TABLE_NAME);
            if (StringUtils.isNotEmpty(TABLE_NAME)) {
                return Lists.newArrayList(tableName);
            }
        }
        return Lists.newArrayList();
    }

    @Override
    public String exception() {
        return exception;
    }

    @Override
    public String waring() {
        return warning;
    }

    @Override
    public void setPreviousResult(R result) {
        this.previousResult = converter.convert(result);;
    }

    @Override
    public void setResult(R result) {
        this.result = result;
    }

    @Override
    public void setStatus(AlgorithmNodeStatus status) {
        this.status = status;
    }

    @Override
    public Byte cache() {
        return cache;
    }

    @Override
    public void setCache(Byte cache) {
        this.cache = cache;
    }

    @Override
    public void setOwnerChainNode(ChainNode chainNode) {
        this.ownerChainNode = chainNode;
    }

    @Override
    public void setPropExpressions(List<String> propExpressions) {
        if (CollectionUtils.isEmpty(propExpressions)) {
            this.propExpressions = Collections.emptyList();
        } else {
            this.propExpressions = propExpressions;
        }
    }

    @Override
    public JSONObject props() {
        return props;
    }

    @Override
    public void setProps(JSONObject props) {
        this.props = props;
    }

    @Override
    public void clear() {
        fireEvent(AlgorithmNodeStatus.CREATED, new JSONObject());
        result = null;
        exception = null;
        warning = null;
        previousResult = null;
        invokeParams = null;
        startTime = 0;
        endTime = 0;
        nodePropertiesContainer.clear();
        props.clear();
    }

    /**
     * 循环子流程只清理部分数据
     */
    protected void clearFroLoopStart() {
        fireEvent(AlgorithmNodeStatus.CREATED, new JSONObject());
        result = null;
        exception = null;
        warning = null;
        invokeParams = null;
        startTime = 0;
        endTime = 0;
        nodePropertiesContainer.clearP();
        props.clear();
    }

    @Override
    public void setNodePropertiesContainer(NodePropertiesContainer nodePropertiesContainer) {
        this.nodePropertiesContainer = nodePropertiesContainer;
    }

    @Override
    public NodePropertiesContainer getNodePropertiesContainer() {
        return nodePropertiesContainer;
    }

    @Override
    public Flow owner() {
        return owner;
    }

    @Override
    public void updateNodePropertiesContainer(JSONObject props) {
        nodePropertiesContainer.updateNodePropertiesContainer(props);
    }

    @Override
    public JSONObject getNodeSnapshot() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", name());
        jsonObject.put("type", type().getCode());
        jsonObject.put("nodeId", nodeId());
        jsonObject.put("projectId", projectId());
        jsonObject.put("flowId", flowId());
        jsonObject.put("instanceId", flowInstanceId());
        jsonObject.put("parentInstanceId", parentInstanceId());
        jsonObject.put("invokeParams", Objects.isNull(invokeParams) ? "none" : invokeParams.toJSONString());
        jsonObject.put("cache", cache);
        jsonObject.put("nodeConfigMap", Objects.isNull(nodeConfigMap) ? "none" : JSON.toJSONString(nodeConfigMap));
        jsonObject.put("result", Objects.isNull(result) ? "noe" : JSON.toJSON(result));
        jsonObject.put("status", status().getCode());
        jsonObject.put("startTime", startTime());
        jsonObject.put("endTime", endTime());
        jsonObject.put("exception", StringUtils.isEmpty(exception()) ? "none" : exception());
        jsonObject.put("warning", StringUtils.isEmpty(waring()) ? "none" : waring());
        jsonObject.put("props", props().toJSONString());
        jsonObject.put("propExpressions", CollectionUtil.isEmpty(propExpressions) ? "none" : JSONObject.toJSONString(propExpressions));
        jsonObject.put("算法执行前流程参数", nodePropertiesContainer.getProperties());
        return jsonObject;
    }
}
