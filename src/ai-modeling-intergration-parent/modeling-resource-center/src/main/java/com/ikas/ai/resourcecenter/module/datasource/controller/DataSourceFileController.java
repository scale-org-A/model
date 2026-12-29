package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.handle.JsonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/8 17:55
 * @version: V1.0
 */
@Controller
@RequestMapping("/datasource/file")
public class DataSourceFileController {
    private static final Logger logger = LoggerFactory.getLogger(DataSourceFileController.class);

    @Autowired
    private MyMinioClient myMinioClient;

    @GetMapping("/download")
    public void download(@RequestParam("bucket") String bucket, @RequestParam("object") String object, HttpServletResponse response) throws IOException {
        String presignedObjectUrl = myMinioClient.getPresignedObjectUrl(bucket, object);
        response.sendRedirect(presignedObjectUrl);
    }

    @GetMapping("/type")
    @ResponseBody
    public JsonResult type(@RequestParam MultipartFile partFile) {
        Map<String, String> map = new HashMap<>();
        try (InputStream is = partFile.getInputStream()) {
            String filename = partFile.getOriginalFilename();
            String typeName = FileTypeUtil.getType(is, filename);
            String extName = FileUtil.extName(filename);
            String finalType = typeName;
            if ("zip".equals(typeName) || "jar".equals(typeName)) {
                logger.info("检测文件类型：{} --> {}", typeName, extName);
                finalType = extName;
            }
            map.put("filename", filename);
            map.put("typeName", typeName);
            map.put("extName", extName);
            map.put("finalType", finalType);
            return JsonResult.ok(map);
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：获取文件流异常", e);
        }
    }

}
