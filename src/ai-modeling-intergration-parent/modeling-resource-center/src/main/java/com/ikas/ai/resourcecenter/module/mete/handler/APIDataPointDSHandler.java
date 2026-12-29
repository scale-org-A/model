package com.ikas.ai.resourcecenter.module.mete.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import com.ikas.ai.resourcecenter.module.mete.model.APIAccessResult;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import com.ikas.ai.resourcecenter.module.mete.utils.DataFilterUtil;
import com.ikas.ai.resourcecenter.utils.JacksonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 20:07
 * @version: V1.0
 */
@Component
public class APIDataPointDSHandler implements DataPointDSHandler {
    private static final Logger logger = LoggerFactory.getLogger(APIDataPointDSHandler.class);

    @Autowired
    private ApiDataSourceService apiDataSourceService;

    @Value("${data.point.query.batch.size:5000}")
    private int defaultPageSize;

    @Override
    public DataPointDataVO query(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto) {
        List<List<Object>> items = query(dataSource.getId(), mete.getMeteCode(), dto);
        DataPointDataVO vo = new DataPointDataVO();
        if (CollUtil.isEmpty(items)) {
            vo.setTime(Collections.emptyList());
            vo.setData(Collections.emptyList());
            vo.setOffset(-1);
        } else {
            int pageSize = dto.getSize() != null && dto.getPage() != null ? dto.getSize() : defaultPageSize;
            DataFilterUtil.filterData(vo, dto, items, pageSize);
        }
        return vo;
    }

    @Override
    public DataPointsDataVO query(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto) {
        DataPointsDataVO vo = new DataPointsDataVO();
        if (CollUtil.isEmpty(metes)) {
            vo.setColumns(0);
            vo.setItems(Collections.emptyList());
            vo.setOffset(-1);
            return vo;
        }
        vo.setColumns(metes.size() + 1);
        String ids = ArrayUtil.join(metes.stream().map(Mete::getMeteCode).toArray(String[]::new), ",");
        List<List<Object>> items = query(dataSource.getId(), ids, dto);
        if (CollUtil.isNotEmpty(items)) {
            int pageSize = dto.getSize() != null && dto.getPage() != null ? dto.getSize() : defaultPageSize;
            DataFilterUtil.filterData(vo, dto, items, pageSize);
        } else {
            vo.setItems(items);
            vo.setOffset(-1);
        }
        return vo;
    }

    @Override
    public List<List<Object>> query(Mete mete, DataSource dataSource, DataPointOutQueryDTO dto) {
        Float hVal = DataFilterUtil.getHVal(mete);
        Float lVal = DataFilterUtil.getLVal(mete);
        if (hVal == null && lVal == null) {
            return Collections.emptyList();
        } else {
            String startTime = DateUtil.formatLocalDateTime(dto.getStartTime());
            String endTime = DateUtil.formatLocalDateTime(dto.getEndTime());
            int outPageSize = dto.getSize();
            int outOffset = (dto.getPage() - 1) * outPageSize;
            List<List<Object>> out = new ArrayList<>(outPageSize);
            APIAccessResult<List<List<Object>>> result;
            int queryPage = 1;
            int s = 0;
            outer:
            do {
                result = accessApi(dataSource.getId(), mete.getMeteCode(), startTime, endTime, queryPage++, defaultPageSize);
                if (result.getCode() != 200) {
                    throw new RuntimeException("访问API数据源异常：" + result.getMsg());
                }
                List<List<Object>> data = result.getData();
                for (int i = 0; i < data.size(); i++) {
                    List<Object> d = data.get(i);
                    Object o = d.get(1);
                    if (o == null) {
                        continue;
                    }
                    double v = DataFilterUtil.object2Double(o);
                    boolean b = hVal != null && v > hVal || lVal != null && v < lVal;
                    if (b) {
                        if (s++ < outOffset) {
                            continue;
                        }
                        d.set(0, DataFilterUtil.object2TimeString(d.get(0)));
                        out.add(d);
                        if (out.size() == outPageSize) {
                            break outer;
                        }
                    }
                }
                if (data.size() < defaultPageSize) {
                    break;
                }
            } while (out.size() < outPageSize);
            return out;
        }
    }

