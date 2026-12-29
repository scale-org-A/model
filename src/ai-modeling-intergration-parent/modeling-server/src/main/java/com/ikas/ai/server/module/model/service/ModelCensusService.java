package com.ikas.ai.server.module.model.service;

import com.ikas.ai.server.module.model.model.ModelDataLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ModelCensusService {

    @Autowired
    @Qualifier(value = "ClickHouseDataSource")
    private DataSource clickhouseDataSource;

    public List<ModelDataLog> getDataLogByNodeLabel(
            Date startTime,
            Date endTime,
            Long flowId,
            Long nodeId,
            String instanceId,
            String label
    ) throws SQLException {
        String sql = "SELECT content,create_time,column_type,label,node_id,instance_id,flow_id FROM model_data_log WHERE 1=1 ";
        if (startTime != null){
                sql = sql + "AND create_time > ? ";
        }
        if (endTime != null){
                sql = sql + "AND create_time < ? ";
        }
        if(flowId != null){
            sql = sql + "AND flow_id = ? ";
        }
        if(nodeId != null){
                sql = sql + "AND node_id = ? ";
        }
        if(instanceId != null){
            sql = sql + "AND instance_id = ? ";
        }
        if(label != null){
                sql = sql + "AND label = ? ";
        }
        Connection connection = clickhouseDataSource.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql);
        int parameterIndex = 1;
        if (startTime != null){
            preparedStatement.setDate(parameterIndex++,new java.sql.Date(startTime.getTime()));
        }
        if (endTime != null){
            preparedStatement.setDate(parameterIndex++,new java.sql.Date(endTime.getTime()));
        }
        if (flowId != null){
            preparedStatement.setLong(parameterIndex++,flowId);
        }
        if(nodeId != null){
            preparedStatement.setLong(parameterIndex++,nodeId);
        }
        if(instanceId != null){
            preparedStatement.setString(parameterIndex++,instanceId);
        }
        if(label != null){
            preparedStatement.setString(parameterIndex++,label);
        }
        ResultSet resultSet = preparedStatement.executeQuery();
        ArrayList<ModelDataLog> list = new ArrayList<>();
        while(resultSet.next()){
            list.add(
              new ModelDataLog()
                      .setCreateTime(new Date(resultSet.getTimestamp("create_time").getTime()))
                      .setContent(resultSet.getString("content"))
                      .setColumnType(resultSet.getString("column_type"))
                      .setLabel(resultSet.getString("label"))
                      .setNodeId(resultSet.getLong("node_id"))
                      .setFlowId(resultSet.getLong("flow_id"))
                      .setInstanceId(resultSet.getString("instance_id"))
            );
        }
        resultSet.close();
        preparedStatement.close();
        connection.close();
        return list;
    }

    public void insertBatch(List<ModelDataLog> dataLogs) throws Exception {
        String sql = "INSERT INTO model_data_log (create_time,node_id,instance_id,label,content) VALUES (?,?,?,?,?,?)";
        Connection connection = clickhouseDataSource.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql);
        for (ModelDataLog log :
                dataLogs) {
            preparedStatement.setDate(1,new java.sql.Date(log.getCreateTime().getTime()));
            preparedStatement.setLong(2,log.getNodeId());
            preparedStatement.setString(3,log.getInstanceId());
            preparedStatement.setString(4,log.getLabel());
            preparedStatement.setString(5,log.getContent());
            preparedStatement.setString(6,log.getColumnType());
            preparedStatement.addBatch();
        }
        preparedStatement.executeBatch();
        preparedStatement.close();
    }

}
