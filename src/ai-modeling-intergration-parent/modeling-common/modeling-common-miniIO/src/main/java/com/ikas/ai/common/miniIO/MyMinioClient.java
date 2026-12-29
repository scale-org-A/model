package com.ikas.ai.common.miniIO;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.miniIO.constants.HttpStatus;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import com.ikas.ai.common.miniIO.config.MinioProperties;

import javax.servlet.http.HttpServletResponse;

@Slf4j
@SuppressWarnings("all")
public class MyMinioClient extends MinioClient {

    private MinioProperties minioProperties;

    public MyMinioClient(MinioClient client, MinioProperties minioProperties) {
        super(client);
        this.minioProperties = minioProperties;
    }

    /**
     * @param name 名字
     * @return boolean
     * @Description description: 判断bucket是否存在，不存在则创建
     * @Date 2023/06/02
     */
    public boolean existBucket(String name) {
        boolean exists;
        try {
            exists = super.bucketExists(BucketExistsArgs.builder().bucket(name).build());
            if (!exists) {
                super.makeBucket(MakeBucketArgs.builder().bucket(name).build());
                exists = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
            exists = false;
        }
        return exists;
    }

    public void createBucket(String bucket) {
        try {
            // 如果bucket不存在，才创建
            if (!existBucket(bucket)) {
                super.makeBucket(
                        MakeBucketArgs.builder()
                                .bucket(bucket)
                                .build()
                );
                log.info("bucket创建成功");
            }
        } catch (Exception e) {
            throw new RuntimeException("bucket创建失败：" + e.getMessage());
        }
    }

    public void removeBucket(String bucket) {
        try {
            if(existBucket(bucket)){
                super.removeBucket(
                        RemoveBucketArgs.builder()
                                .bucket(bucket)
                                .build()
                );
            }
        } catch (Exception e) {
            // 若bucket不存在，则不抛出异常，认为删除成功
            if (!e.getMessage().equals("The specified bucket does not exist")) {
                throw new RuntimeException("bucket删除失败：" + e.getMessage());
            }
        }
    }

    /**
     * 创建文件夹
     * @param bucketName 桶名
     * @param folderName 文件夹名称
     * @return
     * @throws Exception
     */
    public ObjectWriteResponse createBucketFolder(String bucketName, String folderName) throws Exception {
        if (!existBucket(bucketName)) {
            throw new RuntimeException("必须在桶存在的情况下才能创建文件夹");
        }
        if (!StringUtils.hasLength(folderName)) {
            throw new RuntimeException("创建的文件夹名不能为空");
        }
        PutObjectArgs putObjectArgs = PutObjectArgs.builder()
                .bucket(bucketName)
                .object(folderName + "/")
                .stream(new ByteArrayInputStream(new byte[0]), 0, 0)
                .build();
        ObjectWriteResponse objectWriteResponse = putObject(putObjectArgs);
        return objectWriteResponse;
    }

    /**
     * 上传文件接口
     * @param bucket      桶名
     * @param object      对象名称，例如：/abc/xxx.json，路径+文件名需要拼接好后传过来
     * @param inputStream 文件流
     */
    public void uploadFile(String bucket, String object, InputStream inputStream) {
        try {
            if(!existBucket(bucket)){
                createBucket(bucket);
            }
            String objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
            super.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(inputStream, inputStream.available(), -1)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取文件流
     *
     * @param bucket 桶名
     * @param object 对象名，同上传一样，也需要拼接好路径+文件名
     * @return
     */
    public InputStream getInputstream(String bucket, String object) {
        InputStream stream = null;
        try {
            String objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
            stream = super.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取文件流失败：" + e.getMessage());
        }
        return stream;
    }

    /**
     * 断点下载
     *
     * @param bucketName 存储桶
     * @param objectName 文件名称
     * @param offset     起始字节的位置
     * @param length     要读取的长度
     * @return 二进制流
     */
    public InputStream getObject(String bucketName, String objectName, long offset, long length) throws Exception {
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        return super.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .offset(offset)
                        .length(length)
                        .build());
    }

    /**
     * 文件下载
     *
     * @param fileName 文件名
     * @param delete   是否删除
     */
    public void fileDownload(String bucket, String objectName, HttpServletResponse response) {

        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            if (StrUtil.isBlank(objectName)) {
                response.setHeader("Content-type", "text/html;charset=UTF-8");
                String data = "文件下载失败";
                OutputStream ps = response.getOutputStream();
                ps.write(data.getBytes(StandardCharsets.UTF_8));
                return;
            }

            outputStream = response.getOutputStream();
            // 获取文件对象
            inputStream = getObject(GetObjectArgs.builder().bucket(bucket).object(objectName).build());
            byte[] buf = new byte[1024];
            int length = 0;
            response.reset();
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(objectName.substring(objectName.lastIndexOf("/") + 1), "UTF-8"));
            response.setContentType("application/octet-stream");
            response.setCharacterEncoding("UTF-8");
            // 输出文件
            while ((length = inputStream.read(buf)) > 0) {
                outputStream.write(buf, 0, length);
            }
            inputStream.close();
        } catch (Throwable ex) {
            response.setHeader("Content-type", "text/html;charset=UTF-8");
            String data = "文件下载失败";
            try {
                OutputStream ps = response.getOutputStream();
                ps.write(data.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                e.printStackTrace();
            }
        } finally {
            try {
                outputStream.close();
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * @param objectName
     * @return {@link ResponseEntity }<{@link byte[] }>
     * @Description description: 下载文件
     * @Date 2023/06/02
     */
    public ResponseEntity<byte[]> download(String bucket, String objectName) {
        ResponseEntity<byte[]> responseEntity = null;
        InputStream in = null;
        ByteArrayOutputStream out = null;
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());

            in = super.getObject(GetObjectArgs.builder().bucket(bucket == null || bucket.trim()==""? minioProperties.getBucket(): bucket).object(objectName).build());
            out = new ByteArrayOutputStream();
            IOUtils.copy(in, out);
            //封装返回值
            byte[] bytes = out.toByteArray();
            HttpHeaders headers = new HttpHeaders();
            try {
                headers.add("Content-Disposition", "attachment;filename=" + URLEncoder.encode(objectName, "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            headers.setContentLength(bytes.length);
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setAccessControlExposeHeaders(Arrays.asList("*"));
            responseEntity = new ResponseEntity<>(bytes, headers, HttpStatus.SUCCESS);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return responseEntity;
    }

    public void removeFile(String bucket, String object) {
        try {
            String objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
            super.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败：" + e.getMessage());
        }
    }

    /**
     * 查询文件对象列表
     * @param bucketName
     * @param path
     * @return
     */
    public Iterable<Result<Item>> listObjects(String bucketName, String path) {
        return super.listObjects(ListObjectsArgs.builder().bucket(bucketName).prefix(path).build());
    }

    /**
     * 获取文件信息
     * @param minIoClient MinIO链接
     * @param bucketName  bucket名称
     * @param objectName  文件名称
     * @throws Exception https://docs.minio.io/cn/java-client-api-reference.html#statObject
     */
    public StatObjectResponse getObjectInfo(String bucketName, String objectName) throws Exception {
        StatObjectResponse statObjectResponse = statObject(StatObjectArgs.builder()
                .bucket(bucketName)
                .object(objectName)
                .build());
        return statObjectResponse;
    }


    /**
     * 删除目录及目录下文件：注意目录需以/结尾
     *
     * @param bucketName
     * @param path
     */
    public void removeDir(String bucketName, String path) {
        try {
            Iterable<Result<Item>> results = listObjects(bucketName, path);
            List<String> objects = new ArrayList<>();
            for (Result<Item> result : results) {
                objects.add(result.get().objectName());
            }
            removeFiles(bucketName, objects);
        } catch (IOException | MinioException | GeneralSecurityException e) {
            throw new RuntimeException("删除目录异常：" + e.getMessage());
        }
    }

    public void removeFiles(String bucketName, List<String> objects) {
        if (CollectionUtils.isEmpty(objects)) return;
        List<DeleteObject> deleteObjects = objects.stream().map(DeleteObject::new).collect(Collectors.toList());
        try {
            Iterable<Result<DeleteError>> results = super.removeObjects(RemoveObjectsArgs.builder().bucket(bucketName).objects(deleteObjects).build());
            boolean ok = true;
            for (Result<DeleteError> result : results) {
                DeleteError error = result.get();
                log.error("批量删除文件失败, bucket: {}, object: {}, message: {}", error.bucketName(), error.objectName(), error.message());
                ok = false;
            }
            if (!ok) {
                throw new RuntimeException("批量文件删除失败");
            }
        } catch (IOException | MinioException | GeneralSecurityException e) {
            throw new RuntimeException("批量文件删除失败：" + e.getMessage());
        }
    }

    public void copyFile(String sourceBucket, String sourceObject,
                         String targetBucket, String targetObject) {
        try {
            sourceObject = URLDecoder.decode(sourceObject, StandardCharsets.UTF_8.name());
            targetObject = URLDecoder.decode(targetObject, StandardCharsets.UTF_8.name());

            super.copyObject(
                    CopyObjectArgs.builder()
                            .bucket(targetBucket)
                            .object(targetObject)
                            .source(CopySource.builder()
                                    .bucket(sourceBucket)
                                    .object(sourceObject).build())
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("文件复制失败：" + e.getMessage());
        }
    }

    public String getPresignedObjectUrl(String bucket, String object) {
        try {
            String objectName = URLDecoder.decode(object, StandardCharsets.UTF_8.name());
            return super.getPresignedObjectUrl(GetPresignedObjectUrlArgs
                    .builder()
                    .bucket(bucket)
                    .object(objectName)
                    .method(Method.GET)
                    .expiry(10, TimeUnit.MINUTES).build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 递归查询桶下对象
     * @param bucketName 存储桶名称
     * @return
     * @throws Exception
     */
    public Iterable<Result<Item>> recursiveListObjects(String bucketName) {
        boolean flag = existBucket(bucketName);
        if (flag) {
            return listObjects(ListObjectsArgs.builder().bucket(bucketName).recursive(true).build());
        }
        return null;
    }

    /**
     * 列出某个桶中的所有文件名
     * 文件夹名为空时，则直接查询桶下面的数据，否则就查询当前桶下对于文件夹里面的数据
     *
     * @param bucketName 桶名称
     * @param folderName 文件夹名
     * @param isDeep     是否递归查询
     */
    public Iterable<Result<Item>> getBucketAllFile(String bucketName, String folderName, Boolean isDeep) {
        if (!StringUtils.hasLength(folderName)) {
            folderName = "";
        }
        System.out.println(folderName);
        Iterable<Result<Item>> listObjects = listObjects(
                ListObjectsArgs
                        .builder()
                        .bucket(bucketName)
                        .prefix(folderName + "/")
                        .recursive(isDeep)
                        .build());

        return listObjects;
    }

    /**
     * 设置桶策略为 公共可读取
     * 可通过 http://[MinIO服务器地址]/[桶名]/[对象名] 格式访问桶中对象
     * @param bucketName
     * @throws Exception
     */
    public void setBucketPolicy(String bucketName) throws Exception {
        // 使用 Fastjson 创建最外层的 JSON 对象
        JSONObject config = new JSONObject();

        // 设置 "Version"
        config.put("Version", "2012-10-17");

        // 使用 Fastjson 创建 "Statement" 数组
        JSONArray statementArray = new JSONArray();

        // 使用 Fastjson 创建 "Statement" 数组中的第一个对象
        JSONObject statementItem = new JSONObject();

        // 设置 "Effect"
        statementItem.put("Effect", "Allow");

        // 使用 Fastjson 创建并设置 "Principal" 对象
        JSONObject principal = new JSONObject();
        JSONArray aws = new JSONArray();
        aws.add("*");
        principal.put("AWS",aws);
        statementItem.put("Principal", principal);

        // 使用 Fastjson 创建并设置 "Action" 数组
        JSONArray actions = new JSONArray();
        actions.add("s3:GetObject");
        // actions.add("s3:PutObject");
        statementItem.put("Action", actions);

        // 使用 Fastjson 创建并设置 "Resource" 数组
        JSONArray resources = new JSONArray();
        resources.add("arn:aws:s3:::" + bucketName + "/*");
        statementItem.put("Resource", resources);

        // 将第一个对象添加到 "Statement" 数组
        statementArray.add(statementItem);

        // 将 "Statement" 数组添加到最外层的 JSON 对象
        config.put("Statement", statementArray);

        // 打印 JSON 字符串以进行检查
        System.out.println(config.toJSONString());

        // 使用转换后的 JSON 字符串设置存储桶策略
        super.setBucketPolicy(
                SetBucketPolicyArgs.builder()
                        .bucket(bucketName)
                        .config(config.toJSONString())
                        .build()
        );
    }

    /**
     * @param fileName 文件名称
     * @param time     时间
     * @return {@link Map }
     * @Description 获取上传临时签名
     * @Date 2023/06/02
     */
    @SneakyThrows
    public Map getPolicy(String fileName, ZonedDateTime time) {
        PostPolicy postPolicy = new PostPolicy(minioProperties.getBucket(), time);
        postPolicy.addEqualsCondition("key", fileName);
        try {
            Map<String, String> map = super.getPresignedPostFormData(postPolicy);
            HashMap<String, String> map1 = new HashMap<>();
            map.forEach((k, v) -> {
                map1.put(k.replaceAll("-", ""), v);
            });
            map1.put("host", minioProperties.getUrl() + "/" + minioProperties.getBucket());
            return map1;
        } catch (ErrorResponseException e) {
            e.printStackTrace();
        } catch (InsufficientDataException e) {
            e.printStackTrace();
        } catch (InternalException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (InvalidResponseException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (ServerException e) {
            e.printStackTrace();
        } catch (XmlParserException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * @param objectName 对象名称
     * @return {@link String }
     * @Description 获取上传文件的url
     * @Date 2023/06/02
     */
    public String getPolicyUrl(String bucket, String objectName) {
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());

            return super.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucket !=null && bucket.trim()!="" ? bucket : minioProperties.getBucket())
                    .object(objectName)
                    .expiry(7, TimeUnit.DAYS).build());
        } catch (ErrorResponseException e) {
            e.printStackTrace();
        } catch (InsufficientDataException e) {
            e.printStackTrace();
        } catch (InternalException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (InvalidResponseException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (XmlParserException e) {
            e.printStackTrace();
        } catch (ServerException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * @param file     文件
     * @param fileName 文件名称
     * @Description 上传文件
     * @Author IT小辉同学
     * @Date 2023/06/02
     */
    public void upload(MultipartFile file, String fileName) {
        // 使用putObject上传一个文件到存储桶中。
        try {
            InputStream inputStream = file.getInputStream();
            super.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucket())
                    .object(fileName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (ErrorResponseException e) {
            e.printStackTrace();
        } catch (InsufficientDataException e) {
            e.printStackTrace();
        } catch (InternalException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (InvalidResponseException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (ServerException e) {
            e.printStackTrace();
        } catch (XmlParserException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param objectName 对象名称
     * @param time       时间
     * @param timeUnit   时间单位
     * @return {@link String }
     * @Description 根据filename获取文件访问地址
     * @Date 2023/06/02
     */
    public String getUrl(String objectName, int time, TimeUnit timeUnit) {
        String url = null;
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());

            url = super.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioProperties.getBucket())
                    .object(objectName)
                    .expiry(time, timeUnit).build());
        } catch (ErrorResponseException e) {
            e.printStackTrace();
        } catch (InsufficientDataException e) {
            e.printStackTrace();
        } catch (InternalException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (InvalidResponseException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (XmlParserException e) {
            e.printStackTrace();
        } catch (ServerException e) {
            e.printStackTrace();
        }
        return url;
    }


    /**
     * @param objectName 对象文件
     * @return {@link String }
     * @Description 根据文件名和桶获取文件路径
     * @Author IT小辉同学
     * @Date 2023/06/02
     */
    public String getFileUrl(String objectName) {
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());
            return super.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(minioProperties.getBucket())
                    .object(objectName)
                    .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    private Map<String,List<Object>> buildMap(CSVRecord titileRecord, List<CSVRecord> records){
        Map<String,List<Object>> map = new ConcurrentHashMap<>();
        records.parallelStream().forEach(csvRecord -> {
            List<String> titles = titileRecord.toList();
            List<String> contents = csvRecord.toList();
            for (int i = 0; i < titles.size(); i++) {
                String key = titles.get(i);
                String value = contents.get(i);
                map.computeIfAbsent(key, v -> new ArrayList<>()).add(value);
            }
        });
        return map;
    }

    /**
     *  读取minio远程文件内容
     * @param bucket
     * @param objectName 非文件名称，而是文件在bucket全路径
     */
    public Map<String,List<Object>> readCsvFile(String bucket, String objectName){
        Map<String,List<Object>> map;
        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        InputStream inputStream = getInputstream(bucket, objectName);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
            List<CSVRecord> records = csvParser.getRecords();
            CSVRecord titileRecord = records.get(0);
            records.remove(0);
            map = buildMap(titileRecord, records);
        } catch (IOException e) {
            throw new RuntimeException("读取csv文件异常, " + e.getMessage());
        } finally {
            if(inputStream != null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return map;
    }


    /**
     *  读取minio远程文件内容
     * @param bucket
     * @param objectName 非文件名称，而是文件在bucket全路径
     */
    public Map<String,List<Object>> readExcelFile(String bucket, String objectName) {
        long start = System.currentTimeMillis();
        Map<String,List<Object>> map = new LinkedHashMap<>();

        try {
            objectName = URLDecoder.decode(objectName, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("解码失败, " + e.getMessage());
        }
        InputStream inputStream = getInputstream(bucket, objectName);
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row titleRow = sheet.getRow(0);
            Iterator<Cell> cellIterator = titleRow.iterator();
            List<String> titles = Lists.newArrayList();
            while(cellIterator.hasNext()){
                titles.add(cellIterator.next().getStringCellValue());
            }
            sheet.removeRow(titleRow);
            for (Row row : sheet) {
                for (int i = 0; i < titles.size(); i++) {
                    String key = titles.get(i);
                    Cell cell = row.getCell(i);
                    Object cellValue = null;
                    if (cell != null) {
                        CellType cellType = cell.getCellType();
                        switch (cellType){
                            case NUMERIC :
                                cellValue = cell.getNumericCellValue();
                                break;
                            case STRING:
                                cellValue = cell.getStringCellValue();
                                break;
                            case BOOLEAN:
                                cellValue = cell.getBooleanCellValue();
                                break;
                            case BLANK:
                                cellValue = "";
                                break;
                            case FORMULA:
                                cellValue =  cell.getCellFormula();
                                break;
                            case ERROR:
                                cellValue = cell.getErrorCellValue();
                                break;
                            case _NONE:
                                cellValue = null;
                                break;
                        }
                    } else {
                        cellValue = null;
                    }
                    map.computeIfAbsent(key, v -> new ArrayList<>()).add(cellValue);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("执行时间=" + (System.currentTimeMillis() - start)/1000 + "s");
        return map;
    }

}