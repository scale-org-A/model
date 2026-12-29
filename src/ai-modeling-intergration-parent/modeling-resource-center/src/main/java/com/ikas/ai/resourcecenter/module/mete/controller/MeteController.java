package com.ikas.ai.resourcecenter.module.mete.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.config.basic.EditGroup;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointHistoryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteOptionVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MetePageQueryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteRealTimeQueryVO;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointService;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2023/6/27 14:26
 */
@RestController
@RequestMapping("/mete")
public class MeteController extends BaseController {

    @Resource
    private MeteService meteService;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private DataPointService dataPointService;


    /**
     * 测点管理分页查询 -- 旧版本分页保留
     */
    @GetMapping("/pageList")
    public JsonResult pageList(MeteQueryDTO dto) {
        return JsonResult.ok(PageHelper.startPage(dto.getPage(), dto.getSize(), dto.getOrderBy()).doSelectPageInfo(() -> meteService.pageList(dto)));
    }

    /**
     * 分页查询-新版接口
     * @param metePageQueryDTO
     * @return
     */
    @GetMapping("/pageQuery")
    @Pageable(sortBy = "a.create_time" ,sortType = "desc")
    public JsonResult pageQuery(@Valid MetePageQueryDTO metePageQueryDTO){
        List<MetePageQueryVO> list = meteService.pageQuery(metePageQueryDTO);
        return JsonResult.ok(list);
    }

    /**
     * 查询可用测点
     * @param plantStationId
     * @return
     */
    @GetMapping("/selectAll/{plantStationId}")
    public JsonResult selectAll(@PathVariable("plantStationId") Long plantStationId){
        List<MeteOptionVO> list = meteService.selectAll(plantStationId);
        return JsonResult.ok(list);
    }
    /**
     * 测点数据实时查询
     * @param meteRealTimeQueryDTO
     * @return
     */
    @GetMapping("/realtimeQuery")
    public JsonResult realtime(@Valid MeteRealTimeQueryDTO meteRealTimeQueryDTO){
        if(meteRealTimeQueryDTO.getMeteIds().size() > 100){
            throw new BusinessException("最大支持查询100个测点实时值");
        }
        List<MeteRealTimeQueryVO> list = meteService.realtimeQuery(meteRealTimeQueryDTO);
        return JsonResult.ok(list);
    }

    /**
     * 测点新增
     * @return
     */
    @PutMapping
    public JsonResult add(@RequestBody @Validated MeteDTO dto) {
        meteService.add(dto);
        return JsonResult.ok();
    }

    /**
     * 测点删除
     */
    @DeleteMapping
    public JsonResult remove(@RequestParam(name = "ids", required = false) String ids,
                             @RequestParam Boolean checked,
                             @RequestParam(name = "plantStationId", required = false) Long plantStationId,
                             @RequestParam(name = "fuzzyMatch", required = false) String fuzzyMatch,
                             @RequestParam(name = "plantStationUnitIds", required = false) List<Long> plantStationUnitIds,
                             @RequestParam(name = "plantStationPointIds", required = false) List<Long> plantStationPointIds,
                             @RequestParam(name = "meteTypes", required = false) List<String> meteTypes) {
        meteService.remove(ids, checked, plantStationId, plantStationUnitIds, plantStationPointIds, meteTypes, fuzzyMatch, getUser());
        return JsonResult.ok();
    }

    /**
     * 测点更新
     */
    @PostMapping
    public JsonResult update(@RequestBody @Validated(value = {EditGroup.class}) MeteDTO dto) {
        meteService.update(dto);
        return JsonResult.ok();
    }

    /**
     * 模板下载
     */
    @GetMapping("/templateDownload")
    public void templateDownload(HttpServletResponse response) {
        meteService.templateDownload(response);
    }

    /**
     * 测点导入
     */
    @PostMapping("/upload")
    public JsonResult upload(@RequestParam("plantStationId") Long plantStationId, @RequestParam("file") MultipartFile file) {
        Map<String, Object> map = meteService.upload(plantStationId, file);
        return JsonResult.ok(map);
    }

    /**
     * 新版测点数据导入，不传文件，使用的minio文件解析数据写入
     * @param dataImportDTO
     * @return
     */
    @PostMapping("/importData")
    public JsonResult importData(@RequestBody @Validated DataImportDTO dataImportDTO){
        Map<String, Object> map = meteService.importData(dataImportDTO);
        return JsonResult.ok(map);
    }

