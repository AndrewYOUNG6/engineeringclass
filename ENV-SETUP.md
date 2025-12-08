# 环境变量配置指南

## 创建 .env 文件

由于 `.env` 文件包含敏感信息，需要手动创建。

### Windows PowerShell

在项目根目录 `software/` 执行：

```powershell
# 创建 .env 文件
@"
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（请替换为你的实际密钥）
COS_SECRET_ID=请替换为你的SecretId
COS_SECRET_KEY=请替换为你的SecretKey

# COS存储桶配置
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
"@ | Out-File -FilePath .env -Encoding utf8
```

然后手动编辑 `.env` 文件，替换密钥信息。

### Windows 命令行 (CMD)

```cmd
cd software
echo # 云存储配置（腾讯云COS）> .env
echo CLOUD_STORAGE_TYPE=cos >> .env
echo. >> .env
echo # 腾讯云COS密钥（请替换为你的实际密钥） >> .env
echo COS_SECRET_ID=请替换为你的SecretId >> .env
echo COS_SECRET_KEY=请替换为你的SecretKey >> .env
echo. >> .env
echo # COS存储桶配置 >> .env
echo COS_REGION=ap-chengdu >> .env
echo COS_BUCKET_NAME=yan-tu-project-1389939590 >> .env
echo COS_DOMAIN= >> .env
```

然后手动编辑 `.env` 文件，替换密钥信息。

### Linux/Mac

```bash
cd software
cat > .env << 'EOF'
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（请替换为你的实际密钥）
COS_SECRET_ID=请替换为你的SecretId
COS_SECRET_KEY=请替换为你的SecretKey

# COS存储桶配置
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
EOF
```

然后手动编辑 `.env` 文件，替换密钥信息。

## .env 文件内容模板

创建 `.env` 文件后，内容应该是：

```bash
# 云存储配置（腾讯云COS）
CLOUD_STORAGE_TYPE=cos

# 腾讯云COS密钥（请替换为你的实际密钥）
COS_SECRET_ID=AKIDxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
COS_SECRET_KEY=xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx

# COS存储桶配置
COS_REGION=ap-chengdu
COS_BUCKET_NAME=yan-tu-project-1389939590
COS_DOMAIN=
```

## 重要提醒

1. **不要提交 `.env` 文件到Git**
   - `.env` 文件已添加到 `.gitignore`
   - 确保密钥不会泄露

2. **团队成员共享**
   - 通过安全渠道分享 SecretId 和 SecretKey
   - 不要通过Git、邮件等不安全方式分享

3. **文件位置**
   - `.env` 文件应该在项目根目录：`software/.env`
   - 不是 `Backend/computerscience/.env`






