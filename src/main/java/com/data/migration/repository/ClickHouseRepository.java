package com.data.migration.repository;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

public interface ClickHouseRepository {

    void createDatabase(
            JdbcTemplate jdbc,
            String databaseName
    );

    void createTable(
            JdbcTemplate jdbc,
            String ddl
    );

    void insertBatch(
            JdbcTemplate jdbc,
            String insertSql,
            List<Map<String,Object>> rows
    );

    boolean tableExists(
            JdbcTemplate jdbc,
            String databaseName,
            String tableName
    );

    boolean testConnection(
            JdbcTemplate jdbc
    );
}