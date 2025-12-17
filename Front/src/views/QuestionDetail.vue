<template>
  <div class="question-detail-page">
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
          <input type="text" placeholder="搜索题目、知识点、课程..." v-model="searchQuery" @keyup.enter="handleSearch">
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
      <!-- 左侧栏 -->
      <aside class="sidebar">
        <!-- 提问者信息 -->
        <div class="author-card" v-if="question && question.user">
          <div class="author-avatar-large">
            <img :src="question.user.avatar || '/default-avatar.svg'" :alt="question.user.name || '匿名用户'">
          </div>
          <div class="author-name-large">{{ question.user.name || question.user.username || '匿名用户' }}</div>
        </div>

        <!-- 热门问题 -->
        <div class="hot-questions-section">
          <h3 class="section-title">热门问题</h3>
          <div v-if="hotQuestionsLoading" class="loading-container">
            <i class="fas fa-spinner fa-spin"></i> 加载中...
          </div>
          <ul v-else-if="hotQuestions.length > 0" class="hot-questions-list">
            <li 
              v-for="hotQuestion in hotQuestions" 
              :key="hotQuestion.id"
              class="hot-question-item"
              @click="goToQuestion(hotQuestion.id)"
            >
              <div class="hot-question-title">{{ hotQuestion.title }}</div>
              <div class="hot-question-meta">
                <span><i class="fas fa-eye"></i> {{ hotQuestion.viewCount || 0 }}</span>
                <span><i class="fas fa-comments"></i> {{ hotQuestion.answerCount || 0 }}</span>
              </div>
            </li>
          </ul>
          <div v-else class="empty-state">
            <p>暂无热门问题</p>
          </div>
        </div>
      </aside>

      <!-- 中间内容区 -->
      <main class="main-content-area">
        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <i class="fas fa-spinner fa-spin"></i> 加载中...
        </div>

        <!-- 问题内容 -->
        <div v-else-if="question" class="question-content-area">
          <!-- 问题标题 -->
          <h1 class="question-title-main">{{ question.title }}</h1>
          
          <!-- 问题元信息 -->
          <div class="question-meta-main">
            <div class="question-tags" v-if="question.tags && question.tags.length > 0">
              <span v-for="tag in question.tags" :key="tag" class="tag">{{ tag }}</span>
            </div>
            <div class="question-info">
              <span><i class="fas fa-eye"></i> {{ question.viewCount || 0 }} 浏览</span>
              <span><i class="fas fa-comments"></i> {{ question.answerCount || 0 }} 回答</span>
              <span><i class="fas fa-clock"></i> {{ formatDate(question.createdAt) }}</span>
              <span v-if="question.isSolved" class="status-badge solved">已解决</span>
              <span v-else class="status-badge unsolved">未解决</span>
            </div>
          </div>

          <!-- 问题详细内容 -->
          <div class="question-body" v-html="question.content"></div>

          <!-- 回答区域 -->
          <div class="answers-section">
            <AnswerList 
              :question-id="question.id" 
              :user-info="userInfo"
              :is-question-owner="userInfo && userInfo.id === question.user?.id"
              @answer-accepted="handleAnswerAccepted"
              @answer-deleted="handleAnswerDeleted"
              @answer-updated="handleAnswerUpdated"
            />
          </div>

          <!-- 回答按钮 -->
          <div class="answer-action-section">
            <button class="btn btn-primary" @click="openAnswerModal" v-if="userInfo">
              <i class="fas fa-reply"></i> 回答问题
            </button>
            <div v-else class="login-prompt">
              <p>请先<a href="/login" @click.prevent="$router.push('/login')">登录</a>后回答问题</p>
            </div>
          </div>
        </div>

        <!-- 错误状态 -->
        <div v-else class="error-state">
          <i class="fas fa-exclamation-circle"></i>
          <p>问题不存在或加载失败</p>
          <button class="btn btn-outline" @click="$router.push('/model?page=qa')">返回问题列表</button>
        </div>
      </main>
    </div>

    <!-- 回答问题弹窗 -->
    <div v-if="showAnswerModal" class="modal-overlay" @click.self="closeAnswerModal">
      <div class="modal-content answer-modal">
        <div class="modal-header">
          <h2>回答问题</h2>
          <button class="modal-close" @click="closeAnswerModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <form @submit.prevent="submitAnswer">
            <div class="form-group">
              <label for="answer-content">您的回答 <span class="required">*</span></label>
              <div style="border: 1px solid #ccc; z-index: 100;">
                <Toolbar
                  id="answer-content-toolbar"
                  :editor="answerEditorRef"
                  :defaultConfig="answerEditorConfig.toolbarConfig || {}"
                  mode="default"
                  style="border-bottom: 1px solid #ccc;"
                />
                <Editor
                  id="answer-content-editor"
                  :defaultConfig="answerEditorConfig"
                  mode="default"
                  style="height: 300px; overflow-y: hidden;"
                  @onCreated="handleAnswerEditorCreated"
                  @onChange="handleAnswerChange"
                />
              </div>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closeAnswerModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="submittingAnswer">
                {{ submittingAnswer ? '提交中...' : '提交回答' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import AnswerList from '@/components/specific/AnswerList.vue'
import AppFooter from '@/components/AppFooter.vue'

export default {
  name: 'QuestionDetail',
  components: {
    AnswerList,
    Editor,
    Toolbar,
    AppFooter
  },
  setup() {
    const route = useRoute()
    const router = useRouter()
    
    const question = ref(null)
    const loading = ref(false)
    const hotQuestions = ref([])
    const hotQuestionsLoading = ref(false)
    const showAnswerModal = ref(false)
    const submittingAnswer = ref(false)
    const answerForm = ref({ content: '' })
    const answerEditorRef = ref(null)
    const searchQuery = ref('')
    
    // 用户信息
    const userInfo = ref(null)
    const isInstructor = ref(false)
    
    // 编辑器配置
    const answerEditorConfig = ref({
      placeholder: '请输入您的回答...',
      MENU_CONF: {
        uploadImage: {
          server: '/api/upload/image',
          fieldName: 'file',
          maxFileSize: 5 * 1024 * 1024, // 5MB
          allowedFileTypes: ['image/*'],
          onBeforeUpload(file) {
            return file
          },
          onSuccess(file, res) {
            return res.url || res.data?.url
          },
          onFailed(file, res) {
            alert('图片上传失败')
          },
          onError(file, err, res) {
            alert('图片上传出错')
          }
        }
      }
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

    // 加载问题详情
    const loadQuestion = async () => {
      const questionId = route.params.id
      if (!questionId) {
        router.push('/model?page=qa')
        return
      }

      loading.value = true
      try {
        const userId = userInfo.value?.id
        const headers = userId ? { 'X-User-Id': userId.toString() } : {}
        
        const response = await fetch(`/api/qa/questions/${questionId}`, { headers })
        const data = await response.json()
        
        if (data.success) {
          question.value = data.data
        } else {
          console.error('获取问题详情失败:', data.message)
          question.value = null
        }
      } catch (error) {
        console.error('获取问题详情错误:', error)
        question.value = null
      } finally {
        loading.value = false
      }
    }

    // 加载热门问题
    const loadHotQuestions = async () => {
      hotQuestionsLoading.value = true
      try {
        const response = await fetch('/api/qa/questions?type=hot&page=0&size=10')
        const data = await response.json()
        
        if (data.success) {
          // 过滤掉当前问题
          const currentQuestionId = route.params.id
          hotQuestions.value = (data.data || []).filter(q => q.id != currentQuestionId).slice(0, 8)
        } else {
          hotQuestions.value = []
        }
      } catch (error) {
        console.error('加载热门问题错误:', error)
        hotQuestions.value = []
      } finally {
        hotQuestionsLoading.value = false
      }
    }

    // 格式化日期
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

    // 跳转到问题
    const goToQuestion = (questionId) => {
      router.push(`/question/${questionId}`)
    }

    // 打开回答弹窗
    const openAnswerModal = () => {
      if (!userInfo.value) {
        router.push('/login')
        return
      }
      showAnswerModal.value = true
    }

    // 关闭回答弹窗
    const closeAnswerModal = () => {
      showAnswerModal.value = false
      answerForm.value.content = ''
      if (answerEditorRef.value) {
        answerEditorRef.value.setHtml('')
      }
    }

    // 编辑器创建
    const handleAnswerEditorCreated = (editor) => {
      answerEditorRef.value = editor
    }

    // 编辑器内容变化
    const handleAnswerChange = (editor) => {
      answerForm.value.content = editor.getHtml()
    }

    // 提交回答
    const submitAnswer = async () => {
      if (!userInfo.value || !userInfo.value.id) {
        alert('请先登录')
        return
      }

      if (!answerForm.value.content || !answerForm.value.content.trim()) {
        alert('请填写回答内容')
        return
      }

      submittingAnswer.value = true

      try {
        const questionId = route.params.id
        const userId = userInfo.value.id

        const response = await fetch('/api/qa/answers', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-User-Id': userId.toString()
          },
          body: JSON.stringify({
            questionId: questionId,
            userId: userId,
            content: answerForm.value.content.trim()
          })
        })

        const data = await response.json()

        if (data.success) {
          alert('回答提交成功！')
          closeAnswerModal()
          // 重新加载问题详情和回答列表
          await loadQuestion()
          // AnswerList组件会自动重新加载
        } else {
          alert(data.message || '提交回答失败')
        }
      } catch (error) {
        console.error('提交回答错误:', error)
        alert('提交回答时出现错误，请稍后重试')
      } finally {
        submittingAnswer.value = false
      }
    }

    // 处理回答被采纳
    const handleAnswerAccepted = async () => {
      await loadQuestion()
    }

    // 处理回答被删除
    const handleAnswerDeleted = async () => {
      await loadQuestion()
    }

    // 处理回答被更新
    const handleAnswerUpdated = async () => {
      await loadQuestion()
    }

    // 搜索
    const handleSearch = () => {
      if (searchQuery.value.trim()) {
        router.push(`/model?page=qa&search=${encodeURIComponent(searchQuery.value.trim())}`)
      }
    }

    // 跳转到个人中心
    const goToProfile = () => {
      router.push('/profile')
    }

    // 退出登录
    const logout = () => {
      localStorage.removeItem('userInfo')
      localStorage.removeItem('user')
      userInfo.value = null
      router.push('/model')
    }

    // 组件挂载
    onMounted(() => {
      loadUserInfo()
      loadQuestion()
      loadHotQuestions()
    })

    return {
      question,
      loading,
      hotQuestions,
      hotQuestionsLoading,
      showAnswerModal,
      submittingAnswer,
      answerForm,
      answerEditorRef,
      answerEditorConfig,
      searchQuery,
      userInfo,
      isInstructor,
      formatDate,
      goToQuestion,
      openAnswerModal,
      closeAnswerModal,
      handleAnswerEditorCreated,
      handleAnswerChange,
      submitAnswer,
      handleAnswerAccepted,
      handleAnswerDeleted,
      handleAnswerUpdated,
      handleSearch,
      goToProfile,
      logout
    }
  }
}
</script>

<style scoped>
.question-detail-page {
  min-height: 100vh;
  background: #f5f5f7;
}

/* 导航栏样式 - 复用model.vue的样式 */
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
  max-width: 1400px;
  margin: 0 auto;
  padding: 2rem;
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 2rem;
}

/* 左侧栏 */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.author-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.author-avatar-large {
  width: 80px;
  height: 80px;
  margin: 0 auto 1rem;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #f0f0f0;
}

.author-avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.author-name-large {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.hot-questions-section {
  background: #ffffff;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 1rem 0;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #f0f0f0;
}

.hot-questions-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.hot-question-item {
  padding: 1rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid #f0f0f0;
}

.hot-question-item:hover {
  background: #f8f9fa;
  border-color: #0071e3;
  transform: translateX(4px);
}

.hot-question-title {
  font-size: 14px;
  color: #1a1a1a;
  margin-bottom: 0.5rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hot-question-meta {
  display: flex;
  gap: 1rem;
  font-size: 12px;
  color: #666;
}

.hot-question-meta i {
  margin-right: 4px;
}

/* 主内容区 */
.main-content-area {
  background: #ffffff;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.loading-container,
.error-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #666;
}

.error-state i {
  font-size: 48px;
  color: #dc3545;
  margin-bottom: 1rem;
}

.question-title-main {
  font-size: 28px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 1.5rem 0;
  line-height: 1.4;
}

.question-meta-main {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #e1e4e8;
}

.question-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.tag {
  display: inline-block;
  padding: 4px 12px;
  background: #f0f7ff;
  color: #0071e3;
  border-radius: 16px;
  font-size: 13px;
}

.question-info {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  font-size: 14px;
  color: #666;
}

.question-info i {
  margin-right: 4px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
}

.status-badge.solved {
  background: #d4edda;
  color: #155724;
}

.status-badge.unsolved {
  background: #fff3cd;
  color: #856404;
}

.question-body {
  margin-bottom: 3rem;
  line-height: 1.8;
  color: #1a1a1a;
  font-size: 15px;
}

.question-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 1rem 0;
}

.answers-section {
  margin-bottom: 2rem;
}

.answer-action-section {
  padding-top: 2rem;
  border-top: 1px solid #e1e4e8;
}

.login-prompt {
  text-align: center;
  padding: 1rem;
  color: #666;
}

.login-prompt a {
  color: #0071e3;
  text-decoration: none;
}

.login-prompt a:hover {
  text-decoration: underline;
}

/* 弹窗样式 */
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
  background: #ffffff;
  border-radius: 12px;
  max-width: 800px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #e1e4e8;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.modal-close:hover {
  background: #f5f5f7;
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
  font-weight: 500;
  color: #1a1a1a;
}

.required {
  color: #dc3545;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding: 1.5rem;
  border-top: 1px solid #e1e4e8;
}

.empty-state {
  text-align: center;
  padding: 2rem;
  color: #999;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }

  .sidebar {
    order: 2;
  }

  .main-content-area {
    order: 1;
  }
}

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

  .question-title-main {
    font-size: 22px;
  }
}
</style>

