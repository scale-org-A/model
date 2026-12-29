package com.ikas.ai.resourcecenter.module.mete.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointImportFileDao;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointUploadFileDao;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointImportFile;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;
import com.ikas.ai.resourcecenter.module.mete.enums.UploadFileStateEnum;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointImportFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:57
 * @version: V1.0
 */
@Service
public class DataPointImportFileServiceImpl extends ServiceImpl<DataPointImportFileDao, DataPointImportFile> implements DataPointImportFileService {
    private static final Logger logger = LoggerFactory.getLogger(DataPointImportFileServiceImpl.class);

    @Autowired
    private DataPointUploadFileDao uploadFileDAO;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProcessState(DataPointImportFile importFile, UploadFileStateEnum stateEnum) {
        update(new LambdaUpdateWrapper<DataPointImportFile>()
                .set(DataPointImportFile::getProcessState, stateEnum.getCode())
                .set(DataPointImportFile::getProcessDesc, stateEnum.getDesc())
                .eq(DataPointImportFile::getId, importFile.getId()));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void importFail(DataPointImportFile importFile, String errMsg) {
        uploadFileDAO.update(null, new LambdaUpdateWrapper<DataPointUploadFile>()
                .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                .eq(DataPointUploadFile::getId, importFile.getUploadFileId()));
        update(new LambdaUpdateWrapper<DataPointImportFile>()
                .set(DataPointImportFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                .set(DataPointImportFile::getProcessDesc, errMsg)
                .eq(DataPointImportFile::getId, importFile.getId()));
    }
}
