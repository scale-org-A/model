package com.ikas.ai.server.module.data.service;

import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.enums.MinioBuketEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.InputStream;

/**
 * @author: xu.yi
 * @create time: 2023/8/14
 * @Description: TODO
 */
@Service
public class FileUploadService {
    private final String bucketName = MinioBuketEnum.IMAGE.getBucketName();
    @Value("${minio.url}")
    private String minioUrl;

    @Resource
    private MyMinioClient myMinioClient;

    @Lazy
    @PostConstruct
    public void init() throws Exception {
        myMinioClient.createBucket(bucketName);
        myMinioClient.setBucketPolicy(bucketName);
    }

    public String uploadFile(InputStream inputStream, String fileName){
        myMinioClient.uploadFile(bucketName, fileName, inputStream);
        String url = minioUrl+"/"+bucketName+"/"+fileName;
        return url;
    }
}
