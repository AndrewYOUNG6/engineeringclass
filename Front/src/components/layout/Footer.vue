<template>
  <footer class="footer">
    <div class="container">
      <div class="footer-content">
        <div class="footer-section">
          <h3 class="footer-title">计算机专业考研平台</h3>
          <p class="footer-description">一站式学习平台，专注408考研核心内容，助你高效备考。</p>
        </div>
        
        <div class="footer-section">
          <h4 class="footer-heading">快速链接</h4>
          <ul class="footer-links">
            <li><router-link to="/about">关于我们</router-link></li>
            <li><router-link to="/feedback">联系我们</router-link></li>
            <li><router-link to="/support/privacy">隐私政策</router-link></li>
            <li><router-link to="/support/terms">服务条款</router-link></li>
          </ul>
        </div>
        
        <div class="footer-section">
          <h4 class="footer-heading">学习资源</h4>
          <ul class="footer-links">
            <li><router-link to="/model">首页</router-link></li>
            <li><router-link to="/help">使用帮助</router-link></li>
            <li><router-link to="/faq">常见问题</router-link></li>
            <li><router-link to="/feedback">意见反馈</router-link></li>
          </ul>
        </div>
        
        <div class="footer-section">
          <h4 class="footer-heading">关注我们</h4>
          <div class="social-links">
            <a href="#" class="social-link"><i class="fab fa-wechat"></i></a>
            <a href="#" class="social-link"><i class="fab fa-qq"></i></a>
            <a href="#" class="social-link"><i class="fab fa-weibo"></i></a>
            <a href="#" class="social-link"><i class="fab fa-github"></i></a>
          </div>
        </div>
      </div>
      
      <div class="footer-bottom">
        <p>&copy; {{ currentYear }} 计算机专业考研平台. 保留所有权利.</p>
      </div>
    </div>
  </footer>
</template>

<script>
export default {
  name: 'Footer',
  computed: {
    currentYear() {
      return new Date().getFullYear()
    }
  }
}
</script>

<style scoped>
.footer {
  background: var(--bg-dark);
  color: var(--text-light);
  padding: 4rem 0 2rem;
  margin-top: auto;
}

.container {
  max-width: 120rem;
  margin: 0 auto;
  padding: 0 2rem;
}

.footer-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(25rem, 1fr));
  gap: 3rem;
  margin-bottom: 3rem;
}

.footer-section h3,
.footer-section h4 {
  margin-bottom: 1.5rem;
}

.footer-title {
  font-size: 2rem;
  color: var(--white);
}

.footer-heading {
  font-size: 1.6rem;
  color: var(--white);
  margin-bottom: 1.5rem;
}

.footer-description {
  font-size: 1.4rem;
  line-height: 1.6;
  color: var(--text-light);
}

.footer-links {
  list-style: none;
}

.footer-links li {
  margin-bottom: 0.8rem;
}

.footer-links a {
  color: var(--text-light);
  text-decoration: none;
  font-size: 1.4rem;
  transition: var(--transition);
}

.footer-links a:hover {
  color: var(--primary-color);
}

.social-links {
  display: flex;
  gap: 1.5rem;
}

.social-link {
  color: var(--text-light);
  font-size: 2rem;
  transition: var(--transition);
}

.social-link:hover {
  color: var(--primary-color);
}

.footer-bottom {
  border-top: 1px solid var(--border-color);
  padding-top: 2rem;
  text-align: center;
}

.footer-bottom p {
  font-size: 1.2rem;
  color: var(--text-light);
}
</style>