package com.ikas.ai.resourcecenter.module.modelmarket.service;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.mutable.MutableLong;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.ModelTypeDao;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelMarket;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelType;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelTypeRelation;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelTypeDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.vo.ModelTypeTreeNodeVo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname ModelService
 * @Version 1.0.0
 * @Date 2023/7/4 16:00
 * @Created by chen.junhong
 */
@Service
@SuppressWarnings("all")
public class ModelTypeService extends ServiceImpl<ModelTypeDao, ModelType> {

    @Autowired
    private ModelService modelService;
    @Autowired
    private ModelMarketService modelMarketService;
    @Autowired
    private ModelTypeRelationService modelTypeRelationService;

    //旧的方法
    public ModelTypeTreeNodeVo getModelTypeTree(){
        SysUser loginUser = LoginHelper.getLoginUser();
        //初始化根目录
        getUserRootModelType();
        //获取模型列表
        List<ModelType> tempModelTypeList = getLoginUserModelTypeList(loginUser);

        List<ModelTypeTreeNodeVo> modelTypeDtoList = new ArrayList<>(tempModelTypeList.size());
        Map<Long, ModelTypeTreeNodeVo> modelTypeDtoMap = new LinkedHashMap<>();

        for (ModelType modelType : tempModelTypeList){
            ModelTypeTreeNodeVo modelTypeTreeNodeVo = new ModelTypeTreeNodeVo();
            BeanUtils.copyProperties(modelType, modelTypeTreeNodeVo);
            modelTypeTreeNodeVo.setId(modelType.getId());
            modelTypeTreeNodeVo.setChildren(new ArrayList<>());
            modelTypeTreeNodeVo.setNodeType(ModelTypeTreeNodeVo.MODEL_TYPE_NODE);
            modelTypeDtoList.add(modelTypeTreeNodeVo);

            modelTypeDtoMap.put(modelTypeTreeNodeVo.getId(), modelTypeTreeNodeVo);
        }

        modelTypeDtoList.forEach(modelTypeDto -> Optional.ofNullable(modelTypeDtoMap.get(modelTypeDto.getParentId())).ifPresent(p -> p.getChildren().add(modelTypeDto)));
        return modelTypeDtoList.stream().filter(p -> p.getParentId().equals(0L)).findFirst().get();
    }

    //新复制方法
    public ModelTypeTreeNodeVo selectModelTypeTree(){
        //初始化根目录
        getUserRootModelType();
        //获取模型列表
        List<ModelType> tempModelTypeList = getModelTypeListByTenantId(LoginHelper.getTenantId());

        List<ModelTypeTreeNodeVo> modelTypeDtoList = new ArrayList<>(tempModelTypeList.size());
        Map<Long, ModelTypeTreeNodeVo> modelTypeDtoMap = new LinkedHashMap<>();

        for (ModelType modelType : tempModelTypeList){
            ModelTypeTreeNodeVo modelTypeTreeNodeVo = new ModelTypeTreeNodeVo();
            BeanUtils.copyProperties(modelType, modelTypeTreeNodeVo);
            modelTypeTreeNodeVo.setId(modelType.getId());
            modelTypeTreeNodeVo.setChildren(new ArrayList<>());
            modelTypeTreeNodeVo.setNodeType(ModelTypeTreeNodeVo.MODEL_TYPE_NODE);
            modelTypeDtoList.add(modelTypeTreeNodeVo);

            modelTypeDtoMap.put(modelTypeTreeNodeVo.getId(), modelTypeTreeNodeVo);
        }

        modelTypeDtoList.forEach(modelTypeDto -> Optional.ofNullable(modelTypeDtoMap.get(modelTypeDto.getParentId())).ifPresent(p -> p.getChildren().add(modelTypeDto)));
        return modelTypeDtoList.stream().filter(p -> p.getParentId().equals(0L)).findFirst().get();
    }


