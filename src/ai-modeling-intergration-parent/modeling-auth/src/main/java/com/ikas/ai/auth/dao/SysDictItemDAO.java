package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysDictItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author dbh
 */
@Mapper
public interface SysDictItemDAO extends BaseMapper<SysDictItem> {

    @Delete("delete from t_sys_dict_item where dict_id = #{id}")
    void deleteByDictId(Integer id);

    //批量删除数据
    void deleteBatchByDictId(List<Long> list);

    @Select("select * from t_sys_dict_item where dict_id = #{id}")
    List<SysDictItem> getItemsByDictId(Long id);
}
