package com.ikas.ai.server.module.filesystem.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 模型api
 */
@RestController
@RequestMapping("/filesystem/hdfs")
public class HdfsController {

    @Autowired
    private HdfsService hdfsService;


    /**
     * 创建目录
     *
     * @param path hdfs路径
     * @return JsonResult
     */
    @GetMapping(value = "/mkdirFolder")
    public JsonResult mkdirFolder(@RequestParam("path") String path) {
        return JsonResult.ok(hdfsService.mkdirs(path));
    }

    /**
     * 上传文件到hdfs
     *
     * @param path hdfs路径
     * @return JsonResult
     */
    @GetMapping(value = "/uploadFile")
    public JsonResult uploadFile(@RequestParam("src") String src, @RequestParam("path") String path) {
        hdfsService.copyFileToHDFS(src, path);
        return JsonResult.ok();
    }

}
