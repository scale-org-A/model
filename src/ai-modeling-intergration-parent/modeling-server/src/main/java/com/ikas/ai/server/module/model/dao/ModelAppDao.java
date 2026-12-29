package com.ikas.ai.server.module.model.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.ModelAppConfig;
import com.ikas.ai.server.module.model.model.entity.SysTenantResource;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 针对表【t_model_app(模型应用)】的数据库操作Mapper
 *
 * @author lv.yi
 * @see com.ikas.ai.server.module.model.model.ModelApp
 */
public interface ModelAppDao extends BaseMapper<ModelApp> {

    /**
     * 乐观锁更新运行状态
     *
     * @param ids    id集合
     * @param status 状态信息
     * @return 更新数量
     */
    @Update("UPDATE t_model_app SET status = #{status} ,last_run_time = now() " +
            "WHERE id IN (${ids}) AND status != #{status}")
    long updateRunning(@Param("ids") String ids, @Param("status") Integer status);


    @Update("UPDATE t_model_app SET is_official = #{isOfficial} " +
            "WHERE id = (${id})")
    long updateIsOfficial(@Param("id") Long id, @Param("isOfficial") Boolean isOfficial);


    /**
     * 批量根据ip更新配置
     *
     * @param appConfig config
     */
    int updateModelAppConfigBatch(List<ModelAppConfig> appConfig);

    List<ModelApp> getProcessRunStatusTimeOutList(@Param("status") Integer status,@Param("type")Integer type);

    List<SysTenantResource> getListByTenantId(@Param("tenantId") Long tenantId);

    SysTenantResource getDefaultResourceByTenantId(@Param("tenantId") Long tenantId, @Param("type") String type);

    @Select("select * from t_model_app WHERE id = (#{appId})")
    ModelApp getByAppId(@Param("appId") Long appId);

    @Select("select * from t_model_app WHERE app_id = (#{appId})")
    ModelApp getByApp(@Param("appId") String appId);
}




