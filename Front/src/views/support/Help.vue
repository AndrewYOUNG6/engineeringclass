<template>
  <div class="help-container">
    <div class="hero-section">
      <h1>使用帮助</h1>
      <p>为您提供详细的平台使用指导</p>
    </div>

    <div class="content-section">
      <div class="help-category">
        <h2>📚 用户指南</h2>
        <ul>
          <li><strong>注册账号：</strong>点击右上角"注册"按钮，填写基本信息完成账号注册</li>
          <li><strong>登录系统：</strong>输入用户名和密码登录平台</li>
          <li><strong>完善资料：</strong>在个人中心完善个人信息和学习偏好</li>
        </ul>
      </div>

      <div class="help-category">
        <h2>💻 功能使用</h2>
        <ul>
          <li><strong>选择模型：</strong>在首页选择适合的AI模型进行交互</li>
          <li><strong>开始对话：</strong>在输入框中输入您的问题，点击发送或按回车键</li>
          <li><strong>查看历史：</strong>在左侧菜单中查看对话历史记录</li>
          <li><strong>调整参数：</strong>根据需要调整温度、最大token数等参数</li>
        </ul>
      </div>

      <div class="help-category">
        <h2>⚙️ 设置选项</h2>
        <ul>
          <li><strong>主题切换：</strong>在设置中可切换浅色/深色主题</li>
          <li><strong>语言设置：</strong>支持多语言界面切换</li>
          <li><strong>通知管理：</strong>自定义接收通知的类型和频率</li>
        </ul>
      </div>

      <div class="help-category">
        <h2>📱 移动端使用</h2>
        <ul>
          <li><strong>响应式设计：</strong>平台完全适配移动设备屏幕</li>
          <li><strong>触控优化：</strong>针对触摸操作进行了专门优化</li>
          <li><strong>离线缓存：</strong>部分内容支持离线查看</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Help'
}
</script>

<style scoped>
.help-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #ffffff 0%, #f5f5f7 100%);
  padding: 2rem;
  position: relative;
  overflow: hidden;
}

.hero-section {
  text-align: center;
  padding: 80px 20px;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  margin-bottom: 3rem;
  position: relative;
  z-index: 2;
  border-radius: 0 0 40px 40px;
}

.hero-section h1 {
  font-size: 3.5rem;
  font-weight: 800;
  color: #ffffff;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.hero-section p {
  font-size: 1.2rem;
  color: rgba(255, 255, 255, 0.9);
  max-width: 600px;
  margin: 0 auto;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 2;
}

.help-category {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(0, 0, 0, 0.03);
  transition: all 0.3s ease;
}

.help-category:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.1);
}

.help-category h2 {
  font-size: 1.8rem;
  margin-bottom: 1.5rem;
  color: #1e3a8a;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.help-category ul {
  list-style: none;
  padding: 0;
}

.help-category li {
  padding: 0.8rem 0;
  border-bottom: 1px solid #eee;
  display: flex;
  gap: 1rem;
}

.help-category li:last-child {
  border-bottom: none;
}

.help-category strong {
  color: #3b82f6;
  min-width: 100px;
}

/* Apple风格装饰性背景 */
.help-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 50% 0%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 50% 100%, rgba(200, 200, 200, 0.05) 0%, transparent 50%);
  pointer-events: none;
  z-index: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .help-container {
    padding: 1rem;
  }

  .hero-section h1 {
    font-size: 2rem;
  }

  .help-category {
    padding: 1.5rem;
  }

  .help-category h2 {
    font-size: 1.5rem;
  }
}
</style>