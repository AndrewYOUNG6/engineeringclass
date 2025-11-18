<template>
  <footer class="app-footer">
    <div class="footer-container">
      <!-- 主要内容区域 -->
      <div class="footer-main">
        <!-- 品牌区域 -->
        <div class="footer-section footer-brand">
          <div class="brand-logo">
            <div class="logo-icon">📚</div>
            <div class="logo-text">
              <h2 class="brand-title">研途</h2>
              <p class="brand-subtitle">计算机考研辅助平台</p>
            </div>
          </div>
          <p class="brand-description">
            专业的计算机专业考研学习平台，提供全面的题库系统、个性化学习路径和智能数据分析，助力每一位考研学子实现梦想。
          </p>
          <div class="social-links">
            <a href="https://github.com" target="_blank" rel="noopener noreferrer" class="social-link" title="GitHub">
              <svg class="social-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
              </svg>
            </a>
            <a href="mailto:support@yantu.com" class="social-link" title="邮箱">
              <svg class="social-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/>
              </svg>
            </a>
            <a href="#" class="social-link" title="微信">
              <svg class="social-icon" viewBox="0 0 24 24" fill="currentColor">
                <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.047c.134 0 .24-.111.24-.247 0-.06-.023-.12-.038-.177l-.327-1.233a.582.582 0 0 1 .023-.369 9.65 9.65 0 0 0 1.113-4.083c0-2.645-1.995-4.85-4.607-5.242zm-2.67 3.184c.536 0 .97.448.97.999a.975.975 0 0 1-.97.997.975.975 0 0 1-.97-.997c0-.551.434-.999.97-.999zm4.64 1.328c.562 0 1.017.448 1.017.999a.975.975 0 0 1-1.017.997.975.975 0 0 1-1.017-.997c0-.551.455-.999 1.017-.999z"/>
              </svg>
            </a>
          </div>
        </div>

        <!-- 产品服务 -->
        <div class="footer-section">
          <h3 class="footer-title">产品服务</h3>
          <ul class="footer-links">
            <li><router-link to="/about/platform">平台介绍</router-link></li>
            <li><router-link to="/model">核心功能</router-link></li>
            <li><router-link to="/model">题库系统</router-link></li>
                <li><router-link to="/model">学习路径</router-link></li>
                <li><router-link to="/model">进度跟踪</router-link></li>
          </ul>
        </div>

        <!-- 用户支持 -->
        <div class="footer-section">
          <h3 class="footer-title">用户支持</h3>
          <ul class="footer-links">
            <li><router-link to="/support/help">使用帮助</router-link></li>
            <li><router-link to="/support/faq">常见问题</router-link></li>
            <li><router-link to="/support/feedback">意见反馈</router-link></li>
            <li><router-link to="/support/terms">服务条款</router-link></li>
            <li><router-link to="/support/privacy">隐私政策</router-link></li>
          </ul>
        </div>

        <!-- 联系我们 -->
        <div class="footer-section">
          <h3 class="footer-title">联系我们</h3>
          <ul class="footer-links contact-links">
            <li class="contact-item">
              <span class="contact-icon">📧</span>
              <span class="contact-text">support@yantu.com</span>
            </li>
            <li class="contact-item">
              <span class="contact-icon">📞</span>
              <span class="contact-text">400-123-4567</span>
            </li>
            <li class="contact-item">
              <span class="contact-icon">🕒</span>
              <span class="contact-text">工作日 9:00-18:00</span>
            </li>
            <li class="contact-item">
              <span class="contact-icon">📍</span>
              <span class="contact-text">四川师范大学</span>
            </li>
          </ul>
        </div>
      </div>
      
      <!-- 底部版权信息 -->
      <div class="footer-bottom">
        <div class="footer-bottom-content">
          <div class="copyright-main">
            <p class="copyright-text">&copy; 2026 研途 - 计算机专业考研辅助平台. 版权所有</p>
            <p class="copyright-sub">Software Engineering Course Project | Computer Science &amp; Technology</p>
          </div>
          <div class="footer-bottom-links">
            <router-link to="/about/team">关于我们</router-link>
            <span class="separator">|</span>
            <router-link to="/support/privacy">隐私政策</router-link>
            <span class="separator">|</span>
            <router-link to="/support/terms">服务条款</router-link>
          </div>
        </div>
      </div>
    </div>
  </footer>
</template>

