package com.example.computerscience.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 动态数据源配置
 * 支持多租户动态切换数据源
 */
public class DynamicDataSource extends AbstractRoutingDataSource {
    
    private final Map<Object, Object> targetDataSources = new ConcurrentHashMap<>();
    
    @Override
    protected Object determineCurrentLookupKey() {
        return TenantContext.getCurrentTenant();
    }
    
    public void addDataSource(String tenantId, javax.sql.DataSource dataSource) {
        targetDataSources.put(tenantId, dataSource);
        this.setTargetDataSources(targetDataSources);
        this.afterPropertiesSet();
    }
    
    public void removeDataSource(String tenantId) {
        targetDataSources.remove(tenantId);
        this.setTargetDataSources(targetDataSources);
        this.afterPropertiesSet();
    }
}