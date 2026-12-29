package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.utils.CharsetUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationPointDao;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.dto.UpdateMeteDataDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationPointVO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationPointService;
import com.ikas.ai.utils.AuthUtil;
import com.opencsv.CSVReader;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 通用点名表(PlantStationPoint)表服务实现类
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@Service("plantStationPointService")
public class PlantStationPointServiceImpl extends ServiceImpl<PlantStationPointDao, PlantStationPoint> implements PlantStationPointService {

    @Resource
    private PlantStationPointDao plantStationPointDao;
    @Resource
    private MeteDao meteDao;
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<PlantStationPoint> selectAll(PlantStationPoint plantStationPoint) {
        LambdaQueryWrapper<PlantStationPoint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationPoint::getPlantStationId, plantStationPoint.getPlantStationId());
        queryWrapper.like(StringUtil.isNotBlank(plantStationPoint.getName()), PlantStationPoint::getName, plantStationPoint.getName());
        List<PlantStationPoint> list = plantStationPointDao.selectList(queryWrapper);
        return list;
    }

    @Override
    @Transactional
    public void importCSV(MultipartFile file, Long plantStationId) {
        try {
            Set<String> fields = readCsvFile(file);
            List<PlantStationPoint> pointList = fields.stream().map(field -> {
                Long id = IdUtil.getSnowflakeNextId();
                PlantStationPoint plantStationPoint = new PlantStationPoint();
                plantStationPoint.setId(id);
                plantStationPoint.setName(field);
                plantStationPoint.setPlantStationId(plantStationId);
                return plantStationPoint;
            }).collect(Collectors.toList());
            plantStationPointDao.saveOrUpdateBatch(pointList);
            //更新测点数据
            List<UpdateMeteDataDTO> dataDTOS = pointList.stream().map(item -> {
                UpdateMeteDataDTO dataDTO = new UpdateMeteDataDTO();
                dataDTO.setId(item.getId());
                dataDTO.setName(item.getName());
                dataDTO.setPlantStationId(item.getPlantStationId());
                dataDTO.setTenantId(AuthUtil.getTenantId());
                return dataDTO;
            }).collect(Collectors.toList());

            LambdaQueryWrapper<Mete> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Mete::getPlantStationId, plantStationId);
            Long count = meteDao.selectCount(queryWrapper);
            if (count > 0) {
                //批量更新测点 -- 存在测点数据才开始更新，否则跳过
                batchUpdatePlantStationPointName(dataDTOS);
            }
        } catch (Exception e) {
            throw new BusinessException("导入失败, " + e.getMessage());
        }
    }

    @Override
    public void deleteByIds(Long plantStationId, String idList, Boolean checked, String name) {
        LambdaQueryWrapper<PlantStationPoint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationPoint::getPlantStationId, plantStationId);
        queryWrapper.like(StringUtils.isNotBlank(name), PlantStationPoint::getName, name);
        if (checked) {
            if (StringUtils.isBlank(idList)) {
                //全选&&未勾中，删除该电厂全部通用点名
                plantStationPointDao.delete(queryWrapper);
            } else {
                //全选&&勾中，排除idList的数据
                List<String> list = Arrays.asList(idList.split(","));
                queryWrapper.notIn(PlantStationPoint::getId, list);
                plantStationPointDao.delete(queryWrapper);
            }
        } else {
            if (!StringUtils.isBlank(idList)) {
                //未全选&&勾中，删除idList的数据
                List<String> list = Arrays.asList(idList.split(","));
                plantStationPointDao.deleteBatchIds(list);
            }
        }
    }

    /**
     * 根据厂站id 查询点名列表
     *
     * @param plantStationId
     * @return
     */
    @Override
    public List<PlantStationPointVO> selectUnitListByPlantStationId(Long plantStationId) {
        LambdaQueryWrapper<PlantStationPoint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationPoint::getPlantStationId, plantStationId);
        List<PlantStationPoint> plantStationPoints = plantStationPointDao.selectList(queryWrapper);
        List<PlantStationPointVO> list = plantStationPoints.stream().map(item -> {
            PlantStationPointVO vo = new PlantStationPointVO();
            BeanUtil.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
        return list;
    }

    //查询可用通用点名
    @Override
    public List<PlantStationPointVO> selectActiveUnitListByPlantStationId(Long plantStationId, String name) {
        List<PlantStationPointVO> list = plantStationPointDao.selectActiveUnitListByPlantStationId(plantStationId, name);
        return list;
    }

    @Override
    public PlantStationPoint selectOneByName(Long plantStationId, String plantPointName) {
        LambdaQueryWrapper<PlantStationPoint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationPoint::getPlantStationId, plantStationId);
        queryWrapper.eq(PlantStationPoint::getName, plantPointName);
        PlantStationPoint plantStationPoint = plantStationPointDao.selectOne(queryWrapper);
        return plantStationPoint;
    }

    @Override
    public List<PlantStationPoint> selectPlantStationPointIdList(Long plantStationId) {
        List<PlantStationPoint> list = lambdaQuery().select(PlantStationPoint::getId, PlantStationPoint::getName).eq(PlantStationPoint::getPlantStationId, plantStationId).list();
        return list;
    }

    @Override
    @Transactional
    public Object saveInfo(PlantStationPoint plantStationPoint) {
        boolean b = save(plantStationPoint);
        //更新测点关联的机组信息
        meteDao.updatePlantStationPointName(plantStationPoint.getPlantStationId(), plantStationPoint.getId(), plantStationPoint.getName(), AuthUtil.getTenantId());
        return b;
    }

    @Override
    @Transactional
    public Object updateInfo(PlantStationPoint plantStationPoint) {
        boolean b = updateById(plantStationPoint);
        //更新测点关联的机组信息
//        meteDao.updateNameNULL(plantStationPoint.getPlantStationId(), "plant_station_point_id", plantStationPoint.getId(), AuthUtil.getTenantId());
        meteDao.updatePlantStationPointName(plantStationPoint.getPlantStationId(), plantStationPoint.getId(), plantStationPoint.getName(), AuthUtil.getTenantId());
        return b;
    }


    /**
     * 读取文件数据
     *
     * @param file
     * @return
     */
    private Set<String> readCsvFile(MultipartFile file) {
        Set<String> set = new LinkedHashSet<>();
        String encoding = detectEncoding(file);
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(file.getInputStream(), encoding));
             CSVReader reader = new CSVReader(bufferedReader)) {
            List<String[]> records = reader.readAll();
            for (String[] record : records) {
                for (String field : record) {
                    if (field != null && !field.startsWith("通用测点")) {
                        set.add(field.trim());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return set;
    }

    private String detectEncoding(MultipartFile file) {
        try {
            String charset = CharsetUtil.getCharset(file);
            return StringUtil.isNotBlank(charset) && charset.indexOf("GBK") != -1 ? "GBK" : "UTF-8";
        } catch (IOException e) {
            throw new BusinessException("文件编码错误", e);
        }
    }

    /**
     * 批量修改数据
     *
     * @param dataDTOS
     */
    public void batchUpdatePlantStationPointName(List<UpdateMeteDataDTO> dataDTOS) {
        long start = System.currentTimeMillis();

        int batchSize = 5000;
        int totalSize = dataDTOS.size();
        int fromIndex = 0;

        String sql = "UPDATE t_mete_mete SET plant_station_point_id = ? WHERE plant_station_point_name = ? AND plant_station_id = ? AND tenant_id = ?";

        while (fromIndex < totalSize) {
            int toIndex = Math.min(fromIndex + batchSize, totalSize);
            List<UpdateMeteDataDTO> subList = dataDTOS.subList(fromIndex, toIndex);

            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    UpdateMeteDataDTO dto = subList.get(i);
                    ps.setLong(1, dto.getId());
                    ps.setString(2, dto.getName());
                    ps.setLong(3, dto.getPlantStationId());
                    ps.setLong(4, dto.getTenantId());
                }

                @Override
                public int getBatchSize() {
                    return subList.size();
                }
            });

            fromIndex += batchSize;
        }

        long end = System.currentTimeMillis();

        System.out.println("执行批量更新通用点名ID花费时间: " + (end - start) / 1000 + "s");
    }
}

