package com.ikas.ai.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPClientConfig;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.io.CopyStreamAdapter;
import org.apache.commons.net.io.CopyStreamEvent;
import org.apache.commons.net.io.Util;
import org.apache.commons.net.util.Base64;

import java.io.*;
import java.net.SocketException;

/**
 * FTP连接处理工具类
 * @author HXH
 */
@Slf4j
public class FtpClientUtil {

    private String hostname = "";
    private String username = "";
    private String password = "";
    private int port;
    private String os = "";

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    private final FTPClient ftpClient;
    private int reply;

    public FtpClientUtil(String hostname, String username, String password, int port, String os) {
        this.hostname = hostname;
        this.username = username;
        this.password = password;
        this.port = port;
        this.os = os;
        ftpClient = new FTPClient();
        // 缓存大小-1M
        ftpClient.setBufferSize(1024 * 1024);
        ftpClient.setControlEncoding("UTF-8");
        FTPClientConfig config = new FTPClientConfig(os);
        config.setRecentDateFormatStr("yyyy-MM-dd HH:mm:SS");
        ftpClient.configure(config);
    }

    /**
     * 将remoteFile存储到localFile中， 和下载功能类似
     * @param localFile
     * @param remoteFile
     * @throws IOException
     */
    public void storeFile(String localFile, String remoteFile) throws IOException {
        try (InputStream inFile = ftpClient.retrieveFileStream(remoteFile);
             InputStream input = new BufferedInputStream(inFile, ftpClient.getBufferSize())) {
            reply = ftpClient.getReplyCode();
            if (FTPReply.FILE_STATUS_OK != reply) {
                log.error("FTPClient storeFile fail : reply[" + reply + "]");
                throw new IOException("FTP服务器,不存在此文件");
            }
            File file = new File(localFile);
            File parentFile = file.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            try (OutputStream output = new FileOutputStream(file)) {
                Util.copyStream(input, output, ftpClient.getBufferSize(), CopyStreamEvent.UNKNOWN_STREAM_SIZE,
                        new CopyStreamAdapter() {
                            @Override
                            public void bytesTransferred(long totalBytesTransferred, int bytesTransferred,
                                                         long streamSize) {
                                // Your progress Control code here
                            }
                        });
                ftpClient.completePendingCommand();
                output.flush();
            }
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 登录FTP服务器
     * @throws IOException
     * @throws SocketException
     */
    public void login() throws IOException {
        if (port == 0) {
            ftpClient.connect(hostname);
        } else {
            ftpClient.connect(hostname, port);
        }
        ftpClient.login(username, password);
        // 设置传送文件类型-二进制文件
        ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
        // 设置日志输出方式-log
        // ftpClient.addProtocolCommandListener(new logCommandListener(log));
        reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            log.error("FTPClient login fail hostname[{}], port[{}], username[{}], password[{}]", hostname, port, username, password);
            throw new SocketException(String.format(
                    "FTPClient login fail hostname[%s], port[%s], username[%s], password[%s], FTP server refused connection.", hostname, port, username, password));
        }
        //部分系统不进入被动模式client接口会堵住
        ftpClient.enterLocalPassiveMode();
        log.info("FTPClient login sucess hostname[{}], port[{}], username[{}], password[{}]", hostname, port, username, password);
    }

    /**
     * 登出FTP服务器
     * @throws IOException
     */
    public void logout() throws IOException {
        ftpClient.logout();
        if (ftpClient.isConnected()) {
            ftpClient.disconnect();
        }
        log.info("FTPClient logout sucess hostname[{}], port[{}], username[{}], password[{}]", hostname, port, username, password);
    }

    public void copyFile(String localPath, String remotePath) throws IOException {
        FtpClientUtil ftp = new FtpClientUtil(hostname, username, password, port, os);
        ftp.storeFile(localPath, remotePath);
    }

    /**
     * 下载FTP上的文件夹下的文件
     * @param remotePath
     * @param localPath
     * @throws IOException
     */
    public void downloadFiles(String remotePath, String localPath) throws IOException {
        FTPFile[] files = null;
        String separator = "/";
        boolean changedir = ftpClient.changeWorkingDirectory(remotePath);
        if (changedir) {
            files = ftpClient.listFiles();
            for (FTPFile ff : files) {
                if (!ff.isDirectory()) {
                    String localFile = localPath + separator + ff.getName();
                    String remoteFile = remotePath + separator + ff.getName();
                    log.info(">>>>>[download]localFile:" + localFile + " remoteFile:" + remoteFile);
                    storeFile(localFile, remoteFile);
                }
            }
        }
    }

    /**
     * 下载整个文件夹
     * @param remotePath
     * @param localPath
     * @throws IOException
     */
    public void downloadDiffFiles(String remotePath, String localPath) throws IOException {
        FTPFile[] fs = ftpClient.listFiles(remotePath);
        String separator = "/";
        for (FTPFile ff : fs) {
            if (ff.isDirectory()) {
                downloadDiffFiles(remotePath + separator + ff.getName(), localPath + "/" + ff.getName());
            } else {
                String localFile = localPath + separator + ff.getName();
                String remoteFile = remotePath + separator + ff.getName();
                log.info("##[download]localFile:" + localFile + " remoteFile:" + remoteFile);
                storeFile(localFile, remoteFile);
            }
        }
    }

    /**
     * 下载指定文件到本地
     * @param remoteFile
     * @param fileName
     * @param localPath
     * @throws IOException
     */
    public boolean downloadFtpFile(String remoteFile, String fileName, String localPath) throws IOException {
        boolean isSuccess = true;
        reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            ftpClient.disconnect();
            return false;
        }
        ftpClient.changeWorkingDirectory(remoteFile); // 转移到FTP服务器目录
        FTPFile[] fs = ftpClient.listFiles();
        int count = 0;
        for (FTPFile ff : fs) {
            if (ff.getName().equals(fileName)) {
                File localFile = new File(localPath + File.separatorChar + ff.getName());
                OutputStream is = new FileOutputStream(localFile);
                ftpClient.retrieveFile(ff.getName(), is);
                is.close();
                break;
            }
            count++;
        }
        if (fs.length == count) {
            isSuccess = false;
            log.debug(remoteFile + File.separatorChar + fileName + " does not exist.");
        }
        return isSuccess;
    }

