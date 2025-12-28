<template>
  <div class="faq-container">
    <div class="hero-section">
      <h1>常见问题</h1>
      <p>解答您在使用过程中可能遇到的疑问</p>
    </div>

    <div class="content-section">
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
</template>

<script>
export default {
  name: 'FAQ'
}
</script>

<style scoped>
.faq-container {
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

.faq-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 30px;
}

.faq-item {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  margin-bottom: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(0, 0, 0, 0.03);
  transition: all 0.3s ease;
}

.faq-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.1);
}

.faq-question {
  font-size: 1.8rem;
  margin-bottom: 1.5rem;
  color: #1e3a8a;
}

.faq-answer {
  font-size: 1.1rem;
  color: #666;
  line-height: 1.6;
}

/* Apple风格装饰性背景 */
.faq-container::before {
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
  .faq-container {
    padding: 1rem;
  }

  .hero-section h1 {
    font-size: 2rem;
  }

  .faq-item {
    padding: 1.5rem;
  }

  .faq-question {
    font-size: 1.5rem;
  }
}
</style>