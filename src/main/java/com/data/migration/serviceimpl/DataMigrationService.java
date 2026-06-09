package com.data.migration.serviceimpl;

import com.data.migration.model.DatabaseMetadata;
import org.springframework.jdbc.core.JdbcTemplate;

public interface DataMigrationService {

    void migrateData(
            JdbcTemplate sourceJdbc,
            JdbcTemplate clickHouseJdbc,
            String databaseName,
            DatabaseMetadata metadata
    );
}