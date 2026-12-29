package com.ikas.ai.server.module.filesystem.service;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.format.FastDateFormat;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ZipUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.vo.ModelFileVO;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.enums.MimeTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.config.HadoopHDFSConfig;
import com.ikas.ai.server.module.filesystem.dao.ModelFileDao;
import com.ikas.ai.server.module.filesystem.dto.ModelFileUse;
import com.ikas.ai.server.module.filesystem.model.ModelFile;
import com.ikas.ai.server.module.model.dao.ModelDao;
import com.ikas.ai.server.module.model.model.dto.ModelFileUploadDTO;
import com.ikas.ai.server.module.model.model.dto.ModelLibraryListVO;
import com.ikas.ai.server.module.model.model.dto.ModelLibraryVO;
import com.ikas.ai.server.module.model.model.entity.Model;
import com.ikas.ai.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 模型文件库
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@Service
@Slf4j
public class ModelFileService extends ServiceImpl<ModelFileDao, ModelFile> {

    @Autowired
    private ModelDao modelDao;

    @Autowired
    private ModelFileDao modelFileDao;

    @Autowired
    private ModelFileUseService modelFileUseService;

    @Autowired
    private HdfsService hdfsService;

    @Autowired
    private HadoopHDFSConfig hadoopHDFSConfig;

    @Value("${model.path}")
    private String modelPath;

    /**
     * 初始化模型目录
     *
     * @param tenantId 租户Id
     * @return 模型路径
     */
    public String initModelLibraryPath(Long tenantId) {
        log.info("initModelLibraryPath: {}", tenantId);
        String filePath = getModelPath(tenantId);
        if (hdfsService.createIfNotPresent(filePath)) {
            return filePath;
        }
        return null;
    }

    /**
     * 删除模型目录
     *
     * @param tenantId 租户Id
     * @return 模型路径
     */
    public String deleteModelLibraryPath(Long tenantId) {
        String filePath = getModelPath(tenantId);
        if (hdfsService.delete(filePath)) {
            return filePath;
        }
        return null;
    }

    /**
     * 构建模型路径
     *
     * @param tenantId 租户Id
     * @return path
     */
    public String getModelPath(Long tenantId) {
        if (tenantId == null) {
            tenantId = 0L;
        }
        return modelPath.replace("$tenantId", String.valueOf(tenantId));
    }

    /**
     * 构建模型路径
     *
     * @param tenantId 租户Id
     * @return path
     */
    public String getModelPath(Long tenantId, String username) {
        if (tenantId == null) {
            tenantId = 0L;
        }
        return modelPath.replace("$tenantId", String.valueOf(tenantId)) + File.separator + username + File.separator + "model";
    }

    /**
     * 查询建模工程下的模型文件列表
     *
     * @param modelProjectId projectId
     * @return
     */
    public List<ModelLibraryVO> queryModelLibrary(Long modelProjectId) {
        List<ModelLibraryVO> voList = new ArrayList<>();
        LambdaQueryWrapper<ModelFile> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ModelFile::getModelProjectId, modelProjectId);
        List<ModelFile> list = modelFileDao.selectList(lambdaQueryWrapper);
        Map<String, List<ModelFile>> commentList = list.stream().collect(Collectors.groupingBy(ModelFile::getFolderName));
        commentList.forEach((k, v) -> {
            ModelLibraryVO vo = new ModelLibraryVO();
            vo.setLabel(k);
            vo.setChildren(v.stream().map(p -> {
                ModelLibraryListVO library = new ModelLibraryListVO();
                BeanUtils.copyProperties(p, library);
                library.setName(p.getFileName());
                library.setLabel(p.getFileName());
                return library;
            }).collect(Collectors.toList()));
            voList.add(vo);
        });

