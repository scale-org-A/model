package com.ikas.ai.resourcecenter.module.mete.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.db.DbUtil;
import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityListHandler;
import cn.hutool.db.sql.SqlExecutor;
import cn.hutool.poi.excel.BigExcelWriter;
import cn.hutool.poi.excel.ExcelUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.*;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetService;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableDefinitionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.handler.DBDataPointDSHandler;
import com.ikas.ai.resourcecenter.module.mete.handler.jdbc.JDBCSupportDBHandler;
import com.ikas.ai.resourcecenter.module.mete.model.*;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteOptionVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MetePageQueryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteRealTimeQueryVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteStatisticsVo;
import com.ikas.ai.resourcecenter.module.mete.service.*;
import com.ikas.ai.resourcecenter.module.mete.utils.ExportCSVUtil;
import com.ikas.ai.resourcecenter.module.mete.utils.NumberUtil;
import com.ikas.ai.resourcecenter.module.mete.utils.SQLUtil;
import com.ikas.ai.resourcecenter.utils.JacksonUtil;
import com.ikas.ai.utils.FileUtil;
import com.ikas.dataprovider.model.Column;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.dhatim.fastexcel.reader.ReadableWorkbook;
import org.dhatim.fastexcel.reader.Row;
import org.dhatim.fastexcel.reader.Sheet;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author: wang.qining
 * @date: 2023/6/27 14:35
 */
@Service
@Slf4j
@DSTransactional
@SuppressWarnings("all")
public class MeteServiceImpl extends ServiceImpl<MeteDao, Mete> implements MeteService {

    //"公式计算_formulaCalculation", "原始测点_primitiveMete", "性能计算_propertyCalculation"
    private static final Map<String, String> METE_SOURCE_MAP = str2Map("公式计算_formulaCalculation,原始测点_primitiveMete,性能计算_propertyCalculation");
    //单元: "公用机组_publicSet", "#1机组_set1", "#2机组_set2"
    private static final Map<String, String> METE_SET_TYPE_MAP = str2Map("公用机组_publicSet,#1机组_set1,#2机组_set2");
    //"模拟量_simulate", "开关量_switch"
    private static final Map<String, String> METE_TYPE_MAP = str2Map("模拟量_simulate,开关量_switch");
    //"化学_chemistry","脱硫_desulfurization","电气_electrical","供热_heating","继保_relayProtection","汽机_steamTurbine","热控_thermalControl","热工_thermalEngineering"
    private static final Map<String, String> METE_PROFESSION_MAP = str2Map("化学_chemistry,脱硫_desulfurization,电气_electrical,供热_heating,继保_relayProtection, 汽机_steamTurbine,热控_thermalControl,热工_thermalEngineering");

    @Value("${mete_data_type}")
    private String dataType;
    @Value("${spring.clickhouse.datasource.cluster:cluster_ai_model}")
    private String clickhouseCluster;
    @Value("${mete.generate.dataset.prefix:t_mete_dataset_}")
    private String tableNamePrefix;
    //对应t_data_source中数据源的id
    @Value("${mete.generate.dataset.clickhouse.datasource.name:10000}")
    private Long clickhouseDatasourceId;
    @Value("${spring.clickhouse.datasource.database:default}")
    private String databaseName;
    @Value("${datasource.insert.batch.size:3000}")
    private int insertBatchSize;
    @Value("${data.point.query.batch.size:5000}")
    private int pageSize;

    @Resource
    private TendencyGroupService tendencyGroupService;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private DataSourceService dataSourceService;
    @Resource
    private ApiDataSourceService apiDataSourceService;
    @Resource
    private DataSetService dataSetService;
    @Resource
    private DataPointService dataPointService;
    @Resource
    private DataProviderService dataProviderService;
    @Resource
    private MeteDao meteDao;
    @Resource
    private PlantStationUnitService plantStationUnitService;
    @Resource
    private PlantStationPointService plantStationPointService;
    @Resource
    private PlantStationService plantStationService;
    @Resource
    private ClickhouseDAO clickhouseDAO;
    @Resource
    private DBDataPointDSHandler dbDataPointDSHandler;
    @Resource
    private JDBCSupportDBHandler jdbcSupportDBHandler;

    /**
     * 测点分页查询（附加测点实时数据）
     *
     * @param meteQueryDto
     * @return
     */
    public List<Mete> pageList(MeteQueryDTO meteQueryDto) {
        List<Mete> meteList = listUtil(meteQueryDto);
        //遍历获取测点实时值
        for (int i = 0; i < meteList.size(); i++) {
            Mete mete = meteList.get(i);
            //取测点实时值
            Double meteValue = dataPointService.getLastMeteValue(mete);
            mete.setMeteValue(meteValue);
        }
        return meteList;
    }

    /**
     * 新版本分页查询接口
     *
     * @param metePageQueryDTO
     * @return
     */
    public List<MetePageQueryVO> pageQuery(MetePageQueryDTO metePageQueryDTO) {
        List<MetePageQueryVO> meteList = meteDao.pageQuery(metePageQueryDTO);
        Map<Long, PlantStationUnit> unitMap = new HashMap<>();
        Map<Long, PlantStationPoint> pointMap = new HashMap<>();
        Set<Long> unitIds = meteList.stream().filter(item -> item.getPlantStationUnitId() != null)
                .map(MetePageQueryVO::getPlantStationUnitId).collect(Collectors.toSet());
        Set<Long> pointIds = meteList.stream().filter(item -> item.getPlantStationPointId() != null)
                .map(MetePageQueryVO::getPlantStationPointId).collect(Collectors.toSet());

        if (!unitIds.isEmpty()) {
            List<PlantStationUnit> units = plantStationUnitService.listByIds(unitIds);
            units.forEach(unit -> unitMap.put(unit.getId(), unit));
        }

        if (!pointIds.isEmpty()) {
            List<PlantStationPoint> points = plantStationPointService.listByIds(pointIds);
            points.forEach(point -> pointMap.put(point.getId(), point));
        }

        meteList.forEach(item -> {
            item.setPlantStationUnitName(unitMap.get(item.getPlantStationUnitId()) != null ? unitMap.get(item.getPlantStationUnitId()).getName() : null);
            item.setPlantStationPointName(pointMap.get(item.getPlantStationPointId()) != null ? pointMap.get(item.getPlantStationPointId()).getName() : null);
        });
        return meteList;
    }

    /**
     * 实时数据查询
     *
     * @param meteRealTimeQueryDTO
     * @return
     */
    public List<MeteRealTimeQueryVO> realtimeQuery(MeteRealTimeQueryDTO meteRealTimeQueryDTO) {
        List<MeteRealTimeQueryVO> list = new CopyOnWriteArrayList();
        Long plantStationId = meteRealTimeQueryDTO.getPlantStationId();
        List<Long> meteIds = meteRealTimeQueryDTO.getMeteIds();
        //遍历获取测点实时值
        meteIds.parallelStream().forEach(meteId -> {
            Map<String, Object> map = dataPointService.getLatestMeteValue(plantStationId, meteId + "");
            if (map != null && !map.isEmpty()) {
                Set<String> keySet = map.keySet();
                for (String key : keySet) {
                    MeteRealTimeQueryVO meteQueryDto = new MeteRealTimeQueryVO();
                    meteQueryDto.setMeteId(meteId);
                    meteQueryDto.setLastUpdateTime(key);
                    meteQueryDto.setMeteValue(map.get(key));
                    meteQueryDto.setState(1);
                    list.add(meteQueryDto);
                }
            }
        });
        return list;
    }


    private static Map<String, String> str2Map(String str) {
        return Arrays.stream(str.split(","))
                .map(item -> item.split("_"))
                .collect(Collectors.toMap((array) -> array[0],
                        (array) -> array[1]));
    }

    public void add(MeteDTO dto) {
        Mete mete = new Mete();
        BeanUtils.copyProperties(dto, mete);
        mete.setDataType(dataType);
        mete.setState(0);
        mete.setMeteId(IdWorker.getId() + "");
        save(mete);
    }

    public void remove(String ids) {
        String[] split = ids.split(",");
        for (String s : split) {
            this.removeById(Long.parseLong(s));
        }
    }

    public void update(MeteDTO dto) {
        Mete mete = getById(dto.getId());
        if (mete == null) {
            throw new BusinessException("修改测点失败：测点不存在");
        }
        BeanUtils.copyProperties(dto, mete);
        updateById(mete);
    }


    public List<Mete> getLoginUserMeteList(Long plantStationId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        return list(new LambdaQueryWrapper<Mete>()
                .eq(plantStationId != null, Mete::getPlantStationId, plantStationId)
                .eq(Mete::getTenantId, loginUser.getTenantId())
                .eq(Mete::getCreateBy, loginUser.getUserName())
                .orderByDesc(Mete::getId));
    }

