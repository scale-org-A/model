package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.SysDict;
import com.ikas.ai.common.model.SysDictItem;

import java.util.List;
import java.util.Map;

public interface SysDictService extends IService<SysDict> {

    public Map<Boolean,String> remoteSignDict(String type);

    public List<SysDict> pageQueryDict(String code, String name);

    public void saveDict(SysDict param);

    public void updateDict(SysDict param);

    public void deleteDict(List<Long> iArr);

    /**
     * @param type
     * @return java.util.List<com.ikas.pe.server.module.system.model.Dict>
     * @description 通过type查询所有字典列表
     * @author deng.baohui
     * @date 2021/11/30 18:37
     */
    public List<SysDict> dictsByType(String type) ;

    /**
     * @param types
     * @return {@link Map <String,List< SysDict >>}
     * @description 根据多个参数类型查询对应的字典信息
     * @date 2021/12/9
     */
    public Map<String, List<SysDict>> dictMapByTypes(String[] types);

    /**
     * 获取多个字典集合--多参数
     * @param types
     * @return
     */
    public List<SysDict> dictsByTypes(String[] types);

    /**
     * 根据字典类型和编码查询具体的字典信息
     * @param code
     * @return
     */
    public SysDict getDictInfo(String code);

    List<SysDictItem> getDictItems(Long id);

    /**
     * 保存数据项
     * @param sysDictItem
     */
    void addDictItem(SysDictItem sysDictItem);

    /**
     * 更新数据
     * @param sysDictItem
     */
    void updateDictItemById(SysDictItem sysDictItem);

    /**
     * 分页查询字典项数据
     * @param sysDictItem
     * @return
     */
    List<SysDictItem> selectDictItems(SysDictItem sysDictItem);

    /**
     * 删除选项
     * @param id
     */
    void removeItemById(Long id);

    /**
     * 查询选项详情
     * @param id
     * @return
     */
    SysDictItem queryItemById(Long id);


    SysDictItem getByDictCodeAndValue(String dictCode, String itemValue);


}
