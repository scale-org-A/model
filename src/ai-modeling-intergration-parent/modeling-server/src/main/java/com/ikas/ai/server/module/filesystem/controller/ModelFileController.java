package com.ikas.ai.server.module.filesystem.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.filesystem.service.ModelFileService;
import com.ikas.ai.server.module.model.model.dto.ModelFileUploadDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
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
@RequestMapping("/model/file")
public class ModelFileController {
    @Autowired
    private ModelFileService modelFileService;

    /**
     * 初始化模型目录
     *
     * @param tenantId 租户ID
     */
    @GetMapping(value = "/initModelLibraryPath")
    public JsonResult initModelLibraryPath(@RequestParam("tenantId") Long tenantId) {
        String path = modelFileService.initModelLibraryPath(tenantId);
        return JsonResult.ok(path);
    }

    /**
     * 删除模型目录
     *
     * @param tenantId 租户ID
     */
    @GetMapping(value = "/deleteModelLibraryPath")
    public JsonResult deleteModelLibraryPath(@RequestParam("tenantId") Long tenantId) {
        String path = modelFileService.deleteModelLibraryPath(tenantId);
        return JsonResult.ok(path);
    }


    /**
     * 上传模型文件
     *
     * @param file
     * @param req
     * @throws Exception
     */
    @PostMapping(value = "/uploadModelFile")
    public JsonResult uploadModelFile(@RequestParam("file")MultipartFile file, @Validated ModelFileUploadDTO req) {
        return JsonResult.ok(modelFileService.uploadModelFile(req, file));
    }


    /**
     * 下载模型仓库
     *
     * @param response
     * @param fileId
     * @throws Exception
     */
    @GetMapping(value = "/downLoadModelLibrary")
    public void downLoadModelLibrary(HttpServletResponse response,
                                     @RequestParam("fileId") Long fileId) {
        modelFileService.downLoadModelLibraryZip(response, fileId);
    }


    /**
     * 删除模型库文件
     *
     * @param id
     */
    @DeleteMapping("/deleteModelFile/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        modelFileService.deleteModelFile(id);
        return JsonResult.ok();
    }

}