    public List<Mete> getLoginUserMeteList(Long plantStationId, SysUser user, List<Long> plantStationUnitId, List<Long> plantStationPointId, List<String> meteType, String fuzzyMatch) {
        return list(new LambdaQueryWrapper<Mete>()
                .eq(plantStationId != null, Mete::getPlantStationId, plantStationId)
//                .eq(Mete::getCreateBy, user.getUserName())
                .in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(meteType), Mete::getMeteType, meteType)
                .in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(plantStationUnitId), Mete::getPlantStationUnitId, plantStationUnitId)
                .in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(plantStationPointId), Mete::getPlantStationPointId, plantStationPointId)
                .and(StringUtils.isNotBlank(fuzzyMatch), q -> q.like(Mete::getMeteCode, fuzzyMatch).or().like(Mete::getMeteName, fuzzyMatch))
                .orderByDesc(Mete::getId));
    }

    public List<Mete> listUtil(MeteQueryDTO meteQueryDto) {
        if (meteQueryDto.getPlantStationId() == null) {
            return Collections.emptyList();
        }
        SysUser loginUser = LoginHelper.getLoginUser();
        String[] setTypeArr = StringUtil.split(meteQueryDto.getSetTypes(), ",", -1);
        String[] professionArr = StringUtil.split(meteQueryDto.getProfessions(), ",", -1);
        Map<String, Object> paramMap = new HashMap<>();
        String fuzzyMatch = StrUtil.blankToDefault(meteQueryDto.getFuzzyMatch(), "");
        paramMap.put("plantStationId", meteQueryDto.getPlantStationId());
        paramMap.put("fuzzyMatch", fuzzyMatch.toLowerCase(Locale.ROOT));
        paramMap.put("setTypeArr", setTypeArr);
        paramMap.put("professionArr", professionArr);
        paramMap.put("createBy", loginUser.getUserName());
        paramMap.put("tenantId", loginUser.getTenantId());
        return meteDao.pageList(paramMap);
    }

    public void templateDownload(HttpServletResponse response) {
        String fileName = "测点数据模板.xlsx";
        InputStream inputStream;
        try {
            inputStream = myMinioClient.getInputstream("test-bucket", fileName);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException(e.getMessage());
        }
        FileUtil.downLoadByStream(response, inputStream, fileName);
    }

    //上传文件
    public Map<String, Object> upload(Long plantStationId, MultipartFile file) {
        log.info("开始上传测点文件");
        StopWatch watch = new StopWatch();
        watch.start();
        String fileName = DateTimeUtil.getSimpleDateTimeString() + file.getOriginalFilename();
        if (!"xlsx".equalsIgnoreCase(FilenameUtils.getExtension(fileName))) {
            throw new BusinessException("只支持上传xlsx格式的excel文件");
        }

        SysUser loginUser = LoginHelper.getLoginUser();
        Long tenantId = loginUser.getTenantId();
        Map<String, Object> resultMap = Maps.newHashMap();
        int total = 0;
        int successCount = 0;
        ReadableWorkbook wb = null;
        int savaMeteSize = 5000;
        int saveMeteExportSize = 10000;
        List<Mete> insertList = new ArrayList<>(savaMeteSize);
        List<MeteExportDTO> exportDTOList = new ArrayList<>(saveMeteExportSize);
        //校验文件路径
        String checkedFileName = "result-" + fileName;
        //线程多了insert update 会发生死锁
        ExecutorService saveMeteService = ThreadUtil.newFixedExecutor(1, 100, "thread-upload-mete-", true);
        ExecutorService writeExcelService = ThreadUtil.newFixedExecutor(1, 100, "thread-write-excel-", true);

        try {
            //查询机组ID集合
            List<PlantStationUnit> plantStationUnitIds = plantStationUnitService.selectPlantStationUnitIdList(plantStationId);
            Map<String, Long> mapUnit = plantStationUnitIds.stream().collect(Collectors.toMap(PlantStationUnit::getName, PlantStationUnit::getId));
            //查询通用点名ID集合
            List<PlantStationPoint> plantStationPointIds = plantStationPointService.selectPlantStationPointIdList(plantStationId);
            Map<String, Long> mapPoint = plantStationPointIds.stream().collect(Collectors.toMap(PlantStationPoint::getName, PlantStationPoint::getId));

            BigExcelWriter bigExcelWriter = initBigExcelWriter();
            if (bigExcelWriter == null) {
                throw new BusinessException("初始化对象错误");
            }
            bigExcelWriter.addHeaderAlias("result", "导入结果信息");
            wb = new ReadableWorkbook(file.getInputStream());
            Sheet sheet = wb.getFirstSheet();
            try (Stream<Row> rows = sheet.openStream()) {
                Iterator<Row> it = rows.iterator();
                Row row = it.next();
                while (it.hasNext()) {
                    row = it.next();
                    total++;
                    //测点编码	测点名称	源点	单位	测点类型 厂站机组 通用点名	L值	LL值	H值	HH值
                    List<String> errorListMsg = new ArrayList<>();
                    MeteExportDTO exportDTO = new MeteExportDTO();
                    Mete mete = trans2Mete(row, exportDTO, errorListMsg, loginUser, plantStationId, mapUnit, mapPoint);
                    exportDTOList.add(exportDTO);
                    if (CollUtil.isEmpty(errorListMsg)) {
                        successCount++;
                        insertList.add(mete);
                    }
                    if (exportDTOList.size() == saveMeteExportSize) {
                        List<MeteExportDTO> finalExportDTOList = exportDTOList;
                        writeExcelService.execute(() -> bigExcelWriter.write(finalExportDTOList));
                        exportDTOList = new ArrayList<>(saveMeteExportSize);
                    }
                    if (insertList.size() == savaMeteSize) {
                        List<Mete> finalInsertList = insertList;
                        saveMeteService.execute(() -> meteDao.saveOrUpdateBatch(finalInsertList));
                        insertList = new ArrayList<>(savaMeteSize);
                    }
                }
            }
            if (exportDTOList.size() > 0) {
                List<MeteExportDTO> finalExportDTOList = exportDTOList;
                writeExcelService.execute(() -> bigExcelWriter.write(finalExportDTOList));
            }
            if (insertList.size() > 0) {
                List<Mete> finalInsertList = insertList;
                saveMeteService.execute(() -> meteDao.saveOrUpdateBatch(finalInsertList));
            }
            saveMeteService.shutdown();
            writeExcelService.shutdown();
            if (!saveMeteService.awaitTermination(10, TimeUnit.MINUTES)) {
                log.error("Threads didn't finish in 10 minutes!");
            }
            if (!saveMeteService.awaitTermination(10, TimeUnit.MINUTES)) {
                log.error("writeExcelService Threads didn't finish in 10 minutes!");
            }
            FileOutputStream fileOutputStream = new FileOutputStream(checkedFileName);
            bigExcelWriter.flush(fileOutputStream, true);
            bigExcelWriter.close();
            //保存到minio
            String finalCheckedFileName = checkedFileName;
            ThreadUtil.execAsync(() -> {
                String minioPath = String.format("temp/%d/%s", tenantId, finalCheckedFileName);
                FileInputStream fileInputStream = null;
                try {
                    fileInputStream = new FileInputStream(finalCheckedFileName);
                    myMinioClient.uploadFile("test-bucket", minioPath, fileInputStream);
                } catch (Exception e) {
                    log.error("minio保存失败，minioPath；{}， errmsg:{}", minioPath, e.getMessage());
                } finally {
                    IoUtil.close(fileInputStream);
                    File checkedFile = new File(finalCheckedFileName);
                    if (checkedFile.exists()) {
                        checkedFile.delete();
                    }
                }
            });
            resultMap.put("checkedFileName", checkedFileName);
            resultMap.put("fileName", checkedFileName);
            resultMap.put("total", total);
            resultMap.put("successCount", successCount);
            resultMap.put("failCount", total - successCount);
            return resultMap;
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BusinessException(e.getMessage());
        } finally {
            watch.stop();
            log.info("上传总耗时:{} s", watch.getElapsedTimeSecs());
            try {
                if (wb != null) {
                    wb.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 新版测点数据导入接口 --- modify by dbh TODO
     *
     * @param dataImportDTO
     * @return
     */
    @Override
    public Map<String, Object> importData(DataImportDTO dataImportDTO) {
        Long plantStationId = dataImportDTO.getPlantStationId();
        StopWatch watch = new StopWatch();
        watch.start();
        String fileName = DateTimeUtil.getSimpleDateTimeString() + "." + dataImportDTO.getExt();
        if (!"xlsx".equalsIgnoreCase(FilenameUtils.getExtension(fileName))) {
            throw new BusinessException("只支持上传xlsx格式的excel文件");
        }

        SysUser loginUser = LoginHelper.getLoginUser();
        Long tenantId = loginUser.getTenantId();
        Map<String, Object> resultMap = Maps.newHashMap();
        int total = 0;
        int successCount = 0;
        int savaMeteSize = 5000;
        int saveMeteExportSize = 10000;
        ReadableWorkbook wb = null;
        List<Mete> insertList = new ArrayList<>(savaMeteSize);
        List<MeteExportDTO> exportDTOList = new ArrayList<>(saveMeteExportSize);
        //校验文件路径
        String checkedFileName = "result-" + fileName;
        //线程多了insert update 会发生死锁
        ExecutorService saveMeteService = ThreadUtil.newFixedExecutor(1, 100, "thread-upload-mete-", true);
        ExecutorService writeExcelService = ThreadUtil.newFixedExecutor(1, 100, "thread-write-excel-", true);

        try {
            //查询机组ID集合
            List<PlantStationUnit> plantStationUnitIds = plantStationUnitService.selectPlantStationUnitIdList(plantStationId);
            Map<String, Long> mapUnit = plantStationUnitIds.stream().collect(Collectors.toMap(PlantStationUnit::getName, PlantStationUnit::getId));
            //查询通用点名ID集合
            List<PlantStationPoint> plantStationPointIds = plantStationPointService.selectPlantStationPointIdList(plantStationId);
            Map<String, Long> mapPoint = plantStationPointIds.stream().collect(Collectors.toMap(PlantStationPoint::getName, PlantStationPoint::getId));

            BigExcelWriter bigExcelWriter = initBigExcelWriter();
            if (bigExcelWriter == null) {
                throw new BusinessException("初始化对象错误");
            }
            bigExcelWriter.addHeaderAlias("result", "导入结果信息");
            InputStream inputstream = myMinioClient.getInputstream(dataImportDTO.getBucket(), dataImportDTO.getObjectName());
            wb = new ReadableWorkbook(inputstream);
            Sheet sheet = wb.getFirstSheet();
            try (Stream<Row> rows = sheet.openStream()) {
                Iterator<Row> it = rows.iterator();
                Row row = it.next();
                while (it.hasNext()) {
                    row = it.next();
                    total++;
                    //测点编码||测点名称||源点||单位||测点类型||厂站机组||通用点名||L值||LL值||H值||HH值
                    List<String> errorListMsg = new ArrayList<>();
                    MeteExportDTO exportDTO = new MeteExportDTO();
                    Mete mete = trans2Mete(row, exportDTO, errorListMsg, loginUser, plantStationId, mapUnit, mapPoint);
                    exportDTOList.add(exportDTO);
                    if (CollUtil.isEmpty(errorListMsg)) {
                        successCount++;
                        insertList.add(mete);
                    }
                    if (exportDTOList.size() == saveMeteExportSize) {
                        List<MeteExportDTO> finalExportDTOList = exportDTOList;
                        writeExcelService.execute(() -> bigExcelWriter.write(finalExportDTOList));
                        exportDTOList = new ArrayList<>(saveMeteExportSize);
                    }
                    if (insertList.size() == savaMeteSize) {
                        List<Mete> finalInsertList = insertList;
                        saveMeteService.execute(() -> meteDao.saveOrUpdateBatch(finalInsertList));
                        insertList = new ArrayList<>(savaMeteSize);
                    }
                }
            }
            if (exportDTOList.size() > 0) {
                List<MeteExportDTO> finalExportDTOList = exportDTOList;
                writeExcelService.execute(() -> bigExcelWriter.write(finalExportDTOList));
            }
            if (insertList.size() > 0) {
                List<Mete> finalInsertList = insertList;
                saveMeteService.execute(() -> meteDao.saveOrUpdateBatch(finalInsertList));
            }
            saveMeteService.shutdown();
            writeExcelService.shutdown();
            if (!saveMeteService.awaitTermination(10, TimeUnit.MINUTES)) {
                log.error("Threads didn't finish in 10 minutes!");
            }
            if (!saveMeteService.awaitTermination(10, TimeUnit.MINUTES)) {
                log.error("writeExcelService Threads didn't finish in 10 minutes!");
            }
            FileOutputStream fileOutputStream = new FileOutputStream(checkedFileName);
            bigExcelWriter.flush(fileOutputStream, true);
            bigExcelWriter.close();
            //保存到minio
            String finalCheckedFileName = checkedFileName;
            ThreadUtil.execAsync(() -> {
                String minioPath = String.format("temp/%d/%s", tenantId, finalCheckedFileName);
                FileInputStream fileInputStream = null;
                try {
                    fileInputStream = new FileInputStream(finalCheckedFileName);
                    myMinioClient.uploadFile("test-bucket", minioPath, fileInputStream);
                } catch (Exception e) {
                    log.error("minio保存失败，minioPath；{}， errmsg:{}", minioPath, e.getMessage());
                } finally {
                    IoUtil.close(fileInputStream);
                    File checkedFile = new File(finalCheckedFileName);
                    if (checkedFile.exists()) {
                        checkedFile.delete();
                    }
                }
            });
            resultMap.put("checkedFileName", checkedFileName);
            resultMap.put("fileName", checkedFileName);
            resultMap.put("total", total);
            resultMap.put("successCount", successCount);
            resultMap.put("failCount", total - successCount);
            return resultMap;
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            throw new BusinessException(e.getMessage());
        } finally {
            watch.stop();
            log.info("上传总耗时:{} s", watch.getElapsedTimeSecs());
            try {
                if (wb != null) {
                    wb.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private BigExcelWriter initBigExcelWriter() {
        try {
            BigExcelWriter bigWriter = ExcelUtil.getBigWriter();
            bigWriter.addHeaderAlias("meteId", "测点ID");
            bigWriter.addHeaderAlias("meteCode", "测点编码");
            bigWriter.addHeaderAlias("meteName", "测点名称");
            bigWriter.addHeaderAlias("sourcePoint", "源点");
            bigWriter.addHeaderAlias("unit", "单位");
            bigWriter.addHeaderAlias("meteType", "测点类型");
            bigWriter.addHeaderAlias("plantStationUnitId", "厂站机组");
            bigWriter.addHeaderAlias("plantStationPointId", "通用点名");
            bigWriter.addHeaderAlias("valueL", "L值");
            bigWriter.addHeaderAlias("valueLL", "LL值");
            bigWriter.addHeaderAlias("valueH", "H值");
            bigWriter.addHeaderAlias("valueHH", "HH值");
            return bigWriter;
        } catch (Exception e) {
            log.error("==============初始化BigExcelWriter对象出错==============");
        }
        return null;
    }

    private BigExcelWriter getBigExcelWriter() {
        try {
            BigExcelWriter bigWriter = ExcelUtil.getBigWriter();
            bigWriter.addHeaderAlias("meteId", "测点ID");
            bigWriter.addHeaderAlias("meteCode", "测点编码");
            bigWriter.addHeaderAlias("meteName", "测点名称");
            bigWriter.addHeaderAlias("sourcePoint", "源点");
            bigWriter.addHeaderAlias("unit", "单位");
            bigWriter.addHeaderAlias("meteType", "测点类型");
            bigWriter.addHeaderAlias("plantStationUnitName", "厂站机组");
            bigWriter.addHeaderAlias("plantStationPointName", "通用点名");
            bigWriter.addHeaderAlias("valueL", "L值");
            bigWriter.addHeaderAlias("valueLL", "LL值");
            bigWriter.addHeaderAlias("valueH", "H值");
            bigWriter.addHeaderAlias("valueHH", "HH值");
            return bigWriter;
        } catch (Exception e) {
            log.error("==============初始化BigExcelWriter对象出错==============");
        }
        return null;
    }

    //读取的数据转成mete对象
    private Mete trans2Mete(Row rowCells, MeteExportDTO exportDTO, List<String> errorMsgList, SysUser sysUser, Long plantStationId, Map<String, Long> mapUnit, Map<String, Long> mapPoint) {
        String meteId = IdWorker.getId() + "";
        Long plantUnitId = null;
        Long plantPointId = null;
        String meteCode = rowCells.getCellText(0);
        String meteName = rowCells.getCellText(1);
        String sourcePoint = rowCells.getCellText(2);
        String unit = rowCells.getCellText(3);
        String meteType = rowCells.getCellText(4);
        String plantUnitName = rowCells.getCellText(5);
        String plantPointName = rowCells.getCellText(6);
        String valueL = rowCells.getCellText(7);
        String valueLL = rowCells.getCellText(8);
        String valueH = rowCells.getCellText(9);
        String valueHH = rowCells.getCellText(10);
        if (StringUtil.isNotBlank(plantUnitName)) {
            plantUnitId = mapUnit != null ? mapUnit.get(plantUnitName) : null;
        }
        if (StringUtil.isNotBlank(plantPointName)) {
            plantPointId = mapPoint != null ? mapPoint.get(plantPointName) : null;
        }
        // Building the Mete object
        Mete mete = Mete.builder()
                .meteId(meteId)
                .meteCode(meteCode)
                .meteName(meteName)
                .sourcePoint(sourcePoint)
                .unit(unit)
                .meteType(meteType)
                .valueL(valueL)
                .valueLL(valueLL)
                .valueH(valueH)
                .valueHH(valueHH)
                .plantStationId(plantStationId)
                .plantStationUnitId(plantUnitId)
                .plantStationUnitName(plantUnitName)
                .plantStationPointId(plantPointId)
                .plantStationPointName(plantPointName)
                .state(0)
                .build();

        BeanUtils.copyProperties(mete, exportDTO);

        mete.setDataType(dataType);
        mete.setCreateBy(sysUser.getUserName());
        mete.setTenantId(sysUser.getTenantId());
        mete.setUpdateBy(sysUser.getUserName());

        if (StrUtil.isEmpty(meteId)) {
            errorMsgList.add("测点id不能为空");
        }
        if (StrUtil.isEmpty(mete.getMeteCode())) {
            errorMsgList.add("测点编码不能为空");
        }
        if (StrUtil.isEmpty(mete.getMeteName())) {
            errorMsgList.add("测点名称不能为空");
        }
        String meteType1 = METE_TYPE_MAP.get(mete.getMeteType());
        mete.setMeteType(meteType1);
        String valueL1 = mete.getValueL();
        if (StrUtil.isNotEmpty(valueL1)) {
            if (NumberUtil.isCanCalculate(valueL1)) {
                mete.setValueL(valueL1);
            } else {
                errorMsgList.add("valueL必须是可计算的数值");
            }
        }
        String valueLL1 = mete.getValueLL();
        if (StrUtil.isNotEmpty(valueLL1)) {
            if (NumberUtil.isCanCalculate(valueLL1)) {
                mete.setValueLL(valueLL1);
            } else {
                errorMsgList.add("valueLL必须是可计算的数值");
            }
        }
        String valueH1 = mete.getValueH();
        if (StrUtil.isNotEmpty(valueH1)) {
            if (NumberUtil.isCanCalculate(valueH1)) {
                mete.setValueH(valueH1);
            } else {
                errorMsgList.add("valueH必须是可计算的数值");
            }
        }
        String valueHH1 = mete.getValueHH();
        if (StrUtil.isNotEmpty(valueHH1)) {
            if (NumberUtil.isCanCalculate(valueHH1)) {
                mete.setValueHH(valueHH1);
            } else {
                errorMsgList.add("valueHH必须是可计算的数值");
            }
        }
        if (CollUtil.isNotEmpty(errorMsgList)) {
            exportDTO.setResult(StrUtil.join(",", errorMsgList));
        }
        return mete;
    }

    /**
     * 下载数据
     *
     * @param plantStationId
     * @param idList
     * @param response
     */
    public void download(Long plantStationId, List<Long> idList, Boolean checked, List<Long> plantStationUnitId, List<Long> plantStationPointId, List<String> meteType, String fuzzyMatch, HttpServletResponse response, SysUser user) {
        List<Mete> list = getLoginUserMeteList(plantStationId, user, plantStationUnitId, plantStationPointId, meteType, fuzzyMatch);
        if (checked) {
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(idList)) {
                //全选&&勾中，排除idList的数据
                list = list.stream().filter(i -> !idList.contains(i.getId())).collect(Collectors.toList());
            }
        } else {
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(idList)) {
                //未全选&&勾中，查询idList的数据
                list = list.stream().filter(i -> idList.contains(i.getId())).collect(Collectors.toList());
            } else {
                list = new ArrayList<>();
            }
        }
        Map<String, String> meteTypeMap = MapUtil.reverse(METE_TYPE_MAP);
        try {
            BigExcelWriter bigExcelWriter = getBigExcelWriter();
            bigExcelWriter.setOnlyAlias(true);
            List<MeteExportDTO> meteExportDTOList = new ArrayList<>(list.size());
            //查询通用点名和所属机组
            Map<Long, PlantStationUnit> unitMap = new HashMap<>();
            Map<Long, PlantStationPoint> pointMap = new HashMap<>();
            Set<Long> unitIds = list.stream().filter(item -> item.getPlantStationUnitId() != null)
                    .map(Mete::getPlantStationUnitId).collect(Collectors.toSet());
            Set<Long> pointIds = list.stream().filter(item -> item.getPlantStationPointId() != null)
                    .map(Mete::getPlantStationPointId).collect(Collectors.toSet());
            if (!unitIds.isEmpty()) {
                List<PlantStationUnit> units = plantStationUnitService.listByIds(unitIds);
                units.forEach(unit -> unitMap.put(unit.getId(), unit));
            }
            if (!pointIds.isEmpty()) {
                List<PlantStationPoint> points = plantStationPointService.listByIds(pointIds);
                points.forEach(point -> pointMap.put(point.getId(), point));
            }
            for (Mete mete : list) {
                MeteExportDTO meteExportDTO = com.ikas.ai.common.utils.BeanUtils.convert(mete, MeteExportDTO.class);
                meteExportDTO.setMeteType(meteTypeMap.get(mete.getMeteType()));
                meteExportDTO.setPlantStationUnitName(unitMap.get(mete.getPlantStationUnitId()) != null ? unitMap.get(mete.getPlantStationUnitId()).getName() : null);
                meteExportDTO.setPlantStationPointName(pointMap.get(mete.getPlantStationPointId()) != null ? pointMap.get(mete.getPlantStationPointId()).getName() : null);
                meteExportDTOList.add(meteExportDTO);
            }
            bigExcelWriter.write(meteExportDTOList);

            // 清空response
            response.reset();
            // 设置response的Header
            response.addHeader("Content-Disposition", "attachment;filename=" + "测点数据.xlsx");
            response.setContentType("application/octet-stream");
            OutputStream os = response.getOutputStream();
            bigExcelWriter.flush(os);
            bigExcelWriter.close();
        } catch (IOException e) {
            log.error("文件导出失败：" + e.getMessage());
            throw new BusinessException("文件导出失败：" + e.getMessage());
        }
    }


    public boolean meteAssociateDatasource(Long datasourceId) {
        LambdaQueryWrapper<Mete> meteLambdaQueryWrapper = Wrappers.<Mete>lambdaQuery()
                .eq(Mete::getState, 1)
                .eq(Mete::getTenantId, LoginHelper.getLoginUser().getTenantId())
                .and((wrapper) -> {
                    wrapper.eq(Mete::getDatasourceId, datasourceId)
                            .or().eq(Mete::getAssociateDatasourceId, datasourceId);
                });
        Long count = meteDao.selectCount(meteLambdaQueryWrapper);
        return count != null && count > 0;
    }

    @Override
    public PageInfo getMeteConfigForMeteInfoComponent(MeteInputComponentQueryDTO meteInputComponentQueryDTO) {
        PageUtil.configPageHelper(meteInputComponentQueryDTO.getPage(), meteInputComponentQueryDTO.getSize());
        LambdaQueryWrapper<Mete> meteLambdaQueryWrapper = Wrappers.<Mete>lambdaQuery()
                .eq(Mete::getState, 1)
                .eq(Mete::getTenantId, LoginHelper.getLoginUser().getTenantId())
                .gt(Mete::getDatasourceId, 0)
                .eq(Objects.nonNull(meteInputComponentQueryDTO.getPlantStationId()), Mete::getPlantStationId, meteInputComponentQueryDTO.getPlantStationId())
                .and(StringUtils.isNotEmpty(meteInputComponentQueryDTO.getMeteCode()), wrapper -> {
                    wrapper.like(Mete::getMeteCode, meteInputComponentQueryDTO.getMeteCode())
                            .or().like(Mete::getMeteName, meteInputComponentQueryDTO.getMeteCode());
                })
                .in(!CollectionUtils.isEmpty(meteInputComponentQueryDTO.getPlantStationPointIds()), Mete::getPlantStationPointId, meteInputComponentQueryDTO.getPlantStationPointIds())
                .in(!CollectionUtils.isEmpty(meteInputComponentQueryDTO.getPlantStationUnitIds()), Mete::getPlantStationUnitId, meteInputComponentQueryDTO.getPlantStationUnitIds())
                .in(!CollectionUtils.isEmpty(meteInputComponentQueryDTO.getMeteTypes()), Mete::getMeteType, meteInputComponentQueryDTO.getMeteTypes());
        List<Mete> metes = list(meteLambdaQueryWrapper);
        PageInfo pageInfo = new PageInfo(metes);
        if (CollectionUtil.isEmpty(metes)) {
            return pageInfo;
        }
        Map<Long, DataSource> dataSourceMap = Maps.newHashMap();
        List<Long> datasourceIds = metes.stream().map(Mete::getDatasourceId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(datasourceIds)) {
            List<DataSource> datasources = dataSourceService.listByIds(datasourceIds);
            if (!CollectionUtils.isEmpty(datasources)) {
                dataSourceMap = datasources.stream().collect(Collectors.toMap(DataSource::getId, Function.identity()));
            }
        }
        Map<Long, PlantStation> plantStationMap = Maps.newHashMap();
        List<Long> plantStationIds = metes.stream().map(Mete::getPlantStationId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(plantStationIds)) {
            List<PlantStation> plantStations = plantStationService.listByIds(plantStationIds);
            if (!CollectionUtils.isEmpty(plantStations)) {
                plantStationMap = plantStations.stream().collect(Collectors.toMap(PlantStation::getId, Function.identity()));
            }
        }
        List<JSONObject> array = Lists.newArrayList();
        for (Mete mete : metes) {
            JSONObject jsonObject = new JSONObject();

            JSONObject meteConfig = JSON.parseObject(JSON.toJSONString(mete));
            PlantStation plantStation = plantStationMap.get(mete.getPlantStationId());
            if (Objects.nonNull(plantStation)) {
                meteConfig.put("plantStationSame", plantStation.getName());
            }
            jsonObject.put("mete_config", meteConfig);

            JSONObject datasourceObject = new JSONObject();
            DataSource dataSource = dataSourceMap.get(mete.getDatasourceId());
            if (Objects.nonNull(dataSource)) {
                datasourceObject.put("name", dataSource.getName());
                datasourceObject.put("type", dataSource.getSubType());
                datasourceObject.put("config", JSON.parseObject(dataSource.getConfig()));
            }
            jsonObject.put("datasource_config", datasourceObject);
            array.add(jsonObject);
        }
        pageInfo.setList(array);
        return pageInfo;
    }

    @Override
    public void remove(String ids, Boolean checked, Long plantStationId, List<Long> plantStationUnitIds, List<Long> plantStationPointIds, List<String> meteTypes, String fuzzyMatch, SysUser user) {
        QueryWrapper<Mete> wrapper = new QueryWrapper<>();
        wrapper.eq("plant_station_id", plantStationId);
        wrapper.in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(meteTypes), "mete_type", meteTypes);
        wrapper.in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(plantStationUnitIds), "plant_station_unit_id", plantStationUnitIds);
        wrapper.in(org.apache.commons.collections4.CollectionUtils.isNotEmpty(plantStationPointIds), "plant_station_point_id", plantStationPointIds);
        wrapper.and(StringUtils.isNotBlank(fuzzyMatch), q -> q.like("mete_code", fuzzyMatch).or().like("mete_name", fuzzyMatch));
        if (checked) {
            if (StringUtils.isBlank(ids)) {
                //全选&&未勾中，删除该电厂全部
                meteDao.delete(wrapper);
            } else {
                //全选&&勾中，排除idList的数据
                List<String> list = Arrays.asList(ids.split(","));
                wrapper.notIn("id", list);
                meteDao.delete(wrapper);
            }
        } else {
            if (!StringUtils.isBlank(ids)) {
                //未全选&&勾中，删除idList的数据
                List<String> list = Arrays.asList(ids.split(","));
                meteDao.deleteBatchIds(list);
            }
        }
    }

    /**
     * 获取以前关联的数据源
     *
     * @return
     */
    public Map<String, Object> getAssociateDatasource(Long plantStationId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        LambdaQueryWrapper<Mete> meteLambdaQueryWrapper = Wrappers.<Mete>lambdaQuery()
                .eq(Mete::getPlantStationId, plantStationId)
                .eq(Mete::getTenantId, loginUser.getTenantId())
                .eq(Mete::getCreateBy, loginUser.getUserName())
                .eq(Mete::getState, 1)
                .last("limit 1");
//        List<Mete> meteList = meteDao.selectList(meteLambdaQueryWrapper);
        Mete mete = meteDao.selectOne(meteLambdaQueryWrapper);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("datasourceId", "");
        resultMap.put("tableName", "");
        resultMap.put("databaseName", "");
        resultMap.put("datasourceType", "");

//        if (!CollectionUtils.isEmpty(meteList)) {
        if (mete != null) {
//            Mete mete = meteList.get(0);
            resultMap.put("datasourceId", mete.getDatasourceId());
            resultMap.put("tableName", StringUtil.defaultString(mete.getTableName()));
            resultMap.put("databaseName", StringUtil.defaultString(mete.getDatabaseName()));

            //设置关联的数据源类型
            DataSource dataSource = dataSourceService.getById(mete.getDatasourceId());
            if (dataSource != null) {
                if (dataSource.getType() == DataSourceTypeEnum.API) {
                    resultMap.put("datasourceType", "apiDataSource");
                } else if (mete.getDatasourceId().equals(clickhouseDatasourceId)) {
                    resultMap.put("datasourceType", "meteTables");
                } else if (dataSource.getType() == DataSourceTypeEnum.JDBC) {
                    resultMap.put("datasourceType", "jdbcDataSource");
                }

                //TDEngine 关联到库
                if (StrUtil.containsIgnoreCase(dataSource.getSubType(), "TDEngine3")) {
                    resultMap.put("tableName", "");
                }
            }
        }
        return resultMap;
    }

    public JsonResult associateDatasource(MeteQueryDTO meteQueryDto) {
        try {
            if (updateDatasourceUtil(meteQueryDto)) {
                return JsonResult.ok();
            }
            return JsonResult.error("关联数据源失败");
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    public void updateDatasource(Long plantStationId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        List<Mete> list = lambdaQuery()
                .eq(Mete::getState, 1)
                .eq(Mete::getPlantStationId, plantStationId)
                .eq(Mete::getTenantId, loginUser.getTenantId())
                .eq(Mete::getCreateBy, loginUser.getUserName())
                .list();
        Mete mete;
        if (list != null && list.size() > 0) {
            mete = list.get(0);
        } else {
            throw new BusinessException("请先关联数据源");
        }
        Long datasourceId = mete.getDatasourceId();
        MeteQueryDTO meteQueryDto = MeteQueryDTO.builder().datasourceId(datasourceId)
                .tableName(mete.getTableName())
                .databaseName(mete.getDatabaseName())
                .plantStationId(plantStationId)
                .build();
        DataSource datasource = dataSourceService.getById(datasourceId);
        if (StrUtil.containsIgnoreCase(datasource.getSubType(), "TDEngine")) {
            //TDEngine 关联的是库
            meteQueryDto.setTableName("");
        }
        updateDatasourceUtil(meteQueryDto);
    }

    private boolean updateDatasourceUtil(MeteQueryDTO meteQueryDto) {
        Long datasourceId = meteQueryDto.getDatasourceId();
        DataSource datasource = dataSourceService.getById(datasourceId);
        DataSourceTypeEnum type = datasource.getType();
        List<Long> succeed = new ArrayList<>();
        List<Long> failed = new ArrayList<>();
        if (DataSourceTypeEnum.API == type) {
            // API
            List<Mete> meteList = this.getLoginUserMeteList(meteQueryDto.getPlantStationId());
            ApiDataSourceAccessDTO accessDTO = new ApiDataSourceAccessDTO();
            Map<String, Object> defaultParams = new HashMap<>();
            defaultParams.put("ids", meteList.stream().map(Mete::getMeteCode).collect(Collectors.joining(",")));
            defaultParams.put("type", 1);
            accessDTO.setParams(defaultParams);
            accessDTO.setId(datasourceId);
            String resultStr = apiDataSourceService.accessApiDataSource(accessDTO);
            //{"code":200,"msg":"成功","data":{"10MKA01CT307":1,"10MKA01CT311":0}}
            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            log.info("datasourceId:{}, API接口响应结果:{}", datasourceId, resultStr);
            if (!jsonObject.getInteger("code").equals(200)) {
                throw new BusinessException("关联API数据源异常");
            }
            Map<String, Integer> dataMap = (Map<String, Integer>) JSONObject.parse(jsonObject.getString("data"));
            for (Mete mete : meteList) {
                String meteCode = mete.getMeteCode();
                Integer meteCodeExist = dataMap.get(meteCode);
                if (meteCodeExist != null && meteCodeExist == 1) {
                    succeed.add(mete.getId());
                } else {
                    failed.add(mete.getId());
                }
            }
        } else if (StrUtil.containsIgnoreCase("JDBC,FILE,DIR", datasource.getType().name())) {
            try {
                if (StrUtil.containsIgnoreCase("FILE,DIR", (datasource.getType().name()))) {
                    JSONObject clickHouseObject = JSONObject.parseObject(datasource.getConfig());
                    String clusterTableName = clickHouseObject.getString("clusterTableName");
                    datasourceId = clickhouseDatasourceId; //约定写死clickhouse 数据源id
                    meteQueryDto.setTableName(clusterTableName);
                    DataSource clickHouseDataSource = dataSourceService.getById(datasourceId);
                    String databaseName = JSONObject.parseObject(clickHouseDataSource.getConfig()).getString("database");
                    meteQueryDto.setDatabaseName(databaseName);
                }

                if (StrUtil.containsIgnoreCase(datasource.getSubType(), "TDEngine")) {
                    // 获取所有表名，根据约定表名即为测点ID
                    Set<String> meteCodeList = dataProviderService.readTables(datasourceId + "", meteQueryDto.getDatabaseName());
                    getLoginUserMeteList(meteQueryDto.getPlantStationId()).forEach(mete -> {
                        String meteCode = mete.getMeteCode().toLowerCase();
                        if (meteCodeList.contains(meteCode)) {
                            succeed.add(mete.getId());
                        } else {
                            failed.add(mete.getId());
                        }
                    });
                } else {
                    TestExecuteParamDTO testExecuteParamDTO = new TestExecuteParamDTO();
                    testExecuteParamDTO.setDatabaseName(meteQueryDto.getDatabaseName());
                    testExecuteParamDTO.setSourceId(datasourceId + "");
                    testExecuteParamDTO.setTableName(meteQueryDto.getTableName());
                    testExecuteParamDTO.setCatalogName(datasource.getCatalog());
                    Set<Column> tableColumns = dataProviderService.readTableColumns(testExecuteParamDTO);
                    Set<String> meteCodeList = tableColumns.stream().map(column -> column.getName()[0]).collect(Collectors.toSet());
                    getLoginUserMeteList(meteQueryDto.getPlantStationId()).forEach(mete -> {
                        if (meteCodeList.contains(mete.getMeteCode())) {
                            succeed.add(mete.getId());
                        } else {
                            failed.add(mete.getId());
                        }
                    });
                }
            } catch (SQLException e) {
                throw new BusinessException("获取数据失败：" + e.getMessage());
            }
        }
        if (CollUtil.isNotEmpty(failed)) {
            update(new LambdaUpdateWrapper<Mete>()
                    .set(Mete::getDatasourceId, null)
                    .set(Mete::getDatabaseName, null)
                    .set(Mete::getTableName, null)
                    .set(Mete::getAssociateDatasourceId, null)
                    .set(Mete::getState, 0)
                    .in(Mete::getId, failed));
        }
        if (CollUtil.isNotEmpty(succeed)) {
            update(new LambdaUpdateWrapper<Mete>()
                    .set(Mete::getDatasourceId, datasourceId)
                    .set(Mete::getDatabaseName, meteQueryDto.getDatabaseName())
                    .set(StrUtil.isNotBlank(meteQueryDto.getTableName()), Mete::getTableName, meteQueryDto.getTableName())
                    .setSql(StrUtil.isBlank(meteQueryDto.getTableName()), "`table_name` = `mete_code`")
                    .set(Mete::getAssociateDatasourceId, datasourceId)
                    .set(Mete::getState, 1)
                    .in(Mete::getId, succeed));
            return true;
        }
        return false;
    }

    public JSONObject getMeteTendency(MeteTendencyQueryDto meteTendencyQueryDto) {
        JSONObject result = new JSONObject();
        Long tendencyGroupId = meteTendencyQueryDto.getTendencyGroupId();
        // 1.获取当前需要查询的所有测点ID集合，这个ID为测点表主键
        String meteIds;
        if (tendencyGroupId != null) {
            // 1.趋势组不为空
            meteIds = tendencyGroupService.getById(tendencyGroupId).getMeteIds();
        } else {
            // 2.趋势组为空，根据测点查询
            meteIds = meteTendencyQueryDto.getMeteIdList();
        }
        List<?> idList = CollectionUtils.arrayToList(meteIds.split(","));
        List<String> dateList = new ArrayList<>();
        List<Map<String, Object>> data = new ArrayList<>();
        // 定义测点统计表list
        List<MeteStatisticsVo> statisticsVoList = new ArrayList<>();
        Map<String, Object> cacheMysqlData = new HashMap<>();
        // 2.遍历所有ID，依次查询每个测点对应的数据
        for (int i = 0; i < idList.size(); i++) {
            //时间和值的map
            Map<String, String> time2ValueMap = new HashMap<>();
            Long id = Long.valueOf(idList.get(i).toString());
            Mete mete = this.getById(id);
            Map<String, Object> map = new HashMap<>();
            map.put("meteName", mete.getMeteName());
            map.put("id", id);
            Integer crossLineCount = 0;
            // 原始数据测点id
            String meteId = mete.getMeteId();
            // 还需要根据isHistoryData的值来判定查询历史数据还是某个时间段的数据
            // 3.获取当前测点关联的数据源ID，拿到数据源ID之后，需要获取到数据源对象，确定当前数据源是TS数据源还是API数据源
            Long datasourceId = mete.getDatasourceId();
            // 定义valueList
            List<String> valueList = new ArrayList<>();
            DataSource dataSource = dataSourceService.getById(datasourceId);
            String sql = "";
            if (DataSourceTypeEnum.API.name().equals(dataSource.getType().name())) {
                // API
                ApiDataSourceAccessDTO accessDTO = new ApiDataSourceAccessDTO();
                accessDTO.setId(datasourceId);
                String resultStr = apiDataSourceService.accessApiDataSource(accessDTO);
                //{"code":200,"msg":"操作成功","remark":"","data":{"dataList":[{"date":"2023-07-06 11:11:11","value5":1.5,"value2":1.2,"value1":1.1,"value4":1.4,"value3":1.3,"id":1},{"date":"2023-07-06 12:11:11","value5":1.5,"value2":1.2,"value1":1.2,"value4":1.4,"value3":1.3,"id":2},{"date":"2023-07-06 13:11:11","value5":1.5,"value2":1.2,"value1":1.3,"value4":1.4,"value3":1.3,"id":3}],"fieldList":[{"fieldName":"id"},{"fieldName":"date"},{"fieldName":"value1"},{"fieldName":"value2"},{"fieldName":"value3"},{"fieldName":"value4"},{"fieldName":"value5"}]}}
                JSONObject jsonObject = JSONObject.parseObject(resultStr);
                log.info("datasourceId:{}, API接口响应结果:{}", datasourceId, resultStr);
                if (!jsonObject.getInteger("code").equals(200)) {
                    throw new BusinessException("通过API数据源获取数据异常");
                }
                JSONArray columnList = jsonObject.getJSONObject("data").getJSONArray("dataList");

                for (int k = 0; k < columnList.size(); k++) {
                    JSONObject columnItem = (JSONObject) columnList.get(k);
                    if (i == 0) {
                        String date = columnItem.getString("date");
                        dateList.add(date);
                    }
                    String value = columnItem.getString(meteId);
                    if (StringUtil.isNotBlank(mete.getValueH()) &&
                            Double.parseDouble(value) > Double.parseDouble(mete.getValueH())) {
                        crossLineCount++;
                    } else if (StringUtil.isNotBlank(mete.getValueL()) &&
                            Double.parseDouble(value) < Double.parseDouble(mete.getValueL())) {
                        crossLineCount++;
                    }
                    valueList.add(value);
                }
            } else if (StringUtil.equalsIgnoreCase(dataSource.getType().name(), "JDBC")) {
                Connection connection = null;
                try {
                    String startTime = meteTendencyQueryDto.getStartTime();
                    String endTime = meteTendencyQueryDto.getEndTime();
                    connection = dataSourceService.getConnectionById(datasourceId);

                    sql = "select TIME," + mete.getMeteId() + " from " + mete.getTableName();
                    if (StringUtil.isNotBlank(startTime) && StringUtil.isNotBlank(endTime)) {
                        sql += " where time between '" + startTime + "' and '" + endTime + "'";
                    }
                    log.info("sql:{}", sql);

                    List<Entity> entityList = (List<Entity>) cacheMysqlData.get(sql);
                    if (CollectionUtils.isEmpty(entityList)) {
                        entityList = SqlExecutor.query(connection, sql, new EntityListHandler());
                        cacheMysqlData.put(sql, entityList);
                    }

                    if (!CollectionUtils.isEmpty(entityList)) {
                        valueList = new ArrayList<>(entityList.size());
                        time2ValueMap = new HashMap<>(entityList.size());
                        dateList = new ArrayList<>(entityList.size());

                        for (Entity entity : entityList) {
                            String date = DateUtil.format(new Date(entity.getTimestamp("TIME").getTime()),
                                    "yyyy-MM-dd HH:mm:ss");
                            dateList.add(date);
                            String value = entity.getStr(mete.getMeteId());
                            time2ValueMap.put(date, value);
                            valueList.add(value);
                        }
                    }

                } catch (SQLException e) {
                    log.error("查询数据失败：" + e.getMessage());
                    throw new BusinessException("查询数据失败：" + e.getMessage() + " sql: " + sql);
                } finally {
                    DbUtil.close(connection);
                }
            } else {
                // TS
                Connection connection = null;
                Statement statement = null;
                ResultSet resultSet = null;
                try {
                    String startTime = meteTendencyQueryDto.getStartTime();
                    String endTime = meteTendencyQueryDto.getEndTime();
                    List<Map<String, String>> condition = new ArrayList<>();
                    // 封装时间段查询条件
                    buildDateCondition(startTime, endTime, condition);
                    // 调用数据源模块接口，根据datasourceId及meteId(即表名，根据约定tdEngine数据库中的表名为测点id)查询测点数据
                    Map<String, AutoCloseable> resourceMap = dataSourceService.getDataByCondition(datasourceId, meteId, condition);
                    connection = (Connection) resourceMap.get("connection");
                    statement = (Statement) resourceMap.get("statement");
                    resultSet = (ResultSet) resourceMap.get("resultSet");
                    while (resultSet.next()) {
                        // 该功能的前提为：系统中的测点的采集时间都必须相同，所以时间数据只需要取任意一个表
                        String date = resultSet.getString("date");
                        if (i == 0) {
                            dateList.add(date);
                        }
                        valueList.add(resultSet.getString("value"));
                    }
                } catch (SQLException e) {
                    log.error("查询数据失败：" + e.getMessage());
                    throw new BusinessException("查询数据失败：" + e.getMessage());
                } finally {
                    DbUtil.close(connection, statement, resultSet);
                }
            }


            Double valueH = null;
            if (NumberUtil.isCanCalculate(mete.getValueH())) {
                valueH = Double.parseDouble(mete.getValueH());
            } else if (NumberUtil.isCanCalculate(mete.getValueHH())) {
                valueH = Double.parseDouble(mete.getValueHH());
            }

            Double valueL = null;
            if (NumberUtil.isCanCalculate(mete.getValueL())) {
                valueL = Double.parseDouble(mete.getValueL());
            } else if (NumberUtil.isCanCalculate(mete.getValueLL())) {
                valueL = Double.parseDouble(mete.getValueLL());
            }


            double sum = 0D, maxValue = Integer.MIN_VALUE, minValue = Integer.MAX_VALUE;
            for (String value : valueList) {
                double valueData = Double.parseDouble(value);
                //统计越界值
                if (valueH != null && valueData > valueH) {
                    crossLineCount++;
                }
                if (valueL != null && valueData < valueL) {
                    crossLineCount++;
                }

                sum += valueData;
                //在误差范围内运行相等
                if (valueData - maxValue > 0.000001) {
                    maxValue = valueData;
                }
                if (valueData < minValue + 0.0000001) {
                    minValue = valueData;
                }
            }
            //先统计
            double average = sum / valueList.size();
            MeteStatisticsVo meteStatisticsVo = new MeteStatisticsVo();
            BeanUtils.copyProperties(mete, meteStatisticsVo);
            meteStatisticsVo.setId(id);
            meteStatisticsVo.setAvgValue(average);
            meteStatisticsVo.setMaxValue(maxValue);
            meteStatisticsVo.setMinValue(minValue);
            meteStatisticsVo.setCrossLineCount(crossLineCount);
            statisticsVoList.add(meteStatisticsVo);
            //先算数据间隔
            String interval = meteTendencyQueryDto.getInterval();
            if (StringUtils.isNotBlank(interval) && CollUtil.isNotEmpty(dateList) && !StringUtil.equals(interval, "00:00:00")) {
                //获取所有的间隔时间
                List<String> allIntervalDate = getAllIntervalDate(dateList.get(0), dateList.get(dateList.size() - 1), interval);
                List<String> tempValueList = new ArrayList<>(allIntervalDate.size());
                for (String date : allIntervalDate) {
                    String intervalValue = StringUtils.defaultString(time2ValueMap.get(date), "0");
                    tempValueList.add(intervalValue);
                }
                valueList = tempValueList;
                dateList = allIntervalDate;
            }

            // 再算颗粒度百分比
            String granularityStr = meteTendencyQueryDto.getGranularity();
            if (StringUtil.isNotBlank(granularityStr) && CollUtil.isNotEmpty(dateList)) {
                //根据颗粒百分比获取下标索引
                List<Integer> dataIndexList = handleGranularity(granularityStr, dateList.size());
                List<String> tempValueList = new ArrayList<>(dataIndexList.size());
                List<String> tempDateList = new ArrayList<>(dataIndexList.size());

                for (Integer index : dataIndexList) {
                    tempValueList.add(valueList.get(index));
                    tempDateList.add(dateList.get(index));
                }

                valueList = tempValueList;
                dateList = tempDateList;
            }

            map.put("data", valueList);
            data.add(map);
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("date", dateList);
        chartData.put("data", data);
        result.put("chartData", chartData);
        result.put("statisticsTable", statisticsVoList);
        /*
         * 最终的数据格式：
         *         {
                    "chartData": {
                        "date": [
                            "2023-01-01 00:00:00",
                            "2023-01-01 00:00:05",
                            ...
                        ],
                        "data": [
                            {
                                "meteName": "测点1",
                                "data": [
                                    "1.100",
                                    "1.200",
                                    ...
                                ]
                            },
                            {
                                "meteName": "测点1",
                                "data": [
                                    "1.100",
                                    "1.200",
                                    ...
                                ]
                            }
                        ]
                    },
                    "statisticsTable": {

                    }
                  }
         */
        return result;
    }

    private void buildDateCondition(String startTime, String endTime, List<Map<String, String>> condition) {
        if (startTime != null && endTime != null) {
            Map<String, String> conditionItem = new HashMap<>();
            conditionItem.put("columnName", "date");
            conditionItem.put("conditionType", "between");
            conditionItem.put("value1", startTime);
            conditionItem.put("value2", endTime);
            condition.add(conditionItem);
        }
    }

    /**
     * 生成数据集
     *
     * @param meteTendencyQueryDto
     */
    public void generateDataset(MeteTendencyQueryDto meteTendencyQueryDto) {
        JSONObject jsonObject = buildDataSet(meteTendencyQueryDto, false);
        List<JSONObject> tableHeader = (List<JSONObject>) jsonObject.get("tableHeader");
        List<JSONObject> tableData = (List<JSONObject>) jsonObject.get("tableData");
        // 本地表名和集群表名
        String localTableName = tableNamePrefix + System.currentTimeMillis();
        String clusterTableName = tableNamePrefix + System.currentTimeMillis() + "_all";
        // 1.创建表及插入数据
        createTableAndData(tableHeader, tableData, localTableName, clusterTableName);
        // 2.新增数据集
        DataSet dataSet = new DataSet();
        dataSet.setName(meteTendencyQueryDto.getDataSetName());
        dataSet.setType(DataSetTypeEnum.archivedSet);
        dataSet.setSourceType(DataSetSourceTypeEnum.JDBC);
        dataSet.setLocalTableName(localTableName);
        dataSet.setClusterTableName(clusterTableName);
        dataSet.setDescr(meteTendencyQueryDto.getDataSetDescription());
        dataSetService.saveDataSetExternalCall(dataSet);
    }

    private void createTableAndData(List<JSONObject> tableHeader, List<JSONObject> tableData, String localTableName, String clusterTableName) {
        try {
            TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
            tableDefinitionDTO.setCluster(clickhouseCluster);
            tableDefinitionDTO.setDatabase(databaseName);
            tableDefinitionDTO.setLocalTableName(localTableName);
            tableDefinitionDTO.setClusterTableName(clusterTableName);
            tableDefinitionDTO.addColumnDefine("id_", CHDataTypeEnum.UInt32);
            tableDefinitionDTO.setPrimaryKey("id_");
            tableDefinitionDTO.setOrderBy("id_");
            List<String> columnList = new ArrayList<>();
            tableHeader.forEach(item -> {
                String column = item.getString("code");
                tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.String);
                columnList.add(column);
            });
            clickhouseDAO.createLocalTable(tableDefinitionDTO);
            clickhouseDAO.createClusterTable(tableDefinitionDTO);
            if (tableData.size() > insertBatchSize) {
                // 将数据根据单次插入最大数据量3000来切分
                int x = tableData.size() / insertBatchSize;
                List<List<JSONObject>> list = new ArrayList<>();
                for (int i = 0; i <= x; i++) {
                    int startIndex = i * insertBatchSize;
                    if (startIndex > tableData.size()) {
                        break;
                    }
                    int endIndex = (i + 1) * insertBatchSize;
                    if (tableData.size() <= endIndex) {
                        endIndex = tableData.size();
                    }
                    List<JSONObject> subList = tableData.subList(startIndex, endIndex);
                    list.add(subList);
                }
                // id从1开始
                int id = 1;
                for (int j = 0; j < list.size(); j++) {
                    List<JSONObject> item = list.get(j);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < item.size(); i++) {
                        sb.append(rowToInsertVal(id++, item.get(i), columnList));
                    }
                    String values = sb.substring(0, sb.length() - 1);
                    clickhouseDAO.insertValues(clusterTableName, values);
                }
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < tableData.size(); i++) {
                    // id从1开始
                    sb.append(rowToInsertVal(i + 1, tableData.get(i), columnList));
                }
                clickhouseDAO.insertValues(clusterTableName, sb.substring(0, sb.length() - 1));
            }
        } catch (Exception e) {
            deleteChTable(localTableName, clusterTableName);
            throw new BusinessException("创建表失败：" + e.getMessage());
        }
    }

    private String rowToInsertVal(Integer id, JSONObject row, List<String> columnList) {
        StringBuilder sb = new StringBuilder("(");
        sb.append(id).append(",");
        for (int i = 0; i < columnList.size(); i++) {
            String column = columnList.get(i);
            if (i != 0) {
                sb.append(",");
            }
            sb.append("'").append(row.get(column) != null ? row.get(column).toString() : "").append("'");
        }
        sb.append("),");
        return sb.toString();
    }

    // 删除clickhouse中的表
    private void deleteChTable(String localTableName, String clusterTableName) {
        if (StrUtil.isNotBlank(localTableName)) {
            clickhouseDAO.dropTable(localTableName, clickhouseCluster);
            clickhouseDAO.dropTable(clusterTableName, clickhouseCluster);
        }
    }

    public JSONObject historyData(MeteTendencyQueryDto meteTendencyQueryDto, Integer size, Integer page) {
        JSONObject result = new JSONObject();
        JSONObject jsonObject = buildDataSet(meteTendencyQueryDto, true);
        result.put("tableHeader", jsonObject.get("tableHeader"));
        JSONArray tableData = jsonObject.getJSONArray("tableData");
        // 手动分页
        int totalSize = tableData.size();
        List<Object> collect = tableData.stream()
                .skip((page - 1) * size).limit(size)
                .collect(Collectors.toList());
        result.put("tableData", PageUtil.customPageInfo(page, size, collect, totalSize + 0L));
        return result;
    }

    public void exportTendencyData(MeteTendencyQueryDto meteTendencyQueryDto, HttpServletResponse response) {
        JSONObject jsonObject = buildDataSet(meteTendencyQueryDto, true);
        JSONArray tableHeader = jsonObject.getJSONArray("tableHeader");
        JSONArray tableData = jsonObject.getJSONArray("tableData");
        List<String> tableHeaderArr = new ArrayList<>();
        List<String> tableHeaderCodeArr = new ArrayList<>();
        tableHeader.forEach(tableHeaderItem -> {
            JSONObject item = (JSONObject) tableHeaderItem;
            tableHeaderArr.add(item.getString("name"));
            tableHeaderCodeArr.add(item.getString("code"));
        });
        List<String> cellList = new ArrayList<>();
        tableData.forEach(tableDataItem -> {
            JSONObject item = (JSONObject) tableDataItem;
            StringBuffer sb = new StringBuffer();
            tableHeaderCodeArr.forEach(code -> {
                sb.append(item.getString(code));
                sb.append(",");
            });
            cellList.add(sb.substring(0, sb.length() - 1));
        });
        byte[] bytes = ExportCSVUtil.writeDataAfterToBytes(tableHeaderArr, cellList);
        ExportCSVUtil.responseSetProperties("data.csv", bytes, response);
    }

    //构建数据
    private JSONObject buildDataSet(MeteTendencyQueryDto meteTendencyQueryDto, Boolean isSample) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Long tendencyGroupId = meteTendencyQueryDto.getTendencyGroupId();
        // 1.获取当前需要查询的所有测点ID集合，这个ID为测点表主键
        String meteIds;
        if (tendencyGroupId != null) {
            // 1.趋势组不为空
            meteIds = tendencyGroupService.getById(tendencyGroupId).getMeteIds();
        } else {
            // 2.趋势组为空，根据测点查询
            meteIds = meteTendencyQueryDto.getMeteIdList();
        }
        List<Long> idList = Stream.of(meteIds.split(",")).map(Long::parseLong).collect(Collectors.toList());
        // 1.时间数据list
        List<String> dateList = new ArrayList<>();
        // 2.测点数据list
        List<JSONObject> dataList = new ArrayList<>();

        Mete mete = this.getById(idList.get(0));
        List<Mete> meteList = getBaseMapper().selectBatchIds(idList);
        Long datasourceId = mete.getDatasourceId();
        DataSource datasource = dataSourceService.getById(datasourceId);

        Connection connection = null;
        String startTime = meteTendencyQueryDto.getStartTime();
        String endTime = meteTendencyQueryDto.getEndTime();
        String datasourceType = datasource.getType().name();
        //处理API
        if (StrUtil.equalsIgnoreCase("api", datasourceType)) {
            ApiDataSourceAccessDTO accessDTO = new ApiDataSourceAccessDTO();
            Map<String, Object> defaultParams = new HashMap<>();
            defaultParams.put("ids", meteList.stream().map(Mete::getMeteCode).collect(Collectors.joining(",")));
            defaultParams.put("type", 2);
            defaultParams.put("startTime", startTime);
            defaultParams.put("endTime", endTime);
            accessDTO.setParams(defaultParams);
            accessDTO.setId(datasourceId);
            String resultStr = apiDataSourceService.accessApiDataSource(accessDTO);
            APIAccessResult<List<List<Object>>> result = JacksonUtil.readValue(resultStr, new TypeReference<APIAccessResult<List<List<Object>>>>() {
            });
            if (result.getCode() != 200) {
                throw new BusinessException("访问API数据源异常：" + result.getMsg());
            }
            List<List<Object>> data = result.getData();
            if (CollUtil.isNotEmpty(data)) {
                int columnSize = data.get(0).size();
                dataList = new ArrayList<JSONObject>() {{
                    for (int i = 0; i < columnSize - 1; i++) {
                        add(new JSONObject());
                    }
                }};

                for (List<Object> d : data) {
                    String date = "";
                    for (int i = 0; i < columnSize; i++) {
                        Object o = d.get(0);
                        Number n = (Number) o;
                        date = DateUtil.format(new Date(n.longValue()), "yyyy-MM-dd HH:mm:ss");
                        if (i == 0) {
                            dateList.add(date);
                        } else {
                            JSONObject meteJo = dataList.get(i - 1);
                            if (meteJo.getString("meteName") == null) {
                                Mete tempMete = meteList.get(i - 1);
                                meteJo.put("meteName", tempMete.getMeteName());
                                meteJo.put("meteCode", tempMete.getMeteCode());
                            }
                            meteJo.put(date, d.get(i));
                            dataList.set(i - 1, meteJo);
                        }
                    }
                }
            }
        } else if (StrUtil.containsIgnoreCase("JDBC,FILE,DIR", datasourceType)) {
            connection = dataSourceService.getConnectionById(datasourceId);
            try {
                if (!StrUtil.containsIgnoreCase(datasource.getSubType(), "tdengine")) {
                    String tableName = mete.getTableName();

                    if (StrUtil.equalsIgnoreCase(datasource.getSubType(), "PRESTO")) {
                        tableName = datasource.getCatalog() + ".\"" + mete.getDatabaseName() + "\"" + ".\"" + tableName + "\"";
                    }
                    String sql = "select * from " + tableName;
                    if (StringUtil.isNotBlank(startTime) && StringUtil.isNotBlank(endTime)) {
                        sql += " where `DATETIME` between '" + startTime + "' and '" + endTime + "'";
                    }
                    log.info("sql:{}", sql);
                    List<Entity> entityList = SqlExecutor.query(connection, sql, new EntityListHandler());
                    if (!CollectionUtils.isEmpty(entityList)) {
                        dataList = new ArrayList<JSONObject>() {{
                            for (int i = 0; i < meteList.size(); i++) {
                                add(new JSONObject());
                            }
                        }};

                        for (int j = 0; j < entityList.size(); j++) {
                            Entity entity = entityList.get(j);
                            String date = DateUtil.format(new Date(entity.getTimestamp("DATETIME").getTime()),
                                    "yyyy-MM-dd HH:mm:ss");
                            dateList.add(date);

                            for (int ii = 0; ii < meteList.size(); ii++) {
                                Mete tempMete = meteList.get(ii);
                                JSONObject meteJo = dataList.get(ii);
                                if (meteJo.getString("meteName") == null) {
                                    meteJo.put("meteName", tempMete.getMeteName());
                                    meteJo.put("meteCode", tempMete.getMeteCode());
                                }
                                meteJo.put(date, entity.getStr(tempMete.getMeteCode()));
                                dataList.set(ii, meteJo);
                            }
                        }
                    }
                } else {
                    //处理tdengine
                    for (int j = 0; j < meteList.size(); j++) {
                        Mete tempMete = meteList.get(j);
                        DataPointDataQueryDTO dataPointDataQueryDTO = new DataPointDataQueryDTO();
                        dataPointDataQueryDTO.setId(Long.valueOf(tempMete.getMeteId()));
                        dataPointDataQueryDTO.setStartTime(LocalDateTime.parse(meteTendencyQueryDto.getStartTime(), formatter));
                        dataPointDataQueryDTO.setEndTime(LocalDateTime.parse(meteTendencyQueryDto.getEndTime(), formatter));
                        if (isSample) {
                            dataPointDataQueryDTO.setInterval(Integer.valueOf(meteTendencyQueryDto.getInterval()));
                        } else {
                            dataPointDataQueryDTO.setInterval(null);
                        }
                        String querySQL;
                        if (mete.getSourceStrategy().equals(SourceStrategyEnum.TAG)) {
                            querySQL = SQLUtil.getQuerySQLByTagType(tempMete, dataPointDataQueryDTO, 50000000);
                        } else {
                            querySQL = SQLUtil.getQuerySQLTDEngine(tempMete, dataPointDataQueryDTO, 50000000);
                        }
                        String timeColumn = tempMete.getTimeColumn();
                        JSONObject meteJo = new JSONObject();
                        meteJo.put("meteName", tempMete.getMeteName());
                        meteJo.put("meteCode", tempMete.getMeteCode());

                        log.info("sql----------------:{}", querySQL);
                        List<Entity> entityList = SqlExecutor.query(connection, querySQL, new EntityListHandler());
                        if (CollUtil.isNotEmpty(entityList)) {
                            for (Entity entity : entityList) {
                                String date = DateUtil.format(new Date(entity.getTimestamp(timeColumn).getTime()),
                                        "yyyy-MM-dd HH:mm:ss");
                                if (j == 0) {
                                    dateList.add(date);
                                }
                                meteJo.put(date, entity.getStr(SQLUtil.getMappingColumn(tempMete, datasource)));
                            }
                        }
                        dataList.add(meteJo);
                    }
                }
            } catch (SQLException e) {
                log.error("查询数据失败：" + e.getMessage());
                throw new BusinessException("查询数据失败：" + e.getMessage());
            } finally {
                DbUtil.close(connection);
            }
        }

        // 封装表头数据
        JSONArray tableHeader = new JSONArray();
        JSONObject dateItem = new JSONObject();
        dateItem.put("code", "date");
        dateItem.put("name", "时间");
        tableHeader.add(dateItem);
        dataList.forEach(data -> {
            JSONObject item = new JSONObject();
            item.put("code", data.getString("meteCode"));
            item.put("name", data.getString("meteName"));
            tableHeader.add(item);
        });
        // 封装表格数据
        JSONArray tableData = new JSONArray();
        for (int i = 0; i < dateList.size(); i++) {
            String date = dateList.get(i);
            JSONObject tableItem = new JSONObject();
            tableItem.put("date", date);
            dataList.forEach(data -> {
                tableItem.put(data.getString("meteCode"), data.getString(date));
            });
            tableData.add(tableItem);
        }
        JSONObject result = new JSONObject();
        result.put("tableHeader", tableHeader);
        result.put("tableData", tableData);
        return result;
    }

    //获取所有的间隔时间
    private List<String> getAllIntervalDate(String startTime, String entTime, String interval) {
        List<String> timeList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime startDateTime = LocalDateTime.parse(startTime, formatter);
        LocalDateTime endDateTime = LocalDateTime.parse(entTime, formatter);

        // 解析第二个时间字符串为LocalTime对象
        LocalTime time = LocalTime.parse(interval);
        long startTimeMills = startDateTime.toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
        long endTimeMills = endDateTime.toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
        long intervalMills = startDateTime.plusHours(time.getHour()).plusMinutes(time.getMinute()).plusSeconds(time.getSecond())
                .toInstant(ZoneOffset.ofHours(8)).toEpochMilli() - startTimeMills;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        while (startTimeMills <= endTimeMills) {
            timeList.add(sdf.format(new Date(startTimeMills)));
            startTimeMills = startTimeMills + intervalMills;
        }
        return timeList;
    }

    /**
     * @param granularityStr 颗粒百分比
     * @param dataSize       数据的长度
     * @return 数据的下标索引
     */
    private List<Integer> handleGranularity(String granularityStr, Integer dataSize) {
        double granularity = Double.parseDouble(granularityStr.replace("%", "")) / 100.0;
        List<Integer> dataIndexList = new ArrayList<>();
        for (double i = 0; i < dataSize; i += 1 / granularity) {
            dataIndexList.add((int) i);
        }
        return dataIndexList;
    }

    private <T> List<T> filterList(List<T> list, double granularityPercentage) {
        List<T> filteredList = new ArrayList<>();

        for (double i = 0; i < list.size(); i += 1 / granularityPercentage) {
            filteredList.add((T) list.get((int) i));
        }

        return filteredList;
    }

    /**
     * 取消测点关联
     *
     * @param datasourceId
     * @return
     */
    public boolean cancelAssociate(Long datasourceId) {
        if (datasourceId == null) {
            return true;
        }
        LambdaUpdateWrapper<Mete> updateWrapper = Wrappers.lambdaUpdate(Mete.class).set(Mete::getState, 0)
                .set(Mete::getDatasourceId, null)
                .set(Mete::getAssociateDatasourceId, null)
                .set(Mete::getTableName, null)
                .set(Mete::getDatabaseName, null)
                .eq(Mete::getTenantId, LoginHelper.getLoginUser().getTenantId())
                .eq(Mete::getState, 1)
                .and((wrapper) -> {
                    wrapper.eq(Mete::getDatasourceId, datasourceId)
                            .or().eq(Mete::getAssociateDatasourceId, datasourceId);
                });
        return update(updateWrapper);
    }

    //查询可用测点
    public List<MeteOptionVO> selectAll(Long plantStationId) {
        LambdaQueryWrapper<Mete> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Mete::getPlantStationId, plantStationId);
        queryWrapper.eq(Mete::getCreateBy, LoginHelper.getUsername());
        List<Mete> metes = meteDao.selectList(queryWrapper);
        List<MeteOptionVO> voList = metes.stream().map(item -> {
            MeteOptionVO vo = new MeteOptionVO();
            vo.setMeteId(item.getId());
            vo.setMeteName(item.getMeteName());
            vo.setPlantStationUnitId(item.getPlantStationUnitId());
            vo.setState(item.getState());
            return vo;
        }).collect(Collectors.toList());
        return voList;
    }

    /**
     * 根据厂站id， 机组id， 通用点名id查询测点信息
     *
     * @param plantStationId 厂站id
     * @param plantUnitId    机组id
     * @param plantPointId   通用点名id
     * @return
     */
    @Override
    public List<Mete> selectListByIds(Long plantStationId, Long plantUnitId, Long plantPointId, String name) {
        LambdaQueryWrapper<Mete> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Mete::getPlantStationPointId, plantPointId);
        queryWrapper.eq(Mete::getPlantStationId, plantStationId);
        List<Mete> list = meteDao.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            throw new BusinessException(name + "未关联测点，请检查测点信息");
        }
        list = list.stream().filter(item -> plantUnitId.equals(item.getPlantStationUnitId())).collect(Collectors.toList());
        return list;
    }
}
