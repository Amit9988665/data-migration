package com.data.migration.service;

import com.data.migration.model.DatabaseMetadata;
import org.springframework.jdbc.core.JdbcTemplate;

public interface SchemaMigrationService {

    void migrateSchema(
            JdbcTemplate clickHouseJdbc,
            String sourceDbType,
            String databaseName,
            DatabaseMetadata metadata
    );
}