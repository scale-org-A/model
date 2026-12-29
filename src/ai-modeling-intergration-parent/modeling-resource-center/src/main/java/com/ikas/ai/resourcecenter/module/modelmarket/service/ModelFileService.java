package com.ikas.ai.resourcecenter.module.modelmarket.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.ModelFileDao;
import com.ikas.ai.resourcecenter.module.modelmarket.model.Model;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelFile;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelMarket;
import com.ikas.ai.resourcecenter.module.modelmarket.vo.ModelLibraryListVO;
import com.ikas.ai.resourcecenter.module.modelmarket.vo.ModelLibraryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 模型文件库
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@Service
@Slf4j
public class ModelFileService extends ServiceImpl<ModelFileDao, ModelFile> {


    @Autowired
    private ModelService modelService;

    @Autowired
    private ModelMarketService modelMarketService;

    @Autowired
    private ModelFileDao modelFileDao;


    /**
     * 模型中心查询模型列表信息
     * @param modelProjectId 为-1时只返回资源中心的model
     * @return
     */
    public List<ModelLibraryVO> queryModelLibrary(Long modelProjectId) {
        List<ModelLibraryVO> voList = new ArrayList<>();

        SysUser sysUser = LoginHelper.getLoginUser();
        //添加模型数据
        // 查询modelMarket并过滤审核通过的model
        List<ModelMarket> modelMarketList = modelMarketService.getModelList().stream()
                .filter(Objects::nonNull)
                .filter(modelMarket -> (modelMarket.getModelAuditStatus()!=null && 1 == modelMarket.getModelAuditStatus()))
                .collect(Collectors.toList());
        //将modelMarketList转换为modelList
        List<Model> tempModelList = modelMarketList.stream().map(modelMarket -> {
            Model model = new Model();
            BeanUtils.copyProperties(modelMarket, model);
            return model;
        }).collect(Collectors.toList());
        //查询model
        List<Model> modelList = modelService.getModelList();
        //将modelList和tempModelList合并
        modelList.addAll(tempModelList);

        if (CollUtil.isNotEmpty(modelList)){
            List<Long> modelIdList = modelList.stream().map(Model::getId).collect(Collectors.toList());

            List<ModelFile> modelFileList = modelFileDao.selectList(Wrappers.lambdaQuery(ModelFile.class).in(ModelFile::getModelId, modelIdList));
            Map<Long, ModelFile> modelId2ModelFileMap = modelFileList.stream().collect(Collectors.toMap(ModelFile::getModelId, Function.identity()));

            modelList.forEach(model -> {
                ModelFile modelFile = modelId2ModelFileMap.get(model.getId());
                if (modelFile != null){
                    ModelLibraryVO vo = new ModelLibraryVO();
                    vo.setLabel(model.getName());
                    vo.setModelSource(model.getModelSource());
                    ModelLibraryListVO resourceModel = new ModelLibraryListVO();
                    resourceModel.setFilePath(model.getFilePath());
                    resourceModel.setId(model.getId());
                    resourceModel.setName(model.getName());
                    resourceModel.setLabel(model.getName());
                    resourceModel.setModelFileId(modelFile.getId());
                    resourceModel.setFileName(model.getFileName());
                    resourceModel.setModelAuditStatus(model.getModelAuditStatus());
                    vo.setResourceModel(resourceModel);
                    voList.add(vo);
                }
            });
        }


        //查询modelFile
        //在查询时没有用到createBy条件，所以这里不需要传入createBy
        List<ModelFile> list = modelFileDao.getProjectModelFileList(ModelFile.builder().createBy(sysUser.getUserName())
                .modelProjectId(modelProjectId).build());

        Map<String, List<ModelFile>> commentList = list.stream().collect(Collectors.groupingBy(ModelFile::getFolderName));
        commentList.forEach((k, v) -> {
            ModelLibraryVO vo = new ModelLibraryVO();
            vo.setLabel(k);
            vo.setModelSource(-1);
            vo.setChildren(v.stream().map(p -> {
                ModelLibraryListVO library = new ModelLibraryListVO();
                BeanUtils.copyProperties(p, library);
                library.setModelFileId(p.getId());
                library.setId(p.getModelId());
                library.setName(p.getFileName());
                library.setLabel(p.getFileName());
                return library;
            }).collect(Collectors.toList()));
            voList.add(vo);
        });

        List<ModelLibraryVO> voListOfResourceCenter = voList.stream().filter(vo -> vo.getResourceModel() != null && vo.getResourceModel().getModelAuditStatus() != null).collect(Collectors.toList());
        return modelProjectId == -1 ? voListOfResourceCenter : voList;
    }
}

