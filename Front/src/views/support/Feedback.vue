<template>
  <div class="feedback-container">
    <div class="hero-section">
      <h1>意见反馈</h1>
      <p>您的宝贵意见是我们改进的动力</p>
    </div>

    <div class="content-section">
      <div class="content-container">
        
        <!-- 反馈表单模块 -->
        <div class="feedback-module">
          <div class="module-header">
            <div class="module-icon">💬</div>
            <div class="module-header-text">
              <h2 class="module-title">提交反馈</h2>
              <p class="module-subtitle">请详细描述您的问题或建议，我们会认真对待每一条反馈</p>
            </div>
          </div>
          
          <div class="module-content">
            <form @submit.prevent="submitFeedback" class="feedback-form">
              <div class="form-group">
                <label for="feedbackType" class="form-label">反馈类型</label>
                <select id="feedbackType" v-model="feedback.type" required class="form-select">
                  <option value="">请选择反馈类型</option>
                  <option value="bug">Bug反馈</option>
                  <option value="feature">功能建议</option>
                  <option value="content">内容建议</option>
                  <option value="experience">用户体验</option>
                  <option value="other">其他</option>
                </select>
              </div>

              <div class="form-group">
                <label for="title" class="form-label">标题</label>
                <input type="text" id="title" v-model="feedback.title" placeholder="请简要描述您的反馈" required class="form-input">
              </div>

              <div class="form-group">
                <label for="content" class="form-label">详细描述</label>
                <textarea id="content" v-model="feedback.content" placeholder="请详细描述您遇到的问题或建议" rows="6" required class="form-textarea"></textarea>
              </div>

              <div class="form-group">
                <label for="contact" class="form-label">联系方式（选填）</label>
                <input type="text" id="contact" v-model="feedback.contact" placeholder="邮箱或手机号，方便我们联系您" class="form-input">
              </div>

              <button type="submit" class="submit-btn" :disabled="isSubmitting">
                {{ isSubmitting ? '提交中...' : '提交反馈' }}
              </button>
            </form>
          </div>
        </div>

        <!-- 联系方式模块 -->
        <div class="contact-module">
          <div class="module-header">
            <div class="module-icon">📞</div>
            <div class="module-header-text">
              <h2 class="module-title">其他联系方式</h2>
              <p class="module-subtitle">您也可以通过以下方式联系我们</p>
            </div>
          </div>
          
          <div class="module-content">
            <div class="contact-methods">
              <div class="contact-method">
                <div class="method-icon">📧</div>
                <div class="method-content">
                  <h3 class="method-title">邮箱</h3>
                  <p class="method-text">support@yantu.com</p>
                </div>
              </div>
              <div class="contact-method">
                <div class="method-icon">📞</div>
                <div class="method-content">
                  <h3 class="method-title">电话</h3>
                  <p class="method-text">400-123-4567</p>
                </div>
              </div>
              <div class="contact-method">
                <div class="method-icon">🏢</div>
                <div class="method-content">
                  <h3 class="method-title">地址</h3>
                  <p class="method-text">四川师范大学计算机科学学院</p>
                </div>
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
  name: 'Feedback',
  data() {
    return {
      feedback: {
        type: '',
        title: '',
        content: '',
        contact: ''
      },
      isSubmitting: false
    }
  },
  methods: {
    async submitFeedback() {
  // 验证表单
  if (!this.feedback.type) {
    alert('请选择反馈类型')
    return
  }
  if (!this.feedback.title.trim()) {
    alert('请输入标题')
    return
  }
  if (!this.feedback.content.trim()) {
    alert('请输入详细描述')
    return
  }

  this.isSubmitting = true
  
  try {
    console.log('提交反馈数据:', this.feedback)
    
    const response = await fetch('http://localhost:8080/api/feedback', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(this.feedback)
    });
    
    console.log('响应状态:', response.status)
    const data = await response.json();
    console.log('响应数据:', data)
    
    // 修复这里的判断逻辑
    if (response.ok) {
      // HTTP状态码在200-299范围内表示成功
      alert('感谢您的反馈！我们会尽快处理并回复您。')
      this.resetForm()
    } else {
      // 服务器返回了错误状态码
      alert(data.message || '提交失败，请稍后重试。')
    }
  } catch (error) {
    console.error('提交反馈错误:', error)
    alert('提交失败，请检查网络连接后重试。')
  } finally {
    this.isSubmitting = false
  }
},
    resetForm() {
      this.feedback = {
        type: '',
        title: '',
        content: '',
        contact: ''
      }
    }
  }
}
</script>

<style scoped>
.feedback-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #ffffff 0%, #f5f5f7 100%);
  padding: 2rem;
  position: relative;
  overflow: hidden;
}

.hero-section {
  text-align: center;
  margin-bottom: 3rem;
  position: relative;
  z-index: 2;
}

.hero-section h1 {
  font-size: 3rem;
  font-weight: 800;
  background: linear-gradient(120deg, #1e3a8a, #3b82f6);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 1rem;
}

.hero-section p {
  font-size: 1.2rem;
  color: #666;
  max-width: 600px;
  margin: 0 auto;
}

.content-section {
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  z-index: 2;
}

.content-container {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.feedback-module,
.contact-module {
  background: white;
  border-radius: 20px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  border: 1px solid rgba(0, 0, 0, 0.03);
}

.module-header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.module-icon {
  font-size: 2rem;
}

.module-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e3a8a;
  margin: 0;
}

.module-subtitle {
  font-size: 1rem;
  color: #666;
  margin: 0;
}

.module-content {
  padding: 1rem 0;
}

.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-weight: 600;
  color: #333;
}

.form-input,
.form-select,
.form-textarea {
  padding: 0.8rem;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 1rem;
}

.form-textarea {
  resize: vertical;
}

.submit-btn {
  background: #3b82f6;
  color: white;
  border: none;
  padding: 1rem 2rem;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.3s;
  align-self: flex-start;
}

.submit-btn:hover:not(:disabled) {
  background: #1e3a8a;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.contact-methods {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1rem;
}

.contact-method {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.method-icon {
  font-size: 1.5rem;
}

.method-title {
  font-weight: 600;
  margin: 0 0 0.25rem 0;
}

.method-text {
  font-size: 0.9rem;
  color: #666;
  margin: 0;
}

/* Apple风格装饰性背景 */
.feedback-container::before {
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
  .feedback-container {
    padding: 1rem;
  }

  .hero-section h1 {
    font-size: 2rem;
  }

  .feedback-module,
  .contact-module {
    padding: 1.5rem;
  }

  .contact-methods {
    grid-template-columns: 1fr;
  }
}
</style>