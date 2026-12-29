package com.ikas.ai.server.module.data.clickHouseDao;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.data.dto.TableDefinitionDTO;
import com.ikas.ai.server.module.data.entity.Clickhouse;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @desc: clickhouse表相关操作
 * @author: wx
 * @date: 2023/7/10 20:54
 * @version: V1.0
 */
public interface ClickhouseDAO extends BaseMapper<Clickhouse> {

    @Select("EXISTS TABLE ${tableName}")
    int checkIfExistsTable(@Param("tableName") String tableName);

    @Update("CREATE TABLE ${localTableName} ON CLUSTER ${cluster} (${columnDefines}) ENGINE = ${engine} PRIMARY KEY ${primaryKey} ORDER BY ${orderBy}")
    void createLocalTable(TableDefinitionDTO dto);

    @Update("CREATE TABLE ${clusterTableName} ON CLUSTER ${cluster} AS ${localTableName} ENGINE = Distributed(${cluster}, ${database}, ${localTableName}, toInt32((${primaryKey}-1)/100000))")
    void createClusterTable(TableDefinitionDTO dto);

    @Update("DROP TABLE IF EXISTS ${tableName} ON CLUSTER ${clusterName}")
    void dropTable(@Param("tableName") String tableName, @Param("clusterName") String clusterName);

    @Insert("INSERT INTO ${tableName} VALUES ${values}")
    int insertValues(@Param("tableName") String tableName, @Param("values") String values);

    int batchInsert(@Param("tableName") String tableName,
                    @Param("columns") List<String> columns,
                    @Param("list") JSONArray list);

    int batchInsertList(@Param("tableName") String tableName,
                    @Param("columns") List<String> columns,
                    @Param("list") List<List> list);

    @Select("SELECT COUNT(1) FROM ${tableName}")
    long count(@Param("tableName") String tableName);

    List<HashMap<String, Object>> selectData(@Param("tableName")String tableName, @Param("start")long start, @Param("end")Long end);

    List<HashMap<String, Object>> selectDataByColumns(@Param("tableName")String tableName, @Param("columns") List<String> columns, @Param("start")long start, @Param("end")Long end);

    List<HashMap<String, Object>> selectAllData(@Param("tableName")String tableName);

    @Select("SELECT MAX(id) as max, MIN(id) as min FROM ${tableName}")
    Map<String, Long> getMinIdAndMaxId(@Param("tableName")String tableName);

    @Select("DESC ${tableName}")
    List<HashMap<String, String>> desc(String tableName);

    long countTotal(@Param("tableName") String tableName,@Param("param") Map<String, Object> param);
}
