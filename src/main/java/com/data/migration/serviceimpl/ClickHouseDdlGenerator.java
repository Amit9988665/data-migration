package com.data.migration.serviceimpl;

import com.data.migration.mapper.MysqlToClickHouseTypeMapper;
import com.data.migration.mapper.PostgresToClickHouseTypeMapper;
import com.data.migration.model.ColumnMetadata;
import com.data.migration.model.TableMetadata;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ClickHouseDdlGenerator {

    public String generate(
            String sourceDbType,
            String databaseName,
            TableMetadata table) {

        String tableName =
                table.getTableName()
                        .trim()
                        .replace(" ", "_");

        StringBuilder ddl = new StringBuilder();

        ddl.append("CREATE TABLE IF NOT EXISTS ")
                .append(databaseName)
                .append(".")
                .append(tableName)
                .append(" (");

        List<String> cols = new ArrayList<>();

        for (ColumnMetadata column : table.getColumns()) {

            String clickHouseType;

            if ("MYSQL".equalsIgnoreCase(sourceDbType)) {

                clickHouseType =
                        MysqlToClickHouseTypeMapper.map(
                                column.getPostgresType()
                        );

            } else {

                clickHouseType =
                        PostgresToClickHouseTypeMapper.map(
                                column.getPostgresType(),
                                column.isNullable()
                        );
            }

            cols.add(
                    column.getColumnName()
                            + " "
                            + clickHouseType
            );
        }

        ddl.append(String.join(",", cols));

        ddl.append(
                ") ENGINE = MergeTree() ORDER BY tuple()"
        );

        return ddl.toString();
    }
}