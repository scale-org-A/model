package com.ikas.ai.server.module.flow.listener;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.format.FastDateFormat;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.event.NodeEvent;
import com.ikas.ai.framework.event.listener.NodeListener;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.server.module.flow.dao.ModelFileDao;
import com.ikas.ai.server.module.flow.dao.ModelProcDefDao;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeDao;
import com.ikas.ai.server.module.flow.dao.NodeConfigDao;
import com.ikas.ai.server.module.flow.model.*;
import com.ikas.ai.server.module.flow.service.ModelProcNodeExecService;
import com.ikas.ai.server.module.model.dao.ModelDao;
import com.ikas.ai.server.module.model.model.entity.Model;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * @Description: 算法节点改变的listener
 * @Author: qi.yilai
 * @Date: 2022/8/17 17:02
 * @Version: 1.0.0
 **/
@Component
@Slf4j
@Data
public class NodeChangedListener implements NodeListener {

    private static final String TRAIN_TABLE = "train_table";
    private static final String TEST_TABLE = "test_table";
    private static final String SCORE_TABLE_NAME = "score_table_name";
    private static final String MODEL_PATH = "model_path";
    private static final String TABLE_INFO = "table_info";
    private static final String COLUMN_INFO = "column_info";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    private static final String ROUTES = "routes";

    @Autowired
    private ModelProcNodeExecService modelProcNodeExecService;

    @Autowired
    private ModelDao modelDao;

    @Autowired
    private ModelProcNodeDao modelProcNodeDao;

    @Autowired
    private ModelProcDefDao modelProcDefDao;
    @Autowired
    private NodeConfigDao nodeConfigDao;
    @Autowired
    private ModelFileDao modelFileDao;


    @Override
    public boolean fireEvent(NodeEvent event) {
        AlgorithmNodeStatus status = event.getStatus();
        Node node = event.getOwner();

        ModelProcNodeExec modelProcNodeExec = new ModelProcNodeExec();
        modelProcNodeExec.setId(node.instanceId());
        modelProcNodeExec.setStatus(status.getStatus());

        switch (status) {
            case CREATED:
            case READY:
                break;
            case STARTING:
                modelProcNodeExec.setStartTime(new Date(node.startTime()));
                if (node instanceof AbstractAlgorithmNode) {
                    Object previousResult = ((AbstractAlgorithmNode) node).previousResult();
                    if (Objects.nonNull(previousResult) && previousResult instanceof JSONObject) {
                        modelProcNodeExec.setInputData(previousResult.toString());
                    }
                }
                break;
            case INVOKED:
                break;
            case SUCCESS:
                modelProcNodeExec.setResult(JSON.toJSONString(node.result()));
                parseResultAndSaveModel(node, modelProcNodeExec.getId());
                modelProcNodeExec.setEndTime(new Date(node.endTime()));
                modelProcNodeExec.setResultCollections(StringUtils.join(node.resultCollections(), ","));
                Object result = node.result();
                if (Objects.nonNull(result) && result instanceof JSONObject) {
                    JSONObject jsonObject = (JSONObject) result;
                    modelProcNodeExec.setOutputData(jsonObject.toJSONString());
                    if (jsonObject.containsKey(TABLE_INFO)) {
                        modelProcNodeExec.setCollectionColumnMap(jsonObject.getJSONObject(TABLE_INFO).toJSONString());
                    }
                    if (jsonObject.containsKey(COLUMN_INFO)) {
                        modelProcNodeExec.setColumnType(jsonObject.getJSONObject(COLUMN_INFO).toJSONString());
                    }
                    if (jsonObject.containsKey(ROUTES)) {
                        modelProcNodeExec.setRoutes(jsonObject.getJSONObject(ROUTES).toJSONString());
                    }
                }
                modelProcNodeExec.setProps(node.props().toJSONString());
                break;
            case FAILURE:
                if (node instanceof AbstractAlgorithmNode) {
                    Object previousResult = ((AbstractAlgorithmNode) node).previousResult();
                    if (Objects.nonNull(previousResult) && previousResult instanceof JSONObject) {
                        modelProcNodeExec.setInputData(previousResult.toString());
                    }
                }
                modelProcNodeExec.setExceptionMsg(node.exception());
                modelProcNodeExec.setEndTime(new Date(node.endTime()));
                modelProcNodeExec.setResult(Objects.nonNull(node.result()) ? JSON.toJSONString(node.result()) : null);
                break;
            default:
                log.error("NodeChangedListener event type error[{}]", status);
                return false;
        }
        modelProcNodeExecService.updateById(modelProcNodeExec);
        return true;
    }

