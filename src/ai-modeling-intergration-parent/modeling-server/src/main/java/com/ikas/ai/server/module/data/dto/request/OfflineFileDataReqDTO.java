package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class OfflineFileDataReqDTO implements Serializable {

    //文件编码类型
    private String encodingType = "UTF-8";
    //工程ID
    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;
    @NotBlank(message = "文件名称不能为空")
    private String fileName;
    @NotBlank(message = "bucket不能为空")
    private String bucket;
    @NotBlank(message = "文件对象不能为空")
    private String objectName;
    @NotBlank(message = "文件MD5不能为空")
    private String md5;
    @NotBlank(message = "文件后缀不能为空")
    private String ext;

}
