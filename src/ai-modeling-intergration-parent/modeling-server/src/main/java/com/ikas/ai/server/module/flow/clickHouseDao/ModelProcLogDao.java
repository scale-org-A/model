package com.ikas.ai.server.module.flow.clickHouseDao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/9/6
 * @Description: TODO
 */
public interface ModelProcLogDao extends BaseMapper<ModelProcLog> {
    List<ModelProcLog> selectHistoryByModelProcInstanceIds(@Param("instanceIds") List<Long> instanceIds);
}
