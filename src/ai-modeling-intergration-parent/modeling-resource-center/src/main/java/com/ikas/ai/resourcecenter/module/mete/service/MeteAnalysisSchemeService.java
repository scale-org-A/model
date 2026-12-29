package com.ikas.ai.resourcecenter.module.mete.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.mete.model.MeteAnalysisScheme;
import com.ikas.ai.resourcecenter.module.mete.model.dto.FolderDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisSchemeDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.TreeNodeDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisSchemeVO;

import java.io.Serializable;
import java.util.List;

/**
 * 测点对比分析方案表(MeteAnalysisScheme)表服务接口
 *
 * @author makejava
 * @since 2024-06-12 14:14:56
 */
public interface MeteAnalysisSchemeService extends IService<MeteAnalysisScheme> {

    List<TreeNodeDTO> selectAll(MeteAnalysisScheme meteAnalysisScheme);

    MeteAnalysisSchemeVO selectInfoById(Serializable id);

    Long insertInfo(MeteAnalysisSchemeDTO meteAnalysisSchemeDTO);

    void updateInfo(MeteAnalysisSchemeDTO meteAnalysisSchemeDTO);

    Long addFolder(FolderDTO folderDTO);

    void deleteById(Long id);

    void lockScheme(Long id, String username);

    void unlockScheme(Long id, String username);

    void copyScheme(Long id, String username);

    void moveNode(Long id, Long targetParentId, Integer newIndex);
}

