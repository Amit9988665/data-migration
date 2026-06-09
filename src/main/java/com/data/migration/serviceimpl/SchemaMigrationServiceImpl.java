package com.data.migration.serviceimpl;

import com.data.migration.model.DatabaseMetadata;
import com.data.migration.model.TableMetadata;
import com.data.migration.repository.ClickHouseRepository;
import com.data.migration.service.SchemaMigrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SchemaMigrationServiceImpl
        implements SchemaMigrationService {

    private final ClickHouseRepository clickHouseRepository;

    private final ClickHouseDdlGenerator clickHouseDdlGenerator;

    @Override
    public void migrateSchema(
            JdbcTemplate clickHouseJdbc,
            String sourceDbType,
            String databaseName,
            DatabaseMetadata metadata) {

        for (TableMetadata table : metadata.getTables()) {


            String ddl =
                    clickHouseDdlGenerator.generate(
                            sourceDbType,
                            databaseName,
                            table
                    );

            clickHouseRepository.createTable(
                    clickHouseJdbc,
                    ddl
            );
        }
    }
}