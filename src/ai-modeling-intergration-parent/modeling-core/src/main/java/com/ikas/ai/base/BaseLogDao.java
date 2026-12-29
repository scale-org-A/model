package com.ikas.ai.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.OperationLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.context.annotation.Primary;

@Primary
@Mapper
public interface BaseLogDao extends BaseMapper<OperationLog> {

    /**
     * 操作日志保存-- 这里不要用insert注解，否则会出现报错
     *
     * @param operationLog
     */
    @Select("insert into t_sys_operate_log(id,title,content,log_type,request_uri,browser,os,operation_ip,operation_name,method,params,msg,status,create_by,create_time,request_action,tenant_id,function_name,operation_username) " +
            "values(#{id},#{title},#{content},#{logType},#{requestUri},#{browser},#{os},#{operationIp},#{operationName},#{method},#{params},#{msg},#{status},#{createBy},#{createTime},#{requestAction}, #{tenantId},#{function},#{operationUsername} )")
    void saveLog(OperationLog operationLog);

    @Delete("delete from t_sys_operate_log where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}
