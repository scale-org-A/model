package com.ikas.ai.resourcecenter.module.mete.controller;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.MeteAnalysisScheme;
import com.ikas.ai.resourcecenter.module.mete.model.dto.FolderDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisSchemeDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisSchemeVO;
import com.ikas.ai.resourcecenter.module.mete.service.MeteAnalysisSchemeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.Serializable;

/**
 * 测点对比分析方案表(MeteAnalysisScheme)表控制层
 *
 * @author makejava
 * @since 2024-06-12 14:14:56
 */
@RestController
@RequestMapping("/mete/analysis/scheme")
public class MeteAnalysisSchemeController extends BaseController {
    /**
     * 服务对象
     */
    @Resource
    private MeteAnalysisSchemeService meteAnalysisSchemeService;

    /**
     * 查询所有数据
     *
     * @param meteAnalysisScheme 查询实体
     * @return 所有数据
     */
    @GetMapping("/selectAll")
    public JsonResult selectAll(MeteAnalysisScheme meteAnalysisScheme) {
        Assert.notNull(meteAnalysisScheme.getPlantStationId(), "厂站ID必需");
        meteAnalysisScheme.setTenantId(getTenantId());
        return JsonResult.ok(meteAnalysisSchemeService.selectAll(meteAnalysisScheme));
    }

    /**
     * 通过主键查询单条数据
     *
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("/info/{id}")
    public JsonResult selectOne(@PathVariable("id") Serializable id) {
        MeteAnalysisSchemeVO analysisScheme = this.meteAnalysisSchemeService.selectInfoById(id);
        return JsonResult.ok(analysisScheme);
    }

    /**
     * 新增方案
     *
     * @param meteAnalysisSchemeDTO 实体对象
     * @return 新增结果
     */
    @PostMapping("/insert")
    public JsonResult insert(@RequestBody @Valid MeteAnalysisSchemeDTO meteAnalysisSchemeDTO) {
        if (meteAnalysisSchemeDTO.getAnalysisType() == 0 && CollUtil.isEmpty(meteAnalysisSchemeDTO.getColumnX())) {
            throw new BusinessException("X轴通用点名必需");
        }
        return JsonResult.ok(meteAnalysisSchemeService.insertInfo(meteAnalysisSchemeDTO));
    }

    /**
     * 复制文件夹
     *
     * @param id
     * @return
     */
    @PostMapping("/copy/{id}")
    public JsonResult copy(@PathVariable Long id) {
        this.meteAnalysisSchemeService.copyScheme(id, getUserName());
        return JsonResult.ok();
    }


    /**
     * 移动节点到新位置
     *
     * @param id
     * @param targetParentId
     * @param newIndex
     * @return
     */
    @GetMapping("/move")
    public JsonResult move(@RequestParam Long id,
                           @RequestParam Long targetParentId, @RequestParam Integer newIndex) {
        this.meteAnalysisSchemeService.moveNode(id, targetParentId, newIndex);
        return JsonResult.ok();
    }

    /**
     * 新增文件夹
     *
     * @param folderDTO
     * @return
     */
    @PostMapping("/folder")
    public JsonResult addFolder(@RequestBody FolderDTO folderDTO) {
        return JsonResult.ok(meteAnalysisSchemeService.addFolder(folderDTO));
    }

    /**
     * 修改文件夹或方案
     *
     * @param meteAnalysisSchemeDTO 实体对象
     * @return 修改结果
     */
    @PutMapping("/update")
    public JsonResult update(@RequestBody @Valid MeteAnalysisSchemeDTO meteAnalysisSchemeDTO) {
        Assert.notNull(meteAnalysisSchemeDTO.getId(), "ID必需");
        if (meteAnalysisSchemeDTO.getAnalysisType() == 0 && CollUtil.isEmpty(meteAnalysisSchemeDTO.getColumnX())) {
            throw new BusinessException("X轴通用点名必需");
        }
        this.meteAnalysisSchemeService.updateInfo(meteAnalysisSchemeDTO);
        return JsonResult.ok();
    }

    /**
     * 删除文件夹或方案
     *
     * @param id 主键结合
     * @return 删除结果
     */
    @DeleteMapping
    public JsonResult deleteById(@RequestParam Long id) {
        this.meteAnalysisSchemeService.deleteById(id);
        return JsonResult.ok();
    }

    /**
     * 锁定方案
     *
     * @param id
     * @return
     */
    @PostMapping("/lock/{id}")
    public JsonResult lockScheme(@PathVariable Long id) {
        meteAnalysisSchemeService.lockScheme(id, getUserName());
        return JsonResult.ok();
    }

    /**
     * 解锁方案
     *
     * @param id
     * @return
     */
    @PostMapping("/unlock/{id}")
    public JsonResult unlockScheme(@PathVariable Long id) {
        meteAnalysisSchemeService.unlockScheme(id, getUserName());
        return JsonResult.ok();
    }
}

