package com.ikas.ai.server.data;

import cn.hutool.core.lang.UUID;
import com.ikas.ai.common.miniIO.MyMinioClient;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import io.minio.errors.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * @author: xu.yi
 * @create time: 2023/8/14
 * @Description: TODO
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UploadImageTest {
    @Autowired
    private MyMinioClient myMinioClient;
    @Autowired
    private MinioClient minioClient;
    @Value("${minio.url}")
    private String minioUrl;

    /**
     * 创建bucket
     */
    @Test
    public void testCreateBucket() throws ServerException, InsufficientDataException, ErrorResponseException, BucketPolicyTooLargeException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        String bucketName = "test-xy6";
        myMinioClient.createBucket(bucketName);
        String url = testUploadImage(bucketName);
        System.out.println("old url: " + url);

        try {
            myMinioClient.setBucketPolicy(bucketName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public String testUploadImage(String bucketName) throws FileNotFoundException {
        String filePath = "C:\\Users\\xu.yi\\Pictures\\Camera Roll\\Snipaste_2023-08-14_14-15-10.png";
        //获取文件流
        File imgFile = new File(filePath);
        FileInputStream fileInputStream = new FileInputStream(imgFile);
        String objectName = "/project/7/" + UUID.randomUUID().toString() + ".png";

        myMinioClient.uploadFile(bucketName, objectName, fileInputStream);
        return  "http://192.168.13.34:9000"+"/"+ bucketName +"/"+objectName;
    }

    private void setBucketPolicy(String bucketName) throws Exception {
        JSONObject config = new JSONObject();
        // 设置"Version"
        config.put("Version", "2012-10-17");

        // 创建"Statement"数组
        JSONArray statementArray = new JSONArray();

        // 创建"Statement"数组中的第一个对象
        JSONObject statementItem = new JSONObject();

        // 设置"Effect"
        statementItem.put("Effect", "Allow");

        // 创建并设置"Principal"对象
        JSONObject principal = new JSONObject();
        principal.put("AWS", new JSONArray().put("*"));
        statementItem.put("Principal", principal);

        // 创建并设置"Action"数组
        JSONArray actions = new JSONArray();
        actions.put("s3:GetObject");
//        actions.put("s3:PutObject");
        statementItem.put("Action", actions);

        // 创建并设置"Resource"数组
        JSONArray resources = new JSONArray();
        resources.put("arn:aws:s3:::"+ bucketName +"/*");
        statementItem.put("Resource", resources);

        // 将第一个对象添加到"Statement"数组
        statementArray.put(statementItem);

        // 将"Statement"数组添加到最外层的JSON对象
        config.put("Statement", statementArray);
        System.out.println(config.toString(4));

        minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(config.toString())
                        .build());

    }

    public void test(String bucketName) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        String policyJson = "{\n" +
                "    \"Version\": \"2012-10-17\",\n" +
                "    \"Statement\": [{\n" +
                "            \"Effect\": \"Allow\",\n" +
                "            \"Principal\": {\n" +
                "                \"AWS\": [\n" +
                "                    \"*\"\n" +
                "                ]\n" +
                "            },\n" +
                "            \"Action\": [\n" +
                "                \"s3:PutObject\",\n" +
                "                \"s3:GetObject\"\n" +
                "            ],\n" +
                "            \"Resource\": [\n" +
                "                \"arn:aws:s3:::backend-image-storage/*\"\n" +
                "            ]\n" +
                "        }\n" +
                "    ]\n" +
                "}";
        minioClient.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(policyJson)
                        .build()
        );
    }






}
