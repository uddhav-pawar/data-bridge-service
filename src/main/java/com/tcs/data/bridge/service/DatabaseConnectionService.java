package com.tcs.data.bridge.service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tcs.data.bridge.entities.DbConnectionConfig;

@Service
public class DatabaseConnectionService {

    public boolean testConnection(DbConnectionConfig config) {
        try (Connection connection = DriverManager.getConnection(
                config.getUrl(), config.getUsername(), config.getPassword())) {
            return connection.isValid(5); // 5 seconds timeout
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<String> listTables(DbConnectionConfig config) {
        List<String> tables = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(
                config.getUrl(), config.getUsername(), config.getPassword())) {

            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet rs =  metaData.getTables(config.getSchemaName(), null, "%", new String[]{"TABLE"});

            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return tables;
    }
}