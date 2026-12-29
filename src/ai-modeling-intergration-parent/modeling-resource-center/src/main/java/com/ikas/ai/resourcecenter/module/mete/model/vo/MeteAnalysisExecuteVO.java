package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class MeteAnalysisExecuteVO implements Serializable {

        //x轴显示
        private Double xValue;
        //机组集合
        private List<PlantStationUnitChild> unitList;
        //机组编号
        private Integer unitNo;

        @Data
        public class PlantStationUnitChild{

            private Long unitId;

            private String unitName;

            private List<PlantStationPointChild> pointList;
        }

        @Data
        public class PlantStationPointChild{

            private Long pointId;

            private String pointName;

            private Object pointValue;
        }
}
