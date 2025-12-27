<template>
  <div class="register-container">
    <!-- 左侧注册信息 -->
    <div class="register-info">
      <Logo />
      
      <h1 class="register-title">注册账号，开启考研备考之旅</h1>
      <p class="register-subtitle">加入研途，获取专业的计算机考研学习资源、真题练习和学习社区支持</p>
      
      <FeatureList :features="features" />
    </div>
    
    <!-- 右侧注册表单 -->
    <div class="register-form-container">
      <div class="register-form">
        <h2 style="font-size: 2.4rem; margin-bottom: 3rem; text-align: center; color: var(--text-dark);">创建账号</h2>
        
        <form @submit.prevent="handleRegister">
          <TextInput
            id="email"
            label="邮箱"
            type="email"
            v-model="form.email"
            :error="errors.email"
            :touched="touched.email"
            placeholder="请输入您的邮箱"
            @focus="onFocus('email')"
          />
          
          <PasswordInput
            id="password"
            label="密码"
            v-model="form.password"
            :error="errors.password"
            :success="!errors.password && touched.password"
            :show-password="showPasswords.password"
            placeholder="请设置6-20位密码"
            help-text="密码应包含字母和数字，长度6-20位"
            @toggle-password="togglePasswordVisibility('password')"
            @focus="onFocus('password')"
          />
          
          <PasswordInput
            id="confirmPassword"
            label="确认密码"
            v-model="form.confirmPassword"
            :error="errors.confirmPassword"
            :success="!errors.confirmPassword && touched.confirmPassword"
            :show-password="showPasswords.confirmPassword"
            placeholder="请再次输入密码"
            @toggle-password="togglePasswordVisibility('confirmPassword')"
            @focus="onFocus('confirmPassword')"
            @input="checkPasswordsMatch"
          />
          
          <!-- 用户角色选择 -->
          <div class="form-group">
            <label for="role" class="form-label">用户角色</label>
            <div class="input-with-icon">
              <i class="fas fa-user-tag input-icon"></i>
              <select id="role" class="form-input" v-model="form.role" required>
                <option value="">请选择角色</option>
                <option v-for="role in availableRoles" :key="role.id" :value="role.code">
                  {{ role.name }}
                </option>
              </select>
            </div>
            <div class="error-message" v-if="errors.role">{{ errors.role }}</div>
          </div>
          
          <div class="form-options">
            <label class="agree-terms">
              <input type="checkbox" id="agreeTerms" v-model="form.agreeTerms" required>
              我已阅读并同意 <router-link to="/support/terms" class="terms-link">服务条款</router-link> 和 <router-link to="/support/privacy" class="terms-link">隐私政策</router-link>
            </label>
          </div>
          
          <PrimaryButton :disabled="isLoading">{{ isLoading ? '注册中...' : '立即注册' }}</PrimaryButton>
          <OutlineButton tag="router-link" to="/login">已有账号，去登录</OutlineButton>
          
          <Divider>或</Divider>
          
          <SocialLogin 
            wechat-title="微信注册" 
            qq-title="QQ注册" 
            weibo-title="微博注册" 
            @social-login="handleSocialRegister" 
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
  name: 'Register',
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
        confirmPassword: '',
        role: '', // 角色代码
        agreeTerms: false
      },
      availableRoles: [], // 可用的角色列表
      showPasswords: {
        password: false,
        confirmPassword: false
      },
      errors: {
        email: '',
        password: '',
        confirmPassword: '',
        role: ''
      },
      touched: {
        email: false,
        password: false,
        confirmPassword: false,
        role: false
      },
      isLoading: false
    }
  },
  mounted() {
    this.loadAvailableRoles()
  },
  methods: {
    async loadAvailableRoles() {
      try {
        const response = await fetch('/api/admin/roles/registerable')
        if (response.ok) {
          const data = await response.json()
          if (data.success) {
            this.availableRoles = data.data
            // 如果没有选择角色，默认选择第一个
            if (this.availableRoles.length > 0 && !this.form.role) {
              this.form.role = this.availableRoles[0].code
            }
          }
        }
      } catch (error) {
        console.error('加载角色列表失败:', error)
        // 如果加载失败，使用默认角色
        this.availableRoles = [
          { id: 1, name: '学生', code: 'STUDENT' },
          { id: 2, name: '教师', code: 'TEACHER' },
          { id: 3, name: '管理员', code: 'ADMIN' }
        ]
        if (!this.form.role) {
          this.form.role = 'STUDENT'
        }
      }
    },
    async handleRegister() {
      // 重置错误信息
      this.errors = {
        email: '',
        password: '',
        confirmPassword: '',
        role: ''
      }
      
      // 标记所有字段为已触摸
      this.touched = {
        email: true,
        password: true,
        confirmPassword: true,
        role: true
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
      const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
      if (!passwordRegex.test(this.form.password)) {
        this.errors.password = '密码应包含字母和数字，长度6-20位'
        isValid = false
      }
      
      // 确认密码验证
      if (this.form.password !== this.form.confirmPassword) {
        this.errors.confirmPassword = '两次输入的密码不一致'
        isValid = false
      }
      
      // 服务条款验证
      if (!this.form.agreeTerms) {
        alert('请阅读并同意服务条款和隐私政策')
        isValid = false
      }
      
      if (isValid) {
        this.isLoading = true
        try {
          const response = await fetch('/api/auth/register', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json'
            },
            body: JSON.stringify({
              email: this.form.email,
              password: this.form.password,
              name: this.form.email.split('@')[0], // 使用邮箱前缀作为用户名
              role: this.form.role // 使用用户选择的角色
            })
          })
          
          // 检查响应状态
          if (!response.ok) {
            const errorText = await response.text()
            console.error('HTTP错误:', response.status, errorText)
            throw new Error(`服务器错误: ${response.status} - ${errorText}`)
          }
          
          const data = await response.json()
          
          if (data.success) {
            // 注册成功，跳转到登录页
            alert('注册成功！即将跳转到登录页。')
            window.location.href = '/login'
          } else {
            alert(data.message || '注册失败')
          }
        } catch (error) {
          console.error('注册错误:', error)
          let errorMessage = '注册过程中出现错误'
          if (error.message) {
            errorMessage = error.message
          } else if (error instanceof TypeError && error.message.includes('fetch')) {
            errorMessage = '无法连接到服务器，请确保后端服务已启动（端口8080）'
          }
          alert(errorMessage)
        } finally {
          this.isLoading = false
        }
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
      if (this.form.confirmPassword && this.form.password !== this.form.confirmPassword) {
        this.errors.confirmPassword = '两次输入的密码不一致'
      } else if (this.form.confirmPassword && this.form.password === this.form.confirmPassword) {
        this.errors.confirmPassword = ''
      }
    },
    
    handleSocialRegister(provider) {
      console.log(`使用${provider}注册`)
      // 实际项目中应该跳转到对应的第三方注册页面
      alert(`即将跳转到${provider}注册页面`)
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

.register-container {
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

.register-info {
  flex: 1;
  min-width: 40rem;
  max-width: 60rem;
}

.register-form-container {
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

.register-title {
  font-size: 3.6rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: var(--text-dark);
  line-height: 1.3;
}

.register-subtitle {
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

.register-form {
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
  appearance: none; /* 移除默认的下拉箭头 */
  background-image: url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6 9 12 15 18 9'%3e%3c/polyline%3e%3c/svg%3e");
  background-repeat: no-repeat;
  background-position: right 1.6rem center;
  background-size: 1.6rem;
  padding-right: 4rem; /* 为下拉箭头留出空间 */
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

.agree-terms {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: var(--text-medium);
}

.agree-terms input {
  margin-right: 0.8rem;
}

.terms-link {
  color: var(--primary-color);
  text-decoration: none;
}

.terms-link:hover {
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

.social-register {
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

.password-hint {
  font-size: 1.2rem;
  color: var(--text-light);
  margin-top: 0.5rem;
  display: block;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .register-container {
    flex-direction: column;
    gap: 2rem;
  }

  .register-info,
  .register-form-container {
    min-width: 100%;
  }

  .register-title {
    font-size: 3rem;
  }

  .register-subtitle {
    font-size: 1.6rem;
  }
}

@media (max-width: 768px) {
  .register-form {
    padding: 2.5rem;
  }

  .register-title {
    font-size: 2.5rem;
  }

  .logo {
    font-size: 2.4rem;
  }
}
</style>