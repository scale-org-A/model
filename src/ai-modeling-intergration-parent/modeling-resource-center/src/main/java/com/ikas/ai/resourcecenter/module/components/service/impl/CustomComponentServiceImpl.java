package com.ikas.ai.resourcecenter.module.components.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.EncryptUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.components.dao.CustomComponentMapper;
import com.ikas.ai.resourcecenter.module.components.enums.CompComeFromEnum;
import com.ikas.ai.resourcecenter.module.components.enums.CompTypeEnum;
import com.ikas.ai.resourcecenter.module.components.enums.ReviewStatusEnum;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompFuncDescDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsImportDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsReviewDto;
import com.ikas.ai.resourcecenter.module.components.model.po.CustomComponent;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompVo;
import com.ikas.ai.resourcecenter.module.components.service.ICustomComponentService;
import com.ikas.ai.utils.FileUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.HtmlUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 自定义算法组件 服务实现类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Service
public class CustomComponentServiceImpl extends ServiceImpl<CustomComponentMapper, CustomComponent> implements ICustomComponentService {

    /**
     * 限制文件后缀
     */
    private static final String LIMIT_FILE_SUFFIX = "json";
    private static final String AES_CUS_COMP_SECRET_KEY = "ikasInfoCusComps";

    @Resource
    AuthorizationService authorizationService;

    /**
     * 自定义组件明细查询
     * @param id 主键
     * @return CompVo
     */
    @Override
    public CompVo detailComponent(Long id) {
        CompVo compVo = new CompVo();
        CustomComponent customComp = this.getById(id);
        if (customComp == null) {
            throw new com.ikas.base.exception.BusinessException("未找到id对应组件");
        }
        BeanUtil.copyProperties(customComp, compVo);
        //默认自定义类型
        compVo.setCompType(CompTypeEnum.CUSTOM_COMP.getVal());
        if (StringUtils.isNotBlank(customComp.getCompFuncDesc())) {
            compVo.setCompFuncDesc(HtmlUtils.htmlUnescape(customComp.getCompFuncDesc()));
        }
        else{
            if(StringUtils.isNoneEmpty(customComp.getCompDesc())){
                compVo.setCompFuncDesc(HtmlUtils.htmlUnescape(customComp.getCompDesc()));
            }
        }
        String username = LoginHelper.getLoginUser().getUserName();
        String createBy = customComp.getCreateBy();
        if (StringUtils.isNotBlank(createBy) && !createBy.equals(username)) {
            compVo.setIsAuthorize(1);
        }
        //获取授权范围信息
        String scope = authorizationService.getAuthScope(id, "COMPONENT");
        compVo.setAuthScope(scope);
        return compVo;
    }

