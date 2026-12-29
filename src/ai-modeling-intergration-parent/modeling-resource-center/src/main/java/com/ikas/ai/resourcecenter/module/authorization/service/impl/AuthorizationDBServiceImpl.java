package com.ikas.ai.resourcecenter.module.authorization.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDBDao;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDB;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationDBService;
import org.springframework.stereotype.Service;

/**
 * (AuthorizationTables)表服务实现类
 *
 * @author makejava
 * @since 2023-07-07 15:43:52
 */
@Service("authorizationTablesService")
public class AuthorizationDBServiceImpl extends ServiceImpl<AuthorizationDBDao, AuthorizationDB> implements AuthorizationDBService {

}

