package com.ikas.ai.server.module.data.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSetAddSliceFileReqDTO implements Serializable {


    //数据集ID
    private Long dataSetId;

    //数据集名称 需前端解析文档传入
    @NotEmpty(message = "数据集名称必填")
    private String name;

    //项目id
    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;
    //分片总数
    @NotNull(message = "分片总数不能为空")
    private Integer sliceCount;
    //总文件MD5
    @NotEmpty(message = "总文件MD5不能为空")
    private String md5;

    //当前文件上传序号 从1开始
    @NotNull(message = "文件上传序号不能为空")
    private Integer fileIndex;
    //当前分片文件md5
    @NotEmpty(message = "当前分片文件md5不能为空")
    private String sliceMd5;

    //文件类型csv
    @NotEmpty(message = "文件类型不能为空")
    private String fileType;
    //当前分片文件
    @JsonIgnore
    private MultipartFile file;
    //当前分片文件大小
    private Long fileSize;
    //创建人
    private String uploader;
    // 当前租户
    private Long tennantId;
    //上传时间
    private Date uploadTime;


}
