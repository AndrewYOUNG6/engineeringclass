<template>
  <div class="features-page">
    <h1>核心功能</h1>
    <div class="features-content">
      <div class="feature-section">
        <h2>智能题库系统</h2>
        <p>提供丰富的计算机专业考研题目，涵盖数据结构、计算机组成原理、操作系统、计算机网络等核心科目。</p>
      </div>
      
      <div class="feature-section">
        <h2>个性化学习路径</h2>
        <p>根据学生的基础水平和学习进度，智能推荐最适合的学习路径和复习计划。</p>
      </div>
      
      <div class="feature-section">
        <h2>进度跟踪与分析</h2>
        <p>实时记录学习进度，提供详细的数据分析和可视化报告，帮助学生了解自己的学习状况。</p>
      </div>
      
      <div class="feature-section">
        <h2>模拟考试系统</h2>
        <p>提供真实的模拟考试环境，帮助学生熟悉考试流程，提高应试能力。</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Features'
}
</script>

<style scoped>
.features-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
}

.features-page h1 {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 40px;
  font-size: 2.5rem;
  font-weight: 600;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.features-content {
  display: grid;
  gap: 30px;
}

.feature-section {
  background: #f8f9fa;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.feature-section h2 {
  color: #3498db;
  margin-bottom: 15px;
  font-size: 1.5rem;
  font-weight: 500;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.feature-section p {
  color: #555;
  line-height: 1.8;
  font-size: 1rem;
  font-weight: 400;
}

@media (max-width: 768px) {
  .features-page {
    padding: 20px 15px;
  }
  
  .features-page h1 {
    font-size: 2rem;
  }
  
  .feature-section {
    padding: 20px;
  }
}
</style>