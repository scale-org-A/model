package com.ikas.ai.server.module.filesystem.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hadoop.fs.*;
import org.apache.hadoop.hdfs.DistributedFileSystem;
import org.apache.hadoop.hdfs.protocol.DatanodeInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@Slf4j
public class HdfsService {

    @Autowired
    private FileSystem fileSystem;

    /**
     * 创建hdfs目录
     *
     * @param path path
     */
    public boolean mkdirs(String path) {
        return mkdirs(new Path(path));
    }

    /**
     * 创建hdfs目录
     *
     * @param path path
     */
    public boolean mkdirs(Path path) {
        try {
            fileSystem.mkdirs(path);
            return true;
        } catch (IllegalArgumentException | IOException e) {
            log.error("创建hdfs目录失败 {}", e.getMessage());
        }
        return false;
    }

    /**
     * 删除文件或者文件目录
     *
     * @param path path
     */
    public void rmdir(String path) {
        try {
            // 删除文件或者文件目录  delete(Path f) 此方法已经弃用
            fileSystem.delete(new Path(path), true);
        } catch (IllegalArgumentException | IOException e) {
            log.error("删除hdfs目录失败", e);
        }
    }


    /**
     * 根据filter获取目录下的文件
     *
     * @param path       hdfs path
     * @param pathFilter filter
     * @return String[]
     */
    public String[] listFile(String path, PathFilter pathFilter) {
        String[] files = new String[0];
        try {
            FileStatus[] status;
            if (pathFilter != null) {
                status = fileSystem.listStatus(new Path(path), pathFilter);
            } else {
                status = fileSystem.listStatus(new Path(path));
            }
            // 获取目录下的所有文件路径, 转换String[]
            Path[] listedPaths = FileUtil.stat2Paths(status);
            if (listedPaths != null && listedPaths.length > 0) {
                files = new String[listedPaths.length];
                for (int i = 0; i < files.length; i++) {
                    files[i] = listedPaths[i].toString();
                }
            }
        } catch (IllegalArgumentException | IOException e) {
            log.error("根据filter获取目录下的文件", e);
        }
        return files;
    }

    /**
     * 文件上传至 HDFS
     *
     * @param delSrc    指是否删除源文件
     * @param overwrite 是否覆盖目标文件
     * @param srcFile   源文件，上传文件路径
     * @param destPath  hdfs的目的路径
     */
    public void copyFileToHDFS(boolean delSrc, boolean overwrite, String srcFile, String destPath) {
        Path srcPath = new Path(srcFile);
        Path dstPath = new Path(destPath);
        try {
            fileSystem.copyFromLocalFile(delSrc, overwrite, srcPath, dstPath);
        } catch (IOException e) {
            log.error("文件上传至HDFS异常{}", e.getMessage(), e);
        }
    }

    /**
     * 上传文件到hdfs
     */
    public void copyFileToHDFS(boolean delSrc, String srcFile, String destPath) {
        Path srcPath = new Path(srcFile);
        Path dstPath = new Path(destPath);
        try {
            fileSystem.copyFromLocalFile(delSrc, srcPath, dstPath);
        } catch (IOException e) {
            log.error("文件上传至HDFS异常:{}", e.getMessage(), e);
            throw new RuntimeException("文件上传至HDFS异常:{}" + e.getMessage());
        }
    }

    /**
     * 上传文件到hdfs
     */
    public void copyFileToHDFS(String src, String uploadPath) {
        Path srcPath = new Path(src);
        Path dstPath = new Path(uploadPath);
        try {
            fileSystem.copyFromLocalFile(false, srcPath, dstPath);
        } catch (IOException e) {
            log.error("文件上传至HDFS异常:{}", e.getMessage(), e);
        }
    }

    /**
     * 上传文件到hdfs
     */
    public void copyToLocalFile(String src, String dest) {
        Path srcPath = new Path(src);
        Path dstPath = new Path(dest);
        try {
            fileSystem.copyToLocalFile(false, srcPath, dstPath);
        } catch (IOException e) {
            log.error("文件上传至HDFS异常:{}", e.getMessage(), e);
        }
    }

