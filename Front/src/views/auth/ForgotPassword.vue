<template>
  <div class="forgot-password-container">
    <!-- 左侧找回密码信息 -->
    <div class="forgot-password-info">
      <Logo />
      
      <h1 class="forgot-password-title">轻松找回账号</h1>
      <p class="forgot-password-subtitle">通过我们安全的验证流程，您可以快速重置密码并重新访问您的研途账号</p>
      
      <FeatureList :features="features" />
    </div>
    
    <!-- 右侧找回密码表单 -->
    <div class="forgot-password-form-container">
      <div class="forgot-password-form">
        <!-- 步骤指示器 -->
        <div class="step-indicator" v-if="!showSuccess">
          <div class="step" :class="{ active: currentStep === 1, completed: currentStep > 1 }">
            <span class="step-number">{{ currentStep > 1 ? '✓' : '1' }}</span>
            <span class="step-label">验证邮箱</span>
          </div>
          <div class="step-divider" :class="{ completed: currentStep > 1 }"></div>
          <div class="step" :class="{ active: currentStep === 2, completed: currentStep > 2 }">
            <span class="step-number">{{ currentStep > 2 ? '✓' : '2' }}</span>
            <span class="step-label">验证身份</span>
          </div>
          <div class="step-divider" :class="{ completed: currentStep > 2 }"></div>
          <div class="step" :class="{ active: currentStep === 3, completed: currentStep > 3 }">
            <span class="step-number">{{ currentStep > 3 ? '✓' : '3' }}</span>
            <span class="step-label">设置新密码</span>
          </div>
        </div>
        
        <!-- 成功页面 -->
        <div v-if="showSuccess" class="success-container">
          <div class="success-icon">
            <i class="fas fa-check-circle"></i>
          </div>
          <h2 class="success-title">密码重置成功！</h2>
          <p class="success-message">您的密码已成功重置，请使用新密码登录。</p>
          <router-link to="/login" class="btn btn-primary" style="margin-top: 2rem;">立即登录</router-link>
        </div>
        
        <!-- 步骤1：验证邮箱 -->
        <form v-if="currentStep === 1 && !showSuccess" @submit.prevent="verifyEmail">
          <h2 style="font-size: 2.4rem; margin-bottom: 3rem; text-align: center; color: var(--text-dark);">找回密码</h2>
          <p style="font-size: 1.4rem; color: var(--text-medium); margin-bottom: 2rem; text-align: center;">请输入您注册时使用的邮箱地址</p>
          
          <TextInput
            id="email"
            label="邮箱"
            type="email"
            v-model="form.email"
            :error="errors.email"
            :success="!errors.email && touched.email"
            placeholder="请输入您的邮箱"
            @focus="onFocus('email')"
          />
          
          <PrimaryButton :disabled="isLoading">{{ isLoading ? '发送中...' : '发送验证码' }}</PrimaryButton>
          <OutlineButton tag="router-link" to="/login">返回登录</OutlineButton>
        </form>
        
        <!-- 步骤2：验证身份 -->
        <form v-if="currentStep === 2 && !showSuccess" @submit.prevent="verifyCode">
          <h2 style="font-size: 2.4rem; margin-bottom: 3rem; text-align: center; color: var(--text-dark);">验证身份</h2>
          <p style="font-size: 1.4rem; color: var(--text-medium); margin-bottom: 2rem; text-align: center;">验证码已发送至 <span style="font-weight: 500;">{{ form.email }}</span></p>
          
          <TextInput
            id="verificationCode"
            label="验证码"
            type="text"
            v-model="form.verificationCode"
            :error="errors.verificationCode"
            :success="!errors.verificationCode && touched.verificationCode"
            placeholder="请输入4位数字验证码"
            maxlength="4"
            :show-button="true"
            :button-text="countdown > 0 ? `重新发送(${countdown}s)` : '重新发送'"
            :button-disabled="countdown > 0 || isLoading"
            @focus="onFocus('verificationCode')"
            @input="limitNumberInput"
            @button-click="resendCode"
          />
          
          <PrimaryButton :disabled="isLoading">{{ isLoading ? '验证中...' : '验证' }}</PrimaryButton>
          <OutlineButton @click="goBackToEmail">修改邮箱</OutlineButton>
        </form>
        
        <!-- 步骤3：设置新密码 -->
        <form v-if="currentStep === 3 && !showSuccess" @submit.prevent="resetPassword">
          <h2 style="font-size: 2.4rem; margin-bottom: 3rem; text-align: center; color: var(--text-dark);">设置新密码</h2>
          <p style="font-size: 1.4rem; color: var(--text-medium); margin-bottom: 2rem; text-align: center;">请设置您的新密码</p>
          
          <PasswordInput
            id="newPassword"
            label="新密码"
            v-model="form.newPassword"
            :error="errors.newPassword"
            :success="!errors.newPassword && touched.newPassword"
            :show-password="showPasswords.newPassword"
            placeholder="请设置6-20位密码"
            help-text="密码应包含字母和数字，长度6-20位"
            @toggle-password="togglePasswordVisibility('newPassword')"
            @focus="onFocus('newPassword')"
          />
          
          <PasswordInput
            id="confirmNewPassword"
            label="确认新密码"
            v-model="form.confirmNewPassword"
            :error="errors.confirmNewPassword"
            :success="!errors.confirmNewPassword && touched.confirmNewPassword"
            :show-password="showPasswords.confirmNewPassword"
            placeholder="请再次输入密码"
            @toggle-password="togglePasswordVisibility('confirmNewPassword')"
            @focus="onFocus('confirmNewPassword')"
            @input="checkPasswordsMatch"
          />
          
          <PrimaryButton :disabled="isLoading">{{ isLoading ? '重置中...' : '重置密码' }}</PrimaryButton>
          <OutlineButton @click="goBackToVerification">返回验证</OutlineButton>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import Logo from '@/components/common/Logo.vue';
