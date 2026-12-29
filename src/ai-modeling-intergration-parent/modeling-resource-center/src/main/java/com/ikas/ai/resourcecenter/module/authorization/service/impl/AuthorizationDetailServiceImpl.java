package com.ikas.ai.resourcecenter.module.authorization.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDetailDao;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDetail;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationDetailService;
import org.springframework.stereotype.Service;

/**
 * 授权明细表(AuthorizationDetail)表服务实现类
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Service("authorizationDetailService")
public class AuthorizationDetailServiceImpl extends ServiceImpl<AuthorizationDetailDao, AuthorizationDetail> implements AuthorizationDetailService {

}

