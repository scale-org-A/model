package com.ikas.ai.server.module.data.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSetSubmitSliceFileReqDTO {

    //数据集ID
    @NotNull(message = "数据集ID不能为空")
    private Long dataSetId;
    //工程ID
    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;
    //总文件MD5
    @NotBlank(message = "总文件MD5不能为空")
    private String md5;

    //文件编码类型
    @NotBlank(message = "文件编码类型")
    private String encodingType;

    //创建人
    private String uploader;
    //上传时间
    private Date uploadTime;


}