    /**
     * 删除模型类型
     * @param modelTypeId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public synchronized boolean deleteModelType(Long modelTypeId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        // 如果类型有子设备类型，不能删除
        ModelType modelType = baseMapper.selectById(modelTypeId);
        Assert.notNull(modelType, "该模型类型不存在");
        Assert.isTrue(modelType.getCreateBy().equals(loginUser.getUserName()), "该模型类型不是同一用户创建的，不能删除");

        List<ModelType> modelTypeList = getLoginUserModelTypeList(loginUser);
        List<Long> modelTypeIdList = new ArrayList<>();
        getChildModelTypeIdList(modelTypeList, modelTypeId, modelTypeIdList);
        //所有要删除的模型类型
        modelTypeIdList.add(modelTypeId);

        //删除关联的模型分类
        List<ModelTypeRelation> modelTypeRelationList = modelTypeRelationService.getBaseMapper()
                .getList(loginUser.getTenantId(), loginUser.getUserName(), modelTypeIdList);
        if (CollectionUtils.isNotEmpty(modelTypeRelationList)){
            List<Long> modelIdList = modelTypeRelationList.stream().map(ModelTypeRelation::getModelId).collect(Collectors.toList());
            //判断是否有别人授权过来的模型，有则不能删除
            List<ModelMarket> modelList = modelMarketService.getBaseMapper().selectBatchIds(modelIdList);
            boolean isContainAuthModel = modelList.stream().filter(model-> !model.getCreateBy().equals(loginUser.getUserName())).findFirst().isPresent();
            Assert.isFalse(isContainAuthModel, "此类型包含别人授权的模型，不能删除此模型类型");

            List<Long> modelTypeRelationIdList = modelTypeRelationList.stream().map(ModelTypeRelation::getId).collect(Collectors.toList());
            //删除模型
            modelMarketService.removeBatchByIds(modelIdList);
            modelService.removeBatchByIds(modelIdList);
            //删除 模型类型关系
            modelTypeRelationService.removeBatchByIds(modelTypeRelationIdList);
        }
        //删除模型分类
        baseMapper.deleteBatchIds(modelTypeIdList);
        return true;
    }

    /**
     * 获取登录用户的模型类型列表
     * @param user
     * @return
     */
    public List<ModelType> getLoginUserModelTypeList(SysUser user){
        return list(Wrappers.<ModelType>lambdaQuery().eq(ModelType::getTenantId, user.getTenantId()));
    }
    /**
     * 获取登录用户的模型类型列表
     * @param tenantId
     * @return
     */
    public List<ModelType> getModelTypeListByTenantId(Long tenantId){
        return list(Wrappers.<ModelType>lambdaQuery().eq(ModelType::getTenantId, tenantId));
    }


    /**
     * 获取顶级模型类型
     * @return
     */
    public ModelType getUserRootModelType(){
        SysUser loginUser = LoginHelper.getLoginUser();
        LambdaQueryWrapper<ModelType> queryWrapper = new LambdaQueryWrapper<ModelType>()
                                                    .eq(ModelType::getTenantId, loginUser.getTenantId())
                                                    .eq(ModelType::getCreateBy, loginUser.getUserName())
                                                    .eq(ModelType::getParentId, 0L);
        ModelType modelType = baseMapper.selectOne(queryWrapper);
        if (modelType == null){
            modelType = ModelType.builder().enabled(true).name("模型管理")
                    .tenantId(loginUser.getTenantId())
                    .createBy(loginUser.getUserName())
                    .order(0)
                    .parentId(0L).build();
            baseMapper.insertOrUpdate(Arrays.asList(modelType));
        }
        return baseMapper.selectOne(queryWrapper);
    }



    public void getChildModelTypeIdList(List<ModelType> modelTypeList, Long pid, List<Long> childModelIdList) {
        for (ModelType modelType : modelTypeList) {
            //遍历出父id等于参数的id，add进子节点集合
            if (modelType.getParentId().equals(pid)) {
                //递归遍历下一级
                getChildModelTypeIdList(modelTypeList, modelType.getId(), childModelIdList);
                childModelIdList.add(modelType.getId());
            }
        }
    }


    /**
     * 重命名模型
     * @param modelTypeId
     * @param newName
     */
    public void rename(Long modelTypeId, String newName) {
        // 如果设备类型有子设备类型，不能删除
        ModelType modelType = baseMapper.selectById(modelTypeId);
        SysUser loginUser = LoginHelper.getLoginUser();
        if (modelType == null) {
            throw new BusinessException("该模型类型不存在");
        }

        if (StringUtil.equals(newName, modelType.getName())){
            throw new BusinessException("类型名称和要修改的类型名称一致");
        }

        if (!modelType.getCreateBy().equals(loginUser.getUserName())) {
            throw new BusinessException("该模型类型不是同一租户创建的，不能重命名");
        }

        try {
            LambdaUpdateWrapper<ModelType> updateWrapper = Wrappers.lambdaUpdate();
            updateWrapper.eq(ModelType::getId, modelTypeId)
                    .set(ModelType::getName, newName);
            baseMapper.update(null, updateWrapper);
        }catch (Exception e){
            throw new BusinessException("数据库存在相同的类型名称");
        }
    }

