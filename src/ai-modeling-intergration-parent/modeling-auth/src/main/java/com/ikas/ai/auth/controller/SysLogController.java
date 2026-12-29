package com.ikas.ai.auth.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.dto.SysLogPageDTO;
import com.ikas.ai.auth.model.enums.TitleEnum;
import com.ikas.ai.auth.service.SysLogService;
import com.ikas.ai.common.model.OperationLog;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.handle.JsonResult;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

@RestController
@RequestMapping("/sys/log")
public class SysLogController extends BaseController {


    @Resource
    private SysLogService sysLogService;

    /**
     * 根据页码和每页记录数，以及查询条件动态加载数据
     *
     * @param operationLog
     * @throws IOException
     */
    @GetMapping(value = "list")
    @Pageable
    public String list(OperationLog operationLog) throws IOException {
        List<OperationLog> pageBean = sysLogService.selectPage(operationLog);
        return JsonResult.success(pageBean);
    }

    /**
     * 分页列表
     *
     * @param sysLogPageDTO
     * @return
     * @throws IOException
     */
    @GetMapping(value = "page")
    public JsonResult list(SysLogPageDTO sysLogPageDTO, PageQuery pageQuery) throws IOException {
        return JsonResult.ok( sysLogService.queryPage(sysLogPageDTO, pageQuery));
    }

    /**
     * 导出
     *
     * @param sysLogPageDTO
     * @return
     */
    @GetMapping(value = "export")
    public JsonResult export(SysLogPageDTO sysLogPageDTO, HttpServletResponse response) {
        Workbook workbook = sysLogService.export(sysLogPageDTO, response);
        try (OutputStream os = response.getOutputStream();) {
            String fileName = "SysLog.xlsx";
            // 清空response
            response.reset();
            // 设置response的Header
            response.addHeader("Content-Disposition", "attachment;filename=" + fileName);
            response.setHeader("Content-type", "application/vnd.ms-excel");
            workbook.write(os);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return JsonResult.ok();
    }

    /**
     * 功能模块下拉框
     *
     * @return
     */
    @GetMapping(value = "listTitle")
    public JsonResult listTitle() {
        return JsonResult.ok(TitleEnum.titles());
    }

}
