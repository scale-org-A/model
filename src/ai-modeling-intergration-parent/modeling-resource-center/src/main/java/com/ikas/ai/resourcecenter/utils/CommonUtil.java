package com.ikas.ai.resourcecenter.utils;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/19 15:25
 * @version: V1.0
 */
public class CommonUtil {
    public static void checkUser(SysUser user) {
        Assert.notNull(user, "未获取到用户信息");
        Assert.notNull(user.getId(), "未获取到用户id信息");
        Assert.notBlank(user.getUserName(), "未获取到用户名称信息");
        Assert.notNull(user.getTenantId(), "未获取到用户租户信息");
    }

    public static List<DataSource> datasourceCreaterCheck(SysUser user, List<DataSource> list) {
        Long tenantId = user.getTenantId();
        //String creater = user.getUserName();
        //list.forEach(entity -> entity.setIsCreater(StringUtils.equals(creater, entity.getCreateBy()) && Objects.equals(tenantId, entity.getTenantId())));
        list.forEach(entity -> Objects.equals(tenantId, entity.getTenantId()));
        return list;
    }

    public static List<DataSet> datasetCreaterCheck(SysUser user, List<DataSet> list) {
        String creater = user.getUserName();
        Long tenantId = user.getTenantId();
        list.forEach(entity -> entity.setIsCreater(StringUtils.equals(creater, entity.getCreateBy()) && Objects.equals(tenantId, entity.getTenantId())));
        return list;
    }

}
