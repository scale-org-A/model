package com.ikas.ai.resourcecenter.module.workgroup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.WorkGroupUser;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupUserDao;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 工作组成员表 服务实现类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-11
 */
@Service
public class SysWorkGroupUserServiceImpl extends ServiceImpl<SysWorkGroupUserDao, WorkGroupUser> implements ISysWorkGroupUserService {

    @Resource
    ISysWorkGroupService sysWorkGroupService;

    /**
     * 获取用户所属工作组id集合-去重
     * @param userId 用户id
     * @return List<Long>
     */
    @Override
    public List<Long> getUserWorkGroupIds(Long userId) {
        Assert.notNull(userId, "userId cannot be null in getUserWorkGroupIds");
        QueryWrapper<WorkGroupUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkGroupUser::getUserId, userId);
        List<WorkGroupUser> list = this.list(queryWrapper);
        List<Long> workGroupIds = list.stream().map(
                WorkGroupUser::getWorkGroupId
        ).distinct().collect(Collectors.toList());
        return sysWorkGroupService.getValidWorkGroupIds(workGroupIds);
    }
}
