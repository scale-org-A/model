package com.ikas.ai.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysTenantInitProcessDao;
import com.ikas.ai.auth.model.SysTenantInitProcess;
import com.ikas.ai.auth.service.SysTenantInitProcessService;
import org.springframework.stereotype.Service;

/**
 * 租户初始化过程记录表(SysTenantInitProcess)表服务实现类
 *
 * @author makejava
 * @since 2023-06-26 17:49:18
 */
@Service("sysTenantInitProcessService")
public class SysTenantInitProcessServiceImpl extends ServiceImpl<SysTenantInitProcessDao, SysTenantInitProcess> implements SysTenantInitProcessService {

}

