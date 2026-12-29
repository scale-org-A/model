package com.ikas.ai.server.module.data.dto.request;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@SuppressWarnings("all")
@Data
public class DataSetImportReqDTO implements Serializable {


    @NotNull(message = "数据集不能为空")
    //数据集ID
    private Long id;

    //上传文件cvs
    private MultipartFile file;
}
