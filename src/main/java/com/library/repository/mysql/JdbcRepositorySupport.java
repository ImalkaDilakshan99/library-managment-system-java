package com.library.repository.mysql;

import com.library.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

/** Shared connection and error handling for the MySQL repositories. */
abstract class JdbcRepositorySupport {
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    protected IllegalStateException databaseError(String operation, SQLException cause) {
        return new IllegalStateException("Database error while " + operation, cause);
    }
}
