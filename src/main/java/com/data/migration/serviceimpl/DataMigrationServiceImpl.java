package com.data.migration.serviceimpl;

import com.data.migration.model.DatabaseMetadata;
import com.data.migration.model.TableMetadata;
import com.data.migration.repository.ClickHouseRepository;
import com.data.migration.repository.PostgresRepository;
import com.data.migration.service.DataMigrationService;
import com.data.migration.util.ClickHouseInsertSqlBuilder;
import com.data.migration.util.MigrationConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataMigrationServiceImpl
        implements DataMigrationService {

    private final PostgresRepository postgresRepository;

    private final ClickHouseRepository clickHouseRepository;

    @Override
    public void migrateData(
            JdbcTemplate sourceJdbc,
            JdbcTemplate clickHouseJdbc,
            String databaseName,
            DatabaseMetadata metadata) {

        if (metadata == null ||
                metadata.getTables() == null ||
                metadata.getTables().isEmpty()) {

            log.warn("No tables available for migration");
            return;
        }

        for (TableMetadata table : metadata.getTables()) {

            migrateTable(
                    sourceJdbc,
                    clickHouseJdbc,
                    databaseName,
                    table
            );
        }
    }

    private void migrateTable(
            JdbcTemplate sourceJdbc,
            JdbcTemplate clickHouseJdbc,
            String databaseName,
            TableMetadata table) {

        try {

            String schemaName = table.getSchemaName();

            long totalRows =
                    postgresRepository.getTableCount(
                            sourceJdbc,
                            schemaName,
                            table.getTableName()
                    );

            log.info(
                    "Migrating table {} ({} rows)",
                    table.getTableName(),
                    totalRows
            );

            int offset = 0;

            while (offset < totalRows) {

                List<Map<String, Object>> rows =
                        postgresRepository.fetchTableData(
                                sourceJdbc,
                                schemaName,
                                table.getTableName(),
                                MigrationConstants.DEFAULT_BATCH_SIZE,
                                offset
                        );

                if (rows.isEmpty()) {
                    break;
                }

                String insertSql =
                        ClickHouseInsertSqlBuilder
                                .buildInsertSql(
                                        databaseName,
                                        table
                                );

                clickHouseRepository.insertBatch(
                        clickHouseJdbc,
                        insertSql,
                        rows
                );

                offset +=
                        MigrationConstants.DEFAULT_BATCH_SIZE;

                log.info(
                        "Migrated {} rows from table {}",
                        offset,
                        table.getTableName()
                );
            }

            log.info(
                    "Completed migration for table {}",
                    table.getTableName()
            );

        } catch (Exception ex) {

            log.error(
                    "Failed migration for table {}",
                    table.getTableName(),
                    ex
            );
        }
    }
}