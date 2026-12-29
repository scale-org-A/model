package com.ikas.ai.auth.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysDictDAO;
import com.ikas.ai.auth.dao.SysDictItemDAO;
import com.ikas.ai.auth.service.SysDictService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysDict;
import com.ikas.ai.common.model.SysDictItem;
import com.ikas.ai.exception.BusinessException;
import jodd.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictDAO, SysDict> implements SysDictService {

    @Resource
    private SysDictDAO sysDictDAO;
    @Resource
    private SysDictItemDAO sysDictItemDAO;

    @Override
    public Map<Boolean, String> remoteSignDict(String type) {
        Map<Boolean, String> map = new HashMap<>();
        lambdaQuery().select(SysDict::getCode,SysDict::getName).eq(SysDict::getCode,type).list()
                .stream().forEach(d -> {map.put(d.getCode().equals("0") ? false : true,d.getName());});
        return map;
    }


    /**
     * 分页查询
     * @param code
     * @param name
     * @return
     */
    @Override
    public List<SysDict> pageQueryDict(String code, String name) {
        LambdaQueryChainWrapper<SysDict> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(sysDictDAO);
        List<SysDict> list = lambdaQueryChainWrapper
                .like(StringUtils.isNotBlank(code), SysDict::getCode, code)
                .like(StringUtils.isNotBlank(name), SysDict::getName, name)
                .list();
        return list;
    }


    @Override
    public void saveDict(SysDict param) {
        String code = param.getCode();
        List<SysDict> list = getConfigParams(code);
        if (list != null && list.size() > 0) {
            list.forEach(o -> {
                if (o.getCode().equalsIgnoreCase(code)) {
                    throw new BusinessException("该参数编码已经存在");
                }
            });
        }
        param.setCreateTime(new Date());
        sysDictDAO.insert(param);
    }

    @Override
    public void updateDict(SysDict param) {
        String id = param.getId();
        String code = param.getCode();
        List<SysDict> list = getConfigParams(code);
        if (list != null && list.size() > 0) {
            list.forEach(o -> {
                if (!o.getId().equals(id) && o.getCode().equalsIgnoreCase(code)) {
                    throw new BusinessException("该参数编码已经存在");
                }
            });
        }
        sysDictDAO.updateById(param);
    }

    /**
     * 删除字典信息
     * @param ids
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void deleteDict(List<Long> ids) {
        sysDictDAO.deleteBatchIds(ids);
        //删除子项
        sysDictItemDAO.deleteBatchByDictId(ids);
    }

    private List<SysDict> getConfigParams(String code) {
        LambdaQueryWrapper<SysDict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDict::getCode, code);
        List<SysDict> list = sysDictDAO.selectList(queryWrapper);
        return list;
    }

    /**
     * @param type
     * @return java.util.List<com.ikas.pe.server.module.system.model.Dict>
     * @description 通过type查询所有字典列表
     * @author deng.baohui
     * @date 2021/11/30 18:37
     */
    @Override
    public List<SysDict> dictsByType(String type) {
        LambdaQueryWrapper<SysDict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDict::getCode, type);
        queryWrapper.orderByDesc(SysDict::getId);
        List<SysDict> list = list(queryWrapper);
        return list;
    }

    /**
     * 获取多个字典集合--多参数
     * @param types
     * @return
     */
    @Override
    public List<SysDict> dictsByTypes(String[] types) {
        LambdaQueryWrapper<SysDict> queryWrapper = new LambdaQueryWrapper<>();
        List<String> asList = Arrays.asList(types);
        //查询所有字典信息
        if (!asList.contains("all") || !asList.contains("ALL")) {
            queryWrapper.in(SysDict::getCode, types);
        }
        List<SysDict> sysDictList = list(queryWrapper);
        return sysDictList;
    }

    /**
     * @param types
     * @return {@link Map<String,List< SysDict >>}
     * @description 根据多个参数类型查询对应的字典信息
     * @date 2021/12/9
     */
    @Override
    public Map<String, List<SysDict>> dictMapByTypes(String[] types) {
        List<SysDict> list = dictsByTypes(types);
        Map<String, List<SysDict>> map = list.stream().collect(Collectors.groupingBy(SysDict::getCode));
        return map;
    }

    /**
     * 根据字典类型和编码查询具体的字典信息
     * @param code
     * @param code
     * @return
     */
    @Override
    public SysDict getDictInfo(String code){
        LambdaQueryWrapper<SysDict> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDict::getCode,code);
        SysDict sysDict = sysDictDAO.selectOne(queryWrapper);
        return sysDict;
    }

    @Override
    public List<SysDictItem> getDictItems(Long id) {
        List<SysDictItem> list = sysDictItemDAO.getItemsByDictId(id);
        return list;
    }

    /**
     * 保存数据项
     * @param sysDictItem
     */
    @Override
    public void addDictItem(SysDictItem sysDictItem) {
        if(sysDictItem.getStatus() == null) {
            sysDictItem.setStatus(GlobalConstants.STATUS_1);
        }
        sysDictItem.setCreateTime(new Date());
        sysDictItemDAO.insert(sysDictItem);
    }

    /**
     * 更新数据项
     * @param sysDictItem
     */
    @Override
    public void updateDictItemById(SysDictItem sysDictItem) {
        sysDictItem.setUpdateTime(new Date());
        sysDictItemDAO.updateById(sysDictItem);
    }


    /**
     * 分页查询
     * @param sysDictItem
     * @return
     */
    @Override
    public List<SysDictItem> selectDictItems(SysDictItem sysDictItem) {
        LambdaQueryWrapper<SysDictItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDictItem::getDictId,sysDictItem.getDictId())
                .like(StringUtil.isNotBlank(sysDictItem.getItemText()),SysDictItem::getItemText,sysDictItem.getItemText())
                .eq(sysDictItem.getStatus()!=null,SysDictItem::getStatus,sysDictItem.getStatus())
                .orderByAsc(SysDictItem::getSortOrder);
//                .orderByAsc(SysDictItem::getCreateTime);
        List<SysDictItem> list = sysDictItemDAO.selectList(queryWrapper);
        return list;
    }

    /**
     * 删除选项
     * @param id
     */
    @Override
    public void removeItemById(Long id) {
        sysDictItemDAO.deleteById(id);
    }

    @Override
    public SysDictItem queryItemById(Long id) {
        return sysDictItemDAO.selectById(id);
    }

    @Override
    public SysDictItem getByDictCodeAndValue(String dictCode, String itemValue) {
        SysDict sysDict = sysDictDAO.selectOne(new LambdaQueryWrapper<SysDict>().eq(SysDict::getCode, dictCode));
        Assert.notNull(sysDict,"字典数据不存在");
        return sysDictItemDAO.selectOne(new LambdaQueryWrapper<SysDictItem>()
                .eq(SysDictItem::getDictId, sysDict.getId())
                .eq(SysDictItem::getItemValue, itemValue));
    }
}
