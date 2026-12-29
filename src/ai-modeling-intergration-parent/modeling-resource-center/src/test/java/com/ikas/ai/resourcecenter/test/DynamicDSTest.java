package com.ikas.ai.resourcecenter.test;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableDefinitionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.ApiDataSourceService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/11 10:08
 * @version: V1.0
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("dev")
public class DynamicDSTest {

    @Autowired
    private ClickhouseDAO clickhouseDAO;

    @Autowired
    private ApiDataSourceService apiDataSourceService;

    @Test
    public void checkIfExistsTableTest() {
        String tableName = "st_order_mt";
        int existsTable = clickhouseDAO.checkIfExistsTable(tableName);
        System.out.println(existsTable);
    }

    @Test
    public void createTableTest() {
        TableDefinitionDTO definition = new TableDefinitionDTO();
        definition.setLocalTableName("ds_file_0001");
        definition.addColumnDefine("id", CHDataTypeEnum.UInt32);
        definition.addColumnDefine("a", CHDataTypeEnum.String);
        definition.addColumnDefine("b", CHDataTypeEnum.String);
        definition.addColumnDefine("c", CHDataTypeEnum.String);
        definition.addColumnDefine("d", CHDataTypeEnum.String);
        definition.addColumnDefine("e", CHDataTypeEnum.String);
        definition.addColumnDefine("f", CHDataTypeEnum.String);
        definition.setPrimaryKey("id");
        definition.setOrderBy("id");
        clickhouseDAO.createLocalTable(definition);
        int existsTable = clickhouseDAO.checkIfExistsTable(definition.getLocalTableName());
        System.out.println(existsTable);
    }

    @Test
    public void insertValuesTest() {
        createTableTest();
        String values = "(1,'1','2','3','4','5','6'),(2,'2','s','c','a','c','e')";
        int i = clickhouseDAO.insertValues("ds_file_0001", values);
        System.out.println(i);
    }

    @Test
    public void listApiDataSourceTest() {
        List<DataSource> dataSources = apiDataSourceService.listApiDataSource(new DataSourceQueryDTO());
        System.out.println(JSONObject.toJSONString(dataSources));
    }

}
