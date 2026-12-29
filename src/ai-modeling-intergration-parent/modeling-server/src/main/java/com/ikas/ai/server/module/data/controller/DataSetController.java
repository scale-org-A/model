package com.ikas.ai.server.module.data.controller;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StopWatch;
import com.ikas.ai.handle.DatasetShowSerializeHandler;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.data.dto.request.DataCollectionReqDTO;
import com.ikas.ai.server.module.data.dto.request.DataSetCopyFromCollectionDTO;
import com.ikas.ai.server.module.data.dto.request.DownLoadFromCollectionDTO;
import com.ikas.ai.server.module.data.dto.request.OfflineFileDataReqDTO;
import com.ikas.ai.server.module.data.entity.DataSet;
import com.ikas.ai.server.module.data.enums.DataSetTypeEnum;
import com.ikas.ai.server.module.data.service.DataSetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 建模中心-建模平台-数据集管理模块管理类
 *
 * @author hubowei
 */
@Slf4j
@RestController
@RequestMapping("/mode/dataset")
public class DataSetController {

    /**
     * 服务对象
     */
    @Resource
    private DataSetService dataSetService;

    /**
     * 从算子节点输出的集合保存为数据集
     *
     * @param dataSetCopyFromCollectionDTO
     * @return
     */
    @PostMapping("/saveDataSetCopyFromCollection")
    public String saveDataSetCopyFromCollection(@RequestBody DataSetCopyFromCollectionDTO dataSetCopyFromCollectionDTO) {
        try {
            StopWatch s = new StopWatch();
            s.start();
            SysUser user = LoginHelper.getLoginUser();
            dataSetCopyFromCollectionDTO.setCreateName(user.getUserName());
            dataSetCopyFromCollectionDTO.setTenantId(user.getTenantId());
            DataSet dataset = this.dataSetService.createDatasetFromCollection(dataSetCopyFromCollectionDTO);
            s.stop();
            return JsonResult.success(dataset);
        } catch (Exception e) {
            log.error("复制表失败,", e);
            return JsonResult.error("复制表失败," + e.getMessage()).toJSON();
        }
    }

    /**
     * 提交离线文件信息 -- 新版接口
     * @param offlineFileDataReqDTO
     * @return
     */
    @PostMapping("/submitOfflineFileData")
    public JsonResult submitOfflineFileData(@RequestBody @Validated OfflineFileDataReqDTO offlineFileDataReqDTO){
        dataSetService.submitOfflineFileData(offlineFileDataReqDTO);
        return JsonResult.ok();
    }


    /**
     * 数据预览服务（工程内数据集和分享数据集）
     *
     * @param collectionName 数据集
     * @return
     */
    @GetMapping("/dataView/{collectionName}/{pageNum}/{pageSize}")
    public String dataView(@PathVariable("collectionName") String collectionName,
                           @PathVariable("pageNum") Long pageNum,
                           @PathVariable("pageSize") Long pageSize) {
        StopWatch s = new StopWatch();
        s.start();
        Map map = dataSetService.dataViewByClickHouse(collectionName, pageNum, pageSize);
        s.stop();
        log.info("dataView elapsed time in milliseconds: " + s.getElapsedTime());
        JsonResult jsonResult = JsonResult.ok(map);
        return jsonResult.toJSONForConfig(DatasetShowSerializeHandler.instance());
    }

    /**
     * 数据管理-删除数据
     *
     * @param ids 主键结合
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    public String delete(@RequestParam("ids") List<Long> ids) {
        Assert.state(ids != null && ids.size() > 0, "请选择要删除的数据行");
        dataSetService.delete(ids);
        return JsonResult.success();
    }
    /**
     * 查询数据集左侧列表
     *
     * @param modelProjectId
     * @param type           0为File, 2为存档文件(算法生成后的数据集复制而来)
     * @return
     */
    @GetMapping("/data/list")
    public String dataSetByTypeList(@RequestParam("modelProjectId") Long modelProjectId,
                                    @RequestParam("type") Integer type) {
        return JsonResult.success(this.dataSetService.dataSetByTypeList(modelProjectId, type));
    }

