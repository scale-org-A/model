package com.ikas.ai.server.module.filesystem.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.filesystem.service.ModelFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;


/**
 * 建模中心-建模平台-模型文件库
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@RestController
@RequestMapping("/modelmarket")
public class ModelMarketFileController {
    @Autowired
    private ModelFileService modelFileService;


    /**
     * 模型集市-上传模型文件
     * @throws Exception
     */
    @PostMapping(value = "/uploadModelFile")
    public String uploadModelFile(@RequestPart("file") MultipartFile multipartFile) {
        return JsonResult.success(modelFileService.uploadModelFile(multipartFile));
    }


    /**
     * 下载模型文件
     * @param response
     * @param fileId
     * @throws Exception
     */
    @GetMapping(value = "/downLoadModelLibrary")
    public void downLoadModelLibrary(HttpServletResponse response,
                                     @RequestParam("fileId") Long fileId) {
        modelFileService.downLoadModelLibrary(response, fileId);
    }

    /**
     * 删除模型库文件
     *
     * @param modelFileId
     */
    @DeleteMapping("/deleteModelFile")
    public String delete(@RequestParam("modelFileId") Long modelFileId) {
        try {
            modelFileService.deleteModelFile(modelFileId);
            return JsonResult.success();
        }catch (Exception e){
            return JsonResult.fail(e.getMessage());
        }
    }

    /**
     * 下载模型仓库zip文件
     *
     * @param response
     * @param fileId
     * @throws Exception
     */
    @GetMapping(value = "/downLoadModelLibraryZip")
    public void downLoadModelLibraryZip(HttpServletResponse response,
                                     @RequestParam("fileId") Long fileId) {
        modelFileService.downLoadModelLibraryZip(response, fileId);
    }


}
