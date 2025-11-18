<template>
  <div class="help-page">
    <!-- Apple风格 Hero 区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">使用帮助</h1>
        <p class="hero-subtitle">快速上手研途平台，让考研之路更加顺畅</p>
      </div>
    </div>

    <!-- Apple风格 功能模块 -->
    <div class="modules-section">
      <div class="module-container">
        <div class="module-card" @click="scrollToSection('register')">
          <div class="module-icon">🚀</div>
          <h3 class="module-title">快速开始</h3>
          <p class="module-desc">账号注册、登录和个人设置</p>
          <div class="module-link">
            <span>了解更多</span>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M5 12h14m-7-7l7 7-7 7"/>
            </svg>
          </div>
        </div>
        
        <div class="module-card" @click="scrollToSection('practice')">
          <div class="module-icon">📚</div>
          <h3 class="module-title">题库使用</h3>
          <p class="module-desc">智能练习和题目管理</p>
          <div class="module-link">
            <span>了解更多</span>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M5 12h14m-7-7l7 7-7 7"/>
            </svg>
          </div>
        </div>
        
        <div class="module-card" @click="scrollToSection('progress')">
          <div class="module-icon">📊</div>
          <h3 class="module-title">数据分析</h3>
          <p class="module-desc">学习进度和成绩跟踪</p>
          <div class="module-link">
            <span>了解更多</span>
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M5 12h14m-7-7l7 7-7 7"/>
            </svg>
          </div>
        </div>
      </div>
    </div>

    <!-- Apple风格 详细内容 -->
    <div class="details-section">
      <div class="details-container">
        
        <!-- 快速开始 -->
        <div id="register" class="detail-module">
          <div class="module-header">
            <div class="module-icon-large">🚀</div>
            <div class="module-header-text">
              <h2 class="module-title-large">快速开始</h2>
              <p class="module-subtitle-large">轻松注册，开启考研之旅</p>
            </div>
          </div>
          <div class="module-steps">
            <div class="step-item">
              <div class="step-number">1</div>
              <div class="step-content">
                <h4>访问注册页面</h4>
                <p>点击首页右上角的"注册"按钮，进入账号注册页面</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">2</div>
              <div class="step-content">
                <h4>填写基本信息</h4>
                <p>输入用户名、邮箱地址、密码等必要信息</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">3</div>
              <div class="step-content">
                <h4>验证邮箱</h4>
                <p>系统会发送验证邮件到您的邮箱，点击邮件中的链接完成验证</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 题库使用 -->
        <div id="practice" class="detail-module">
          <div class="module-header">
            <div class="module-icon-large">📚</div>
            <div class="module-header-text">
              <h2 class="module-title-large">题库使用</h2>
              <p class="module-subtitle-large">智能练习，高效备考</p>
            </div>
          </div>
          <div class="module-steps">
            <div class="step-item">
              <div class="step-number">1</div>
              <div class="step-content">
                <h4>选择题库</h4>
                <p>根据您的专业和考试科目，选择相应的题库</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">2</div>
              <div class="step-content">
                <h4>设置练习模式</h4>
                <p>可以选择章节练习、随机练习或模拟考试模式</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">3</div>
              <div class="step-content">
                <h4>开始答题</h4>
                <p>仔细阅读题目，选择正确答案，系统会实时显示答题情况</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 数据分析 -->
        <div id="progress" class="detail-module">
          <div class="module-header">
            <div class="module-icon-large">📊</div>
            <div class="module-header-text">
              <h2 class="module-title-large">数据分析</h2>
              <p class="module-subtitle-large">学习进度和成绩跟踪</p>
            </div>
          </div>
          <div class="module-steps">
            <div class="step-item">
              <div class="step-number">1</div>
              <div class="step-content">
                <h4>查看学习进度</h4>
                <p>在个人中心查看各科目的学习进度和完成情况</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">2</div>
              <div class="step-content">
                <h4>生成学习报告</h4>
                <p>系统会自动生成详细的学习报告和成绩分析</p>
              </div>
            </div>
            <div class="step-item">
              <div class="step-number">3</div>
              <div class="step-content">
                <h4>分析薄弱环节</h4>
                <p>根据数据分析结果，找出需要重点复习的知识点</p>
              </div>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Help',
  methods: {
    scrollToSection(sectionId) {
      const element = document.getElementById(sectionId);
      if (element) {
        element.scrollIntoView({ 
          behavior: 'smooth',
          block: 'start'
        });
      }
    }
  }
}
</script>

<style scoped>
/* Apple风格设计系统 */
.help-page {
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', Roboto, sans-serif;
  background: #ffffff;
  color: #1d1d1f;
  line-height: 1.47059;
  font-weight: 400;
  letter-spacing: -0.022em;
}