    /**
     * 修改组件功能描述
     * @param descDto 入参对象
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCompFuncDesc(CompFuncDescDto descDto) {
        CustomComponent comp = this.getById(descDto.getId());
        if (comp == null) {
            throw new com.ikas.base.exception.BusinessException("未找到id对应组件");
        }
        String compFuncDesc = descDto.getCompFuncDesc();
        if (StringUtils.isNotBlank(compFuncDesc)) {
            compFuncDesc = HtmlUtils.htmlEscape(compFuncDesc);
        }
        LambdaUpdateChainWrapper<CustomComponent> updateChainWrapper = lambdaUpdate().set(CustomComponent::getCompFuncDesc, compFuncDesc).eq(CustomComponent::getId, comp.getId());
        if (StringUtils.isNotBlank(descDto.getCompName())) {
            updateChainWrapper.set(CustomComponent::getCompName, descDto.getCompName());
        }
        updateChainWrapper.update();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean reviewComponent(CompsReviewDto reviewDto) {
        CustomComponent customComp = this.getById(reviewDto.getId());
        if (ObjectUtils.isEmpty(customComp)) {
            throw new BusinessException("未找到当前组件信息");
        }

        if (ObjectUtils.notEqual(customComp.getCompStatus(), 0)){
            throw new BusinessException("当前组件已经不是待审核状态");
        }
        customComp.setCompStatus(Integer.valueOf(reviewDto.getReviewStatus()));
        customComp.setAuditOpinion(reviewDto.getAuditOpinion());
        return this.updateById(customComp);
    }

    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CustomComponent importComponent(MultipartFile file, CompsImportDto importDto) {
        String fileName = file.getOriginalFilename();
        //校验文件类型
        String suffix = FileUtil.getFileExtension(fileName);
        if(!suffix.toLowerCase().matches(LIMIT_FILE_SUFFIX)){
            throw new BusinessException("只支持JSON格式文件类型");
        }
        String fileContent = FileUtil.readFile(file.getInputStream());
        //组件内容解密
        if (StringUtils.isNotBlank(fileContent)){
            try {
                fileContent = EncryptUtil.aesDecrypt(fileContent, AES_CUS_COMP_SECRET_KEY);
            } catch (Exception e) {
                throw new BusinessException("解析内容失败");
            }
        }
        String compName = importDto.getCompName();
        //校验名称是否已存在
        SysUser loginUser = LoginHelper.getLoginUser();
        checkExistsSameName(compName,loginUser.getTenantId(),loginUser.getCreateBy());
        CustomComponent customComp = new CustomComponent();
        customComp.setCompName(compName);
        customComp.setCompDesc(importDto.getCompDesc());
        customComp.setCompContent(fileContent);
        customComp.setCompStatus(ReviewStatusEnum.UN_REVIEW.getVal());
        customComp.setCompComeFrom(CompComeFromEnum.EXTERNAL_IMPORT.getVal());
        this.save(customComp);
        //内容信息不返给前端
        customComp.setCompContent(null);
        return customComp;
    }

    /**
     * 校验名称是否已存在
     * @param compName 组件名称
     */
    private void checkExistsSameName(String compName, Long tenantId,String userName) {
        LambdaQueryWrapper<CustomComponent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CustomComponent::getCompName, compName)
                .eq(CustomComponent::getTenantId,tenantId)
                .eq(CustomComponent::getCreateBy,userName);
        List<CustomComponent> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list) && list.size()>0) {
            throw new BusinessException(String.format("组件名称[%s]已存在", compName));
        }
    }

    @Override
    public void exportComponent(Long id, HttpServletResponse response) {
        CustomComponent customComp = this.getById(id);
        if (ObjectUtils.isEmpty(customComp)) {
            throw new BusinessException("未找到当前组件信息");
        }
        String compContent = customComp.getCompContent();
        //组件内容加密
        if (StringUtils.isNotBlank(compContent)) {
            try {
                compContent = EncryptUtil.aesEncrypt(compContent, AES_CUS_COMP_SECRET_KEY);
            } catch (Exception e) {
                log.error("AES加密为base 64 code error", e);
                throw new BusinessException("AES加密为base 64 code error");
            }
        }
        String fileName = customComp.getCompName() + ".json";
        FileUtil.downLoadByStream(response, new ByteArrayInputStream(compContent.getBytes(StandardCharsets.UTF_8)), fileName);
        return;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean delComponent(Long id) {
        CustomComponent customComp = this.getById(id);
        //获取当前登录用户信息
        SysUser user = LoginHelper.getLoginUser();
        Assert.notNull(user, "未获取到用户信息");
        Assert.notBlank(user.getUserName(), "未获取到用户名称信息");

        if (ObjectUtils.isEmpty(customComp)) {
            throw new BusinessException("未找到当前组件信息");
        }
        this.removeById(id);
        //对应权限删除
        delAuthOfComps(id);
        return true;
    }

    /**
     * 删除组件关联的权限
     * @param id 主键
     */
    private void delAuthOfComps(Long id) {
        try {
            authorizationService.removeAuthByIds(AuthTypeEnum.COMPONENT, Collections.singletonList(id));
        } catch (Exception e) {
            log.error(String.format("组件id:{}的权限删除异常", id));
        }
    }
}
