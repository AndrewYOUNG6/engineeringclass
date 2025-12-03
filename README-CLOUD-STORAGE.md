# 云存储配置说明（腾讯云COS）

## 概述

本项目支持两种文件存储模式：
- **本地存储**：文件存储在本地服务器
- **云存储（腾讯云COS）**：文件存储在腾讯云对象存储，支持跨设备访问和多人协作

## 快速开始

### 1. 创建存储桶

1. 访问 [腾讯云控制台](https://console.cloud.tencent.com/)
2. 进入 **对象存储** → **存储桶列表**
3. 点击 **创建存储桶**
4. 配置信息：
   - **名称**：`yan-tu-project-1389939590`（已创建）
   - **地域**：成都（ap-chengdu）
   - **访问权限**：私有读写（推荐）
   - **服务端加密**：SSE-COS（推荐，免费）

### 2. 获取API密钥

1. 访问：**访问管理** → **API密钥管理**
   - 链接：https://console.cloud.tencent.com/cam/capi
2. 如果没有密钥，点击 **新建密钥**
3. 记录 **SecretId** 和 **SecretKey**（SecretKey只显示一次）

### 3. 配置环境变量

#### 方式1：创建 `.env` 文件（推荐）

在项目根目录 `software/` 创建 `.env` 文件：

```bash
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（请替换为你的实际密钥）
COS_SECRET_ID=你的SecretId
COS_SECRET_KEY=你的SecretKey

# COS存储桶配置
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
```

#### 方式2：设置系统环境变量

**Windows PowerShell:**
```powershell
$env:CLOUD_STORAGE_TYPE="cos"
$env:COS_SECRET_ID="你的SecretId"
$env:COS_SECRET_KEY="你的SecretKey"
$env:COS_REGION="ap-chengdu"
$env:COS_BUCKET_NAME="yan-tu-project-1389939590"
```

**Linux/Mac:**
```bash
export CLOUD_STORAGE_TYPE=cos
export COS_SECRET_ID=你的SecretId
export COS_SECRET_KEY=你的SecretKey
export COS_REGION=ap-chengdu
export COS_BUCKET_NAME=yan-tu-project-1389939590
```

### 4. 启动服务

```bash
# 本地开发
cd Backend/computerscience
mvn spring-boot:run

# 或使用Docker
docker-compose up -d
```

## 存储模式切换

### 使用云存储（推荐，多人协作）

```bash
# 在 .env 文件中设置
CLOUD_STORAGE_TYPE=cos
```

**优点：**
- ✅ 跨设备访问
- ✅ 多人协作共享
- ✅ 高可用性
- ✅ 免费额度：50GB存储 + 10GB流量/月

### 使用本地存储（仅本地测试）

```bash
# 在 .env 文件中设置
CLOUD_STORAGE_TYPE=local
```

**注意：**
- 文件存储在本地，团队成员之间不共享
- 适合本地开发和测试

## 文件访问方式

### 云存储模式

文件上传后，返回的URL格式：`/api/files/url/{filename}`

前端访问方式：
```javascript
// 方式1：直接使用返回的URL（推荐）
const fileUrl = "/api/files/url/filename.mp4";
// 后端会自动生成临时URL（1小时有效）

// 方式2：主动获取临时URL
const response = await apiClient.get(`/api/files/url/${filename}`);
const { url } = response.data; // 这是带签名的临时URL
```

### 本地存储模式

文件上传后，返回的URL格式：`/api/files/{filename}`

前端直接访问：
```javascript
const fileUrl = "/api/files/filename.mp4";
```

## 团队成员配置

### 第一次使用

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd yan-tu-project/software
   ```

2. **创建 `.env` 文件**
   ```bash
   # 复制模板文件
   cp .env.example .env
   # 编辑 .env 文件，填入团队共享的COS配置
   ```

3. **启动服务**
   ```bash
   cd Backend/computerscience
   mvn spring-boot:run
   ```

### 密钥共享

**重要：** 团队成员需要共享以下信息（通过安全渠道）：
- SecretId
- SecretKey
- 存储桶名称：`yan-tu-project-1389939590`
- 地域：`ap-chengdu`

**安全建议：**
- 不要将密钥提交到Git
- 使用团队内部的安全渠道分享密钥
- 定期更换密钥（如果可能）

## 免费额度说明

腾讯云COS免费额度：
- **存储空间**：50GB
- **流量**：10GB/月
- **请求次数**：100万次/月

超出免费额度后的费用（参考）：
- 存储：约0.118元/GB/月
- 流量：约0.5元/GB
- 对于开发阶段，通常不会超出免费额度

## 常见问题

### Q1: 文件上传后，其他成员看不到？

**A:** 检查以下几点：
1. 确认 `.env` 文件中 `CLOUD_STORAGE_TYPE=cos`
2. 确认所有成员使用相同的存储桶配置
3. 检查后端日志，确认COS客户端初始化成功

### Q2: 如何验证云存储是否启用？

**A:** 查看后端启动日志：
```
腾讯云COS客户端初始化成功，存储桶: yan-tu-project-1389939590, 地域: ap-chengdu
```

如果看到这个日志，说明云存储已启用。

### Q3: 文件访问URL过期了怎么办？

**A:** 临时URL默认1小时有效。前端可以：
1. 重新调用 `/api/files/url/{filename}` 获取新的临时URL
2. 或者在文件URL过期时自动刷新

### Q4: 如何切换回本地存储？

**A:** 在 `.env` 文件中设置：
```bash
CLOUD_STORAGE_TYPE=local
```
然后重启服务。

### Q5: 上传的文件在哪里？

**A:** 
- **云存储模式**：文件在腾讯云COS存储桶中
  - 访问：腾讯云控制台 → 对象存储 → 存储桶 → 文件列表
- **本地存储模式**：文件在本地目录
  - 路径：`D:/upload/files/`（Windows）或配置的路径

## 安全注意事项

1. **不要提交密钥到Git**
   - `.env` 文件已添加到 `.gitignore`
   - 确保密钥不会泄露

2. **存储桶权限**
   - 推荐：私有读写
   - 文件只能通过后端生成的临时URL访问

3. **定期检查**
   - 定期检查存储桶中的文件
   - 清理不需要的文件
   - 监控存储和流量使用情况

## 技术支持

如有问题，请查看：
- 腾讯云COS文档：https://cloud.tencent.com/document/product/436
- 项目日志：`Backend/computerscience/logs/`

## 更新日志

- 2025-12-02: 集成腾讯云COS云存储支持



