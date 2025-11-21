<template>
  <div class="technical-page">
    <!-- Apple风格 Hero 区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">技术支持</h1>
        <p class="hero-subtitle">为您提供全方位的技术帮助和解决方案</p>
      </div>
    </div>

    <div class="support-overview">
      <div class="overview-card">
        <div class="card-icon">🛠️</div>
        <h3>技术维护</h3>
        <p>7×24小时系统监控，确保平台稳定运行，及时响应和处理各类技术问题。</p>
      </div>
      
      <div class="overview-card">
        <div class="card-icon">🔧</div>
        <h3>功能更新</h3>
        <p>持续优化产品功能，定期发布更新版本，为用户提供更好的使用体验。</p>
      </div>
      
      <div class="overview-card">
        <div class="card-icon">💡</div>
        <h3>技术咨询</h3>
        <p>提供专业的技术咨询服务，帮助用户解决在使用过程中遇到的各类技术问题。</p>
      </div>
    </div>

    <div class="support-categories">
      <h2>支持服务</h2>
      <div class="categories-grid">
        <div class="category-item">
          <div class="category-header">
            <div class="category-icon">🖥️</div>
            <h4>系统支持</h4>
          </div>
          <ul class="support-list">
            <li>浏览器兼容性问题</li>
            <li>系统性能优化</li>
            <li>页面加载异常</li>
            <li>功能无法正常使用</li>
          </ul>
        </div>

        <div class="category-item">
          <div class="category-header">
            <div class="category-icon">📱</div>
            <h4>移动端支持</h4>
          </div>
          <ul class="support-list">
            <li>移动端适配问题</li>
            <li>触摸操作异常</li>
            <li>响应式布局问题</li>
            <li>移动设备兼容性</li>
          </ul>
        </div>

        <div class="category-item">
          <div class="category-header">
            <div class="category-icon">🔐</div>
            <h4>安全支持</h4>
          </div>
          <ul class="support-list">
            <li>账户安全问题</li>
            <li>数据隐私保护</li>
            <li>登录异常处理</li>
            <li>安全漏洞修复</li>
          </ul>
        </div>

        <div class="category-item">
          <div class="category-header">
            <div class="category-icon">📊</div>
            <h4>数据支持</h4>
          </div>
          <ul class="support-list">
            <li>学习数据异常</li>
            <li>数据同步问题</li>
            <li>统计报表错误</li>
            <li>数据备份恢复</li>
          </ul>
        </div>
      </div>
    </div>

    <div class="support-process">
      <h2>支持流程</h2>
      <div class="process-steps">
        <div class="step-item">
          <div class="step-number">1</div>
          <div class="step-content">
            <h4>问题反馈</h4>
            <p>用户通过反馈系统提交技术问题，详细描述遇到的问题和使用环境</p>
          </div>
        </div>

        <div class="step-item">
          <div class="step-number">2</div>
          <div class="step-content">
            <h4>问题分析</h4>
            <p>技术团队分析问题原因，确定问题类型和影响范围</p>
          </div>
        </div>

        <div class="step-item">
          <div class="step-number">3</div>
          <div class="step-content">
            <h4>解决方案</h4>
            <p>制定解决方案，进行问题修复和功能优化</p>
          </div>
        </div>

        <div class="step-item">
          <div class="step-number">4</div>
          <div class="step-content">
            <h4>结果反馈</h4>
            <p>向用户反馈处理结果，确认问题是否得到解决</p>
          </div>
        </div>
      </div>
    </div>

    <div class="contact-section">
      <h2>联系我们</h2>
      <div class="contact-info">
        <div class="contact-item">
          <div class="contact-icon">📧</div>
          <div class="contact-details">
            <h4>邮箱支持</h4>
            <p>support@yantu.com</p>
            <span class="response-time">24小时内回复</span>
          </div>
        </div>

        <div class="contact-item">
          <div class="contact-icon">💬</div>
          <div class="contact-details">
            <h4>在线客服</h4>
            <p>工作日 9:00-18:00</p>
            <span class="response-time">即时响应</span>
          </div>
        </div>

        <div class="contact-item">
          <div class="contact-icon">📞</div>
          <div class="contact-details">
            <h4>电话支持</h4>
            <p>400-123-4567</p>
            <span class="response-time">工作时间接听</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Technical'
}
</script>

<style scoped>
/* Apple风格设计系统 */
.technical-page {
  background: #ffffff;
  color: #1d1d1f;
  line-height: 1.47059;
  font-weight: 400;
  letter-spacing: -0.022em;
  padding: 0;
}

