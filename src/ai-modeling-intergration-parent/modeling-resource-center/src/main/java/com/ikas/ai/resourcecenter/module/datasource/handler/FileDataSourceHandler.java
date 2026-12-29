package com.ikas.ai.resourcecenter.module.datasource.handler;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.STableTagQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.FileDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.List;

/**
 * @desc: 文件数据源 Handler
 * @author: wx
 * @date: 2023/9/12 13:46
 * @version: V1.0
 */
@Component
public class FileDataSourceHandler implements IDataSourceHandler {

    @Autowired
    private DBDataSourceHandler databaseHandler;
    @Autowired
    private MyMinioClient myMinioClient;
    @Resource(name = "clickhouseDS")
    private DataSource clickhouseDS;

    @Override
    public List<List<Object>> list(DataSource dataSource, DataSourceDataQueryDTO dto) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            dto.setTable(config.getClusterTableName());
            return databaseHandler.list(clickhouseDS, dto);
        }
        if ("csv".equalsIgnoreCase(dataSource.getSubType())) {
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), config.getFilePath())) {
                return DSUtil.listBigCSV(is, dto.getPage(), dto.getSize());
            } catch (IOException e) {
                throw new BusinessException("文件查询异常：文件下载失败：", e);
            }
        } else if ("xlsx".equalsIgnoreCase(dataSource.getSubType())) {
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), config.getFilePath())) {
                return DSUtil.listBigXlsx(is, dto.getPage(), dto.getSize());
            } catch (IOException e) {
                throw new BusinessException("文件查询异常：文件下载失败：", e);
            }
        } else {
            throw new BusinessException("该数据源文件类型不支持查询");
        }
    }

    @Override
    public long count(DataSource dataSource, DataSourceDataQueryDTO dto) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            dto.setTable(config.getClusterTableName());
            return databaseHandler.count(clickhouseDS, dto);
        }

        if ("csv".equalsIgnoreCase(dataSource.getSubType())) {
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), config.getFilePath()); BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(is))) {
                return bufferedReader.lines().count();
            } catch (IOException e) {
                throw new BusinessException("文件统计异常：下载文件异常：", e);
            }
        } else if ("xlsx".equalsIgnoreCase(dataSource.getSubType())) {
            try (InputStream is = myMinioClient.getInputstream(config.getPathPrefix(), config.getFilePath())) {
                return DSUtil.countBigXlsx(is);
            } catch (IOException e) {
                throw new BusinessException("文件统计异常：下载文件异常：", e);
            }
        } else {
            throw new BusinessException("该数据源文件类型不支持查询");
        }
    }

    @Override
    public List<ColumnVO> title(DataSource dataSource, String tableName) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            return databaseHandler.title(clickhouseDS, config.getClusterTableName());
        }
        return Collections.emptyList();
    }

    @Override
    public List<TableInfoVO> tables(DataSource dataSource, TableQueryDTO dto) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        if (StrUtil.isNotBlank(config.getClusterTableName())) {
            return databaseHandler.tables(clickhouseDS, dto);
        }
        return Collections.emptyList();
    }

    @Override
    public List<STableTagInfoVO> tableTags(DataSource dataSource, STableTagQueryDTO dto) {
        return Collections.emptyList();
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.FILE;
    }

}
