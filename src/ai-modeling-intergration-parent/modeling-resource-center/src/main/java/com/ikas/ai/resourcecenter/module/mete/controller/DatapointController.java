package com.ikas.ai.resourcecenter.module.mete.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.command.CommandUtil;
import com.ikas.ai.common.command.ExecCommand;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.STableTagQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.service.DBDataSourceService;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointService;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointUploadService;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * @desc: 测点数据功能
 * @author: wx
 * @date: 2023/10/17 13:45
 * @version: V1.0
 */
@RestController
@RequestMapping("/datapoint")
@AllArgsConstructor
public class DatapointController {

    private final DBDataSourceService dbDataSourceService;
    private final DataPointUploadService dataPointUploadService;
    private final DataPointService dataPointService;

    @PutMapping("/init/upload")
    public JsonResult addUploadInfo(@RequestBody @Validated DataPointUploadDTO dto) {
        return JsonResult.ok(dataPointUploadService.addUploadInfo(dto));
    }

    @DeleteMapping("/{id}")
    public JsonResult deleteUploadInfo(@PathVariable("id") Long id) {
        return JsonResult.ok(dataPointUploadService.deleteUploadInfo(id));
    }

    @PostMapping("/update")
    public JsonResult updateUploadInfo(@RequestBody @Validated(value = {EditGroup.class}) DataPointUploadDTO dto) {
        return JsonResult.ok(dataPointUploadService.updateUploadInfo(dto));
    }

    @GetMapping("/check/md5")
    public JsonResult checkIfExistFile(DataPointCheckFileDTO dto) {
        return JsonResult.ok(dataPointUploadService.checkIfExistFile(dto));
    }

    @PostMapping("/add/file")
    public JsonResult addFile(@RequestBody @Validated DataPointFileInfoDTO dto) {
        return JsonResult.ok(dataPointUploadService.addUploadFileInfo(dto));
    }

    @PostMapping("/upload/file")
    public JsonResult uploadFile(@Validated DataPointUploadFileDTO dto) {
        return JsonResult.ok(dataPointUploadService.uploadFile(dto));
    }

    @PostMapping("/update/upload/progress")
    public JsonResult updateUploadProgress(@RequestBody @Validated DataPointUploadProgressDTO dto) {
        dataPointUploadService.updateUploadProgress(dto);
        return JsonResult.ok();
    }

    @PostMapping("/interrupt/upload/{id}")
    public JsonResult interruptFileUpload(@PathVariable("id") Long id) {
        return JsonResult.ok(dataPointUploadService.interruptFileUpload(id));
    }

    @DeleteMapping("/file/{id}")
    public JsonResult deleteUploadFile(@PathVariable("id") Long id) {
        return JsonResult.ok(dataPointUploadService.deleteUploadFile(id));
    }

    @PostMapping("/process/{id}")
    public JsonResult processFile(@PathVariable("id") Long id) {
        dataPointUploadService.processFile(id);
        return JsonResult.ok();
    }

    @PostMapping("/interrupt/process/{id}")
    public JsonResult interruptProcess(@PathVariable("id") Long id) {
        dataPointUploadService.interruptProcess(id);
        return JsonResult.ok();
    }

    @GetMapping("/{id}")
    public JsonResult get(@PathVariable("id") Long id) {
        return JsonResult.ok(dataPointUploadService.getUploadInfo(id));
    }

    @GetMapping("/list")
    public JsonResult page(DataPointUploadQueryDTO dto) {
        return JsonResult.ok(new PageInfo<>(dataPointUploadService.listUploadInfo(dto)));
    }

    @GetMapping("/spaceInfo")
    public JsonResult spaceInfo(@Validated RemoteServerDTO dto) {
        return JsonResult.ok(dataPointUploadService.getDiskSpaceInfo(dto));
    }

    @GetMapping("/catalogs")
    public JsonResult catalogs() {
        return JsonResult.ok(dataPointUploadService.getTDEngineDBNames());
    }

    @GetMapping("/files/{uploadId}")
    public JsonResult getUploadFiles(@PathVariable("uploadId") Long uploadId) {
        return JsonResult.ok(dataPointUploadService.getUploadFiles(uploadId));
    }

    @GetMapping("/upload/progress/{uploadId}")
    public JsonResult getUploadFileProgress(@PathVariable("uploadId") Long uploadId) {
        return JsonResult.ok(dataPointUploadService.getUploadFileProgress(uploadId));
    }

    @GetMapping("/import/files")
    public JsonResult getImportFiles(@Validated DataPointImportQueryDTO dto) {
        return JsonResult.ok(PageHelper.startPage(dto.getPage(), dto.getSize(), dto.getOrderBy()).doSelectPageInfo(() -> dataPointUploadService.getImportFiles(dto)));
    }

    @GetMapping("/import/progress/{uploadId}")
    public JsonResult getImportProgress(@PathVariable("uploadId") Long uploadId) {
        return JsonResult.ok(dataPointUploadService.getImportProgress(uploadId));
    }

    @DeleteMapping("/import/{id}")
    public JsonResult deleteImportFile(@PathVariable("id") Long id) {
        return JsonResult.ok(dataPointUploadService.deleteImportFile(id));
    }

    @PostMapping("/exec/command")
    public JsonResult execCommand(@RequestBody ExecCommand exec) throws IOException {
        return JsonResult.ok(CommandUtil.execCommand(exec));
    }

    /**
     * 获取测点关联数据源
     * 目前只支持数据库类型数据源
     * 由于没有分组（时序、MPP等）信息，暂时写死
     * @author: wx
     */
    @GetMapping("/db/tree")
    public JsonResult getDBTree(@RequestParam(value = "key", required = false) String key) {
        return JsonResult.ok(dbDataSourceService.getDBTree(key));
    }

    /**
     * 分页获取数据源表
     * @param dto
     * @author: wx
     */
    @GetMapping("/ds/tb")
    public JsonResult getDBTree(@Validated TableQueryDTO dto) {
        return JsonResult.ok(new PageInfo<>(dbDataSourceService.getDSTable(dto)));
    }

    /**
     * 获取超级表标签（TDEngine）
     * @param dto
     * @return
     * @author: wx
     */
    @GetMapping("/st/tags")
    public JsonResult getSTTags(@Validated STableTagQueryDTO dto) {
        return JsonResult.ok(dbDataSourceService.getSTableTags(dto));
    }

    /**
     * 获取表字段
     * @param datasourceId
     * @param tableName
     * @return
     * @author: wx
     */
    @GetMapping("/tb/columns")
    public JsonResult getTableColumns(@RequestParam("datasourceId") Long datasourceId, @RequestParam("tableName") String tableName) {
        return JsonResult.ok(dbDataSourceService.getTableTitle(datasourceId, tableName));
    }

    /**
     * 关联数据源
     * @param dto
     * @author: wx
     */
    @PostMapping("/bind/ds")
    public JsonResult bindDatasource(@Validated @RequestBody BindDatasourceDTO dto) {
        dataPointService.bindDatasource(dto);
        return JsonResult.ok();
    }

}
