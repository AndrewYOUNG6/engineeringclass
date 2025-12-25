<template>
  <div class="resource-detail-page">
    <!-- 导航栏 -->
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
        <li><router-link to="/model?page=home" class="nav-link">首页</router-link></li>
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
          <input type="text" placeholder="搜索资源、知识点..." v-model="searchQuery" @keyup.enter="handleSearch">
        </div>
        
        <!-- 用户面板 -->
        <div class="user-panel" v-if="userInfo && userInfo.name">
          <div class="user-info" @click="goToProfile" style="cursor: pointer;">
            <img :src="userInfo.avatar || '/default-avatar.svg'" :alt="userInfo.name" class="user-avatar">
            <span class="user-name">{{ userInfo.name }}</span>
            <button class="logout-btn" @click.stop="logout">
              <i class="fas fa-sign-out-alt"></i>
              退出
            </button>
          </div>
        </div>
        
        <!-- 登录/注册按钮 -->
        <div class="auth-buttons" v-else>
          <button class="btn btn-outline" @click="$router.push('/login')">登录</button>
          <button class="btn btn-primary" @click="$router.push('/register')">注册</button>
        </div>
      </div>
    </nav>

    <!-- 主内容区域 -->
    <div class="content-wrapper">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner">
          <i class="fas fa-spinner fa-spin"></i>
        </div>
        <p>加载中...</p>
      </div>

      <!-- 资源详情内容 -->
      <div v-else-if="resource" class="resource-detail-container">
        <!-- 返回按钮 -->
        <div class="back-button">
          <button class="btn-back" @click="goBack">
            <i class="fas fa-arrow-left"></i> 返回
          </button>
        </div>

        <!-- 资源标题 -->
        <div class="resource-header">
          <h1 class="resource-title">{{ resource.title }}</h1>
          <div class="resource-meta-info">
            <span class="meta-item">
              <i class="fas fa-book"></i> {{ resource.subject }}
            </span>
            <span v-if="resource.chapter" class="meta-item">
              <i class="fas fa-bookmark"></i> {{ resource.chapter }}
            </span>
            <span class="meta-item" :class="'difficulty-' + getDifficultyClass(resource.difficulty)" v-if="resource.difficulty">
              <i class="fas fa-signal"></i> {{ resource.difficulty }}
            </span>
            <span class="meta-item" v-if="resource.fileSize">
              <i class="fas fa-file"></i> {{ formatFileSize(resource.fileSize) }}
            </span>
            <span class="meta-item" v-if="resource.duration">
              <i class="far fa-clock"></i> {{ formatDuration(resource.duration) }}
            </span>
          </div>
        </div>

        <!-- 资源内容区域 -->
        <div class="resource-content">
          <!-- 描述 -->
          <div v-if="resource.description" class="resource-description">
            <h3>资源描述</h3>
            <p>{{ resource.description }}</p>
          </div>
          
          <!-- 标签 -->
          <div v-if="resource.tags && resource.tags.length > 0" class="resource-tags">
            <span class="tags-label">标签：</span>
            <span v-for="tag in resource.tags" :key="tag" class="tag-item">
              <i class="fas fa-tag"></i> {{ tag }}
            </span>
          </div>
          
          <!-- 视频预览 -->
          <div v-if="resource.type === 'video' && resource.url" class="resource-video">
            <h3>视频内容</h3>
            <video 
              :src="getResourceFileUrl(resource.url)" 
              controls 
              class="detail-video"
              preload="metadata"
              @error="handleVideoError"
            >
              您的浏览器不支持视频播放。
            </video>
          </div>
          
          <!-- 图片预览 -->
          <div v-if="resource.type === 'image' && resource.url" class="resource-image">
            <h3>图片内容</h3>
            <img :src="getResourceFileUrl(resource.url)" :alt="resource.title" @error="handleImageError" />
          </div>
          
          <!-- 文本内容 -->
          <div v-if="resource.resourceMode === 'TEXT' && resource.content" class="resource-text-content">
            <h3>内容详情</h3>
            <div class="text-content-body" v-html="resource.content"></div>
          </div>
          
          <!-- 文档提示 -->
          <div v-if="resource.type === 'document' && resource.url" class="resource-document">
            <div class="document-info">
              <i class="fas fa-file-alt"></i>
              <p>文档文件，请点击下方按钮查看或下载</p>
            </div>
          </div>
          
          <!-- 操作按钮（右下角固定） -->
          <div class="resource-actions-fixed" v-if="resource.url">
            <button class="btn-action-fixed btn-download" @click="downloadResource">
              <i class="fas fa-download"></i> 下载
            </button>
            <a 
              :href="getResourceFileUrl(resource.url)" 
              target="_blank" 
              class="btn-action-fixed btn-open"
              @click="recordResourceView"
            >
              <i class="fas fa-external-link-alt"></i> 新窗口
            </a>
          </div>
          
          <!-- 统计信息 -->
          <div class="resource-stats">
            <span class="stat-item">
              <i class="far fa-eye"></i> {{ resource.viewCount || 0 }} 次浏览
            </span>
            <span class="stat-item">
              <i class="fas fa-download"></i> {{ resource.downloadCount || 0 }} 次下载
            </span>
            <span class="stat-item" v-if="resource.createdAt">
              <i class="far fa-calendar"></i> {{ formatDate(resource.createdAt) }}
            </span>
            <span class="stat-item" v-if="resource.createdBy">
              <i class="fas fa-user"></i> 发布者：{{ getCreatorName(resource) }}
            </span>
          </div>
        </div>
        
        <!-- 评论区 -->
        <div class="comments-section">
          <ResourceCommentList
            :resource-id="resource.id"
            :user-info="userInfo"
            :is-resource-owner="isResourceOwner"
            :resource-creator-id="resourceCreatorId"
            @comment-added="handleCommentAdded"
            @comment-deleted="handleCommentDeleted"
          />
        </div>
      </div>

      <!-- 错误状态 -->
      <div v-else class="error-state">
        <i class="fas fa-exclamation-circle"></i>
        <p>资源不存在或加载失败</p>
        <button class="btn btn-outline" @click="goBack">返回资源列表</button>
      </div>
    </div>

    <!-- 页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import apiClient from '../api/request'
