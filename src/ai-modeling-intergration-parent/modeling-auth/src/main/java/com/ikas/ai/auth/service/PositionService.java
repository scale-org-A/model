package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.SysPosition;
import com.ikas.ai.auth.model.vo.SysPositionLevelVO;

import java.util.List;

/**
 * @Description: 职务表
 * @Author: dbh
 */
public interface PositionService extends IService<SysPosition> {

    /**
     * 通过code查询
     * @param code 职务编码
     * @return SysPosition
     */
    SysPosition getByCode(String code);

    /**
     * 分页列表查询
     * @param sysPosition
     * @return
     */
    List<SysPosition> pageQuery(SysPosition sysPosition);

    /**
     * 查询职务树形结构数据
     * @return
     */
    List<SysPosition> queryPostList(Long departId);

    List<SysPositionLevelVO> queryPostLevelTreeList();
}
