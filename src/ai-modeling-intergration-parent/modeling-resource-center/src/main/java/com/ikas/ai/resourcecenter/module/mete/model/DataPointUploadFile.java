package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 测点文件上传表
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
@TableName("t_mete_upload_file")
public class DataPointUploadFile {

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 导入主键
     */
    private Long uploadId;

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
     * 文件路径
     */
    private String filePath;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 完成大小
     */
    private Long uploadSize;

    /**
     * 状态：0上传中、1成功、2失败
     */
    private Integer uploadState;

    /**
     * 状态：0未同步、1已成功
     */
    private Integer syncState;

    /**
     * 状态：0处理中、1成功、2失败、3已取消
     */
    private Integer processState;

    /**
     * 状态：0无效、1有效、2删除
     */
    private Integer state;

}
