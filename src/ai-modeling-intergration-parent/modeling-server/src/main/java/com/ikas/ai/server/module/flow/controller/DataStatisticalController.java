package com.ikas.ai.server.module.flow.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.common.dataprovider.model.ViewExecuteParam;
import com.ikas.ai.common.dataprovider.model.ViewExecuteSourceParam;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.common.dataprovider.model.Column;
import com.ikas.ai.common.dataprovider.model.Dataframe;
import com.ikas.ai.server.module.flow.dto.PieChartDTO;
import com.ikas.ai.server.module.flow.dto.PieChartSourceDTO;
import com.ikas.ai.server.module.flow.model.ReSaveParam;
import com.ikas.ai.server.module.flow.service.DataStatisticalService;
import com.ikas.ai.server.module.flow.utils.LongParseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 数据统计控制类
 * @author dbh
 */
@Slf4j
@RestController
@RequestMapping("/data/statistical")
public class DataStatisticalController extends BaseController {

    /**
     * 获取ck数据库名称
     */
    @Resource
    private DataStatisticalService dataStatisticalService;


    /**
     * 获取x轴数据集合
     * @param tableName
     * @return
     */
    @GetMapping("/xColumns")
    public JsonResult xColumns(String tableName) throws Exception{
        List<Column> list = dataStatisticalService.xColumns(tableName);
        return JsonResult.ok(list);
    }

    /**
     * 获取y轴数据集合，只返回数值型和日期型数据
     * @return
     */
    @GetMapping("/yColumns")
    public JsonResult yColumns(String tableName) throws Exception{
        List<Column> list = dataStatisticalService.yColumns(tableName);
        return JsonResult.ok(list);
    }

    /**
     * 图表统计执行方法-本地在ClickHouse进行统计
     */
    @PostMapping("/execute")
    public JsonResult execute(@RequestBody @Valid ViewExecuteParam viewExecuteParam) throws Exception {
        Dataframe dataframe = dataStatisticalService.execute(viewExecuteParam);
        return JsonResult.ok(dataframe);
    }
    /**
     * 图表统计执行方法-远程数据源执行
     */
    @PostMapping("/executeSource")
    public JsonResult executeSource(@RequestBody @Valid ViewExecuteSourceParam viewExecuteParam) throws Exception {
        Dataframe dataframe = dataStatisticalService.executeSource(viewExecuteParam);
        return JsonResult.ok(dataframe);
    }

    /**
     * 饼图-静态数据
     * @param pieChartDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/pieChart")
    public JsonResult pieChart(@RequestBody @Valid PieChartDTO pieChartDTO) throws Exception {
        return JsonResult.ok(dataStatisticalService.pieChart(pieChartDTO));
    }

    /**
     * 饼图-动态数据
     * @param pieChartSourceDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/pieChart/source")
    public JsonResult pieChartSource(@RequestBody @Valid PieChartSourceDTO pieChartSourceDTO) throws Exception {
        return JsonResult.ok(dataStatisticalService.pieChartSource(pieChartSourceDTO));
    }

    /**
     * 另存为新的数据集
     * @param reSaveParam
     * @return
     */
    @PostMapping("/resave")
    public JsonResult reSaveDataSet(@RequestBody @Valid ReSaveParam reSaveParam) throws Exception{
        if(LongParseUtil.isLong(reSaveParam.getDataSetId())) {
            reSaveParam.setIsLocalSource(false);
        } else {
            reSaveParam.setIsLocalSource(true);
        }
        Boolean isLocalSource = reSaveParam.getIsLocalSource();
        String tableName = reSaveParam.getTableName();
        if(isLocalSource && StringUtil.isBlank(tableName)){
            throw new BusinessException("离线数据集表名必填");
        }
        dataStatisticalService.reSaveDataSet(reSaveParam);
        return JsonResult.ok();
    }

}
