package com.data.migration.repositoryimpl;

import com.data.migration.repository.ClickHouseRepository;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Repository
public class ClickHouseRepositoryImpl
        implements ClickHouseRepository {

    @Override
    public void createDatabase(
            JdbcTemplate jdbc,
            String databaseName) {

        jdbc.execute(
                "CREATE DATABASE IF NOT EXISTS " + databaseName
        );
    }

    @Override
    public void createTable(
            JdbcTemplate jdbc,
            String ddl) {

        jdbc.execute(ddl);
    }

    @Override
    public boolean tableExists(
            JdbcTemplate jdbc,
            String databaseName,
            String tableName) {

        Integer count =
                jdbc.queryForObject(
                        """
                        SELECT COUNT(*)
                        FROM system.tables
                        WHERE database = ?
                        AND name = ?
                        """,
                        Integer.class,
                        databaseName,
                        tableName
                );

        return count != null && count > 0;
    }

    @Override
    public boolean testConnection(
            JdbcTemplate jdbc) {

        try {

            jdbc.queryForObject(
                    "SELECT 1",
                    Integer.class
            );

            return true;

        } catch (Exception ex) {

            return false;
        }
    }

    @Override
    public void insertBatch(
            JdbcTemplate jdbc,
            String insertSql,
            List<Map<String, Object>> rows) {

        if (rows == null || rows.isEmpty()) {
            return;
        }

        List<String> columns =
                rows.get(0)
                        .keySet()
                        .stream()
                        .toList();

        jdbc.batchUpdate(
                insertSql,
                new BatchPreparedStatementSetter() {

                    @Override
                    public void setValues(
                            PreparedStatement ps,
                            int i) throws SQLException {

                        Map<String, Object> row = rows.get(i);

                        for (int j = 0; j < columns.size(); j++) {

                            ps.setObject(
                                    j + 1,
                                    row.get(columns.get(j))
                            );
                        }
                    }

                    @Override
                    public int getBatchSize() {
                        return rows.size();
                    }
                }
        );
    }
}