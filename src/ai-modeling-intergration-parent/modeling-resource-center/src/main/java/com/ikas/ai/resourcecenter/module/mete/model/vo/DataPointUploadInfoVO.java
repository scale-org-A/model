package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.ikas.ai.resourcecenter.module.mete.model.DataPointUpload;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/23 11:42
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointUploadInfoVO {

    /**
     * 上传记录信息
     */
    private DataPointUpload uploadInfo;

    /**
     * 上传文件信息
     */
    private List<DataPointUploadFile> uploadFiles;

    public DataPointUploadInfoVO() {
    }

    public DataPointUploadInfoVO(DataPointUpload uploadInfo, List<DataPointUploadFile> uploadFiles) {
        this.uploadInfo = uploadInfo;
        this.uploadFiles = uploadFiles;
    }
}
