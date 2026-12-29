package com.ikas.ai.resourcecenter.module.mete.service;

import com.ikas.ai.resourcecenter.module.mete.model.DataPointImportFile;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUpload;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.*;

import java.util.List;
import java.util.Map;

/**
 * @desc: 测点数据导入
 * @author: wx
 * @date: 2023/10/20 14:55
 * @version: V1.0
 */
public interface DataPointUploadService {

    /**
     * 新增文件上传记录
     * @param dto
     * @return
     */
    DataPointUpload addUploadInfo(DataPointUploadDTO dto);

    /**
     * 删除文件上传记录
     * @param id
     * @return
     */
    DataPointUpload deleteUploadInfo(Long id);

    /**
     * 修改文件上传记录
     * @param dto
     * @return
     */
    DataPointUpload updateUploadInfo(DataPointUploadDTO dto);

    /**
     * 检查文件是否存在
     * @param dto
     * @return
     */
    Map<String, Integer> checkIfExistFile(DataPointCheckFileDTO dto);

    /**
     * 新增上传文件信息记录
     * @param dto
     * @return
     */
    DataPointUploadFile addUploadFileInfo(DataPointFileInfoDTO dto);

    /**
     * TODO 分片上传，同步，合并优化，有时间再做
     * @param dto
     * @return
     */
    DataPointUploadFile uploadFile(DataPointUploadFileDTO dto);

    /**
     * 更新文件上传进度
     * @param dto
     */
    void updateUploadProgress(DataPointUploadProgressDTO dto);

    /**
     * 中断文件上传
     * @param id
     * @return
     */
    DataPointUploadFile interruptFileUpload(Long id);

    /**
     * 删除上传文件记录（逻辑删除）
     * @param id
     * @return
     */
    DataPointUploadFile deleteUploadFile(Long id);

    /**
     * 查看测点数据文件导入信息
     * @param id
     * @return
     */
    DataPointUploadInfoVO getUploadInfo(Long id);

    /**
     * 查询测点数据导入记录列表
     * @param dto
     * @return
     */
    List<DataPointUploadVO> listUploadInfo(DataPointUploadQueryDTO dto);

    /**
     * 处理文件
     * @param id
     */
    void processFile(Long id);

    /**
     * 处理文件
     * @param id
     */
    void interruptProcess(Long id);

    /**
     * 获取磁盘空间信息
     * @param dto
     * @return
     */
    DiskSpaceInfoVO getDiskSpaceInfo(RemoteServerDTO dto);

    /**
     * 获取TDEngine数据库名称
     * @return
     */
    List<DataPointDBNameVO> getTDEngineDBNames();

    /**
     * 获取文件上传进度
     * @param id
     * @return
     */
    Map<String, Integer> getUploadFileProgress(Long id);

    /**
     * 获取上传文件
     * @param id
     * @return
     */
    List<DataPointUploadFile> getUploadFiles(Long id);

    /**
     * 获取导入
     * @param dto
     * @return
     */
    List<DataPointImportFile> getImportFiles(DataPointImportQueryDTO dto);

    /**
     * 获取导入文件进度
     * @param uploadId
     * @return
     */
    DataPointImportProgressVO getImportProgress(Long uploadId);

    /**
     * 删除导入文件记录
     * @param id
     * @return
     */
    DataPointImportFile deleteImportFile(Long id);
}
