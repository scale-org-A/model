package com.ikas.ai.filesystem.minio.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.ikas.ai.common.miniIO.constants.HttpStatus;
import com.ikas.ai.filesystem.minio.consts.Constants;
import com.ikas.ai.filesystem.minio.domain.MinioFileResponse;
import com.ikas.ai.filesystem.minio.domain.MultipartFileParam;
import com.ikas.ai.filesystem.minio.enums.ResultStatus;
import com.ikas.ai.filesystem.minio.handler.AjaxResult;
import com.ikas.ai.filesystem.minio.service.MinioService;
import com.ikas.ai.filesystem.minio.util.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Set;


/**
 * 文件上传
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileUploadController {

    @Resource
    private MinioService minioService;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    private Set<String> getCompleteList(String md5) throws Exception{
        Set<String>  completeList = minioService.listObjects(md5);
        return completeList;
    }

    private AjaxResult buildAjaxResult(String md5){
        MinioFileResponse response = new MinioFileResponse();
        Set<String> completeList = null;
        try {
            completeList = getCompleteList(md5);
        } catch (Exception e) {
            return AjaxResult.error("系统错误, 请稍后重试");
        }
        if(CollUtil.isNotEmpty(completeList)){
            response.setCode(ResultStatus.ING_HAVE.getValue());
            response.setCompleteList(completeList);
            return AjaxResult.warn(HttpStatus.SUCCESS, ResultStatus.ING_HAVE.desc() + ",已上传分片数：" + completeList.size(), response);
        }
        response.setCode(ResultStatus.NO_HAVE.getValue());
        return AjaxResult.warn(HttpStatus.SUCCESS, "未上传过该文件", response);
    }
    /**
     * 秒传判断，断点判断
     * @return
     */
    @RequestMapping(value = "/checkFileMd5",method = {RequestMethod.POST, RequestMethod.GET})
    public AjaxResult checkFileExists(String md5) {
        MinioFileResponse response = new MinioFileResponse();
        String result = stringRedisTemplate.opsForValue().get(Constants.FILE_STATUS_KEY + md5);

        if (StrUtil.isBlank(result)) {
            return buildAjaxResult(md5);
        }
        boolean processing = Boolean.parseBoolean(result);
        if (processing) {
            String value = stringRedisTemplate.opsForValue().get(Constants.FILE_MD5_KEY + md5);
            response = JSON.parseObject(value, MinioFileResponse.class);
            if(response != null){
                response.setCode(ResultStatus.IS_HAVE.getValue());
                return AjaxResult.warn(HttpStatus.SUCCESS,"此文件已经上传", response);
            } else {
                response = new MinioFileResponse();
                response.setCode(ResultStatus.NO_HAVE.getValue());
                return AjaxResult.warn(HttpStatus.SUCCESS, "未上传过该文件", response);
            }
        } else {
            return buildAjaxResult(md5);
        }
    }
    /**
     * 合并分片
     * @param param
     * @return
     */
    @PostMapping("/upload/fileToMiniIO")
    public AjaxResult uploadFileToMiniIO(MultipartFileParam param) {
        String md5 = param.getMd5();
        // 尝试获取锁 尝试获取锁，超时时间为5秒，锁过期时间为5秒
        if (!distributedLock.tryLock(md5, 5000, 5000)) {
            return AjaxResult.error("无法获得文件上传锁");
        }
        try{
            String result = stringRedisTemplate.opsForValue().get(Constants.FILE_STATUS_KEY + md5);
            if (StrUtil.isNotBlank(result) && Boolean.parseBoolean(result)) {
                AjaxResult ajaxResult = checkFileExists(param.getMd5());
                MinioFileResponse response = (MinioFileResponse)ajaxResult.get(AjaxResult.DATA_TAG);
                if(response.getCode().intValue() == ResultStatus.NO_HAVE.getValue()){
                    return minioService.uploadFileToMiniIO(param);
                }
                return ajaxResult;
            }
            return minioService.uploadFileToMiniIO(param);
        } catch (Exception e) {
            log.error("上传文件到MinIO时发生错误: {}", e.getMessage(), e);
            return AjaxResult.error("上传失败");
        } finally {
            // 释放锁
            distributedLock.releaseLock(md5);
        }
    }


    /**
     * 删除临时文件
     * @param objectName 文件名称
     * @return
     */
    @DeleteMapping("/deleteFile")
    public AjaxResult deleteTempFile(String objectName){
        minioService.deleteFile(objectName);
        return AjaxResult.success();
    }

    /**
     * 下载文件
     * @param bucket
     * @param objectName
     * @return
     */
    @GetMapping("/download")
    public AjaxResult download(String bucket, String objectName){
        ResponseEntity<byte[]> responseEntity = minioService.download(bucket, objectName);
        return AjaxResult.success(responseEntity);
    }

    /**
     * 下载文件
     * @param bucket
     * @param objectName
     * @return
     */
    @GetMapping("/downloadFile")
    public AjaxResult downloadFile(String bucket, String objectName){
        minioService.downloadFile(bucket, objectName);
        return AjaxResult.success();
    }

}
