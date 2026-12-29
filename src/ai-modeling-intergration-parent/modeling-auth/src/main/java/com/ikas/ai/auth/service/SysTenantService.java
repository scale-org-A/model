package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.dto.SysTenantReqDTO;
import com.ikas.ai.auth.model.dto.SysTenantSubmitAllReqDTO;
import com.ikas.ai.auth.model.vo.ResidualResourcesVO;
import com.ikas.ai.auth.model.vo.SysTenantSingleVO;
import com.ikas.ai.auth.model.vo.SysTenantVO;

import java.util.Collection;
import java.util.List;

/**
 * @Description: 租户service接口
 * @author: dbh
 */
public interface SysTenantService extends IService<SysTenant> {

    /**
     * 分页查询
     *
     * @param sysTenant
     * @return
     */
    List<SysTenant> pageQuery(SysTenant sysTenant);

    /**
     * 查询有效的租户
     *
     * @param idList
     * @return
     */
    List<SysTenant> queryEffectiveTenant(Collection<Long> idList);

    /**
     * 合并保存租户信息
     *
     * @param sysTenantSubmitAllReqDTO
     */
    void submit(SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO);

    /**
     * 保存租户
     *
     * @param sysTenant
     */
    Long saveTenant(SysTenantReqDTO sysTenant);

    /**
     * 获取租户详情
     *
     * @param id
     * @return
     */
    SysTenantVO getTenantById(Long id);

    /**
     * 修改租户信息
     *
     * @param sysTenantSubmitAllReqDTO
     */
    void updateTenantById(SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO);

    /**
     * 返回某个租户被多少个用户引用了
     *
     * @param id
     * @return
     */
    Integer countUserLinkTenant(Long id);

    void initTenantResource(Long tenantId, String userName);

    /**
     * 根据ID删除租户，会判断是否已被引用
     *
     * @param id
     * @return
     */
    void removeTenantById(String id);

    SysTenant getByNo(String tenantNo);

    /**
     * 启用或禁用租户
     *
     * @param tenantId
     */
    void isActivate(Long tenantId, Boolean isActivate);

    SysTenant getTenantByName(String tenantname);

    /**
     * 获取租户剩余资源额度
     *
     * @param tenantId
     * @return
     */
    ResidualResourcesVO residualResourcesByTenant(Long tenantId);

    SysTenantSingleVO getTenantAdminList(Long tenantId);
}
