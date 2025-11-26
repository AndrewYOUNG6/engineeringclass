<template>
  <div class="feedback-management">
    <div class="page-header">
      <h2>意见反馈管理</h2>
      <p>处理用户反馈，查看系统问题和改进建议</p>
    </div>

    <div class="management-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon total"></div>
          <div class="stat-info">
            <h3>{{ feedbackStats.total || 0 }}</h3>
            <p>总反馈数</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon pending"></div>
          <div class="stat-info">
            <h3>{{ feedbackStats.pending || 0 }}</h3>
            <p>待处理</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon resolved"></div>
          <div class="stat-info">
            <h3>{{ feedbackStats.resolved || 0 }}</h3>
            <p>已解决</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon bug"></div>
          <div class="stat-info">
            <h3>{{ feedbackStats.bugReports || 0 }}</h3>
            <p>Bug报告</p>
          </div>
        </div>
      </div>

      <!-- 搜索和操作栏 -->
      <div class="action-bar">
        <div class="search-section">
          <input 
            v-model="searchQuery" 
            type="text" 
            placeholder="搜索反馈内容或用户信息"
            class="search-input"
            @keyup.enter="searchFeedbacks"
          />
          <button @click="searchFeedbacks" class="btn-search">搜索</button>
        </div>
        <div class="filter-section">
          <select v-model="typeFilter" class="filter-select">
            <option value="">全部类型</option>
            <option value="BUG">Bug报告</option>
            <option value="FEATURE">功能建议</option>
            <option value="IMPROVEMENT">改进建议</option>
            <option value="OTHER">其他</option>
          </select>
          <select v-model="statusFilter" class="filter-select">
            <option value="">全部状态</option>
            <option value="PENDING">待处理</option>
            <option value="IN_PROGRESS">处理中</option>
            <option value="RESOLVED">已解决</option>
            <option value="CLOSED">已关闭</option>
          </select>
          <select v-model="priorityFilter" class="filter-select">
            <option value="">全部优先级</option>
            <option value="HIGH">高</option>
            <option value="MEDIUM">中</option>
            <option value="LOW">低</option>
          </select>
          <button @click="refreshData" class="btn-refresh">刷新数据</button>
        </div>
      </div>

      <!-- 反馈列表 -->
      <div class="feedback-list">
        <div 
          v-for="feedback in feedbackList" 
          :key="feedback.id"
          :class="['feedback-item', feedback.priority && feedback.priority.toLowerCase() || '']"
        >
          <div class="feedback-header">
            <div class="feedback-info">
              <span class="feedback-id">#{{ feedback.id }}</span>
              <span :class="['type-badge', feedback.type && feedback.type.toLowerCase() || '']">
                {{ formatType(feedback.type) }}
              </span>
              <span :class="['priority-badge', feedback.priority && feedback.priority.toLowerCase() || '']">
                {{ formatPriority(feedback.priority) }}
              </span>
              <span :class="['status-badge', feedback.status && feedback.status.toLowerCase() || '']">
                {{ formatStatus(feedback.status) }}
              </span>
            </div>
            <div class="feedback-meta">
              <span class="user-info">{{ feedback.userName || '匿名用户' }}</span>
              <span class="feedback-time">{{ formatDate(feedback.createdAt) }}</span>
            </div>
          </div>

          <div class="feedback-content">
            <h4 class="feedback-title">{{ feedback.title }}</h4>
            <p class="feedback-description">{{ feedback.content }}</p>
            <div v-if="feedback.reply" class="feedback-reply">
              <div class="reply-header">
                <span class="reply-label">管理员回复：</span>
                <span class="reply-time">{{ formatDate(feedback.replyTime) }}</span>
              </div>
              <p class="reply-content">{{ feedback.reply }}</p>
            </div>
          </div>

          <div class="feedback-actions">
            <button 
              @click="viewFeedback(feedback)" 
              class="btn-view"
            >
              查看详情
            </button>
            <button 
              @click="replyFeedback(feedback)" 
              class="btn-reply"
              :disabled="feedback.status === 'RESOLVED' || feedback.status === 'CLOSED'"
            >
              回复
            </button>
            <button 
              @click="updateStatus(feedback, 'IN_PROGRESS')" 
              class="btn-progress"
              v-if="feedback.status === 'PENDING'"
            >
              开始处理
            </button>
            <button 
              @click="updateStatus(feedback, 'RESOLVED')" 
              class="btn-resolve"
              v-if="feedback.status === 'IN_PROGRESS'"
            >
              标记解决
            </button>
            <button 
              @click="updateStatus(feedback, 'CLOSED')" 
              class="btn-close"
              v-if="feedback.status !== 'CLOSED'"
            >
              关闭
            </button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <button 
          @click="changePage(currentPage - 1)" 
          :disabled="currentPage <= 1"
          class="page-btn"
        >
          上一页
        </button>
        <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
        <button 
          @click="changePage(currentPage + 1)" 
          :disabled="currentPage >= totalPages"
          class="page-btn"
        >
          下一页
        </button>
      </div>
    </div>

    <!-- 回复对话框 -->
    <div v-if="showReplyDialog" class="dialog-overlay" @click="closeReplyDialog">
      <div class="dialog-content" @click.stop>
        <div class="dialog-header">
          <h3>回复反馈</h3>
          <button @click="closeReplyDialog" class="btn-close">×</button>
        </div>
        <div class="dialog-body">
          <div class="feedback-preview">
            <h4>{{ currentFeedback.title }}</h4>
            <p>{{ currentFeedback.content }}</p>
          </div>
          <div class="reply-form">
            <label>回复内容：</label>
            <textarea 
              v-model="replyContent" 
              placeholder="请输入回复内容..."
              rows="4"
              class="reply-textarea"
            ></textarea>
          </div>
        </div>
        <div class="dialog-footer">
          <button @click="closeReplyDialog" class="btn-cancel">取消</button>
          <button @click="submitReply" class="btn-submit">发送回复</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'FeedbackManagement',
  data() {
    return {
      // 定时器
      refreshTimer: null,
      refreshInterval: 30000, // 30秒刷新一次
      feedbackStats: {
        total: 0,
        pending: 0,
        resolved: 0,
        bugReports: 0
      },
      feedbackList: [],
      searchQuery: '',
      typeFilter: '',
      statusFilter: '',
      priorityFilter: '',
      currentPage: 1,
      pageSize: 10,
      totalPages: 1,
      totalItems: 0,
      showReplyDialog: false,
      currentFeedback: {},
      replyContent: ''
    }
  },
  mounted() {
    this.loadFeedbackStats();
    this.loadFeedbacks();
    // 启动定时刷新
    this.startAutoRefresh();
  },
  beforeDestroy() {
    // 清理定时器
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
    }
  },
  methods: {
    // 启动自动刷新
    startAutoRefresh() {
      // 清理现有定时器
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer);
      }
      
      // 设置新的定时器
      this.refreshTimer = setInterval(() => {
        this.loadFeedbackStats();
        this.loadFeedbacks();
      }, this.refreshInterval);
    },
    
    // 手动刷新数据
    refreshData() {
      if (this.$message && typeof this.$message === 'object' && typeof this.$message.info === 'function') {
        this.$message.info('正在刷新数据...');
      } else {
        console.log('正在刷新数据...');
      }
      this.loadFeedbackStats();
      this.loadFeedbacks();
    },
    
    // 加载反馈统计数据
    async loadFeedbackStats() {
      try {
        const response = await apiClient.get('/api/feedback/stats');
        const result = response.data;
        if (result.success) {
          this.feedbackStats = {
            total: result.data.totalFeedback || 0,
            pending: result.data.pendingFeedback || 0,
            resolved: result.data.processedFeedback || 0,
            bugReports: result.data.satisfactionRate || 0
          };
        } else {
          console.error('获取反馈统计失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取反馈统计失败: ' + (result?.message || '未知错误'));
          }
        }
      } catch (error) {
        console.error('获取反馈统计失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取反馈统计失败，请稍后重试');
        }
      }
    },

    // 加载反馈列表
  async loadFeedbacks() {
    try {
      this.loading = true;
      // 构建查询参数
      const params = new URLSearchParams();
      if (this.searchQuery) params.append('search', this.searchQuery);
      if (this.typeFilter) params.append('type', this.typeFilter);
      if (this.statusFilter) params.append('status', this.statusFilter);
      if (this.priorityFilter) params.append('priority', this.priorityFilter);
      params.append('page', this.currentPage - 1);
      params.append('size', this.pageSize);

      const response = await apiClient.get(`/api/feedback?${params.toString()}`);
      const result = response.data;
      
      if (result.success) {
        // 处理返回的反馈数据
        this.feedbackList = (result.data.content || []).map(feedback => ({
          id: feedback.id,
          title: feedback.title,
          content: feedback.content,
          type: feedback.type,
          status: feedback.status,
          priority: feedback.priority || 'normal',
          userName: feedback.userName || feedback.user?.username || '匿名用户',
          userEmail: feedback.userEmail || feedback.user?.email,
          createdAt: feedback.createdAt,
          updatedAt: feedback.updatedAt,
          reply: feedback.reply || null,
          replyAt: feedback.replyAt || null,
          replyBy: feedback.replyBy || null,
          rating: feedback.rating || null
        }));
        
        this.totalItems = result.data.totalElements;
        this.totalPages = result.data.totalPages;
      } else {
        console.error('获取反馈列表失败:', result.message);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取反馈列表失败: ' + result.message);
        }
      }
    } catch (error) {
      console.error('获取反馈列表失败:', error);
      if (this.$message && typeof this.$message.error === 'function') {
        this.$message.error('获取反馈列表失败: ' + (error.response?.data?.message || error.message || '未知错误'));
      }
    } finally {
      this.loading = false;
    }
  },

    // 搜索反馈
    searchFeedbacks() {
      this.currentPage = 1
      this.loadFeedbacks()
    },

    // 切换页面
    changePage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.currentPage = page
        this.loadFeedbacks()
      }
    },

    // 查看反馈详情
    viewFeedback(feedback) {
      console.log('查看反馈详情:', feedback)
      this.$message({
        message: `查看反馈详情: ${feedback.title}`,
        type: 'info'
      })
    },

    // 打开回复对话框
    replyFeedback(feedback) {
      this.currentFeedback = feedback
      this.replyContent = feedback.reply || ''
      this.showReplyDialog = true
    },

    // 关闭回复对话框
    closeReplyDialog() {
      this.showReplyDialog = false
      this.currentFeedback = {}
      this.replyContent = ''
    },

    // 提交回复
    async submitReply() {
      if (!this.replyContent || !this.replyContent.trim()) {
        this.$message.warning('请输入回复内容');
        return;
      }

      try {
        const response = await apiClient.put(`/api/feedback/${this.currentFeedback.id}/reply`, {
          reply: this.replyContent.trim(),
          status: 'resolved'
        });
        
        const result = response.data;
        
        if (result.success) {
          this.$message.success('回复成功');
          this.closeReplyDialog();
          // 刷新列表
          await this.loadFeedbacks();
          this.loadFeedbackStats();
        } else {
          console.error('回复反馈失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('回复反馈失败: ' + (result?.message || '未知错误'));
          }
        }
      } catch (error) {
        console.error('回复反馈失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('回复反馈失败: ' + (error.response?.data?.message || error.message || '未知错误'));
        }
      }
    },

    // 更新反馈状态
    async updateStatus(feedback, newStatus) {
      try {
        const response = await apiClient.put(`/api/feedback/${feedback.id}/status`, {
          status: newStatus,
          processedBy: '管理员' // 可以从登录信息获取实际管理员用户名
        })
        
        const result = response.data
        
        if (result.success) {
          // 更新本地状态
          feedback.status = newStatus
          feedback.processedBy = '管理员'
          
          this.$message({
            message: '反馈状态已更新',
            type: 'success'
          })
          
          // 重新加载统计数据
          this.loadFeedbackStats()
        } else {
          this.$message({
            message: '更新反馈状态失败: ' + result.message,
            type: 'error'
          })
        }
      } catch (error) {
        console.error('更新反馈状态失败:', error)
        this.$message({
          message: '更新反馈状态失败，请稍后重试',
          type: 'error'
        })
      }
    },

    // 格式化类型
    formatType(type) {
      const typeMap = {
        'BUG': 'Bug报告',
        'FEATURE': '功能建议',
        'IMPROVEMENT': '改进建议',
        'OTHER': '其他'
      }
      return typeMap[type] || type
    },

    // 格式化优先级
    formatPriority(priority) {
      const priorityMap = {
        'HIGH': '高',
        'MEDIUM': '中',
        'LOW': '低'
      }
      return priorityMap[priority] || priority
    },

    // 格式化状态
    formatStatus(status) {
      const statusMap = {
        'PENDING': '待处理',
        'IN_PROGRESS': '处理中',
        'RESOLVED': '已解决',
        'CLOSED': '已关闭'
      }
      return statusMap[status] || status
    },

    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }
  },

  watch: {
    typeFilter() {
      this.currentPage = 1
      this.loadFeedbacks()
    },
    statusFilter() {
      this.currentPage = 1
      this.loadFeedbacks()
    },
    priorityFilter() {
      this.currentPage = 1
      this.loadFeedbacks()
    }
  }
}
</script>

