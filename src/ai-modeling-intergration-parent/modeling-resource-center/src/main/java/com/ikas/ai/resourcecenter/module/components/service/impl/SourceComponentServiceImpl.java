package com.ikas.ai.resourcecenter.module.components.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.stream.CollectorUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.resourcecenter.module.components.dao.ComponentNodeClassifyMapper;
import com.ikas.ai.resourcecenter.module.components.dao.SourceComponentMapper;
import com.ikas.ai.resourcecenter.module.components.enums.CompTypeEnum;
import com.ikas.ai.resourcecenter.module.components.enums.ReviewStatusEnum;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompFuncDescDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsUnionDto;
import com.ikas.ai.resourcecenter.module.components.model.po.ComponentNodeClassify;
import com.ikas.ai.resourcecenter.module.components.model.po.SourceComponent;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionTreeVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionVo;
import com.ikas.ai.resourcecenter.module.components.service.ISourceComponentService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import com.ikas.ai.resourcecenter.utils.PageExUtil;
import com.ikas.base.exception.BusinessException;
import com.ikas.utils.object.ObjectUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 算法节点类型 服务实现类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Service
public class SourceComponentServiceImpl extends ServiceImpl<SourceComponentMapper, SourceComponent> implements ISourceComponentService {

    @Resource
    SourceComponentMapper componentMapper;

    @Resource
    ComponentNodeClassifyMapper componentNodeClassfyMapper;
    @Override
    public PageInfo<Object> listByUser(CompsUnionDto compsDto, PageQuery query) {
        List<CompsUnionVo> compsUnionVos = listQuery(compsDto);
        List<CompsUnionTreeVo> buildInComponentList = new ArrayList<>();
        Long classifyId = compsDto.getClassifyId();
        if (ObjectUtil.isNull(classifyId) || classifyId <= 0) {
            buildInComponentList = listBuildInComponent(null, compsDto.getCompName(), null);
        } else {
            QueryWrapper<ComponentNodeClassify> componentNodeClassifyQueryWrapper = new QueryWrapper<>();
            ComponentNodeClassify componentNodeClassify = new ComponentNodeClassify();
            componentNodeClassify.setParentId(classifyId);
            componentNodeClassifyQueryWrapper.setEntity(componentNodeClassify);
            List<ComponentNodeClassify> classifyList = componentNodeClassfyMapper.selectList(componentNodeClassifyQueryWrapper);
            // 如果在分类表中，根据当前classifyId能查到对应的parentId，说明该classifyId就不是叶子结点，反之则是叶子结点
            if (classifyList.size() > 0) {
                for (int i = 0; i < classifyList.size(); i++) {
                    buildInComponentList.addAll(listBuildInComponent(null, compsDto.getCompName(), classifyList.get(i).getId()));
                }
            } else {
                buildInComponentList = listBuildInComponent(null, compsDto.getCompName(), classifyId);
            }
        }
        if(compsDto.getCompStatus() != null && CollUtil.isNotEmpty(buildInComponentList)) {
            buildInComponentList = buildInComponentList.stream().filter(item -> 1 == compsDto.getCompStatus()).collect(Collectors.toList());
        }
        List<Object> list = new ArrayList<>();
        Integer compType = compsDto.getCompType();
        if (compType == null) {
            list.addAll(compsUnionVos);
            list.addAll(buildInComponentList);
        } else if (compType == 0) {
            list.addAll(buildInComponentList);
        } else if (compType == 1) {
            list.addAll(compsUnionVos);
        }
        // 手动分页
        if (ObjectUtil.isNull(query)) {
            throw new BusinessException("参数不合法");
        }
        int total = list.size();
        Integer pageNum = query.getPage();
        Integer pageSize = query.getSize();
        if (total > pageSize) {
            int toIndex = pageSize * pageNum;
            if (toIndex > total) {
                toIndex = total;
            }
            list = list.subList(pageSize * (pageNum - 1), toIndex);
        }

        Page<Object> page = new Page<>(query.getPage(), query.getSize());
        page.addAll(list);
        page.setPages((total + pageSize - 1) / pageSize);
        page.setTotal(total);
        return new PageInfo<>(page);
    }

    @Override
    public List<CompsUnionVo> listQuery(CompsUnionDto compsDto) {
        SysUser user = LoginHelper.getLoginUser();
        List<CompsUnionVo> compsUnionVos = componentMapper.listQuery(user, compsDto);
        return handleData(compsUnionVos, user.getUserName());
    }

    @Override
    public List<CompsUnionVo> listShareByUser(CompsUnionDto compsDto, List<Long> userWorkGroupIds) {
        SysUser user = LoginHelper.getLoginUser();
        List<CompsUnionVo> compsUnionVos = componentMapper.listByUser(user, compsDto, userWorkGroupIds);
        return handleData(compsUnionVos, user.getUserName());
    }

