<template>
  <div class="login-container">
    <!-- 左侧登录信息 -->
    <div class="login-info">
      <Logo />
      
      <h1 class="login-title">计算机专业考研一站式学习平台</h1>
      <p class="login-subtitle">精选408考研核心内容，海量真题与详解，专业学习社区，助你高效备考</p>
      
      <FeatureList :features="features" />
    </div>
    
    <!-- 右侧登录表单 -->
    <div class="login-form-container">
      <div class="login-form">
        <h2 style="font-size: 2.4rem; margin-bottom: 3rem; text-align: center; color: var(--text-dark);">账号登录</h2>
        
        <form @submit.prevent="handleLogin">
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
          
          <PasswordInput
            id="password"
            label="密码"
            v-model="form.password"
            :error="errors.password"
            :success="!errors.password && touched.password"
            :show-password="showPassword"
            placeholder="请输入您的密码"
            @toggle-password="togglePasswordVisibility"
            @focus="onFocus('password')"
          />
          
          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" id="rememberMe" v-model="form.rememberMe">
              记住我
            </label>
            <router-link to="/forgot-password" class="forgot-password">忘记密码？</router-link>
          </div>
          
          <PrimaryButton :disabled="isLoading">{{ isLoading ? '登录中...' : '登录' }}</PrimaryButton>
          <OutlineButton @click="goToRegister">注册账号</OutlineButton>
          
          <Divider>或</Divider>
          
          <SocialLogin 
            wechat-title="微信登录" 
            qq-title="QQ登录" 
            weibo-title="微博登录" 
            @social-login="handleSocialLogin" 
          />
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import Logo from '@/components/common/Logo.vue'
import FeatureList from '@/components/layout/FeatureList.vue'
import TextInput from '@/components/form/TextInput.vue'
import PasswordInput from '@/components/form/PasswordInput.vue'
import PrimaryButton from '@/components/form/PrimaryButton.vue'
import OutlineButton from '@/components/form/OutlineButton.vue'
import Divider from '@/components/layout/Divider.vue'
import SocialLogin from '@/components/layout/SocialLogin.vue'

export default {
  name: 'Login',
  components: {
    Logo,
    FeatureList,
    TextInput,
    PasswordInput,
    PrimaryButton,
    OutlineButton,
    Divider,
    SocialLogin
  },
  data() {
    return {
      features: [
        '系统性学习资料，覆盖数据结构、操作系统、组成原理、计算机网络四大核心科目',
        '20年经典考研真题，专业解析与完整答案，智能组卷与模拟考试',
        '视频精讲、图文详解、知识图谱，突破学习瓶颈',
        '学习互助社区，与考友共同讨论学习难题，分享备考经验'
      ],
      form: {
        email: '',
        password: '',
        rememberMe: false
      },
      showPassword: false,
      errors: {
        email: '',
        password: ''
      },
      touched: {
        email: false,
        password: false
      },
      isLoading: false
    }
  },
  methods: {
    async handleLogin() {
      // 重置错误信息
      this.errors = {
        email: '',
        password: ''
      }
      
      // 标记所有字段为已触摸
      this.touched = {
        email: true,
        password: true
      }
      
      // 简单的表单验证
      let isValid = true
      
      // 邮箱验证
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(this.form.email)) {
        this.errors.email = '请输入有效的邮箱地址'
        isValid = false
      }
      
      // 密码验证
      if (!this.form.password || this.form.password.length < 6) {
        this.errors.password = '密码不能为空且长度至少为6位'
        isValid = false
      }
      
      if (isValid) {
        try {
          // 首先尝试调用模拟登录API
          const response = await fetch('http://localhost:8080/api/mock/login', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify({
              email: this.form.email,
              password: this.form.password
            })
          });

          const data = await response.json();

          if (data.success) {
            // 登录成功，保存用户信息到localStorage
            localStorage.setItem('user', JSON.stringify(data.user));
            
            // 根据角色跳转到相应页面
            this.$router.push(data.redirectPage);
          } else {
            alert(data.message || '登录失败');
          }
        } catch (error) {
          console.error('登录错误:', error);
          alert('登录过程中出现错误');
        }
      }
    },
    
    togglePasswordVisibility() {
      this.showPassword = !this.showPassword
    },
    
    onFocus(field) {
      // 聚焦时清除错误状态
      if (this.errors[field]) {
        this.errors[field] = ''
      }
    },
    
    goToRegister() {
      this.$router.push('/register')
    },
    
    handleSocialLogin(provider) {
      console.log(`使用${provider}登录`)
      // 实际项目中应该跳转到对应的第三方登录页面
      alert(`即将跳转到${provider}登录页面`)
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

.login-container {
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

.login-info {
  flex: 1;
  min-width: 40rem;
  max-width: 60rem;
}

.login-form-container {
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

.login-title {
  font-size: 3.6rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: var(--text-dark);
  line-height: 1.3;
}

.login-subtitle {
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
  color: var(--success-green);
  margin-right: 1rem;
  margin-top: 0.3rem;
}

.login-form {
  background: var(--white);
  border-radius: 1.6rem;
  padding: 4rem;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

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

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3rem;
  font-size: 1.4rem;
}

.remember-me {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: var(--text-medium);
}

.remember-me input {
  margin-right: 0.8rem;
}

.forgot-password {
  text-decoration: none;
  color: var(--primary-color);
  transition: var(--transition);
}

.forgot-password:hover {
  color: var(--secondary-color);
  text-decoration: underline;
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

.divider {
  display: flex;
  align-items: center;
  margin: 2.5rem 0;
  color: var(--text-light);
  font-size: 1.4rem;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.divider::before {
  margin-right: 1rem;
}

.divider::after {
  margin-left: 1rem;
}

.social-login {
  display: flex;
  gap: 1.5rem;
  margin-top: 2rem;
}

.social-btn {
  flex: 1;
  padding: 1rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  background: var(--white);
  cursor: pointer;
  transition: var(--transition);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
}

.social-btn:hover {
  background: var(--bg-light);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
}

.wechat-btn {
  color: #07C160;
}

.qq-btn {
  color: #12B7F5;
}

.weibo-btn {
  color: #E6162D;
}

.error-message {
  color: var(--danger-red);
  font-size: 1.2rem;
  margin-top: 0.5rem;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .login-container {
    flex-direction: column;
    gap: 2rem;
  }

  .login-info,
  .login-form-container {
    min-width: 100%;
  }

  .login-title {
    font-size: 3rem;
  }

  .login-subtitle {
    font-size: 1.6rem;
  }
}

@media (max-width: 768px) {
  .login-form {
    padding: 2.5rem;
  }

  .login-title {
    font-size: 2.5rem;
  }

  .logo {
    font-size: 2.4rem;
  }
}
</style>