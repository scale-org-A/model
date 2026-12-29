package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationPointDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationUnitDao;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStation;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationVO;
import com.ikas.ai.resourcecenter.module.mete.service.PlantStationService;
import com.ikas.ai.utils.AuthUtil;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:57
 * @version: V1.0
 */
@Service
public class PlantStationServiceImpl extends ServiceImpl<PlantStationDao, PlantStation> implements PlantStationService {

    @Resource
    private PlantStationDao plantStationDAO;
    @Resource
    private PlantStationPointDao plantStationPointDao;
    @Resource
    private PlantStationUnitDao plantStationUnitDao;
    @Resource
    private MeteDao meteDao;

    /**
     * 分页查询
     * @param name
     * @return
     */
    @Override
    public List<PlantStationVO> pageQuery(String name) {
        List<PlantStationVO> list = plantStationDAO.pageQuery(AuthUtil.getUsername(),AuthUtil.getTenantId(), name);
        return list;
    }

    @Override
    public List<PlantStation> listPlantStation(PlantStationQueryDTO dto) {
        return list(new LambdaQueryWrapper<PlantStation>()
                .like(StrUtil.isNotBlank(dto.getName()), PlantStation::getName, dto.getName())
                .eq(StrUtil.isNotBlank(dto.getType()), PlantStation::getType, dto.getType())
                .eq(PlantStation::getState, GlobalConstants.STATUS_1)
//                .eq(PlantStation::getCreateBy, AuthUtil.getUsername())
                .eq(PlantStation::getTenantId, AuthUtil.getTenantId()));
    }

    @Override
    public PlantStation addPlantStation(PlantStationDTO dto) {
        PlantStation po = new PlantStation();
        BeanUtils.copyProperties(dto, po);
        po.setState(GlobalConstants.STATUS_1);
        save(po);
        return po;
    }

    @Override
    public PlantStation updatePlantStation(PlantStationDTO dto) {
        Long id = dto.getId();
        PlantStation po = getById(dto.getId());
        Assert.notNull(po, "厂站信息不存在: {}", id);
        BeanUtils.copyProperties(dto, po);
        updateById(po);
        return po;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public PlantStation deletePlantStation(Long id) {
        PlantStation po = getById(id);
        Assert.notNull(po, "厂站信息不存在: {}", id);
        removeById(id);
        meteDao.delete(new LambdaQueryWrapper<Mete>().eq(Mete::getPlantStationId, id));
        plantStationUnitDao.delete(new LambdaQueryWrapper<PlantStationUnit>().eq(PlantStationUnit::getPlantStationId, id));
        plantStationPointDao.delete(new LambdaQueryWrapper<PlantStationPoint>().eq(PlantStationPoint::getPlantStationId, id));
        return po;
    }

    /**
     * 校验操作数据是否合法
     * @param id
     */
    public void validateOperation(Long id){
        if(id == null){
            throw new BusinessException("厂站ID必填");
        }
        Long tenantId = LoginHelper.getTenantId();
        LambdaQueryWrapper<PlantStation> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(PlantStation::getTenantId, tenantId);
        queryWrapper.eq(PlantStation::getId, id);
        PlantStation plantStation = plantStationDAO.selectOne(queryWrapper);
        Assert.notNull(plantStation, "操作不合法");
    }

}
