package com.ikas.ai.server.module.flow.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author: xu.yi
 * @create time: 2023/10/17
 * @Description: 替换各个数据库 t_model_proc_node_type 表的 function_desc 字段中的&quot; 避免json解析异常
 */
public class DBCharacterEscaping {
    private static final String TABLE_NAME = "t_model_proc_node_type";
    public static void main(String[] args) {
        t_34();
        t_46();
        t_56();
    }


    private static void t_34() {
        String url = "jdbc:mysql://192.168.13.34:3306/ai_model";
        String username = "root";
        String password = "iXnetCOM88";
        Connection connection;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, username, password);
            ResultSet resultSet = connection.prepareStatement("select * from " + TABLE_NAME).executeQuery();
            while (resultSet.next()) {
                // 获取每一行的数据
                Long id = resultSet.getLong("id");
                String functionDesc = resultSet.getString("function_desc");

                if(functionDesc!=null&&functionDesc.contains("&quot;")){
                    // 打印原结果
                    System.out.println("ID: " + id + ", functionDesc: " + functionDesc);

                    String rep = rep(functionDesc);

                    boolean execute = connection.prepareStatement("update " + TABLE_NAME + " set function_desc = '" + rep + "' where id = " + id).execute();
                    System.out.println("替换成功:ID:" + id + ", functionDesc: " + rep);
                }
            }
            resultSet.close();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static void t_46() {
        String url = "jdbc:mysql://192.168.13.46:3306/ai_model";
        String username = "root";
        String password = "iXnetCOM88";
        Connection connection;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, username, password);
            ResultSet resultSet = connection.prepareStatement("select * from " + TABLE_NAME).executeQuery();
            while (resultSet.next()) {
                // 获取每一行的数据
                Long id = resultSet.getLong("id");
                String functionDesc = resultSet.getString("function_desc");

                if(functionDesc!=null&&functionDesc.contains("&quot;")){
                    // 打印原结果
                    System.out.println("ID: " + id + ", functionDesc: " + functionDesc);

                    String rep = rep(functionDesc);

                    boolean execute = connection.prepareStatement("update " + TABLE_NAME + " set function_desc = '" + rep + "' where id = " + id).execute();
                    System.out.println("替换成功:ID:" + id + ", functionDesc: " + rep);
                }
            }
            resultSet.close();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static void t_56() {
        String url = "jdbc:mysql://192.168.13.56:3306/ai_model";
        String username = "root";
        String password = "iXnetCOM88";
        Connection connection;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, username, password);
            ResultSet resultSet = connection.prepareStatement("select * from " + TABLE_NAME).executeQuery();
            while (resultSet.next()) {
                // 获取每一行的数据
                Long id = resultSet.getLong("id");
                String functionDesc = resultSet.getString("function_desc");

                if(functionDesc!=null&&functionDesc.contains("&quot;")){
                    // 打印原结果
                    System.out.println("ID: " + id + ", functionDesc: " + functionDesc);

                    String rep = rep(functionDesc);

                    boolean execute = connection.prepareStatement("update " + TABLE_NAME + " set function_desc = '" + rep + "' where id = " + id).execute();
                    System.out.println("替换成功:ID:" + id + ", functionDesc: " + rep);
                }
            }
            resultSet.close();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    private static String rep(String str){
        int i=0;
        while(str.indexOf("&quot;")!=-1){
            int idx=str.indexOf("&quot;");
            i++;
            String temp = i%2==0?"”":"“";
            str=str.substring(0,idx)+temp+str.substring(idx+6);
        }
        return str;
    }


}