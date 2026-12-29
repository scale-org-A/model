package com.ikas.ai.resourcecenter.module.components.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompFuncDescDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsImportDto;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsReviewDto;
import com.ikas.ai.resourcecenter.module.components.model.po.CustomComponent;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * 自定义算法组件 服务类
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
public interface ICustomComponentService extends IService<CustomComponent> {
    /**
     * 自定义组件明细查询
     * @param id 主键
     * @return CompVo
     */
    CompVo detailComponent(Long id);

    /**
     * 修改组件功能描述
     * @param descDto 入参对象
     */
    void updateCompFuncDesc(CompFuncDescDto descDto);

    /**
     * 审核自定义组件
     * @param reviewDto 审核参数
     * @return boolean
     */
    boolean reviewComponent(CompsReviewDto reviewDto);

    /**
     * 导入组件
     * @param file 文件信息
     * @param importDto 组件参数
     * @return CustomComponent
     */
    CustomComponent importComponent(MultipartFile file, CompsImportDto importDto);

    /**
     * 导出组件信息
     * @param id 组件id
     * @param response 响应信息
     */
    void exportComponent(Long id, HttpServletResponse response);

    /**
     * 删除自定义组件
     * @param id
     * @return
     */
    boolean delComponent(Long id);

}
