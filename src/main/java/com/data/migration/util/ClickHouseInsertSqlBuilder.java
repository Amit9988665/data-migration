package com.data.migration.util;

import com.data.migration.model.ColumnMetadata;
import com.data.migration.model.TableMetadata;

import java.util.stream.Collectors;

public final class ClickHouseInsertSqlBuilder {

    private ClickHouseInsertSqlBuilder() {
    }

    public static String buildInsertSql(
            String databaseName,
            TableMetadata table) {

        String columns =
                table.getColumns()
                        .stream()
                        .map(ColumnMetadata::getColumnName)
                        .collect(Collectors.joining(","));

        String placeholders =
                table.getColumns()
                        .stream()
                        .map(c -> "?")
                        .collect(Collectors.joining(","));

        return """
                INSERT INTO %s.%s (%s)
                VALUES (%s)
                """
                .formatted(
                        databaseName,
                        table.getTableName(),
                        columns,
                        placeholders
                );
    }
}