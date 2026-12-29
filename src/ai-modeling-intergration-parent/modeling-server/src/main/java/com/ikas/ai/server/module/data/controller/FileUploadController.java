package com.ikas.ai.server.module.data.controller;

import cn.hutool.core.lang.UUID;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.data.enums.FileUploadTypeEnum;
import com.ikas.ai.server.module.data.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 文件上传
 */
@RestController
@RequestMapping("/file")
public class FileUploadController {
    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 图片上传接口
     *
     * @param uploadFile
     * @param type
     * @param req
     * @return
     */
    @PostMapping("/upload")
    public String upload(MultipartFile uploadFile, Integer type, HttpServletRequest req) {
        if (!checkFileType(uploadFile.getOriginalFilename(), type)) {
            throw new BusinessException("文件类型不合法");
        }
        String url = null;
        try {
            url = fileUploadService.uploadFile(uploadFile.getInputStream(), getFilePath(uploadFile));
        } catch (IOException e) {
            e.printStackTrace();
            throw new BusinessException("文件上传失败");
        }
        return url;
    }

    /**
     * 判断文件类型合法性
     */
    private boolean checkFileType(String fileName,Integer type){
        FileUploadTypeEnum fileUploadTypeEnum = FileUploadTypeEnum.getDesc(type);
        if (null == fileUploadTypeEnum) {
            return false;
        }
        String suffixList = "jpg,gif,png,jpeg";
        // 获取文件后缀
        String suffix = fileName.substring(fileName.lastIndexOf(".") + 1, fileName.length());
        if(suffix == null || suffix.trim().length() == 0){
            return false;
        }
        if (suffixList.contains(suffix.trim().toLowerCase())) {
            return true;
        }
        return false;
    }

    private String getFilePath(MultipartFile file) {
        String oldName = file.getOriginalFilename();
        String newName = UUID.randomUUID().toString() +
                oldName.substring(oldName.lastIndexOf("."), oldName.length());
        return "home/upload/file/" + newName;
    }


}

