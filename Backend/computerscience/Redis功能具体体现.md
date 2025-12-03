# Redis 功能具体体现说明

## 📍 功能位置总览

启用 Redis 后，以下功能在代码中的具体位置：

---

## 1. ✅ 分片上传进度跟踪

### 后端实现

#### API 接口
**文件**: `FileUploadController.java`

1. **上传分片接口** - `POST /api/upload/chunk`
   ```java
   // 第26-45行
   @PostMapping("/chunk")
   public FileUploadResponse uploadChunk(@ModelAttribute FileUploadRequest request)
   ```
   - 功能：上传单个文件分片
   - Redis 使用：记录每个分片的上传状态

2. **查询上传进度接口** - `GET /api/upload/progress/{fileIdentifier}`
   ```java
   // 第47-59行
   @GetMapping("/progress/{fileIdentifier}")
   public FileUploadResponse getUploadProgress(@PathVariable String fileIdentifier)
   ```
   - 功能：查询文件的上传进度百分比
   - Redis 使用：从 Redis 读取已上传分片列表，计算进度

3. **检查已上传分片接口** - `GET /api/upload/chunks/{fileIdentifier}`
   ```java
   // 第61-73行
   @GetMapping("/chunks/{fileIdentifier}")
   public FileUploadResponse checkUploadedChunks(@PathVariable String fileIdentifier)
   ```
   - 功能：检查哪些分片已经上传
   - Redis 使用：返回已上传的分片编号列表

#### 服务层实现
**文件**: `UploadService.java`

- **第28行**: `redisProgressService.isChunkUploaded()` - 检查分片是否已上传
- **第43行**: `redisProgressService.saveUploadProgress()` - 保存总分数片数
- **第44行**: `redisProgressService.markChunkUploaded()` - 标记分片已上传
- **第54行**: `redisProgressService.isUploadComplete()` - 检查是否所有分片都上传完成
- **第91行**: `redisProgressService.getUploadPercentage()` - 计算上传百分比
- **第92行**: `redisProgressService.getUploadedChunks()` - 获取已上传分片列表

#### Redis 存储结构
**文件**: `RedisProgressService.java`

- **Key 格式**: `upload:{fileIdentifier}`
  - 存储：`totalChunks` (总分片数)
- **Key 格式**: `upload:{fileIdentifier}:chunks`
  - 存储：已上传的分片编号集合（Set）
- **过期时间**: 24小时（在 `FileUploadConfig` 中配置）

### 前端实现

#### 组件
**文件**: `FileUpload.vue`

1. **检查上传进度** - 第268-277行
   ```javascript
   const checkUploadProgress = async () => {
     const response = await fetch(`/api/upload/progress/${fileIdentifier.value}`);
   }
   ```
   - 功能：上传前检查是否有未完成的上传
   - 使用场景：断点续传

2. **上传分片** - 第299-325行
   ```javascript
   const uploadChunk = async (chunkIndex) => {
     // 上传单个分片到 /api/upload/chunk
   }
   ```
   - 功能：将文件切分成2MB的分片，逐个上传
   - 显示：实时显示上传进度（第56-64行）

3. **进度显示** - 第56-64行
   ```vue
   <div class="progress-container">
     <div class="progress-bar">
       <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
     </div>
     <div class="progress-info">
       <span>{{ uploadProgress.toFixed(2) }}%</span>
       <span>{{ currentChunk }}/{{ totalChunks }} 分片</span>
     </div>
   </div>
   ```

---

## 2. ✅ 断点续传

### 实现原理

1. **文件标识符生成** - `FileUpload.vue` 第167-170行
   ```javascript
   generateFileIdentifier = (file) => {
     fileIdentifier.value = `${file.name}_${file.size}_${file.lastModified}_${Date.now()}`;
   }
   ```
   - 基于文件名、大小、修改时间生成唯一标识

2. **上传前检查** - `FileUpload.vue` 第188-194行
   ```javascript
   const progress = await checkUploadProgress();
   if (progress && progress.completedChunks.length > 0) {
     currentChunk.value = progress.completedChunks.length;
     uploadProgress.value = (currentChunk.value / totalChunks.value) * 100;
     showMessage('检测到未完成的上传，将继续上次的上传进度', 'info');
   }
   ```
   - 功能：检查 Redis 中是否有未完成的上传记录
   - 如果有：从上次中断的地方继续上传

