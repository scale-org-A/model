package com.ikas.ai.auth.handler.rule;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.auth.handler.FillRuleHandler;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.auth.service.DepartService;
import com.ikas.ai.auth.util.YouBianCodeUtil;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.utils.AppContextUtil;
import io.netty.util.internal.StringUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author dbh
 * @Date 2023/12/9 11:33
 * @Description: 机构编码生成规则
 */
public class OrgCodeRule implements FillRuleHandler {

    @Override
    public Object execute(JSONObject params, JSONObject formData) {
        DepartService sysDepartService =  AppContextUtil.getBean("sysDepartService",DepartService.class);
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        // 创建一个List集合,存储查询返回的所有SysDepart对象
        List<SysDepart> departList = new ArrayList<>();
        String[] strArray = new String[2];
        //定义部门类型
        String orgType = "";
        // 定义新编码字符串
        String newOrgCode = "";
        // 定义旧编码字符串
        String oldOrgCode = "";

        String parentId = null;
        if (formData != null && !formData.isEmpty()) {
            Object obj = formData.get("parentId");
            if (obj != null) {
                parentId = obj.toString();
            }
        } else {
            if (params != null) {
                Object obj = params.get("parentId");
                if (obj != null) {
                    parentId = obj.toString();
                }
            }
        }
        Long tenantId = formData.getLong("tenantId");
        //如果是最高级,则查询出同级的org_code, 调用工具类生成编码并返回
        LambdaQueryWrapper<SysDepart> query1 = new LambdaQueryWrapper<>();
        query1.eq(tenantId != null , SysDepart::getTenantId, tenantId);
        if (StringUtil.isNullOrEmpty(parentId)) {
            // 线判断数据库中的表是否为空,空则直接返回初始编码
            query1.and(q -> q.eq(SysDepart::getParentId,0).or().isNull(SysDepart::getParentId));
            query1.orderByDesc(SysDepart::getOrgCode);
            departList = sysDepartService.list(query1);
            if (CollectionUtil.isEmpty(departList)) {
                strArray[0] = YouBianCodeUtil.getNextYouBianCode(null);
                strArray[1] = "1";
                return strArray;
            } else {
                SysDepart depart = departList.get(0);
                oldOrgCode = depart.getOrgCode();
                newOrgCode = YouBianCodeUtil.getNextYouBianCode(oldOrgCode);
            }
        } else {
            // 封装查询同级的条件
            query.eq(SysDepart::getParentId, parentId);
            // 降序排序
            query.orderByDesc(SysDepart::getOrgCode);
            // 查询出同级部门的集合
            List<SysDepart> parentList = sysDepartService.list(query);
            // 查询出父级部门
            SysDepart depart = sysDepartService.getById(parentId);
            if(depart == null){
                // 直接生成当前的部门编码并返回
                newOrgCode = YouBianCodeUtil.getSubYouBianCode(parentId, null);
            } else {
                // 获取父级部门的Code
                String parentCode = depart.getOrgCode();
                // 根据父级部门类型算出当前部门的类型
                // 处理同级部门为null的情况
                if (parentList == null || parentList.size() == 0) {
                    // 直接生成当前的部门编码并返回
                    newOrgCode = YouBianCodeUtil.getSubYouBianCode(parentCode, null);
                } else { //处理有同级部门的情况
                    // 获取同级部门的编码,利用工具类
                    String subCode = parentList.get(0).getOrgCode();
                    // 返回生成的当前部门编码
                    newOrgCode = YouBianCodeUtil.getSubYouBianCode(parentCode, subCode);
                }
            }
        }
        // 返回最终封装了部门编码和部门类型的数组
        strArray[0] = newOrgCode;
        strArray[1] = orgType;
        return strArray;
    }
}
