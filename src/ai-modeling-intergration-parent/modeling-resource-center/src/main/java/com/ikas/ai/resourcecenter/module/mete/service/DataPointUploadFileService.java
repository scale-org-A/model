package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.enums.UploadFileStateEnum;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:55
 * @version: V1.0
 */
public interface DataPointUploadFileService extends IService<DataPointUploadFile> {

    DataPointUploadFile uploadDataPointFile(DataPointUploadFile uploadFile, DataPointUploadFile oldUploadFile);

    void deleteDataPointFile(DataPointUploadFile uploadFile);

    void updateProcessState(DataPointUploadFile uploadFile, UploadFileStateEnum state);

    void updateUploadProcess(DataPointUploadFile uploadFile);

    void processFailed(DataPointUploadFile uploadFile, String message);

    boolean startProcess(DataPointUploadFile uploadFile);

}
