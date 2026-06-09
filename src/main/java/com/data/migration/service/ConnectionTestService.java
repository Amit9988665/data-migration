package com.data.migration.service;

import com.data.migration.model.DatabaseConnectionDTO;

public interface ConnectionTestService {

    boolean testPostgresConnection(
            DatabaseConnectionDTO connection
    );

    boolean testClickHouseConnection(
            DatabaseConnectionDTO connection
    );
}