    /**
     * 测点导入，临时下载
     */
    @RequestMapping("/tmpDownload")
    public void tmpDownload(String fileName, HttpServletResponse response) {
        String fileUploadPath = String.format("temp/%d/%s", getTenantId(), fileName);

        try {
            InputStream inputStream = myMinioClient.getInputstream("test-bucket", fileUploadPath);
            response.reset();
            response.setContentType("application/octet-stream");
            response.addHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"));
            ServletOutputStream outputStream = response.getOutputStream();
            byte[] b = new byte[1024];
            int len;
            //从输入流中读取一定数量的字节，并将其存储在缓冲区字节数组中，读到末尾返回-1
            while ((len = inputStream.read(b)) > 0) {
                outputStream.write(b, 0, len);
            }
            inputStream.close();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 测点导出
     */
    @GetMapping("/download")
    public void download(@RequestParam(name = "ids", required = false) String ids,
                         @RequestParam Boolean checked,
                         @RequestParam(name = "plantStationId", required = false) Long plantStationId,
                         @RequestParam(name = "fuzzyMatch", required = false) String fuzzyMatch,
                         @RequestParam(name = "plantStationUnitIds", required = false) List<Long> plantStationUnitIds,
                         @RequestParam(name = "plantStationPointIds", required = false) List<Long> plantStationPointIds,
                         @RequestParam(name = "meteTypes", required = false) List<String> meteTypes,
                         HttpServletResponse response) {
        Assert.notNull(plantStationId, "厂站ID必需");
        List<Long> idList = Lists.newArrayList();
        if(StringUtil.isNotBlank(ids)){
            String[] sps = ids.split(",");
            for (int i = 0; i < sps.length; i++) {
                idList.add(Long.valueOf(sps[i]));
            }
        }
        meteService.download(plantStationId, idList, checked, plantStationUnitIds, plantStationPointIds, meteTypes, fuzzyMatch, response, getUser());
    }

    /**
     * 关联数据源（已弃用）
     */
    @PostMapping("/associateDatasource")
    public JsonResult associateDatasource(@RequestBody MeteQueryDTO meteQueryDto) {
        return meteService.associateDatasource(meteQueryDto);
    }

    /**
     * 获取之前关联的数据源
     */
    @GetMapping("/getAssociateDatasource/{plantStationId}")
    public JsonResult getAssociateDatasource(@PathVariable("plantStationId") Long plantStationId) {
        return JsonResult.ok(meteService.getAssociateDatasource(plantStationId));
    }


    /**
     * 更新数据源
     */
    @PostMapping("/updateDatasource/{plantStationId}")
    public JsonResult updateDatasource(@PathVariable("plantStationId") Long plantStationId) {
        meteService.updateDatasource(plantStationId);
        return JsonResult.ok();
    }

    /**
     * 测点趋势查看(包含历史数据)（已弃用）
     */
    @GetMapping("/getMeteTendency")
    public JsonResult getMeteTendency(MeteTendencyQueryDto meteTendencyQueryDto) {
        JSONObject jsonObject = meteService.getMeteTendency(meteTendencyQueryDto);
        return JsonResult.ok(jsonObject);
    }


    /**
     * 生成数据集
     */
    @GetMapping("/generateDataset")
    public JsonResult generateDataset(MeteTendencyQueryDto meteTendencyQueryDto) {
        meteService.generateDataset(meteTendencyQueryDto);
        return JsonResult.ok();
    }

    /**
     * 历史数据（已弃用）
     */
    @GetMapping("/historyData")
    public JsonResult historyData(MeteTendencyQueryDto meteTendencyQueryDto, Integer size, Integer page) {
        return JsonResult.ok(meteService.historyData(meteTendencyQueryDto, size, page));
    }

    /**
     * 导出CSV（已弃用）
     */
    @GetMapping("/exportTendencyData")
    public void exportTendencyData(MeteTendencyQueryDto meteTendencyQueryDto, HttpServletResponse response) {
        meteService.exportTendencyData(meteTendencyQueryDto, response);
    }

//    /**
//     * 越限表
//     */
//    @GetMapping("/crossLineData")
//    public JsonResult crossLineData(MeteTendencyQueryDto meteTendencyQueryDto, Integer size, Integer page) {
//        return JsonResult.ok(meteService.crossLineData(meteTendencyQueryDto, size, page));
//    }

    /**
     * @desc: 获取测点越界数据
     * @author: wx
     * @date: 2023/8/23 14:13
     * @param: dto
     * @return:
     */
    @GetMapping("/getDataPointOutData")
    public JsonResult getDataPointOutData(@Validated DataPointOutQueryDTO dto) {
        return JsonResult.ok(dataPointService.getDataPointOut(dto));
    }

    /**
     * @desc: 获取测点信息和统计信息
     * @author: wx
     * @date: 2023/8/3 14:13
     * @param: dto
     * @return:
     */
    @GetMapping("/getDataPointInfo")
    public JsonResult getDataPointInfo(@Validated DataPointInfoQueryDTO dto) {
        return JsonResult.ok(dataPointService.getDataPointInfo(dto));
    }

    /**
     * @desc: 滚动获取测点数据
     * @author: wx
     * @date: 2023/8/3 14:13
     * @param: dto
     * @return:
     */
    @GetMapping("/getDataPointData")
    public JsonResult getDataPointData(@Validated DataPointDataQueryDTO dto) {
        return JsonResult.ok(dataPointService.getDataPointData(dto));
    }

    /**
     * @desc: 导出测点数据
     * @author: wx
     * @date: 2023/8/3 14:13
     * @param: dto
     * @return:
     */
    @GetMapping("/exportDataPointData")
    public void exportDataPointData(@Validated DataPointDataExportDTO dto, HttpServletResponse response) {
        //dataPointService.exportDataPointData(dto, response);
        dataPointService.exportMeteData(dto, response);
    }


    /**
     * 获取历史数据
     * @author: wx
     * @date: 2023/9/8 14:13
     * @param dto
     */
    @GetMapping("/getHistoryData")
    public JsonResult getHistoryData(@Validated DataPointHistoryQueryDTO dto) {
        //旧版接口
//        DataPointHistoryVO dataPointHistory = dataPointService.getDataPointHistory(dto);
        // 新版修改后接口
        DataPointHistoryVO dataPointHistory = dataPointService.getMetesDataHistory(dto);
        return JsonResult.ok(dataPointHistory);
    }



    /**
     * 获取测点详情
     * @author: wx
     * @param dto
     * @return
     */
    @GetMapping("/getDataPointDetail")
    public JsonResult getDataPointDetail(@Validated DataPointDetailQueryDTO dto) {
        return JsonResult.ok(dataPointService.getDataPointDetail(dto));
    }

    /**
     * 获取已经关联数据源的测点配置
     *
     * @return
     */
    @Pageable()
    @GetMapping("/getMeteConfigForMeteInfoComponent")
    public JsonResult getMeteConfigForMeteInfoComponent(MeteInputComponentQueryDTO meteInputComponentQueryDTO) {
        return JsonResult.ok(meteService.getMeteConfigForMeteInfoComponent(meteInputComponentQueryDTO));
    }

    /**
     * 获取测点区间数据
     * @param intervalDataQueryDTO
     * @return
     */
    @GetMapping("/getIntervalData")
    public JsonResult getIntervalData(IntervalDataQueryDTO intervalDataQueryDTO) {
        return JsonResult.ok(dataPointService.getIntervalData(intervalDataQueryDTO));
    }

//
//    @GetMapping("/createBucket")
//    public void copyFile(String bucket) {
//        minioService.createBucket(bucket);
//    }
//
//    @PostMapping("/testUpload")
//    public void testUpload(String bucket, String object, @RequestParam("file") MultipartFile file) throws Exception{
//        object = object + file.getOriginalFilename();
//        minioService.uploadFile(bucket, object, file.getInputStream());
//    }
//
//    @PostMapping("/buildData/{flag}")
//    public void buildData(@PathVariable String flag) {
//        List<Table10002> list1 = new ArrayList<>();
//        List<Table10003> list2 = new ArrayList<>();
//        List<Table10004> list3 = new ArrayList<>();
//        Date currentDate = new Date(2022-1900, 1, 1);
//        List<Date> dateList = new ArrayList<>();
//        int count = 0;
//        while (count < 5000) { // generate up to 5000 data points
//            dateList.add(currentDate);
//            currentDate = new Date(currentDate.getTime() + Duration.ofHours(1).toMillis()); // 使用新日期对象表示下一个时间点
//            count++;
//        }
//        if (flag.equals("1")) {
//            for (int i = 0; i < 5000; i++) {
//                Date date = dateList.get(i);
//                Table10002 table10002 = new Table10002();
//                Random random1 = new Random();
//                double number1 = random1.nextDouble() * 100 + 1;
//                table10002.setDate(date);
//                table10002.setValue(Double.toString(number1));
//                list1.add(table10002);
//            }
//        } else if (flag.equals("2")) {
//            for (int i = 0; i < 5000; i++) {
//                Date date = dateList.get(i);
//                Table10003 table10003 = new Table10003();
//                Random random2 = new Random(); // 创建一个随机数生成器
//                double randomNumber = random2.nextDouble() * 900 + 100; // 生成一个0-900的双精度浮点型数字，再加上100
//                if (randomNumber >= 100 && randomNumber <= 1000) { // 判断生成的数字是否在100-1000内
//                } else {
//                    randomNumber = 1000d;
//                }
//                table10003.setDate(date);
//                table10003.setValue(Double.toString(randomNumber));
//                list2.add(table10003);
//            }
//        } else {
//            for (int i = 0; i < 5000; i++) {
//                Date date = dateList.get(i);
//                Table10004 table10004 = new Table10004();
//                Random random3 = new Random(); // 创建一个随机数生成器
//                double randomNum = random3.nextDouble() * 10 + 1; // 生成一个0-9的双精度浮点型数字，再加上1
//                if (randomNum >= 1 && randomNum <= 10) { // 判断生成的数字是否在1-10内
//                    System.out.println("生成的数字为：" + randomNum);
//                } else {
//                    randomNum = 9;
//                }
//                table10004.setDate(date);
//                table10004.setValue(Double.toString(randomNum));
//                list3.add(table10004);
//            }
//        }
//        service1.saveBatch(list1);
//        service2.saveBatch(list2);
//        service3.saveBatch(list3);
//    }
}
