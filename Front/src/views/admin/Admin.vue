<template>
  <div class="admin-page">
    <div class="header">
      <h1>管理者页面</h1>
      <p>内容管理</p>
    </div>
    
    <div class="content">
      <div class="card upload-card">
        <h2>文件上传</h2>
        <p class="upload-desc">将学习资料、题库或教学资源上传到平台，支持断点续传与进度查看。</p>
        <FileUpload />
      </div>
      <div class="card">
        <h2>用户提问管理</h2>
        <p class="upload-desc">查看并管理用户在疑点解答中的提问，支持按条件筛选并删除不合适的问题。</p>
        <router-link to="/admin/questions" class="link-button">进入提问管理</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import FileUpload from '@/components/specific/FileUpload.vue'

export default {
  name: 'Admin',
  components: {
    FileUpload
  }
}
</script>

<style scoped>
.admin-page {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: 100vh;
}

.header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}

.header h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
}

.header p {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
}

.content {
  max-width: 900px;
  margin: 0 auto;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.card h2 {
  margin-top: 0;
  color: #333;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 10px;
  max-width: 100%;
}

.upload-card {
  text-align: left;
}

.upload-desc {
  margin: 0 0 16px 0;
  color: #666;
  font-size: 14px;
}

.link-button {
  display: inline-block;
  margin-top: 8px;
  padding: 8px 16px;
  border-radius: 4px;
  background-color: #409eff;
  color: #fff;
  text-decoration: none;
  font-size: 14px;
}

.link-button:hover {
  background-color: #66b1ff;
}
</style>