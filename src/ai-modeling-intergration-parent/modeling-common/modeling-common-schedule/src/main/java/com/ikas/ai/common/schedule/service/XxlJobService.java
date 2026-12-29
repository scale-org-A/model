package com.ikas.ai.common.schedule.service;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.schedule.entity.DefaultXxlJobAddParam;
import com.ikas.ai.common.schedule.entity.XxlJobInfo;
import com.ikas.ai.common.schedule.entity.XxlJobInfoAddParam;
import org.apache.commons.httpclient.HttpException;

import java.io.IOException;

/**
 * XxlJobService
 *
 * @author dbh
 */
public interface XxlJobService {


    /**
     * 登录验证
     *
     * @param userName
     * @param password
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public String login(String userName, String password) throws HttpException, IOException;


    /**
     * 查询现有的任务（可以关注这个整个调用链，可以自己模仿着写其他的拓展接口）
     *
     * @param requestInfo
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public JSONObject pageList(JSONObject requestInfo) throws HttpException, IOException;


    /**
     * 新增/编辑任务
     *
     * @param xxlJobInfo
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public JSONObject add(XxlJobInfo xxlJobInfo) throws IOException;

    /**
     * 通过必要参数添加job，其它参数和通过网页添加job的默认参数一样
     *
     * @param addParam
     * @return
     */
    Integer add(XxlJobInfoAddParam addParam) throws IOException;

    /**
     * 通过必要参数添加job，其它参数和通过网页添加job的默认参数一样。但是可以修改默认参数
     *
     * @param defaultXxlJobAddParam
     * @return
     */
    Integer add(DefaultXxlJobAddParam defaultXxlJobAddParam) throws IOException;

    /**
     * 删除任务
     *
     * @param id
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public JSONObject deleteJob(int id) throws HttpException, IOException;


    /**
     * 开始任务
     *
     * @param id
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public JSONObject startJob(int id) throws HttpException, IOException;

    /**
     * 停止任务
     *
     * @param id
     * @return
     * @throws HttpException
     * @throws IOException
     */
    public JSONObject stopJob(int id) throws HttpException, IOException;


}
