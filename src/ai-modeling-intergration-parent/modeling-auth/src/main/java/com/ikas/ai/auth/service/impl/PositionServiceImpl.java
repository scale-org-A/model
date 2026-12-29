package com.ikas.ai.auth.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysPositionDao;
import com.ikas.ai.common.model.SysPosition;
import com.ikas.ai.common.model.SysPositionLevel;
import com.ikas.ai.auth.model.vo.SysPositionLevelVO;
import com.ikas.ai.auth.service.PositionService;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.tangzc.mpe.bind.Binder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 职务表
 * @Author: dbh
 */
@Service
public class PositionServiceImpl extends ServiceImpl<SysPositionDao, SysPosition> implements PositionService {

    @Resource
    private SysPositionDao sysPositionDAO;

    @Override
    public SysPosition getByCode(String code) {
        LambdaQueryWrapper<SysPosition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysPosition::getCode, code);
        return super.getOne(queryWrapper);
    }

    @Override
    public List<SysPosition> pageQuery(SysPosition sysPosition) {
        LambdaQueryWrapper<SysPosition> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtil.isNotBlank(sysPosition.getCode()),SysPosition::getCode, sysPosition.getCode());
        queryWrapper.like(StringUtil.isNotBlank(sysPosition.getName()),SysPosition::getName, sysPosition.getName());
        queryWrapper.eq(ObjectUtil.isNotNull(sysPosition.getStatus()),SysPosition::getStatus,sysPosition.getStatus());
        List<SysPosition> list = sysPositionDAO.selectList(queryWrapper);
        Binder.bind(list);
        return list;
    }

    /**
     * 查询指定部门下的所有职务列表数据
     * @return
     */
    @Override
    public List<SysPosition> queryPostList(Long departId) {
        List<SysPosition> list = sysPositionDAO.queryPostListByDeptId(departId, LoginHelper.getTenantId());
        return list;
    }

    @Override
    public List<SysPositionLevelVO> queryPostLevelTreeList() {
        List<SysPositionLevelVO> list = new ArrayList<>();
        List<SysPositionLevel> result = sysPositionDAO.queryPostLevelList();
        //按type进行分组
        Map<String, List<SysPositionLevel>> values = result.stream().collect(Collectors.groupingBy(item -> item.getTypeCN() + "(" +item.getType() + ")"));
        values.keySet().forEach(key ->{
            SysPositionLevelVO positionLevelVO = new SysPositionLevelVO();
            positionLevelVO.setId(key);
            positionLevelVO.setName(key);
            positionLevelVO.setDisabled(true);
            List<SysPositionLevelVO> child = new ArrayList<>();
            List<SysPositionLevel> levels = values.get(key);
            levels.forEach(item->{
                SysPositionLevelVO obj = new SysPositionLevelVO();
                obj.setId(item.getId());
                obj.setName(item.getName()+"("+item.getLevel()+")");
                child.add(obj);
            });
            positionLevelVO.setChildren(child);
            list.add(positionLevelVO);
        });
        return list;
    }


}
