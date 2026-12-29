package com.ikas.ai.resourcecenter.module.components.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.components.enums.CompTypeEnum;
import com.ikas.ai.resourcecenter.module.components.model.dto.*;
import com.ikas.ai.resourcecenter.module.components.model.po.CustomComponent;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionTreeVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionVo;
import com.ikas.ai.resourcecenter.module.components.service.ICustomComponentService;
import com.ikas.ai.resourcecenter.module.components.service.ISourceComponentService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 算法节点类型 前端控制器
 * </p>
 * @menu 资源中心-组件库管理
 * @author wuyf
 * @since 2023-07-07
 */
@RestController
@RequestMapping("/components")
@Api(tags = "组件库管理")
public class SourceComponentController {

    @Resource
    ISourceComponentService sourceComponentService;

    @Resource
    ICustomComponentService customComponentService;

    @Resource
    ISysWorkGroupUserService workGroupUserService;

    @GetMapping("/listTree")
    @ApiOperation(value = "组件库列表树查询")
    @SaCheckPermission(value = "component:manage:list")
    public JsonResult listTreeComponents(CompsUnionDto compsDto) {
        List<CompsUnionTreeVo> compTreeVos = new ArrayList<>();
        List<CompsUnionTreeVo> compFixTreeVos = new ArrayList<>();
        CompsUnionTreeVo cutVo0 = getFixRootComp("组件库管理", 0L, null);
        CompsUnionTreeVo cutVo1 = getFixRootComp("内置组件", -1L, 0L);
        CompsUnionTreeVo cutVo2 = getFixRootComp("自定义组件", -2L, 0L);
        cutVo1.setCompType(0);
        cutVo2.setCompType(1);

        SysUser user = LoginHelper.getLoginUser();
        //过滤内置组件
        List<CompsUnionTreeVo> inComps = sourceComponentService.listBuildInComponent(user.getRoleIds(), null, null);
        Map<Long, List<CompsUnionTreeVo>> inCompsMap = inComps.stream().collect(Collectors.groupingBy(CompsUnionTreeVo::getParentId));

        List<CompsUnionTreeVo> classies = sourceComponentService.listBuildInComponentClassify();
        classies.stream().forEach(classify -> {
            if (classify.getHasChildren()) {
                List<CompsUnionTreeVo> subClassies = classify.getChildren();
                subClassies.stream().forEach(subClass -> {
                    List<CompsUnionTreeVo> children = inCompsMap.get(subClass.getId());
                    if (!CollectionUtil.isEmpty(children)) {
                        subClass.setChildren(children);
                        subClass.setHasChildren(true);
                    }
                });
            } else {
                List<CompsUnionTreeVo> children = inCompsMap.get(classify.getId());
                if (!CollectionUtil.isEmpty(children)) {
                    classify.setChildren(children);
                    classify.setHasChildren(true);
                }
            }
        });
        cutVo1.setChildren(classies);
        cutVo1.setHasChildren(!CollectionUtil.isEmpty(classies));

        //过滤自定义组件
        List<CompsUnionVo> compsUnionVos = sourceComponentService.listQuery(compsDto);
        List<CompsUnionTreeVo> customComps = compsUnionVos.stream().map(SourceComponentController::coverToTreeVo).collect(Collectors.toList());
        cutVo2.setChildren(customComps);
        cutVo2.setHasChildren(!CollectionUtil.isEmpty(customComps));

        compFixTreeVos.add(cutVo1);
        compFixTreeVos.add(cutVo2);
        cutVo0.setHasChildren(true);
        cutVo0.setChildren(compFixTreeVos);
        compTreeVos.add(cutVo0);
        return JsonResult.ok(compTreeVos);
    }

    /**
     * 转换树形结构
     * @param compUnionVo 组件vo
     * @return CompsUnionTreeVo
     */
    private static CompsUnionTreeVo coverToTreeVo(CompsUnionVo compUnionVo) {
        CompsUnionTreeVo cutVo = BeanUtil.copyProperties(compUnionVo, CompsUnionTreeVo.class);
        if (cutVo.getCompType() == 0) {
            cutVo.setParentId(-1L);
        } else {
            cutVo.setParentId(-2L);
        }
        cutVo.setHasChildren(false);
        return cutVo;
    }

    /**
     * 获取固定root的组件
     * @param compName 组件名称
     * @return CompsUnionTreeVo
     */
    private CompsUnionTreeVo getFixRootComp(String compName, Long rootId, Long parentId) {
        CompsUnionTreeVo ctVo = new CompsUnionTreeVo();
        ctVo.setParentId(parentId);
        ctVo.setCompName(compName);
        ctVo.setId(rootId);
        ctVo.setHasChildren(false);
        return ctVo;
    }

    @GetMapping("/page")
    @ApiOperation(value = "组件库分页查询")
    @SaCheckPermission(value = "component:manage:list")
    public JsonResult pageComponents(CompsUnionDto compsDto, PageQuery query) {
        return JsonResult.ok(sourceComponentService.listByUser(compsDto, query));
    }

    @GetMapping("/detail")
    @ApiOperation(value = "组件库明细查询")
    public JsonResult detailComponent(@Validated CompsDetailDto detailDto) {
        CompVo compVo;
        //内置
        if (detailDto.getCompType().equals(CompTypeEnum.IN_COMP.getVal())) {
            compVo = sourceComponentService.detailComponent(detailDto.getId());
        }else {
            compVo = customComponentService.detailComponent(detailDto.getId());
        }
        return JsonResult.ok(compVo);
    }

    @PostMapping("/updateCompFuncDesc")
    @ApiOperation(value = "修改组件功能说明")
    @SaCheckPermission(value = "component:manage:update")
    public JsonResult updateCompFuncDesc(@RequestBody @Validated CompFuncDescDto descDto) {
        //内置
        if (descDto.getCompType().equals(CompTypeEnum.IN_COMP.getVal())) {
            sourceComponentService.updateCompFuncDesc(descDto);
        }else {
            customComponentService.updateCompFuncDesc(descDto);
        }
        return JsonResult.ok("修改成功");
    }

    @PostMapping("/review")
    @ApiOperation(value = "审核组件（自定义）")
    @SaCheckPermission(value = "component:manage:audit")
    public JsonResult reviewComponent(@RequestBody @Validated CompsReviewDto reviewDto) {
        customComponentService.reviewComponent(reviewDto);
        return JsonResult.ok();
    }

    @PostMapping("/import")
    @ApiOperation(value = "导入组件（自定义）")
    @SaCheckPermission(value = "component:manage:import")
    public JsonResult importComponent(@RequestParam MultipartFile file, @Validated CompsImportDto importDto) {
        CustomComponent customComp = customComponentService.importComponent(file, importDto);
        return JsonResult.ok(customComp);
    }

    @GetMapping("/export")
    @ApiOperation(value = "导出组件（自定义）")
    @SaCheckPermission(value = "component:manage:export")
    public void exportComponent(@RequestParam Long id, HttpServletResponse response) {
        customComponentService.exportComponent(id, response);
    }

    @DeleteMapping("/del")
    @ApiOperation(value = "删除自定义组件")
    @SaCheckPermission(value = "component:manage:delete")
    public JsonResult delComponent(@RequestParam Long id) {
        customComponentService.delComponent(id);
        return JsonResult.ok();
    }

}
