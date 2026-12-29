package com.ikas.ai.resourcecenter.module.modelmarket.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.feign.RemoteModelService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDetailDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.*;
import com.ikas.ai.resourcecenter.module.modelmarket.enums.ModelAuditStatusEnum;
import com.ikas.ai.resourcecenter.module.modelmarket.enums.ModelCategoryEnum;
import com.ikas.ai.resourcecenter.module.modelmarket.model.*;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.AuthorizeModelDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelAuthorizeRangeDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelMarketDTO;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelQueryDTO;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import com.ikas.ai.utils.FileUtil;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: xu.yi
 * @create time: 2023/8/9
 */
@Service
@Slf4j
@SuppressWarnings("all")
public class ModelMarketService extends ServiceImpl<ModelMarketDao, ModelMarket> {

    @Resource
    private SysWorkGroupDao workGroupMapper;
    @Resource
    private ModelTypeRelationService modelTypeRelationService;
    @Resource
    private ModelTypeRelationDao modelTypeRelationDao;
    @Resource
    private ModelTypeDao modelTypeDao;
    @Resource
    private ModelFileDao modelFileDao;
    @Resource
    private RemoteModelService remoteModelService;
    @Resource
    private AuthorizationDetailDao authorizationDetailDao;
    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private ModelDao modelDao;
    @Resource
    private ModelTypeService modelTypeService;
    @Resource
    private AuthorizationService authorizationService;

    /**
     * 添加模型
     * @param modelDto
     * @param multipartFile
     * @return
     */
    public ModelMarket importModel(ModelMarketDTO modelDto, MultipartFile multipartFile) {
        SysUser user = LoginHelper.getLoginUser();
        modelDto.setTenantId(user.getTenantId());

        try {
            JSONObject jsonObject = remoteModelService.uploadModelFile(multipartFile);
            log.info("modelFile:", jsonObject.toJSONString());
            if (jsonObject!=null && !jsonObject.isEmpty() && jsonObject.getInteger("code") == HttpStatus.OK.value()) {
                JSONObject data = jsonObject.getJSONObject("data");
                ModelFile modelFile = JSON.parseObject(data.toJSONString(), ModelFile.class);
                //保存模型
                ModelMarket model = BeanUtils.copy(modelDto, ModelMarket.class);
                model.setFileName(multipartFile.getOriginalFilename());
                model.setModelCategoryDesc(ModelCategoryEnum.of(model.getModelCategory()).getName());
                model.setFilePath(modelFile.getFilePath());
                model.setModelSource(1);
                save(model);

                //保存modelFile
                modelFile.setModelId(model.getId());
                modelFileDao.insert(modelFile);

                //保存模型分类
                ModelTypeRelation modelTypeRelation = ModelTypeRelation.builder().modelTypeId(model.getModelTypeId())
                        .createTime(new Date())
                        .parentModelTypeId(modelDto.getParentModelTypeId())
                        .modelId(model.getId())
                        .build();
                modelTypeRelationService.save(modelTypeRelation);
                return model;
            }
            throw new BusinessException("远程上传文件错误, 请检查后重试");
        } catch (DuplicateKeyException e) {
            log.error("该用户下存在重复的模型名称", e);
            throw new BusinessException("数据也存在，请勿重复提交");
        } catch (Exception e) {
            //打印错误堆栈信息
            log.error("上传文件失败", e);
            throw new BusinessException("文件上传错误或解析失败, 请检查后重试");
        }
    }

