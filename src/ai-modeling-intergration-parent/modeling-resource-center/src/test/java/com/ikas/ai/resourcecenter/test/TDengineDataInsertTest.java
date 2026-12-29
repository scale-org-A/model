package com.ikas.ai.resourcecenter.test;

import com.taosdata.jdbc.TSDBDriver;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class TDengineDataInsertTest {

    private static final String USER = "root";
    private static final String PASS = "taosdata";
    private static final String DB_URL = "jdbc:TAOS-RS://192.168.12.47:6041/test?user="+USER+"&password="+PASS;


    private static final String SQL_INSERT = "INSERT INTO test.mv102zc(`ts`, `pt002`, `pt003`, `pt004`, `pt006`, `mv102zc`) VALUES (now, ?, ?, ? ,? ,?)";

    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(TDengineDataInsertTest::writeDataToDB, 0, 1, TimeUnit.SECONDS);
    }

    private static void writeDataToDB() {
        Properties connProps = new Properties();
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_CHARSET, "UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_LOCALE, "en_US.UTF-8");
        connProps.setProperty(TSDBDriver.PROPERTY_KEY_TIME_ZONE, "UTC-8");

        try (Connection conn = DriverManager.getConnection(DB_URL, connProps)) {
            PreparedStatement pstmt = conn.prepareStatement(SQL_INSERT);
            pstmt.setDouble(1, generateRandomNumber());
            pstmt.setDouble(2, generateRandomNumber());
            pstmt.setDouble(3, generateRandomNumber());
            pstmt.setDouble(4, generateRandomNumber());
            pstmt.setDouble(5, generateRandomNumber());
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("Wrote " + rowsAffected + " row(s) to the database.");
        } catch (Exception e) {
            System.err.println("Error writing data to database: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private static double generateRandomNumber() {
        return ThreadLocalRandom.current().nextDouble(10, 51);
    }

}
