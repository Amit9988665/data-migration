package com.data.migration.repository;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

public interface PostgresRepository {

    List<String> getTables(
            JdbcTemplate jdbcTemplate,
            String schemaName
    );

    List<Map<String, Object>> fetchTableData(
            JdbcTemplate jdbcTemplate,
            String schemaName,
            String tableName,
            int limit,
            int offset
    );

    Long getTableCount(
            JdbcTemplate jdbcTemplate,
            String schemaName,
            String tableName
    );

    boolean testConnection(
            JdbcTemplate jdbcTemplate
    );
}