<template>
  <div class="about-page">
    <!-- 现代化 Hero 区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <div class="hero-badge">
          <span>🎓</span>
          <span>关于我们</span>
        </div>
        <h1 class="hero-title">研途考研辅助平台</h1>
        <p class="hero-subtitle">专注于为考研学子提供全方位的学习支持和备考指导</p>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="about-container">
      <!-- 平台介绍 -->
      <div class="about-section">
        <div class="section-header">
          <h2>平台简介</h2>
        </div>
        <div class="section-content">
          <p>研途考研辅助平台是由四川师范大学计算机科学学院开发的专业考研学习平台。我们致力于为广大考研学子提供高效、便捷、个性化的学习体验，帮助每一位考生实现自己的研究生梦想。</p>
          <p>平台集成了智能学习推荐、个性化复习计划、在线练习系统、学习进度跟踪等多项功能，通过科技手段让考研备考变得更加科学和高效。</p>
        </div>
      </div>

      <!-- 核心功能 -->
      <div class="about-section">
        <div class="section-header">
          <h2>核心功能</h2>
        </div>
        <div class="section-content">
          <div class="features-grid">
            <div class="feature-card">
              <div class="feature-icon">📚</div>
              <h3>智能学习推荐</h3>
              <p>基于AI算法，根据用户的学习情况和目标院校，智能推荐最适合的学习内容和复习策略。</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">📊</div>
              <h3>个性化复习计划</h3>
              <p>根据考试时间和个人基础，制定专属的复习计划，科学分配各科目学习时间。</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">✍️</div>
              <h3>在线练习系统</h3>
              <p>提供海量真题和模拟题，支持智能组卷、错题收集、知识点分析等功能。</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">📈</div>
              <h3>学习进度跟踪</h3>
              <p>实时监控学习进度，生成详细的学习报告，帮助用户及时调整学习策略。</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 团队介绍 -->
      <div class="about-section">
        <div class="section-header">
          <h2>开发团队</h2>
        </div>
        <div class="section-content">
          <div class="team-grid">
            <div class="team-member">
              <div class="member-avatar">👨‍💻</div>
              <h3>技术团队</h3>
              <p>由计算机科学学院优秀研究生组成，具备丰富的Web开发和AI算法经验。</p>
            </div>
            <div class="team-member">
              <div class="member-avatar">👩‍🏫</div>
              <h3>教研团队</h3>
              <p>汇聚各科目优秀教师，提供专业的考研指导和教学内容设计。</p>
            </div>
            <div class="team-member">
              <div class="member-avatar">🎯</div>
              <h3>产品团队</h3>
              <p>深入了解用户需求，持续优化产品体验，确保平台功能贴合考生实际需求。</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 联系我们 -->
      <div class="about-section">
        <div class="section-header">
          <h2>联系我们</h2>
        </div>
        <div class="section-content">
          <p>如果您有任何问题、建议或合作意向，欢迎通过以下方式联系我们：</p>
          <div class="contact-info-modern">
            <p><strong>📧 邮箱：</strong>contact@yantu.com</p>
            <p><strong>📞 电话：</strong>400-123-4567</p>
            <p><strong>📍 地址：</strong>四川省成都市四川师范大学计算机科学学院</p>
            <p><strong>🕐 工作时间：</strong>周一至周五 9:00-18:00</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'About'
}
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background: #fafafa;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 现代化 Hero 区域 - 玻璃拟态设计 */
.hero-section {
  position: relative;
  height: 50vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 119, 198, 0.3) 0%, transparent 50%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  max-width: 800px;
  padding: 0 24px;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 50px;
  padding: 12px 24px;
  margin-bottom: 24px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 800;
  margin-bottom: 16px;
  line-height: 1.1;
  background: linear-gradient(135deg, #ffffff 0%, #f0f0f0 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 1.3rem;
  font-weight: 400;
  opacity: 0.9;
  max-width: 500px;
  margin: 0 auto;
}

/* 主要内容区域 */
.about-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 24px;
  will-change: transform;
}

.about-section {
  background: #ffffff;
  margin-bottom: 40px;
  border-radius: 24px;
  box-shadow: 
    0 4px 6px -1px rgba(0, 0, 0, 0.1),
    0 2px 4px -1px rgba(0, 0, 0, 0.06);
  border: 1px solid #f3f4f6;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  will-change: transform;
}

.about-section:hover {
  box-shadow: 
    0 20px 25px -5px rgba(0, 0, 0, 0.1),
    0 10px 10px -5px rgba(0, 0, 0, 0.04);
  transform: translateY(-2px);
}

.section-header {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 32px;
  border-bottom: 1px solid #e5e7eb;
}

.section-header h2 {
  margin: 0;
  font-size: 1.8rem;
  font-weight: 700;
  color: #1a1a1a;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-header h2::before {
  content: '';
  width: 4px;
  height: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.section-content {
  padding: 40px 32px;
}

.section-content p {
  color: #4b5563;
  line-height: 1.8;
  margin-bottom: 20px;
  font-size: 1.05rem;
}

/* 功能卡片网格 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.feature-card {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 32px 24px;
  border-radius: 16px;
  text-align: center;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 16px;
}

.feature-card h3 {
  color: #1a1a1a;
  font-size: 1.3rem;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.feature-card p {
  color: #4b5563;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 团队成员网格 */
.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.team-member {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 32px 24px;
  border-radius: 16px;
  text-align: center;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

.team-member:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}

.member-avatar {
  font-size: 3rem;
  margin-bottom: 16px;
}

.team-member h3 {
  color: #1a1a1a;
  font-size: 1.3rem;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.team-member p {
  color: #4b5563;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 联系信息 */
.contact-info-modern {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 24px;
  border-radius: 16px;
  margin-top: 24px;
  border: 1px solid #e5e7eb;
}

.contact-info-modern p {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.contact-info-modern strong {
  color: #667eea;
  min-width: 100px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    height: 40vh;
  }
  
  .hero-title {
    font-size: 2.5rem;
  }
  
  .hero-subtitle {
    font-size: 1.1rem;
  }
  
  .about-container {
    padding: 40px 16px;
  }
  
  .section-header {
    padding: 24px;
  }
  
  .section-header h2 {
    font-size: 1.5rem;
  }
  
  .section-content {
    padding: 24px;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .team-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .hero-section {
    height: 35vh;
  }
  
  .hero-title {
    font-size: 2rem;
  }
  
  .hero-badge {
    padding: 10px 20px;
    font-size: 14px;
  }
  
  .about-container {
    padding: 30px 12px;
  }
}
</style>