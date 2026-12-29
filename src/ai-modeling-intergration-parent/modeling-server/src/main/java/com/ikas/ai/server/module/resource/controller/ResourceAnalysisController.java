package com.ikas.ai.server.module.resource.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.resource.model.ResourceUseQuery;
import com.ikas.ai.server.module.resource.model.dto.ModelResourceDTO;
import com.ikas.ai.server.module.resource.model.vo.CpuAndMemoryRespVO;
import com.ikas.ai.server.module.resource.model.vo.DiskRespVO;
import com.ikas.ai.server.module.resource.model.vo.QPSRespVO;
import com.ikas.ai.server.module.resource.model.vo.ResourceUseRespVO;
import com.ikas.ai.server.module.resource.service.ResourceAnalysisService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * 资源监测-资源统计分析模块
 * @author dbh
 */
@RestController
@RequestMapping("/resource/analysis")
@SaCheckPermission(value = "resource:statistics:list")
public class ResourceAnalysisController extends BaseController {

    @Resource
    private ResourceAnalysisService resourceAnalysisService;

    /**
     * cpu及内存使用情况统计
     * @return
     */
    @GetMapping("/cpuAndMemory")
    public String analysis(Long projectId, String name){
        CpuAndMemoryRespVO result = resourceAnalysisService.cpuAndMemoryAnalysis(projectId, name);
        return JsonResult.success(result);
    }

    /**
     * 磁盘使用情况统计分析
     * @return
     */
    @GetMapping("/disk")
    public String diskAnalysis(Long projectId, String name){
        DiskRespVO result = resourceAnalysisService.diskAnalysis(projectId, name);
        return JsonResult.success(result);
    }

    /**
     * qps统计分析
     * @return
     */
    @GetMapping("/qps")
    public String qpsAnalysis(Long projectId, String name){
        QPSRespVO result = resourceAnalysisService.qpsAnalysis(projectId, name);
        return JsonResult.success(result);
    }


    /**
     * 资源使用情况分页查询
     * @param resourceUseQuery
     * @return
     */
    @Pageable(sortType = "" , sortBy = "")
    @GetMapping("/use/page")
    public JsonResult userPageQuery(ResourceUseQuery resourceUseQuery){
        List<ResourceUseRespVO> list = resourceAnalysisService.usePageQuery(resourceUseQuery);
        return JsonResult.ok(list);
    }

    /**
     * 查询实时数据
     * @return
     */
    @PostMapping("/realTime/cpuAndMemory")
    public JsonResult realTimeCpuAndMemory(@RequestBody List<ModelResourceDTO> modelResourceDTO){
        List<ModelAppResourceVo> list = resourceAnalysisService.realTimeCpuAndMemory(modelResourceDTO);
        return JsonResult.ok(list);
    }

}
