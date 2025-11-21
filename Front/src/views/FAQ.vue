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
/* 统一风格 - 与Help.vue保持一致 */
.faq-page {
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
  padding: 0 20px;
}

.hero-title {
  font-size: 5.6rem;
  font-weight: 600;
  line-height: 1.07143;
  letter-spacing: -0.005em;
  margin-bottom: 20px;
  color: #1d1d1f;
}

.hero-subtitle {
  font-size: 2.1rem;
  font-weight: 400;
  line-height: 1.19048;
  color: #6e6e73;
  margin: 0 auto;
  max-width: 600px;
}

/* Apple风格 内容区域 */
.content-section {
  background: #f5f5f7;
  padding: 80px 20px;
}

.container {
  max-width: 980px;
  margin: 0 auto;
  padding: 0 20px;
}

.faq-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 30px;
}

.faq-item {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 18px;
  padding: 30px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255, 255, 255, 0.5);
  position: relative;
  overflow: hidden;
  backdrop-filter: blur(20px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.faq-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  border-color: rgba(0, 113, 227, 0.5);
  background: rgba(255, 255, 255, 0.95);
}

.faq-question {
  font-size: 1.7rem;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 15px;
}

.faq-answer {
  font-size: 1.5rem;
  line-height: 1.6;
  color: #6e6e73;
}

/* 响应式设计 - 与Help.vue保持一致 */
@media (max-width: 1068px) {
  .hero-title {
    font-size: 48px;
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
  
  .content-section {
    padding: 60px 20px;
  }
  
  .faq-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .faq-item {
    padding: 24px;
  }
  
  .faq-question {
    font-size: 19px;
  }
  
  .faq-answer {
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
}
</style>