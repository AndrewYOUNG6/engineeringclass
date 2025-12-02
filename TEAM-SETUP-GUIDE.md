# 团队成员配置指南（所有成员申请账号 + 共享主账号密钥）

## 方案说明

本方案允许：
- ✅ 所有成员都能登录腾讯云控制台查看存储桶中的文件
- ✅ 所有成员使用相同的主账号密钥进行上传（快速配置）
- ✅ 成员可以直观地看到文件是否上传成功

---

## 步骤1：项目负责人准备（你）

### 1.1 获取主账号API密钥

1. 登录 [腾讯云控制台](https://console.cloud.tencent.com/)
2. 访问：**访问管理** → **API密钥管理**
   - 直接链接：https://console.cloud.tencent.com/cam/capi
3. 如果没有密钥，点击 **新建密钥**
4. **重要**：记录以下信息（SecretKey只显示一次，请妥善保存）
   - **SecretId**：`AKIDxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
   - **SecretKey**：`xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`
   - **存储桶名称**：`yan-tu-project-1389939590`
   - **地域**：`ap-chengdu`

### 1.2 准备共享信息

准备以下信息，通过**安全渠道**分享给团队成员：

```
【腾讯云COS配置信息】

存储桶名称：yan-tu-project-1389939590
地域：ap-chengdu（成都）

主账号密钥（用于上传）：
SecretId: AKIDxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
SecretKey: xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx

【重要提示】
1. 这些密钥用于项目文件上传，请妥善保管
2. 不要将密钥提交到Git仓库
3. 项目结束后，建议删除或禁用这些密钥
```

**安全分享方式（选择一种）：**
- ✅ 团队内部加密聊天工具（企业微信、钉钉等）
- ✅ 密码管理器共享功能
- ✅ 加密文档（密码通过其他渠道告知）
- ❌ 不要通过：公开邮件、Git、公开聊天群

---

## 步骤2：团队成员操作（每个成员都要做）

### 2.1 申请腾讯云账号

1. 访问 [腾讯云官网](https://cloud.tencent.com/)
2. 点击右上角 **免费注册**
3. 完成注册和实名认证（通常需要几分钟到几小时）
4. 注册成功后，登录腾讯云控制台

### 2.2 查看存储桶（需要授权）

**重要**：成员申请账号后，默认无法看到你的存储桶。有两种方式：

#### 方式A：主账号邀请成员加入协作（推荐）

1. **主账号操作**（你）：
   - 登录腾讯云控制台
   - 进入 **对象存储** → **存储桶列表** → `yan-tu-project-1389939590`
   - 点击 **权限管理** → **存储桶访问权限**
   - 添加成员账号（需要成员的账号ID或邮箱）
   - 授予 **只读** 或 **读写** 权限

2. **成员操作**：
   - 登录自己的腾讯云控制台
   - 进入 **对象存储** → **存储桶列表**
   - 应该能看到 `yan-tu-project-1389939590` 存储桶
   - 点击进入，可以查看文件列表

#### 方式B：成员暂时无法查看（不影响上传功能）

如果暂时无法授权，成员虽然看不到存储桶，但**不影响上传功能**，因为：
- 上传使用的是主账号的密钥（在 `.env` 文件中配置）
- 成员可以通过应用内的"学习资源"页面查看已上传的文件

---

## 步骤3：团队成员配置项目


### 3.2 创建 `.env` 文件

#### Windows PowerShell:

```powershell
cd software
@"
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（从项目负责人获取，使用主账号密钥）
COS_SECRET_ID=请替换为项目负责人提供的SecretId
COS_SECRET_KEY=请替换为项目负责人提供的SecretKey

# COS存储桶配置（所有成员使用相同的配置）
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
"@ | Out-File -FilePath .env -Encoding utf8
```

#### Windows CMD:

```cmd
cd software
echo # 云存储配置（腾讯云COS）> .env
echo CLOUD_STORAGE_TYPE=cos >> .env
echo. >> .env
echo # 腾讯云COS密钥（从项目负责人获取，使用主账号密钥） >> .env
echo COS_SECRET_ID=请替换为项目负责人提供的SecretId >> .env
echo COS_SECRET_KEY=请替换为项目负责人提供的SecretKey >> .env
echo. >> .env
echo # COS存储桶配置（所有成员使用相同的配置） >> .env
echo COS_REGION=ap-chengdu >> .env
echo COS_BUCKET_NAME=yan-tu-project-1389939590 >> .env
echo COS_DOMAIN= >> .env
```

#### Linux/Mac:

```bash
cd software
cat > .env << 'EOF'
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（从项目负责人获取，使用主账号密钥）
COS_SECRET_ID=请替换为项目负责人提供的SecretId
COS_SECRET_KEY=请替换为项目负责人提供的SecretKey

# COS存储桶配置（所有成员使用相同的配置）
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
EOF
```

### 3.3 编辑 `.env` 文件

用文本编辑器打开 `software/.env`，替换以下内容：
- `COS_SECRET_ID=请替换为项目负责人提供的SecretId` → 填入主账号的 SecretId
- `COS_SECRET_KEY=请替换为项目负责人提供的SecretKey` → 填入主账号的 SecretKey

**最终 `.env` 文件示例：**

```bash
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（从项目负责人获取，使用主账号密钥）
COS_SECRET_ID=AKIDxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
COS_SECRET_KEY=xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx

# COS存储桶配置（所有成员使用相同的配置）
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
```

### 3.4 验证配置

启动后端服务，查看日志确认云存储已启用：

```bash
cd Backend/computerscience
mvn spring-boot:run
```

**成功标志**：看到以下日志
```
已加载.env文件: D:\Project\yan-tu-project\software\.env
腾讯云COS客户端初始化成功，存储桶: yan-tu-project-1389939590, 地域: ap-chengdu
```

**失败标志**：看到以下日志
```
使用本地存储模式 (storageType=local, secretId配置=未配置)
```

---

## 步骤4：验证功能

### 4.1 测试上传

1. 成员A上传一个测试文件（如 `test-member-a.mp4`）
2. 成员B刷新页面，应该能看到成员A上传的文件
3. 成员B上传另一个测试文件（如 `test-member-b.mp4`）
4. 成员A刷新页面，应该能看到成员B上传的文件

### 4.2 在控制台查看（如果已授权）

1. 登录自己的腾讯云控制台
2. 进入 **对象存储** → **存储桶列表** → `yan-tu-project-1389939590`
3. 在 **文件列表** 中应该能看到所有成员上传的文件

### 4.3 在应用内查看

1. 打开应用，进入 **学习资源** 页面
2. 应该能看到所有已创建资源记录的文件

---

## 常见问题

### Q1: 成员申请账号后，看不到存储桶？

**A:** 这是正常的。有两种解决方案：

1. **主账号授权**（推荐）：
   - 主账号在存储桶权限管理中，添加成员账号
   - 授予只读或读写权限
   - 成员登录后就能看到存储桶

2. **暂时不授权**（不影响功能）：
   - 成员虽然看不到存储桶，但**不影响上传功能**
   - 因为上传使用的是主账号密钥（在 `.env` 中配置）
   - 成员可以通过应用内的"学习资源"页面查看文件

### Q2: 上传失败，提示权限错误？

**A:** 检查以下几点：

1. `.env` 文件中的 `COS_SECRET_ID` 和 `COS_SECRET_KEY` 是否正确
2. 密钥是否为主账号的密钥（不是成员自己的密钥）
3. 存储桶名称是否正确：`yan-tu-project-1389939590`
4. 地域是否正确：`ap-chengdu`

### Q3: 如何查看文件是否上传成功？

**A:** 有三种方式：

1. **在应用内查看**（最简单）：
   - 上传后，在"学习资源"页面查看
   - 如果能看到文件，说明上传成功

2. **在控制台查看**（需要授权）：
   - 登录腾讯云控制台
   - 进入存储桶 → 文件列表
   - 查看是否有新上传的文件

3. **查看后端日志**：
   - 查看后端启动日志
   - 看到 `文件上传到COS成功: {filename}` 说明成功

### Q4: 成员可以使用自己的密钥吗？

**A:** 可以，但需要配置子账号权限（更复杂）。本方案为了快速配置，所有成员使用相同的主账号密钥。

如果希望每个成员使用自己的密钥，需要：
1. 主账号为每个成员创建子账号
2. 为子账号配置存储桶访问权限
3. 成员使用自己的子账号密钥配置 `.env`

### Q5: `.env` 文件找不到？

**A:** 确认：
- `.env` 文件在 `software/` 目录下（不是 `Backend/computerscience/`）
- 文件名是 `.env`（不是 `.env.txt` 或其他）
- 文件已创建并保存

---

## 安全提醒

1. **不要提交 `.env` 到Git**
   - `.env` 文件已添加到 `.gitignore`
   - 提交前检查：`git status` 不应显示 `.env`

2. **密钥泄露处理**
   - 如果密钥泄露，立即在腾讯云控制台禁用旧密钥
   - 创建新密钥，通知所有成员更新 `.env` 文件

3. **项目结束后**
   - 考虑删除或禁用API密钥
   - 清理存储桶中的测试文件

---

## 快速检查清单

每个成员完成配置后，检查：

- [ ] 已申请腾讯云账号并完成实名认证
- [ ] `.env` 文件已创建在 `software/` 目录
- [ ] `CLOUD_STORAGE_TYPE=cos`
- [ ] `COS_SECRET_ID` 和 `COS_SECRET_KEY` 已正确填写（主账号密钥）
- [ ] `COS_BUCKET_NAME=yan-tu-project-1389939590`
- [ ] `COS_REGION=ap-chengdu`
- [ ] 后端启动日志显示 "腾讯云COS客户端初始化成功"
- [ ] 可以上传文件
- [ ] 可以看到其他成员上传的文件
- [ ] （可选）可以在控制台查看存储桶（如果已授权）

---

## 总结

**配置流程：**
1. ✅ 项目负责人获取主账号密钥
2. ✅ 成员申请腾讯云账号
3. ✅ 主账号授权成员访问存储桶（可选，不影响上传功能）
4. ✅ 成员配置 `.env` 文件（使用主账号密钥）
5. ✅ 成员启动服务，验证配置

**优势：**
- ✅ 所有成员都能在控制台查看文件（如果已授权）
- ✅ 配置简单，所有成员使用相同密钥
- ✅ 快速开始，无需复杂的权限配置

**注意事项：**
- ⚠️ 所有成员使用相同密钥，无法区分操作者
- ⚠️ 如果密钥泄露，需要通知所有成员更新
- ⚠️ 项目结束后，建议删除或禁用密钥

