package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.common.utils.DateTimeUtil;
import com.ikas.ai.common.utils.ListUtil;
import com.ikas.ai.common.utils.ObjectUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.RunningStatusEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.util.CacheUtil;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationPointDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationUnitDao;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.handler.DataPointDSHandler;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.*;
import com.ikas.ai.resourcecenter.module.mete.service.BindDatasourceService;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointService;
import com.ikas.ai.resourcecenter.module.mete.utils.DataFilterUtil;
import com.ikas.ai.resourcecenter.module.mete.utils.DataPointUtil;
import com.ikas.ai.resourcecenter.module.mete.websocket.UserSession;
import com.ikas.ai.resourcecenter.utils.PageExUtil;
import com.ikas.ai.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * @desc: 测点服务
 * @author: wx
 * @date: 2023/8/1 10:27
 * @version: V1.0
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class DataPointServiceImpl extends ServiceImpl<MeteDao, Mete> implements DataPointService, ApplicationContextAware {

    private final Map<DataSourceTypeEnum, DataPointDSHandler> handlers = new HashMap<>();
    private final Map<SourceStrategyEnum, BindDatasourceService> bindDSServiceMap = new HashMap<>();
    private LoadingCache<Long, Mete> meteCache;

    @Resource
    private PlantStationUnitDao plantStationUnitDao;
    @Resource
    private PlantStationPointDao plantStationPointDao;
    @Value("${mete.interval.data.count:1200}")
    private int meteIntervalDataCount;

    /**
     * 获取测点历史数据
     *
     * @param dto
     * @return
     */
    @Override
    public DataPointDataVO getDataPointData(DataPointDataQueryDTO dto) {
        Mete mete = meteCache.get(dto.getId());
        checkMete(mete);
        return callHandler(mete, (handler, ds) -> handler.query(mete, ds, dto));
    }


    /**
     * 获取测点实时最新值
     *
     * @param mete
     * @return
     */
    @Override
    public Double getLastMeteValue(Mete mete) {
        try {
            Double value = callHandler(mete, (handler, dataSource) -> handler.getLastMeteValue(mete, dataSource));
            return value;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 返回最新的测点数据值map
     *
     * @param plantStationId
     * @param meteId
     * @return
     */
    @Override
    public Map<String, Object> getLatestMeteValue(Long plantStationId, String meteId) {
        try {
            Mete mete = meteCache.get(Long.valueOf(meteId));
            Map<String, Object> map = callHandler(mete, (handler, dataSource) -> handler.getLatestMeteValue(mete, dataSource, plantStationId));
            return map;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取10分钟实时数据
     *
     * @param userSession
     * @return
     */
    @Override
    public Map<String, List<Map<String, Object>>> getMeteRealTimeData(UserSession userSession) {
        Map<String, List<Map<String, Object>>> map = Maps.newHashMap();
        Long plantStationId = userSession.getPlantStationId();
        Set<String> meteIds = userSession.getMeteIds();
        if (CollectionUtil.isNotEmpty(meteIds)) {
            meteIds.forEach(meteId -> {
                Mete mete = meteCache.get(Long.valueOf(meteId));
                List<Map<String, Object>> list = callHandler(mete, (handler, dataSource) -> handler.getMeteRealTimeData(mete, dataSource, plantStationId));
                map.put(meteId, list);
            });
        }
        return map;
    }

    /**
     * 获取采样数据
     *
     * @param mete
     * @param startTime
     * @param endTime
     * @param time
     * @return
     */
    @Override
    public Map<String, JSONObject> getMeteSampleData(Mete mete, String startTime, String endTime, Integer time) {
        Map<String, JSONObject> map = callHandler(mete, (handler, dataSource) -> handler.getMeteSampleData(mete, dataSource, startTime, endTime, time));
        return map;
    }

    @Override
    public void updateDataPointDSState(Long id) {
        Mete mete = getById(id);
        Assert.notNull(mete, () -> new BusinessException("更新测点数据源状态异常，测点不存在：" + id));
        try {
            boolean isOK = callHandler(mete, (handler, dataSource) -> handler.checkDatasource(mete, dataSource));
            if (isOK) {
                update(new LambdaUpdateWrapper<Mete>()
                        .set(Mete::getState, GlobalConstants.STATUS_1)
                        .eq(Mete::getId, id));
            }
        } catch (Exception e) {
            log.error("更新测点数据源状态异常", e);
        }
    }

    /**
     * 获取历史数据 -- 原有旧接口
     * @param dto
     * @return
     */
    @Override
    public DataPointHistoryVO getDataPointHistory(DataPointHistoryQueryDTO dto) {
        List<Mete> metes = getAndCheckBindMete(dto.getIds());
        Map<String, List<Mete>> group = groupDataPoint(metes);
        DataPointDataQueryDTO queryDTO = new DataPointDataQueryDTO();
        queryDTO.setStartTime(dto.getStartTime());
        queryDTO.setEndTime(dto.getEndTime());
        queryDTO.setPage(dto.getPage().longValue());
        queryDTO.setSize(dto.getSize());

        List<List<Object>> allData = new ArrayList<>(dto.getSize());
        List<String> titleCols = new ArrayList<>(metes.size() + 1);
        titleCols.add("时间");
        List<DataPointsDataVO> tempData = new ArrayList<>(group.size());
        int maxRow = Integer.MIN_VALUE;
        long maxCount = Long.MIN_VALUE;
        List<List<Object>> timeData = Collections.emptyList();
        for (Map.Entry<String, List<Mete>> entry : group.entrySet()) {
            List<Mete> value = entry.getValue();
            for (Mete mete : value) {
                titleCols.add(mete.getMeteName());
            }
            Mete mete = value.get(0);
            mete.setValueH(null);
            mete.setValueHH(null);
            mete.setValueL(null);
            mete.setValueLL(null);
            Object[] obj = callHandler(mete, (handler, datasource) -> new Object[]{handler, datasource});
            DataPointDSHandler handler = (DataPointDSHandler) obj[0];
            DataSource dataSource = (DataSource) obj[1];
            DataPointVO countVO = handler.count(mete, dataSource, dto.getStartTime(), dto.getEndTime());
            DataPointsDataVO dataVO;
            if (countVO != null && countVO.getTotal() != null && countVO.getTotal() > 0) {
                dataVO = handler.query(value, dataSource, queryDTO);
                List<List<Object>> items = dataVO.getItems();
                if (CollUtil.isNotEmpty(items) && items.size() > maxRow) {
                    timeData = items;
                    maxRow = items.size();
                }
                maxCount = Math.max(maxCount, countVO.getTotal());
            } else {
                dataVO = new DataPointsDataVO();
                dataVO.setColumns(value.size() + 1);
            }
            tempData.add(dataVO);
        }

        if (CollUtil.isNotEmpty(timeData)) {
            for (int i = 0; i < maxRow; i++) {
                List<Object> cols = new ArrayList<>(metes.size() + 1);
                cols.add(timeData.get(i).get(0));
                for (int j = 0; j < tempData.size(); j++) {
                    DataPointsDataVO dataVO = tempData.get(j);
                    List<List<Object>> items = dataVO.getItems();
                    int columns = dataVO.getColumns();
                    if (CollUtil.isNotEmpty(items) && items.size() > i) {
                        List<Object> rowMeteData = items.get(i);
                        for (int k = 1; k < columns; k++) {
                            cols.add(rowMeteData.get(k));
                        }
                    } else {
                        for (int k = 1; k < columns; k++) {
                            cols.add(null);
                        }
                    }
                }
                allData.add(cols);
            }
        }

        DataPointHistoryVO vo = new DataPointHistoryVO();
        PageInfo<List<Object>> pageInfo = PageExUtil.transPageInfo(dto.getPage().intValue(), dto.getSize(), maxCount, allData);
        vo.setData(pageInfo);
        vo.setTitle(titleCols);

        return vo;
    }

    /**
     * 新版获取历史数据对比接口
     * @param dto
     * @return
     */
    @Override
    public DataPointHistoryVO getMetesDataHistory(DataPointHistoryQueryDTO dto) {
        long start = System.currentTimeMillis();
        DataPointHistoryVO historyVO = new DataPointHistoryVO();
        List<Mete> metes = getAndCheckBindMete(dto.getIds());
        Assert.notEmpty(metes, "未查询到测点信息");
        List<List<Object>> allData = Lists.newArrayList();
        List<String> titleCols = Lists.newArrayList();
        titleCols.add(0, "时间");

        Integer pageNum = dto.getPage(); // 当前页数
        Integer pageSize = dto.getSize(); // 每页数据量
        Integer offset = (pageNum - 1) * pageSize;

        // 获取所有时间戳
        Object[] obj = callHandler(metes.get(0), (handler, datasource) -> new Object[]{handler, datasource});
        DataPointDSHandler handler = (DataPointDSHandler) obj[0];
        DataSource dataSource = (DataSource) obj[1];
        List<LocalDateTime> dates = DateTimeUtil.generateSecondsBetween(dto.getStartTime(), dto.getEndTime());

        Set<Timestamp> timestamps = executeBatchTimestamps(dataSource, dates, metes, handler);
        //计算区间内包含多少s
        /*for (int i = 0; i < dates.size(); i++) {
            Timestamp timestamp = DateTimeUtil.localDate2Timestamp(dates.get(i));
            timestamps.add(timestamp);
        }*/

        // 分页查询
        List<Timestamp> pageTimestamps = Lists.newArrayList(timestamps);
        List<Timestamp> pageTimestampsub = pageTimestamps.subList(offset, Math.min(offset + pageSize, pageTimestamps.size()));

        ConcurrentHashMap<Timestamp, List<JSONObject>> dataMap = new ConcurrentHashMap<>();
        metes.forEach(mete -> {
            titleCols.add(mete.getMeteName());
            List<JSONObject> jsonObjectList = handler.getMeteDataByTimestamp(mete, pageTimestampsub, dataSource);
            jsonObjectList.parallelStream().forEach(jsonObject -> {
                Timestamp timestamp = (Timestamp)jsonObject.getTimestamp("time");
                dataMap.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(jsonObject);
            });
        });
        // 输出处理后的数据
        for (Timestamp time : pageTimestampsub) {
            List<JSONObject> values = dataMap.getOrDefault(time, new ArrayList<>());
            Map<String, Object> map = values.stream().collect(Collectors.toMap(
                    jsonObject -> jsonObject.getString("meteName"),
                    jsonObject -> jsonObject.get("meteValue"),
                    (existingValue, newValue) -> newValue));
            List<Object> list = Lists.newArrayList();
            titleCols.forEach(name->{
                Object value = map.get(name);
                if ("时间".equals(name)) {
                    value = DateTimeUtil.getDateTimeString(time);
                } else {
                    if(value == null){
                        value = "";
                    }
                }
                list.add(value);
            });
            allData.add(list);
        }
        System.out.println("查询花费时间: " + (System.currentTimeMillis() - start)/1000 + "s");
        PageInfo<List<Object>> pageInfo = PageExUtil.transPageInfo(pageNum, dto.getSize(), (long)timestamps.size(), allData);
        historyVO.setData(pageInfo);
        historyVO.setTitle(titleCols);
        return historyVO;
    }

    private Set<Timestamp> executeBatchTimestamps(DataSource dataSource, List<LocalDateTime> dates, List<Mete> metes, DataPointDSHandler handler){
        int batchSize = 5000;
        int pages = (dates.size() + batchSize -1) / batchSize;
        Set<Timestamp> timestamps = new ConcurrentSkipListSet<>();
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);
        for (int i = 0; i < pages; i++) {
            List<LocalDateTime> localDateTimes = dates.subList(i * batchSize, Math.min(dates.size(), (i + 1) * batchSize));
            LocalDateTime startTime = localDateTimes.stream().min(Comparator.naturalOrder()).orElse(null);
            LocalDateTime endTime = localDateTimes.stream().max(Comparator.naturalOrder()).orElse(null);

            metes.parallelStream().forEach(mete -> {
                executor.submit(() -> {
                    List<Timestamp> timeList = handler.getTimeStampList(mete, startTime, endTime, dataSource);
                    timestamps.addAll(timeList);
                });
            });
        }
        executor.shutdown();
        try {
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return timestamps;
    }

    @Override
    public List<DataPointVO> getDataPointInfo(DataPointInfoQueryDTO dto) {
        List<Mete> metes = listByIds(dto.getIds());
        if (CollUtil.isEmpty(metes)) {
            throw new BusinessException("测点不存在");
        }

        Map<String, List<Mete>> group = groupDataPoint(metes);
        List<DataPointVO> list = new ArrayList<>(metes.size());
        group.forEach((k, v) -> {
            List<DataPointVO> items = callHandler(v.get(0), (handler, dataSource) -> handler.count(v, dataSource, dto.getStartTime(), dto.getEndTime()));
            list.addAll(items);
        });
        return list;
    }

    @Override
    public List<Mete> getDataPointDetail(DataPointDetailQueryDTO dto) {
        return getBaseMapper().selectBatchIds(dto.getIds());
    }

    /**
     * 获取测点越界值
     *
     * @param dto
     * @return
     */
    @Override
    public DataPointOutVO getDataPointOut(DataPointOutQueryDTO dto) {
        Mete mete = meteCache.get(dto.getId());
        checkMete(mete);
        DataPointOutVO vo = new DataPointOutVO();
        BeanUtils.copyProperties(mete, vo);

        Float hVal = DataFilterUtil.getHVal(mete);
        Float lVal = DataFilterUtil.getLVal(mete);
        if (hVal == null && lVal == null || Objects.equals(dto.getOutCount(), 0)) {
            vo.setOut(new PageInfo<>());
            return vo;
        }
        List<List<Object>> list = callHandler(mete, (handler, ds) -> handler.query(mete, ds, dto));
        for (int i = 0; i < list.size(); i++) {
            List<Object> d = list.get(i);
            Object o = d.get(1);
            double f = DataFilterUtil.object2Double(o);
            if (hVal != null && f > hVal) {
                d.add("越上限");
            } else if (lVal != null && f < lVal) {
                d.add("越下限");
            }
        }

        PageInfo<List<Object>> pageInfo = PageExUtil.transPageInfo(dto.getPage(), dto.getSize(), dto.getOutCount().longValue(), list);
        vo.setOut(pageInfo);
        return vo;
    }

    /**
     * 基于单机的大文件导出  -- 旧接口废弃
     * 可以配合前端做并发导出
     * @param dto
     * @param response
     */
    @Override
    public void exportDataPointData(DataPointDataExportDTO dto, HttpServletResponse response) {
        long start = System.currentTimeMillis();
        List<Mete> metes = getAndCheckBindMete(dto.getIds());

        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        Map<String, List<Mete>> group = groupDataPoint(metes);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8))) {
            response.reset();
            response.setContentType("application/csv");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setHeader("Cache-Control", "max-age=60");
            response.setHeader("Content-Disposition", "attachment; filename=" + System.currentTimeMillis() + ".csv");

            DataPointDataQueryDTO queryDTO = new DataPointDataQueryDTO();
            queryDTO.setStartTime(dto.getStartTime());
            queryDTO.setEndTime(dto.getEndTime());

            Object[] line = new Object[metes.size() + 1];
            line[0] = metes.get(0).getTimeColumn();
            int size = group.size();
            AtomicReferenceArray<DataPointsDataVO> storage = new AtomicReferenceArray<>(size);
            CompletableFuture<Void>[] futures = new CompletableFuture[size];
            ExecutorService executorService = new ThreadPoolExecutor(size, size, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(size));
            CountDownLatch countDownLatch = new CountDownLatch(1);
            AtomicInteger completed = new AtomicInteger(0);
            AtomicBoolean loopSwitch = new AtomicBoolean(false);
            CyclicBarrier barrier = new CyclicBarrier(size, () -> {
                if (completed.get() == storage.length()) {
                    loopSwitch.set(true);
                    return;
                }
                if (log.isDebugEnabled()) log.debug("do write some message to file ===>");
                int j = 0;
                boolean hasNext = true;
                while (hasNext) {
                    Arrays.fill(line, null);
                    Object ts = null;
                    hasNext = false;
                    int k = 1;
                    for (int i = 0; i < size; i++) {
                        DataPointsDataVO data = storage.get(i);
                        List<List<Object>> items = data.getItems();
                        List<Object> item = items.size() > j ? items.get(j) : null;
                        if (item != null) {
                            hasNext = true;
                            if (ts == null) {
                                ts = item.get(0);
                                if (ts instanceof Timestamp) {
                                    Timestamp t = (Timestamp) ts;
                                    line[0] = DateUtil.formatLocalDateTime(t.toLocalDateTime());
                                } else {
                                    line[0] = ts;
                                }
                            }
                            for (int i1 = 1; i1 < item.size(); i1++) {
                                line[k++] = item.get(i1);
                            }
                        } else {
                            if (i == size - 1) continue;
                            k += data.getColumns() - 1;
                        }
                    }
                    try {
                        if (hasNext) {
                            writer.write(ArrayUtil.join(line, ","));
                            writer.write("\r\n");
                            writer.flush();
                        }
                    } catch (IOException e) {
                        throw new RuntimeException("导出测点数据异常", e);
                    }
                    j++;
                }
                if (log.isDebugEnabled()) log.debug("<==== write some message to file done");
            });

            int i = 0, j = 1;
            for (Map.Entry<String, List<Mete>> entry : group.entrySet()) {
                List<Mete> value = entry.getValue();
                for (Mete mete : value) {
                    line[j++] = mete.getMeteCode();
                }
                final int idx = i;

                CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> {
                    // sa-token 在多线程下获取不到request
                    RequestContextHolder.setRequestAttributes(attributes);
                    try {
                        getDataPointData(value, queryDTO, storage, barrier, countDownLatch, completed, loopSwitch, idx);
                    } catch (InterruptedException | BrokenBarrierException e) {
                        throw new RuntimeException(e);
                    }
                    return null;
                }, executorService);
                futures[i++] = future;
            }

            String titleLine = ArrayUtil.join(line, ",");
            writer.write(titleLine);
            writer.write("\r\n");
            countDownLatch.countDown();

            CompletableFuture.anyOf(futures).exceptionally(t -> {
                executorService.shutdownNow();
                log.error("导出测点数据异常", t);
                return null;
            }).join();

            CompletableFuture.allOf(futures)
                    .thenAccept(v -> log.info("导出测点数据完成，耗时：{}毫秒", System.currentTimeMillis() - start))
                    .join();
        } catch (IOException e) {
            throw new RuntimeException("导出测点数据异常", e);
        }
    }

    /**
     * 基于单机的大文件导出
     * 可以配合前端做并发导出
     * @param dto
     * @param response
     */
    @Override
    public void exportMeteData(DataPointDataExportDTO dto, HttpServletResponse response) {
        long startTime = System.currentTimeMillis();
        List<Mete> metes = getAndCheckBindMete(dto.getIds());
        Assert.notEmpty(metes, "未查询到测点信息");
        List<List<Object>> allData = Lists.newArrayList();
        List<String> titleCols = Lists.newArrayList();

        Integer pageNum = 1;
        Integer pageSize = 3000;

//        Set<Timestamp> timestamps = new TreeSet<>();
        //计算区间内包含多少s
        Object[] obj = callHandler(metes.get(0), (handler, datasource) -> new Object[]{handler, datasource});
        DataPointDSHandler handler = (DataPointDSHandler) obj[0];
        DataSource dataSource = (DataSource) obj[1];
        List<LocalDateTime> dates = DateTimeUtil.generateSecondsBetween(dto.getStartTime(), dto.getEndTime());
        Set<Timestamp> timestamps = executeBatchTimestamps(dataSource, dates, metes, handler);
//        for (int i = 0; i < dates.size(); i++) {
//            Timestamp timestamp = DateTimeUtil.localDate2Timestamp(dates.get(i));
//            timestamps.add(timestamp);
//        }
        //计算总共多少页数
        Integer pages = (timestamps.size() + pageSize - 1) / pageSize;

//        Object[] obj = callHandler(metes.get(0), (handler, datasource) -> new Object[]{handler, datasource});
//        DataPointDSHandler handler = (DataPointDSHandler) obj[0];
//        DataSource dataSource = (DataSource) obj[1];
        List<Timestamp> pageTimestamps = Lists.newArrayList(timestamps);

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8))) {
            response.reset();
            response.setContentType("application/csv");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            // 设置响应头的Content-Type，指定字符集为UTF-8
            response.setContentType("text/html;charset=UTF-8");
            response.setHeader("Cache-Control", "max-age=60");
            response.setHeader("Content-Disposition", "attachment; filename=" + System.currentTimeMillis() + ".csv");

            DataPointDataQueryDTO queryDTO = new DataPointDataQueryDTO();
            queryDTO.setStartTime(dto.getStartTime());
            queryDTO.setEndTime(dto.getEndTime());

            //写入标题
            titleCols.add(0, "时间");
            for (int i = 0; i < metes.size(); i++) {
                Mete mete = metes.get(i);
                titleCols.add(mete.getMeteName());
            }
            String titleLine = ListUtil.join(titleCols, ",");
            writer.write("\uFEFF"); // 写入UTF-8 BOM
            writer.write(titleLine);
            writer.newLine();

            // 分页查询
            for (Integer index = 0; index < pages; index++) {
                int start = index * pageSize;
                int end = Math.min((index + 1) * pageSize, pageTimestamps.size());
                List<Timestamp> timestampList = pageTimestamps.subList(start, end);

                //Map<Timestamp, List<JSONObject>> dataMap = new HashMap<>();
                ConcurrentHashMap<Timestamp, List<JSONObject>> dataMap = new ConcurrentHashMap<>();
                List<Timestamp> timeList = new ArrayList<>();
                metes.forEach(mete -> {
                    List<JSONObject> jsonObjectList = handler.getMeteDataByTimestamp(mete, timestampList, dataSource);
                    jsonObjectList.parallelStream().forEach(jsonObject -> {
                        Timestamp timestamp = (Timestamp)jsonObject.getTimestamp("time");
                        dataMap.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(jsonObject);
                    });
/*
                    for (int i1 = 0; i1 < jsonObjectList.size(); i1++) {
                        JSONObject jsonObject = jsonObjectList.get(i1);
                        Timestamp timestamp = (Timestamp)jsonObject.getTimestamp("time");
                        dataMap.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(jsonObject);
                    }
*/
                });
                List<Timestamp> finalList = new ArrayList<>(timeList);
/*
                for (int i = 0; i < metes.size(); i++) {
                    Mete mete = metes.get(i);
                    List<JSONObject> jsonObjectList = handler.getMeteDataByTimestamp(mete, timestampList, dataSource);
                    for (int i1 = 0; i1 < jsonObjectList.size(); i1++) {
                        JSONObject jsonObject = jsonObjectList.get(i1);
                        Timestamp timestamp = (Timestamp)jsonObject.getTimestamp("time");
                        dataMap.computeIfAbsent(timestamp, k -> new ArrayList<>()).add(jsonObject);
                    }
                }
*/
                // 输出处理后的数据
                for (Timestamp time : timestampList) {
                    List<JSONObject> values = dataMap.getOrDefault(time, new ArrayList<>());
                    Map<String, Object> map = values.stream().collect(Collectors.toMap(
                                                                jsonObject -> jsonObject.getString("meteName"),
                                                                jsonObject -> jsonObject.get("meteValue")));
                    List<Object> list = Lists.newArrayList();
                    titleCols.forEach(name->{
                        Object value = map.get(name);
                        if ("时间".equals(name.trim())) {
                            value = DateTimeUtil.getDateTimeString(time);
                        } else {
                            if(value == null){
                                value = "";
                            }
                        }
                        list.add(value);
                    });
                    allData.add(list);
                }
                //写入数据
//                allData = allData.stream().filter(objList -> objList.size() > 1).collect(Collectors.toList());
                for (int i = 0; i < allData.size(); i++) {
                    FileUtil.writeRow(writer, allData.get(i));
                }
                //清空数据
                allData.clear();
            }
            log.info("导出测点数据完成，耗时：{}秒", (System.currentTimeMillis() - startTime)/1000);
        } catch (IOException e) {
            throw new RuntimeException("导出测点数据异常", e);
        }
    }

    /**
     * 绑定数据源
     *
     * @param dto
     */
    @Override
    public void bindDatasource(BindDatasourceDTO dto) {
        DataSource dataSource = CacheUtil.DS_CACHE.get(dto.getDatasourceId());
        Assert.notNull(dataSource, () -> new BusinessException("数据源不存在：" + dto.getDatasourceId()));
        BindDatasourceService bindDatasourceService = bindDSServiceMap.get(dto.getStrategy());
        bindDatasourceService.bindDatasource(dataSource, dto);
    }

    public Map<Long, Object> getIntervalData(IntervalDataQueryDTO intervalDataQueryDTO) {
        LocalDateTime startTime = intervalDataQueryDTO.getStartTime();
        LocalDateTime endTime = intervalDataQueryDTO.getEndTime();
        String[] meteIdList = intervalDataQueryDTO.getMeteIds().split(",");
        Map<Long, Object> meteData = new HashMap<>();
        long total = 0;
        for (int i = 0; i < meteIdList.length; i++) {
            Long meteId = Long.valueOf(meteIdList[i]);
            Mete mete = this.getById(meteId);
            Object[] obj = callHandler(mete, (handler, datasource) -> new Object[]{handler, datasource});
            DataPointDSHandler handler = (DataPointDSHandler) obj[0];
            DataSource dataSource = (DataSource) obj[1];
            DataPointVO count = handler.count(mete, dataSource, startTime, endTime);
            if (!ObjectUtil.isNull(count)) {
                total = Math.max(total, count.getTotal());
            }
        }
        for (int i = 0; i < meteIdList.length; i++) {
            Long meteId = Long.valueOf(meteIdList[i]);
            // 根据数据总量确定数据间隔
            int interval = (int) (total / meteIntervalDataCount);
            DataPointDataQueryDTO dto = new DataPointDataQueryDTO();
            dto.setId(meteId);
            dto.setInterval(interval);
            dto.setStartTime(startTime);
            dto.setEndTime(endTime);
            DataPointDataVO dataPointData = getDataPointData(dto);
            meteData.put(meteId, dataPointData);
        }
        return meteData;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        meteCache = Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.SECONDS)
                .maximumSize(100)
                .build(this::getById);

        Map<String, DataPointDSHandler> handlerMap = applicationContext.getBeansOfType(DataPointDSHandler.class);
        handlerMap.forEach((k, v) -> handlers.put(v.support(), v));
        Map<String, BindDatasourceService> bindMap = applicationContext.getBeansOfType(BindDatasourceService.class);
        bindMap.forEach((k, v) -> bindDSServiceMap.put(v.support(), v));
    }

    private <T> T callHandler(Mete mete, BiFunction<DataPointDSHandler, DataSource, T> function) {
        Long dsId = mete.getDatasourceId();
        if (dsId == null) {
            throw new BusinessException("测点（" + mete.getId() + "）未关联数据源");
        }
        DataSource dataSource = CacheUtil.DS_CACHE.get(dsId);
        if (dataSource == null) {
            throw new BusinessException("测点（" + mete.getId() + "）关联数据源（" + dsId + "）不存在");
        }
        if (!Objects.equals(dataSource.getLinkState(), RunningStatusEnum.normal.code)) {
            throw new BusinessException("测点（" + mete.getId() + "）关联数据源（" + dsId + "）不可用");
        }
        DataSourceTypeEnum type = dataSource.getType();
        DataPointDSHandler handler = handlers.get(type);
        if (handler == null) {
            throw new BusinessException("测点（" + mete.getId() + "）关联数据源（" + dsId + "）所属类型（" + type.name() + "）暂不支持");
        }
        return function.apply(handler, dataSource);
    }

    private Map<String, List<Mete>> groupDataPoint(List<Mete> metes) {
        Map<String, List<Mete>> group = new LinkedHashMap<>();
        // 检测测点是否是一个数据库的同一张表
        for (Mete mete : metes) {
            if (mete.getDatasourceId() == null) {
                throw new BusinessException("测点（" + mete.getId() + "）未关联数据源");
            }
            mete.setPlantStationUnitName(null);
            mete.setPlantStationPointName(null);
            //补充机组和通用点名名称
            Long plantStationUnitId = mete.getPlantStationUnitId();
            if (plantStationUnitId != null) {
                PlantStationUnit stationUnit = plantStationUnitDao.selectById(plantStationUnitId);
                if (stationUnit != null) {
                    mete.setPlantStationUnitName(stationUnit.getName());
                }
            }
            Long plantStationPointId = mete.getPlantStationPointId();
            if (plantStationPointId != null) {
                PlantStationPoint stationPoint = plantStationPointDao.selectById(plantStationPointId);
                if (stationPoint != null) {
                    mete.setPlantStationPointName(stationPoint.getName());
                }
            }
            String key = mete.getDatasourceId() + DataPointUtil.getTableName(mete) + mete.getSourceStrategy().name();
            group.computeIfAbsent(key, k -> new ArrayList<>()).add(mete);
        }
        return group;
    }

    private void getDataPointData(List<Mete> metes, DataPointDataQueryDTO dto,
                                  AtomicReferenceArray<DataPointsDataVO> storage,
                                  CyclicBarrier barrier, CountDownLatch countDownLatch,
                                  AtomicInteger completed, AtomicBoolean loopSwitch,
                                  int idx) throws InterruptedException, BrokenBarrierException {
        countDownLatch.await();

        if (log.isDebugEnabled()) log.debug("{}: start query", idx);

        Object[] obj = callHandler(metes.get(0), (handler, datasource) -> new Object[]{handler, datasource});
        DataPointDSHandler handler = (DataPointDSHandler) obj[0];
        DataSource dataSource = (DataSource) obj[1];

        DataPointsDataVO data;
        DataPointDataQueryDTO queryDTO = new DataPointDataQueryDTO();
        queryDTO.setStartTime(dto.getStartTime());
        queryDTO.setEndTime(dto.getEndTime());
        do {
            if (log.isDebugEnabled()) log.debug("{}: handler query: {}", idx, queryDTO.getOffset());
            data = handler.query(metes, dataSource, queryDTO);
            queryDTO.setConnCacheKey(data.getConnCacheKey());
            queryDTO.setOffset(data.getOffset());
            storage.set(idx, data);
            barrier.await();
        } while (data.getOffset() > 0);
        completed.incrementAndGet();
        data = new DataPointsDataVO();
        data.setColumns(metes.size() + 1);
        data.setItems(Collections.emptyList());
        storage.set(idx, data);
        int total = storage.length();
        while (completed.get() <= total) {
            if (log.isDebugEnabled()) log.debug("{}: break loop, total: {}, {}", idx, total, completed.get());
            barrier.await();
            if (loopSwitch.get()) {
                break;
            }
        }
        if (log.isDebugEnabled()) log.debug("{}: end query", idx);
    }

    private List<Mete> getAndCheckBindMete(List<Long> ids) {
        List<Mete> metes = list(new LambdaQueryWrapper<Mete>()
                .select(Mete::getId, Mete::getMeteCode, Mete::getMeteName, Mete::getSourcePoint, Mete::getPlantStationId, Mete::getDatasourceId, Mete::getTableName, Mete::getTimeColumn, Mete::getColumnName, Mete::getSourceStrategy, Mete::getTagField)
                .in(Mete::getId, ids)
                .isNotNull(Mete::getSourcePoint));
//        if (ids.size() != metes.size()) {
//            Set<Long> set = metes.stream().map(BaseEntity::getId).collect(Collectors.toSet());
//            List<Long> list = ids.stream().filter(i -> !set.contains(i)).collect(Collectors.toList());
//            throw new BusinessException("测点" + list + "不可用，请检查源点是否配置，或者是否关联数据源");
//        }
        return metes;
    }

    private void checkMete(Mete mete) {
        Assert.notNull(mete, () -> new BusinessException("测点不存在"));
        Assert.notBlank(mete.getSourcePoint(), () -> new BusinessException("测点未配置源点信息"));
//        Assert.isTrue(Objects.equals(GlobalConstants.STATUS_1, mete.getState()), () -> new BusinessException("测点未关联数据源"));
    }

}