import AppFooter from '@/components/AppFooter.vue'
import ResourceCommentList from '@/components/specific/ResourceCommentList.vue'

export default {
  name: 'ResourceDetail',
  components: {
    AppFooter,
    ResourceCommentList
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const resource = ref(null)
    const loading = ref(false)
    const searchQuery = ref('')
    const userInfo = ref(null)
    const isInstructor = ref(false)
    
    // 判断是否为资源发布者
    const isResourceOwner = computed(() => {
      if (!userInfo.value || !resource.value) return false
      const userId = userInfo.value.id
      const createdById = resource.value.createdById || 
                         (resource.value.createdBy && (typeof resource.value.createdBy === 'object' ? resource.value.createdBy.id : resource.value.createdBy))
      return userId === createdById
    })
    
    // 获取资源发布者ID
    const resourceCreatorId = computed(() => {
      if (!resource.value) return null
      return resource.value.createdById || 
             (resource.value.createdBy && (typeof resource.value.createdBy === 'object' ? resource.value.createdBy.id : resource.value.createdBy))
    })

    // 加载用户信息
    const loadUserInfo = () => {
      try {
        const userInfoStr = localStorage.getItem('userInfo') || localStorage.getItem('user')
        if (userInfoStr) {
          userInfo.value = JSON.parse(userInfoStr)
          const userRole = userInfo.value.role ? String(userInfo.value.role).toUpperCase() : ''
          isInstructor.value = ['TEACHER', 'INSTRUCTOR', 'ADMIN'].includes(userRole)
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
    }

    // 获取资源详情
    const loadResource = async () => {
      const resourceId = route.params.id
      if (!resourceId) {
        router.push('/model?page=learning-resources')
        return
      }

      loading.value = true
      try {
        const response = await apiClient.get(`/api/resources/${resourceId}`)
        if (response.data.success) {
          resource.value = response.data.data
          // 记录浏览量
          recordResourceView()
        } else {
          console.error('加载资源失败:', response.data.message)
          resource.value = null
        }
      } catch (error) {
        console.error('加载资源失败:', error)
        resource.value = null
      } finally {
        loading.value = false
      }
    }

    // 记录浏览量
    const recordResourceView = async () => {
      if (!resource.value || !resource.value.id) return
      try {
        // 调用接口会自动增加浏览量
        await apiClient.get(`/api/resources/${resource.value.id}`)
      } catch (error) {
        console.error('记录浏览失败:', error)
      }
    }

    // 下载资源
    const downloadResource = async () => {
      if (!resource.value || !resource.value.url) {
        alert('资源文件不存在')
        return
      }
      
      try {
        // 增加下载次数统计
        await apiClient.post(`/api/resources/${resource.value.id}/download`)
        
        const link = document.createElement('a')
        link.href = getResourceFileUrl(resource.value.url)
        link.download = resource.value.fileName || resource.value.title
        link.target = '_blank'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
      } catch (error) {
        console.error('下载失败:', error)
        // 即使API失败，也尝试直接下载
        window.open(getResourceFileUrl(resource.value.url), '_blank')
      }
    }

    // 工具函数
    const getResourceFileUrl = (url) => {
      if (!url) return '#'
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
      }
      if (url.startsWith('/api/files/')) {
        return url
      }
      return `/api/files/${url}`
    }

    const formatFileSize = (bytes) => {
      if (!bytes || bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }

    const formatDuration = (minutes) => {
      if (!minutes) return ''
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      if (hours > 0) {
        return `${hours}小时${mins}分钟`
      }
      return `${mins}分钟`
    }

    const formatDate = (dateString) => {
      if (!dateString) return '未知时间'
      try {
        const date = new Date(dateString)
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: 'long',
          day: 'numeric',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (e) {
        return dateString
      }
    }

    const getDifficultyClass = (difficulty) => {
      if (difficulty === '初级') return 'easy'
      if (difficulty === '中级') return 'medium'
      if (difficulty === '高级') return 'hard'
      return 'easy'
    }

    const getCreatorName = (resource) => {
      if (resource.createdBy) {
        if (typeof resource.createdBy === 'object') {
          return resource.createdBy.name || resource.createdBy.username || '未知'
        }
        return resource.createdBy
      }
      return '未知'
    }

    const handleVideoError = (e) => {
      console.error('视频加载失败:', e)
    }

    const handleImageError = (e) => {
      console.error('图片加载失败:', e)
      if (e.target) {
        e.target.src = '/default-avatar.svg'
      }
    }

    const goBack = () => {
      router.push('/model?page=learning-resources')
    }

    const handleSearch = () => {
      if (searchQuery.value.trim()) {
        router.push(`/model?page=learning-resources&search=${encodeURIComponent(searchQuery.value.trim())}`)
      }
    }

    const goToProfile = () => {
      router.push('/profile')
    }

    const logout = () => {
      localStorage.removeItem('userInfo')
      localStorage.removeItem('user')
      userInfo.value = null
      router.push('/model')
    }
    
    // 处理评论添加
    const handleCommentAdded = () => {
      // 可以在这里添加一些逻辑，比如更新评论数等
      console.log('评论已添加')
    }
    
    // 处理评论删除
    const handleCommentDeleted = (commentId) => {
      // 可以在这里添加一些逻辑
      console.log('评论已删除:', commentId)
    }

    // 组件挂载
    onMounted(() => {
      loadUserInfo()
      loadResource()
    })

    return {
      resource,
      loading,
      searchQuery,
      userInfo,
      isInstructor,
      loadResource,
      downloadResource,
      recordResourceView,
      getResourceFileUrl,
      formatFileSize,
      formatDuration,
      formatDate,
      getDifficultyClass,
      getCreatorName,
      handleVideoError,
      handleImageError,
      goBack,
      handleSearch,
      goToProfile,
      logout,
      isResourceOwner,
      resourceCreatorId,
      handleCommentAdded,
      handleCommentDeleted
    }
  }
}
</script>

<style scoped>
.resource-detail-page {
  min-height: 100vh;
  background: #f6f8fa;
}

/* 导航栏样式 - 复用 QuestionDetail 的样式 */
.navbar {
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: #1a1a1a;
  font-size: 20px;
  font-weight: 600;
}

.logo-icon {
  width: 48px;
  height: 48px;
}

.nav-links {
  display: flex;
  list-style: none;
  gap: 2rem;
  margin: 0;
  padding: 0;
}

.nav-link {
  color: #666;
  text-decoration: none;
  font-size: 15px;
  transition: color 0.2s;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: #0071e3;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.search-bar {
  display: flex;
  align-items: center;
  background: #f5f5f7;
  border-radius: 20px;
  padding: 8px 15px;
  gap: 10px;
}

.search-bar input {
  border: none;
  background: transparent;
  outline: none;
  width: 200px;
  font-size: 14px;
}

.user-panel {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name {
  font-size: 14px;
  color: #333;
}

.logout-btn {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  font-size: 14px;
  transition: background 0.2s;
}

.logout-btn:hover {
  background: #f5f5f7;
}

.auth-buttons {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-primary {
  background: #0071e3;
  color: white;
}

.btn-primary:hover {
  background: #0077ed;
}

.btn-outline {
  background: transparent;
  color: #0071e3;
  border: 1px solid #0071e3;
}

.btn-outline:hover {
  background: #f0f7ff;
}

/* 内容区域 */
.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  padding-bottom: 5rem; /* 为固定按钮留出空间 */
}

.loading-container,
.error-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #666;
}

.loading-spinner {
  font-size: 48px;
  margin-bottom: 1rem;
  color: #0071e3;
}

.error-state i {
  font-size: 48px;
  color: #dc3545;
  margin-bottom: 1rem;
}

.resource-detail-container {
  background: white;
  border-radius: 16px;
  padding: 2.5rem 3rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  margin-bottom: 2rem;
  position: relative;
  border: 1px solid #e8e8e8;
}

.back-button {
  margin-bottom: 1.25rem;
}

.btn-back {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-back:hover {
  background: #f5f5f7;
  color: #0071e3;
}

.resource-header {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #e8e8e8;
}

.resource-title {
  font-size: 30px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 1rem 0;
  line-height: 1.4;
  letter-spacing: -0.3px;
}

.resource-meta-info {
  display: flex;
  flex-wrap: wrap;
  gap: 1.25rem;
  font-size: 13px;
  color: #666;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.meta-item i {
  color: #999;
}

.meta-item.difficulty-easy {
  color: #52c41a;
}

.meta-item.difficulty-medium {
  color: #faad14;
}

.meta-item.difficulty-hard {
  color: #f5222d;
}

.resource-content {
  line-height: 1.8;
}

.resource-content h3 {
  font-size: 17px;
  font-weight: 600;
  color: #24292f;
  margin: 1.75rem 0 0.875rem 0;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #e8e8e8;
  position: relative;
}

.resource-content h3::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 50px;
  height: 2px;
  background: #0071e3;
  border-radius: 2px;
}

.resource-description {
  margin-bottom: 1.5rem;
  padding: 1.25rem 1.5rem;
  background: #f6f8fa;
  border-radius: 10px;
  border-left: 3px solid #0071e3;
}

.resource-description h3 {
  margin-top: 0;
  margin-bottom: 0.75rem;
}

.resource-description p {
  color: #555;
  font-size: 14px;
  line-height: 1.75;
  margin: 0;
}

.resource-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  padding: 0.875rem 1.125rem;
  background: #f6f8fa;
  border-radius: 10px;
  border: 1px solid #e8e8e8;
}

.tags-label {
  font-weight: 500;
  color: #666;
}

.tag-item {
  padding: 0.35rem 0.75rem;
  background: #ffffff;
  border: 1px solid #d0d7de;
  border-radius: 16px;
  font-size: 12px;
  color: #656d76;
  font-weight: 500;
  transition: all 0.2s;
}

.tag-item:hover {
  background: #f6f8fa;
  border-color: #0071e3;
  color: #0071e3;
}

.tag-item i {
  margin-right: 4px;
}

.resource-video,
.resource-image {
  margin: 1.5rem 0;
  text-align: center;
}

.detail-video {
  max-width: 100%;
  height: auto;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.resource-image img {
  max-width: 100%;
  height: auto;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.resource-text-content {
  margin: 1.5rem 0;
}

.text-content-body {
  padding: 1.5rem;
  background: #fafbfc;
  border-radius: 10px;
  line-height: 1.8;
  color: #24292f;
  border: 1px solid #e8e8e8;
}

.text-content-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 1rem 0;
}

.resource-document {
  margin: 1.5rem 0;
  text-align: center;
  padding: 2rem;
  background: #f6f8fa;
  border-radius: 10px;
  border: 1px solid #e8e8e8;
}

.document-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.document-info i {
  font-size: 48px;
  color: #999;
}

.document-info p {
  color: #666;
  font-size: 15px;
}

/* 右下角固定按钮 */
.resource-actions-fixed {
  position: fixed;
  bottom: 1.5rem;
  right: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.625rem;
  z-index: 100;
}

.btn-action-fixed {
  padding: 0.5rem 0.875rem;
  font-size: 12px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  text-decoration: none;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.12);
  white-space: nowrap;
  font-weight: 500;
}

.btn-action-fixed i {
  font-size: 11px;
}

.btn-download {
  background: #0071e3;
  color: white;
}

.btn-download:hover {
  background: #005bb5;
  box-shadow: 0 4px 10px rgba(0, 113, 227, 0.25);
  transform: translateY(-1px);
}

.btn-open {
  background: white;
  color: #656d76;
  border: 1px solid #d0d7de;
}

.btn-open:hover {
  background: #f6f8fa;
  border-color: #0071e3;
  color: #0071e3;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  transform: translateY(-1px);
}

.comments-section {
  margin-top: 2rem;
  padding-top: 1.75rem;
  border-top: 1px solid #e8e8e8;
}

.resource-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  padding-top: 1.5rem;
  margin-top: 1.5rem;
  border-top: 1px solid #e8e8e8;
  color: #656d76;
  font-size: 13px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.stat-item i {
  color: #999;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar {
    flex-wrap: wrap;
    height: auto;
    padding: 1rem;
  }

  .nav-links {
    order: 3;
    width: 100%;
    margin-top: 1rem;
    flex-wrap: wrap;
    gap: 1rem;
  }

  .content-wrapper {
    padding: 1rem;
  }

  .resource-title {
    font-size: 22px;
  }

  .resource-meta-info {
    flex-direction: column;
    gap: 0.75rem;
  }

  .resource-actions-fixed {
    bottom: 1rem;
    right: 1rem;
  }
  
  .btn-action-fixed {
    padding: 0.45rem 0.85rem;
    font-size: 11px;
  }
}
</style>