    /**
     * 根据dataSetId查询table的列名
     *
     * @param datasetId
     * @return
     */
    @GetMapping("/columns")
    public JsonResult columnsByDataSetId(@RequestParam("datasetId") Long datasetId) {
        return JsonResult.ok(this.dataSetService.columns(datasetId));
    }

    /**
     * 根据dataSet的collectioName查询table的列名
     *
     * @param collectioName
     * @return
     */
    @GetMapping("/columnsByCollectioName")
    public JsonResult columns(@RequestParam("collectioName") String collectioName) {
        return JsonResult.ok(this.dataSetService.columns(collectioName));
    }


    /**
     * 画布读取数据集数据
     *
     * @param modelProjectId
     * @return
     */
    @GetMapping("/treelist")
    public String dataSetList(@RequestParam("modelProjectId") Long modelProjectId) {
        return JsonResult.success(this.dataSetService.dataSetList(modelProjectId));
    }

    /**
     * 数据集详情接口(静态数据输入组件下拉列表数据反显)
     * @param id
     * @return
     */
    @GetMapping("/details/{id}")
    public String details(@PathVariable("id") String id) {
        return JsonResult.success(dataSetService.details(id));
    }

    /**
     * 根据集合名读取数据(流程产生的数据集)
     * 执行流程对应组件生成的数据集结果列表查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/dataView/collectionName")
    public String collectionNameDataView(@RequestBody DataCollectionReqDTO dto) {
        Map map = dataSetService.dataViewByCollectionName(dto);
        JsonResult jsonResult = JsonResult.ok(map);
        return jsonResult.toJSONForConfig(DatasetShowSerializeHandler.instance());
    }


    /**
     * 下载数据集到cvs文件中
     *
     * @param modelProjectId
     * @param collectionName
     * @param datasetName
     *
     * @return
     */
    @GetMapping(value = "/downLoadCollection", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public void downLoadCollection(HttpServletResponse response, @RequestParam("modelProjectId") Long modelProjectId,
                                     @RequestParam("collectionName") String collectionName,
                                     @RequestParam("datasetName") String datasetName) {
            log.info("downLoadCollection start");
            DownLoadFromCollectionDTO dto = new DownLoadFromCollectionDTO();
            dto.setModelProjectId(modelProjectId);
            dto.setCollectionName(collectionName);
            dto.setDatasetName(datasetName);
            dataSetService.downLoadCollection(response, dto);
    }

    /**
     * 删除数据集引用
     * @param tableName
     * @return
     */
    @PostMapping("/removeReference/{tableName}")
    public JsonResult removeReference(@PathVariable("tableName") String tableName) {
        return JsonResult.ok(dataSetService.removeReference(tableName));
    }

    /**
     * 增加数据集引用
     * @param tableName
     * @return
     */
    @PostMapping("/addReference/{tableName}")
    public JsonResult addReference(@PathVariable("tableName") String tableName) {
        return JsonResult.ok(dataSetService.addReference(tableName));
    }

    /**
     * 尝试删除表
     * @param tableName
     * @return
     */
    @DeleteMapping("/tryDelete/{tableName}")
    public JsonResult tryDeleteTableName(@PathVariable("tableName") String tableName) {
        return JsonResult.ok(dataSetService.tryDeleteTableName(DataSetTypeEnum.SHARED.getType(), tableName));
    }

    /**
     * 尝试删除数据源
     */
    @DeleteMapping("/tryDeleteDataSource/{dataSourceId}")
    public JsonResult tryDeleteDataSource(@PathVariable("dataSourceId") Long dataSourceId) {
        return JsonResult.ok(dataSetService.tryDeleteDataSource(dataSourceId));
    }

    /**
     * 尝试删除数据视图
     */
    @DeleteMapping("/tryDeleteDataView/{dataViewId}")
    public JsonResult tryDeleteDataView(@PathVariable("dataViewId") Long dataViewId) {
        return JsonResult.ok(dataSetService.tryDeleteDataView(dataViewId));
    }

}