<style scoped>
.feedback-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e4e7ed;
}

.page-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 24px;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.management-content {
  max-width: 1400px;
  margin: 0 auto;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin-right: 15px;
  flex-shrink: 0;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.pending {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.resolved {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-icon.bug {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-info h3 {
  margin: 0 0 5px 0;
  font-size: 28px;
  color: #303133;
}

.stat-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 搜索和操作栏 */
.action-bar {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.search-section {
  display: flex;
  gap: 10px;
  flex: 1;
  min-width: 300px;
}

.search-input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.search-input:focus {
  outline: none;
  border-color: #409eff;
}

.btn-search {
  padding: 10px 20px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-search:hover {
  background: #66b1ff;
}

.filter-section {
  display: flex;
  gap: 10px;
}

.filter-select {
  padding: 10px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: white;
  font-size: 14px;
  cursor: pointer;
}

/* 反馈列表 */
.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.feedback-item {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 20px;
  transition: all 0.3s;
  border-left: 4px solid #dcdfe6;
}

.feedback-item.high {
  border-left-color: #f56c6c;
}

.feedback-item.medium {
  border-left-color: #e6a23c;
}

.feedback-item.low {
  border-left-color: #67c23a;
}

.feedback-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 10px;
}

.feedback-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.feedback-id {
  font-weight: 600;
  color: #303133;
}

.feedback-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  color: #909399;
  font-size: 14px;
}

.feedback-content {
  margin-bottom: 15px;
}

.feedback-title {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
}

.feedback-description {
  margin: 0 0 15px 0;
  color: #606266;
  line-height: 1.5;
}

.feedback-reply {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 15px;
  margin-top: 15px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.reply-label {
  font-weight: 600;
  color: #409eff;
}

.reply-time {
  color: #909399;
  font-size: 12px;
}

.reply-content {
  margin: 0;
  color: #606266;
  line-height: 1.5;
}

.feedback-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.feedback-actions button {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-view {
  background: #409eff;
  color: white;
}

.btn-view:hover {
  background: #66b1ff;
}

.btn-reply {
  background: #67c23a;
  color: white;
}

.btn-reply:hover:not(:disabled) {
  background: #85ce61;
}

.btn-reply:disabled {
  background: #c0c4cc;
  cursor: not-allowed;
}

.btn-progress {
  background: #e6a23c;
  color: white;
}

.btn-progress:hover {
  background: #eebe77;
}

.btn-resolve {
  background: #67c23a;
  color: white;
}

.btn-resolve:hover {
  background: #85ce61;
}

.btn-close {
  background: #909399;
  color: white;
}

.btn-close:hover {
  background: #a6a9ad;
}

/* 标签样式 */
.type-badge, .priority-badge, .status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.type-badge.bug {
  background: #fde2e2;
  color: #f56c6c;
}

.type-badge.feature {
  background: #d9ecff;
  color: #409eff;
}

.type-badge.improvement {
  background: #e1f3d8;
  color: #67c23a;
}

.type-badge.other {
  background: #f4f4f5;
  color: #909399;
}

.priority-badge.high {
  background: #fde2e2;
  color: #f56c6c;
}

.priority-badge.medium {
  background: #faecd8;
  color: #e6a23c;
}

.priority-badge.low {
  background: #e1f3d8;
  color: #67c23a;
}

.status-badge.pending {
  background: #fde2e2;
  color: #f56c6c;
}

.status-badge.in_progress {
  background: #faecd8;
  color: #e6a23c;
}

.status-badge.resolved {
  background: #e1f3d8;
  color: #67c23a;
}

.status-badge.closed {
  background: #f4f4f5;
  color: #909399;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 20px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.page-btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-info {
  color: #606266;
  font-size: 14px;
}

/* 对话框 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.dialog-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  overflow-y: auto;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.dialog-header h3 {
  margin: 0;
  color: #303133;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #909399;
}

.dialog-body {
  padding: 20px;
}

.feedback-preview {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 6px;
  margin-bottom: 20px;
}

.feedback-preview h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.feedback-preview p {
  margin: 0;
  color: #606266;
  line-height: 1.5;
}

.reply-form label {
  display: block;
  margin-bottom: 8px;
  color: #303133;
  font-weight: 500;
}

.reply-textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  resize: vertical;
  font-family: inherit;
}

.reply-textarea:focus {
  outline: none;
  border-color: #409eff;
}

.dialog-footer {
  padding: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn-cancel, .btn-submit {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background: #f4f4f5;
  color: #606266;
}

.btn-cancel:hover {
  background: #e6e8eb;
}

.btn-submit {
  background: #409eff;
  color: white;
}

.btn-submit:hover {
  background: #66b1ff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-section {
    min-width: auto;
  }
  
  .filter-section {
    justify-content: center;
  }
  
  .feedback-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .feedback-actions {
    justify-content: center;
  }
}
</style>