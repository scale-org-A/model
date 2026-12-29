package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.model.model.ModelAppUsage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 针对表【t_model_app_usage(模型应用使用记录)】的数据库操作Mapper
 *
 * @author lv.yi
 * @see com.ikas.ai.server.module.model.model.ModelAppUsage
 */
public interface ModelAppUsageDao extends BaseMapper<ModelAppUsage> {

    /**
     * 使用乐观锁更新时间
     *
     * @param appId     appId
     * @param versionId versionId
     * @param runTime   运行时间
     * @return 是否更新成功
     */
    @Update("UPDATE t_model_app_usage SET run_time = #{runTime} " +
            "WHERE app_id = #{appId} AND instance_id = #{versionId} AND run_time = -1")
    boolean updateTime(@Param("appId") Long appId, @Param("versionId") Long versionId, @Param("runTime") long runTime);

    /**
     * 统计分组数据
     *
     * @param appId  应用id
     * @param userId 用户id
     * @param start  起始时间
     * @param end    结束时间
     * @return 结果集
     */
    List<ModelAppUsage> groupByUserId(@Param("appId") Long appId,
                                      @Param("userId") Long userId,
                                      @Param("start") Date start,
                                      @Param("end") Date end);


    /**
     * 获取单个应用的QPS
     *
     * @param appId  appId
     * @param minute 几分钟（int）
     * @return Double
     */
    Double getQpsByAppId(@Param("appId") Long appId, @Param("minute") int minute);

    /**
     * 获取多个应用的QPS
     *
     * @param appIds appIds
     * @param minute 几分钟（int）
     * @return Map<Long, Double>
     */
    List<Map<String, Object>> getQpsByAppIds(@Param("appIds") List<Long> appIds, @Param("minute") int minute);


    /**
     * 获取单个租户的QPS
     *
     * @param tenantId tenantId
     * @param minute   几分钟（int）
     * @return Double
     */
    Double getQpsTenantId(@Param("tenantId") Long tenantId, @Param("minute") int minute);


    /**
     * 获取多租户的QPS
     *
     * @param tenantIds tenantIds
     * @param minute    几分钟（int）
     * @return Map<Long, Double>
     */
    List<Map<String, Object>> getQpsByTenantIds(@Param("tenantIds") List<Long> tenantIds, @Param("minute") int minute);

    /**
     * 分页删除 t_model_app_usage
     *
     * @param appId
     * @return
     */
    @Delete("DELETE FROM t_model_app_usage where app_id = #{appId} limit 1000")
    long deleteModelAppUsage(@Param("appId") Long appId);

    /**
     * 分页删除 t_model_app_usage
     *
     * @param createTime
     * @return
     */
    @Delete("DELETE FROM t_model_app_usage where create_time <= #{createTime} limit 1000")
    long deleteModelAppUsageBeforeTime(@Param("createTime") Date createTime);

    /**
     * 获取已经执行三个小时的应用记录
     *
     * @param createTime
     * @return
     */
    @Select("SELECT * FROM t_model_app_usage WHERE success = 2 and create_time <= #{createTime}")
    List<ModelAppUsage> getDoingModelAppUsage(@Param("createTime") Date createTime);
}




