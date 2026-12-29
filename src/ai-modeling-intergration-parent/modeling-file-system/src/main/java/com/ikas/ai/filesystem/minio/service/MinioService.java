package com.ikas.ai.filesystem.minio.service;


import com.ikas.ai.filesystem.minio.domain.MinioFileResponse;
import com.ikas.ai.filesystem.minio.domain.MultipartFileParam;
import com.ikas.ai.filesystem.minio.handler.AjaxResult;
import org.springframework.http.ResponseEntity;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * minio操作类
 * 在minio中，object概念既表示文件夹，也表示文件
 *
 * @author: wang.qining
 * @date: 2023/7/3 18:26
 */
public interface MinioService {

    AjaxResult uploadFileToMiniIO(MultipartFileParam param);

    public void createBucket(String bucket);

    public void removeBucket(String bucket);

    public void uploadFile(String bucket, String object, InputStream inputStream);

    public ResponseEntity<byte[]> download(String bucket, String object);

    void downloadFile(String bucket, String objectName);

    public InputStream getInputstream(String bucket, String object);

    public void removeFile(String bucket, String object);

    public void removeDir(String bucketName, String path);

    public void removeFiles(String bucketName, List<String> objects);

    public void copyFile(String sourceBucket, String sourceObject,
                         String targetBucket, String targetObject);

    public String getPresignedObjectUrl(String bucket, String object);

    public void setBucketPolicy(String bucketName) throws Exception;

    Set<String> listObjects(String md5) throws Exception;

    void deleteFile(String objectName);

    MinioFileResponse getMinioObjectInfo(String md5, String objectName);

}