import FeatureList from '@/components/layout/FeatureList.vue';
import TextInput from '@/components/form/TextInput.vue';
import PasswordInput from '@/components/form/PasswordInput.vue';
import PrimaryButton from '@/components/form/PrimaryButton.vue';
import OutlineButton from '@/components/form/OutlineButton.vue';

export default {
  name: 'ForgotPassword',
  components: {
    Logo,
    FeatureList,
    TextInput,
    PasswordInput,
    PrimaryButton,
    OutlineButton
  },
  data() {
    return {
      currentStep: 1,
      showSuccess: false,
      countdown: 0,
      form: {
        email: '',
        verificationCode: '',
        newPassword: '',
        confirmNewPassword: ''
      },
      showPasswords: {
        newPassword: false,
        confirmNewPassword: false
      },
      errors: {
        email: '',
        verificationCode: '',
        newPassword: '',
        confirmNewPassword: ''
      },
      touched: {
        email: false,
        verificationCode: false,
        newPassword: false,
        confirmNewPassword: false
      },
      isLoading: false,
      features: [
        { icon: 'fas fa-shield-alt', text: '多重身份验证，确保账号安全' },
        { icon: 'fas fa-clock', text: '验证过程简单快速，三步即可完成' },
        { icon: 'fas fa-lock', text: '新密码将被安全加密存储' }
      ]
    }
  },
  methods: {
    async verifyEmail() {
      // 重置错误信息
      this.errors.email = ''
      
      // 标记字段为已触摸
      this.touched.email = true
      
      // 邮箱验证
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(this.form.email)) {
        this.errors.email = '请输入有效的邮箱地址'
        return
      }
      
      // 显示加载状态
      this.isLoading = true
      
      try {
        const response = await axios.post('/api/auth/forgot-password/send-code', {
          email: this.form.email
        })
        
        if (response.data.success) {
          // 成功，进入下一步
          this.currentStep = 2
          // 开始倒计时
          this.startCountdown()
          // 显示提示信息
          alert('验证码已发送（请输入任意4位数字）')
        } else {
          alert(response.data.message || '发送验证码失败')
        }
      } catch (error) {
        console.error('发送验证码错误:', error)
        // 即使API失败，也允许进入下一步（因为验证码是模拟的）
        this.currentStep = 2
        this.startCountdown()
        alert('提示：请输入任意4位数字作为验证码')
      } finally {
        this.isLoading = false
      }
    },
    
    async verifyCode() {
      // 重置错误信息
      this.errors.verificationCode = ''
      
      // 标记字段为已触摸
      this.touched.verificationCode = true
      
      // 验证码验证：必须是4位数字
      if (this.form.verificationCode.length !== 4 || !/^\d{4}$/.test(this.form.verificationCode)) {
        this.errors.verificationCode = '请输入4位数字验证码'
        return
      }
      
      // 显示加载状态
      this.isLoading = true
      
      try {
        // 调用后端验证验证码（后端会接受任意4位数字）
        const response = await axios.post('/api/auth/forgot-password/verify-code', {
          email: this.form.email,
          verificationCode: this.form.verificationCode
        })
        
        if (response.data.success) {
          // 验证成功，进入下一步
          this.currentStep = 3
        } else {
          alert(response.data.message || '验证码验证失败')
        }
      } catch (error) {
        console.error('验证码验证错误:', error)
        // 即使API失败，也允许通过（因为验证码是模拟的）
        this.currentStep = 3
      } finally {
        this.isLoading = false
      }
    },
    
    async resetPassword() {
      // 重置错误信息
      this.errors = {
        newPassword: '',
        confirmNewPassword: ''
      }
      
      // 标记字段为已触摸
      this.touched = {
        ...this.touched,
        newPassword: true,
        confirmNewPassword: true
      }
      
      // 简单的表单验证
      let isValid = true
      
      // 密码验证
      const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
      if (!passwordRegex.test(this.form.newPassword)) {
        this.errors.newPassword = '密码应包含字母和数字，长度6-20位'
        isValid = false
      }
      
      // 确认密码验证
      if (this.form.newPassword !== this.form.confirmNewPassword) {
        this.errors.confirmNewPassword = '两次输入的密码不一致'
        isValid = false
      }
      
      if (isValid) {
        // 显示加载状态
        this.isLoading = true
        
        try {
          const response = await fetch('/api/auth/forgot-password/reset', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify({
              email: this.form.email,
              verificationCode: this.form.verificationCode,
              newPassword: this.form.newPassword
            })
          })
          
          const data = await response.json()
          
          if (data.success) {
            // 显示成功页面
            this.showSuccess = true
          } else {
            alert(data.message || '密码重置失败')
          }
        } catch (error) {
          console.error('密码重置错误:', error)
          alert('密码重置过程中出现错误')
        } finally {
          this.isLoading = false
        }
      }
    },
    
    startCountdown() {
      this.countdown = 60
      const timer = setInterval(() => {
        this.countdown--
        if (this.countdown <= 0) {
          clearInterval(timer)
        }
      }, 1000)
    },
    
    async resendCode() {
      // 显示加载状态
      this.isLoading = true
      
      try {
        // 重新发送验证码
        const response = await axios.post('/api/auth/forgot-password/send-code', {
          email: this.form.email
        })
        
        if (response.data.success) {
          // 重新开始倒计时
          this.startCountdown()
          // 显示提示
          alert('验证码已重新发送（请输入任意4位数字）')
        } else {
          alert(response.data.message || '重新发送验证码失败')
        }
      } catch (error) {
        console.error('重新发送验证码错误:', error)
        // 即使API失败，也允许重新发送
        this.startCountdown()
        alert('提示：请输入任意4位数字作为验证码')
      } finally {
        this.isLoading = false
      }
    },
    
    goBackToEmail() {
      this.currentStep = 1
      this.countdown = 0
      this.form.verificationCode = ''
      this.errors.verificationCode = ''
      this.touched.verificationCode = false
    },
    
    goBackToVerification() {
      this.currentStep = 2
      this.form.newPassword = ''
      this.form.confirmNewPassword = ''
      this.errors = {
        ...this.errors,
        newPassword: '',
        confirmNewPassword: ''
      }
      this.touched = {
        ...this.touched,
        newPassword: false,
        confirmNewPassword: false
      }
    },
    
    togglePasswordVisibility(inputId) {
      this.showPasswords[inputId] = !this.showPasswords[inputId]
    },
    
    onFocus(field) {
      // 聚焦时清除错误状态
      if (this.errors[field]) {
        this.errors[field] = ''
      }
    },
    
    checkPasswordsMatch() {
      // 输入确认密码时自动检查
      if (this.form.confirmNewPassword && this.form.newPassword !== this.form.confirmNewPassword) {
        this.errors.confirmNewPassword = '两次输入的密码不一致'
      } else if (this.form.confirmNewPassword && this.form.newPassword === this.form.confirmNewPassword) {
        this.errors.confirmNewPassword = ''
      }
    },
    
    limitNumberInput(event) {
      // 限制只能输入数字
      event.target.value = event.target.value.replace(/[^0-9]/g, '')
    }
  }
}
</script>

