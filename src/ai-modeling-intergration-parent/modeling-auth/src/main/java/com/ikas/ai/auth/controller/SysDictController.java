package com.ikas.ai.auth.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.service.SysDictService;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysDict;
import com.ikas.ai.common.model.SysDictItem;
import com.ikas.ai.common.model.SysDictTree;
import com.ikas.ai.common.model.vo.SysDictVO;
import com.ikas.ai.handle.JsonResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * 字典管理
 * @author dbh
 */
@Validated
@RestController
@RequestMapping("/sys/dict")
public class SysDictController extends BaseController {

    @Resource
    private SysDictService sysDictService;

    /**
     * 分页查询
     * @param sysDict 字典实体类
     * @return
     */
    @GetMapping("/pageQuery")
    @Pageable(sortBy = "createTime",sortType = "desc")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:dict:list")
    public JsonResult pageQuery(@Valid SysDict sysDict){
        List<SysDict> dictList = sysDictService.pageQueryDict(sysDict.getCode(), sysDict.getName());
        return JsonResult.ok(dictList);
    }

    /**
     * @功能：获取树形字典数据
     * @param sysDict
     * @return
     */
    @GetMapping(value = "/treeList")
    public String treeList(SysDict sysDict) {
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        // 构造查询条件
        String dictName = sysDict.getName();
        if(ObjectUtil.isNotEmpty(dictName)) {
            query.like(true, SysDict::getName, dictName);
        }
        query.orderByDesc(true, SysDict::getCreateTime);
        List<SysDict> list = sysDictService.list(query);
        List<SysDictTree> treeList = new ArrayList<>();
        for (SysDict node : list) {
            treeList.add(new SysDictTree(node));
        }
        return JsonResult.success(treeList);
    }

    /**
     * 根据id查询详情
     * @param id
     * @return
     */
    @GetMapping("/queryById")
    @SaCheckPermission(value = "system:dict:update")
    public JsonResult queryById(@RequestParam(value = "id") Long id){
        SysDict sysDict = sysDictService.getById(id);
        Assert.notNull(sysDict,"数据不存在");
        SysDictVO sysDictVO = SysDictVO.builder().build();
        BeanUtil.copyProperties(sysDict,sysDictVO);
        //查询选项集合
        List<SysDictItem> list = sysDictService.getDictItems(id);
        sysDictVO.setList(list);
        return JsonResult.ok(sysDictVO);
    }

    /**
     * 保存或修改接口
     * @param sysDict
     * @return
     */
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @RequestMapping(value = "/saveOrUpdate",method = {RequestMethod.POST, RequestMethod.PUT})
    @SaCheckPermission(value = {"system:dict:add", "system:dict:update"}, mode = SaMode.OR)
    public String saveOrUpdate(@RequestBody @Valid SysDict sysDict){
        checkBlank(sysDict.getCode(),"编码必填");
        checkBlank(sysDict.getName(),"名称必填");
        if(sysDict.getId() != null){
            sysDict.setUpdateBy(getUserName());
            sysDictService.updateDict(sysDict);
        } else {
            sysDict.setCreateBy(getUserName());
            sysDictService.saveDict(sysDict);
        }
        return JsonResult.success();
    }

    /**
     * 删除数据
     * @param ids
     * @return
     */
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @DeleteMapping("/delete")
    @SaCheckPermission(value = "system:dict:delete")
    public String delete(@RequestParam("ids") List<Long> ids){
        Assert.isTrue(CollectionUtil.isNotEmpty(ids),"数据id必填");
        sysDictService.deleteDict(ids);
        return JsonResult.success();
    }


    /**
     * 根据字典查询字典项列表
     * @param sysDictItem
     * @return
     */
    @GetMapping("/pageQueryDictItems")
    @Pageable
    @SaCheckPermission(value = "system:dict:set")
    public JsonResult pageQueryDictItems(@Valid SysDictItem sysDictItem){
        List<SysDictItem> list = sysDictService.selectDictItems(sysDictItem);
        return JsonResult.ok(list);
    }

    /**
     * 保存数据字典项
     * @param sysDictItem
     * @return
     */
    @PostMapping("/addOrUpdateDictItem")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:dict:set:add", "system:dict:set:update"}, mode = SaMode.OR)
    public String addOrUpdateDictItem(@RequestBody @Valid SysDictItem sysDictItem){
        if(sysDictItem.getId() != null){
            sysDictItem.setUpdateBy(getUserName());
            sysDictService.updateDictItemById(sysDictItem);
        } else {
            sysDictItem.setCreateBy(getUserName());
            sysDictService.addDictItem(sysDictItem);
        }
        return JsonResult.success();
    }

    /**
     * 根据id查询详情
     * @param id
     * @return
     */
    @GetMapping("/queryItemById")
    public String queryItemById(Long id){
        SysDictItem sysDictItem = sysDictService.queryItemById(id);
        return JsonResult.success(sysDictItem);
    }

    /**
     * 删除字典项
     * @param id
     * @return
     */
    @DeleteMapping("/deleteItem")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:dict:set:delete")
    public String delete(Long id){
        sysDictService.removeItemById(id);
        return JsonResult.success();
    }

    /**
     * 根据字典编码查询字典列表信息
     * @param dictCode
     * @return
     */
    @GetMapping("/queryListByDictCode")
    public String queryListByDictCode(@RequestParam("dictCode") String dictCode){
        SysDict dictInfo = sysDictService.getDictInfo(dictCode);
        Assert.notNull(dictInfo,"字典数据不存在");
        SysDictItem sysDictItem = SysDictItem.builder().build();
        sysDictItem.setDictId(dictInfo.getId());
        List<SysDictItem> list = sysDictService.selectDictItems(sysDictItem);
        return JsonResult.success(list);
    }


    @GetMapping("/item")
    public String getItem(@RequestParam("dictCode") String dictCode, @RequestParam("itemCode") String itemCode){
        return JsonResult.success(sysDictService.getByDictCodeAndValue(dictCode, itemCode));
    }


}
