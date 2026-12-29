package com.ikas.ai.resourcecenter.module.template.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.feign.RemoteAppService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.ListUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDetailDao;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.ModelDao;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelAuthorizeRangeDTO;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateDao;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateProjectDao;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateFromWhere;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateStatus;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateType;
import com.ikas.ai.resourcecenter.module.template.model.*;
import com.ikas.ai.resourcecenter.module.template.model.dto.*;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import com.ikas.ai.utils.FileUtil;
import com.ikas.utils.idworker.IdUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author li.hexian
 */
@Service
public class TemplateService extends ServiceImpl<TemplateDao, Template> {

    @Resource
    TemplateDao templateDao;

    @Resource
    TemplateProjectDao templateProjectDao;

    @Resource
    TemplateNodeService templateNodeService;

    @Resource
    TemplateOpinionService templateOpinionService;

    @Resource
    TemplateGroupService templateGroupService;

    @Resource
    AuthorizationDao authorizationDao;

    @Resource
    TemplateGroupRelationService relationService;

    @Resource
    ISysWorkGroupUserService workGroupUserService;

    @Resource
    RemoteAppService remoteAppService;

    @Resource
    AuthorizationService authorizationService;

    @Resource
    AuthorizationDetailDao authorizationDetailDao;

    @Resource
    ModelDao modeldao;

    public List<Template> pageQuery(TemplateDto templateDto) {
        if (templateDto.getGroupId() != null && templateDto.getGroupId() != 0) {
            Set<Long> ids = new HashSet<>();
            ids.add(templateDto.getGroupId());
            getAllIdsByRecursion(ids, templateDto.getGroupId());
            List<Long> templateIdFilter = relationService.getTemplateIdsByGroupIds(new ArrayList<>(ids));
            if (templateIdFilter.size() == 0) return new ArrayList<>();
            if (templateDto.getType() != null) {
                return templateIdFilter.stream()
                        .map(this::getById)
                        .filter(template -> Objects.equals(template.getType(), templateDto.getType()))
                        .collect(Collectors.toList());
            } else {
                return templateIdFilter.stream()
                        .map(this::getById)
                        .collect(Collectors.toList());
            }
        } else {
            return listQuery(templateDto, null);
        }
    }

    public List<Template> listQuery(TemplateDto templateDto, List<Long> idFilter) {
        if (ObjectUtils.isEmpty(templateDto)) {
            templateDto = new TemplateDto();
        }
        List<Template> templateList = templateDao.listQuery(LoginHelper.getLoginUser(), templateDto, idFilter);
        templateList.forEach(bean -> {
            bean.setIsAuthorize(bean.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()) && bean.getTenantId().equals(LoginHelper.getTenantId()) ? 0 : 1);
        });
        return templateList;
    }

    public List<Template> listByUser() {
        return listByUser(null, null);
    }


    public List<Template> listByUser(TemplateDto templateDto, List<Long> idFilter) {
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(LoginHelper.getUserId());
        if (ObjectUtils.isEmpty(templateDto)) templateDto = new TemplateDto();
        List<Template> templateList = templateDao.listByUser(
                LoginHelper.getLoginUser(),
                userWorkGroupIds,
                templateDto,
                idFilter
        );
        templateList.stream().forEach(bean -> {
            bean.setIsAuthorize((bean.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()) && bean.getTenantId().equals(LoginHelper.getLoginUser().getTenantId())) ? 0 : 1);
        });
        return templateList;
    }

    /**
     * 来自平台的分享
     *
     * @param id
     */
    public void shareTemplateByPlatform(Long id) {
        TemplateProject templateProject = templateProjectDao.selectById(id);
        if (templateProject == null) {
            throw new BusinessException("只能分享该工程之内未分享的模板");
        }

        //复制templateProject属性到template
        Template template = new Template();
        BeanUtil.copyProperties(templateProject, template, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true).setIgnoreProperties("id"));
        checkUnique(template.getName());
