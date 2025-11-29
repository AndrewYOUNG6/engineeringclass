<template>
  <div class="feedback-page">
    <!-- Apple风格 Hero 区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">意见反馈</h1>
        <p class="hero-subtitle">您的宝贵意见是我们改进的动力</p>
      </div>
    </div>

    <!-- Apple风格 内容区域 -->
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
        
        // 使用 fetch 替代 apiClient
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
        
        if (data.success) {
          alert('感谢您的反馈！我们会尽快处理并回复您。')
          this.resetForm()
        } else {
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
/* Apple风格设计系统 */
.feedback-page {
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

/* Apple风格 内容区域 */
.content-section {
  background: #ffffff;
  padding: 80px 20px;
}

.content-container {
  max-width: 980px;
  margin: 0 auto;
}

.feedback-module,
.contact-module {
  margin-bottom: 100px;
}

.contact-module:last-child {
  margin-bottom: 0;
}

.module-header {
  display: flex;
  align-items: center;
  gap: 30px;
  margin-bottom: 40px;
  text-align: left;
}

.module-icon {
  font-size: 48px;
  line-height: 1;
  flex-shrink: 0;
}

.module-header-text {
  flex: 1;
}

.module-title {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.125;
  margin-bottom: 8px;
  color: #1d1d1f;
}

.module-subtitle {
  font-size: 14px;
  color: #6e6e73;
  font-weight: 400;
  line-height: 1.4;
  margin: 0;
}

.module-content {
  background: rgba(245, 245, 247, 0.6);
  border-radius: 18px;
  padding: 40px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* 表单样式 */
.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 600;
  color: #1d1d1f;
  line-height: 1.47059;
}

.form-input,
.form-select,
.form-textarea {
  font-size: 14px;
  padding: 12px;
  border: 1px solid #d2d2d7;
  border-radius: 8px;
  background: #ffffff;
  color: #1d1d1f;
  line-height: 1.47059;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  outline: none;
  border-color: #0071e3;
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
}

.form-input::placeholder,
.form-textarea::placeholder {
  color: #86868b;
}

.submit-btn {
  background: #0071e3;
  color: #ffffff;
  border: none;
  padding: 14px 32px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-top: 16px;
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.15);
}

.submit-btn:hover:not(:disabled) {
  background: #0077ed;
  box-shadow: 0 6px 16px rgba(0, 113, 227, 0.2);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 联系方式样式 */
.contact-methods {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}

.contact-method {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.contact-method:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.method-icon {
  font-size: 32px;
  line-height: 1;
  flex-shrink: 0;
}

.method-content {
  flex: 1;
}

.method-title {
  font-size: 14px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 4px 0;
  line-height: 1.47059;
}

.method-text {
  font-size: 13px;
  color: #6e6e73;
  margin: 0;
  line-height: 1.47059;
}

/* 响应式设计 */
@media (max-width: 1068px) {
  .hero-title {
    font-size: 48px;
  }
  
  .module-title {
    font-size: 28px;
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
  
  .module-header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .module-icon {
    font-size: 48px;
  }
  
  .module-title {
    font-size: 24px;
  }
  
  .module-subtitle {
    font-size: 17px;
  }
  
  .module-content {
    padding: 30px;
  }
  
  .feedback-form {
    gap: 20px;
  }
  
  .form-label {
    font-size: 15px;
  }
  
  .form-input,
  .form-select,
  .form-textarea {
    font-size: 15px;
    padding: 14px;
  }
  
  .submit-btn {
    font-size: 15px;
    padding: 14px 28px;
  }
  
  .contact-methods {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .contact-method {
    padding: 16px;
  }
  
  .method-icon {
    font-size: 28px;
  }
  
  .method-title {
    font-size: 15px;
  }
  
  .method-text {
    font-size: 13px;
  }
  
  .feedback-module,
  .contact-module {
    margin-bottom: 60px;
  }
}

@media (max-width: 390px) {
  .hero-title {
    font-size: 32px;
  }
  
  .hero-subtitle {
    font-size: 17px;
  }
  
  .module-title {
    font-size: 21px;
  }
  
  .module-content {
    padding: 24px;
  }
  
  .contact-method {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
}
</style>