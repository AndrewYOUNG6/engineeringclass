<template>
  <div class="instructor-page">
    <div class="header">
      <h1>指导者页面</h1>
      <p>欢迎来到指导者管理界面</p>
    </div>
    
    <div class="content">
      <div class="card">
        <h2>功能概览</h2>
        <ul>
          <li>查看学习者进度</li>
          <li>发布学习资料</li>
          <li>答疑解惑</li>
          <li>评估学习成果</li>
        </ul>
      </div>
      
      <div class="card">
        <h2>快捷操作</h2>
        <div class="actions">
          <button class="action-btn">查看学习者列表</button>
          <button class="action-btn">发布新资料</button>
          <button class="action-btn">查看答疑区</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Instructor'
}
</script>

<style scoped>
.instructor-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.header h1 {
  color: #333;
  margin-bottom: 10px;
}

.header p {
  color: #666;
  font-size: 16px;
}

.content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.card h2 {
  color: #333;
  margin-top: 0;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 10px;
}

.card ul {
  list-style-type: none;
  padding: 0;
}

.card ul li {
  padding: 8px 0;
  border-bottom: 1px solid #eee;
  color: #555;
}

.card ul li:before {
  content: "✓";
  color: #67C23A;
  margin-right: 10px;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.action-btn {
  padding: 12px 20px;
  background-color: #409EFF;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.action-btn:hover {
  background-color: #66b1ff;
}
</style>