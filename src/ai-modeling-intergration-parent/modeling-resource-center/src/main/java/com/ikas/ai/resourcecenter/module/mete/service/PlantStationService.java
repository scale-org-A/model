package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStation;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.PlantStationQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationVO;

import java.util.List;

/**
 * @desc: 厂站服务
 * @author: wx
 * @date: 2023/8/1 10:27
 * @version: V1.0
 */
public interface PlantStationService extends IService<PlantStation> {

    List<PlantStationVO> pageQuery(String name);
    /**
     * 新增文件上传记录
     * @param dto
     * @return
     */
    PlantStation addPlantStation(PlantStationDTO dto);

    /**
     * 删除文件上传记录
     * @param id
     * @return
     */
    PlantStation deletePlantStation(Long id);

    /**
     * 修改文件上传记录
     * @param dto
     * @return
     */
    PlantStation updatePlantStation(PlantStationDTO dto);

    /**
     * 查询测点数据导入记录列表
     * @param dto
     * @return
     */
    List<PlantStation> listPlantStation(PlantStationQueryDTO dto);

    void validateOperation(Long id);

}
