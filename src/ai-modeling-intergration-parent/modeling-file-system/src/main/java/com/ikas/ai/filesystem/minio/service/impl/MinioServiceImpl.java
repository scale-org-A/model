package com.ikas.ai.filesystem.minio.service.impl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.config.MinioProperties;
import com.ikas.ai.filesystem.minio.consts.Constants;
import com.ikas.ai.filesystem.minio.domain.MinioFileResponse;
import com.ikas.ai.filesystem.minio.domain.MultipartFileParam;
import com.ikas.ai.filesystem.minio.enums.ResultStatus;
import com.ikas.ai.filesystem.minio.handler.AjaxResult;
import com.ikas.ai.filesystem.minio.service.MinioService;
import io.minio.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@SuppressWarnings("all")
public class MinioServiceImpl implements MinioService {

    @Resource
    private MinioProperties minioProperties;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private HttpServletResponse response;


    /**
     * 初始化bucket
     */
    @Lazy
    @PostConstruct
    private void initBuckets(){
        createBucket(minioProperties.getTmpBucket());
        createBucket(minioProperties.getBucket());
    }

    /**
     * 检查bucket是否存在
     * @param bucket
     * @return
     */
    private boolean existsBucket(String bucket){
        return myMinioClient.existBucket(bucket);
    }

    @Override
    public Set<String> listObjects(String md5) throws Exception{
        Set<String> objectNames = Sets.newHashSet();
        Iterable<Result<Item>> listObjects = myMinioClient.listObjects(minioProperties.getTmpBucket(), md5.concat("/"));
        for (Result<Item> item : listObjects) {
            objectNames.add(item.get().objectName());
        }
        return objectNames;
    }

    @Override
    public void deleteFile(String objectName) {
        try {
            myMinioClient.removeFile(minioProperties.getBucket(), objectName);
        } catch (Exception e){
             log.error("删除minio文件失败，" + e.getMessage());
        } finally {
            //不管成功与否 需要删除redis缓存
            String md5 = objectName.substring(0, objectName.indexOf("/"));
            stringRedisTemplate.delete(Constants.FILE_STATUS_KEY + md5);
        }
    }

    /**
     * 获取文件信息
     * @param md5
     * @param objectName
     * @return
     */
    @Override
    public MinioFileResponse getMinioObjectInfo(String md5, String objectName) {
        String downloadURL = myMinioClient.getPolicyUrl(minioProperties.getBucket(), md5 + "/" +  UriUtils.encode(objectName, StandardCharsets.UTF_8));
        MinioFileResponse response = new MinioFileResponse();
        response.setCode(ResultStatus.UPLOAD_SUCCESS.getValue());
        response.setBucket(minioProperties.getBucket());
        response.setMd5(md5);
        response.setObjectName(md5 + "/" +  UriUtils.encode(objectName, StandardCharsets.UTF_8));
        response.setUrl(downloadURL);
        stringRedisTemplate.opsForValue().set(Constants.FILE_MD5_KEY + md5, JSON.toJSONString(response));
        return response;
    }

    /**
     * 是否上传完成
     * @param md5
     * @param totalPieces
     * @return
     * @throws Exception
     */
    private boolean isUploadComplete(String md5, int totalPieces) throws Exception{
        Set<String> objects = listObjects(md5);
        boolean isAll = objects.size() == totalPieces;
        return isAll;
    }

    /**
     * 合并文件
     * @param totalPieces
     * @param md5
     * @param fileName
     * @throws Exception
     */
    private void mergeFile(int totalPieces,String md5,String fileName) throws Exception {
        // 完成上传从缓存目录合并迁移到正式目录
        List<ComposeSource> sourceObjectList = Stream.iterate(0, i -> ++i)
                .limit(totalPieces)
                .map(i -> ComposeSource.builder()
                        .bucket(minioProperties.getTmpBucket())
                        .object(md5.concat("/").concat(Integer.toString(i)))
                        .build())
                .collect(Collectors.toList());

        myMinioClient.composeObject(
                ComposeObjectArgs.builder()
                        .bucket(minioProperties.getBucket())
                        .object(md5.concat("/").concat(fileName))
                        .sources(sourceObjectList)
                        .build());
    }

    /**
     * 删除临时文件
     * @param totalPieces
     * @param md5
     */
    private void deleteTempFile(int totalPieces, String md5) {
        /*List<String> delObjects = Stream.iterate(0, i -> ++i)
                .limit(totalPieces)
                .map(i -> md5.concat("/").concat(Integer.toString(i)))
                .collect(Collectors.toList());

        log.info("删除临时分片:{}",delObjects);

        removeFiles(minioProperties.getTmpBucket(), delObjects);*/
        //删除整个临时目录
        removeDir(minioProperties.getTmpBucket(), md5.concat("/"));
    }