    /**
     * @param remotePath 远程目录
     * @param fileName   文件名称
     * @return String    返回base64字符串
     * @throws
     * @Title: downloadFtpFileWithinBase64
     * @Description: 下载指定文件并转换成base64
     */
    public String downloadFtpFileWithinBase64(String remotePath, String fileName) throws IOException {
        String base64 = null;
        reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            ftpClient.disconnect();
            return base64;
        }
        ftpClient.changeWorkingDirectory(remotePath); // 转移到FTP服务器目录

        InputStream inputStream = ftpClient.retrieveFileStream(fileName);
        ftpClient.getReply();

        // 获取返回在不阻塞的情况下能读取的字节数，正常情况是文件的大小
        byte[] bytes = new byte[inputStream.available()];
        inputStream.read(bytes);//将文件数据读到字节数组中
        // 将字节数组转成base64字符串
        base64 = Base64.encodeBase64String(bytes);

        return base64;
    }

    /**
     * 上传文件到FTP
     * @param remoteFileName
     * @param fileName
     * @param localPath
     * @throws IOException
     */
    @SuppressWarnings("resource")
    public void uploadFtpFile(String remoteFileName, String fileName, String localPath) throws IOException {
        File file = new File(localPath + fileName);
        if (!file.exists()) {
            throw new IOException(localPath + fileName + "; 文件不存在!");
        }
        try (FileInputStream input = new FileInputStream(file)) {
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftpClient.disconnect();
                return;
            }
            ftpClient.changeWorkingDirectory(remoteFileName);
            ftpClient.storeFile(fileName, input);
        }
    }

    public static void main(String[] args) throws IOException {
        FtpClientUtil ftpClient = new FtpClientUtil("10.72.7.62", "root", "lwdhcp", 21,
                FTPClientConfig.SYST_UNIX);
        ftpClient.login();
        //ftpClient.downloadFiles("/v2para/pubmodule/", "c:/temp1/");
        //ftpClient.downloadDiffFiles("/v2para/pubmodule/", "c:/temp1/");
        //ftpClient.uploadFtpFile("/v2para/pubmodule/", "it_dev_id2.xml", "c:/temp/");
        // ftpClient.downloadFtpFile("/v2para/pubmodule/", "it_vpn_para.xml", "d:/");
        ftpClient.storeFile("d:/it_vpn_para.xml", "/v2para/pubmodule/it_vpn_para.xml");
        ftpClient.logout();
    }
}
