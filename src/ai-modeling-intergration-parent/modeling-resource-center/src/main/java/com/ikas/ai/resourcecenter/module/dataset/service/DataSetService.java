package com.ikas.ai.resourcecenter.module.dataset.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetSaveDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.dataset.model.vo.DataSetVO;
import com.ikas.dataprovider.model.Dataframe;

import java.util.List;
import java.util.Map;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:51
 * @version: V1.0
 */
public interface DataSetService extends IService<DataSet> {

    List<DataSet> pageQuery(DataSetDTO dto);

    List<DataSet> listSets(DataSetDTO dto);

    DataSet saveDataSet(DataSetSaveDTO dto);

    DataSetVO findDataSet(Long objId);

    DataSet updateDataSet(DataSetSaveDTO dto);

    DataSet deleteDataSet(Long objId);

    DataSet useDataSetVersion(Long versionId);

    /**
     * 数据集暂存sql
     * @param dto
     * @return
     */
    boolean updateSql(DataSetSaveDTO dto);

    List<Map<String, Object>> staticDataSetList();

    void shareDataSet(Map<String, String> params);

    void saveDataSetExternalCall(DataSet dataSet);

    Dataframe dataView(Long dataSetId, Integer page, Integer pageSize);

    DataSet dsGenerateDataset(Long datasourceId, DataSetSaveDTO dto);

    List<JSONObject> tableData(Long dataSetId, Integer page, Integer pageSize, String includes);

    Map<String, List<Object>> tableDataList(Long dataSetId, Integer page, Integer pageSize, String includes);

    Map<Object, Double> tableDataGroup(Long dataSetId, Integer page, Integer pageSize, String includes);

    JSONObject getByClusterTableName(String clusterTableName);
}