/* Apple风格 Hero 区域 */
.hero-section {
  background: #f5f5f7;
  padding: 100px 20px 80px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-content {
  max-width: 980px;
  margin: 0 auto;
}

.hero-title {
  font-size: 56px;
  font-weight: 600;
  line-height: 1.07143;
  letter-spacing: -0.005em;
  margin-bottom: 20px;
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

/* 支持概览 */
.support-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 30px;
  margin: 60px auto;
  max-width: 1200px;
  padding: 0 20px;
}

.overview-card {
  background: white;
  padding: 32px;
  border-radius: 18px;
  text-align: center;
  box-shadow: 0 4px 6px rgba(0,0,0,0.05), 0 2px 4px rgba(0,0,0,0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  border: 1px solid #e5e5e7;
}

.overview-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 12px rgba(0,0,0,0.1), 0 4px 8px rgba(0,0,0,0.12);
}

.card-icon {
  font-size: 3rem;
  margin-bottom: 16px;
}

.overview-card h3 {
  color: #1d1d1f;
  font-size: 1.3rem;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.overview-card p {
  color: #4b5563;
  font-size: 0.95rem;
  line-height: 1.6;
  margin: 0;
}

/* 支持分类 */
.support-categories {
  margin: 60px auto;
  max-width: 1200px;
  padding: 0 20px;
}

.support-categories h2 {
  text-align: center;
  font-size: 32px;
  font-weight: 600;
  line-height: 1.125;
  margin-bottom: 40px;
  color: #1d1d1f;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.category-item {
  background: #f5f5f7;
  padding: 30px;
  border-radius: 18px;
  border: 1px solid #e5e5e7;
}

.category-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.category-icon {
  font-size: 2rem;
  margin-right: 15px;
}

.category-item h4 {
  color: #1d1d1f;
  font-size: 1.3rem;
  font-weight: 600;
  margin: 0;
}

.support-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.support-list li {
  color: #5a6c7d;
  padding: 8px 0;
  border-bottom: 1px solid #e1e8ed;
  position: relative;
  padding-left: 20px;
}

.support-list li:last-child {
  border-bottom: none;
}

.support-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  width: 6px;
  height: 6px;
  background: #0071e3;
  border-radius: 50%;
}

/* 支持流程 */
.support-process {
  margin: 60px auto;
  max-width: 1200px;
  padding: 0 20px;
}

.support-process h2 {
  text-align: center;
  font-size: 32px;
  font-weight: 600;
  line-height: 1.125;
  margin-bottom: 40px;
  color: #1d1d1f;
}

.process-steps {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 30px;
}

.step-item {
  background: white;
  padding: 30px;
  border-radius: 18px;
  text-align: center;
  box-shadow: 0 4px 6px rgba(0,0,0,0.05), 0 2px 4px rgba(0,0,0,0.08);
  position: relative;
  transition: transform 0.2s ease;
  border: 1px solid #e5e5e7;
}

.step-item:hover {
  transform: translateY(-4px);
}

.step-number {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #0071e3 0%, #0056b3 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
  margin: 0 auto 20px;
}

.step-content h4 {
  color: #1d1d1f;
  font-size: 1.3rem;
  margin-bottom: 15px;
  font-weight: 600;
}

.step-content p {
  color: #5a6c7d;
  line-height: 1.6;
  margin: 0;
}

/* 联系我们 */
.contact-section {
  padding: 60px 20px;
  margin: 60px auto;
  max-width: 1200px;
  border-top: 1px solid #e5e5e7;
}

.contact-section h2 {
  text-align: center;
  font-size: 32px;
  font-weight: 600;
  line-height: 1.125;
  margin-bottom: 40px;
  color: #1d1d1f;
}

.contact-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.contact-item {
  background: #f5f5f7;
  padding: 30px;
  border-radius: 18px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  border: 1px solid #e5e5e7;
}

.contact-icon {
  font-size: 2.5rem;
  margin-bottom: 15px;
}

.contact-details h4 {
  color: #1d1d1f;
  font-size: 1.3rem;
  margin-bottom: 10px;
  font-weight: 600;
}

.contact-details p {
  color: #5a6c7d;
  font-size: 1.1rem;
  margin-bottom: 8px;
}

.response-time {
  color: #0071e3;
  font-size: 0.9rem;
  font-weight: 500;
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
  
  .support-overview {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .overview-card {
    padding: 24px;
  }
  
  .categories-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .category-item {
    padding: 24px;
  }
  
  .process-steps {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .step-item {
    padding: 24px;
  }
  
  .contact-info {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .contact-item {
    padding: 24px;
  }
}

@media (max-width: 390px) {
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 17px;
  }
  
  .support-overview, .categories-grid, .process-steps, .contact-info {
    gap: 16px;
  }
  
  .overview-card, .category-item, .step-item, .contact-item {
    padding: 20px;
  }
}
</style>