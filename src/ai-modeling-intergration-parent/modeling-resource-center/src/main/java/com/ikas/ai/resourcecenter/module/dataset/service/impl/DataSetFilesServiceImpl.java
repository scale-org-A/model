package com.ikas.ai.resourcecenter.module.dataset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.config.MinioProperties;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.dataset.dao.DataSetFilesDAO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSetFiles;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetFilesService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 20:22
 * @version: V1.0
 */
@Service
public class DataSetFilesServiceImpl extends ServiceImpl<DataSetFilesDAO, DataSetFiles> implements DataSetFilesService {
    public final String PREFIX_DATASET = "dataset";

    @Resource
    private MinioProperties minioProperties;
    @Resource
    MyMinioClient myMinioClient;

    @Override
    public void removeDataSetFilesByDataSetId(Long dataSetId) {
        List<DataSetFiles> files = list(new LambdaQueryWrapper<DataSetFiles>()
                .eq(true, DataSetFiles::getDataSetId, dataSetId));
        if (!CollectionUtils.isEmpty(files)) {
            removeMinIOFiles(files);
            removeByIds(files.stream().map(BaseEntity::getId).collect(Collectors.toList()));
        }
    }

    @Override
    public void removeDataSetFilesByDataSetVersionId(Long versionId) {
        List<DataSetFiles> files = list(new LambdaQueryWrapper<DataSetFiles>()
                .eq(true, DataSetFiles::getVersionId, versionId));
        if (!CollectionUtils.isEmpty(files)) {
            removeMinIOFiles(files);
            removeByIds(files.stream().map(BaseEntity::getId).collect(Collectors.toList()));
        }
    }


    @Override
    public void copyMinIOFiles(List<DataSetFiles> files, Long dataSetId) {
        //   格式: dataset-数据集id/file.xxx
        String prefix = String.format("%s-%s/", PREFIX_DATASET, dataSetId);
        //用户的默认bucket为租户id
        String tenantId = LoginHelper.getTenantId().toString();
        files.forEach(f -> {
            myMinioClient.copyFile(minioProperties.getBucket(), f.getName(), tenantId, prefix + f.getName());
            f.setUrl(prefix + f.getName());
        });
    }

    @Override
    public void removeMinIOFiles(List<DataSetFiles> files) {
        files.forEach(f -> myMinioClient.removeFile(LoginHelper.getTenantId().toString(), f.getUrl()));
    }

    @Override
    public List<DataSetFiles> getByDataSetId(Long id) {
        return list(new LambdaQueryWrapper<DataSetFiles>()
                .eq(true, DataSetFiles::getDataSetId, id));
    }
}
