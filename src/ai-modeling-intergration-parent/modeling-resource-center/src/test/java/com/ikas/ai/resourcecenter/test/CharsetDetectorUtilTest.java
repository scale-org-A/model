package com.ikas.ai.resourcecenter.test;

import cn.hutool.core.io.CharsetDetector;
import org.junit.Test;
import org.springframework.util.Assert;

import java.io.File;
import java.nio.charset.Charset;

/**
 * @Description: CharsetDetectorUtil 测试
 * @Author: qi.yilai
 * @Date: 2023/12/28 14:03
 * @Version: 1.0.0
 **/
public class CharsetDetectorUtilTest {

    @Test
    public void testCharset() {
        Charset charset = CharsetDetector.detect(new File("d:\\mmj_meters.csv"));
        Assert.notNull(charset, "无法识别文件有效编码");
    }
}
