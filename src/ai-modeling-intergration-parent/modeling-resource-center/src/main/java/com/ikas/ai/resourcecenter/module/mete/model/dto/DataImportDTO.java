package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class DataImportDTO implements Serializable {

    @NotNull(message = "厂站ID必填")
    private Long plantStationId;

    @NotBlank(message = "bucket必填")
    private String bucket;

    @NotBlank(message = "md5必填")
    private String md5;

    @NotBlank(message = "文件对象必填")
    private String objectName;

    @NotBlank(message = "文件后缀必填")
    private String ext;

}
