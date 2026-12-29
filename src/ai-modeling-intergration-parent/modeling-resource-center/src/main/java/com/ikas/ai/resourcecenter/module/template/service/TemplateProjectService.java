package com.ikas.ai.resourcecenter.module.template.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateDao;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateProjectDao;
import com.ikas.ai.resourcecenter.module.template.model.TemplateProject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/8/4
 * @Description:
 */
@Service
public class TemplateProjectService extends ServiceImpl<TemplateProjectDao, TemplateProject> {
    @Autowired
    private TemplateDao templateDao;

    public List<TemplateProject> listByModelProjectId(Long modelProjectId){


        if(modelProjectId == -1){
            return getBaseMapper().listByUserSimple(LoginHelper.getLoginUser().getUserName(),
                    LoginHelper.getLoginUser().getTenantId(),
                    LoginHelper.getUserId());
        }
        else return getBaseMapper().listByModelProjectId(
                LoginHelper.getLoginUser().getUserName(),
                LoginHelper.getLoginUser().getTenantId(),
                LoginHelper.getUserId(),
                modelProjectId);
    }

}
