package com.data.migration.serviceimpl;

import com.data.migration.config.ClickHouseJdbcFactory;
import com.data.migration.config.PostgresJdbcFactory;
import com.data.migration.model.DatabaseConnectionDTO;
import com.data.migration.service.ConnectionTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConnectionTestServiceImpl
        implements ConnectionTestService {

    private final PostgresJdbcFactory postgresFactory;
    private final ClickHouseJdbcFactory clickHouseFactory;

    @Override
    public boolean testPostgresConnection(
            DatabaseConnectionDTO connection) {

        try {

            JdbcTemplate jdbc =
                    postgresFactory.create(connection);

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
    public boolean testClickHouseConnection(
            DatabaseConnectionDTO connection) {

        try {

            JdbcTemplate jdbc =
                    clickHouseFactory.create(connection);

            jdbc.queryForObject(
                    "SELECT 1",
                    Integer.class
            );

            return true;

        } catch (Exception ex) {
            return false;
        }
    }
}