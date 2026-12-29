package com.ikas.ai.resourcecenter.module.mete.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointImportFileDao;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointUploadFileDao;
import com.ikas.ai.resourcecenter.module.mete.enums.UploadFileStateEnum;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointImportFile;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointUploadFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:57
 * @version: V1.0
 */
@Service
public class DataPointUploadFileServiceImpl extends ServiceImpl<DataPointUploadFileDao, DataPointUploadFile> implements DataPointUploadFileService {
    private static final Logger logger = LoggerFactory.getLogger(DataPointUploadFileServiceImpl.class);

    @Autowired
    private DataPointImportFileDao importFileDAO;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public DataPointUploadFile uploadDataPointFile(DataPointUploadFile uploadFile, DataPointUploadFile oldUploadFile) {
        if (oldUploadFile != null) {
            deleteDataPointFile(oldUploadFile);
        }
        save(uploadFile);
        return uploadFile;
    }

    @Override
    public void deleteDataPointFile(DataPointUploadFile uploadFile) {
        try {
            Files.deleteIfExists(Paths.get(uploadFile.getFilePath()));
            removeById(uploadFile.getId());
        } catch (IOException e) {
            logger.error("删除测点数据导入文件异常, uploadFileId: {}, path: {}", uploadFile.getId(), uploadFile.getFilePath());
            throw new RuntimeException("删除测点数据导入文件异常");
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProcessState(DataPointUploadFile uploadFile, UploadFileStateEnum state) {
        uploadFile.setProcessState(state.getCode());
        updateById(uploadFile);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateUploadProcess(DataPointUploadFile uploadFile) {
        update(new LambdaUpdateWrapper<DataPointUploadFile>()
                .eq(DataPointUploadFile::getId, uploadFile.getId())
                .set(DataPointUploadFile::getUploadSize, uploadFile.getUploadSize()));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processFailed(DataPointUploadFile uploadFile, String message) {
        update(new LambdaUpdateWrapper<DataPointUploadFile>()
                .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                .eq(DataPointUploadFile::getId, uploadFile.getId()));
        importFileDAO.update(null, new LambdaUpdateWrapper<DataPointImportFile>()
                .set(DataPointImportFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                .set(DataPointImportFile::getProcessDesc, message)
                .eq(DataPointImportFile::getUploadId, uploadFile.getUploadId())
                .eq(DataPointImportFile::getUploadFileId, uploadFile.getId())
                .and(wrapper -> wrapper.isNull(DataPointImportFile::getProcessState).or().eq(DataPointImportFile::getProcessState, UploadFileStateEnum.PROCESSING.getCode())));
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean startProcess(DataPointUploadFile uploadFile) {
        boolean ok = update(new LambdaUpdateWrapper<DataPointUploadFile>()
                .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.PROCESSING.getCode())
                .eq(DataPointUploadFile::getId, uploadFile.getId())
                .eq(DataPointUploadFile::getUploadState, UploadFileStateEnum.SUCCESS.getCode())
                .isNull(DataPointUploadFile::getProcessState));
//        if (ok) {
//            importFileDAO.update(null, new LambdaUpdateWrapper<DataPointImportFile>()
//                    .set(DataPointImportFile::getProcessState, UploadFileStateEnum.PROCESSING.getCode())
//                    .set(DataPointImportFile::getProcessDesc, UploadFileStateEnum.PROCESSING.getDesc())
//                    .eq(DataPointImportFile::getUploadId, uploadFile.getUploadId())
//                    .eq(DataPointImportFile::getUploadFileId, uploadFile.getId())
//                    .isNull(DataPointImportFile::getProcessState));
//        }
        return ok;
    }
}
