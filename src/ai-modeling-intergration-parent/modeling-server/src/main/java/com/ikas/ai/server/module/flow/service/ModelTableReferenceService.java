package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.clearspring.analytics.util.Lists;
import com.ikas.ai.server.module.flow.dao.ModelTableReferenceDao;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelTableReference;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 数据集引用Service
 * @Author: qi.yilai
 * @Date: 2023/11/14 17:12
 * @Version: 1.0.0
 **/
@Service
public class ModelTableReferenceService extends ServiceImpl<ModelTableReferenceDao, ModelTableReference> {
    /**
     * 流程引用
     */
    public static final int REFERENCE_TYPE_FLOW = 1;
    /**
     * 应用引用
     */
    public static final int REFERENCE_TYPE_APP = 2;

    /**
     * 保存流程数据集的引用
     *
     * @param modelProcDef
     * @param tablesMap
     */
    public void saveTableReferenceByModelDef(ModelProcDef modelProcDef, Map<Integer, Set<String>> tablesMap) {
        deleteReferenceByModelProc(modelProcDef.getId());
        List<ModelTableReference> referenceList = Lists.newArrayList();
        tablesMap.entrySet().iterator().forEachRemaining(entry -> {
            Integer type = entry.getKey();
            Set<String> tables = entry.getValue();
            List<ModelTableReference> tmpList = tables.stream().map(table -> {
                ModelTableReference modelTableReference = new ModelTableReference();
                modelTableReference.setTableName(table);
                modelTableReference.setTableNameType(type);
                modelTableReference.setReferenceId(modelProcDef.getId());
                modelTableReference.setReferenceType(REFERENCE_TYPE_FLOW);
                return modelTableReference;
            }).collect(Collectors.toList());;
            referenceList.addAll(tmpList);
        });
        saveBatch(referenceList);
    }

    /**
     * 根据流程进行删除
     *
     * @param modelProcDefId
     */
    public void deleteReferenceByModelProc(long modelProcDefId) {
        LambdaQueryWrapper<ModelTableReference> deleteQuery = new LambdaQueryWrapper<>();
        deleteQuery.eq(ModelTableReference::getReferenceType, REFERENCE_TYPE_FLOW);
        deleteQuery.eq(ModelTableReference::getReferenceId, modelProcDefId);
        remove(deleteQuery);
    }

    /**
     * 根据应用进行删除
     *
     * @param publishModelProcIds
     */
    public void deleteReferenceByPublish(List<Long> publishModelProcIds) {
        LambdaQueryWrapper<ModelTableReference> deleteQuery = new LambdaQueryWrapper<>();
        deleteQuery.eq(ModelTableReference::getReferenceType, REFERENCE_TYPE_APP);
        deleteQuery.in(ModelTableReference::getReferenceId, publishModelProcIds);
        remove(deleteQuery);
    }

    /**
     * 流程发布保存数据集引用
     *
     * @param publishModelProc
     */
    public void saveTableReferenceByPublish(PublishModelProc publishModelProc) {
        long modelProcDefId = publishModelProc.getModelProcDefId();
        List<ModelTableReference> referenceList = getModelTableReferenceByModelProc(modelProcDefId);
        if (!CollectionUtils.isEmpty(referenceList)) {
            List<ModelTableReference> saveList = referenceList.stream().map(oldModelTableReference -> {
                ModelTableReference modelTableReference = new ModelTableReference();
                modelTableReference.setTableName(oldModelTableReference.getTableName());
                modelTableReference.setTableNameType(oldModelTableReference.getTableNameType());
                modelTableReference.setReferenceId(publishModelProc.getId());
                modelTableReference.setReferenceType(REFERENCE_TYPE_APP);
                return modelTableReference;
            }).collect(Collectors.toList());
            saveBatch(saveList);
        }
    }

    /**
     * 根据流程查询数据集引用
     *
     * @param modelProcDefId
     * @return
     */
    private List<ModelTableReference> getModelTableReferenceByModelProc(long modelProcDefId) {
        LambdaQueryWrapper<ModelTableReference> query = new LambdaQueryWrapper<>();
        query.eq(ModelTableReference::getReferenceType, REFERENCE_TYPE_FLOW);
        query.eq(ModelTableReference::getReferenceId, modelProcDefId);
        return list(query);
    }

    /**
     * 获取数据集引用记录
     *
     * @param referenceType
     * @param tableName
     * @return
     */
    public List<ModelTableReference> getModelTableReference(Integer tableType, Integer referenceType, String tableName) {
        LambdaQueryWrapper<ModelTableReference> query = new LambdaQueryWrapper<>();
        query.eq(ModelTableReference::getTableNameType, tableType);
        query.eq(ModelTableReference::getReferenceType, referenceType);
        query.eq(ModelTableReference::getTableName, tableName);
        return list(query);
    }

    /**
     * 判断是否存在数据集引用
     *
     * @param modelTableReference
     * @return
     */
    public boolean containTableReference(ModelTableReference modelTableReference) {
        LambdaQueryWrapper<ModelTableReference> query = new LambdaQueryWrapper<>();
        query.eq(ModelTableReference::getTableNameType, modelTableReference.getTableNameType());
        query.eq(ModelTableReference::getReferenceType, modelTableReference.getReferenceType());
        query.eq(ModelTableReference::getTableName, modelTableReference.getTableName());
        query.eq(ModelTableReference::getReferenceId, modelTableReference.getReferenceId());
        return Objects.nonNull(getOne(query));
    }
}
