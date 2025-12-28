<template>
  <div id="app">
    <!-- 整个应用容器 -->
    <div class="container">
      <!-- 固定顶部导航栏 -->
      <nav class="navbar">
        <!-- Logo区域 -->
        <router-link class="logo" to="/model">
          <div class="logo-icon">
            <svg width="48" height="48" viewBox="0 0 32 32">
              <path d="M16 2L2 10.6667L16 19.3333L30 10.6667L16 2Z" class="book"/>
              <path d="M2 10.6667V21.3333L16 30L30 21.3333V10.6667" stroke="#1a1a1a" stroke-width="2" fill="none"/>
              <path d="M16 19.3333V30" stroke="#1a1a1a" stroke-width="2" fill="none"/>
            </svg>
          </div>
          <span>研途</span>
        </router-link>
        
        <!-- 导航链接 -->
        <ul class="nav-links">
          <li><router-link to="/model" class="nav-link">首页</router-link></li>
          <li><router-link to="/model?page=learning-resources" class="nav-link">学习资源</router-link></li>
          <li><router-link to="/model?page=qa" class="nav-link">疑点解答</router-link></li>
          <li><router-link to="/model?page=exam-simulation" class="nav-link">模拟考试</router-link></li>
          <li><router-link to="/model?page=wrong-questions" class="nav-link">错题本</router-link></li>
          <li v-if="isInstructor"><router-link to="/model?page=exam-paper-management" class="nav-link">试卷管理</router-link></li>
        </ul>
        
        <!-- 搜索和用户操作区 -->
        <div class="nav-actions">
          <div class="search-bar">
            <i class="fas fa-search search-icon"></i>
            <input type="text" placeholder="搜索题目、知识点、课程...">
          </div>
          
          <!-- 用户面板 -->
          <div class="user-panel" v-if="userInfo && userInfo.name">
            <div class="user-info">
              <img :src="getAvatarUrl()" :alt="userInfo.name" class="user-avatar" @error="handleAvatarError">
              <span class="user-name">{{ userInfo.name }}</span>
              <button class="logout-btn" @click.stop="logout">
                <i class="fas fa-sign-out-alt"></i>
                退出
              </button>
            </div>
          </div>
        </div>
      </nav>

      <!-- 个人中心主内容区域 -->
      <div class="profile-layout">
        <!-- 左侧边栏 -->
        <aside class="profile-sidebar">
          <!-- 用户信息卡片 -->
          <div class="user-card">
            <div class="user-avatar-large">
              <img 
                :src="getAvatarUrl()" 
                :alt="userInfo?.name || userInfo?.email || '用户头像'"
                @error="handleAvatarError"
              />
              <div class="avatar-edit-overlay" @click="triggerAvatarUpload">
                <i class="fas fa-camera"></i>
              </div>
            </div>
            <input 
              ref="avatarInput" 
              type="file" 
              accept="image/*" 
              style="display: none"
              @change="handleAvatarSelect"
            />
            <h3 class="user-name-large">{{ userInfo?.name || userInfo?.email || '用户' }}</h3>
            <p class="user-email">{{ userInfo?.email || '' }}</p>
          </div>

          <!-- 导航菜单 -->
          <nav class="sidebar-nav">
            <!-- 消息中心 -->
            <div class="nav-section">
              <div class="nav-section-title">消息中心</div>
              <ul class="nav-menu">
                <li 
                  class="nav-menu-item" 
                  :class="{ active: activeTab === 'messages' }"
                  @click="activeTab = 'messages'"
                >
                  <i class="fas fa-bell nav-icon"></i>
                  <span>我的消息</span>
                  <span class="badge" v-if="unreadCount > 0">{{ unreadCount }}</span>
                </li>
                <li 
                  class="nav-menu-item" 
                  :class="{ active: activeTab === 'notifications' }"
                  @click="activeTab = 'notifications'"
                >
                  <i class="fas fa-volume-up nav-icon"></i>
                  <span>通知设置</span>
                </li>
              </ul>
            </div>

            <!-- 基本设置 -->
            <div class="nav-section">
              <div class="nav-section-title">基本设置</div>
              <ul class="nav-menu">
                <li 
                  class="nav-menu-item" 
                  :class="{ active: activeTab === 'account' }"
                  @click="activeTab = 'account'"
                >
                  <i class="fas fa-folder nav-icon"></i>
                  <span>账号管理</span>
                </li>
                <li 
                  class="nav-menu-item" 
                  :class="{ active: activeTab === 'profile' }"
                  @click="activeTab = 'profile'"
                >
                  <i class="fas fa-user nav-icon"></i>
                  <span>个人资料</span>
                </li>
              </ul>
            </div>
          </nav>
        </aside>

        <!-- 右侧内容区 -->
        <main class="profile-content">
          <!-- 账号管理 -->
          <div v-if="activeTab === 'account'" class="content-section">
            <div class="section-header">
              <h2 class="section-title">账号信息</h2>
              <div class="section-tabs">
                <span class="tab-item active">账号信息</span>
                <span class="tab-item">实名认证</span>
              </div>
            </div>

            <div class="account-form">
              <!-- 登录账号 -->
              <div class="form-block">
                <div class="form-block-header">
                  <label class="form-label">登录手机</label>
                  <span class="verified-badge" v-if="userInfo?.phoneNumber">
                    <i class="fas fa-check-circle"></i> 已验证
                  </span>
                </div>
                <div class="form-input-group">
                  <input 
                    v-model="formData.phoneNumber" 
                    type="tel"
                    placeholder="请输入手机号"
                    maxlength="20"
                    class="form-input"
                  />
                  <button type="button" class="btn-change" @click="saveProfile">更换号码</button>
                </div>
              </div>

              <!-- 登录密码 -->
              <div class="form-block">
                <div class="form-block-header">
                  <label class="form-label">登录密码</label>
                </div>
                <div class="form-input-group">
                  <input 
                    type="text" 
                    value="••••••••" 
                    disabled
                    class="form-input password-display"
                  />
                  <button 
                    type="button" 
                    class="btn-change" 
                    @click="showPasswordDialog = true"
                  >
                    修改密码
                  </button>
                </div>
              </div>

              <!-- 邮箱 -->
              <div class="form-block">
                <div class="form-block-header">
                  <label class="form-label">登录邮箱</label>
                  <span class="verified-badge" v-if="userInfo?.email">
                    <i class="fas fa-check-circle"></i> 已验证
                  </span>
                </div>
                <div class="form-input-group">
                  <input 
                    v-model="formData.email" 
                    type="email"
                    placeholder="请输入邮箱"
                    class="form-input"
                  />
                  <button type="button" class="btn-change" @click="saveProfile">更换邮箱</button>
                </div>
              </div>

              <!-- 昵称 -->
              <div class="form-block">
                <div class="form-block-header">
                  <label class="form-label">昵称</label>
                </div>
                <div class="form-input-group">
                  <input 
                    v-model="formData.name" 
                    type="text"
                    placeholder="请输入昵称"
                    maxlength="50"
                    class="form-input"
                  />
                  <button type="button" class="btn-change" @click="saveProfile">保存</button>
                </div>
                <p class="form-hint">注册时默认使用邮箱前缀作为昵称</p>
              </div>

              <!-- 保存按钮 -->
              <div class="form-actions">
                <button type="button" class="btn-primary" @click="saveProfile" :disabled="saving">
                  <i class="fas fa-spinner fa-spin" v-if="saving"></i>
                  {{ saving ? '保存中...' : '保存修改' }}
                </button>
              </div>
            </div>
          </div>

          <!-- 个人资料 -->
          <div v-if="activeTab === 'profile'" class="content-section">
            <div class="section-header">
              <h2 class="section-title">个人资料</h2>
            </div>

            <div class="profile-form">
              <!-- 头像上传 -->
              <div class="form-block">
                <label class="form-label">头像</label>
                <div class="avatar-upload-section">
                  <div class="avatar-preview-large">
                    <img 
                      :src="getAvatarUrl()" 
                      :alt="userInfo?.name || '用户头像'"
                      @error="handleAvatarError"
                    />
                    <div class="avatar-edit-overlay" @click="triggerAvatarUpload">
                      <i class="fas fa-camera"></i>
                      <span>更换头像</span>
                    </div>
                  </div>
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
                  <p class="form-hint">支持 JPG、PNG、GIF 格式，大小不超过 2MB</p>
                </div>
              </div>

              <!-- 用户信息（只读） -->
              <div class="form-block">
                <label class="form-label">用户ID</label>
                <input 
                  type="text" 
                  :value="userInfo?.id" 
                  disabled
                  class="form-input disabled"
                />
              </div>

              <div class="form-block">
                <label class="form-label">角色</label>
                <input 
                  type="text" 
                  :value="formatRole(userInfo?.role)" 
                  disabled
                  class="form-input disabled"
                />
              </div>

              <div class="form-block">
                <label class="form-label">状态</label>
                <input 
                  type="text" 
                  :value="formatStatus(userInfo?.status)" 
                  disabled
                  class="form-input disabled"
                />
              </div>

              <div class="form-block">
                <label class="form-label">注册时间</label>
                <input 
                  type="text" 
                  :value="formatDate(userInfo?.createdAt)" 
                  disabled
                  class="form-input disabled"
                />
              </div>

              <div class="form-block">
                <label class="form-label">最后更新</label>
                <input 
                  type="text" 
                  :value="formatDate(userInfo?.updatedAt)" 
                  disabled
                  class="form-input disabled"
                />
              </div>
            </div>
          </div>

          <!-- 消息中心 -->
          <div v-if="activeTab === 'messages'" class="content-section">
            <div class="section-header">
              <h2 class="section-title">我的消息</h2>
              <button 
                v-if="messages.length > 0 && unreadCount > 0" 
                class="btn-mark-all-read" 
                @click="markAllAsRead"
                :disabled="markingAllAsRead"
              >
                <i v-if="markingAllAsRead" class="fas fa-spinner fa-spin"></i>
                <i v-else class="fas fa-check-double"></i>
                {{ markingAllAsRead ? '处理中...' : '全部已读' }}
              </button>
            </div>

            <div class="messages-container">
              <div v-if="messages.length === 0" class="empty-state">
                <i class="fas fa-inbox empty-icon"></i>
                <p>暂无消息</p>
              </div>
              <div v-else class="messages-list">
                <div 
                  v-for="message in messages" 
                  :key="message.id"
                  class="message-item"
                  :class="{ unread: !message.read }"
                >
                  <div class="message-icon">
                    <i :class="message.icon || 'fas fa-bell'"></i>
                  </div>
                  <div class="message-content" @click="handleMessageClick(message)" style="flex: 1; cursor: pointer;">
                    <h4 class="message-title">{{ message.title }}</h4>
                    <p class="message-text">{{ message.content }}</p>
                    <span class="message-time">{{ formatMessageTime(message.createdAt) }}</span>
                  </div>
                  <div class="message-actions">
                    <div v-if="!message.read" class="message-unread-badge"></div>
                    <button 
                      class="message-delete-btn" 
                      @click.stop="deleteMessage(message.id)"
                      title="删除消息"
                    >
                      <i class="fas fa-trash"></i>
                    </button>
                  </div>
                </div>
                
                <!-- 加载更多按钮 -->
                <div v-if="messagesHasMore" class="load-more-container">
                  <button 
                    class="load-more-btn" 
                    @click="loadMoreMessages"
                    :disabled="messagesLoading"
                  >
                    <i v-if="messagesLoading" class="fas fa-spinner fa-spin"></i>
                    <i v-else class="fas fa-chevron-down"></i>
                    {{ messagesLoading ? '加载中...' : '加载更多' }}
                  </button>
                </div>
                
                <!-- 没有更多消息提示 -->
                <div v-else-if="messages.length > 0" class="no-more-messages">
                  <p>没有更多消息了</p>
                </div>
              </div>
            </div>
          </div>

          <!-- 通知设置 -->
          <div v-if="activeTab === 'notifications'" class="content-section">
            <div class="section-header">
              <h2 class="section-title">通知设置</h2>
            </div>

            <div class="notification-settings">
              <div class="setting-item">
                <div class="setting-info">
                  <h4>系统通知</h4>
                  <p>接收系统重要通知和更新</p>
                </div>
                <label class="switch">
                  <input type="checkbox" v-model="notificationSettings.system" />
                  <span class="slider"></span>
                </label>
              </div>

              <!-- 学习提醒：只对学生显示 -->
              <div class="setting-item" v-if="userInfo?.role === 'STUDENT'">
                <div class="setting-info">
                  <h4>学习提醒</h4>
                  <p>接收新资源发布提醒</p>
                </div>
                <label class="switch">
                  <input type="checkbox" v-model="notificationSettings.learning" />
                  <span class="slider"></span>
                </label>
              </div>

              <div class="setting-item">
                <div class="setting-info">
                  <h4>用户通知</h4>
                  <p>接收问答回复、评论回复、点赞、删除通知</p>
                </div>
                <label class="switch">
                  <input type="checkbox" v-model="notificationSettings.qa" />
                  <span class="slider"></span>
                </label>
              </div>

              <div class="form-actions">
                <button type="button" class="btn-primary" @click="saveNotificationSettings">
                  保存设置
                </button>
              </div>
            </div>
          </div>
        </main>
      </div>
    </div>

    <!-- 系统通知弹窗 -->
    <div v-if="showSystemNotificationModal && currentSystemNotification" class="modal-overlay" @click.self="closeSystemNotificationModal">
      <div class="modal-content system-notification-modal">
        <div class="modal-header">
          <h2>{{ currentSystemNotification.title }}</h2>
          <button class="modal-close" @click="closeSystemNotificationModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="system-notification-content">
            <p class="notification-text">{{ currentSystemNotification.content }}</p>
            <div class="notification-footer">
              <span class="notification-date">
                <i class="fas fa-calendar"></i> {{ formatMessageTime(currentSystemNotification.createdAt) }}
              </span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn-primary" @click="closeSystemNotificationModal">
            关闭
          </button>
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
              <button type="submit" class="btn-primary" :disabled="changingPassword">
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import apiClient from '@/api/request'
import notificationWebSocket from '@/utils/websocket'

