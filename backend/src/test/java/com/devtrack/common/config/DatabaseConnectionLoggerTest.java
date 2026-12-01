package com.devtrack.common.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link DatabaseConnectionLogger}.
 */
@ExtendWith(MockitoExtension.class)
class DatabaseConnectionLoggerTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private DatabaseMetaData metaData;

    @InjectMocks
    private DatabaseConnectionLogger logger;

    @Test
    void run_WhenConnectionIsValid_ShouldCheckCatalogAndMetadata() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(5)).thenReturn(true);
        when(connection.getCatalog()).thenReturn("devtrack_db");
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getURL()).thenReturn("jdbc:mysql://localhost:3306/devtrack_db");

        logger.run(new DefaultApplicationArguments());

        verify(connection).isValid(5);
        verify(connection).getCatalog();
        verify(connection).close();
    }

    @Test
    void run_WhenConnectionIsInvalid_ShouldStillCloseConnection() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(5)).thenReturn(false);

        logger.run(new DefaultApplicationArguments());

        verify(connection).isValid(5);
        verify(connection).close();
    }

    @Test
    void run_WhenSqlExceptionOccurs_ShouldHandleGracefully() throws Exception {
        when(dataSource.getConnection()).thenThrow(new SQLException("Connection refused"));

        logger.run(new DefaultApplicationArguments());

        verify(dataSource).getConnection();
    }
}

