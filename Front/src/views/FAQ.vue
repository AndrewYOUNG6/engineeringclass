<template>
  <div class="faq-page">
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">常见问题</h1>
        <p class="hero-subtitle">解答您在使用过程中可能遇到的疑问</p>
      </div>
    </div>

    <div class="content-section">
      <div class="container">
        <div class="faq-grid">
          <div class="faq-item">
            <h3 class="faq-question">如何注册账号？</h3>
            <p class="faq-answer">点击页面右上角的"注册"按钮，填写必要信息即可完成注册。我们支持邮箱注册和手机号注册两种方式。</p>
          </div>
          
          <div class="faq-item">
            <h3 class="faq-question">如何找回密码？</h3>
            <p class="faq-answer">在登录页面点击"忘记密码"，输入注册时的邮箱或手机号，按照提示操作即可重置密码。</p>
          </div>
          
          <div class="faq-item">
            <h3 class="faq-question">题库包含哪些科目？</h3>
            <p class="faq-answer">我们的题库涵盖数据结构、计算机组成原理、操作系统、计算机网络、数据库原理等计算机专业核心课程。</p>
          </div>
          
          <div class="faq-item">
            <h3 class="faq-question">如何查看学习进度？</h3>
            <p class="faq-answer">在个人中心页面可以查看详细的学习进度报告，包括做题数量、正确率、知识点掌握情况等数据。</p>
          </div>
          
          <div class="faq-item">
            <h3 class="faq-question">是否支持离线学习？</h3>
            <p class="faq-answer">目前暂不支持离线学习功能，所有题目和学习记录都需要联网使用，以确保数据的实时同步。</p>
          </div>
          
          <div class="faq-item">
            <h3 class="faq-question">如何联系客服？</h3>
            <p class="faq-answer">您可以通过页面底部的联系方式与我们取得联系，我们的客服团队会在工作时间内及时回复。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FAQ'
}
</script>

<style scoped>
.faq-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.hero-section {
  padding: 80px 0;
  text-align: center;
  color: white;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.hero-title {
  font-size: 3rem;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
}

.hero-subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  margin-bottom: 40px;
}

.content-section {
  padding: 60px 0;
  background: white;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.faq-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 30px;
}

.faq-item {
  background: #f8f9fa;
  padding: 30px;
  border-radius: 12px;
  border-left: 4px solid #667eea;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.faq-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

.faq-question {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 15px;
}

.faq-answer {
  font-size: 1rem;
  line-height: 1.6;
  color: #5a6c7d;
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 2.5rem;
  }
  
  .faq-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .faq-item {
    padding: 20px;
  }
}
</style>