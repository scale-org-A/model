package com.ikas.ai.resourcecenter.module.workgroup.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.WorkGroup;

import java.util.List;

/**
 * <p>
 * 工作组表 服务类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-11
 */
public interface ISysWorkGroupService extends IService<WorkGroup> {
    List<Long> getValidWorkGroupIds(List<Long> workGroupIds);
}
