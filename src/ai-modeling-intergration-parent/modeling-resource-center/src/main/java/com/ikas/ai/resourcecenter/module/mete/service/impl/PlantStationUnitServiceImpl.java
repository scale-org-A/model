package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationUnitDao;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationUnitDTO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationUnitService;
import com.ikas.ai.utils.AuthUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 厂站机组表(PlantStationUnit)表服务实现类
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@Service("plantStationUnitService")
public class PlantStationUnitServiceImpl extends ServiceImpl<PlantStationUnitDao, PlantStationUnit> implements PlantStationUnitService {

    @Resource
    private PlantStationUnitDao plantStationUnitDao;
    @Resource
    private MeteDao meteDao;

    @Override
    public List<PlantStationUnit> selectAll(PlantStationUnit plantStationUnit) {
        LambdaQueryWrapper<PlantStationUnit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationUnit::getPlantStationId, plantStationUnit.getPlantStationId());
        queryWrapper.like(StringUtil.isNotBlank(plantStationUnit.getName()), PlantStationUnit::getName, plantStationUnit.getName());
        return plantStationUnitDao.selectList(queryWrapper);
    }

    @Override
    public void deleteByIds(Long plantStationId, List<Long> idList) {
        LambdaQueryWrapper<PlantStationUnit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationUnit::getPlantStationId, plantStationId);
        queryWrapper.in(PlantStationUnit::getId, idList);
        plantStationUnitDao.delete(queryWrapper);
    }

    /**
     * 新增和更新数据
     * @param plantStationUnitDTO
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void insertOrUpdate(PlantStationUnitDTO plantStationUnitDTO) {
        Long plantStationId = plantStationUnitDTO.getPlantStationId();
        List<Long> delList = plantStationUnitDTO.getDelList();
        if(CollectionUtil.isNotEmpty(delList)){
            deleteByIds(plantStationId, delList);
        }
        List<PlantStationUnit> updateList = plantStationUnitDTO.getUpdateList();
        if(CollectionUtil.isNotEmpty(updateList)){
            for (int i = 0; i < updateList.size(); i++) {
                PlantStationUnit plantStationUnit = updateList.get(i);
                if(plantStationUnit.getId() == null){
                    throw new BusinessException("更新数据需传记录ID");
                }
                PlantStationUnit stationUnit = plantStationUnitDao.selectById(plantStationUnit.getId());
                if(stationUnit == null){
                    throw new BusinessException("记录[" + stationUnit.getName() + "]不存在");
                }
                stationUnit.setName(plantStationUnit.getName());
                stationUnit.setDescription(plantStationUnit.getDescription());
                plantStationUnitDao.updateById(stationUnit);

                //更新测点机组名称
                LambdaQueryWrapper<Mete> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Mete::getPlantStationId, plantStationId);
                queryWrapper.eq(Mete::getPlantStationUnitId, stationUnit.getId());
                Long count = meteDao.selectCount(queryWrapper);
                if(count > 0) {
//                    meteDao.updateNameNULL(plantStationId, "plant_station_unit_id",  plantStationUnit.getId(), AuthUtil.getTenantId());
                    meteDao.updatePlantStationUnitName(plantStationId, plantStationUnit.getId(), stationUnit.getName(), AuthUtil.getTenantId());
                }
            }
        }
        List<PlantStationUnitDTO.PlanStationUnitChildDTO> addList = plantStationUnitDTO.getAddList();
        if(CollectionUtil.isNotEmpty(addList)){
            for (int i = 0; i < addList.size(); i++) {
                PlantStationUnitDTO.PlanStationUnitChildDTO plantStationUnit = addList.get(i);
                PlantStationUnit plantStationUnitAdd = new PlantStationUnit();
                plantStationUnitAdd.setName(plantStationUnit.getName());
                plantStationUnitAdd.setDescription(plantStationUnit.getDescription());
                plantStationUnitAdd.setPlantStationId(plantStationId);
                plantStationUnitDao.insert(plantStationUnitAdd);

                //更新测点关联的机组信息 -- 存在测点才更新
                LambdaQueryWrapper<Mete> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Mete::getPlantStationId, plantStationId);
                Long count = meteDao.selectCount(queryWrapper);
                if(count > 0) {
                    meteDao.updatePlantStationUnitName(plantStationId, plantStationUnitAdd.getId(), plantStationUnit.getName(), AuthUtil.getTenantId());
                }
            }
        }
    }

    @Override
    public List<PlantStationUnit> selectUnitListByPlantStationId(Long plantStationId) {
        LambdaQueryWrapper<PlantStationUnit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationUnit::getPlantStationId, plantStationId);
        List<PlantStationUnit> list = plantStationUnitDao.selectList(queryWrapper);
        return list;
    }

    @Override
    public PlantStationUnit selectOneByName(Long plantStationId, String plantUnitName) {
        LambdaQueryWrapper<PlantStationUnit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlantStationUnit::getPlantStationId, plantStationId);
        queryWrapper.eq(PlantStationUnit::getName, plantUnitName);
        PlantStationUnit plantStationUnit = plantStationUnitDao.selectOne(queryWrapper);
        return plantStationUnit;
    }

    @Override
    public List<PlantStationUnit> selectPlantStationUnitIdList(Long plantStationId) {
        List<PlantStationUnit> list = lambdaQuery().select(PlantStationUnit::getId, PlantStationUnit::getName).eq(PlantStationUnit::getPlantStationId, plantStationId).list();
        return list;
    }

}

