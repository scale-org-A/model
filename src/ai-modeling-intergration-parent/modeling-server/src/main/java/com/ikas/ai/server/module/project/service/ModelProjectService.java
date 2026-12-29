package com.ikas.ai.server.module.project.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.data.entity.DataSet;
import com.ikas.ai.server.module.data.service.DataSetService;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.project.dao.ModelProcUserDAO;
import com.ikas.ai.server.module.project.dao.ModelProjectDao;
import com.ikas.ai.server.module.project.enums.ProcUserTypeEnum;
import com.ikas.ai.server.module.project.model.dto.ModelProjectAddDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectDetailDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUpdateDTO;
import com.ikas.ai.server.module.project.model.entity.ModelProcUser;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import com.ikas.ai.server.module.project.model.entity.ModelProjectJoinProcDef;
import jodd.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ModelProjectService extends ServiceImpl<ModelProjectDao, ModelProject> {

    @Autowired
    private DataSetService dataSetService;

    @Autowired
    @Lazy
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProjectDao modelProjectDao;

    @Autowired
    private ModelProcUserDAO modelProcUserDAO;

    public ModelProject save(ModelProjectAddDTO modelProjectAddDTO, SysUser user) {
        ModelProject model = BeanUtils.copy(modelProjectAddDTO, ModelProject.class);

//        model.setImgUrl();
        model.setCreateTime(new Date());
        model.setUpdateTime(new Date());
        model.setCreator(user.getUserName());
        model.setTenantId(user.getTenantId());
        save(model);

        ModelProcUser modelProcUser = new ModelProcUser();
        modelProcUser.setModelProjectId(model.getId());
        modelProcUser.setUserId(user.getId());
        modelProcUser.setType(ProcUserTypeEnum.MANAGE.getCode());
        modelProcUser.setCreator(user.getUserName());
        modelProcUser.setCreateTime(new Date());
        modelProcUser.setUpdateTime(new Date());
        modelProcUserDAO.insert(modelProcUser);
        return model;
    }

    public ModelProject update(ModelProjectUpdateDTO modelProjectUpdateDTO) {
        ModelProject modelProject = getById(modelProjectUpdateDTO.getId());
        if (Objects.isNull(modelProject)) {
            throw new BusinessException("该工程不存在");
        }
        ModelProject model = BeanUtils.copy(modelProjectUpdateDTO, ModelProject.class);
        model.setUpdateTime(new Date());
        updateById(model);
        return model;
    }

    /**
     * 查找此工程所有数据集id及建模流程id
     *
     * @param id
     */
    public ModelProjectDetailDTO detail(Long id) {
        //该工程数据集列表
        List<DataSet> dataSets = dataSetService.getByModelProjectId(id);
        //该工程流程列表
        List<ModelProcDef> modelProcDefs = modelProcDefService.getByModelProjectId(id);
        return ModelProjectDetailDTO.builder()
                .dataSets(dataSets)
                .modelProcDefs(modelProcDefs)
                .build();
    }

    /**
     * 删除工程
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ModelProject modelProject = modelProjectDao.selectById(id);
        if (Objects.isNull(modelProject)) {
            throw new BusinessException("该工程不存在");
        }
        if (!isEmpty(id)) {
            throw new BusinessException("请删除工程下的数据集和流程！");
        }
        modelProjectDao.deleteById(id);
        /**
         * 关联删除用户和工程关联关系表
         */
        modelProcUserDAO.deleteByModelProjectId(modelProject.getId());
        if (StringUtils.isNotEmpty(modelProject.getImgUrl())) {
            try {
                FileUtil.delete(new File(modelProject.getImgUrl()));
            } catch (IOException e) {
                log.error("文件删除失败", e);
            }
        }
    }

    /**
     * 判断该工程是否为空
     *
     * @param id
     * @return
     */
    public boolean isEmpty(Long id) {
        //该工程数据集列表
        List<DataSet> dataSets = dataSetService.getByModelProjectId(id);
        //该工程流程列表
        List<ModelProcDef> modelProcDefs = modelProcDefService.getByModelProjectId(id);
        return !(CollectionUtils.isNotEmpty(dataSets)
                || CollectionUtils.isNotEmpty(modelProcDefs));
    }


    public PageInfo<ModelProjectJoinProcDef> pageList(String name, Integer pageNum, Integer pageSize) {
        Long tenantId = LoginHelper.getTenantId();
        PageUtil.configPageHelper(pageNum, pageSize, "", "", "id", "asc");
        List<ModelProjectJoinProcDef> list = modelProjectDao.listPage(name, tenantId);
        PageInfo<ModelProjectJoinProcDef> pageInfo = new PageInfo<>(list);
        return pageInfo;
    }

    /**
     * 获取名称相似的工程id集合
     *
     * @param keyword 关键字
     * @return 结果集
     */
    public List<Long> likeName(String keyword) {
        if (CharSequenceUtil.isBlank(keyword)) {
            return Collections.emptyList();
        }

        return lambdaQuery().select(ModelProject::getId).like(ModelProject::getName, keyword).list()
                .stream().map(ModelProject::getId).collect(Collectors.toList());
    }

    /**
     * 获取名称
     *
     * @param ids id集合
     * @return 结果集
     */
    public Map<Long, String> nameMap(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().in(ModelProject::getId, ids).list().stream()
                .collect(Collectors.toMap(ModelProject::getId, ModelProject::getName));
    }

    /**
     * 根据租户查询工程
     *
     * @param tenantId
     * @return
     */
    public List<ModelProject> listByTenantId (Long tenantId) {
        LambdaQueryWrapper<ModelProject> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ModelProject::getTenantId, tenantId);
        return list(lambdaQueryWrapper);
    }
}