    /**
     *  导出模型
     * @param modelId
     * @param response
     */
    public void exportModel(Long modelId, HttpServletResponse response) {
        ModelFile modelFile = modelFileDao.selectOne(Wrappers.<ModelFile>lambdaQuery().eq(ModelFile::getModelId, modelId));
        Assert.notNull(modelFile, "模型文件不存在");
        try {
            String fileName = modelFile.getRealName();
            //建模中心保存的模型为目录结构，需要下载成zip形式，模型集市中是直接上传的xml和pmml格式的文件
            if (StringUtil.isNotBlank(modelFile.getFolderName()) && modelFile.getModelProjectId()!=null){
                fileName = modelFile.getFileName() + ".zip";
            }
            Response remoteResponse = remoteModelService.downLoadModelLibrary(modelFile.getId());
            feign.Response.Body body = remoteResponse.body();
            FileUtil.downLoadByStream(response, body.asInputStream(), fileName);
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 获取登录用户的model 列表
     * @return
     */
    public List<ModelMarket> getModelList(){
        SysUser loginUser = LoginHelper.getLoginUser();
        Long tenantId = loginUser.getTenantId();
        String userName = loginUser.getUserName();
        //工作组有状态，需要在后面就行过滤
        List<WorkGroup> userGroupList = workGroupMapper.getUserGroupList(loginUser.getId());
        List<Long> userEnableWorkGroupIds = new ArrayList<>();
        Set<Long> filterWorkGroupSet = new HashSet<>();
        for (WorkGroup workGroup : userGroupList){
            if (workGroup.getStatus()==1){
                userEnableWorkGroupIds.add(workGroup.getId());
            }
            if (workGroup.getStatus()==0){
                filterWorkGroupSet.add(workGroup.getId());
            }
        }
        //查询授权的model id
        List<AuthorizeModelDTO> authModelListTemp = modelTypeRelationDao.getAuthorizeModelInfo(loginUser, userEnableWorkGroupIds);
        //过滤未启用的工作组
        List<AuthorizeModelDTO> authModelList = new ArrayList<>();
        for (AuthorizeModelDTO authorizeModelDTO : authModelListTemp){
            if (!filterWorkGroupSet.contains(authorizeModelDTO.getGroupId())) {
                authModelList.add(authorizeModelDTO);
            }
        }
        Set<Long> authModelIdSet = new HashSet<>();
        Map<Long, Date> modelIdCreateTimeMap = new HashMap<>();
        for (AuthorizeModelDTO authorizeModelDTO : authModelList){
            authModelIdSet.add(authorizeModelDTO.getModelId());
            modelIdCreateTimeMap.put(authorizeModelDTO.getModelId(), authorizeModelDTO.getCreateTime());
        }
        //查询已有的ModelTypeRelation 模型信息
        List<ModelTypeRelation> modelTypeRelationList = modelTypeRelationService.list(Wrappers.<ModelTypeRelation>lambdaQuery().eq(ModelTypeRelation::getTenantId, tenantId).eq(ModelTypeRelation::getCreateBy, userName));
        Set<Long> hasModelSet = new HashSet<>();
        for (ModelTypeRelation modelTypeRelation : modelTypeRelationList){
            hasModelSet.add(modelTypeRelation.getModelId());
        }
        //查询parent为0的类型节点
        //判断用户是否有分类的根目录
        ModelType modelType = modelTypeService.getUserRootModelType();
        //求差集，设置默认 模型类型，保存数据库
        List<Long> needSaveModelTypeList = (List<Long>) CollectionUtils.subtract(authModelIdSet, hasModelSet);
        if (CollectionUtils.isNotEmpty(needSaveModelTypeList)){
            List<ModelTypeRelation> insertList = new ArrayList<>(needSaveModelTypeList.size());
            for (Long modelId : needSaveModelTypeList){
                insertList.add(ModelTypeRelation.builder()
                        .id(IdWorker.getId())
                        .modelId(modelId)
                        .createTime(modelIdCreateTimeMap.get(modelId))
                        .parentModelTypeId(modelType.getParentId())
                        .modelTypeId(modelType.getId())
                        .tenantId(loginUser.getTenantId())
                        .createBy(loginUser.getUserName())
                        .updateBy(loginUser.getUserName())
                        .updateTime(new Date())
                        .build());
            }
            modelTypeRelationDao.insertOrUpdate(insertList);
        }

        List<ModelMarket> allList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(authModelList)){
            //查询别人授权的模型
            allList.addAll(baseMapper.selectAuthList(authModelList, tenantId, userName));
        }
        //查询自己构造的模型
        List<ModelMarket> userDefineList = baseMapper.selectUserDefineList(tenantId, userName);
        if (CollectionUtils.isNotEmpty(userDefineList)){
            allList.addAll(userDefineList);
        }

        allList.stream().sorted(Comparator.comparing(ModelMarket::getCreateTime).reversed());
        return allList;
    }

    //新增查询接口  -- 查询租户下所有的数据
    public List<ModelMarket> modelList(){
        SysUser sysUser = LoginHelper.getLoginUser();
        Long tenantId = LoginHelper.getTenantId();
        String userName = LoginHelper.getUsername();
        //查询授权的model id
        // 查询时查询所有，不需要授权
//        List<AuthorizeModelDTO> authModelListTemp = modelTypeRelationDao.getAuthorizeModelInfoByTenantId(sysUser);
        List<AuthorizeModelDTO> authModelListTemp = new ArrayList<>();
        Set<Long> authModelIdSet = new HashSet<>();
        Map<Long, Date> modelIdCreateTimeMap = new HashMap<>();
        for (AuthorizeModelDTO authorizeModelDTO : authModelListTemp){
            authModelIdSet.add(authorizeModelDTO.getModelId());
            modelIdCreateTimeMap.put(authorizeModelDTO.getModelId(), authorizeModelDTO.getCreateTime());
        }

        //查询已有的ModelTypeRelation 模型信息
        List<ModelTypeRelation> modelTypeRelationList = modelTypeRelationService.list(Wrappers.<ModelTypeRelation>lambdaQuery().eq(ModelTypeRelation::getTenantId, tenantId).eq(ModelTypeRelation::getCreateBy, userName));
        Set<Long> hasModelSet = new HashSet<>();
        for (ModelTypeRelation modelTypeRelation : modelTypeRelationList){
            hasModelSet.add(modelTypeRelation.getModelId());
        }
        //查询parent为0的类型节点
        //判断用户是否有分类的根目录
        ModelType modelType = modelTypeService.getUserRootModelType();

        //求差集，设置默认 模型类型，保存数据库
        List<Long> needSaveModelTypeList = (List<Long>) CollectionUtils.subtract(authModelIdSet, hasModelSet);
        if (CollectionUtils.isNotEmpty(needSaveModelTypeList)){
            List<ModelTypeRelation> insertList = new ArrayList<>(needSaveModelTypeList.size());
            for (Long modelId : needSaveModelTypeList){
                insertList.add(ModelTypeRelation.builder()
                        .id(IdWorker.getId())
                        .modelId(modelId)
                        .createTime(modelIdCreateTimeMap.get(modelId))
                        .parentModelTypeId(modelType.getParentId())
                        .modelTypeId(modelType.getId())
                        .tenantId(tenantId)
                        .createBy(userName)
                        .updateBy(userName)
                        .updateTime(new Date())
                        .build());
            }
            modelTypeRelationDao.insertOrUpdate(insertList);
        }

        List<ModelMarket> allList = new ArrayList<>();
        //查询同租户下的所有模型
        List<ModelMarket> userDefineList = baseMapper.selectUserDefineList(tenantId, null);
        if (CollectionUtils.isNotEmpty(userDefineList)){
            allList.addAll(userDefineList);
        }
        allList.stream().sorted(Comparator.comparing(ModelMarket::getCreateTime).reversed());
        return allList;
    }

    public List<ModelMarket> getModelListNoAuth(){
        SysUser loginUser = LoginHelper.getLoginUser();
        Long tenantId = loginUser.getTenantId();
        String userName = loginUser.getUserName();
        //查询授权的model id
        //去掉授权，查询租户下所有，2025年7月14日修改
        LambdaQueryChainWrapper<ModelTypeRelation> wrapper = new LambdaQueryChainWrapper<>(modelTypeRelationDao);
        List<ModelTypeRelation> authModelList = wrapper.eq(ModelTypeRelation::getTenantId,tenantId).list();
        Set<Long> authModelIdSet = new HashSet<>();
        Map<Long, Date> modelIdCreateTimeMap = new HashMap<>();
        for (ModelTypeRelation modelTypeRelation : authModelList){
            authModelIdSet.add(modelTypeRelation.getModelId());
            modelIdCreateTimeMap.put(modelTypeRelation.getModelId(), modelTypeRelation.getCreateTime());
        }

        //查询已有的ModelTypeRelation 模型信息
        List<ModelTypeRelation> modelTypeRelationList = modelTypeRelationService.list(Wrappers.<ModelTypeRelation>lambdaQuery().eq(ModelTypeRelation::getTenantId, tenantId)
                .eq(ModelTypeRelation::getCreateBy, userName));
        Set<Long> hasModelSet = new HashSet<>();
        for (ModelTypeRelation modelTypeRelation : modelTypeRelationList){
            hasModelSet.add(modelTypeRelation.getModelId());
        }

        //查询parent为0的类型节点
        //判断用户是否有分类的根目录
        ModelType modelType = modelTypeDao.selectOne(Wrappers.<ModelType>lambdaQuery().eq(ModelType::getTenantId, loginUser.getTenantId())
                .eq(ModelType::getCreateBy, loginUser.getUserName())
                .eq(ModelType::getParentId, 0L));
        if (modelType == null){
            modelType = ModelType.builder().enabled(true).name("模型管理")
                    .tenantId(loginUser.getTenantId())
                    .createBy(loginUser.getUserName())
                    .order(0)
                    .parentId(0L).build();
            modelTypeDao.insertOrUpdate(Arrays.asList(modelType));
        }

        //求差集，设置默认 模型类型，保存数据库
        List<Long> needSaveModelTypeList = (List<Long>) CollectionUtils.subtract(authModelIdSet, hasModelSet);
        if (CollectionUtils.isNotEmpty(needSaveModelTypeList)){
            List<ModelTypeRelation> insertList = new ArrayList<>(needSaveModelTypeList.size());
            for (Long modelId : needSaveModelTypeList){
                insertList.add(ModelTypeRelation.builder()
                        .id(IdWorker.getId())
                        .modelId(modelId)
                        .createTime(modelIdCreateTimeMap.get(modelId))
                        .parentModelTypeId(modelType.getParentId())
                        .modelTypeId(modelType.getId())
                        .tenantId(loginUser.getTenantId())
                        .createBy(loginUser.getUserName())
                        .updateBy(loginUser.getUserName())
                        .updateTime(new Date())
                        .build());
            }
            modelTypeRelationService.getBaseMapper().insertOrUpdate(insertList);
        }

        List<ModelMarket> allList = new ArrayList<>();
//        if (CollectionUtils.isNotEmpty(authModelList)){
//            allList.addAll(baseMapper.selectAuthList(authModelList, tenantId, userName));
//        }
        List<ModelMarket> userDefineList = baseMapper.selectUserDefineList(tenantId, null);
        if (CollectionUtils.isNotEmpty(userDefineList)){
            allList.addAll(userDefineList);
        }

        allList.stream().sorted(Comparator.comparing(ModelMarket::getCreateTime).reversed());
        return allList;
    }

    /**
     * 模型分页查询
     * @param modelDto
     * @return
     */
    public PageInfo<ModelMarketDTO> pageQuery(ModelQueryDTO modelDto) {

        List<ModelMarket> modelList = getModelListNoAuth();

        Integer modelCategory = modelDto.getModelCategory();
        Integer modelAuditStatus = modelDto.getModelAuditStatus();
        String name = modelDto.getName();
        Long modelTypeId = modelDto.getModelTypeId();

        Set<Long> modelTypeIdSet = new HashSet<>();
        if (modelTypeId != null && modelTypeId > 0) {
            modelTypeIdSet.add(modelTypeId);
            List<ModelType> modelTypeList = modelTypeService.getLoginUserModelTypeList(LoginHelper.getLoginUser());
            List<Long> modelTypeIdList = new ArrayList<>();
            modelTypeService.getChildModelTypeIdList(modelTypeList, modelTypeId, modelTypeIdList);
            modelTypeIdSet.addAll(modelTypeIdList);
        }

        //内存过滤分页
        List<ModelMarket> filterModelList = modelList.stream().filter(model -> {
            if (modelCategory != null) {
                return model.getModelCategory().equals(modelCategory);
            }
            return true;
        }).filter(model -> {
            if (modelAuditStatus != null) {
                return model.getModelAuditStatus().equals(modelAuditStatus);
            }
            return true;
        }).filter(model -> {
            if (CollectionUtils.isNotEmpty(modelTypeIdSet)) {
                return modelTypeIdSet.contains(model.getModelTypeId());
            }
            return true;
        }).filter(model -> {
            if (StringUtil.isNotBlank(name)) {
                return StrUtil.containsIgnoreCase(model.getName(), name);
            }
            return true;
        }).collect(Collectors.toList());

        List<ModelMarketDTO> modelDtoList = filterModelList.stream().sorted(Comparator.comparing(ModelMarket::getCreateTime).reversed())
                .map(model -> BeanUtils.copy(model, ModelMarketDTO.class))
                .skip((modelDto.getPage() - 1L) * modelDto.getSize()).limit(modelDto.getSize())
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(modelDtoList)){
            //模型类型id set
            Set<Long> typeSet = modelDtoList.stream().map(ModelMarketDTO::getModelTypeId).collect(Collectors.toSet());
            Map<Long, ModelType> typeId2ModelTypeMap = modelTypeDao.selectBatchIds(typeSet).stream().collect(Collectors.toMap(ModelType::getId, Function.identity()));

            //设置类型名称
            for (ModelMarketDTO modelDtoTmp : modelDtoList){
                Long tmpModelTypeId = modelDtoTmp.getModelTypeId();
                modelDtoTmp.setModelTypeName(tmpModelTypeId == null || tmpModelTypeId == 0L ? "模型分类" : typeId2ModelTypeMap.get(tmpModelTypeId).getName());
            }
        }
        long size = filterModelList.size();
        return PageUtil.customPageInfo(modelDto.getPage(), modelDto.getSize(), modelDtoList, size);
    }

