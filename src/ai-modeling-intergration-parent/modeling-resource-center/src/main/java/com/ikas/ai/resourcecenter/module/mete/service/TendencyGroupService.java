package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.dao.TendencyGroupDao;
import com.ikas.ai.resourcecenter.module.mete.model.TendencyGroup;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2023/6/28 14:01
 */
@Service
@DSTransactional
public class TendencyGroupService extends ServiceImpl<TendencyGroupDao, TendencyGroup> {

    public void add(TendencyGroup tendencyGroup) {
        try {
            this.save(tendencyGroup);
        }catch (DuplicateKeyException  e) {
            log.error("趋势组名称重复，请修改后再保存", e);
            throw new BusinessException("趋势组名称重复，请修改后再保存");
        }catch (Exception e) {
            Throwable cause = e.getCause();
            if (cause instanceof SQLIntegrityConstraintViolationException) {
                log.error("趋势组名称重复，请修改后再保存", e);
                throw new BusinessException("趋势组名称重复，请修改后再保存");
            } else {
                log.error("趋势组名称重复，请修改后再保存", e);
            }
            throw new BusinessException(e.getMessage());
        }
    }

    public TendencyGroup getById(Integer id) {
        return this.getById(id);
    }

    public List<TendencyGroup> list(String groupName, Long plantStationId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        return lambdaQuery().like(StringUtil.isNotBlank(groupName),
                        TendencyGroup::getGroupName, groupName)
                .eq(TendencyGroup::getPlantStationId, plantStationId)
                .eq(TendencyGroup::getCreateBy, loginUser.getUserName()).list();
    }

    public void remove(Long id) {
        this.removeById(id);
    }
}
