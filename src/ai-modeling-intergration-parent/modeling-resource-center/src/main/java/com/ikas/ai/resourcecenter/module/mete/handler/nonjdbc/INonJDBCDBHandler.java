package com.ikas.ai.resourcecenter.module.mete.handler.nonjdbc;

import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointOutVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc: 非JDBC数据库操作
 * @author: wx
 * @date: 2023/8/3 10:10
 * @version: V1.0
 */
public interface INonJDBCDBHandler {

    DataPointDataVO handler(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto);

    DataPointsDataVO handler(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto);

    List<List<Object>> handler(Mete mete, DataSource dataSource, DataPointOutQueryDTO dto);

    DataPointVO count(Mete mete, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime);

    List<DataPointVO> count(List<Mete> metes, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime);

    String support();
}
