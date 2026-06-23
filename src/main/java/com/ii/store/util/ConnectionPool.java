package com.ii.store.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe custom Connection Pool implemented manually using a Singleton pattern.
 * Manages a fixed number of relational database connections.
 */
public class ConnectionPool {
    private static final Logger logger = LoggerFactory.getLogger(ConnectionPool.class);
    private static ConnectionPool instance;

    private final String url;
    private final String userName;
    private final String password;
    private final BlockingQueue<Connection> freeConnections;
    private final BlockingQueue<Connection> givenAwayConnections;

    private ConnectionPool(final String driver, final String url, final String userName, final String password, final int poolSize) {
        this.url = url;
        this.userName = userName;
        this.password = password;

        this.freeConnections = new LinkedBlockingQueue<>(poolSize);
        this.givenAwayConnections = new LinkedBlockingQueue<>(poolSize);

        try {
            Class.forName(driver);
            for (int i = 0; i < poolSize; i++) {
                freeConnections.add(createConnection());
            }
            logger.info("Connection pool successfully initialized with {} connections.", poolSize);
        } catch (ClassNotFoundException | SQLException exc) {
            logger.error("Critical error during Connection Pool initialization", exc);
            throw new RuntimeException("Failed to initialize database connection pool", exc);
        }
    }

    /**
     * Initializes the Singleton instance of the connection pool.
     */
    public static synchronized void init(final String driver, final String url, final String userName, final String password, final int poolSize) {
        if (instance == null) {
            instance = new ConnectionPool(driver, url, userName, password, poolSize);
        }
    }

    /**
     * Provides the global access point to the ConnectionPool instance.
     *
     * @return the Singleton instance of ConnectionPool
     */
    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {
            throw new IllegalArgumentException("Connection pool is not initialized. Call init() first");
        }
        return instance;
    }

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(url, userName, password);
    }

    /**
     * Takes a free database connection from the pool.
     *
     * @return a active Connection object
     */
    public Connection getConnection() {
        try {
            Connection connection = freeConnections.take();
            givenAwayConnections.put(connection);
            return connection;
        } catch (InterruptedException exc) {
            Thread.currentThread().interrupt();
            logger.error("Thread was interrupted while waiting for a connection", exc);
            throw new RuntimeException("Could not obtain database connection", exc);
        }
    }

    /**
     * Returns a connection back to the pool of free connections.
     *
     * @param connection the connection to be released
     */
    public void releaseConnection(final Connection connection) {
        if (connection != null) {
            if (givenAwayConnections.remove(connection)) {
                freeConnections.add(connection);
            } else {
                logger.warn("Attempted to release a connection not belong to this pool");
            }
        }
    }

    /**
     * Closes all active connections within the pool during application shutdown.
     */
    public void destroyPool() {
        for (Connection con : freeConnections) {
            closeConnection(con);
        }
        for (Connection con : givenAwayConnections) {
            closeConnection(con);
        }
        freeConnections.clear();
        givenAwayConnections.clear();
        logger.info("Connection pool successfully destroyed");
    }

    private void closeConnection(final Connection con) {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException exc) {
            logger.error("Error while closing database connection", exc);
        }
    }
}