3. **跳过已上传分片** - `UploadService.java` 第27-33行
   ```java
   if (redisProgressService.isChunkUploaded(request.getFileIdentifier(), request.getChunkNumber())) {
     response.setSuccess(true);
     response.setMessage("分片已存在");
     return response; // 跳过已上传的分片
   }
   ```
   - 功能：如果分片已上传，直接跳过，不重复上传

### 使用场景

- 用户上传大文件时网络中断
- 用户关闭浏览器后重新打开
- 用户暂停上传后继续上传

---

## 3. ✅ 缓存功能

### 配置位置

**文件**: `RedisConfig.java` 第86-102行

```java
@Bean
public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
    RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
        .entryTtl(Duration.ofHours(1))  // 默认1小时过期
    
    return RedisCacheManager.builder(connectionFactory)
        .withCacheConfiguration("users", ...entryTtl(Duration.ofMinutes(30)))      // 用户缓存30分钟
        .withCacheConfiguration("resources", ...entryTtl(Duration.ofHours(2)))     // 资源缓存2小时
        .withCacheConfiguration("learningPaths", ...entryTtl(Duration.ofHours(4)))  // 学习路径缓存4小时
        .build();
}
```

### 缓存配置

| 缓存类型 | 过期时间 | 配置位置 |
|---------|---------|---------|
| 用户信息 | 30分钟 | `RedisConfig.java` 第98行 |
| 资源信息 | 2小时 | `RedisConfig.java` 第99行 |
| 学习路径 | 4小时 | `RedisConfig.java` 第100行 |
| 默认缓存 | 1小时 | `RedisConfig.java` 第90行 |

### 使用方式

虽然 `CacheService.java` 当前是空实现（No-op），但缓存管理器已配置好。如果需要在代码中使用缓存，可以：

1. **使用 Spring Cache 注解**：
   ```java
   @Cacheable(value = "users", key = "#userId")
   public User getUser(Long userId) { ... }
   
   @CacheEvict(value = "users", key = "#userId")
   public void updateUser(User user) { ... }
   ```

2. **直接使用 RedisTemplate**：
   ```java
   @Autowired
   private RedisTemplate<String, Object> redisTemplate;
   
   redisTemplate.opsForValue().set("key", value);
   Object value = redisTemplate.opsForValue().get("key");
   ```

### 当前状态

⚠️ **注意**: `CacheService.java` 是空实现，缓存功能需要在实际业务代码中添加 `@Cacheable` 等注解才能生效。

---

## 4. ✅ 上传会话管理

### 实现位置

**文件**: `RedisProgressService.java`

### 核心方法

1. **保存上传会话** - 第25-36行
   ```java
   public void saveUploadProgress(String fileIdentifier, int totalChunks)
   ```
   - 功能：创建新的上传会话，记录总分片数
   - Redis Key: `upload:{fileIdentifier}`
   - 过期时间：24小时

2. **标记分片已上传** - 第38-49行
   ```java
   public void markChunkUploaded(String fileIdentifier, int chunkNumber)
   ```
   - 功能：将分片编号添加到已上传集合
   - Redis Key: `upload:{fileIdentifier}:chunks` (Set类型)

3. **获取已上传分片** - 第51-68行
   ```java
   public List<Integer> getUploadedChunks(String fileIdentifier)
   ```
   - 功能：返回已上传的分片编号列表
   - 用于：断点续传、进度显示

4. **检查上传是否完成** - 第111-125行
   ```java
   public boolean isUploadComplete(String fileIdentifier)
   ```
   - 功能：检查所有分片是否都已上传
   - 用于：判断是否可以合并文件

5. **清理上传会话** - 第127-138行
   ```java
   public void clearProgress(String fileIdentifier)
   ```
   - 功能：上传完成后清理 Redis 中的会话数据
   - 调用位置：`UploadService.java` 第66行

### Redis 数据结构

