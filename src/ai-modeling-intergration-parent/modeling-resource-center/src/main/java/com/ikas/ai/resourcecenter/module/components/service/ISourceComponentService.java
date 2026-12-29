package com.ikas.ai.resourcecenter.module.components.service;

import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompFuncDescDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsUnionDto;
import com.ikas.ai.resourcecenter.module.components.model.po.SourceComponent;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionTreeVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionVo;

import java.util.List;

/**
 * <p>
 * 算法节点类型 服务类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
public interface ISourceComponentService extends IService<SourceComponent> {

    /**
     * 根据用户查询组件
     * @param compsDto 入参对象
     * @return list of compsUnionVo
     */
    PageInfo<Object> listByUser(CompsUnionDto compsDto, PageQuery query);

    public List<CompsUnionVo> listQuery(CompsUnionDto compsDto);

    /**
     * 根据用户查询自定义组件
     * @param compsDto 入参对象
     * @return list of compsUnionVo
     */
    List<CompsUnionVo> listShareByUser(CompsUnionDto compsDto, List<Long> userWorkGroupIds);

    /**
     * 获取内置的组件
     * @param roleIds
     * @return
     */
    List<CompsUnionTreeVo> listBuildInComponent(List<String> roleIds, String name, Long classifyId);

    /**
     * 内置组件分类
     *
     * @return
     */
    List<CompsUnionTreeVo> listBuildInComponentClassify();

    /**
     * 明细查询
     * @param id 主键
     * @return CompVo
     */
    CompVo detailComponent(Long id);

    /**
     * 修改组件功能描述
     * @param descDto 入参对象
     */
    void updateCompFuncDesc(CompFuncDescDto descDto);

}
