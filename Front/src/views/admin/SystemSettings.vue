<template>
  <div class="system-settings">
    <div class="page-header">
      <h2>系统设置</h2>
      <p>管理系统配置和参数</p>
    </div>
    
    <div class="settings-content">
      <div class="settings-card">
        <h3>系统配置</h3>
        <p>系统设置功能正在开发中...</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SystemSettings'
}
</script>

<style scoped>
.system-settings {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e8e8e8;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #2c3e50;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.settings-content {
  max-width: 900px;
}

.settings-card {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.settings-card h3 {
  margin: 0 0 15px 0;
  color: #333;
  font-size: 18px;
}

.settings-card p {
  margin: 0;
  color: #666;
  font-size: 14px;
}
</style>

