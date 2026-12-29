package com.ikas.ai.resourcecenter.test;

import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.exception.BusinessException;
import io.minio.Result;
import io.minio.messages.Item;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/19 16:00
 * @version: V1.0
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("dev")
public class MinioTest {

    @Autowired
    private MyMinioClient myMinioClient;

    @Test
    public void listObjectsTest() throws Exception {
        String bucketName = "bucket-tenant-999999";
        String prefixPath = "696969696969696969/datasource/DIR/1681572673718534145/";
        Iterable<Result<Item>> results = myMinioClient.listObjects(bucketName, prefixPath);
        for (Result<Item> result : results) {
            String s = result.get().objectName();
            System.out.println(s);
        }
    }

    @Test
    public void test() {
        Long tenantId = 1233443434900999L;
        RedisUtil.Lock.lock("MINIIO-" + tenantId, new Thread(()-> initMiniIO(tenantId)), () -> new BusinessException("获取锁失败，稍后重试"));
    }


    private long initMiniIO(Long tenantId){
        System.out.println("处理数据...........");
        return tenantId;
    }
}