    @Override
    public DataPointVO count(Mete mete, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        DataPointVO vo = new DataPointVO();
        BeanUtils.copyProperties(mete, vo);
        vo.setId(mete.getId());

        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        double sum = 0;
        long count = 0;
        int out = 0;
        Float hVal = DataFilterUtil.getHVal(mete);
        Float lVal = DataFilterUtil.getLVal(mete);
        boolean countOut = hVal != null || lVal != null;
        boolean done = false;
        int queryPage = 1;
        String sTime = DateUtil.formatLocalDateTime(startTime);
        String eTime = DateUtil.formatLocalDateTime(endTime);
        APIAccessResult<List<List<Object>>> result;
        do {
            result = accessApi(dataSource.getId(), mete.getMeteCode(), sTime, eTime, queryPage++, defaultPageSize);
            if (result.getCode() != 200) {
                throw new RuntimeException("访问API数据源异常：" + result.getMsg());
            }
            if (CollUtil.isNotEmpty(result.getData())) {
                List<Double> data = result.getData().stream()
                        .filter(i -> i.get(1) != null)
                        .map(i -> DataFilterUtil.object2Double(i.get(1)))
                        .collect(Collectors.toList());
                done = true;
                DoubleSummaryStatistics collect = data.stream().collect(Collectors.summarizingDouble(x -> x));
                max = Math.max(max, collect.getMax());
                min = Math.min(min, collect.getMin());
                sum += collect.getSum();
                count += result.getData().size();
                if (countOut) {
                    out += data.stream().filter(v -> hVal != null && v > hVal || lVal != null && v < lVal).count();
                }
                if (data.size() < defaultPageSize) {
                    break;
                }
            } else {
                break;
            }
        } while (true);

        vo.setTotal(count);
        if (done) {
            vo.setAvg(sum / count);
            vo.setMax(max);
            vo.setMin(min);
            vo.setOut(out);
        } else {
            logger.info("API数据源, 返回空数据, id: {}, dsId: {}", mete.getId(), dataSource.getId());
        }

        return vo;
    }

    @Override
    public List<DataPointVO> count(List<Mete> metes, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        return metes.stream().map(m -> count(m, dataSource, startTime, endTime)).collect(Collectors.toList());
    }

    @Override
    public boolean checkDatasource(Mete mete, DataSource dataSource) {
        String startTime = "1970-01-01 00:00:00";
        String endTime = DateUtil.formatLocalDateTime(LocalDateTime.now());
        try {
            APIAccessResult<List<List<Object>>> result = accessApi(dataSource.getId(), mete.getMeteCode(), startTime, endTime, 1, 1);
            return result.getCode() != 200;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.API;
    }

    private List<List<Object>> query(Long dsId, String ids, DataPointDataQueryDTO dto) {
        APIAccessResult<List<List<Object>>> result = accessApi(dsId, ids, dto);
        if (result.getCode() != 200) {
            throw new RuntimeException("访问API数据源异常：" + result.getMsg());
        }
        List<List<Object>> data = result.getData();
        if (CollUtil.isNotEmpty(data)) {
            List<List<Object>> items = new ArrayList<>(data.size());
            for (List<Object> d : data) {
                Object o = d.get(0);
                if (!(o instanceof Number)) {
                    continue;
                }
                Number n = (Number) o;
                d.set(0, new Timestamp(n.longValue()));
                items.add(d);
            }
            return items;
        }
        return Collections.emptyList();
    }

    private APIAccessResult<List<List<Object>>> accessApi(Long dsId, String ids, DataPointDataQueryDTO dto) {
        String startTime = DateUtil.formatLocalDateTime(dto.getStartTime());
        String endTime = DateUtil.formatLocalDateTime(dto.getEndTime());
        long pageNum;
        int pageSize;
        if (dto.getPage() != null && dto.getSize() != null) {
            pageNum = dto.getPage();
            pageSize = dto.getSize();
        } else {
            pageNum = (long) Math.ceil(dto.getOffset() / defaultPageSize) + 1;
            pageSize = defaultPageSize;
        }
        return accessApi(dsId, ids, startTime, endTime, pageNum, pageSize);
    }

    private APIAccessResult<List<List<Object>>> accessApi(Long dsId, String ids, String startTime, String endTime, long pageNum, int pageSize) {
        ApiDataSourceAccessDTO accessDTO = new ApiDataSourceAccessDTO();
        accessDTO.setId(dsId);
        Map<String, Object> params = new HashMap<>();
        params.put("ids", ids);
        if (StrUtil.isNotBlank(startTime)) {
            params.put("startTime", startTime);
        }
        if (StrUtil.isNotBlank(endTime)) {
            params.put("endTime", endTime);
        }
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        params.put("type", 2);
        accessDTO.setParams(params);
        String jsonStr = apiDataSourceService.accessApiDataSource(accessDTO);
        return JacksonUtil.readValue(jsonStr, new TypeReference<APIAccessResult<List<List<Object>>>>() {
        });
    }
}
