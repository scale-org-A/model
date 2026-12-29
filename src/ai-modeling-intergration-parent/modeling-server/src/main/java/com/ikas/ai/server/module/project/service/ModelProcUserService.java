package com.ikas.ai.server.module.project.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.project.dao.ModelProcUserDAO;
import com.ikas.ai.server.module.project.dao.ModelProjectDao;
import com.ikas.ai.server.module.project.enums.ProcUserTypeEnum;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUserSaveBatchDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUserUpdateDTO;
import com.ikas.ai.server.module.project.model.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Service("modelProcUserService")
public class ModelProcUserService extends ServiceImpl<ModelProcUserDAO, ModelProcUser> {


    @Autowired
    private ModelProcUserDAO modelProcUserDAO;

    @Autowired
    private ModelProjectDao modelProjectDao;

    @Resource
    private ModelProcDefService modelProcDefService;

    public PageInfo<ModelProjectJoinProcDef> pageList(String name, Integer type, SysUser user, Integer pageNum, Integer pageSize) {
        PageUtil.configPageHelper(pageNum, pageSize, "", "", "id", "asc");
        List<ModelProjectJoinProcDef> list = modelProcUserDAO.listPage(name, user.getId(), type);
        return new PageInfo<>(list);
    }

    public PageInfo<ModelProjectUserJoinUser> userPageList(Long modelProjectId, Integer pageNum, Integer pageSize) {
        PageUtil.configPageHelper(pageNum, pageSize, "", "", "id", "asc");
        List<ModelProjectUserJoinUser> list = modelProcUserDAO.userPageList(modelProjectId);
        return new PageInfo<>(list);
    }

    public void checkProjectUserForProcDef(SysUser user, ProcUserTypeEnum procUserTypeEnum, Long modelProcDefId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcDefId);
        if (Objects.isNull(modelProcDef)) {
            return;
        }
        checkProjectUser(user, procUserTypeEnum, modelProcDef);
    }

    public void checkProjectUser(SysUser user, ProcUserTypeEnum procUserTypeEnum, ModelProcDef modelProcDef) {
        checkProjectUser(user, procUserTypeEnum, modelProcDef.getModelProjectId());
    }

    public void checkProjectUser(SysUser user, ProcUserTypeEnum procUserTypeEnum, Long projectId) {
        ModelProjectJoinModelProUser modelProjectJoinModelProUser = modelProcUserDAO.modelProject(user.getId(), projectId);
        if (Objects.isNull(modelProjectJoinModelProUser)) {
            throw new BusinessException("当前用户没有工程权限");
        }
        if (modelProjectJoinModelProUser.getType() <= procUserTypeEnum.getCode()) {
            return;
        }
        if (procUserTypeEnum.getCode() == 1) {
            throw new BusinessException(String.format("当前用户没有工程【%s】管理权限", modelProjectJoinModelProUser.getName()));
        } else if (procUserTypeEnum.getCode() == 2) {
            throw new BusinessException(String.format("当前用户没有工程【%s】写权限", modelProjectJoinModelProUser.getName()));
        } else if (procUserTypeEnum.getCode() == 3) {
            throw new BusinessException(String.format("当前用户没有工程【%s】读权限", modelProjectJoinModelProUser.getName()));
        }
    }

    public List<ModelProjectJoinModelProUser> modelProjectList(SysUser user) {
        return modelProcUserDAO.modelProjectList(user.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(ModelProjectUserSaveBatchDTO dto, SysUser user) {
        long manageCount = dto.getUserList().stream().filter(modelProjectUserSaveDTO -> modelProjectUserSaveDTO.getType() == 1).count();
        if (manageCount <=0) {
            throw new BusinessException("该工程必须有一个人拥有管理权限");
        }
        modelProcUserDAO.deleteByModelProjectId(dto.getModelProjectId());
        List<ModelProcUser> list = new ArrayList<>();
        if (!CollectionUtil.isEmpty(dto.getUserList())) {
            dto.getUserList().forEach(p -> {
                ModelProcUser model = BeanUtils.copy(p, ModelProcUser.class);
                model.setCreateTime(new Date());
                model.setUpdateTime(new Date());
                model.setCreator(user.getUserName());
                model.setModelProjectId(dto.getModelProjectId());
                list.add(model);
            });
        }

        if (!CollectionUtil.isEmpty(list)) {
            saveBatch(list);
        }
    }

    public ModelProcUser update(ModelProjectUserUpdateDTO updateDTO) {
        ModelProcUser modelProcUser = getById(updateDTO.getId());
        if (Objects.isNull(modelProcUser)) {
            throw new BusinessException("该工程用户不存在");
        }
        boolean containManager = false;
        List<ModelProjectUserJoinUser> userJoinUsers = modelProcUserDAO.userPageList(modelProcUser.getModelProjectId());
        for (ModelProjectUserJoinUser modelProjectUserJoinUser : userJoinUsers) {
            if (modelProcUser.getId().longValue() == modelProcUser.getId().longValue()) {
                continue;
            }
            if (modelProjectUserJoinUser.getType().intValue() == ProcUserTypeEnum.MANAGE.getCode().intValue()) {
                containManager = true;
            }
        }
        if (updateDTO.getType().intValue() == ProcUserTypeEnum.MANAGE.getCode().intValue()) {
            containManager = true;
        }
        // 必须拥有一个管理人员
        if (!containManager) {
            throw new BusinessException("该工程必须有一个管理成员");
        }
        ModelProcUser model = BeanUtils.copy(updateDTO, ModelProcUser.class);
        model.setUpdateTime(new Date());
        updateById(model);
        return model;
    }

    /**
     * 删除工程
     *
     * @param id
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        ModelProcUser modelProcUser = modelProcUserDAO.selectById(id);
        if (Objects.isNull(modelProcUser)) {
            throw new BusinessException("该工程用户不存在");
        }
        ModelProject modelProject = modelProjectDao.selectById(modelProcUser.getModelProjectId());
        if (Objects.isNull(modelProject)) {
            throw new BusinessException("该工程不存在");
        }

        List<ModelProjectUserJoinUser> userJoinUsers = modelProcUserDAO.userPageList(modelProject.getId());
        if (userJoinUsers.size() <= 1) {
            throw new BusinessException("该工程必须有一个管理成员");
        }
        modelProcUserDAO.deleteById(id);
    }

    public List<String> adminList(Long modelProjectId) {
        return modelProcUserDAO.selectAdminList(modelProjectId).stream().filter(Objects::nonNull).collect(Collectors.toList());
    }
}