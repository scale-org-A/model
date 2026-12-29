package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableDefinitionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Clickhouse;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/10 20:54
 * @version: V1.0
 */
@DS("clickhouse")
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

    @Update("CREATE TABLE ${newTableName} AS ${tableName}")
    void copyTable(@Param("newTableName") String newTableName, @Param("tableName") String tableName);

    @Insert("INSERT INTO ${newTableName} SELECT * FROM ${tableName}")
    void copyTableData(@Param("newTableName") String newTableName, @Param("tableName") String tableName);

}
