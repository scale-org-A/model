package com.ikas.ai.server.clickhouse;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.flow.clickHouseDao.ModelProcLogDao;
import com.ikas.ai.server.module.flow.dao.ModelProcInstanceDao;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeExecDao;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcLog;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * @Description: 测试clickhouse service
 * @Author: qi.yilai
 * @Date: 2023/8/3 14:41
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class TestClickHouseService {

    @Autowired
    private ClickHouseService clickHouseService;
    @Autowired
    private ModelProcNodeExecDao modelProcNodeExecDao;
    @Autowired
    private ModelProcInstanceDao modelProcInstanceDao;
    @Autowired
    private ModelProcLogDao modelProcLogDao;


    @Test
    public void testDropTable() {
        clickHouseService.dropTable("st_order_mt", DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        clickHouseService.dropTable("st_order_mt_all", DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        log.info("删除表成功");
    }

    @Test
    public void selectData() {
        List list = clickHouseService.selectData("st_order_mt_all", 100l, 100l);
        log.info(list.toString());
    }

    @Test
    public void insertData() throws Exception {
        AtomicLong atomicLong = new AtomicLong(10000000);
        JSONArray jsonArray = new JSONArray();
        for (int i = 0 ; i < 100000; i ++) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", atomicLong.incrementAndGet());
            jsonObject.put("sku_id", 200);
            jsonObject.put("total_amount", 30);
            jsonObject.put("create_time", new Date());
            jsonArray.add(jsonObject);
        }
        List<String> columns = Lists.newArrayList("id", "sku_id", "total_amount", "create_time");
        int count = clickHouseService.insertDataForJdbc("st_order_mt_all", columns, jsonArray);
        log.info("插入数量{}", count);
    }

    @Test
    public void insertData1() {
        AtomicLong atomicLong = new AtomicLong(12000000);
        List<List> list = Lists.newArrayList();
        for (int i = 0 ; i < 100000; i ++) {
            List<Object> line = Lists.newArrayList();
            line.add(atomicLong.incrementAndGet());
            line.add(200);
            line.add(30);
            line.add(new Date());
            list.add(line);
        }
        List<String> columns = Lists.newArrayList("id", "sku_id", "total_amount", "create_time");
        int count = clickHouseService.batchInsertList("st_order_mt_all", columns, list);
        log.info("插入数量{}", count);
    }

    @Test
    public void testCleanupInstance() {
        while (true) {
            //要删除的实例集合
            List<ModelProcInstance> modelProcInstances = modelProcInstanceDao.selectHistory();
            if (modelProcInstances.isEmpty()) {
                break;
            }
            List<Long> instanceIds = modelProcInstances.stream().map(ModelProcInstance::getId).collect(Collectors.toList());
            //要删除的执行集合
            List<ModelProcNodeExec> modelProcNodeExecs = modelProcNodeExecDao.selectHistoryByModelProcInstanceIds(instanceIds);
            if (modelProcNodeExecs.isEmpty()) {
                break;
            }
            List<String> collections = new ArrayList<>();
            modelProcNodeExecs.forEach(exec -> collections.addAll(StringUtils.isNotBlank(exec.getResultCollections()) ? Arrays.asList(exec.getResultCollections().split(",")) : new ArrayList<>()));
            collections.forEach(collection -> {
                clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                log.info("删除分布式表{}成功", collection);
                int slot = collection.indexOf(DataSetConstants.DISTRIBUTE_TABLE_NAME_SUFFIX);
                if (slot > 0) {
                    String localTable = collection.substring(0, slot);
                    clickHouseService.dropTable(localTable, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                    log.info("删除分本地表{}成功", localTable);
                }
            });
            log.info("清理表成功，具体表如下：{}, 数量：{}", JSON.toJSONString(collections), collections.size());
            //执行删除操作
            log.info("执行删除操作开始,deleteInstanceIds:{},deleteExecIds:{}", instanceIds, modelProcNodeExecs.stream().map(ModelProcNodeExec::getId).collect(Collectors.toList()));
            modelProcInstanceDao.deleteBatchIds(instanceIds);
            modelProcNodeExecDao.deleteBatchIds(modelProcNodeExecs.stream().map(ModelProcNodeExec::getId).collect(Collectors.toList()));
            log.info("删除操作结束");
        }
    }
}
