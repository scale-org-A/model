package com.ikas.ai.filesystem.minio.domain;

import com.google.common.collect.Sets;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

@Data
public class MinioFileResponse implements Serializable {

    private Integer code;

    private String md5;

    private String bucket;

    private String objectName;

    //文件后缀
    private String ext;

    private String url;

    private Set<String> completeList = Sets.newHashSet();
}
