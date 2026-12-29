package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysDictItem;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DataSourceDAO extends BaseMapper<DataSource> {

//    List<DataSource> listSources(DataSourceQueryDTO dataSourceQueryDTO);
//
//    List<DataSource> checkName(@Param("userName") String userName, @Param("sourceId") String sourceId, @Param("parentId") String parentId, @Param("name") String name);
//
//    @Select("SELECT * FROM t_data_source_schemas where source_id = #{sourceId}")
//    SourceSchemas selectSchemasBySource(String sourceId);
//
//    @Update("update t_data_source set job_id = #{jobId} where name = #{name} and type = #{type}")
//    void updateJobIdByName(DataSource dataSource);

    void batchUpdateLinkStateById(List<DataSource> sources);

    /**
     * 查询授权下能访问的数据源集合
     *
     * @param user
     * @param dto
     * @param userWorkGroupIds
     * @return
     */
    List<DataSource> listDataSourceByUser(@Param("user") SysUser user,
                                          @Param("dto") DataSourceQueryDTO dto,
                                          @Param("userWorkGroupIds") List<Long> userWorkGroupIds);

    /**
     * 查询授权下能访问的数据源集合
     *
     * @param user
     * @param dto
     * @param userWorkGroupIds
     * @return
     */
    List<DataSource> listPartDataSourceByUser(@Param("user") SysUser user,
                                              @Param("dto") DataSourceQueryDTO dto,
                                              @Param("userWorkGroupIds") List<Long> userWorkGroupIds);

    /**
     * 分页查询
     * @param user
     * @param type
     * @param dto
     * @return
     */
    List<DataSource> pageQuery(@Param("user") SysUser user,@Param("type") String type,@Param("dto") DataSourceQueryDTO dto);


    /**
     * 查询特定类型的授权下能访问的数据源
     *
     * @param user
     * @param type
     * @param dto
     * @param userWorkGroupIds
     * @return
     */
    List<DataSource> listSpecificDataSourceByUser(@Param("user") SysUser user,
                                                  @Param("type") String type,
                                                  @Param("dto") DataSourceQueryDTO dto,
                                                  @Param("userWorkGroupIds") List<Long> userWorkGroupIds);


    /**
     * 查询数据库的授权下能访问的数据源
     * @param user
     * @param type
     * @param dto
     * @param userWorkGroupIds
     * @return
     */
    List<DataSource> listJDBCDataSourceByUser(@Param("user") SysUser user,
                                                  @Param("type") String type,
                                                  @Param("dto") DataSourceQueryDTO dto,
                                                  @Param("userWorkGroupIds") List<Long> userWorkGroupIds);


    List<SysDictItem> getSysDictItemByCode(@Param("code") String code);

}