/* Apple风格 Hero 区域 */
.hero-section {
  background: #f5f5f7;
  padding: 120px 20px 80px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-content {
  max-width: 980px;
  margin: 0 auto;
}

.hero-title {
  font-size: 5.6rem;
  font-weight: 600;
  line-height: 1.07143;
  letter-spacing: -0.005em;
  margin-bottom: 20px;
  color: #1d1d1f;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.hero-subtitle {
  font-size: 2.1rem;
  font-weight: 400;
  line-height: 1.19048;
  color: #6e6e73;
  margin: 0 auto;
  max-width: 600px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

/* Apple风格 功能模块 */
.modules-section {
  padding: 80px 20px;
  background: #ffffff;
}

.module-container {
  max-width: 980px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.module-card {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 18px;
  padding: 40px 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255, 255, 255, 0.5);
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.module-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  border-color: rgba(0, 113, 227, 0.5);
  background: rgba(255, 255, 255, 0.95);
}

.module-icon {
  font-size: 64px;
  margin-bottom: 20px;
  line-height: 1;
}

.module-title {
  font-size: 2.4rem;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1d1d1f;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.module-desc {
  font-size: 1.7rem;
  color: #6e6e73;
  margin-bottom: 24px;
  line-height: 1.47059;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.module-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #0071e3;
  font-size: 1.7rem;
  font-weight: 400;
  text-decoration: none;
  transition: gap 0.3s ease;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.module-link:hover {
  gap: 12px;
}

.module-link svg {
  width: 16px;
  height: 16px;
  stroke-width: 2;
}

/* Apple风格 详细内容 */
.details-section {
  background: #f5f5f7;
  padding: 80px 20px;
}

.details-container {
  max-width: 980px;
  margin: 0 auto;
}

.detail-module {
  margin-bottom: 120px;
}

.detail-module:last-child {
  margin-bottom: 0;
}

.module-header {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 60px;
  text-align: left;
}

.module-icon-large {
  font-size: 80px;
  line-height: 1;
  flex-shrink: 0;
}

.module-title-large {
  font-size: 4rem;
  font-weight: 600;
  line-height: 1.1;
  margin-bottom: 12px;
  color: #1d1d1f;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.module-subtitle-large {
  font-size: 2.1rem;
  color: #6e6e73;
  font-weight: 400;
  line-height: 1.19048;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.module-steps {
  display: grid;
  gap: 40px;
}

.step-item {
  display: flex;
  align-items: flex-start;
  gap: 30px;
  padding: 30px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 18px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.step-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
  border-color: rgba(0, 113, 227, 0.5);
  background: rgba(255, 255, 255, 0.95);
}

.step-number {
  width: 44px;
  height: 44px;
  background: #0071e3;
  color: #ffffff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
  flex-shrink: 0;
}

.step-content h4 {
  font-size: 2.1rem;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1d1d1f;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

.step-content p {
  font-size: 1.7rem;
  color: #6e6e73;
  line-height: 1.47059;
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

/* 响应式设计 */
@media (max-width: 1068px) {
  .hero-title {
    font-size: 48px;
  }
  
  .module-title-large {
    font-size: 32px;
  }
  
  .module-subtitle-large {
    font-size: 19px;
  }
}

@media (max-width: 734px) {
  .hero-section {
    padding: 80px 20px 60px;
  }
  
  .hero-title {
    font-size: 40px;
  }
  
  .hero-subtitle {
    font-size: 19px;
  }
  
  .modules-section {
    padding: 60px 20px;
  }
  
  .module-container {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .module-card {
    padding: 30px 20px;
  }
  
  .module-icon {
    font-size: 48px;
  }
  
  .module-title {
    font-size: 21px;
  }
  
  .module-desc {
    font-size: 15px;
  }
  
  .details-section {
    padding: 60px 20px;
  }
  
  .module-header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .module-icon-large {
    font-size: 64px;
  }
  
  .module-title-large {
    font-size: 32px;
  }
  
  .module-subtitle-large {
    font-size: 19px;
  }
  
  .detail-module {
    margin-bottom: 80px;
  }
  
  .step-item {
    flex-direction: column;
    text-align: center;
    gap: 20px;
    padding: 24px;
  }
  
  .step-number {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
  
  .step-content h4 {
    font-size: 19px;
  }
  
  .step-content p {
    font-size: 15px;
  }
}

@media (max-width: 390px) {
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 17px;
  }
  
  .module-title-large {
    font-size: 28px;
  }
  
  .module-subtitle-large {
    font-size: 17px;
  }
}
</style>