    /**
     * 从HDFS下载文件
     *
     * @param srcFile  hdfs路径
     * @param destPath 文件下载后,存放地址
     */
    public void getFile(String srcFile, String destPath) {
        Path srcPath = new Path(srcFile);
        Path dstPath = new Path(destPath);
        try {
            fileSystem.copyToLocalFile(srcPath, dstPath);
        } catch (IOException e) {
            log.error("从HDFS下载文件异常:{}", e.getMessage(), e);
        }
    }

    /**
     * 获取HDFS集群节点信息
     *
     * @return DatanodeInfo[]
     */
    public DatanodeInfo[] getHDFSNodes() {
        try {
            DistributedFileSystem hdfs = (DistributedFileSystem) fileSystem;
            return hdfs.getDataNodeStats();
        } catch (IOException e) {
            log.error("获取HDFS集群节点信息异常:{}", e.getMessage(), e);
        }
        return new DatanodeInfo[0];
    }

    /**
     * 查找某个文件在 HDFS集群的位置
     *
     * @param filePath hdfs文件路径
     * @return BlockLocation[]
     */
    public BlockLocation[] getFileBlockLocations(String filePath) {
        try {
            Path path = new Path(filePath);
            FileStatus filestatus = fileSystem.getFileStatus(path);
            return fileSystem.getFileBlockLocations(filestatus, 0, filestatus.getLen());
        } catch (IOException e) {
            log.error("查找某个文件在 HDFS集群的位置异常:{}", e.getMessage(), e);
        }
        return new BlockLocation[0];
    }

    /**
     * 获取内容摘要
     *
     * @param filePath 文件或者目录
     * @return ContentSummary
     */
    public ContentSummary getContentSummary(String filePath) {
        if (StringUtils.isNotBlank(filePath)) {
            try {
                Path path = new Path(filePath);
                if (exists(path)) {
                    return fileSystem.getContentSummary(path);
                }
            } catch (IOException e) {
                log.error("获取内容摘要 异常:{}", e.getMessage(), e);
            }
        }
        return null;
    }

    /**
     * 获取目录或者文件所占用的空间（包括副本）
     *
     * @param filePath 文件或者目录
     * @return byte
     */
    public long getSpaceConsumed(String filePath) {
        ContentSummary summary = getContentSummary(filePath);
        if (summary != null) {
            return summary.getSpaceConsumed();
        }
        return 0L;
    }

    /**
     * 获取目录或者文件大小
     *
     * @param filePath 文件或者目录
     * @return byte
     */
    public long getLength(String filePath) {
        ContentSummary summary = getContentSummary(filePath);
        if (summary != null) {
            return summary.getLength();
        }
        return 0L;
    }

    /**
     * 获取hdfs状态（）
     *
     * @return FsStatus
     */
    public FsStatus getFsStatus() {
        try {
            return fileSystem.getStatus();
        } catch (IOException e) {
            log.error("获取内容摘要 异常:{}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 获取hdfs总容量
     */
    public long getFsCapacity() {
        return getFsStatus().getCapacity();
    }

    /**
     * 获取hdfs已使用容量
     */
    public long getFsUsed() {
        return getFsStatus().getUsed();
    }

    /**
     * 是否存在某个文件
     *
     * @param path path
     * @return bool
     */
    public boolean exists(String path) {
        return exists(new Path(path));
    }

    /**
     * 是否存在某个文件
     *
     * @param path path
     * @return bool
     */
    public boolean exists(Path path) {
        try {
            return fileSystem.exists(path);
        } catch (Exception e) {
            log.error("检测是否存在某个文件异常:{}", e.getMessage(), e);
        }
        return false;
    }

    /**
     * 创建目录（如果不存在）
     *
     * @param filePath hdfs文件路径
     * @return bool
     */
    public boolean createIfNotPresent(String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return false;
        }
        try {
            Path path = new Path(filePath);
            if (!exists(path)) {
                mkdirs(path);
            }
            if (fileSystem.isDirectory(path)) {
                return true;
            }
        } catch (Exception e) {
            log.error("创建目录（如果不存在）", e);
        }
        return false;
    }

    /**
     * 删除文件
     *
     * @param path path
     * @return bool
     */
    public boolean delete(String path) {
        try {
            return fileSystem.delete(new Path(path), true);
        } catch (IOException e) {
            log.info("删除hdfs文件失败", e);
        }
        return false;
    }
}

