package com.ikas.ai.resourcecenter.module.template.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateFromWhere;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateStatus;
import com.ikas.ai.resourcecenter.module.template.enums.TemplateType;
import com.ikas.ai.resourcecenter.module.template.model.Template;
import com.ikas.ai.resourcecenter.module.template.model.TemplateGroup;
import com.ikas.ai.resourcecenter.module.template.model.dto.*;
import com.ikas.ai.resourcecenter.module.template.service.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author li.hexian
 * @Description 模板相关控制类
 * @menu 资源中心-模板管理
 */
@RestController
@RequestMapping("/template")
public class TemplateController {

    @Resource
    TemplateService templateService;
    @Resource
    TemplateProjectService templateProjectService;
    @Resource
    TemplateNodeService templateNodeService;
    @Resource
    TemplateGroupService templateGroupService;
    @Resource
    AuthorizationService authorizationService;
    @Resource
    TemplateOpinionService templateOpinionService;
    @Resource
    AuthorizationDao authorizationDao;

    /**
     * page query 分页条件查询
     * @param templateDto
     * @return
     */
    @GetMapping("/page")
    @SaCheckPermission(value = "template:manage:list")
    public JsonResult pageQuery(TemplateDto templateDto){
        try {
            List<Template> templateList = templateService.pageQuery(templateDto);
            List<Template> templatePageList = templateList.stream()
                    .sorted(Comparator.comparing(Template::getCreateTime).reversed())
                    .skip((templateDto.getPage() - 1L) * templateDto.getSize()).limit(templateDto.getSize())
                    .collect(Collectors.toList());
            long size = templateList.size();
            return JsonResult.ok(PageUtil.customPageInfo(templateDto.getPage(), templateDto.getSize(), templatePageList, size));
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 获取模板类型属性
     * @return
     */
    @GetMapping("/listTemplateTypes")
    public JsonResult listTemplateTypes(){
        return JsonResult.ok(TemplateType.getTemplateTypes());
    }

    /**
     * 获取模板状态属性
     * @return
     */
    @GetMapping("/listTemplateStatus")
    public JsonResult listTemplateStatus(){
        return JsonResult.ok(TemplateStatus.getTemplateStatus());
    }

    /**
     * 获取模板来源属性
     * @return
     */
    @GetMapping("/listTemplateFrom")
    public JsonResult listTemplateFrom(){
        return JsonResult.ok(TemplateFromWhere.getTemplateFroms());
    }

    /**
     * 进行工程模板跨服务导入的接口
     * @param templateProjectDto 模板VO
     * @return
     */
    @PutMapping("/receiveFromPlatformForTemplateProject")
    @Transactional
    public JsonResult receiveFromPlatformForTemplateProject(@RequestBody TemplateProjectDto templateProjectDto){
        return templateService.receiveFromPlatformForTemplateProject(templateProjectDto);
    }

    /**
     * 进行外部web http 导入模板管理的接口
     * @param templateDto
     * @return
     */
    @PutMapping("/receiveFromPlatformForTemplateManagement")
    @Transactional
    public JsonResult receiveFromPlatformForTemplateManagement(@RequestBody TemplateDto templateDto){
        return templateService.receiveFromPlatformForTemplateManagement(templateDto);
    }

    /**
     * 应用管理--发布主流程模板
     * @param templateDto
     * @return
     */
    @PostMapping("/receiveFromPlatformForMainFlowTemplate")
    @Transactional
    public JsonResult receiveFromPlatformForMainFlowTemplate(@RequestBody TemplateDto templateDto){
        return templateService.receiveFromPlatformForMainFlowTemplate(templateDto);
    }

    /**
     * 提供开放给其他平台的分享
     *
     * @param id
     * @return
     */
    @PostMapping("/shareFromPlatform/{id}")
    @Transactional
    public JsonResult shareFromPlatform(@PathVariable("id") Long id){
        templateService.shareTemplateByPlatform(id);
        return JsonResult.ok();
    }

    /**
     * 提供从外部导入文件的接口
     * @param file 要求为JSON文件
     * @return
     * @throws IOException
     */
    @PostMapping("/importFromOuter")
    @Transactional
    @SaCheckPermission(value = "template:manage:import")
    public JsonResult importFromOuter( TemplateDto templateDtoFromWeb,@RequestParam("file") MultipartFile file) {
        try {
            return templateService.importFromOuter(templateDtoFromWeb,file);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * update template
     * 仅仅提供template元数据修改
     * @param templateDto 模板数据VO
     * @return
     */
    @PostMapping("/edit")
    @SaCheckPermission(value = "template:manage:update")
    public String update(@RequestBody TemplateDto templateDto){
        return templateService.update(templateDto);
    }


    /**
     * change status 修改模板状态
     * @param statusChangeDto opinion为意见，id为模板ID，status为状态
     * @return
     */
    @PostMapping(value = "/edit/status")
    @Transactional
    public String editStatus(@RequestBody StatusChangeDto statusChangeDto){
        return templateService.editStatus(statusChangeDto);
    }


    /**
     * edit/put group 添加/修改文件夹
     * 根据Template的保存方法，根目录的groupId为0,Level为后端自动填充
     * check level
     * distinguish isDir
     * @return
     */
    @PutMapping("/edit/group/templateGroup")
    public String editGroupLevel(@RequestBody TemplateGroup templateGroup){
        return templateService.editGroupLevel(templateGroup);
    }

    /**
     * 修改模板文件夹名字
     * @return
     */
    @PostMapping("/edit/group/name")
    public String editTemplateGroupName(@RequestBody RenameDto renameDto){
        return templateService.editTemplateGroupName(renameDto);
    }

    /**
     * 修改文件夹或模板的层级
     * @return
     */
    @PostMapping("/edit/group/level")
    public String editGroupLevel(@RequestBody TemplateUpdateDto templateUpdateDto){
        try {
            if (templateUpdateDto.getParentId()==null){
                templateUpdateDto.setParentId(0l);
            }
            return templateService.editGroupLevel(templateUpdateDto.getId(), templateUpdateDto.getParentId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * delete Template 删除模板
     * @param id 模板ID
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Transactional
    @SaCheckPermission(value = "template:manage:delete")
    public String deleteTemplate (@PathVariable("id") Long id){
       return templateService.deleteTemplate(id);
    }

    /**
     * 删除工程自定义模板
     *
     * @param id
     * @return
     */
    @DeleteMapping("/deleteProjectComponent/{modelProjectId}/{id}")
    public JsonResult deleteTemplate (@PathVariable("id") Long id, @PathVariable("modelProjectId") Long modelProjectId) {
        return JsonResult.ok(templateService.deleteTemplate(id, modelProjectId));
    }

    /**
     * delete Group 删除文件夹
     * @param id 文件及ID
     * @return
     */
    @DeleteMapping("/delete/group/{id}")
    @Transactional
    public String deleteGroup(@PathVariable("id")Long id){
      return templateService.deleteGroup(id);
    }


    /**
     * download template info json 下载模板信息JSON文件
     * @param id 模板ID
     * @param response 请忽略
     * @return json文件
     * @throws Exception
     */
    @GetMapping("/downloadTemplateInfo/{id}")
    @Transactional
    @SaCheckPermission(value = "template:manage:export")
    public void downloadTemplateInfo(@PathVariable("id") String id, HttpServletResponse response) {
        templateService.downloadTemplateInfo(id,response);
    }

    /**
     * 根据工程id获取可以使用模板
     *
     * @param modelProjectId
     * @return
     */
    @GetMapping("/getAllTemplate/{modelProjectId}")
    @SaCheckPermission(value = "model:center")
    public JsonResult getAllTemplate(@PathVariable(name = "modelProjectId") Long modelProjectId){
        return JsonResult.ok(templateProjectService.listByModelProjectId(modelProjectId));
    }

    /**
     * get one 获取单个模板
     * @param id
     * @return
     */
    @GetMapping("/getOne/{id}")
    public JsonResult getOne(@PathVariable("id") String id){
        return templateService.getOne(id);
    }

    /**
     * list tree 获得树状图
     * @return
     */
    @GetMapping("/getTree")
    @Transactional
    public JsonResult getTree(){
        return templateService.getTree();
    }

    @GetMapping("/getTreeContainGroupOnly")
    @Transactional
    public JsonResult getTreeContainGroupOnly(){
        return templateService.getTreeContainGroupOnly();
    }

    @GetMapping("/resetAllData")
    public JsonResult resetAllData(){
        return templateService.resetAllData();
    }

}
