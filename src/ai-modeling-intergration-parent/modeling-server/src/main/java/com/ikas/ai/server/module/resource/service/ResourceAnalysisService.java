package com.ikas.ai.server.module.resource.service;

import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.resource.model.ResourceUseQuery;
import com.ikas.ai.server.module.resource.model.dto.ModelResourceDTO;
import com.ikas.ai.server.module.resource.model.vo.CpuAndMemoryRespVO;
import com.ikas.ai.server.module.resource.model.vo.DiskRespVO;
import com.ikas.ai.server.module.resource.model.vo.QPSRespVO;
import com.ikas.ai.server.module.resource.model.vo.ResourceUseRespVO;

import java.util.List;

public interface ResourceAnalysisService {

    CpuAndMemoryRespVO cpuAndMemoryAnalysis(Long projectId, String name);

    DiskRespVO diskAnalysis(Long projectId, String name);

    QPSRespVO qpsAnalysis(Long projectId, String name);

    List<ResourceUseRespVO> usePageQuery(ResourceUseQuery resourceUseQuery);

    List<ModelAppResourceVo> realTimeCpuAndMemory(List<ModelResourceDTO> modelResourceDTO);

}
