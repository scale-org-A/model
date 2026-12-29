package com.ikas.ai.server.module.filesystem.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.fs.*;
import org.apache.hadoop.fs.permission.FsAction;
import org.apache.hadoop.fs.permission.FsPermission;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.Assert;

import java.io.IOException;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Slf4j
class HdfsServiceTest {

    @Autowired
    private HdfsService hdfsService;

    @Autowired
    private FileSystem fileSystem;

    @Test
    void mkdir() {
    }

    @Test
    void rmdir() {
    }

    @Test
    void listFile() {
    }

    @Test
    void copyFileToHDFS() {
    }

    @Test
    void testCopyFileToHDFS() {
    }

    @Test
    void testCopyFileToHDFS1() {
        hdfsService.copyFileToHDFS(
                false,
                "D:\\app\\fairscheduler.xml",
                "/data/999995/admin/model/fairscheduler.xml");
    }

    @Test
    void getFile() {
    }

    @Test
    void getHDFSNodes() {
    }

    @Test
    void getFileBlockLocations() {
    }

    @Test
    public void getCapti() throws IOException {
        FileStatus fileStatus = fileSystem.getFileStatus(new Path("/spark/jars/zstd-jni-1.5.2-1.jar"));
        long blockSize = fileStatus.getBlockSize();
        long len = fileStatus.getLen(); // 文件能返回具体大小，目录返回0
        System.out.println();

        ContentSummary summary = fileSystem.getContentSummary(new Path("/spark"));
        long fileCount = summary.getFileCount();
        long directoryCount = summary.getDirectoryCount();
        long length = summary.getLength();
        long spaceConsumed = summary.getSpaceConsumed();
        FsStatus status = fileSystem.getStatus();

        ContentSummary summary2 = fileSystem.getContentSummary(new Path("/spark/jars/zstd-jni-1.5.2-1.jar"));

        FileStatus fileStatus1 = fileSystem.getFileStatus(new Path("/spark"));
        long length1 = fileSystem.getLength(new Path("/spark/jars/zstd-jni-1.5.2-1.jar"));
    }

    @Test
    public void getContentSummary() {
        ContentSummary summary = hdfsService.getContentSummary("/spark");
        ContentSummary summary2 = hdfsService.getContentSummary("/spark/jars/zstd-jni-1.5.2-1.jar");
        Assert.notNull(summary, "getContentSummary异常！");
        Assert.notNull(summary2, "getContentSummary异常！");
    }

    @Test
    public void getSpaceConsumed() {
        long spaceConsumed = hdfsService.getSpaceConsumed("/data/1688369153219059714/1231313134439");
        Assert.isTrue(spaceConsumed > 0, "获取目录或者文件所占用的空间（包括副本）异常！");
    }

    @Test
    public void getLength() {
        long length = hdfsService.getLength("/spark");
        Assert.isTrue(length > 0, "获取目录或者文件所占用的空间异常！");
    }

    @Test
    public void getFsStatus() {
        FsStatus fsStatus = hdfsService.getFsStatus();
        Assert.notNull(fsStatus, "获取hdfs状态异常！");
    }

    /**
     * 获取hdfs总容量
     */
    public void getFsCapacity() {
        long fsCapacity = hdfsService.getFsCapacity();
        Assert.isTrue(fsCapacity > 0, "获取hdfs总容量异常！");
    }

    /**
     * @return
     */
    public void getFsUsed() {
        long fsUsed = hdfsService.getFsUsed();
        Assert.isTrue(fsUsed > 0, "获取hdfs已使用容量异常！");
    }

    @Order(1)
    @Test
    void exists() {
        boolean exists = hdfsService.exists("/spark");
        Assert.isTrue(exists, "是否存在某个文件异常！");
    }

    @Test
    void createIfNotPresent() {
        boolean ret = hdfsService.createIfNotPresent("/data/ai");
        Assert.isTrue(ret, "createIfNotPresent结果异常！");
    }

    @Test
    void createIfNotPresent2() throws IOException {
        final String tenantNo = "t_abcd";
        final String userName = "tang.xuandong";
        final String filePath = "/data/ai/" + tenantNo;
        final Path path = new Path(filePath);
        final Path parentPath = path.getParent();
        final Path userPath = new Path(filePath + "/" + userName);
        // 创建父目录
        if (!hdfsService.exists(parentPath)) {
            hdfsService.mkdirs(parentPath);
            fileSystem.setPermission(parentPath, new FsPermission(FsAction.ALL, FsAction.READ_WRITE, FsAction.READ_WRITE));
        }
        // 租户目录
        if (!hdfsService.exists(path)) {
            hdfsService.mkdirs(path);
            fileSystem.setPermission(path, new FsPermission(FsAction.ALL, FsAction.READ_WRITE, FsAction.READ));
        }
        // 用户目录
        if (!hdfsService.exists(userPath)) {
            hdfsService.mkdirs(userPath);
            fileSystem.setPermission(userPath, new FsPermission(FsAction.ALL, FsAction.READ_WRITE, FsAction.READ));
            fileSystem.setOwner(userPath, userName, tenantNo);
        }
        boolean ret = fileSystem.isDirectory(path);
        Assert.isTrue(ret, "createIfNotPresent2结果异常！");

    }

    @Test
    void delete() {
    }

    @Test
    void copyToLocalFile(){
        hdfsService.copyToLocalFile("hdfs://namespace01/data/999999/admin/model/bc226d43-f6a4-41fc-945f-737352796efc.xml",
                "d://a.xml");
    }
}