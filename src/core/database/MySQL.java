package core.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.configuration.file.FileConfiguration;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * Database connection manager using HikariCP connection pool.
 * Provides efficient connection pooling and automatic reconnection.
 */
public class MySQL {

    private static HikariDataSource dataSource;
    private final Logger logger;

    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;
    
    // Pool configuration
    private final int maximumPoolSize;
    private final int minimumIdle;
    private final long connectionTimeout;
    private final long idleTimeout;
    private final long maxLifetime;

    /**
     * Constructor with default pool settings
     */
    public MySQL(String host, int port, String database, String user, String password, Logger logger) {
        this(host, port, database, user, password, logger, 10, 2, 30000, 600000, 1800000);
    }

    /**
     * Constructor with custom pool settings
     */
    public MySQL(String host, int port, String database, String user, String password, Logger logger,
                 int maximumPoolSize, int minimumIdle, long connectionTimeout, 
                 long idleTimeout, long maxLifetime) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
        this.logger = logger;
        this.maximumPoolSize = maximumPoolSize;
        this.minimumIdle = minimumIdle;
        this.connectionTimeout = connectionTimeout;
        this.idleTimeout = idleTimeout;
        this.maxLifetime = maxLifetime;
    }

    /**
     * Factory method to create MySQL instance from configuration
     */
    public static MySQL fromConfig(FileConfiguration config, Logger logger) {
        String host = config.getString("mysql.host", "localhost");
        int port = config.getInt("mysql.port", 3306);
        String database = config.getString("mysql.database", "minecraft");
        String user = config.getString("mysql.user", "root");
        String password = config.getString("mysql.password", "");

        // Pool settings
        int maxPoolSize = config.getInt("mysql.pool.maximum-pool-size", 10);
        int minIdle = config.getInt("mysql.pool.minimum-idle", 2);
        long connTimeout = config.getLong("mysql.pool.connection-timeout", 30000);
        long idleTimeout = config.getLong("mysql.pool.idle-timeout", 600000);
        long maxLifetime = config.getLong("mysql.pool.max-lifetime", 1800000);

        return new MySQL(host, port, database, user, password, logger,
                maxPoolSize, minIdle, connTimeout, idleTimeout, maxLifetime);
    }

    /**
     * Initializes the connection pool
     * @throws SQLException if connection fails
     */
    public void connect() throws SQLException {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.warning("Connection pool already initialized!");
            return;
        }

        try {
            logger.info("Initializing MySQL connection pool...");
            
            HikariConfig config = new HikariConfig();
            
            // Connection settings
            config.setJdbcUrl(String.format("jdbc:mysql://%s:%d/%s", host, port, database));
            config.setUsername(user);
            config.setPassword(password);
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            
            // Pool settings
            config.setMaximumPoolSize(maximumPoolSize);
            config.setMinimumIdle(minimumIdle);
            config.setConnectionTimeout(connectionTimeout);
            config.setIdleTimeout(idleTimeout);
            config.setMaxLifetime(maxLifetime);
            
            // Performance settings
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("useLocalSessionState", "true");
            config.addDataSourceProperty("rewriteBatchedStatements", "true");
            config.addDataSourceProperty("cacheResultSetMetadata", "true");
            config.addDataSourceProperty("cacheServerConfiguration", "true");
            config.addDataSourceProperty("elideSetAutoCommits", "true");
            config.addDataSourceProperty("maintainTimeStats", "false");
            
            // Connection properties
            config.addDataSourceProperty("characterEncoding", "utf8");
            config.addDataSourceProperty("useUnicode", "true");
            config.addDataSourceProperty("autoReconnect", "true");
            
            // Pool name
            config.setPoolName("CoreHikariPool");
            
            dataSource = new HikariDataSource(config);
            
            // Test connection
            try (Connection conn = dataSource.getConnection()) {
                if (conn != null && !conn.isClosed()) {
                    logger.info("MySQL connection pool initialized successfully!");
                    logger.info(String.format("Connected to: %s:%d/%s", host, port, database));
                }
            }
            
        } catch (Exception e) {
            logger.severe("Failed to initialize MySQL connection pool!");
            throw new SQLException("Database connection failed", e);
        }
    }

    /**
     * Closes the connection pool
     */
    public void disconnect() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Closing MySQL connection pool...");
            dataSource.close();
            logger.info("MySQL connection pool closed successfully!");
        }
    }

    /**
     * Gets a connection from the pool
     * @return Connection from pool
     * @throws SQLException if unable to get connection
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Connection pool is not initialized or has been closed!");
        }
        return dataSource.getConnection();
    }

    /**
     * Checks if the connection pool is active
     * @return true if pool is active
     */
    public boolean isConnected() {
        return dataSource != null && !dataSource.isClosed();
    }

    /**
     * Gets pool statistics for monitoring
     * @return formatted string with pool statistics
     */
    public String getPoolStats() {
        if (dataSource == null || dataSource.isClosed()) {
            return "Pool is not active";
        }
        
        return String.format("Active: %d/%d | Idle: %d | Waiting: %d",
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
    }

    /**
     * Gets the underlying HikariDataSource (for advanced usage)
     * @return HikariDataSource instance
     */
    public HikariDataSource getDataSource() {
        return dataSource;
    }
}
