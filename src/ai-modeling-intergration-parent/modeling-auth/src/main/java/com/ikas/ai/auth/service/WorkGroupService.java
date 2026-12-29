package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.dto.UserGroupDTO;
import com.ikas.ai.auth.model.dto.WorkGroupAddDTO;
import com.ikas.ai.auth.model.dto.WorkGroupUpdateDTO;
import com.ikas.ai.auth.model.vo.WorkGroupDetailVO;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.model.WorkGroupUser;

import java.io.Serializable;
import java.util.List;

/**
 * 工作组表(WorkGroup)表服务接口
 *
 * @author makejava
 * @since 2023-07-04 17:15:45
 */
public interface WorkGroupService extends IService<WorkGroup> {

    List<WorkGroup> pageQuery(WorkGroup workGroup);

    void isActive(WorkGroup workGroup);

    void saveWorkGroup(WorkGroupAddDTO workGroupAddDTO);

    void updateWorkGroupById(WorkGroupUpdateDTO workGroupUpdateDTO);

    WorkGroupDetailVO getWorkGroupById(Serializable id);

    List<WorkGroup> selectAll(Long tenantId);

    void removeGroupByIds(List<Long> idList);

    void setGroupUser(UserGroupDTO userGroupDTO);

    List<WorkGroupUser> getUserListByGroupId(Long id);
}

