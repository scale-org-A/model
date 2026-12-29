package com.ikas.ai.resourcecenter.module.dataset.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:49
 * @version: V1.0
 */
@Mapper
public interface DataSetDAO extends BaseMapper<DataSet> {
    List<DataSet> pageQuery(@Param("user") SysUser user,@Param("dto") DataSetDTO dto);

    List<DataSet> listDataSetByUser(@Param("user") SysUser user,
                                    @Param("dto") DataSetDTO dto,
                                    @Param("userWorkGroupIds") List<Long> userWorkGroupIds);
    void setSuperiorSettingNull(Long id);
    void setBasicSettingNull(Long id);

}