export default {
  name: 'UserProfile',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const avatarInput = ref(null)
    const avatarPreview = ref(null)
    const saving = ref(false)
    const uploading = ref(false)
    const changingPassword = ref(false)
    const showPasswordDialog = ref(false)
    const activeTab = ref('account')
    const unreadCount = ref(0)
    const showSystemNotificationModal = ref(false)
    const currentSystemNotification = ref(null)
    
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
    
    const messages = ref([])
    const messagesCurrentPage = ref(0)
    const messagesHasMore = ref(true)
    const messagesLoading = ref(false)
    const messagesPageSize = 20 // 每页加载20条消息
    const markingAllAsRead = ref(false)
    const notificationSettings = ref({
      system: true,
      learning: true,
      qa: true
    })
    
    // 检查用户是否为指导者（教师）
    const isInstructor = computed(() => {
      if (!userInfo.value?.role) return false
      const role = userInfo.value.role.toLowerCase()
      return role === 'instructor' || role === 'teacher'
    })

    // 加载用户信息
    const loadUserProfile = async () => {
      try {
        const response = await apiClient.get('/api/auth/profile')
        if (response.data.success) {
          userInfo.value = response.data.data
          formData.value = {
            name: userInfo.value.name || userInfo.value.email?.split('@')[0] || '',
            email: userInfo.value.email || '',
            phoneNumber: userInfo.value.phoneNumber || ''
          }
        } else {
          alert('获取用户信息失败: ' + response.data.message)
          if (response.data.message.includes('登录')) {
            router.push('/login')
          }
        }
      } catch (error) {
        console.error('加载用户信息失败:', error)
        if (error.response?.status === 404) {
          alert('后端服务未找到个人中心接口，请重启后端服务以加载新接口。')
        } else if (error.response?.status === 401) {
          alert('请先登录')
          router.push('/login')
        } else {
          alert('加载用户信息失败: ' + (error.response?.data?.message || error.message || '未知错误'))
        }
      }
    }

    // 加载消息（首次加载或重置）
    const loadMessages = async () => {
      if (messagesLoading.value) return
      
      messagesLoading.value = true
      messagesCurrentPage.value = 0
      messagesHasMore.value = true
      
      try {
        if (!userInfo.value?.id) {
          console.warn('用户信息未加载，无法加载消息')
          return
        }
        
        // 调用后端API获取通知列表（X-User-Id由apiClient拦截器自动设置）
        const response = await apiClient.get('/api/notifications', {
          params: {
            page: 0,
            size: messagesPageSize
          }
        })
        
        if (response.data.success) {
          // 检查 data 字段是否存在且为数组
          const notifications = response.data.data
          if (!notifications) {
            console.warn('API返回的data字段为空或undefined，用户ID:', userInfo.value.id)
            messages.value = []
            messagesHasMore.value = false
          } else if (!Array.isArray(notifications)) {
            console.error('API返回的data字段不是数组，类型:', typeof notifications, '值:', notifications, '用户ID:', userInfo.value.id)
            messages.value = []
            messagesHasMore.value = false
          } else {
            // 映射后端数据格式到前端格式
            messages.value = notifications.map(notification => ({
              id: notification.id,
              title: notification.title,
              content: notification.content,
              read: notification.isRead || false,
              createdAt: notification.createdAt,
              type: notification.type,
              typeDescription: notification.typeDescription,
              relatedId: notification.relatedId,
              relatedType: notification.relatedType,
              resourceId: notification.resourceId,
              icon: getNotificationIcon(notification.type)
            }))
            
            // 判断是否还有更多数据
            const totalPages = response.data.totalPages || 1
            messagesHasMore.value = messagesCurrentPage.value < totalPages - 1
          }
        } else {
          console.error('加载消息失败:', response.data.message, '用户ID:', userInfo.value.id)
          messages.value = []
          messagesHasMore.value = false
        }
        
        // 获取未读数量
        await loadUnreadCount()
      } catch (error) {
        console.error('加载消息失败:', error)
        console.error('错误详情:', {
          message: error.message,
          response: error.response?.data,
          status: error.response?.status,
          userId: userInfo.value?.id
        })
        messages.value = []
        messagesHasMore.value = false
        unreadCount.value = 0
      } finally {
        messagesLoading.value = false
      }
    }
    
    // 加载更多消息
    const loadMoreMessages = async () => {
      if (messagesLoading.value || !messagesHasMore.value) return
      
      messagesLoading.value = true
      const nextPage = messagesCurrentPage.value + 1
      
      try {
        const response = await apiClient.get('/api/notifications', {
          params: {
            page: nextPage,
            size: messagesPageSize
          }
        })
        
        if (response.data.success) {
          const newMessages = (response.data.data || []).map(notification => ({
            id: notification.id,
            title: notification.title,
            content: notification.content,
            read: notification.isRead || false,
            createdAt: notification.createdAt,
            type: notification.type,
            typeDescription: notification.typeDescription,
            relatedId: notification.relatedId,
            relatedType: notification.relatedType,
            resourceId: notification.resourceId,
            icon: getNotificationIcon(notification.type)
          }))
          
          // 追加到现有消息列表
          messages.value = [...messages.value, ...newMessages]
          messagesCurrentPage.value = nextPage
          
          // 判断是否还有更多数据
          const totalPages = response.data.totalPages || 1
          messagesHasMore.value = nextPage < totalPages - 1
        }
      } catch (error) {
        console.error('加载更多消息失败:', error)
      } finally {
        messagesLoading.value = false
      }
    }
    
    // 加载未读数量
    const loadUnreadCount = async () => {
      try {
        if (!userInfo.value?.id) {
          return
        }
        
        // X-User-Id由apiClient拦截器自动设置
        const response = await apiClient.get('/api/notifications/unread-count')
        
        if (response.data.success) {
          unreadCount.value = response.data.data || 0
        }
      } catch (error) {
        console.error('加载未读数量失败:', error)
        unreadCount.value = 0
      }
    }
    
    // 根据通知类型返回图标
    const getNotificationIcon = (type) => {
      const iconMap = {
        'SYSTEM': 'fas fa-bullhorn',
        'LEARNING_REMINDER': 'fas fa-book',
        'QA_REPLY': 'fas fa-comments',
        'COMMENT_REPLY': 'fas fa-reply',
        'COMMENT_LIKE': 'fas fa-heart',
        'COMMENT_DELETE': 'fas fa-trash',
        'REPLY_DELETE': 'fas fa-trash',
        'FEEDBACK_REPLY': 'fas fa-comment-dots'
      }
      return iconMap[type] || 'fas fa-bell'
    }

    // 获取头像URL
    const getAvatarUrl = () => {
      if (avatarPreview.value) {
        return avatarPreview.value
      }
      if (userInfo.value?.avatar) {
        const avatarUrl = userInfo.value.avatar
        if (avatarUrl.startsWith('/api/files/')) {
          return avatarUrl
        }
        if (avatarUrl.startsWith('http://') || avatarUrl.startsWith('https://')) {
          return avatarUrl
        }
        return avatarUrl.startsWith('/') ? avatarUrl : '/' + avatarUrl
      }
      return '/default-avatar.svg'
    }
    
    const handleAvatarError = (event) => {
      console.error('头像加载失败:', event.target.src)
      avatarError.value = true
      event.target.src = '/default-avatar.svg'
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

      if (!file.type.startsWith('image/')) {
        alert('只支持图片格式')
        return
      }

      if (file.size > 2 * 1024 * 1024) {
        alert('图片大小不能超过2MB')
        return
      }

      const reader = new FileReader()
      reader.onload = (e) => {
        avatarPreview.value = e.target.result
      }
      reader.readAsDataURL(file)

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
          const newAvatarUrl = response.data.data.avatar
          userInfo.value.avatar = newAvatarUrl
          const storedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          storedUserInfo.avatar = newAvatarUrl
          localStorage.setItem('userInfo', JSON.stringify(storedUserInfo))
          avatarPreview.value = null
          avatarError.value = false
          setTimeout(() => {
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
          userInfo.value = response.data.data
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

    // 加载通知设置
    const loadNotificationSettings = async () => {
      try {
        if (!userInfo.value?.id) {
          return
        }
        
        // 从后端加载通知设置
        const response = await apiClient.get('/api/notifications/settings')
        
        if (response.data.success && response.data.data) {
          const settings = response.data.data
          // 映射后端字段到前端字段
          // 使用 ?? 运算符：如果为 null/undefined 则默认为 true，否则使用实际值
          const qaEnabled = settings.qaReplyEnabled ?? true
          const commentReplyEnabled = settings.commentReplyEnabled ?? true
          const commentLikeEnabled = settings.commentLikeEnabled ?? true
          const commentDeleteEnabled = settings.commentDeleteEnabled ?? true
          
          // 构建通知设置对象
          notificationSettings.value = {
            system: settings.systemNotificationEnabled ?? true,
            // 学习提醒：只有后端返回该字段时才设置（学生用户）
            learning: settings.learningReminderEnabled !== undefined ? settings.learningReminderEnabled : true,
            // 用户通知：只要有一个开启就显示开启，所有都关闭才显示关闭
            qa: qaEnabled || commentReplyEnabled || commentLikeEnabled || commentDeleteEnabled
          }
        }
      } catch (error) {
        console.error('加载通知设置失败:', error)
        // 失败时使用默认值
      }
    }
    
    // 保存通知设置
    const saveNotificationSettings = async () => {
      try {
        if (!userInfo.value?.id) {
          alert('请先登录')
          return
        }
        
        // 映射前端字段到后端字段
        // 用户通知统一控制所有用户相关通知类型
        const qaEnabled = notificationSettings.value.qa
        
        // 构建请求体，只有学生用户才包含学习提醒设置
        const requestBody = {
          systemNotificationEnabled: notificationSettings.value.system,
          qaReplyEnabled: qaEnabled,
          commentReplyEnabled: qaEnabled,
          commentLikeEnabled: qaEnabled,
          commentDeleteEnabled: qaEnabled
        }
        
        // 只有学生用户才发送学习提醒设置
        if (userInfo.value?.role === 'STUDENT') {
          requestBody.learningReminderEnabled = notificationSettings.value.learning
        }
        
        const response = await apiClient.put('/api/notifications/settings', requestBody)
        
        if (response.data.success) {
          alert('通知设置已保存')
        } else {
          alert('保存失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('保存通知设置失败:', error)
        alert('保存通知设置失败: ' + (error.response?.data?.message || error.message))
      }
    }

    // 关闭密码修改对话框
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
      clearPasswordErrors()
      
      if (!passwordForm.value.oldPassword) {
        passwordErrors.value.oldPassword = '请输入旧密码'
        return
      }
      
      if (!passwordForm.value.newPassword) {
        passwordErrors.value.newPassword = '请输入新密码'
        return
      }
      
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

    // 格式化消息时间
    const formatMessageTime = (dateString) => {
      if (!dateString) return ''
      try {
        const date = new Date(dateString)
        const now = new Date()
        const diff = now - date
        const minutes = Math.floor(diff / 60000)
        const hours = Math.floor(diff / 3600000)
        const days = Math.floor(diff / 86400000)
        
        if (minutes < 1) return '刚刚'
        if (minutes < 60) return `${minutes}分钟前`
        if (hours < 24) return `${hours}小时前`
        if (days < 7) return `${days}天前`
        return formatDate(dateString)
      } catch (error) {
        return dateString
      }
    }
    
    // 标记消息为已读
    const markMessageAsRead = async (messageId) => {
      try {
        if (!userInfo.value?.id) {
          return
        }
        
        // X-User-Id由apiClient拦截器自动设置
        const response = await apiClient.put(`/api/notifications/${messageId}/read`)
        
        if (response.data.success) {
          // 更新本地消息状态
          const message = messages.value.find(m => m.id === messageId)
          if (message) {
            message.read = true
          }
          // 更新未读数量
          await loadUnreadCount()
        }
      } catch (error) {
        console.error('标记消息已读失败:', error)
      }
    }
    
    // 处理消息点击跳转
    const handleMessageClick = (message) => {
      // 标记为已读
      markMessageAsRead(message.id)
      
      // 根据通知类型和关联信息跳转
      const { type, relatedId, resourceId } = message
      
      switch (type) {
        case 'SYSTEM':
        case 'FEEDBACK_REPLY':
          // 系统通知和反馈回复以弹窗形式显示
          currentSystemNotification.value = message
          showSystemNotificationModal.value = true
          break
          
        case 'QA_REPLY':
          // 跳转到问题详情页
          if (relatedId) {
            router.push(`/question/${relatedId}`)
          }
          break
          
        case 'COMMENT_REPLY':
        case 'COMMENT_LIKE':
        case 'COMMENT_DELETE':
        case 'REPLY_DELETE':
          // 跳转到资源详情页的评论区域
          if (resourceId) {
            router.push(`/resource/${resourceId}#comment-${relatedId || ''}`)
          } else if (relatedId) {
            // 如果没有资源ID，只跳转到资源详情页
            router.push(`/resource/${relatedId}`)
          }
          break
          
        case 'LEARNING_REMINDER':
          // 跳转到资源详情页
          if (resourceId) {
            router.push(`/resource/${resourceId}`)
          } else if (relatedId) {
            router.push(`/resource/${relatedId}`)
          }
          break
          
        default:
          console.warn('未知的通知类型:', type)
      }
    }
    
    // 关闭系统通知弹窗
    const closeSystemNotificationModal = () => {
      showSystemNotificationModal.value = false
      currentSystemNotification.value = null
    }
    
    // 删除消息
    const deleteMessage = async (messageId) => {
      if (!confirm('确定要删除这条消息吗？')) {
        return
      }
      
      try {
        const response = await apiClient.delete(`/api/notifications/${messageId}`)
        
        if (response.data.success) {
          // 从列表中移除
          messages.value = messages.value.filter(m => m.id !== messageId)
          // 更新未读数量
          await loadUnreadCount()
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除消息失败:', error)
        alert('删除消息失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 全部已读
    const markAllAsRead = async () => {
      if (markingAllAsRead.value) return
      
      markingAllAsRead.value = true
      try {
        if (!userInfo.value?.id) {
          return
        }
        
        // X-User-Id由apiClient拦截器自动设置
        const response = await apiClient.put('/api/notifications/read-all')
        
        if (response.data.success) {
          // 更新所有消息为已读状态
          messages.value.forEach(message => {
            message.read = true
          })
          // 更新未读数量
          await loadUnreadCount()
        } else {
          alert('全部已读失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('全部已读失败:', error)
        alert('全部已读失败: ' + (error.response?.data?.message || error.message))
      } finally {
        markingAllAsRead.value = false
      }
    }
    
    // 初始化 WebSocket 连接
    const initWebSocket = () => {
      if (!userInfo.value?.id) {
        return
      }

      const userId = userInfo.value.id

      // 定义消息处理函数
      const handleNotification = (notification) => {
        console.log('收到实时通知:', notification)
        
        // 更新未读数量
        loadUnreadCount()
        
        // 如果当前在消息列表页面，且是新消息，则添加到消息列表顶部
        if (activeTab.value === 'messages') {
          // 将新消息添加到列表顶部
          const newMessage = {
            id: notification.id,
            title: notification.title,
            content: notification.content,
            read: notification.isRead || false,
            createdAt: notification.createdAt,
            type: notification.type,
            typeDescription: notification.typeDescription,
            relatedId: notification.relatedId,
            relatedType: notification.relatedType,
            resourceId: notification.resourceId,
            icon: getNotificationIcon(notification.type)
          }
          messages.value = [newMessage, ...messages.value]
        }

        // 可以在这里显示新消息提示（可选）
        // 例如：显示浏览器通知或页面内的 toast 提示
        if ('Notification' in window && Notification.permission === 'granted') {
          new Notification(notification.title, {
            body: notification.content,
            icon: '/favicon.ico'
          })
        }
      }

      // 定义错误处理函数
      const handleError = (error) => {
        console.error('WebSocket错误:', error)
      }

      // 连接 WebSocket
      notificationWebSocket.connect(userId, handleNotification, handleError)

      // 监听连接事件
      notificationWebSocket.on('open', () => {
        console.log('WebSocket连接已建立')
      })

      notificationWebSocket.on('close', () => {
        console.log('WebSocket连接已关闭')
      })

      notificationWebSocket.on('error', (error) => {
        console.error('WebSocket发生错误:', error)
      })
    }

    // 断开 WebSocket 连接
    const disconnectWebSocket = () => {
      notificationWebSocket.disconnect()
    }

    // 退出登录
    const logout = () => {
      // 断开 WebSocket 连接
      disconnectWebSocket()
      
      // 清除localStorage中的用户信息
      localStorage.removeItem('user')
      localStorage.removeItem('userInfo')
      
      // 清空用户信息
      userInfo.value = null
      
      // 跳转到登录页面
      router.push('/login')
    }

    // 页面加载时获取用户信息
    onMounted(async () => {
      // 检查路由查询参数，设置对应的标签页
      if (route.query.tab === 'messages') {
        activeTab.value = 'messages'
      } else if (route.query.tab === 'notifications') {
        activeTab.value = 'notifications'
      } else if (route.query.tab === 'account') {
        activeTab.value = 'account'
      } else if (route.query.tab === 'profile') {
        activeTab.value = 'profile'
      }
      
      await loadUserProfile()
      // 等待用户信息加载完成后再加载消息和设置
      if (userInfo.value?.id) {
        await loadMessages()
        await loadNotificationSettings()  // 从后端加载通知设置
        // 初始化 WebSocket 连接
        initWebSocket()
      }
    })

    // 组件卸载时断开 WebSocket 连接
    onUnmounted(() => {
      disconnectWebSocket()
    })

    return {
      avatarInput,
      avatarPreview,
      saving,
      uploading,
      changingPassword,
      showPasswordDialog,
      activeTab,
      unreadCount,
      userInfo,
      formData,
      passwordForm,
      passwordErrors,
      showPasswords,
      messages,
      notificationSettings,
      getAvatarUrl,
      handleAvatarError,
      triggerAvatarUpload,
      handleAvatarSelect,
      uploadAvatar,
      removeAvatar,
      saveProfile,
      saveNotificationSettings,
      changePassword,
      closePasswordDialog,
      togglePasswordVisibility,
      validatePassword,
      validatePasswordMatch,
      clearPasswordErrors,
      formatRole,
      formatStatus,
      formatDate,
      formatMessageTime,
      loadMessages,
      loadMoreMessages,
      loadUnreadCount,
      markMessageAsRead,
      markAllAsRead,
      markingAllAsRead,
      loadNotificationSettings,
      handleMessageClick,
      deleteMessage,
      messagesLoading,
      messagesHasMore,
      isInstructor,
      logout,
      showSystemNotificationModal,
      currentSystemNotification,
      closeSystemNotificationModal
    }
  }
}
</script>

<style scoped>
/* 引入导航栏样式（从 model.vue 复制） */
:root {
  --primary-color: #0a84ff;
  --secondary-color: #0b61a4;
  --text-dark: #1a1a1a;
  --text-medium: #4d4d4d;
  --text-light: #666;
  --white: #ffffff;
  --border-color: #eaecef;
  --transition: all 0.3s ease;
}

.container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
  padding-top: 7rem; /* 为固定导航栏留出空间 */
}

.navbar {
  display: flex;
  align-items: center;
  padding: 0 3rem;
  height: 7rem;
  background-color: var(--white);
  border-bottom: 1px solid var(--border-color);
  justify-content: space-between;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-dark);
  font-weight: 600;
  font-size: 2rem;
  height: 100%;
  padding: 0 1rem;
}

.logo-icon {
  margin-right: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-icon .book {
  fill: var(--primary-color);
}

.nav-links {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
  gap: 3rem;
  flex: 1;
  justify-content: center;
}

.nav-link {
  text-decoration: none;
  color: var(--text-medium);
  font-size: 1.6rem;
  font-weight: 500;
  padding: 1rem 0;
  position: relative;
  transition: var(--transition);
}

.nav-link:hover,
.nav-link.active {
  color: var(--primary-color);
}

.nav-link.active::after {
  content: '';
  position: absolute;
  bottom: -1rem;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: var(--primary-color);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.search-bar {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 1.5rem;
  color: var(--text-light);
  font-size: 1.4rem;
}

.search-bar input {
  padding: 1rem 1.5rem 1rem 4rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  width: 25rem;
  transition: var(--transition);
}

.search-bar input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(10, 132, 255, 0.1);
}

.user-panel {
  position: relative;
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: rgba(10, 132, 255, 0.1);
  padding: 0.5rem 1rem;
  border-radius: 2rem;
  transition: all 0.3s ease;
  cursor: pointer;
}

.user-info:hover {
  background-color: rgba(10, 132, 255, 0.2);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name {
  color: var(--text-dark);
  font-weight: 500;
  font-size: 1.4rem;
}

.logout-btn {
  background: none;
  border: none;
  color: var(--text-light);
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.2rem 0.5rem;
  border-radius: 0.4rem;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.3rem;
  margin-left: 0.5rem;
}

.logout-btn:hover {
  background-color: rgba(245, 34, 45, 0.1);
  color: #f5222d;
}

/* 个人中心布局 */
.profile-layout {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 3rem 2rem;
  gap: 2.5rem;
  min-height: calc(100vh - 7rem);
}

/* 左侧边栏 */
.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.user-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 16px;
  padding: 2.5rem 1.5rem;
  text-align: center;
  margin-bottom: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(10, 132, 255, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.user-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), #096dd9);
}

.user-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(10, 132, 255, 0.15);
}

.user-avatar-large {
  position: relative;
  display: inline-block;
  margin-bottom: 1.5rem;
}

.user-avatar-large img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #ffffff;
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.2);
  transition: all 0.3s ease;
}

.user-avatar-large:hover img {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(10, 132, 255, 0.3);
}

.avatar-edit-overlay {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: pointer;
  border: 3px solid white;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.3);
}

.avatar-edit-overlay:hover {
  background: linear-gradient(135deg, #096dd9, #0050b3);
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.4);
}

.avatar-edit-overlay i {
  font-size: 1.2rem;
}

.user-name-large {
  margin: 0.5rem 0 0.25rem 0;
  font-size: 1.5rem;
  color: #1a1a1a;
  font-weight: 700;
  letter-spacing: -0.02em;
}

.user-email {
  margin: 0.5rem 0 0;
  font-size: 1.1rem;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.user-email::before {
  content: '✉';
  font-size: 0.9rem;
  opacity: 0.6;
}

.sidebar-nav {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid rgba(10, 132, 255, 0.1);
  transition: all 0.3s ease;
}

.sidebar-nav:hover {
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
}

.nav-section {
  border-bottom: 1px solid #f0f0f0;
}

.nav-section:last-child {
  border-bottom: none;
}

.nav-section-title {
  padding: 1.2rem 1.5rem;
  font-size: 0.9rem;
  color: #666;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-bottom: 1px solid rgba(10, 132, 255, 0.1);
}

.nav-menu {
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-menu-item {
  display: flex;
  align-items: center;
  padding: 1.2rem 1.5rem;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  color: #4d4d4d;
  font-size: 1.15rem;
  position: relative;
  border-left: 3px solid transparent;
}

.nav-menu-item:hover {
  background: linear-gradient(90deg, rgba(10, 132, 255, 0.05) 0%, transparent 100%);
  color: var(--primary-color);
  transform: translateX(4px);
  border-left-color: rgba(10, 132, 255, 0.3);
}

.nav-menu-item.active {
  background: linear-gradient(90deg, rgba(10, 132, 255, 0.1) 0%, transparent 100%);
  color: var(--primary-color);
  font-weight: 600;
  border-left-color: var(--primary-color);
}

.nav-menu-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, var(--primary-color), #096dd9);
  border-radius: 0 2px 2px 0;
}

.nav-icon {
  width: 24px;
  margin-right: 1rem;
  text-align: center;
  font-size: 1.2rem;
  transition: transform 0.3s ease;
}

.nav-menu-item:hover .nav-icon,
.nav-menu-item.active .nav-icon {
  transform: scale(1.1);
}

.badge {
  margin-left: auto;
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: white;
  font-size: 0.75rem;
  font-weight: 600;
  padding: 0.2rem 0.6rem;
  border-radius: 12px;
  min-width: 22px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(255, 77, 79, 0.3);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

/* 右侧内容区 */
.profile-content {
  flex: 1;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid rgba(10, 132, 255, 0.1);
  transition: all 0.3s ease;
}

.profile-content:hover {
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
}

.content-section {
  padding: 3rem;
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2.5rem;
  padding-bottom: 1.5rem;
  border-bottom: 2px solid rgba(10, 132, 255, 0.1);
  position: relative;
}

.section-header::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 60px;
  height: 2px;
  background: linear-gradient(90deg, var(--primary-color), transparent);
}

.section-title {
  margin: 0;
  font-size: 2rem;
  color: #1a1a1a;
  font-weight: 700;
}

.btn-mark-all-read {
  padding: 0.75rem 1.5rem;
  background: white;
  border: 2px solid var(--primary-color);
  color: var(--primary-color);
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  white-space: nowrap;
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.15);
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-mark-all-read:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.btn-mark-all-read:active:not(:disabled) {
  transform: translateY(0);
}

.btn-mark-all-read:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  letter-spacing: -0.02em;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 24px;
  background: linear-gradient(180deg, var(--primary-color), #096dd9);
  border-radius: 2px;
}

.section-tabs {
  display: flex;
  gap: 1rem;
}

.tab-item {
  padding: 0.75rem 1.5rem;
  color: #666;
  cursor: pointer;
  font-size: 1.1rem;
  transition: color 0.3s;
}

.tab-item:hover {
  color: #0a84ff;
}

.tab-item.active {
  color: #0a84ff;
  font-weight: 500;
  border-bottom: 2px solid #0a84ff;
}

/* 表单样式 */
.account-form,
.profile-form {
  max-width: 700px;
}

.form-block {
  margin-bottom: 2.5rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid rgba(10, 132, 255, 0.1);
  transition: all 0.3s ease;
}

.form-block:hover {
  border-color: rgba(10, 132, 255, 0.2);
  box-shadow: 0 2px 12px rgba(10, 132, 255, 0.08);
}

.form-block-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0.75rem;
}

.form-label {
  font-size: 1.15rem;
  color: #1a1a1a;
  font-weight: 600;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.verified-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #52c41a;
  font-size: 1rem;
  font-weight: 600;
  background: rgba(82, 196, 26, 0.1);
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
}

.verified-badge i {
  font-size: 1.1rem;
}

.form-input-group {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.form-input {
  flex: 1;
  padding: 1.2rem 1.5rem;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 1.1rem;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: white;
  color: #1a1a1a;
}

.form-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 4px rgba(10, 132, 255, 0.1);
  transform: translateY(-1px);
}

.form-input:hover:not(:disabled) {
  border-color: rgba(10, 132, 255, 0.5);
}

.form-input.disabled {
  background: linear-gradient(135deg, #f5f5f5 0%, #fafafa 100%);
  color: #999;
  cursor: not-allowed;
  border-color: #e0e0e0;
}

.password-display {
  font-family: monospace;
  letter-spacing: 2px;
}

.btn-change {
  padding: 1.2rem 2.5rem;
  background: white;
  border: 2px solid var(--primary-color);
  color: var(--primary-color);
  border-radius: 8px;
  cursor: pointer;
  font-size: 1.1rem;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  white-space: nowrap;
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.15);
}

.btn-change:hover {
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.btn-change:active {
  transform: translateY(0);
}

.form-hint {
  margin-top: 0.75rem;
  font-size: 1rem;
  color: #666;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.form-hint::before {
  content: '💡';
  font-size: 0.9rem;
}

/* 头像上传区域 */
.avatar-upload-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.avatar-preview-large {
  position: relative;
  display: inline-block;
  width: 140px;
  height: 140px;
}

.avatar-preview-large img {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #ffffff;
  box-shadow: 0 4px 16px rgba(10, 132, 255, 0.2);
  transition: all 0.3s ease;
}

.avatar-preview-large:hover img {
  transform: scale(1.05);
  box-shadow: 0 6px 24px rgba(10, 132, 255, 0.3);
}

.avatar-actions {
  display: flex;
  gap: 1rem;
}

.btn-upload,
.btn-remove {
  padding: 1rem 2rem;
  border: 2px solid #d9d9d9;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 1.1rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.btn-upload:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  border-color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.btn-upload:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-remove:hover {
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: white;
  border-color: #ff4d4f;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.3);
}

/* 消息中心 */
.messages-container {
  min-height: 400px;
}

.empty-state {
  text-align: center;
  padding: 5rem 2rem;
  color: #666;
}

.empty-icon {
  font-size: 5rem;
  margin-bottom: 1.5rem;
  opacity: 0.4;
  background: linear-gradient(135deg, rgba(10, 132, 255, 0.1), rgba(10, 132, 255, 0.05));
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 1.5rem;
  transition: all 0.3s ease;
}

.empty-state:hover .empty-icon {
  opacity: 0.6;
  transform: scale(1.1);
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message-item {
  display: flex;
  gap: 1.5rem;
  padding: 1.5rem;
  background: linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(10, 132, 255, 0.1);
  margin-bottom: 1rem;
}

.message-item:hover {
  background: linear-gradient(135deg, #f0f2f5 0%, #fafbfc 100%);
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.1);
}

.message-item.unread {
  background: linear-gradient(135deg, #e6f7ff 0%, #f0f9ff 100%);
  border-left: 4px solid var(--primary-color);
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.15);
}

.message-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(10, 132, 255, 0.1), rgba(10, 132, 255, 0.05));
  border-radius: 50%;
  color: var(--primary-color);
  flex-shrink: 0;
  font-size: 1.3rem;
  transition: all 0.3s ease;
}

.message-item:hover .message-icon {
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  transform: scale(1.1);
}

.message-content {
  flex: 1;
}

.message-title {
  margin: 0 0 0.75rem 0;
  font-size: 1.3rem;
  color: #1a1a1a;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.message-text {
  margin: 0 0 0.75rem 0;
  font-size: 1.1rem;
  color: #4d4d4d;
  line-height: 1.6;
}

.message-time {
  font-size: 1rem;
  color: #999;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.message-time::before {
  content: '🕐';
  font-size: 0.9rem;
}

.message-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.message-unread-badge {
  width: 10px;
  height: 10px;
  background: var(--primary-color);
  border-radius: 50%;
  flex-shrink: 0;
}

.message-delete-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 4px;
  transition: all 0.2s;
  opacity: 0.6;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
}

.message-delete-btn:hover {
  color: #f56c6c;
  opacity: 1;
  background: rgba(245, 108, 108, 0.1);
}

.message-item:hover .message-delete-btn {
  opacity: 1;
}

/* 加载更多按钮 */
.load-more-container {
  display: flex;
  justify-content: center;
  padding: 2rem 0;
  margin-top: 1rem;
}

.load-more-btn {
  padding: 0.75rem 2rem;
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.2);
}

.load-more-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #096dd9, #0050b3);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.no-more-messages {
  text-align: center;
  padding: 2rem 0;
  color: #999;
  font-size: 0.9rem;
}

.no-more-messages p {
  margin: 0;
}

/* 通知设置 */
.notification-settings {
  max-width: 600px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid rgba(10, 132, 255, 0.1);
  background: linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
  border-radius: 12px;
  margin-bottom: 1rem;
  transition: all 0.3s ease;
  border: 1px solid rgba(10, 132, 255, 0.1);
}

.setting-item:hover {
  background: linear-gradient(135deg, #f0f2f5 0%, #fafbfc 100%);
  border-color: rgba(10, 132, 255, 0.2);
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.1);
}

.setting-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.setting-info h4 {
  margin: 0 0 0.5rem 0;
  font-size: 1.3rem;
  color: #1a1a1a;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.setting-info p {
  margin: 0;
  font-size: 1.05rem;
  color: #666;
  line-height: 1.5;
}

/* 开关样式 */
.switch {
  position: relative;
  display: inline-block;
  width: 44px;
  height: 24px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: 0.3s;
  border-radius: 24px;
}

.slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: 0.3s;
  border-radius: 50%;
}

.switch input:checked + .slider {
  background-color: #0a84ff;
}

.switch input:checked + .slider:before {
  transform: translateX(20px);
}

/* 表单操作按钮 */
.form-actions {
  margin-top: 2rem;
  padding-top: 1.5rem;
  border-top: 1px solid #f0f0f0;
}

.btn-primary {
  padding: 1.2rem 3rem;
  background: linear-gradient(135deg, var(--primary-color), #096dd9);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1.2rem;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
  display: flex;
  align-items: center;
  gap: 0.75rem;
  justify-content: center;
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #096dd9, #0050b3);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(10, 132, 255, 0.4);
}

.btn-primary:active:not(:disabled) {
  transform: translateY(0);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.btn-cancel {
  padding: 0.75rem 2rem;
  background: white;
  color: #333;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.3s;
}

.btn-cancel:hover {
  background: #f5f5f5;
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
  z-index: 2000;
}

.modal-content {
  background: white;
  border-radius: 16px;
  width: 90%;
  max-width: 550px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(10, 132, 255, 0.1);
  animation: modalSlideIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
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

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: 500;
}

.required {
  color: #ff4d4f;
}

.password-input-wrapper {
  position: relative;
}

.password-input-wrapper .form-input {
  padding-right: 2.5rem;
  width: 100%;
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
  color: #0a84ff;
}

.error-message {
  display: block;
  color: #ff4d4f;
  font-size: 1rem;
  margin-top: 0.5rem;
}

.help-text {
  display: block;
  color: #999;
  font-size: 1rem;
  margin-top: 0.5rem;
}

.modal-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .profile-layout {
    max-width: 100%;
    padding: 2rem 1.5rem;
    gap: 2rem;
  }

  .profile-sidebar {
    width: 260px;
  }
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
    padding: 1.5rem 1rem;
    gap: 1.5rem;
  }

  .profile-sidebar {
    width: 100%;
  }

  .user-card {
    padding: 2rem 1.5rem;
  }

  .content-section {
    padding: 2rem 1.5rem;
  }

  .section-title {
    font-size: 1.6rem;
  }

  .form-block {
    padding: 1.2rem;
  }

  .form-input-group {
    flex-direction: column;
    align-items: stretch;
    gap: 1rem;
  }

  .btn-change {
    width: 100%;
  }

  .avatar-preview-large {
    width: 100px;
    height: 100px;
  }

  .avatar-preview-large img {
    width: 100px;
    height: 100px;
  }

  .nav-links {
    gap: 1.5rem;
  }

  .nav-link {
    font-size: 1.4rem;
  }

  .search-bar input {
    width: 20rem;
  }
}

@media (max-width: 480px) {
  .navbar {
    padding: 0 1.5rem;
  }

  .nav-links {
    gap: 1rem;
  }

  .nav-link {
    font-size: 1.2rem;
  }

  .search-bar input {
    width: 15rem;
    font-size: 1.2rem;
  }

  .profile-layout {
    padding: 1rem 0.5rem;
  }

  .content-section {
    padding: 1.5rem 1rem;
  }

  .section-title {
    font-size: 1.4rem;
  }
}

/* 系统通知弹窗样式 */
.system-notification-modal {
  max-width: 600px;
}

.system-notification-content {
  padding: 10px 0;
}

.notification-text {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
  word-break: break-word;
  margin: 0 0 20px 0;
}

.notification-footer {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e0e0e0;
}

.notification-date {
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 6px;
}

.modal-header h2 {
  margin: 0;
  color: #333;
  font-size: 1.3rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 1rem 1.5rem;
  border-top: 1px solid #e0e0e0;
}
</style>
