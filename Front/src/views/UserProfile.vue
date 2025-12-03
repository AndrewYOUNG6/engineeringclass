<template>
  <div class="user-profile">
    <div class="profile-container">
      <div class="profile-header">
        <h2><i class="fas fa-user-circle"></i> 个人中心</h2>
        <p>管理您的个人信息和账户设置</p>
      </div>

      <div class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <div class="avatar-container">
            <img 
              :src="getAvatarUrl()" 
              :alt="userInfo?.name || userInfo?.email || '用户头像'"
              class="avatar-image"
              @error="handleAvatarError"
              @load="handleAvatarLoad"
            />
            <div class="avatar-overlay" @click="triggerAvatarUpload">
              <i class="fas fa-camera"></i>
              <span>更换头像</span>
            </div>
          </div>
          <input 
            ref="avatarInput" 
            type="file" 
            accept="image/*" 
            style="display: none"
            @change="handleAvatarSelect"
          />
          <div class="avatar-actions">
            <button @click="triggerAvatarUpload" class="btn-upload" :disabled="uploading">
              <i class="fas fa-spinner fa-spin" v-if="uploading"></i>
              <i class="fas fa-upload" v-else></i>
              {{ uploading ? '上传中...' : '上传头像' }}
            </button>
            <button @click="removeAvatar" class="btn-remove" v-if="userInfo?.avatar">
              <i class="fas fa-trash"></i> 删除头像
            </button>
          </div>
          <p class="avatar-hint">支持 JPG、PNG、GIF 格式，大小不超过 2MB</p>
        </div>

        <!-- 用户信息编辑表单 -->
        <div class="form-section">
          <h3>个人信息</h3>
          <form @submit.prevent="saveProfile">
            <!-- 用户ID（只读） -->
            <div class="form-group">
              <label>用户ID</label>
              <input 
                type="text" 
                :value="userInfo?.id" 
                disabled
                class="form-input-disabled"
              />
            </div>

            <!-- 昵称 -->
            <div class="form-group">
              <label>昵称 <span class="required">*</span></label>
              <input 
                v-model="formData.name" 
                type="text" 
                required
                placeholder="请输入昵称"
                maxlength="50"
                class="form-input"
              />
              <span class="help-text">注册时默认使用邮箱前缀作为昵称</span>
            </div>

            <!-- 邮箱 -->
            <div class="form-group">
              <label>邮箱 <span class="required">*</span></label>
              <input 
                v-model="formData.email" 
                type="email" 
                required
                placeholder="请输入邮箱"
                class="form-input"
              />
              <span class="help-text">用于登录和接收通知</span>
            </div>

            <!-- 手机号 -->
            <div class="form-group">
              <label>手机号</label>
              <input 
                v-model="formData.phoneNumber" 
                type="tel"
                placeholder="请输入手机号（可选）"
                maxlength="20"
                class="form-input"
              />
              <span class="help-text">绑定手机号可用于找回密码</span>
            </div>

            <!-- 密码 -->
            <div class="form-group">
              <label>密码</label>
              <div class="password-field-wrapper">
                <input 
                  type="text" 
                  value="••••••••" 
                  disabled
                  class="form-input-disabled password-display"
                />
                <button 
                  type="button" 
                  @click="showPasswordDialog = true" 
                  class="btn-change-password"
                >
                  <i class="fas fa-key"></i> 修改密码
                </button>
              </div>
            </div>

            <!-- 角色和状态（只读） -->
            <div class="form-row">
              <div class="form-group form-group-half">
                <label>角色</label>
                <input 
                  type="text" 
                  :value="formatRole(userInfo?.role)" 
                  disabled
                  class="form-input-disabled"
                />
              </div>
              <div class="form-group form-group-half">
                <label>状态</label>
                <input 
                  type="text" 
                  :value="formatStatus(userInfo?.status)" 
                  disabled
                  class="form-input-disabled"
                />
              </div>
            </div>

            <!-- 注册时间和更新时间（只读） -->
            <div class="form-row">
              <div class="form-group form-group-half">
                <label>注册时间</label>
                <input 
                  type="text" 
                  :value="formatDate(userInfo?.createdAt)" 
                  disabled
                  class="form-input-disabled"
                />
              </div>
              <div class="form-group form-group-half">
                <label>最后更新</label>
                <input 
                  type="text" 
                  :value="formatDate(userInfo?.updatedAt)" 
                  disabled
                  class="form-input-disabled"
                />
              </div>
            </div>

            <!-- 表单操作按钮 -->
            <div class="form-actions">
              <button type="button" @click="cancelEdit" class="btn-cancel">取消</button>
              <button type="submit" class="btn-save" :disabled="saving">
                <i class="fas fa-spinner fa-spin" v-if="saving"></i>
                {{ saving ? '保存中...' : '保存修改' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 修改密码对话框 -->
    <div v-if="showPasswordDialog" class="modal-overlay" @click.self="closePasswordDialog">
      <div class="modal-content">
        <div class="modal-header">
          <h3>修改密码</h3>
          <button @click="closePasswordDialog" class="modal-close">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="changePassword">
            <div class="form-group">
              <label>旧密码 <span class="required">*</span></label>
              <div class="password-input-wrapper">
                <input 
                  v-model="passwordForm.oldPassword" 
                  :type="showPasswords.oldPassword ? 'text' : 'password'"
                  required
                  placeholder="请输入旧密码"
                  @focus="clearPasswordErrors"
                  class="form-input"
                />
                <i 
                  :class="showPasswords.oldPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"
                  class="password-toggle"
                  @click="togglePasswordVisibility('oldPassword')"
                ></i>
              </div>
              <span class="error-message" v-if="passwordErrors.oldPassword">{{ passwordErrors.oldPassword }}</span>
            </div>

            <div class="form-group">
              <label>新密码 <span class="required">*</span></label>
              <div class="password-input-wrapper">
                <input 
                  v-model="passwordForm.newPassword" 
                  :type="showPasswords.newPassword ? 'text' : 'password'"
                  required
                  placeholder="请输入新密码（6-20位，包含字母和数字）"
                  @focus="clearPasswordErrors"
                  @input="validatePassword"
                  class="form-input"
                />
                <i 
                  :class="showPasswords.newPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"
                  class="password-toggle"
                  @click="togglePasswordVisibility('newPassword')"
                ></i>
              </div>
              <span class="error-message" v-if="passwordErrors.newPassword">{{ passwordErrors.newPassword }}</span>
              <span class="help-text">密码应包含字母和数字，长度6-20位</span>
            </div>

            <div class="form-group">
              <label>确认新密码 <span class="required">*</span></label>
              <div class="password-input-wrapper">
                <input 
                  v-model="passwordForm.confirmPassword" 
                  :type="showPasswords.confirmPassword ? 'text' : 'password'"
                  required
                  placeholder="请再次输入新密码"
                  @focus="clearPasswordErrors"
                  @input="validatePasswordMatch"
                  class="form-input"
                />
                <i 
                  :class="showPasswords.confirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"
                  class="password-toggle"
                  @click="togglePasswordVisibility('confirmPassword')"
                ></i>
              </div>
              <span class="error-message" v-if="passwordErrors.confirmPassword">{{ passwordErrors.confirmPassword }}</span>
            </div>

            <div class="modal-actions">
              <button type="button" @click="closePasswordDialog" class="btn-cancel">取消</button>
              <button type="submit" class="btn-save" :disabled="changingPassword">
                <i class="fas fa-spinner fa-spin" v-if="changingPassword"></i>
                {{ changingPassword ? '修改中...' : '确认修改' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import apiClient from '@/api/request'

export default {
  name: 'UserProfile',
  setup() {
    const router = useRouter()
    const avatarInput = ref(null)
    const avatarPreview = ref(null)
    const saving = ref(false)
    const uploading = ref(false)
    const changingPassword = ref(false)
    const showPasswordDialog = ref(false)
    
    const userInfo = ref(null)
    const formData = ref({
      name: '',
      email: '',
      phoneNumber: ''
    })
    
    const passwordForm = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const passwordErrors = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const showPasswords = ref({
      oldPassword: false,
      newPassword: false,
      confirmPassword: false
    })
    
    const avatarError = ref(false)

    // 获取头像URL
    const getAvatarUrl = () => {
      // 如果有预览图片，优先显示预览
      if (avatarPreview.value) {
        return avatarPreview.value
      }
      
      // 如果有用户头像URL
      if (userInfo.value?.avatar) {
        const avatarUrl = userInfo.value.avatar
        // 如果是相对路径（以 /api/files/ 开头），直接返回
        if (avatarUrl.startsWith('/api/files/')) {
          return avatarUrl
        }
        // 如果是完整的URL（http/https开头），直接返回
        if (avatarUrl.startsWith('http://') || avatarUrl.startsWith('https://')) {
          return avatarUrl
        }
        // 其他情况，假设是相对路径
        return avatarUrl.startsWith('/') ? avatarUrl : '/' + avatarUrl
      }
      
      // 默认头像
      return '/default-avatar.svg'
    }
    
    // 处理头像加载错误
    const handleAvatarError = (event) => {
      console.error('头像加载失败:', event.target.src)
      avatarError.value = true
      // 设置为默认头像
      event.target.src = '/default-avatar.svg'
    }
    
    // 处理头像加载成功
    const handleAvatarLoad = () => {
      avatarError.value = false
    }

    // 加载用户信息
    const loadUserProfile = async () => {
      try {
        const response = await apiClient.get('/api/auth/profile')
        if (response.data.success) {
          userInfo.value = response.data.data
          // 填充表单数据
          formData.value = {
            name: userInfo.value.name || userInfo.value.email?.split('@')[0] || '',
            email: userInfo.value.email || '',
            phoneNumber: userInfo.value.phoneNumber || ''
          }
        } else {
          alert('获取用户信息失败: ' + response.data.message)
          // 如果未登录，跳转到登录页
          if (response.data.message.includes('登录')) {
            router.push('/login')
          }
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        if (error.response?.status === 404) {
          alert('后端服务未找到个人中心接口，请重启后端服务以加载新接口。\n\n重启步骤：\n1. 停止当前运行的后端服务\n2. 在 Backend/computerscience 目录下运行：\n   mvn spring-boot:run "-Dspring.profiles.active=tidb-prod"')
        } else if (error.response?.status === 401) {
          alert('请先登录')
          router.push('/login')
        } else {
          alert('加载用户信息失败: ' + (error.response?.data?.message || error.message || '未知错误'))
        }
      }
    }

    // 触发头像上传
    const triggerAvatarUpload = () => {
      if (avatarInput.value) {
        avatarInput.value.click()
      }
    }

    // 处理头像选择
    const handleAvatarSelect = async (event) => {
      const file = event.target.files[0]
      if (!file) return

      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        alert('只支持图片格式')
        return
      }

      // 验证文件大小（2MB）
      if (file.size > 2 * 1024 * 1024) {
        alert('图片大小不能超过2MB')
        return
      }

      // 预览图片
      const reader = new FileReader()
      reader.onload = (e) => {
        avatarPreview.value = e.target.result
      }
      reader.readAsDataURL(file)

      // 上传头像
      await uploadAvatar(file)
    }

    // 上传头像
    const uploadAvatar = async (file) => {
      uploading.value = true
      try {
        const formData = new FormData()
        formData.append('file', file)

        const response = await apiClient.post('/api/auth/profile/avatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })

        if (response.data.success) {
          alert('头像上传成功')
          // 更新用户信息
          const newAvatarUrl = response.data.data.avatar
          userInfo.value.avatar = newAvatarUrl
          // 更新 localStorage
          const storedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          storedUserInfo.avatar = newAvatarUrl
          localStorage.setItem('userInfo', JSON.stringify(storedUserInfo))
          // 清除预览和错误状态
          avatarPreview.value = null
          avatarError.value = false
          // 强制刷新头像显示
          setTimeout(() => {
            // 触发头像重新加载
            if (userInfo.value) {
              userInfo.value = { ...userInfo.value }
            }
          }, 100)
        } else {
          alert('头像上传失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('上传头像失败:', error)
        alert('上传头像失败: ' + (error.response?.data?.message || error.message))
      } finally {
        uploading.value = false
        // 清空文件选择
        if (avatarInput.value) {
          avatarInput.value.value = ''
        }
      }
    }

    // 删除头像
    const removeAvatar = async () => {
      if (!confirm('确定要删除头像吗？')) {
        return
      }

      try {
        const response = await apiClient.put('/api/auth/profile', {
          avatar: null
        })

        if (response.data.success) {
          alert('头像删除成功')
          userInfo.value.avatar = null
          avatarPreview.value = null
          // 更新 localStorage
          const storedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          storedUserInfo.avatar = null
          localStorage.setItem('userInfo', JSON.stringify(storedUserInfo))
        } else {
          alert('删除头像失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除头像失败:', error)
        alert('删除头像失败')
      }
    }

    // 保存个人信息
    const saveProfile = async () => {
      saving.value = true
      try {
        const response = await apiClient.put('/api/auth/profile', {
          name: formData.value.name,
          email: formData.value.email,
          phoneNumber: formData.value.phoneNumber
        })

        if (response.data.success) {
          alert('保存成功')
          // 更新用户信息
          userInfo.value = response.data.data
          // 更新 localStorage
          const storedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          storedUserInfo.name = formData.value.name
          storedUserInfo.email = formData.value.email
          storedUserInfo.phoneNumber = formData.value.phoneNumber
          localStorage.setItem('userInfo', JSON.stringify(storedUserInfo))
        } else {
          alert('保存失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('保存失败:', error)
        alert('保存失败: ' + (error.response?.data?.message || error.message))
      } finally {
        saving.value = false
      }
    }

    // 取消编辑
    const cancelEdit = () => {
      if (userInfo.value) {
        formData.value = {
          name: userInfo.value.name || userInfo.value.email?.split('@')[0] || '',
          email: userInfo.value.email || '',
          phoneNumber: userInfo.value.phoneNumber || ''
        }
      }
      avatarPreview.value = null
    }

    // 打开密码修改对话框
    const closePasswordDialog = () => {
      showPasswordDialog.value = false
      passwordForm.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
      clearPasswordErrors()
      showPasswords.value = {
        oldPassword: false,
        newPassword: false,
        confirmPassword: false
      }
    }

    // 验证密码格式
    const validatePassword = () => {
      const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
      if (passwordForm.value.newPassword && !passwordRegex.test(passwordForm.value.newPassword)) {
        passwordErrors.value.newPassword = '密码应包含字母和数字，长度6-20位'
      } else {
        passwordErrors.value.newPassword = ''
      }
      // 如果确认密码已输入，也验证匹配
      if (passwordForm.value.confirmPassword) {
        validatePasswordMatch()
      }
    }

    // 验证密码匹配
    const validatePasswordMatch = () => {
      if (passwordForm.value.confirmPassword && passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
        passwordErrors.value.confirmPassword = '两次输入的密码不一致'
      } else {
        passwordErrors.value.confirmPassword = ''
      }
    }

    // 清除密码错误信息
    const clearPasswordErrors = () => {
      passwordErrors.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }

    // 切换密码显示/隐藏
    const togglePasswordVisibility = (field) => {
      showPasswords.value[field] = !showPasswords.value[field]
    }

    // 修改密码
    const changePassword = async () => {
      // 清除之前的错误
      clearPasswordErrors()
      
      // 前端验证
      if (!passwordForm.value.oldPassword) {
        passwordErrors.value.oldPassword = '请输入旧密码'
        return
      }
      
      if (!passwordForm.value.newPassword) {
        passwordErrors.value.newPassword = '请输入新密码'
        return
      }
      
      // 验证密码格式
      const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
      if (!passwordRegex.test(passwordForm.value.newPassword)) {
        passwordErrors.value.newPassword = '密码应包含字母和数字，长度6-20位'
        return
      }
      
      if (!passwordForm.value.confirmPassword) {
        passwordErrors.value.confirmPassword = '请确认新密码'
        return
      }
      
      if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
        passwordErrors.value.confirmPassword = '两次输入的密码不一致'
        return
      }
      
      if (passwordForm.value.oldPassword === passwordForm.value.newPassword) {
        passwordErrors.value.newPassword = '新密码不能与旧密码相同'
        return
      }
      
      changingPassword.value = true
      try {
        const response = await apiClient.post('/api/auth/profile/password', {
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword,
          confirmPassword: passwordForm.value.confirmPassword
        })

        if (response.data.success) {
          alert('密码修改成功')
          closePasswordDialog()
        } else {
          // 根据错误信息设置相应的错误提示
          const message = response.data.message || '修改密码失败'
          if (message.includes('旧密码')) {
            passwordErrors.value.oldPassword = message
          } else if (message.includes('新密码') || message.includes('密码应')) {
            passwordErrors.value.newPassword = message
          } else if (message.includes('确认')) {
            passwordErrors.value.confirmPassword = message
          } else {
            alert(message)
          }
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '修改密码失败'
        if (errorMessage.includes('旧密码')) {
          passwordErrors.value.oldPassword = errorMessage
        } else {
          alert(errorMessage)
        }
      } finally {
        changingPassword.value = false
      }
    }

    // 格式化角色
    const formatRole = (role) => {
      const roleMap = {
        'STUDENT': '学生',
        'TEACHER': '教师',
        'ADMIN': '管理员'
      }
      return roleMap[role] || role
    }

    // 格式化状态
    const formatStatus = (status) => {
      const statusMap = {
        'ACTIVE': '活跃',
        'INACTIVE': '未激活',
        'SUSPENDED': '已暂停'
      }
      return statusMap[status] || status
    }

    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '-'
      try {
        const date = new Date(dateString)
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (error) {
        return dateString
      }
    }

    // 页面加载时获取用户信息
    onMounted(() => {
      loadUserProfile()
    })

    return {
      avatarInput,
      avatarPreview,
      saving,
      uploading,
      changingPassword,
      showPasswordDialog,
      userInfo,
      formData,
      passwordForm,
      passwordErrors,
      showPasswords,
      triggerAvatarUpload,
      handleAvatarSelect,
      uploadAvatar,
      removeAvatar,
      saveProfile,
      cancelEdit,
      changePassword,
      closePasswordDialog,
      togglePasswordVisibility,
      validatePassword,
      validatePasswordMatch,
      clearPasswordErrors,
      formatRole,
      formatStatus,
      formatDate,
      getAvatarUrl,
      handleAvatarError,
      handleAvatarLoad
    }
  }
}
</script>

<style scoped>
.user-profile {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 2rem;
}

.profile-container {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.profile-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 2rem;
  text-align: center;
}

.profile-header h2 {
  margin: 0 0 0.5rem 0;
  font-size: 1.8rem;
}

.profile-header p {
  margin: 0;
  opacity: 0.9;
}

.profile-content {
  padding: 2rem;
}

.avatar-section {
  text-align: center;
  padding: 2rem 0;
  border-bottom: 1px solid #e0e0e0;
  margin-bottom: 2rem;
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.avatar-image {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-image:hover {
  border-color: #667eea;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay i {
  font-size: 1.5rem;
  margin-bottom: 0.5rem;
}

.avatar-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  margin-bottom: 0.5rem;
}

.btn-upload,
.btn-remove {
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
}

.btn-upload:hover:not(:disabled) {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.btn-upload:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-remove:hover {
  background: #f56c6c;
  color: white;
  border-color: #f56c6c;
}

.avatar-hint {
  font-size: 0.9rem;
  color: #999;
  margin: 0;
}

.form-section {
  margin-bottom: 2rem;
}

.form-section h3 {
  margin: 0 0 1.5rem 0;
  color: #333;
  font-size: 1.3rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-row {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.form-group-half {
  flex: 1;
  margin-bottom: 0;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: 500;
}

.required {
  color: #f56c6c;
}

.form-input,
.form-input-disabled {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 1rem;
  transition: border-color 0.3s;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
}

.form-input-disabled {
  background: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

.password-field-wrapper {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.password-display {
  flex: 1;
  font-family: monospace;
  letter-spacing: 2px;
}

.btn-change-password {
  padding: 0.75rem 1.5rem;
  border: 1px solid #667eea;
  border-radius: 6px;
  background: white;
  color: #667eea;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 0.9rem;
  white-space: nowrap;
}

.btn-change-password:hover {
  background: #667eea;
  color: white;
}

.password-input-wrapper {
  position: relative;
}

.password-input-wrapper .form-input {
  padding-right: 2.5rem;
}

.password-toggle {
  position: absolute;
  right: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  cursor: pointer;
  font-size: 1rem;
  transition: color 0.3s;
}

.password-toggle:hover {
  color: #667eea;
}

.error-message {
  display: block;
  color: #f56c6c;
  font-size: 0.85rem;
  margin-top: 0.5rem;
}

.help-text {
  display: block;
  color: #999;
  font-size: 0.85rem;
  margin-top: 0.5rem;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
}

.btn-cancel,
.btn-save {
  padding: 0.75rem 2rem;
  border: none;
  border-radius: 6px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background: #f5f5f5;
  color: #333;
}

.btn-cancel:hover {
  background: #e0e0e0;
}

.btn-save {
  background: #667eea;
  color: white;
}

.btn-save:hover:not(:disabled) {
  background: #5568d3;
}

.btn-save:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  color: #333;
  font-size: 1.3rem;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s;
}

.modal-close:hover {
  background: #f5f5f5;
  color: #333;
}

.modal-body {
  padding: 1.5rem;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
  }
  
  .form-group-half {
    width: 100%;
  }
  
  .password-field-wrapper {
    flex-direction: column;
    align-items: stretch;
  }
  
  .btn-change-password {
    width: 100%;
  }
}
</style>
