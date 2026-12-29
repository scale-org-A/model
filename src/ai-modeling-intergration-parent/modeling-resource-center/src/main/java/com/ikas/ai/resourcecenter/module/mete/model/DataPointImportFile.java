package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 测点导入详情表
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
@TableName("t_mete_import_file")
public class DataPointImportFile {

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 上传记录主键
     */
    private Long uploadId;

    /**
     * 上传文件主键
     */
    private Long uploadFileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件md5
     */
    private String fileMd5;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 状态：0处理中、1成功、2失败
     */
    private Integer processState;

    /**
     * 处理结果描述
     */
    private String processDesc;

    /**
     * 状态：0无效、1有效、2删除
     */
    private Integer state;

}
