# Redis 启用说明

## ✅ 已启用 Redis Cloud（团队共享）

Redis 配置已启用，项目现在使用 Redis Cloud 作为团队共享的 Redis 服务。

## 配置信息

### Redis Cloud 连接信息
- **主机**: `redis-10092.c251.east-us-mz.azure.redns.redis-cloud.com`
- **端口**: `10092`
- **密码**: 已配置（在 `application-tidb-prod.yml` 中）
- **数据库**: `0`

### 配置文件位置
- **主配置**: `application.properties` - 已启用 Redis
- **Redis Cloud 配置**: `application-tidb-prod.yml` - 包含 Redis Cloud 连接信息
- **当前激活的 Profile**: `tidb-prod`

## 功能支持

启用 Redis 后，以下功能将正常工作：

1. ✅ **分片上传进度跟踪**
   - 大文件分片上传时，可以跟踪每个分片的上传状态
   - 支持断点续传
   - 支持查看上传进度

2. ✅ **缓存功能**
   - 用户信息缓存（30分钟过期）
   - 资源信息缓存（2小时过期）
   - 学习路径缓存（4小时过期）

3. ✅ **上传会话管理**
   - 存储文件上传的会话信息
   - 跟踪已上传的分片
   - 自动清理过期的上传会话

## 验证 Redis 连接

### 启动后端服务
```bash
cd Backend/computerscience
mvn spring-boot:run
```

### 检查日志
启动成功后，查看日志中应该包含：
```
Redis连接成功
Redis缓存管理器已初始化
```

如果看到 Redis 连接错误，请检查：
1. Redis Cloud 服务是否正常运行
2. 网络连接是否正常
3. 密码是否正确

## 团队成员使用

所有团队成员共享同一个 Redis Cloud 实例，这意味着：
- ✅ 所有成员的上传进度都存储在同一个 Redis 中
- ✅ 缓存数据在所有成员之间共享
- ✅ 无需每个成员单独安装 Redis

## 注意事项

1. **Redis Cloud 免费版限制**
   - 内存限制：30MB
   - 连接数限制：30个并发连接
   - 如果超出限制，可能需要升级到付费版

2. **数据持久化**
   - Redis Cloud 自动处理数据持久化
   - 数据会自动备份

3. **安全性**
   - Redis 密码已配置在配置文件中
   - 建议不要将配置文件提交到公开仓库
   - 如果密码泄露，请及时更换

## 故障排查

### 问题1：Redis 连接失败
**解决方案**：
1. 检查 Redis Cloud 服务状态
2. 验证网络连接
3. 确认密码是否正确

### 问题2：上传进度丢失
**解决方案**：
1. 检查 Redis 连接是否正常
2. 查看后端日志中的错误信息
3. 确认 Redis Cloud 服务未超出限制

### 问题3：缓存不生效
**解决方案**：
1. 检查 Redis 连接状态
2. 查看应用日志中的缓存相关错误
3. 确认 Redis 配置正确加载

## 相关文件

- `application.properties` - 主配置文件（已启用 Redis）
- `application-tidb-prod.yml` - Redis Cloud 配置
- `RedisConfig.java` - Redis 配置类
- `RedisProgressService.java` - Redis 进度服务
- `redis-config-guide.md` - Redis 配置指南

## 更新日期

2025-12-03 - Redis 配置已启用，使用 Redis Cloud 团队共享实例

