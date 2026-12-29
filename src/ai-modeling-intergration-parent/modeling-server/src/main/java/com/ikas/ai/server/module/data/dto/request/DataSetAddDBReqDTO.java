package com.ikas.ai.server.module.data.dto.request;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@SuppressWarnings("all")
@Data
public class DataSetAddDBReqDTO {



    @NotEmpty(message = "数据集名称必填")
    private String name;

    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;

    //描述
    private String description;

    //创建人
    private String uploader;

    // 租户
    private Long tenantId;

    //上传时间
    private Date uploadTime;
}