//        template.setGroupId(Long.valueOf(0));
        template.setFromWhere(TemplateFromWhere.ConstructedByPlatform.getNumber());
        template.setStatus(TemplateStatus.Examining.getNumber());
        template.setTenantId(LoginHelper.getLoginUser().getTenantId());
        template.setCreateBy(LoginHelper.getLoginUser().getUserName());
        template.setCreateTime(new Date());
        save(template);
        List<TemplateNode> templateNodes = templateNodeService.lambdaQuery().eq(TemplateNode::getTemplateId, id).list();
        templateNodes = templateNodes.stream().map(item -> {
            item.setId(null);
            item.setTemplateId(template.getId());
            return item;
        }).collect(Collectors.toList());
        templateNodeService.saveBatch(templateNodes);
        relationService.saveAsRootGroup(template.getId());
    }


    /**
     * 删除工程内模板
     *
     * @param id
     * @param projectId
     * @return
     */
    public boolean deleteTemplate(Long id, Long projectId) {
        relationService.remove(
                new LambdaQueryWrapper<TemplateGroupRelation>()
                        .eq(TemplateGroupRelation::getTemplateId, id)
        );
        return templateProjectDao.deleteById(id) == 0 ? false : true;
    }

    public JsonResult receiveFromPlatformForTemplateProject(TemplateProjectDto templateProjectDto) {

        if (templateProjectDto.getOutput() == "[]" || templateProjectDto.getInput() == "[]" || templateProjectDto.getOutput() == "{}" || templateProjectDto.getInput() == "{}")
            throw new BusinessException("output/input 不能为空数组或空对象");

        TemplateProject templateProject = new TemplateProject();

        /**
         * copy dto
         */
        BeanUtil.copyProperties(templateProjectDto, templateProject, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
        /**
         * fill Template
         */
        Long snowId = IdUtil.getSnowId();
        templateProject
                .setModelProjectId(templateProjectDto.getModelProjectId())
                .setTypeDesc(TemplateType.getDescription(templateProjectDto.getType()))
                .setStatus(TemplateStatus.Examining.getNumber())
                .setIsMainFlowTemplate(0)
                .setId(snowId);

        saveNode(templateProjectDto.getNodeType(), templateProject.getId());

        templateProjectDao.insert(templateProject);
        return JsonResult.ok("传入成功");
    }

    public JsonResult receiveFromPlatformForTemplateManagement(TemplateDto templateDto) {

        if (templateDto.getOutput() == "[]" || templateDto.getInput() == "[]" || templateDto.getOutput() == "{}" || templateDto.getInput() == "{}")
            throw new BusinessException("output/input 不能为空数组或空对象");

        Template template = new Template();

        /**
         * copy dto
         */
        BeanUtil.copyProperties(templateDto, template, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
        /**
         * fill Template
         */
        Long snowId = IdUtil.getSnowId();
        template
                .setTypeDesc(TemplateType.getDescription(templateDto.getType()))
                .setStatus(TemplateStatus.Examined.getNumber())
                .setFromWhere(TemplateFromWhere.ConstructedByPlatform.getNumber())
//                .setGroupId(Long.valueOf(0))
                .setId(snowId);

        saveNode(templateDto.getNodeType(), template.getId());
        checkUnique(template.getName());
        save(template);
        relationService.saveAsRootGroup(template.getId());
        return JsonResult.ok("传入成功");
    }

    public JsonResult importFromOuter(TemplateDto templateDtoFromWeb, MultipartFile file) {
        /**
         * check .json
         */
        if (!StringUtils.endsWith(file.getOriginalFilename(), ".json")) {
            throw new BusinessException("文件不是JSON文件");
        }
        /**
         * check empty
         */
        if (templateDtoFromWeb.getType() == null && StringUtils.isBlank(templateDtoFromWeb.getName())) {
            throw new BusinessException("必须传入类型以及名字");
        }

        Template template = new Template();
        TemplateDto templateDtoFromFile;
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            templateDtoFromFile = JSONObject.parseObject(IOUtils.toString(inputStream, StandardCharsets.UTF_8)).toJavaObject(TemplateDto.class);
        } catch (Exception e) {
            throw new BusinessException("无法解析json数据，可能存在的原因“非标准json格式、文件被加密等”");
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                throw new BusinessException(e.getMessage());
            }
        }

        if (CollectionUtils.isEmpty(templateDtoFromFile.getNodeType()) || StringUtils.isBlank(templateDtoFromFile.getContent())) {
            throw new BusinessException("传入的JSON与模板所需字段不匹配,缺少NodeType或Content");
        }

        // 主流程没有输入输出，所以只判断子流程
        if (templateDtoFromWeb.getIsMainFlowTemplate() == 0 && (templateDtoFromFile.getInput() == null || templateDtoFromFile.getOutput() == null)) {
            throw new BusinessException("没有input或output属性内容");
        }
        /**
         * fill template
         */
        Long snowId = IdUtil.getSnowId();
        template.setContent(templateDtoFromFile.getContent())
                .setFromWhere(TemplateFromWhere.LoadFromOuter.getNumber())
                .setStatus(TemplateStatus.Examining.getNumber())
//                .setGroupId(templateDtoFromWeb.getGroupId() == null ? Long.valueOf(0) : templateDtoFromWeb.getGroupId())
                .setTypeDesc(TemplateType.getDescription(templateDtoFromWeb.getType()))
                .setOutput(templateDtoFromFile.getOutput())
                .setInput(templateDtoFromFile.getInput())
                .setId(snowId);

        /**
         * 向关系表内存储内容
         */
        if (templateDtoFromWeb.getGroupId() == null) {
            relationService.saveAsRootGroup(snowId);
        } else {
            relationService.saveANewGroupRelation(snowId, templateDtoFromWeb.getGroupId());
        }

        /**
         * copy dto
         */
        BeanUtil.copyProperties(templateDtoFromFile, template, CopyOptions.create()
                .setIgnoreNullValue(true)
                .setIgnoreError(true)
        );
        BeanUtil.copyProperties(templateDtoFromWeb, template, CopyOptions.create()
                .setIgnoreNullValue(true)
                .setIgnoreError(true)
                .setIgnoreProperties(
                        "id",
                        "groupId",
                        "status",
                        "content",
                        "nodeType"
                )
        );

        saveNode(templateDtoFromFile.getNodeType(), snowId);
        checkUnique(template.getName());
        save(template);
        return JsonResult.ok("上传成功");
    }

    private void saveNode(List<TemplateNodeDto> nodeTypeList, Long templateId) {
        if (!ListUtil.isEmpty(nodeTypeList)) {
            ArrayList<TemplateNode> nodeInsertList = new ArrayList<>();
            for (TemplateNodeDto nodeDto : nodeTypeList) {
                TemplateNode templateNode = new TemplateNode();
                /**
                 * copy dto
                 */
                BeanUtil.copyProperties(nodeDto, templateNode, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true).setIgnoreProperties("id"));
                /**
                 * fill template node
                 */
                templateNode.setOrderId(nodeDto.getId())
                        .setTemplateId(templateId)
                        .setId(IdUtil.getSnowId());

                nodeInsertList.add(templateNode);
            }
            templateNodeService.saveBatch(nodeInsertList);
        }
    }


    public String update(@RequestBody TemplateDto templateDto) {
        Template template = new Template();
        BeanUtil.copyProperties(templateDto, template,
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setIgnoreError(true)
                        /**
                         * 网页端不可修改字段，需要时修改
                         */
                        .setIgnoreProperties(
                                "content",
                                "groupId",
                                "output",
                                "input",
                                "modeType"
                        ));

        template.setId(templateDto.getId());
        if (templateDto.getType() != null) {
            template.setTypeDesc(TemplateType.getDescription(templateDto.getType()));
        }
        SysUser sysUser = LoginHelper.getLoginUser();
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(sysUser.getId());
        int sameTemplateCount = templateDao.countByTemplateName(sysUser, userWorkGroupIds, template.getName(), template.getId());
        if (sameTemplateCount > 0) {
            return JsonResult.fail("已经存在相同的模板名称");
        }
        boolean updated = updateById(template);
        if (updated) {
            return JsonResult.success();
        } else {
            return JsonResult.fail("修改失败");
        }
    }

    public String editStatus(StatusChangeDto statusChangeDto) {
        if (count(
                new LambdaQueryWrapper<Template>()
                        .eq(Template::getId, statusChangeDto.getId())
        ) == 0) {
            throw new BusinessException("传入的ID查询不到对应模板");
        } else if (
                !TemplateStatus.CheckContain(statusChangeDto.getStatus())
        ) {
            throw new BusinessException("传入的Status查询不到对应的值");
        }

        /**
         * 去除审核意见不能为空的限制
         */
//        if(StringUtils.isBlank(statusChangeDto.getOpinion())) throw new BusinessException("审核意见不能为空");

        update(
                new UpdateWrapper<Template>()
                        .eq("id", statusChangeDto.getId())
                        .set("status", statusChangeDto.getStatus())
        );

        TemplateOpinion one = templateOpinionService.getOne(
                new LambdaQueryWrapper<TemplateOpinion>().eq(TemplateOpinion::getTemplateId, statusChangeDto.getId())
                        .orderByDesc(TemplateOpinion::getVersion)
                        .last("limit 1")
        );
        Integer verison = 1;
        if (one != null) {
            verison = one.getVersion() + 1;
        }
        TemplateOpinion templateOpinion = new TemplateOpinion();
        BeanUtil.copyProperties(statusChangeDto, templateOpinion,
                CopyOptions.create()
                        .setIgnoreProperties(
                                "id"
                        ));
        templateOpinion.setVersion(verison);
        templateOpinion.setTemplateId(statusChangeDto.getId());
        templateOpinionService.save(templateOpinion);

        return JsonResult.success("修改成功");
    }

    public String editGroupLevel(TemplateGroup templateGroup) {
        if (templateGroup.getId() != null && templateGroup.getId().equals(Long.valueOf(0))) {
            return JsonResult.fail("GroupId不能为0");
        }
        if (templateGroup.getParentId().equals(Long.valueOf(0))) {
            templateGroup.setLevel(1);
        } else {
            Integer level = templateGroupService.getById(templateGroup.getParentId()).getLevel();
            templateGroup.setLevel(level + 1);
        }
        List<TemplateGroup> recursionList = new ArrayList<>();
        recursionList.add(templateGroup);
        if (templateGroup.getId() == null) {
            templateGroup.setCreateBy(LoginHelper.getLoginUser().getUserName());
            templateGroup.setTenantId(LoginHelper.getLoginUser().getTenantId());
        } else {
            recursionList = recursionGroup(recursionList,
                    (child, parent) -> {
                        child.setLevel(parent.getLevel() + 1);
                        return child;
                    }
            );
        }
        boolean save = templateGroupService.saveOrUpdateBatch(recursionList);
        if (save) {
            return JsonResult.success("修改成功");
        } else {
            return JsonResult.fail("修改失败");
        }
    }

    public String editTemplateGroupName(RenameDto renameDto) {
        TemplateGroup one = templateGroupService.getOne(
                new LambdaQueryWrapper<TemplateGroup>().eq(TemplateGroup::getName, renameDto.getName())
        );
        one.setName(renameDto.getNewName());
        templateGroupService.updateById(one);
        return JsonResult.success("修改成功");
    }

    public String editGroupLevel(Long id, Long parentId) {
        /**
         * 去掉移动文件夹功能，保留代码
         */
//        if (nodeType.equals(TemplateTree.TEMPLATE_TYPE_GROUP)){
//            if (
//                    templateGroupService.count(
//                            new LambdaQueryWrapper<TemplateGroup>()
//                                    .eq(TemplateGroup::getId, id)
//                    ) == 0
//                            ||
//                            templateGroupService.count(
//                                    new LambdaQueryWrapper<TemplateGroup>()
//                                            .eq(TemplateGroup::getId, parentId)
//                            ) == 0
//            ) throw new BusinessException("传入的Id未找到对应的文件夹数据");
//
//            TemplateGroup one = templateGroupService.getOne(
//                    new LambdaQueryWrapper<TemplateGroup>()
//                            .eq(TemplateGroup::getId, id)
//            );
//
//            TemplateGroup parentOne = templateGroupService.getOne(
//                    new LambdaQueryWrapper<TemplateGroup>()
//                            .eq(TemplateGroup::getId, parentId)
//            );
//
//            one.setParentId(parentId);
//            one.setLevel(parentOne.getLevel()+1);
//            List<TemplateGroup> recursionList = new ArrayList<>();
//            recursionList.add(one);
//            recursionList = recursionGroup(recursionList,
//                    (child,parent) ->{
//                        child.setLevel(parent.getLevel()+1);
//                        return child;
//                    }
//            );
//
//            boolean save = templateGroupService.saveOrUpdateBatch(recursionList);
//            if (save) {
//                return JsonResult.success("修改成功");
//            } else {
//                return JsonResult.fail("修改失败");
//            }
//
//        } else if (nodeType.equals(TemplateTree.TEMPLATE_TYPE)) {
//        }
//        else throw new BusinessException("需要传入合适作用域的NodeType");
        if (
                (count(
                        new LambdaQueryWrapper<Template>()
                                .eq(Template::getId, id)) == 0
                        ||
                        templateGroupService.count(
                                new LambdaQueryWrapper<TemplateGroup>()
                                        .eq(TemplateGroup::getId, parentId)) == 0
                )
                        &&
                        parentId != 0l
        ) {
            throw new BusinessException("传入的id没有找到对应的模板数据或传入的parentId没有");
        }
        boolean update = relationService.changeTemplateBelong(id, parentId);
        if (update) {
            return JsonResult.success("修改成功");
        } else {
            return JsonResult.fail("修改失败");
        }
    }

    private TemplateTree recursionTree(TemplateTree parentNode, Boolean listGroupOnly) {
        if (parentNode.getChildren() == null) parentNode.setChildren(new ArrayList<>());

        LambdaQueryWrapper<TemplateGroup> wrapper = new LambdaQueryWrapper<TemplateGroup>()
                .eq(TemplateGroup::getParentId, parentNode.getId())
                //左侧模板管理查询该租户下所有模板
                .eq(TemplateGroup::getCreateBy, LoginHelper.getLoginUser().getUserName())
                .eq(TemplateGroup::getTenantId, LoginHelper.getLoginUser().getTenantId());
        List<TemplateGroup> groupList = templateGroupService.list(wrapper);
        for (TemplateGroup group : groupList) {
            TemplateTree tree = new TemplateTree().setNodeType(TemplateTree.TEMPLATE_TYPE_GROUP);
            BeanUtil.copyProperties(group, tree, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
            parentNode.getChildren().add(tree);
            recursionTree(tree, listGroupOnly);
        }

        if (!listGroupOnly) {
            List<Long> templatesByGroupId = relationService.getTemplateIdsByGroupId(parentNode.getId());
            templatesByGroupId.forEach(templateId -> {
                List<TemplateTree> children = parentNode.getChildren();
                Template template = getById(templateId);
                boolean flag = true;
                for (int i = 0; i < children.size(); i++) {
                    if (Objects.equals(template.getId(), children.get(i).getId())) {
                        flag = false;
                    }
                }
                if (flag) {
                    TemplateTree tree = new TemplateTree();
                    tree.setNodeType(TemplateTree.TEMPLATE_TYPE);
                    tree.setId(template.getId());
                    tree.setName(template.getName());
                    tree.setParentId(parentNode.getParentId());
                    tree.setLevel(parentNode.getLevel());
                    tree.setCreateBy(template.getCreateBy());
                    tree.setTenantId(template.getTenantId());
                    parentNode.getChildren().add(tree);
                }
            });
        }

        parentNode.setChildrenCount(parentNode.getChildren().size());
        return parentNode;
    }

    private Set<Long> recursionUpper(Set<Long> idSet, Long id) {
        TemplateGroup child = templateGroupService.getById(id);
        TemplateGroup parent = templateGroupService.getOne(
                new LambdaQueryWrapper<TemplateGroup>().eq(
                        TemplateGroup::getId, child.getParentId()
                )
        );
        if (parent != null) {
            idSet.add(parent.getId());
            if (parent.getParentId() != 0) {
                recursionUpper(idSet, parent.getId());
            }
        }
        return idSet;
    }

    private List<TemplateGroup> recursionGroup(
            List<TemplateGroup> parentList,
            TemplateGroupTransformExpression transformExpression
    ) {
        ArrayList<TemplateGroup> mixList = new ArrayList<>();
        for (TemplateGroup groupParent : parentList) {
            List<TemplateGroup> childrenList = templateGroupService.list(
                    new LambdaQueryWrapper<TemplateGroup>()
                            .eq(TemplateGroup::getParentId, groupParent.getId())
            );
            for (TemplateGroup groupChild : childrenList) {
                groupChild = transformExpression.transform(groupChild, groupParent);
            }
            mixList.addAll(childrenList);
        }

        if (!ListUtil.isEmpty(mixList)) {
            parentList.addAll(recursionGroup(mixList, transformExpression));
            return parentList;
        } else {
            return parentList;
        }
    }

    public String deleteTemplate(Long id) {
        try {
            Template one = getOne(
                    new LambdaQueryWrapper<Template>().eq(Template::getId, id)
            );
//            if (!(one.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()) && one.getTenantId().equals(LoginHelper.getLoginUser().getTenantId()))) throw new BusinessException("不能删除公共授权或其他用户授权过来的文件");
            boolean remove = remove(
                    new LambdaQueryWrapper<Template>().eq(Template::getId, id)
            );
            boolean removeNode = templateNodeService.remove(
                    new LambdaQueryWrapper<TemplateNode>().eq(TemplateNode::getTemplateId, id)
            );
            LambdaQueryWrapper<Authorization> queryWrapper = new LambdaQueryWrapper();
            queryWrapper.eq(Authorization::getTenantId, LoginHelper.getTenantId());
            queryWrapper.eq(Authorization::getObjectId, id);
            List<Authorization> list = authorizationDao.selectList(queryWrapper);
            for (Authorization auth : list) {
                authorizationDao.removeDetail(auth.getId());
                authorizationDao.removeAuthorization(auth.getId());
            }
            boolean removeRelation = relationService.remove(
                    new LambdaQueryWrapper<TemplateGroupRelation>()
                            .eq(TemplateGroupRelation::getTemplateId, id)
            );
            if (remove && removeNode && removeRelation) {
                return JsonResult.success();
            } else {
                return JsonResult.fail();
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    public String deleteGroup(Long id) {
        TemplateGroup byId = templateGroupService.getById(id);
        List<TemplateGroup> recursionlList = new ArrayList<>();
        recursionlList.add(byId);
        recursionlList = recursionGroup(recursionlList,
                (child, parent) -> {
                    return child;
                });
        List<Long> deleteIds = recursionlList
                .stream()
                .map(TemplateGroup::getId)
                .collect(Collectors.toList());

//        List<Long> deleteTemplateIds = new ArrayList<>();
        if (relationService.checkContainAuthorization(deleteIds)) {
            throw new BusinessException("删除的文件夹中包含公共授权，其他用户授权的内容");
        } else {
            /**
             * 删除文件夹下的全部模板
             */
            List<Long> templateIds = relationService.getTemplateIdsByGroupIds(deleteIds);
            if (CollectionUtils.isNotEmpty(templateIds)) {
                removeByIds(templateIds);
                /**
                 * 删除所有授权表内相关内容
                 */
                LambdaQueryWrapper<Authorization> queryWrapper = new LambdaQueryWrapper();
                queryWrapper.eq(Authorization::getTenantId, LoginHelper.getTenantId());
                queryWrapper.in(Authorization::getObjectId, templateIds);
                List<Authorization> authList = authorizationDao.selectList(queryWrapper);
                for (Authorization auth : authList) {
                    authorizationDao.removeDetail(auth.getId());
                    authorizationDao.removeAuthorization(auth.getId());
                }
            }

            /**
             * 删除所有文件夹Relation内容
             */
            for (Long deleteId : deleteIds) {
                relationService.remove(
                        new LambdaQueryWrapper<TemplateGroupRelation>()
                                .eq(TemplateGroupRelation::getTemplateGroupId, deleteId)
                );
            }

            /**
             * 删除所有文件夹
             */
            templateGroupService.removeByIds(deleteIds);
        }
        return JsonResult.success("删除成功");
    }

    public void downloadTemplateInfo(String id, HttpServletResponse response) {
        Template template = getById(id);
        List<TemplateNode> list = templateNodeService.list(
                new LambdaQueryWrapper<TemplateNode>()
                        .eq(TemplateNode::getTemplateId, id)
        );
        ArrayList<TemplateNodeDto> nodeDtoList = new ArrayList<>();
        for (TemplateNode node : list) {
            TemplateNodeDto nodeDto = new TemplateNodeDto();
            BeanUtil.copyProperties(node, nodeDto, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true));
            nodeDto.setId(node.getOrderId());
            nodeDtoList.add(nodeDto);
        }
        JSONArray nodeTypeList = JSONArray.parseArray(JSON.toJSONString(nodeDtoList));
        JSONObject resultJsonObject = new JSONObject();
        /**
         * 忽略param参数
         */
        resultJsonObject.put("content", template.getContent());
        resultJsonObject.put("nodeType", nodeTypeList);
        resultJsonObject.put("output", template.getOutput());
        resultJsonObject.put("input", template.getInput());

        FileUtil.downLoadByStream(response,
                new ByteArrayInputStream(resultJsonObject.toJSONString().getBytes(StandardCharsets.UTF_8)), "template_" + RandomStringUtils.random(8, true, true) + ".json");

    }

    public JsonResult getOne(String id) {
        Long templateId = Long.valueOf(id);
        Template template = getById(templateId);
        //查询授权范围
        List<ModelAuthorizeRangeDTO> modelAuthorizeRangeDTOList = new ArrayList<>();
        Authorization authorization = authorizationService.getOne(Wrappers.<Authorization>lambdaQuery().eq(Authorization::getObjectId, templateId)
                .eq(Authorization::getTenantId, LoginHelper.getTenantId()));
        if (authorization != null) {
            if (authorization.getIsPublic()) {
                modelAuthorizeRangeDTOList.add(ModelAuthorizeRangeDTO.builder()
                        .type(-1)
                        .name("公共授权")
                        .id(0L).build());
            } else {
                List<AuthorizationDetailVO> authorizationDetailVOList = authorizationDetailDao.selectListByObjectTenantId(templateId, LoginHelper.getTenantId());
                if (CollectionUtils.isNotEmpty(authorizationDetailVOList)) {
                    List<Long> userIdList = new ArrayList<>();
                    List<Long> orgIdList = new ArrayList<>();
                    List<Long> groupIdList = new ArrayList<>();
                    List<Long> roleIdList = new ArrayList<>();
                    for (AuthorizationDetailVO authorizationDetailVO : authorizationDetailVOList) {
                        if (authorizationDetailVO.getOrgId() != null) {
                            orgIdList.add(authorizationDetailVO.getOrgId());
                        }
                        if (authorizationDetailVO.getUserId() != null) {
                            userIdList.add(authorizationDetailVO.getUserId());
                        }
                        if (authorizationDetailVO.getGroupId() != null) {
                            groupIdList.add(authorizationDetailVO.getGroupId());
                        }
                        if (authorizationDetailVO.getRoleId() != null) {
                            roleIdList.add(authorizationDetailVO.getRoleId());
                        }
                    }
                    if (CollectionUtils.isNotEmpty(orgIdList)) {
                        modelAuthorizeRangeDTOList.addAll(modeldao.getByOrgIdList(orgIdList));
                    }
                    if (CollectionUtils.isNotEmpty(userIdList)) {
                        modelAuthorizeRangeDTOList.addAll(modeldao.getByUserIdList(userIdList));
                    }
                    if (CollectionUtils.isNotEmpty(groupIdList)) {
                        modelAuthorizeRangeDTOList.addAll(modeldao.getByGroupIdList(groupIdList));
                    }
                    if (CollectionUtils.isNotEmpty(roleIdList)) {
                        modelAuthorizeRangeDTOList.addAll(modeldao.getByRoleIdList(roleIdList));
                    }
                }
            }
        }
        //模型是否来自授权，0：否，1：是
        template.setIsAuthorize(template.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()) && template.getTenantId().equals(LoginHelper.getLoginUser().getTenantId()) ? 0 : 1);
        template.setTemplateAuthorizationRangeList(modelAuthorizeRangeDTOList);

        return JsonResult.ok(
                template
        );
    }

    private Set<Long> getAllIdsByRecursion(Set<Long> idSet, Long nodeId) {
        List<TemplateGroup> list = templateGroupService.list(new LambdaQueryWrapper<TemplateGroup>().eq(TemplateGroup::getParentId, nodeId));
        Set<Long> collect = list.stream().map(TemplateGroup::getId).collect(Collectors.toSet());
        idSet.addAll(collect);
        for (Long id : collect) {
            getAllIdsByRecursion(idSet, id);
        }
        return idSet;
    }

    public JsonResult getTree() {
        /**
         * 设置根节点
         */
        TemplateTree rootNode = new TemplateTree();
        rootNode.setId(Long.valueOf(0));
        rootNode.setName("模板管理");
        rootNode.setLevel(0);
        rootNode.setNodeType(2);
        rootNode.setChildren(new ArrayList<>());
        // 在此处将所有的被授权模板加到里面
        //List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(LoginHelper.getUserId());
        List<Template> templates = templateDao.listAll(LoginHelper.getTenantId());
        for (int i = 0; i < templates.size(); i++) {
            Template template = templates.get(i);
            TemplateTree tree = new TemplateTree();
            tree.setNodeType(TemplateTree.TEMPLATE_TYPE);
            tree.setId(template.getId());
            tree.setName(template.getName());
            tree.setParentId(0L);
            tree.setLevel(0);
            tree.setCreateBy(template.getCreateBy());
            tree.setTenantId(template.getTenantId());
            rootNode.getChildren().add(tree);
        }
        try {
            //代码设计子文件夹的节点没有父id导致没有办法在第一次查询时判断是否是子节点，需要二次判断
            rootNode = recursionTree(rootNode, false);
            removeDuplicateNodes(rootNode);
            return JsonResult.ok(rootNode);
        } catch (Exception e) {
            log.error("getTree error", e);
            throw new BusinessException(e.getMessage());
        }
    }

    private static void removeDuplicateNodes(TemplateTree root) {
        if (root == null || root.getChildren() == null) {
            return;
        }
        // 获取 id=0 的直接子节点集合
        List<TemplateTree> level0Children = root.getChildren();
        // 保存 id=0 的直接子节点的 id 集合
        Set<Long> directChildIds = level0Children.stream()
                .map(TemplateTree::getId)
                .collect(Collectors.toSet());
        // 查找重复的 id
        Set<Long> duplicateIds = new HashSet<>();
        for (TemplateTree child : level0Children) {
            if (child.getChildren() != null) {
                findDuplicateIds(child.getChildren(), directChildIds, duplicateIds);
            }
        }
        if (CollectionUtils.isNotEmpty(duplicateIds)) {
            level0Children.removeIf(child -> duplicateIds.contains(child.getId()));
        }
    }

    /**
     * 递归检查 children 中的节点是否有与 directChildIds 重复的 id
     */
    private static void findDuplicateIds(List<TemplateTree> children, Set<Long> directChildIds, Set<Long> duplicateIds) {
        for (TemplateTree child : children) {
            // 如果当前节点的 id 在直接子节点的 id 集合中，记录为重复
            if (directChildIds.contains(child.getId())) {
                duplicateIds.add(child.getId());
            }
            // 如果当前节点还有子节点，继续递归
            if (child.getChildren() != null) {
                findDuplicateIds(child.getChildren(), directChildIds, duplicateIds);
            }
        }
    }

    public JsonResult getTreeContainGroupOnly() {
        /**
         * 设置根节点
         */
        TemplateTree rootNode = new TemplateTree();
        rootNode.setId(Long.valueOf(0));
        rootNode.setName("模板管理");
        rootNode.setLevel(0);
        rootNode.setNodeType(2);
        rootNode = recursionTree(rootNode, true);
        /**
         *
         */
        return JsonResult.ok(rootNode);
    }

    public JsonResult resetAllData() {
        try {
            List<Template> list = listByUser();
            List<TemplateGroupRelation> relations = new ArrayList<>();
            for (Template template : list) {
                TemplateGroupRelation templateGroupRelation = new TemplateGroupRelation();
                templateGroupRelation.setCreateBy(LoginHelper.getLoginUser().getUserName());
                templateGroupRelation.setUpdateBy(LoginHelper.getLoginUser().getUserName());
                templateGroupRelation.setTenantId(LoginHelper.getTenantId());
                templateGroupRelation.setCreateTime(new Date());
                templateGroupRelation.setUpdateTime(new Date());
                templateGroupRelation.setTemplateGroupId(0l);
                templateGroupRelation.setTemplateId(template.getId());
                relations.add(templateGroupRelation);
            }
            boolean b = relationService.saveOrUpdateBatch(relations);
            return JsonResult.ok(b);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    private void checkUnique(String name) {
        long count = count(
                new LambdaQueryWrapper<Template>()
                        .eq(Template::getName, name)
                        .eq(Template::getTenantId, LoginHelper.getLoginUser().getTenantId())
        );

        if (count != 0) throw new BusinessException("该用户创建的模板内，已经有该名称存在");
    }

    public JsonResult receiveFromPlatformForMainFlowTemplate(TemplateDto templateDto) {
        JSONObject jsonObject = remoteAppService.queryFlowContentByAppid(templateDto.getAppId());
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "流程内容获取失败, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONObject dataObject = jsonObject.getJSONObject(JsonResult.TAGDATA);
        TemplateDto templateDtoRes = dataObject.toJavaObject(TemplateDto.class);

        String username = LoginHelper.getUsername();
        Long tenantId = LoginHelper.getTenantId();
        Long snowId = IdUtil.getSnowId();

        Template template = new Template();
        BeanUtil.copyProperties(templateDtoRes, template, CopyOptions.create().setIgnoreNullValue(true).setIgnoreError(true).setIgnoreProperties("id"));
        template.setName(templateDto.getName());
        template.setType(templateDto.getType());
        template.setTypeDesc(TemplateType.getDescription(templateDto.getType()));
        template.setCreateBy(username);
        template.setTenantId(tenantId);
        template.setIsMainFlowTemplate(1);
        template.setFromWhere(TemplateFromWhere.ConstructedByPlatform.getNumber());
        template.setStatus(TemplateStatus.Examined.getNumber());
        template.setDescription(templateDto.getDescription());
        template.setId(snowId);

        saveNode(templateDtoRes.getNodeType(), template.getId());

        templateDao.insert(template);
        relationService.saveAsRootGroup(template.getId());
        return JsonResult.ok("传入成功");
    }
}


@FunctionalInterface
interface TemplateGroupTransformExpression {
    TemplateGroup transform(TemplateGroup groupChild, TemplateGroup groupParent);
}