```
upload:file1_123456_1234567890_1234567890
  ├─ totalChunks: 10 (Hash)

upload:file1_123456_1234567890_1234567890:chunks
  ├─ 1, 2, 3, 4, 5 (Set - 已上传的分片编号)
```

### 会话生命周期

1. **创建**: 第一次上传分片时创建
2. **更新**: 每上传一个分片，更新已上传集合
3. **查询**: 上传前/中查询进度
4. **清理**: 所有分片上传完成后自动清理

---

## 📊 功能使用流程图

### 分片上传流程

```
1. 用户选择文件
   ↓
2. 前端生成 fileIdentifier
   ↓
3. 检查 Redis 中是否有未完成的上传 (checkUploadProgress)
   ├─ 有 → 从上次中断处继续 (断点续传)
   └─ 无 → 从头开始
   ↓
4. 切分文件为多个分片 (2MB/片)
   ↓
5. 逐个上传分片 (uploadChunk)
   ├─ 检查分片是否已上传 (isChunkUploaded)
   ├─ 保存分片到临时目录
   ├─ 标记分片已上传 (markChunkUploaded)
   └─ 返回上传进度
   ↓
6. 检查是否所有分片都上传完成 (isUploadComplete)
   ├─ 未完成 → 继续上传下一个分片
   └─ 已完成 → 合并所有分片 → 上传到云存储 → 清理会话
```

---

## 🔍 如何验证功能

### 1. 验证分片上传进度跟踪

**测试步骤**：
1. 选择一个大于 10MB 的文件上传
2. 观察前端进度条显示：`X% - Y/Z 分片`
3. 查看浏览器 Network 面板，应该看到多个 `/api/upload/chunk` 请求
4. 每个请求返回的响应包含 `progress` 字段，显示已上传分片列表

**验证点**：
- ✅ 进度条实时更新
- ✅ 分片数量正确显示
- ✅ 后端日志显示 Redis 操作

### 2. 验证断点续传

**测试步骤**：
1. 开始上传一个大文件（>20MB）
2. 上传到一半时，关闭浏览器或刷新页面
3. 重新选择同一个文件
4. 点击上传，应该显示"检测到未完成的上传，将继续上次的上传进度"

**验证点**：
- ✅ 自动检测到未完成的上传
- ✅ 从上次中断的地方继续
- ✅ 不会重复上传已上传的分片

### 3. 验证上传会话管理

**测试步骤**：
1. 使用 Redis CLI 或 Redis 客户端连接 Redis Cloud
2. 开始上传一个文件
3. 查看 Redis 中的 Key：
   ```
   KEYS upload:*
   ```
4. 应该看到类似 `upload:filename_123456_1234567890_1234567890` 的 Key
5. 查看已上传分片：
   ```
   SMEMBERS upload:filename_123456_1234567890_1234567890:chunks
   ```

**验证点**：
- ✅ Redis 中有上传会话记录
- ✅ 已上传分片集合正确更新
- ✅ 上传完成后会话被清理

### 4. 验证缓存功能

**当前状态**：缓存管理器已配置，但业务代码中未使用 `@Cacheable` 注解。

**如果要启用缓存**：
1. 在 Service 方法上添加 `@Cacheable` 注解
2. 例如：
   ```java
   @Cacheable(value = "resources", key = "#id")
   public Resource getResource(Long id) { ... }
   ```

---

## 📝 总结

| 功能 | 后端位置 | 前端位置 | Redis 使用 | 状态 |
|------|---------|---------|-----------|------|
| 分片上传进度跟踪 | `UploadService.java` | `FileUpload.vue` | ✅ 已实现 | ✅ 可用 |
| 断点续传 | `UploadService.java` | `FileUpload.vue` | ✅ 已实现 | ✅ 可用 |
| 上传会话管理 | `RedisProgressService.java` | - | ✅ 已实现 | ✅ 可用 |
| 缓存功能 | `RedisConfig.java` | - | ⚠️ 已配置但未使用 | ⚠️ 需添加注解 |

---

## 🚀 下一步

如果要完全启用所有功能：

1. **缓存功能**：在业务代码中添加 `@Cacheable` 等注解
2. **分片上传**：当前资源上传使用的是单分片模式，需要修改 `ResourceController.java` 启用真正的分片上传

