package com.ikas.ai.server.spark;

import com.ikas.ai.utils.CharacterReplaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.*;
import org.apache.spark.sql.catalyst.parser.ParseException;
import org.apache.spark.sql.catalyst.parser.ParserInterface;
import org.apache.spark.sql.types.*;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @Description: 校验spark表达式
 * @Author: qi.yilai
 * @Date: 2023/9/6 15:53
 * @Version: 1.0.0
 **/
@Slf4j
public class SparkTest {

    public static void main(String[] args) {
        // 创建SparkSession
        SparkSession spark = SparkSession.builder()
                .appName("SparkIntegration")
                .master("local")
                .getOrCreate();

        try {
            // 验证表达式
            String expression = "(sin(col1) + col2) / k + col3 + substr(col4, 4, 100) + (colun1 % 5)/0";
            Column column = functions.expr(expression);
            System.out.println("Expression is valid");
        } catch (Exception e) {
            System.out.println("Expression is invalid: " + e.getMessage());
        } finally {
            // 关闭SparkSession
            spark.stop();
        }
    }

    @Test
    public void testExpression() {
        // 创建SparkSession
        SparkSession spark = SparkSession.builder()
                .appName("SparkIntegration")
                .master("local")
                .getOrCreate();

        try {
            StructType schema = DataTypes.createStructType(new StructField[]{
                    DataTypes.createStructField("name", DataTypes.StringType, true),
                    DataTypes.createStructField("age", DataTypes.IntegerType, true)
            });
            Row singleton = RowFactory.create("qyl", 18);
            Dataset<Row> dataset = spark.createDataFrame(Collections.singletonList(singleton), schema);
            Row row = dataset.selectExpr("100 + length(\"str\") AS a", "abs(-100) + 50 AS b").first();
            log.info(row.prettyJson());
            log.info("Expression is valid");
        } catch (Exception e) {
            log.info("Expression is invalid: " + e.getMessage());
        } finally {
            // 关闭SparkSession
            spark.stop();
        }
    }

    @Test
    public void testRemovePlaceHolderExpression() {
        String expression = "abs(`红外测温_本体C`-`红外测温_本体A`-${压气机排气温度})";
        expression = CharacterReplaceUtils.removePlaceholders(expression);
        log.info(expression);
    }

    @Test
    public void testExpression1() {
        // 创建SparkSession
        SparkSession spark = SparkSession.builder()
                .appName("SparkIntegration")
                .master("local")
                .getOrCreate();

        ParserInterface parser = spark.sessionState().sqlParser();

        String expression = "`en_345#66786|【45】`=abs(`红外测温_本体C`-`红外测温_本体A`-${压气机排气温度})";
        expression = CharacterReplaceUtils.removePlaceholders(expression);
        try {
            parser.parseExpression(expression);
        } catch (ParseException e) {
            log.error("parse error", e);
        }
    }
}
