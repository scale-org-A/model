package com.ikas.ai.resourcecenter.module.dataset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetSaveDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSetFiles;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:51
 * @version: V1.0
 */
public interface DataSetFilesService extends IService<DataSetFiles> {
    void removeDataSetFilesByDataSetId(Long dataSetId);

    void removeDataSetFilesByDataSetVersionId(Long versionId);

    void copyMinIOFiles(List<DataSetFiles> files, Long dataSetId);

    void removeMinIOFiles(List<DataSetFiles> files);

    List<DataSetFiles> getByDataSetId(Long id);
}
