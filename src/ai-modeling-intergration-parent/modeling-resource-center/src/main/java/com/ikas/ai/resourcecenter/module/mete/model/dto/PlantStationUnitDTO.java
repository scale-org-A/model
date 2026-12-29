package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.resourcecenter.module.mete.model.PlantStationUnit;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class PlantStationUnitDTO implements Serializable {

    @NotNull(message = "厂站ID必填")
    private Long plantStationId;

    private List<PlanStationUnitChildDTO> addList;

    private List<PlantStationUnit> updateList;

    private List<Long> delList;

    @Data
    public class PlanStationUnitChildDTO {

        private String name;
        //机组描述
        private String description;
        //厂站ID
        private Long plantStationId;

    }

}