    private List<CompsUnionVo> handleData(List<CompsUnionVo> compsUnionVos, String userName){
        //设置isAuthorize的值
        List<CompsUnionVo> list = compsUnionVos.stream().map(comp -> {
            String createBy = comp.getCreateBy();
            if (StringUtils.isNotBlank(createBy) && !createBy.equals(userName)) {
                comp.setIsAuthorize(1);
            }
            //html格式转义修改
            if (StringUtils.isNotBlank(comp.getCompFuncDesc())) {
                comp.setCompFuncDesc(HtmlUtils.htmlUnescape(comp.getCompFuncDesc()));
            }
            return comp;
        }).collect(Collectors.toList());
        return list;
    }

    /**
     * 获取内置的
     *
     * @param roleIds
     * @return
     */
    @Override
    public List<CompsUnionTreeVo> listBuildInComponent(List<String> roleIds, String name, Long classifyId) {
        List<CompsUnionTreeVo> compsUnionVoList = componentMapper.selectBuildInComponent(roleIds, name, classifyId);
        compsUnionVoList.forEach(vo -> {
            if (StringUtils.isNotBlank(vo.getCompFuncDesc())) {
                vo.setCompFuncDesc(HtmlUtils.htmlUnescape(vo.getCompFuncDesc()));
            }
        });
        return compsUnionVoList;
    }

    @Override
    public List<CompsUnionTreeVo> listBuildInComponentClassify() {
        List<ComponentNodeClassify> classifies = componentNodeClassfyMapper.selectList(new LambdaQueryWrapper<>());
        List<ComponentNodeClassify> firstLayerList = classifies.stream().filter(t -> t.getLevel() == 1).collect(Collectors.toList());

        return firstLayerList.stream().map(classify -> {
            CompsUnionTreeVo ctVo = new CompsUnionTreeVo();
            ctVo.setParentId(0l);
            ctVo.setCompType(0);
            ctVo.setCompName(classify.getName());
            ctVo.setId(classify.getId());
            ctVo.setHasChildren(false);

            List<ComponentNodeClassify> subs = classifies.stream().filter(t -> t.getParentId().equals(classify.getId())).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(subs)) {
                List<CompsUnionTreeVo> subVos = subs.stream().map(sub -> {
                    CompsUnionTreeVo ctVo1 = new CompsUnionTreeVo();
                    ctVo1.setParentId(sub.getParentId());
                    ctVo1.setCompType(0);
                    ctVo1.setCompName(sub.getName());
                    ctVo1.setId(sub.getId());
                    ctVo1.setHasChildren(false);
                    return ctVo1;
                }).collect(Collectors.toList());
                ctVo.setChildren(subVos);
                ctVo.setHasChildren(true);
            }
            return ctVo;
        }).collect(Collectors.toList());
    }

    /**
     * 组件明细查询
     * @param id 主键
     * @return CompVo
     */
    @Override
    public CompVo detailComponent(Long id) {
        CompVo compVo = new CompVo();
        SourceComponent comp = this.getById(id);
        if (comp == null) {
            throw new BusinessException("未找到id对应组件");
        }
        BeanUtil.copyProperties(comp, compVo);
        //内置默认 审核通过状态
        compVo.setCompStatus(ReviewStatusEnum.PASS_REVIEW.getVal());
        //默认内置类型
        compVo.setCompType(CompTypeEnum.IN_COMP.getVal());
        if (StringUtils.isNotBlank(comp.getCompFuncDesc())) {
            compVo.setCompFuncDesc(HtmlUtils.htmlUnescape(comp.getCompFuncDesc()));
        }
        compVo.setAuthScope("公共");
        return compVo;
    }

    /**
     * 修改组件功能描述
     * @param descDto 入参对象
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCompFuncDesc(CompFuncDescDto descDto) {
        SourceComponent comp = this.getById(descDto.getId());
        if (comp == null) {
            throw new BusinessException("未找到id对应组件");
        }
        String compFuncDesc = descDto.getCompFuncDesc();
        if (StringUtils.isNotBlank(compFuncDesc)) {
            compFuncDesc = HtmlUtils.htmlEscape(compFuncDesc);
        }
        LambdaUpdateChainWrapper<SourceComponent> updateChainWrapper = lambdaUpdate().set(SourceComponent::getCompFuncDesc, compFuncDesc).eq(SourceComponent::getId, descDto.getId());
        if(StringUtils.isNotBlank(descDto.getCompName())) {
            updateChainWrapper.set(SourceComponent::getCompName, descDto.getCompName());
        }
        updateChainWrapper.update();
    }
}
