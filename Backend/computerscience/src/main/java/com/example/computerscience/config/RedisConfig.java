package com.example.computerscience.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Redis配置类
 * 配置Redis连接、缓存管理器、Redis模板等
 * 支持Redis连接失败时优雅降级，不影响应用启动
 */
@Configuration
@EnableCaching // 启用Spring缓存注解
public class RedisConfig {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @Value("${spring.redis.password:}")
    private String redisPassword;

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(RedisConfig.class);

    /**
     * 配置Redis连接工厂
     * 使用延迟初始化，避免启动时立即连接失败导致应用无法启动
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        logger.info("========== 开始配置Redis连接 ==========");
        logger.info("Redis Host: {}", redisHost);
        logger.info("Redis Port: {}", redisPort);
        logger.info("Redis Password: {}",
                redisPassword != null && !redisPassword.trim().isEmpty() ? "***已设置***" : "未设置");

        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisHost);
        config.setPort(redisPort);
        if (redisPassword != null && !redisPassword.trim().isEmpty()) {
            config.setPassword(redisPassword);
        }

        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        // 设置延迟初始化，避免启动时立即连接
        // 这样即使Redis不可用，也不会在启动时抛出异常
        factory.setValidateConnection(false);

        logger.info("========== Redis连接工厂配置完成（延迟初始化，连接将在首次使用时建立） ==========");
        return factory;
    }

    /**
     * 配置Redis模板
     * 使用Jackson2JsonRedisSerializer进行序列化
     * 如果Redis连接失败，不会抛出异常，应用可以继续启动
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        logger.info("========== 开始配置RedisTemplate ==========");

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 使用Jackson2JsonRedisSerializer进行序列化
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(
                Object.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 注册 JavaTimeModule 以支持 Java 8 时间类型（LocalDateTime 等）
        objectMapper.registerModule(new JavaTimeModule());
        // 禁用将日期写为时间戳，使用 ISO-8601 字符串格式
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性，避免反序列化时出错
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);

        // 设置key和value的序列化规则
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(jackson2JsonRedisSerializer);

        template.afterPropertiesSet();

        // 异步测试连接，不阻塞启动
        // 如果连接失败，只记录警告，不抛出异常
        try {
            // 使用异步方式测试连接，避免阻塞启动
            new Thread(() -> {
                try {
                    Thread.sleep(2000); // 延迟2秒后测试连接
                    RedisConnectionFactory factory = template.getConnectionFactory();
                    if (factory != null) {
                        factory.getConnection().ping();
                        logger.info("========== Redis连接测试成功 ==========");
                    }
                } catch (Exception e) {
                    logger.warn("========== Redis连接测试失败: {} ==========", e.getMessage());
                    logger.warn("========== Redis不可用，缓存功能将降级，但应用可以正常运行 ==========");
                }
            }).start();
        } catch (Exception e) {
            logger.warn("========== Redis连接测试初始化失败: {} ==========", e.getMessage());
            logger.warn("========== Redis不可用，缓存功能将降级，但应用可以正常运行 ==========");
        }

        logger.info("========== RedisTemplate配置完成 ==========");
        return template;
    }

    /**
     * 配置缓存管理器
     * 设置默认的缓存配置
     * 如果Redis不可用，将使用SimpleCacheManager作为降级方案
     */
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        try {
            // 尝试创建Redis缓存管理器
            // 默认缓存配置
            // 配置缓存值的序列化器，支持 Java 8 时间类型
            Jackson2JsonRedisSerializer<Object> cacheValueSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
            ObjectMapper cacheObjectMapper = new ObjectMapper();
            cacheObjectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
            cacheObjectMapper.registerModule(new JavaTimeModule());
            cacheObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            cacheObjectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            cacheObjectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                    ObjectMapper.DefaultTyping.NON_FINAL);
            cacheValueSerializer.setObjectMapper(cacheObjectMapper);

            RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofHours(1)) // 默认1小时过期
                    .serializeKeysWith(
                            RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                    .serializeValuesWith(
                            RedisSerializationContext.SerializationPair.fromSerializer(cacheValueSerializer))
                    .disableCachingNullValues(); // 不缓存null值

            RedisCacheManager redisCacheManager = RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(defaultCacheConfig)
                    // 可以在这里为不同的缓存名称设置不同的过期时间
                    .withCacheConfiguration("users",
                            RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(30)))
                    .withCacheConfiguration("resources",
                            RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofHours(2)))
                    .build();

            logger.info("========== Redis缓存管理器配置完成 ==========");
            return redisCacheManager;
        } catch (Exception e) {
            logger.warn("========== Redis缓存管理器创建失败: {} ==========", e.getMessage());
            logger.warn("========== 使用SimpleCacheManager作为降级方案 ==========");
            // 如果Redis不可用，返回简单的内存缓存管理器
            return new SimpleCacheManager();
        }
    }

    /**
     * 配置缓存的序列化方式
     * 使用JSON序列化，便于调试和跨语言支持
     */
    @Bean
    public RedisCacheConfiguration redisCacheConfiguration() {
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(
                Object.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 注册 JavaTimeModule 以支持 Java 8 时间类型（LocalDateTime 等）
        objectMapper.registerModule(new JavaTimeModule());
        // 禁用将日期写为时间戳，使用 ISO-8601 字符串格式
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 忽略未知属性，避免反序列化时出错
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(jackson2JsonRedisSerializer))
                .disableCachingNullValues();
    }
}