package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.LoginLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * All rights Reserved, Designed By www.sunseagear.com
 *
 * @version V1.0
 * @package com.sunseagear.wind.modules.sys.mapper
 * @title: 登陆日志数据库控制层接口
 * @description: 登陆日志数据库控制层接口
 * @author: sys * @date: 2018-09-28 11:31:36
 * @copyright: 2018 www.sunseagear.com Inc. All rights reserved.
 */
@Mapper
public interface LoginLogDao extends BaseMapper<LoginLog> {

    @Delete("delete from t_sys_login_log where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}
