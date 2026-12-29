package com.ikas.ai.resourcecenter.module.mete.service;

import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisExecuteDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisParentVO;


public interface MeteAnalysisService {
    MeteAnalysisParentVO execute(MeteAnalysisExecuteDTO meteAnalysisExecuteDTO);
}
