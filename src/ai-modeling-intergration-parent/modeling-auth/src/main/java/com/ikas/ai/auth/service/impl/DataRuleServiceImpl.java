package com.ikas.ai.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.DataRuleDao;
import com.ikas.ai.auth.model.dto.DataRuleQueryDTO;
import com.ikas.ai.auth.service.DataRuleService;
import com.ikas.ai.common.model.base.DataRule;
import com.ikas.ai.common.utils.StringUtil;
import com.tangzc.mpe.bind.Binder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class DataRuleServiceImpl extends ServiceImpl<DataRuleDao, DataRule> implements DataRuleService {

    @Resource
    private DataRuleDao dataRuleDAO;

    /**
     * 分页查询
     * @param dataRule
     * @return
     */
    @Override
    public List<DataRule> pageQuery(DataRuleQueryDTO dataRule) {
        LambdaQueryWrapper<DataRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtil.isNotBlank(dataRule.getMenuId()),DataRule::getMenuId,dataRule.getMenuId());
        queryWrapper.eq(dataRule.getStatus()!=null,DataRule::getStatus,dataRule.getStatus());
        queryWrapper.like(StringUtil.isNotBlank(dataRule.getRuleName()),DataRule::getRuleName,dataRule.getRuleName());
        List<DataRule> list = dataRuleDAO.selectList(queryWrapper);
        Binder.bind(list);
        return list;
    }

}
