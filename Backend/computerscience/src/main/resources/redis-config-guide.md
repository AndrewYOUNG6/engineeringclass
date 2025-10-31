# Redis Cloud 配置和使用说明

## 1. Redis Cloud 配置

我们已经创建了 `redis.conf` 配置文件，包含以下关键配置：

### RDB 持久化配置
```
save 900 1      # 15分钟内至少1个key变化时保存
save 300 10     # 5分钟内至少10个key变化时保存  
save 60 10000   # 1分钟内至少10000个key变化时保存
rdbcompression yes  # 启用RDB压缩
rdbchecksum yes     # 启用RDB校验
```

### AOF 持久化配置
```
appendonly yes              # 启用AOF持久化
appendfsync everysec        # 每秒同步一次
auto-aof-rewrite-percentage 100  # AOF文件大小翻倍时重写
auto-aof-rewrite-min-size 64mb   # AOF文件最小64MB时重写
```

## 2. Redis Cloud 免费版设置

### 创建 Redis Cloud 实例
1. 访问 [Redis Cloud](https://redis.com/redis-enterprise-cloud/)
2. 注册账户并登录
3. 创建免费版实例（30MB内存）
4. 获取连接信息：
   - Endpoint（主机地址）
   - Port（端口）
   - Password（密码）

### 配置连接信息
在 `application.yml` 中配置 Redis Cloud 连接：
```yaml
spring:
  redis:
    host: your-redis-host.redis.cache.windows.net  # Redis Cloud主机
    port: 6380                                     # Redis Cloud端口
    password: your-redis-password                   # Redis Cloud密码
    ssl: true                                      # 启用SSL连接
    timeout: 2000ms                               # 连接超时
```

## 3. 持久化策略说明

### RDB（Redis Database）
- **优点**：文件紧凑，恢复速度快，适合备份
- **缺点**：可能会丢失最后一次快照后的数据
- **适用场景**：数据备份、灾难恢复

### AOF（Append Only File）
- **优点**：数据安全性高，最多丢失1秒数据
- **缺点**：文件较大，恢复速度较慢
- **适用场景**：对数据安全性要求高的场景

### 混合持久化（推荐）
Redis Cloud 默认使用混合持久化策略：
- 定期RDB快照 + 实时AOF记录
- 兼顾数据安全性和性能
- 自动处理持久化过程

## 4. 监控和维护

### 查看持久化状态
```bash
# 连接Redis Cloud
redis-cli -h your-host -p 6380 -a your-password --tls

# 查看持久化信息
INFO persistence

# 查看内存使用
INFO memory
```

### 备份策略
1. Redis Cloud 自动处理日常备份
2. 可以手动导出RDB文件进行额外备份
3. 建议定期下载AOF文件作为补充备份

## 5. 性能优化建议

### 内存优化
- 使用合理的数据结构
- 设置适当的过期时间
- 监控内存使用情况

### 连接优化
- 使用连接池（已配置）
- 合理设置连接超时时间
- 使用SSL连接保证安全性

### 缓存策略
- 为不同业务数据设置不同的过期时间
- 使用缓存预热策略
- 实现缓存更新机制

## 6. 故障处理

### 连接失败
1. 检查网络连接
2. 验证认证信息
3. 确认Redis Cloud服务状态

### 内存不足
1. 检查内存使用情况
2. 优化数据结构
3. 调整过期策略
4. 考虑升级到付费版本

### 数据丢失
1. 检查持久化配置
2. 查看AOF和RDB文件
3. 联系Redis Cloud支持