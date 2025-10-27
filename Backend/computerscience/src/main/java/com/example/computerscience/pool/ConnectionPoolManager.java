package com.example.computerscience.pool;

import com.example.computerscience.log.LogUtils;
import org.slf4j.Logger;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 连接池管理类
 * 负责数据库连接池的创建、管理和获取连接
 */
public class ConnectionPoolManager {
    private static final Logger logger = LogUtils.getLogger(ConnectionPoolManager.class);
    private static final ConnectionPoolManager INSTANCE = new ConnectionPoolManager();
    private final Map<String, DataSourceAdapter> dataSources = new ConcurrentHashMap<>();

    // 私有构造方法，实现单例模式
    private ConnectionPoolManager() {
        LogUtils.info(logger, "连接池管理器初始化完成");
    }
    
    // 获取单例实例
    public static ConnectionPoolManager getInstance() {
        return INSTANCE;
    }

    /**
     * 初始化一个数据库连接池
     */
    public synchronized void initDataSource(String dataSourceId, ConnectionPoolConfig config) {
        if (dataSources.containsKey(dataSourceId)) {
            LogUtils.warn(logger, "数据源[{}]已经存在，将跳过初始化", dataSourceId);
            return;
        }

        try {
            // 创建数据源适配器
            DataSourceAdapter dataSource = new DataSourceAdapter(config);
            dataSources.put(dataSourceId, dataSource);
            LogUtils.info(logger, "数据源[{}]初始化成功", dataSourceId);
        } catch (Exception e) {
            LogUtils.error(logger, "数据源[{}]初始化失败", dataSourceId, e);
            throw new RuntimeException("数据源初始化失败: " + dataSourceId, e);
        }
    }

    /**
     * 获取数据库连接
     */
    public Connection getConnection(String dataSourceId) throws SQLException {
        DataSourceAdapter dataSource = dataSources.get(dataSourceId);
        if (dataSource == null) {
            LogUtils.error(logger, "数据源[{}]不存在", dataSourceId);
            throw new SQLException("数据源不存在: " + dataSourceId);
        }

        Connection connection = dataSource.getConnection();
        LogUtils.debug(logger, "从数据源[{}]获取连接成功", dataSourceId);
        return connection;
    }

    /**
     * 关闭数据库连接
     */
    public void closeConnection(String dataSourceId, Connection connection) {
        if (connection == null) {
            return;
        }

        try {
            if (!connection.isClosed()) {
                connection.close();
                LogUtils.debug(logger, "连接已归还到数据源[{}]", dataSourceId);
            }
        } catch (SQLException e) {
            LogUtils.error(logger, "关闭连接失败", e);
        }
    }

    /**
     * 关闭指定的数据源
     */
    public synchronized void closeDataSource(String dataSourceId) {
        DataSourceAdapter dataSource = dataSources.remove(dataSourceId);
        if (dataSource != null) {
            try {
                dataSource.close();
                LogUtils.info(logger, "数据源[{}]已关闭", dataSourceId);
            } catch (Exception e) {
                LogUtils.error(logger, "关闭数据源[{}]失败", dataSourceId, e);
            }
        }
    }

    /**
     * 关闭所有数据源
     */
    public synchronized void closeAllDataSources() {
        for (String dataSourceId : dataSources.keySet()) {
            closeDataSource(dataSourceId);
        }
        LogUtils.info(logger, "所有数据源已关闭");
    }

    /**
     * 获取数据源状态信息
     * 提供连接池状态信息：

活跃连接数

空闲连接数

最大连接数

总创建连接数
     */
    public Map<String, PoolStats> getPoolStats() {
        Map<String, PoolStats> statsMap = new ConcurrentHashMap<>();
        for (Map.Entry<String, DataSourceAdapter> entry : dataSources.entrySet()) {
            try {
                statsMap.put(entry.getKey(), entry.getValue().getStats());
            } catch (Exception e) {
                LogUtils.error(logger, "获取数据源[{}]状态失败", entry.getKey(), e);
                statsMap.put(entry.getKey(), new PoolStats(0, 0, 0, 0));
            }
        }
        return statsMap;
    }

    /**
     * 数据源适配器内部类
     * 用于适配不同的连接池实现
     */
    private static class DataSourceAdapter {
        private final ConnectionPoolConfig config;
        // 实际数据源（这里使用一个简单的模拟实现，实际项目中可以替换为HikariCP、C3P0等）
        private final SimpleDataSource dataSource;

        public DataSourceAdapter(ConnectionPoolConfig config) {
            this.config = config;
            this.dataSource = new SimpleDataSource(config);
        }

        public Connection getConnection() throws SQLException {
            return dataSource.getConnection();
        }

        public void close() {
            dataSource.close();
        }

        public PoolStats getStats() {
            return new PoolStats(
                    dataSource.getActiveConnections(),
                    dataSource.getIdleConnections(),
                    config.getMaxActive(),
                    dataSource.getTotalConnectionsCreated()
            );
        }
    }

    /**
     * 连接池统计信息类
     * 实时连接使用情况

连接池容量信息

历史连接创建统计
     */
    public static class PoolStats {
        private final int activeConnections;
        private final int idleConnections;
        private final int maxConnections;
        private final long totalConnectionsCreated;

        public PoolStats(int activeConnections, int idleConnections, int maxConnections, long totalConnectionsCreated) {
            this.activeConnections = activeConnections;
            this.idleConnections = idleConnections;
            this.maxConnections = maxConnections;
            this.totalConnectionsCreated = totalConnectionsCreated;
        }

        // Getter方法
        public int getActiveConnections() {
            return activeConnections;
        }

        public int getIdleConnections() {
            return idleConnections;
        }

        public int getMaxConnections() {
            return maxConnections;
        }

        public long getTotalConnectionsCreated() {
            return totalConnectionsCreated;
        }

        @Override
        public String toString() {
            return "PoolStats{" +
                   "activeConnections=" + activeConnections +
                   ", idleConnections=" + idleConnections +
                   ", maxConnections=" + maxConnections +
                   ", totalConnectionsCreated=" + totalConnectionsCreated +
                   '}';
        }
    }

    /**
     * 简单的数据源实现类
     * 用于演示，实际项目中应替换为成熟的连接池实现
     */
    private static class SimpleDataSource {
        private final ConnectionPoolConfig config;
        private int activeConnections = 0;
        private int idleConnections = 0;
        private long totalConnectionsCreated = 0;

        public SimpleDataSource(ConnectionPoolConfig config) {
            this.config = config;
        }

        public Connection getConnection() throws SQLException {
            // 实际项目中应使用真实的连接池实现
            // 这里仅作为演示
            activeConnections++;
            totalConnectionsCreated++;
            // 模拟创建连接
            return null;
        }

        public void close() {
            // 实际项目中应关闭真实的连接池
            activeConnections = 0;
            idleConnections = 0;
        }

        // Getter方法
        public int getActiveConnections() {
            return activeConnections;
        }

        public int getIdleConnections() {
            return idleConnections;
        }

        public long getTotalConnectionsCreated() {
            return totalConnectionsCreated;
        }
    }
}