    public void audit(ModelMarketDTO modelDto) {
        Assert.notNull(modelDto.getId(), "要修改的模型id不能为空");
        LambdaUpdateWrapper<ModelMarket> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(ModelMarket::getId, modelDto.getId())
                .set(ModelMarket::getAuditComment, modelDto.getAuditComment())
                .set(ModelMarket::getModelAuditStatus, modelDto.getModelAuditStatus());
        baseMapper.update(null, updateWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteModel(Long modelId) {
        SysUser loginUser = LoginHelper.getLoginUser();
        ModelMarket modelMarket = baseMapper.selectById(modelId);
        Model model = modelDao.selectById(modelId);
        //如果modelMarket和model都不存在，抛出异常
        if(modelMarket == null && model == null){
            throw new BusinessException("模型不存在");
        }
        String createBy = modelMarket == null ? model.getCreateBy() : modelMarket.getCreateBy();
        Assert.isTrue(loginUser.getUserName().equals(createBy), "要删除的模型不是当前登录用户创建的");

        ModelFile modelFile = modelFileDao.selectOne(Wrappers.lambdaQuery(ModelFile.class).eq(ModelFile::getModelId, modelId));
        Assert.notNull(modelFile, "模型文件不存在");
        JSONObject jsonObject = remoteModelService.deleteModelFile(modelFile.getId());
        if (jsonObject.getInteger("code") == HttpStatus.OK.value()) {
            //删除授权
            authorizationService.removeAuthByIds(AuthTypeEnum.MODEL, Arrays.asList(modelId));
            if (modelMarket != null){
                baseMapper.deleteById(modelId);
            }else {
                modelDao.deleteById(modelId);
            }
            //删除模型分类关联
            modelTypeRelationDao.delete(Wrappers.lambdaQuery(ModelTypeRelation.class)
                    .eq(ModelTypeRelation::getModelId, modelId).eq(ModelTypeRelation::getCreateBy, loginUser.getUserName()));
        }
    }

    /**
     * 获取模型详情
     * @param modelId
     * @return
     */
    public ModelMarketDTO getById(Long modelId){
        ModelMarket model = this.baseMapper.selectById(modelId);
        Assert.notNull(model, "模型不存在");
        ModelMarketDTO modelDto = BeanUtils.copy(model, ModelMarketDTO.class);
        SysUser loginUser = LoginHelper.getLoginUser();
        ModelTypeRelation modelTypeRelation = modelTypeRelationDao.selectOne(Wrappers.<ModelTypeRelation>lambdaQuery()
                .eq(ModelTypeRelation::getModelId, modelId)
                .eq(ModelTypeRelation::getTenantId, loginUser.getTenantId())
                .eq(ModelTypeRelation::getCreateBy, loginUser.getUserName()));

        if (modelTypeRelation != null){
            ModelType modelType = modelTypeDao.selectById(modelTypeRelation.getModelTypeId());
            modelDto.setModelTypeName(modelType.getName());
        }else {
            //第一次查看被授权的模型时，模型是被挂在【模型管理】下
            modelDto.setModelTypeName("模型管理");
        }

        //查询授权范围
        List<ModelAuthorizeRangeDTO> modelAuthorizeRangeDTOList = new ArrayList<>();
        Authorization authorization = authorizationDao.selectOne(Wrappers.<Authorization>lambdaQuery().eq(Authorization::getObjectId, modelId)
                .eq(Authorization::getTenantId, loginUser.getTenantId()));
        if (authorization != null){
            if (authorization.getIsPublic()){
                modelAuthorizeRangeDTOList.add(ModelAuthorizeRangeDTO.builder()
                        .type(-1)
                        .name("公共授权")
                        .id(0L).build());
            }else {
                List<AuthorizationDetailVO> authorizationDetailVOList = authorizationDetailDao.selectListByObjectTenantId(modelId, loginUser.getTenantId());
                if (CollectionUtils.isNotEmpty(authorizationDetailVOList)){
                    List<Long> userIdList = new ArrayList<>();
                    List<Long> orgIdList = new ArrayList<>();
                    List<Long> groupIdList = new ArrayList<>();
                    List<Long> roleIdList = new ArrayList<>();
                    for (AuthorizationDetailVO authorizationDetailVO : authorizationDetailVOList){
                        if(authorizationDetailVO.getOrgId() != null) {
                            orgIdList.add(authorizationDetailVO.getOrgId());
                        }
                        if(authorizationDetailVO.getUserId() != null) {
                            userIdList.add(authorizationDetailVO.getUserId());
                        }
                        if(authorizationDetailVO.getGroupId() != null) {
                            groupIdList.add(authorizationDetailVO.getGroupId());
                        }
                        if(authorizationDetailVO.getRoleId() != null) {
                            roleIdList.add(authorizationDetailVO.getRoleId());
                        }
                    }
                    if (CollectionUtils.isNotEmpty(orgIdList)){
                        modelAuthorizeRangeDTOList.addAll(baseMapper.getByOrgIdList(orgIdList));
                    }
                    if (CollectionUtils.isNotEmpty(userIdList)){
                        modelAuthorizeRangeDTOList.addAll(baseMapper.getByUserIdList(userIdList));
                    }
                    if (CollectionUtils.isNotEmpty(groupIdList)){
                        modelAuthorizeRangeDTOList.addAll(baseMapper.getByGroupIdList(groupIdList));
                    }
                    if (CollectionUtils.isNotEmpty(roleIdList)){
                        modelAuthorizeRangeDTOList.addAll(baseMapper.getByRoleIdList(roleIdList));
                    }
                }
            }
        }
        //模型是否来自授权，0：否，1：是
        modelDto.setIsAuthorize(model.getCreateBy().equals(loginUser.getUserName())?0:1);
        modelDto.setModelAuthorizeRangeList(modelAuthorizeRangeDTOList);
        return modelDto;
    }

    /**
     * 更新模型
     * @param modelDto
     */
    public void update(ModelMarketDTO modelDto) {
        Assert.notNull(modelDto.getId(), "模型id不能为空");
        Assert.notNull(modelDto.getName(), "模型名称不能为空");
        Assert.notNull(modelDto.getModelDesc(), "模型描述不能为空");
        Assert.notNull(modelDto.getModelCategory(), "模型类别不能为空");

        ModelMarket update = baseMapper.selectById(modelDto.getId());
        Assert.notNull(update, "模型不存在");
//        Assert.isTrue(update.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()), "不能修改别人的模型");
        update.setModelDesc(modelDto.getModelDesc());
        update.setModelCategory(modelDto.getModelCategory());
        update.setModelCategoryDesc(ModelCategoryEnum.of(modelDto.getModelCategory()).getName());
        update.setName(modelDto.getName());
        baseMapper.updateById(update);
    }

    /**
     * 模型分享到资源中心
     * @param modelMarketDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public ModelMarket addModelShare(ModelMarketDTO modelMarketDto) {
        SysUser loginUser = LoginHelper.getLoginUser();
        Long modelId = modelMarketDto.getModelId();
        Long modelMarketId = null;

        Model model = modelDao.selectById(modelId);
        Assert.notNull(model, "要分享的模型不存在");
        try {
            //根据model建立新的modelMarket
            ModelMarket modelMarket = new ModelMarket();
            BeanUtil.copyProperties(model, modelMarket,new CopyOptions().setIgnoreProperties("id"));
            //更新modelMarket属性
            modelMarket.setCreateTime(new Date());
            modelMarket.setCreateBy(loginUser.getUserName());
            modelMarket.setTenantId(loginUser.getTenantId());
            modelMarket.setUpdateTime(new Date());
            modelMarket.setUpdateBy(loginUser.getUserName());
            modelMarket.setModelAuditStatus(ModelAuditStatusEnum.AUDIT_WAIT.getType());
            modelMarket.setModelDesc(modelMarketDto.getModelDesc());
            modelMarket.setModelCategoryDesc(ModelCategoryEnum.of(modelMarketDto.getModelCategory()).getName());
            modelMarket.setModelCategory(modelMarketDto.getModelCategory());
            modelMarket.setModelExtension("zip");
            modelMarket.setName(modelMarketDto.getName());
            modelMarket.setModelSource(0);

            //插入模型集市
            save(modelMarket);
            modelMarketId = modelMarket.getId();

            //复制模型文件
            ModelFile sourceModelFile = modelFileDao.selectOne(Wrappers.lambdaQuery(ModelFile.class).eq(ModelFile::getModelId, modelId));
            ModelFile modelFile = new ModelFile();
            BeanUtil.copyProperties(sourceModelFile, modelFile,new CopyOptions().setIgnoreProperties("id"));
            modelFile.setModelId(modelMarketId);
            modelFileDao.insert(modelFile);

            //将模型挂到根类型节点
            ModelType modelType = modelTypeService.getUserRootModelType();
            ModelTypeRelation updateModelType = ModelTypeRelation.builder()
                    .id(IdWorker.getId())
                    .modelId(modelMarketId)
                    .createTime(new Date())
                    .parentModelTypeId(modelType.getParentId())
                    .modelTypeId(modelType.getId())
                    .tenantId(loginUser.getTenantId())
                    .createBy(loginUser.getUserName())
                    .updateBy(loginUser.getUserName())
                    .updateTime(new Date())
                    .build();
            modelTypeRelationDao.insertOrUpdate(Arrays.asList(updateModelType));

        }catch (DuplicateKeyException e){
            log.error("该用户下存在重复的模型名称", e);
            throw new BusinessException("数据也存在，请勿重复提交");
        }catch (Exception e){
            log.error("分享模型失败", e);
            throw new BusinessException("分享模型失败" + e.getMessage());
        }

        return this.baseMapper.selectById(modelMarketId);
    }
}
