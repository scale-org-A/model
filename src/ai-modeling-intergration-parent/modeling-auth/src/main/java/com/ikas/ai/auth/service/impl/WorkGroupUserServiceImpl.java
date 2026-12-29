package com.ikas.ai.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.WorkGroupUserDao;
import com.ikas.ai.common.model.WorkGroupUser;
import com.ikas.ai.auth.service.WorkGroupUserService;
import org.springframework.stereotype.Service;

/**
 * 工作组成员表(WorkGroupUser)表服务实现类
 *
 * @author makejava
 * @since 2023-07-04 17:09:52
 */
@Service
public class WorkGroupUserServiceImpl extends ServiceImpl<WorkGroupUserDao, WorkGroupUser> implements WorkGroupUserService {

}

