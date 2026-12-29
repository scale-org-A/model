package com.ikas.ai.resourcecenter.module.workgroup.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.WorkGroupUser;

import java.util.List;

/**
 * <p>
 * 工作组成员表 服务类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-11
 */
public interface ISysWorkGroupUserService extends IService<WorkGroupUser> {
    /**
     * 通过userId 获取用户所属工作组id集合
     * @param userId 用户id
     * @return List
     */
    List<Long> getUserWorkGroupIds(Long userId);

}
