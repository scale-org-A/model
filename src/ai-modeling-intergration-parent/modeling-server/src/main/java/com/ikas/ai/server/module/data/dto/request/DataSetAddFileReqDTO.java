package com.ikas.ai.server.module.data.dto.request;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@SuppressWarnings("all")
@Data
public class DataSetAddFileReqDTO {

    @NotEmpty(message = "数据集类型必填")
    private String type;

    @NotEmpty(message = "数据集名称必填")
    private String name;

    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;

    //上传文件cvs文件
    private MultipartFile file;
    //创建人真实名
    private String uploader;
    //创建人账号
    private String userAccount;
    //上传时间
    private Date uploadTime;

}
