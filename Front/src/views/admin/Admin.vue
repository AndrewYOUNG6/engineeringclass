<template>
  <div class="admin-page">
    <div class="header">
      <h1>管理者页面</h1>
      <p>系统管理控制台</p>
    </div>
    
    <div class="content">
      <div class="card">
        <h2>系统状态</h2>
        <div class="stats">
          <div class="stat-item">
            <span class="stat-value">128</span>
            <span class="stat-label">注册用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">24</span>
            <span class="stat-label">在线用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">15</span>
            <span class="stat-label">学习资源</span>
          </div>
        </div>
      </div>
      
      <div class="card">
        <h2>管理功能</h2>
        <div class="functions">
          <div class="function-item">
            <h3>用户管理</h3>
            <p>管理系统用户，分配角色权限</p>
          </div>
          <div class="function-item">
            <h3>内容审核</h3>
            <p>审核学习资料和用户提交内容</p>
          </div>
          <div class="function-item">
            <h3>系统配置</h3>
            <p>配置系统参数和功能开关</p>
          </div>
        </div>
      </div>
      
      <div class="card">
        <h2>快捷操作</h2>
        <div class="quick-actions">
          <button class="btn primary">查看用户列表</button>
          <button class="btn">系统日志</button>
          <button class="btn">数据备份</button>
          <button class="btn">性能监控</button>
        </div>
      </div>
      
      <div class="card">
        <h2>文件上传</h2>
        <FileUpload />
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
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  max-width: 1200px;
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
}

.stats {
  display: flex;
  justify-content: space-around;
  text-align: center;
}

.stat-item {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.functions {
  display: grid;
  gap: 15px;
}

.function-item h3 {
  margin: 0 0 5px 0;
  color: #333;
}

.function-item p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn:hover {
  background-color: #e0e0e0;
}

.btn.primary {
  background-color: #409EFF;
  color: white;
  border-color: #409EFF;
}

.btn.primary:hover {
  background-color: #66b1ff;
}
</style>