    /**
     * 模型按类型分组
     * @return
     */
    public synchronized ModelTypeTreeNodeVo treeByModelType(){
//        List<ModelMarket> modelList = modelMarketService.getModelList();
        List<ModelMarket> modelList = modelMarketService.getModelListNoAuth();
        Map<Long, List<ModelMarket>> modelMap = modelList.stream().filter(item -> Objects.nonNull(item.getModelTypeId())).collect(Collectors.groupingBy(ModelMarket::getModelTypeId));
        ModelTypeTreeNodeVo tree = selectModelTypeTree();
        tree = convertToNodeVO(tree, modelMap);
        return tree;
    }


    /**
     *  转成树节点
     * @param prev 上级节点
     * @param modelMap 模型map
     * @return
     */
    private ModelTypeTreeNodeVo convertToNodeVO(ModelTypeDTO prev, Map<Long, List<ModelMarket>> modelMap) {
        ModelTypeTreeNodeVo vo = new ModelTypeTreeNodeVo();
        BeanUtils.copyProperties(prev, vo);
        vo.setNodeType(ModelTypeTreeNodeVo.MODEL_TYPE_NODE);

        List<ModelTypeDTO> children = vo.getChildren().stream().map(type -> convertToNodeVO(type, modelMap)).collect(Collectors.toList());
        vo.setChildren(children);

        // 计算子节点数量
        MutableLong count = new MutableLong(children.stream().mapToLong(d -> ((ModelTypeTreeNodeVo) d).getChildrenCount()).sum());
        modelMap.computeIfPresent(prev.getId(), (k, v) -> {
            v.forEach(d -> {
                ModelTypeTreeNodeVo deviceNode = new ModelTypeTreeNodeVo();
                deviceNode.setNodeType(ModelTypeTreeNodeVo.MODEL_NODE);
                deviceNode.setId(d.getId());
                deviceNode.setName(d.getName());
                deviceNode.setParentId(prev.getId());
                children.add(deviceNode);
            });
            count.add(v.size());
            return v;
        });
        vo.setChildrenCount(count.intValue());
        return vo;
    }

    /**
     * 将模型移到到新的类型文件下
     * @param modelParentId
     * @param modelId
     */
    public void moveModel(Long modelParentId, Long modelId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        // 如果设备类型有子设备类型，不能删除
        ModelType modelType = baseMapper.selectById(modelParentId);

        if (modelType == null) {
            throw new BusinessException("该模型类型不存在");
        }

//        if (!modelType.getCreateBy().equals(loginUser.getUserName())) {
//            throw new BusinessException("该模型类型不是同一租户创建的，不能移动");
//        }

        try {
            LambdaUpdateWrapper<ModelTypeRelation> updateWrapper = Wrappers.lambdaUpdate();
            updateWrapper.eq(ModelTypeRelation::getTenantId, loginUser.getTenantId())
                    .eq(ModelTypeRelation::getCreateBy, loginUser.getUserName())
                    .eq(ModelTypeRelation::getModelId, modelId)
                    .set(ModelTypeRelation::getModelTypeId, modelParentId)
                    .set(ModelTypeRelation::getParentModelTypeId, modelType.getParentId());
            modelTypeRelationService.getBaseMapper().update(null, updateWrapper);
        }catch (Exception e){
            e.printStackTrace();
            throw new BusinessException("移动模型失败");
        }
    }

    /**
     * 添加模型分类
     * @param modelTypeDTO
     * @return
     */
    public ModelType add(ModelTypeDTO modelTypeDTO) {
        Assert.notBlank(modelTypeDTO.getName(), "类型名称不能为空");
        SysUser loginUser = LoginHelper.getLoginUser();

        ModelType parentModelType = baseMapper.selectById(modelTypeDTO.getId());
        Assert.notNull(parentModelType, "父模型类型不存在");

//        Assert.isTrue(parentModelType.getCreateBy().equals(loginUser.getUserName()), "父模型类型不是此用户创建的");
        ModelType modelType = new ModelType();
        modelType.setName(modelTypeDTO.getName());
        modelType.setParentId(modelTypeDTO.getId());
        modelType.setEnabled(true);
        try {
            baseMapper.insert(modelType);
        }catch (Exception e){
            throw new BusinessException("分类名称不能重复");
        }
        return modelType;
    }
}