<script>
export default {
  name: 'AppFooter',
  methods: {
    scrollToTop() {
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      });
    },
    navigateTo(path) {
      this.scrollToTop();
      if (this.$router) {
        this.$router.push(path);
      }
    }
  }
}
</script>

<style scoped>
.app-footer {
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
  color: #ffffff;
  margin-top: auto;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  position: relative;
  overflow: hidden;
}

.app-footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 119, 198, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.footer-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
  position: relative;
  z-index: 1;
}

.footer-main {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 60px;
  padding: 80px 0 60px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-section {
  min-width: 0;
}

/* 品牌区域样式 */
.footer-brand {
  padding-right: 40px;
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.logo-icon {
  font-size: 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #ffffff 0%, #e2e8f0 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin: 4px 0 0 0;
  font-weight: 400;
}

.brand-description {
  font-size: 15px;
  line-height: 1.7;
  color: #cbd5e1;
  margin-bottom: 32px;
  font-weight: 400;
}

/* 通用标题样式 */
.footer-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #ffffff;
  position: relative;
  display: inline-block;
}

.footer-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 32px;
  height: 2px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

/* 链接样式 */
.footer-links {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-links li {
  margin-bottom: 16px;
}

.footer-links a {
  color: #94a3b8;
  text-decoration: none;
  font-size: 15px;
  line-height: 1.6;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: inline-flex;
  align-items: center;
  position: relative;
}

.footer-links a::before {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 1px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  transition: width 0.3s ease;
}

.footer-links a:hover {
  color: #ffffff;
  transform: translateX(4px);
}

.footer-links a:hover::before {
  width: 100%;
}

/* 联系信息样式 */
.contact-links .contact-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 16px;
  color: #94a3b8;
  font-size: 15px;
  line-height: 1.6;
}

.contact-icon {
  font-size: 16px;
  margin-top: 2px;
  flex-shrink: 0;
}

.contact-text {
  color: #cbd5e1;
}

/* 社交媒体链接 */
.social-links {
  display: flex;
  gap: 16px;
  margin-top: 32px;
}

.social-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  color: #94a3b8;
  text-decoration: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.social-link:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.social-icon {
  width: 20px;
  height: 20px;
}

/* 底部版权 */
.footer-bottom {
  padding: 40px 0;
  text-align: center;
  background: rgba(0, 0, 0, 0.2);
  margin-top: 20px;
}

.footer-bottom-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.copyright-main {
  text-align: center;
  margin-bottom: 8px;
}

.copyright-text {
  margin: 0;
  font-size: 14px;
  color: #94a3b8;
  line-height: 1.6;
  font-weight: 400;
}

.copyright-sub {
  font-size: 12px;
  opacity: 0.8;
  margin: 4px 0 0 0;
  color: #64748b;
}

.footer-bottom-links {
  display: flex;
  gap: 24px;
  align-items: center;
  justify-content: center;
}

.footer-bottom-links a {
  color: #94a3b8;
  text-decoration: none;
  font-size: 13px;
  transition: all 0.3s ease;
  position: relative;
  font-weight: 500;
}

.footer-bottom-links a:hover {
  color: #ffffff;
}

.separator {
  color: #64748b;
  opacity: 0.5;
  font-weight: 300;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .footer-main {
    grid-template-columns: 1fr 1fr;
    gap: 48px;
  }
  
  .footer-brand {
    grid-column: 1 / -1;
    padding-right: 0;
    text-align: center;
  }
  
  .brand-logo {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .footer-main {
    grid-template-columns: 1fr;
    gap: 40px;
    padding: 60px 0 40px;
  }
  
  .footer-bottom-content {
    gap: 20px;
  }
  
  .footer-bottom-links {
    flex-wrap: wrap;
    gap: 16px;
  }
  
  .social-links {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .footer-container {
    padding: 0 16px;
  }
  
  .footer-main {
    padding: 40px 0 30px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .logo-icon {
    width: 48px;
    height: 48px;
    font-size: 28px;
  }
  
  .footer-title {
    font-size: 16px;
  }
  
  .footer-links a {
    font-size: 14px;
  }
}

/* 动画效果 */
.app-footer {
  animation: fadeInUp 0.8s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 悬停动画 */
.footer-section {
  animation: fadeInUp 0.8s ease-out;
  animation-fill-mode: both;
}

.footer-section:nth-child(1) { animation-delay: 0.1s; }
.footer-section:nth-child(2) { animation-delay: 0.2s; }
.footer-section:nth-child(3) { animation-delay: 0.3s; }
.footer-section:nth-child(4) { animation-delay: 0.4s; }
</style>