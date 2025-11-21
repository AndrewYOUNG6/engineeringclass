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
  background: #ffffff;
  color: #1d1d1f;
  line-height: 1.47059;
  font-weight: 400;
  letter-spacing: -0.022em;
}

/* Apple风格 Hero 区域 */
.hero-section {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f7;
  color: #1d1d1f;
  overflow: hidden;
  padding: 120px 20px 80px;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 113, 227, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  max-width: 980px;
  padding: 0 24px;
}

.hero-badge {
  display: none;
}

.hero-title {
  font-size: 56px;
  font-weight: 600;
  margin-bottom: 20px;
  line-height: 1.07143;
  letter-spacing: -0.005em;
  color: #1d1d1f;
}

.hero-subtitle {
  font-size: 21px;
  font-weight: 400;
  line-height: 1.19048;
  color: #6e6e73;
  margin: 0 auto;
  max-width: 600px;
}

/* 主要内容区域 */
.about-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  will-change: transform;
}

.about-section {
  margin-bottom: 40px;
  border-radius: 18px;
  border: none;
  overflow: hidden;
  background: none;
  box-shadow: none;
}

.section-header {
  padding: 30px 30px 0;
}

.section-header h2 {
  text-align: center;
  font-size: 32px;
  font-weight: 600;
  line-height: 1.125;
  margin-bottom: 30px;
  color: #1d1d1f;
}

.section-content {
  padding: 0 30px 30px;
}

.section-content p {
  color: #1d1d1f;
  font-size: 17px;
  line-height: 1.47059;
  margin: 0 0 15px 0;
}

/* 功能卡片 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
  margin-top: 30px;
}

.feature-card {
  background: #ffffff;
  padding: 30px;
  border-radius: 18px;
  border: 1px solid #e5e5e7;
  text-align: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05), 0 2px 4px rgba(0, 0, 0, 0.08);
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 12px rgba(0, 0, 0, 0.1), 0 4px 8px rgba(0, 0, 0, 0.12);
  border-color: rgba(0, 113, 227, 0.5);
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 16px;
}

.feature-card h3 {
  color: #1d1d1f;
  font-size: 1.3rem;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.feature-card p {
  color: #6e6e73;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 团队成员 */
.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
  margin-top: 30px;
}

.team-member {
  background: #ffffff;
  padding: 30px;
  border-radius: 18px;
  border: 1px solid #e5e5e7;
  text-align: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05), 0 2px 4px rgba(0, 0, 0, 0.08);
}

.team-member:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 12px rgba(0, 0, 0, 0.1), 0 4px 8px rgba(0, 0, 0, 0.12);
  border-color: rgba(0, 113, 227, 0.5);
}

.member-avatar {
  font-size: 4rem;
  margin-bottom: 16px;
}

.team-member h3 {
  color: #1d1d1f;
  font-size: 1.3rem;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.team-member p {
  color: #6e6e73;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 联系信息 */
.contact-info-modern {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-top: 30px;
}

.contact-info-modern p {
  color: #6e6e73;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.contact-info-modern strong {
  color: #1d1d1f;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    padding: 60px 20px 40px;
  }
  
  .hero-title {
    font-size: 40px;
  }
  
  .hero-subtitle {
    font-size: 19px;
  }
  
  .about-container {
    padding: 40px 20px;
  }
  
  .section-header, .section-content {
    padding-left: 24px;
    padding-right: 24px;
  }
  
  .features-grid, .team-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .feature-card, .team-member {
    padding: 24px;
  }
  
  .contact-info-modern {
    grid-template-columns: 1fr;
    gap: 15px;
  }
}

@media (max-width: 390px) {
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 17px;
  }
  
  .about-container {
    padding: 20px;
  }
  
  .section-header, .section-content {
    padding-left: 20px;
    padding-right: 20px;
  }
  
  .features-grid, .team-grid {
    gap: 16px;
  }
  
  .feature-card, .team-member {
    padding: 20px;
  }
}
</style>