        return voList;
    }


    /**
     * 上传模型文件
     *
     * @param dto
     * @return
     */
    @Transactional
    public Long uploadModelFile(ModelFileUploadDTO dto, MultipartFile uploadFile) {
        /**
         * 1 校验文件必须是压缩文件
         * 2 压缩文件上传到本地
         * 3 解压压缩文件
         * 4 解压后的压缩文件上传到hdfs,删除磁盘文件
         */
        String type = Objects.requireNonNull(uploadFile.getOriginalFilename()).substring(uploadFile.getOriginalFilename().lastIndexOf(".") + 1);
        if (!MimeTypeEnum.ZIP.getExtension().equalsIgnoreCase(type)) {
            throw new BusinessException("请上传zip格式文件");
        }
        final String newName = IdUtil.fastUUID();
        final SysUser loginUser = LoginHelper.getLoginUser();
        final String hdfsPath = getModelPath(loginUser.getTenantId(), loginUser.getUserName());
        File file = new File(hdfsPath, newName + "." + type);
        if (!file.exists()) {
            file.mkdirs();
        }
        try {
            uploadFile.transferTo(file);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new BusinessException("上传文件失败");
        }
        File unzipFile = ZipUtil.unzip(file);
        String path = hdfsPath + File.separator + newName;
        try {
            hdfsService.copyFileToHDFS(false, unzipFile.getPath(), path);
        } finally {
            FileUtil.del(file);
            FileUtil.del(unzipFile);
        }

        Model model = new Model();
        model.setName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyy-MM-dd-HH-mm-ss-SSS")));
        model.setFilePath(hadoopHDFSConfig.getHdfsUrl() + path);
        model.setFileName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyyMMddHHmmssSSS")));
        model.setCreateTime(new Date());
        model.setUpdateTime(new Date());
        model.setCreateBy(loginUser.getUserName());
        model.setTenantId(loginUser.getTenantId());
        model.setType(1);
        model.setModelProjectId(dto.getModelProjectId());
        model.setModelSource(-1);
        modelDao.insert(model);

        ModelFile modelFile = new ModelFile();
        modelFile.setFolderName(dto.getName());
        modelFile.setFilePath(hadoopHDFSConfig.getHdfsUrl() + path);
        modelFile.setFileName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyy-MM-dd-HH-mm-ss-SSS")));
        modelFile.setRealName(uploadFile.getOriginalFilename());
        modelFile.setType(1);
        modelFile.setModelProjectId(dto.getModelProjectId());
        modelFile.setModelId(model.getId());
        modelFileDao.insert(modelFile);
        return modelFile.getId();
    }


    /**
     * 模型集市调用-上传模型文件
     * @return
     */
    public ModelFileVO uploadModelFile(MultipartFile uploadFile) {
        String type = Objects.requireNonNull(uploadFile.getOriginalFilename()).substring(uploadFile.getOriginalFilename().lastIndexOf(".") + 1);
        final String newName = IdUtil.fastUUID();
        SysUser loginUser = LoginHelper.getLoginUser();
        final String hdfsPath = getModelPath(loginUser.getTenantId(), loginUser.getUserName());
        File file = new File(hdfsPath, newName + "." + type);
        try {
            if (!file.exists()) {
                file.mkdirs();
            }
            uploadFile.transferTo(file);
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new BusinessException("上传文件失败");
        }
        String path = hdfsPath + File.separator + newName + "." + type;
        log.info("localFile:{}, hdfsPath:{}", file.getPath(), path);
        try {
            hdfsService.copyFileToHDFS(false, file.getPath(), path);
        } catch (RuntimeException e) {
            log.error("localFile:{}, hdfsPath:{}", file.getPath(), path);
            throw new BusinessException("上传文件失败" + e.getMessage());
        } finally{
            FileUtil.del(file);
        }
        ModelFileVO modelFileVO = new ModelFileVO();
        modelFileVO.setFilePath(hadoopHDFSConfig.getHdfsUrl() + path);
        modelFileVO.setFileName(DateUtil.format(new DateTime(), FastDateFormat.getInstance("yyyy-MM-dd-HH-mm-ss-SSS")));
        modelFileVO.setRealName(uploadFile.getOriginalFilename());
        modelFileVO.setType(1);
        return modelFileVO;
    }


    /**
     * 下载模型仓库
     *
     * @param response
     * @param fileId
     */
    public void downLoadModelLibraryZip(HttpServletResponse response, Long fileId) {
        ModelFile modelFile = modelFileDao.selectById(fileId);
        if (Objects.isNull(modelFile)) {
            throw new BusinessException("该模型不存在！");
        }
        final String lastPath = StringUtils.substringAfterLast(modelFile.getFilePath(), "/");
        final String suffix = lastPath.contains(".") ? lastPath.substring(lastPath.lastIndexOf(".")) : "";
        SysUser loginUser = LoginHelper.getLoginUser();
        // 本地文件
        final String hdfsPath = getModelPath(loginUser.getTenantId(), loginUser.getUserName());
        final String dst = hdfsPath + fileId.toString() + suffix;
        final String zipPath = hdfsPath + modelFile.getFileName().toString() + ".zip";
        try {
            hdfsService.copyToLocalFile(modelFile.getFilePath(), dst);
            ZipUtil.zip(dst.toString(), zipPath);
            FileUtil.downLoad(response, zipPath, false);
        } catch (Exception e) {
            log.error("下载hdfs文件失败", e);
            throw new BusinessException("下载失败！");
        } finally {
            try {
                //将该文件删除
                new File(zipPath).delete();
                FileUtil.deleteFile(dst.toString());
            } catch (IOException e) {
                log.error("删除文件失败,", e);
            }
        }
    }

    /**
     * 模型集市-下载模型仓库
     * @param response
     * @param fileId
     */
    public void downLoadModelLibrary(HttpServletResponse response, Long fileId) {
        ModelFile modelFile = modelFileDao.selectById(fileId);
        if (Objects.isNull(modelFile)) {
            throw new BusinessException("该模型不存在！");
        }
        SysUser loginUser = LoginHelper.getLoginUser();
        //建模中心保存的模型为目录结构，需要下载成zip形式，模型集市中是直接上传的xml和pmml格式的文件
        if (StringUtils.isNotBlank(modelFile.getFolderName()) && modelFile.getModelProjectId()!=null){
            downLoadModelLibraryZip(response, fileId);
            return;
        }
        final String lastPath = StringUtils.substringAfterLast(modelFile.getFilePath(), "/");
        final String suffix = lastPath.contains(".") ? lastPath.substring(lastPath.lastIndexOf(".")) : "";

        // 本地文件
        final String hdfsPath = getModelPath(loginUser.getTenantId(), loginUser.getUserName());
        final String dst = hdfsPath + File.separator + fileId.toString() + suffix;
        log.info("modelFilePath:{}, hdfsPath:{}, dst:{}", modelFile.getFilePath(), hdfsPath, dst);
        try {
            hdfsService.copyToLocalFile(modelFile.getFilePath(), dst);
            FileUtil.downLoad(response, dst, false);
        } catch (Exception e) {
            log.error("下载hdfs文件失败", e);
            throw new BusinessException("下载失败！");
        } finally {
            try {
                //将该文件删除
                FileUtil.deleteFile(dst.toString());
            } catch (IOException e) {
                log.error("删除文件失败,", e);
            }
        }
    }

    /**
     * 删除模型文件
     *
     * @param id id
     */
    public void deleteModelFile(Long id) {
        ModelFile modelFile = modelFileDao.selectById(id);
        if (Objects.isNull(modelFile)) {
            throw new BusinessException("该模型库文件不存在！");
        }
        List<ModelFileUse> modelFileUseList = modelFileUseService.getModelFileUseList(id);
        if (!CollectionUtils.isEmpty(modelFileUseList)) {
            throw new BusinessException("该模型文件被引用,不能删除!");
        }
        if (modelFile.getType() == 2) {
            modelDao.deleteById(modelFile.getModelId());
        }
        modelFileDao.deleteById(id);
        hdfsService.delete(modelFile.getFilePath());
    }
}