    @Override
    public AjaxResult uploadFileToMiniIO(MultipartFileParam param) {
        long size = param.getSize();
        String md5 = param.getMd5();
        //总分片数
        int totalPieces = param.getChunks();
        //当前分片
        int sliceIndex = param.getChunk();
        // 可以最后一个分片传文件名用来保存
        String fileName = param.getName();
        //上传文件
        MultipartFile file = param.getFile();
        try {
            //小文件上传
            if(totalPieces <= 1 && size <= 1024 * 1024 * 5){
                return uploadSmallFile(md5, file, fileName);
            }
            myMinioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getTmpBucket())
                            .object(md5.concat("/").concat(Integer.toString(sliceIndex)))
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());
            //判断是否全部上传完成
            if(isUploadComplete(md5, totalPieces)) {
                log.info("上传分片到临时目录完成........");
                //合并文件
                mergeFile(totalPieces,md5,fileName);
                // 删除所有的分片文件
                deleteTempFile(totalPieces,md5);
                //标记完成
                stringRedisTemplate.opsForValue().set(Constants.FILE_STATUS_KEY + md5, "true");
                //全部上传完返回下载地址
                String downloadURL = myMinioClient.getPolicyUrl(minioProperties.getBucket(), md5 + "/" +  fileName);
                MinioFileResponse response = new MinioFileResponse();
                response.setCode(ResultStatus.UPLOAD_SUCCESS.getValue());
                response.setBucket(minioProperties.getBucket());
                response.setMd5(md5);
                response.setObjectName(md5 + "/" +  UriUtils.encode(fileName, StandardCharsets.UTF_8));
                response.setExt(FileUtil.extName(fileName));
                response.setUrl(downloadURL);
                stringRedisTemplate.opsForValue().set(Constants.FILE_MD5_KEY + md5, JSON.toJSONString(response));
                return AjaxResult.success("上传成功", response);
            }
        } catch (Exception e) {
            //出现异常则删除该分片文件
            log.error("上传出现错误, " + e.getMessage() + ",删除的分片是: " + (md5 +"/" + sliceIndex));
            removeFile(minioProperties.getTmpBucket(), md5 +"/" + sliceIndex);
            return AjaxResult.error(e.getMessage());
        }
        return AjaxResult.success("文件上传成功");
    }

    @Override
    public void createBucket(String bucket) {
        myMinioClient.createBucket(bucket);
    }

    @Override
    public void removeBucket(String bucket) {
        myMinioClient.removeBucket(bucket);
    }

    /**
     * 上传单个文件
     * @param multipartFile
     * @return
     */
    public AjaxResult uploadSmallFile(String md5, MultipartFile multipartFile, String fileName) throws Exception{
        String bucket = minioProperties.getBucket();
        if (!existsBucket(bucket)) {
            log.info("create bucket: [{}]", bucket);
            createBucket(bucket);
        }
        try (InputStream inputStream = multipartFile.getInputStream()) {
            // 上传文件的名称
            String uploadName =  md5 + "/" + fileName;
            // PutObjectOptions，上传配置(文件大小，内存中文件分片大小)
            PutObjectArgs putObjectOptions = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(uploadName)
                    .contentType(multipartFile.getContentType())
                    .stream(inputStream, multipartFile.getSize(), -1)
                    .build();
            myMinioClient.putObject(putObjectOptions);
            //标记完成
            stringRedisTemplate.opsForValue().set(Constants.FILE_STATUS_KEY + md5, "true");
            String downloadURL = myMinioClient.getPolicyUrl(minioProperties.getBucket(), uploadName);
            MinioFileResponse response = new MinioFileResponse();
            response.setBucket(minioProperties.getBucket());
            response.setMd5(md5);
            response.setObjectName(uploadName);
            response.setExt(FileUtil.extName(fileName));
            response.setUrl(downloadURL);
            stringRedisTemplate.opsForValue().set(Constants.FILE_MD5_KEY + md5, JSON.toJSONString(response));
            // 返回访问路径
            return AjaxResult.success("上传成功", response);
        }
    }

    @Override
    public void uploadFile(String bucket, String object, InputStream inputStream) {
        myMinioClient.uploadFile(bucket, object, inputStream);
    }

    /**
     * 下载文件
     * @param bucket
     * @param objectName
     */
    @Override
    public ResponseEntity<byte[]> download(String bucket, String object) {
        String objectName = null;
        try {
            objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        return myMinioClient.download(bucket, objectName);
    }

    /**
     * 下载文件
     * @param bucket
     * @param objectName
     */
    @Override
    public void downloadFile(String bucket, String objectName) {
        myMinioClient.fileDownload(bucket, objectName, response);
    }


    @Override
    public InputStream getInputstream(String bucket, String object) {
        String objectName = null;
        try {
            objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        return myMinioClient.getInputstream(bucket, objectName);
    }

    @Override
    public void removeFile(String bucket, String object) {
        String objectName = null;
        try {
            objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        myMinioClient.removeFile(bucket, objectName);
    }

    @Override
    public void removeDir(String bucketName, String path) {
        myMinioClient.removeDir(bucketName, path);
    }

    @Override
    public void removeFiles(String bucketName, List<String> objects) {
        myMinioClient.removeFiles(bucketName, objects);
    }

    @Override
    public void copyFile(String sourceBucket, String sourceObject, String targetBucket, String targetObject) {
        myMinioClient.copyFile(sourceBucket, sourceObject, targetBucket, targetObject);
    }

    @Override
    public String getPresignedObjectUrl(String bucket, String object) {
        String objectName = null;
        try {
            objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        return myMinioClient.getPresignedObjectUrl(bucket, objectName);
    }

    @Override
    public void setBucketPolicy(String bucketName) throws Exception {
        myMinioClient.setBucketPolicy(bucketName);
    }

}
