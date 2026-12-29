package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @desc: 测点导入DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointUploadFileDTO {

    /**
     * 上传文件记录ID
     */
    @NotNull(message = "上传文件记录ID不能为空")
    private Long uploadFileId;

    /**
     * 文件名称
     */
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    /**
     * 文件md5
     */
    @NotBlank(message = "文件MD5不能为空")
    private String fileMd5;

    /**
     * 文件大小
     */
    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于0")
    private long fileSize;

    /**
     * 文件
     */
    @NotNull(message = "文件不能为空")
    private MultipartFile file;

    /**
     * 是否立即处理：0不处理，1立即处理
     */
    private int process = 0;

    /**
     * 重新上传文件ID
     */
    private Long importId;

}
