package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.model.PlantStationPoint;
import com.ikas.ai.resourcecenter.module.mete.model.vo.PlantStationPointVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 通用点名表(PlantStationPoint)表服务接口
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
public interface PlantStationPointService extends IService<PlantStationPoint> {

    List<PlantStationPoint> selectAll(PlantStationPoint plantStationPoint);

    void importCSV(MultipartFile file, Long plantStationId);

    void deleteByIds(Long plantStationId, String idList, Boolean checked, String name);

    List<PlantStationPointVO> selectUnitListByPlantStationId(Long plantStationId);

    List<PlantStationPointVO> selectActiveUnitListByPlantStationId(Long plantStationId, String name);

    PlantStationPoint selectOneByName(Long plantStationId, String plantPointName);

    Object saveInfo(PlantStationPoint plantStationPoint);

    Object updateInfo(PlantStationPoint plantStationPoint);

    List<PlantStationPoint> selectPlantStationPointIdList(Long plantStationId);
}