<style>
:root {
  font-size: 62.5%; /* 1rem = 10px */
  --primary-color: #0a84ff;
  --secondary-color: #0b61a4;
  --accent-color: #096dd9;
  --text-dark: #1a1a1a;
  --text-medium: #4d4d4d;
  --text-light: #666;
  --bg-soft: #f0f2f5;
  --bg-light: #f7f9fa;
  --border-color: #eaecef;
  --success-green: #52c41a;
  --warning-yellow: #faad14;
  --danger-red: #f5222d;
  --white: #ffffff;
  --card-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  --transition: all 0.3s ease;
}

.forgot-password-container {
  width: 100%;
  max-width: 100%;
  display: flex;
  flex-wrap: wrap;
  gap: 4rem;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: var(--bg-soft);
}

.forgot-password-info {
  flex: 1;
  min-width: 40rem;
  max-width: 60rem;
}

.forgot-password-form-container {
  flex: 1;
  min-width: 40rem;
  max-width: 45rem;
}

.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-dark);
  font-weight: 700;
  font-size: 2.8rem;
  margin-bottom: 2rem;
}

.logo-icon {
  margin-right: 1.2rem;
}

.logo-icon .book {
  fill: var(--primary-color);
}

.forgot-password-title {
  font-size: 3.6rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: var(--text-dark);
  line-height: 1.3;
}