    /**
     * 保存生成的模型文件
     *
     * @param node
     * @param modelProcNodeExecId
     */
    private void parseResultAndSaveModel(Node node, Long modelProcNodeExecId) {
        String result = JSON.toJSONString(node.result());
        if (StringUtils.isNotBlank(result) && result.contains(MODEL_PATH)) {
            try {
                ModelProcNodeExec modelProcNodeExec = modelProcNodeExecService.getById(modelProcNodeExecId);
                ModelProcDef modelProcDef = modelProcDefDao.selectById(modelProcNodeExec.getModelProcDefId());

                log.info("流程实例:{}", JSON.toJSONString(modelProcNodeExecService));
                JSONObject jsonObject = JSON.parseObject(result);
                String filePath = jsonObject.getString(MODEL_PATH);
                Model model = new Model();
                model.setName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyy-MM-dd-HH-mm-ss-SSS")));
                model.setFilePath(filePath);
                model.setFileName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyyMMddHHmmssSSS")));
                model.setCreateTime(new Date());
                model.setUpdateTime(new Date());
                model.setCreateBy(modelProcDef.getCreator());
                model.setTenantId(modelProcDef.getTenantId());
                model.setModelProcDefId(modelProcNodeExec.getModelProcDefId());
                model.setModelProcInstanceId(modelProcNodeExec.getModelProcInstanceId());
                model.setModelProcNodeId(modelProcNodeExec.getModelProcNodeId());
                model.setType(2);
                model.setModelSource(-1);
                ModelProcNode modelProcNode = modelProcNodeDao.selectById(modelProcNodeExec.getModelProcNodeId());
                model.setModelProcNodeName(Objects.nonNull(modelProcNode) ? modelProcNode.getName() : "");
                model.setModelProjectId(node.projectId());
                modelDao.insert(model);

                //类型为模型存储
                if (NodeType.MODEL_STORE.getCode().equals(modelProcNode.getModelProcNodeTypeName())) {
                    saveModelFile(modelProcNodeExec, model);
                }
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    private void saveModelFile(ModelProcNodeExec modelProcNodeExec, Model model) {
        LambdaQueryWrapper<NodeConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NodeConfig::getParamName, MODEL_FILENAME_PREFIX)
                .eq(NodeConfig::getModelProcNodeId, modelProcNodeExec.getModelProcNodeId())
                .eq(NodeConfig::getModelProcDefId, modelProcNodeExec.getModelProcDefId());
        NodeConfig nodeConfig = nodeConfigDao.selectOne(queryWrapper);
        ModelFile modelFile = new ModelFile();
        modelFile.setFolderName(Objects.nonNull(nodeConfig) ? nodeConfig.getParamValue() : model.getModelProcNodeName());
        modelFile.setFilePath(model.getFilePath());
        modelFile.setFileName(model.getName());
        modelFile.setType(2);
        modelFile.setModelProjectId(model.getModelProjectId());
        modelFile.setModelProcDefId(model.getModelProcDefId());
        modelFile.setModelProcInstanceId(model.getModelProcInstanceId());
        modelFile.setModelProcNodeId(model.getModelProcNodeId());
        modelFile.setModelId(model.getId());
        modelFile.setCreateTime(new Date());
        modelFile.setUpdateTime(new Date());
        modelFileDao.insert(modelFile);
    }
}
