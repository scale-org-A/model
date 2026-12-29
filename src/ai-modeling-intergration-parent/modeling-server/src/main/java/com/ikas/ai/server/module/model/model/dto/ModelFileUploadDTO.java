package com.ikas.ai.server.module.model.model.dto;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author hu.bowei@ikasinfo.com
 * @date 2022-12-12- 15:38
 */
@Data
public class ModelFileUploadDTO {

    // 模型文件目录名称
    @NotEmpty(message = "模型目录必填")
    private String name;

    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;

    // 创建人真实名
    private String uploader;
    // 创建人账号
    private String userAccount;
    // 上传时间
    private Date uploadTime;

}
