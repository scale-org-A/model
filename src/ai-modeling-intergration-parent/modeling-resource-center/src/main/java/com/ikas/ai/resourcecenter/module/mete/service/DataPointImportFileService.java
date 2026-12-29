package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.enums.UploadFileStateEnum;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointImportFile;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:55
 * @version: V1.0
 */
public interface DataPointImportFileService extends IService<DataPointImportFile>  {

    void updateProcessState(DataPointImportFile importFile, UploadFileStateEnum stateEnum);

    void importFail(DataPointImportFile importFile, String errMsg);

}
