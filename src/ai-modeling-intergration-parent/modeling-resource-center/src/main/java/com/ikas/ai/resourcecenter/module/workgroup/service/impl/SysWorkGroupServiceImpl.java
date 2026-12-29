package com.ikas.ai.resourcecenter.module.workgroup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 工作组表 服务实现类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-11
 */
@Service
public class SysWorkGroupServiceImpl extends ServiceImpl<SysWorkGroupDao, WorkGroup> implements ISysWorkGroupService {

    @Override
    public List<Long> getValidWorkGroupIds(List<Long> workGroupIds) {
        if (CollectionUtils.isEmpty(workGroupIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<WorkGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WorkGroup::getId, workGroupIds);
        queryWrapper.eq(WorkGroup::getStatus, 1);
        return this.list(queryWrapper).stream().map(WorkGroup::getId).collect(Collectors.toList());
    }

}