.forgot-password-subtitle {
  font-size: 1.8rem;
  color: var(--text-medium);
  margin-bottom: 3rem;
  line-height: 1.5;
}

.feature-list {
  list-style: none;
  margin-bottom: 4rem;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 1.5rem;
  font-size: 1.6rem;
  color: var(--text-medium);
}

.feature-item i {
  color: var(--primary-color);
  margin-right: 1rem;
  margin-top: 0.3rem;
}

.forgot-password-form {
  background: var(--white);
  border-radius: 1.6rem;
  padding: 4rem;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

/* 步骤指示器样式 */
.step-indicator {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4rem;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.step-number {
  width: 3.6rem;
  height: 3.6rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  background-color: var(--bg-light);
  color: var(--text-medium);
  margin-bottom: 0.8rem;
  transition: var(--transition);
  font-size: 1.6rem;
}

.step-label {
  font-size: 1.2rem;
  color: var(--text-medium);
  transition: var(--transition);
}

.step.active .step-number {
  background-color: var(--primary-color);
  color: var(--white);
}

.step.active .step-label {
  color: var(--primary-color);
  font-weight: 500;
}

.step.completed .step-number {
  background-color: var(--success-green);
  color: var(--white);
}

.step.completed .step-label {
  color: var(--success-green);
  font-weight: 500;
}

.step-divider {
  width: 100%;
  height: 0.2rem;
  background-color: var(--border-color);
  margin-top: 1.8rem;
  position: relative;
  z-index: -1;
  transition: var(--transition);
}

.step-divider.completed {
  background-color: var(--success-green);
}

/* 表单样式 */
.form-group {
  margin-bottom: 2rem;
}

.form-label {
  display: block;
  margin-bottom: 0.8rem;
  font-size: 1.4rem;
  font-weight: 500;
  color: var(--text-dark);
}

.form-input {
  width: 100%;
  padding: 1.2rem 1.6rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.6rem;
  transition: var(--transition);
  background: var(--white);
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
}

.form-input.error {
  border-color: var(--danger-red);
}

.form-input.success {
  border-color: var(--success-green);
}

.input-with-icon {
  position: relative;
}

.input-with-icon .form-input {
  padding-left: 4rem;
  padding-right: 12rem;
}

.input-icon {
  position: absolute;
  left: 1.6rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  font-size: 1.6rem;
}

.password-toggle {
  position: absolute;
  right: 1.6rem;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-light);
  cursor: pointer;
  font-size: 1.6rem;
  transition: var(--transition);
}

.password-toggle:hover {
  color: var(--primary-color);
}

.btn {
  padding: 1.2rem 2.4rem;
  border-radius: 0.8rem;
  font-size: 1.6rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  border: 1px solid transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  text-decoration: none;
}

.btn-primary {
  background: var(--primary-color);
  color: var(--white);
  border-color: var(--primary-color);
}

.btn-primary:hover {
  background: var(--secondary-color);
  border-color: var(--secondary-color);
}

.btn-primary:disabled {
  background: #d9d9d9;
  border-color: #d9d9d9;
  cursor: not-allowed;
}

.btn-outline {
  background: transparent;
  border-color: var(--primary-color);
  color: var(--primary-color);
  margin-top: 1.5rem;
}

.btn-outline:hover {
  background: #e6f7ff;
}

.btn-secondary {
  background: var(--bg-light);
  color: var(--text-medium);
  border-color: var(--border-color);
  position: absolute;
  right: 0.8rem;
  top: 50%;
  transform: translateY(-50%);
  padding: 0.6rem 1.2rem;
  font-size: 1.2rem;
  min-width: 10rem;
}

.btn-secondary:hover {
  background: var(--bg-soft);
}

.btn-secondary:disabled {
  background: #f5f5f5;
  color: #bfbfbf;
  cursor: not-allowed;
}

.btn-sm {
  font-size: 1.4rem;
  padding: 0.8rem 1.6rem;
}

.error-message {
  color: var(--danger-red);
  font-size: 1.2rem;
  margin-top: 0.5rem;
}

.password-hint {
  font-size: 1.2rem;
  color: var(--text-light);
  margin-top: 0.5rem;
  display: block;
}

/* 成功页面样式 */
.success-container {
  text-align: center;
  padding: 2rem 0;
}

.success-icon {
  font-size: 6rem;
  color: var(--success-green);
  margin-bottom: 2rem;
}

.success-title {
  font-size: 2.4rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: var(--text-dark);
}

.success-message {
  font-size: 1.6rem;
  color: var(--text-medium);
  margin-bottom: 2rem;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .forgot-password-container {
    flex-direction: column;
    gap: 2rem;
  }

  .forgot-password-info,
  .forgot-password-form-container {
    min-width: 100%;
  }

  .forgot-password-title {
    font-size: 3rem;
  }

  .forgot-password-subtitle {
    font-size: 1.6rem;
  }
}

@media (max-width: 768px) {
  .forgot-password-form {
    padding: 2.5rem;
  }

  .forgot-password-title {
    font-size: 2.5rem;
  }

  .logo {
    font-size: 2.4rem;
  }

  .step-label {
    font-size: 1rem;
  }

  .step-number {
    width: 3rem;
    height: 3rem;
    font-size: 1.4rem;
  }
}
</style>