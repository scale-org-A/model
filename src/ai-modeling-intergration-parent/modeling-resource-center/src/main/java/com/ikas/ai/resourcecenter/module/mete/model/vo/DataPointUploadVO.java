package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.ikas.ai.resourcecenter.module.mete.model.DataPointUpload;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/30 14:10
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointUploadVO extends DataPointUpload {

    /**
     * 文件大小
     */
    private long fileSize = 0L;

    /**
     * 完成大小
     */
    private long uploadSize = 0L;

    /**
     * 上传进度
     */
    private int uploadProgress = 0;

    /**
     * 导入文件数
     */
    private long importCount = 0L;

    /**
     * 完成导入数
     */
    private long finishImport = 0L;

    /**
     * 导入进度
     */
    private int ImportProgress = 0;

    public void addFileSize(long fileSize) {
        this.fileSize += fileSize;
    }

    public void addUploadSize(long uploadSize) {
        this.uploadSize += uploadSize;
    }

}
