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
            <option value="RESOLVED">已解决</option>
          </select>
          <button @click="refreshData" class="btn-refresh">刷新数据</button>
        </div>
      </div>

      <!-- 反馈列表 -->
      <div class="feedback-list">
        <div 
          v-for="feedback in feedbackList" 
          :key="feedback.id"
          class="feedback-item"
        >
          <div class="feedback-header">
            <div class="feedback-info">
              <span class="feedback-id">#{{ feedback.id }}</span>
              <span :class="['type-badge', feedback.type && feedback.type.toLowerCase() || '']">
                {{ formatType(feedback.type) }}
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
          </div>

          <div class="feedback-actions">
            <button 
              @click="openReplyModal(feedback)" 
              class="btn-resolve"
              v-if="feedback.status !== 'RESOLVED'"
            >
              回复并解决
            </button>
            <button 
              v-else
              class="btn-view-reply"
              @click="viewFeedbackDetail(feedback)"
            >
              查看处理结果
            </button>
            <button 
              @click="deleteFeedback(feedback.id)" 
              class="btn-delete"
            >
              删除
            </button>
          </div>
        </div>
        <div v-if="feedbackList.length === 0" class="empty-state">
           暂无反馈记录
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="totalPages > 1" class="pagination">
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

      <!-- 反馈回复弹窗 -->
      <div v-if="showReplyModal" class="modal-overlay">
        <div class="modal-container reply-modal">
          <div class="modal-header">
            <h3>回复反馈: {{ currentFeedback.title }}</h3>
            <button @click="showReplyModal = false" class="close-btn">&times;</button>
          </div>
          <div class="modal-body">
            <div class="feedback-info-preview">
              <p><strong>反馈内容:</strong></p>
              <div class="content-preview">{{ currentFeedback.content }}</div>
            </div>
            <div class="form-group">
              <label>处理结果 / 答复内容</label>
              <textarea 
                v-model="replyContent" 
                placeholder="请输入您的回复或处理结果..." 
                rows="6"
                class="form-textarea"
              ></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button @click="showReplyModal = false" class="btn-cancel">取消</button>
            <button @click="submitReply" class="btn-submit" :disabled="isSubmittingReply || !replyContent.trim()">
              <i v-if="isSubmittingReply" class="fas fa-spinner fa-spin"></i>
              提交回复并解决
            </button>
          </div>
        </div>
      </div>

      <!-- 查看详情弹窗 -->
      <div v-if="showDetailModal" class="modal-overlay">
        <div class="modal-container detail-modal">
          <div class="modal-header">
            <h3>反馈详情</h3>
            <button @click="showDetailModal = false" class="close-btn">&times;</button>
          </div>
          <div class="modal-body" v-if="currentFeedback">
            <div class="detail-item">
              <label>标题</label>
              <div class="detail-val">{{ currentFeedback.title }}</div>
            </div>
            <div class="detail-item">
              <label>类型</label>
              <span class="type-tag" :class="currentFeedback.type">{{ formatType(currentFeedback.type) }}</span>
            </div>
            <div class="detail-item">
              <label>详细描述</label>
              <div class="detail-val content-box">{{ currentFeedback.content }}</div>
            </div>
            <hr />
            <div class="detail-item" v-if="currentFeedback.status === 'RESOLVED'">
              <label>处理状态</label>
              <span class="status-tag resolved">已解决</span>
            </div>
            <div class="detail-item" v-if="currentFeedback.status === 'RESOLVED'">
              <label>处理结果</label>
              <div class="detail-val result-box">{{ currentFeedback.processingResult || '暂无详细回复' }}</div>
            </div>
          </div>
          <div class="modal-footer">
            <button @click="showDetailModal = false" class="btn-cancel">关闭</button>
          </div>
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
      feedbackStats: {
        total: 0,
        pending: 0,
        resolved: 0
      },
      feedbackList: [],
      searchQuery: '',
      typeFilter: '',
      statusFilter: '',
      currentPage: 1,
      pageSize: 10,
      totalPages: 1,
      totalItems: 0,
      loading: false,
      // 回复弹窗相关
      showReplyModal: false,
      showDetailModal: false,
      currentFeedback: null,
      replyContent: '',
      isSubmittingReply: false
    }
  },
  mounted() {
    this.refreshData();
  },
  methods: {
    // 手动刷新数据
    refreshData() {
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
            total: result.data.totalCount || result.data.totalFeedback || 0,
            pending: result.data.pendingCount || result.data.pendingFeedback || 0,
            resolved: result.data.resolvedCount || result.data.processedFeedback || 0
          };
        }
      } catch (error) {
        console.error('获取反馈统计失败:', error);
      }
    },

    // 加载反馈列表
    async loadFeedbacks() {
      try {
        this.loading = true;
        const params = {
          search: this.searchQuery || undefined,
          type: this.typeFilter || undefined,
          status: this.statusFilter || undefined,
          page: this.currentPage - 1,
          size: this.pageSize
        };

        const response = await apiClient.get('/api/feedback', { params });
        const result = response.data;
        
        if (result.success) {
          this.feedbackList = (result.data.content || []).map(feedback => ({
            id: feedback.id,
            title: feedback.title,
            content: feedback.content,
            type: feedback.type,
            status: feedback.status,
            userName: feedback.userName || feedback.user?.username || '匿名用户',
            createdAt: feedback.createdAt,
            processingResult: feedback.processingResult // 确保包含处理结果
          }));
          
          this.totalItems = result.data.totalElements;
          this.totalPages = result.data.totalPages;
        }
      } catch (error) {
        console.error('获取反馈列表失败:', error);
        if (this.$message) this.$message.error('获取反馈列表失败');
      } finally {
        this.loading = false;
      }
    },

    // 搜索反馈
    searchFeedbacks() {
      this.currentPage = 1;
      this.loadFeedbacks();
    },

    // 切换页面
    changePage(page) {
      if (page >= 1 && page <= this.totalPages) {
        this.currentPage = page;
        this.loadFeedbacks();
      }
    },

    // 打开回复弹窗
    openReplyModal(feedback) {
      this.currentFeedback = feedback;
      this.replyContent = '';
      this.showReplyModal = true;
    },

    // 提交回复
    async submitReply() {
      if (!this.replyContent.trim()) return;
      
      this.isSubmittingReply = true;
      try {
        const response = await apiClient.put(`/api/feedback/${this.currentFeedback.id}/reply`, {
          reply: this.replyContent,
          status: 'RESOLVED'
        });
        
        if (response.data.success) {
          if (this.$message) this.$message.success('已发送回复并标记为已解决');
          this.showReplyModal = false;
          this.refreshData();
        }
      } catch (error) {
        console.error('发送回复失败:', error);
        if (this.$message) this.$message.error('回复失败');
      } finally {
        this.isSubmittingReply = false;
      }
    },

    // 查看反馈详情
    viewFeedbackDetail(feedback) {
      this.currentFeedback = feedback;
      this.showDetailModal = true;
    },

    // 格式化类型
    formatType(type) {
      const types = {
        'bug': 'Bug反馈',
        'feature': '功能建议',
        'content': '内容建议',
        'experience': '用户体验',
        'other': '其他'
      };
      return types[type] || '其他';
    },

    // 更新反馈状态 (保留原有方法以防万一)
    async updateStatus(feedback, newStatus) {
      try {
        const response = await apiClient.put(`/api/feedback/${feedback.id}/status`, {
          status: newStatus
        });
        
        if (response.data.success) {
          if (this.$message) this.$message.success('已标记为已解决');
          this.refreshData();
        }
      } catch (error) {
        console.error('更新反馈状态失败:', error);
        if (this.$message) this.$message.error('操作失败');
      }
    },

    // 删除反馈
    async deleteFeedback(id) {
      if (!confirm('确定要删除这条反馈吗？')) return;
      
      try {
        const response = await apiClient.delete(`/api/feedback/${id}`);
        if (response.data.success) {
          if (this.$message) this.$message.success('删除成功');
          this.refreshData();
        }
      } catch (error) {
        console.error('删除反馈失败:', error);
        if (this.$message) this.$message.error('删除失败');
      }
    },

    // 格式化类型
    formatType(type) {
      const typeMap = {
        'BUG': 'Bug报告',
        'FEATURE': '功能建议',
        'IMPROVEMENT': '改进建议',
        'OTHER': '其他'
      };
      return typeMap[type] || type;
    },

    // 格式化状态
    formatStatus(status) {
      const statusMap = {
        'PENDING': '待处理',
        'RESOLVED': '已解决'
      };
      return statusMap[status] || status;
    },

    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '-';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
    }
  },

  watch: {
    typeFilter() {
      this.currentPage = 1;
      this.loadFeedbacks();
    },
    statusFilter() {
      this.currentPage = 1;
      this.loadFeedbacks();
    }
  }
}
</script>

<style scoped>
.feedback-management {
  padding: 24px;
  background-color: #f8fafc;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 32px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #1e293b;
  font-size: 28px;
  font-weight: 700;
}

.page-header p {
  margin: 0;
  color: #64748b;
  font-size: 16px;
}

.management-content {
  max-width: 1200px;
  margin: 0 auto;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  border: 1px solid #e2e8f0;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  margin-right: 16px;
  flex-shrink: 0;
}

.stat-icon.total { background: #f1f5f9; }
.stat-icon.pending { background: #fff1f2; }
.stat-icon.resolved { background: #ecfdf5; }

.stat-info h3 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #0f172a;
}

.stat-info p {
  margin: 4px 0 0 0;
  color: #64748b;
  font-size: 14px;
}

/* 搜索和操作栏 */
.action-bar {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  border: 1px solid #e2e8f0;
}

.search-section {
  display: flex;
  gap: 12px;
  flex: 1;
}

.search-input {
  flex: 1;
  max-width: 400px;
  padding: 10px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.btn-search, .btn-refresh {
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-search {
  background: #3b82f6;
  color: white;
  border: none;
}

.btn-search:hover { background: #2563eb; }

.btn-refresh {
  background: white;
  color: #475569;
  border: 1px solid #e2e8f0;
}

.btn-refresh:hover { background: #f8fafc; }

.filter-section {
  display: flex;
  gap: 12px;
}

.filter-select {
  padding: 10px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  font-size: 14px;
  cursor: pointer;
}

/* 反馈列表 */
.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feedback-item {
  background: white;
  border-radius: 12px;
  padding: 24px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.feedback-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.feedback-id {
  font-weight: 600;
  color: #64748b;
}

.type-badge, .status-badge {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.type-badge.bug { background: #fee2e2; color: #ef4444; }
.type-badge.feature { background: #dbeafe; color: #3b82f6; }
.status-badge.resolved { background: #d1fae5; color: #10b981; }
.status-badge.pending { background: #fef3c7; color: #f59e0b; }

.feedback-meta {
  color: #94a3b8;
  font-size: 14px;
}

.feedback-title {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #1e293b;
}

.feedback-description {
  margin: 0 0 20px 0;
  color: #475569;
  line-height: 1.6;
}

.feedback-actions {
  display: flex;
  gap: 12px;
}

.btn-resolve, .btn-delete {
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-resolve {
  background: #10b981;
  color: white;
  border: none;
}

.btn-resolve:hover { background: #059669; }

.btn-view-reply {
  background: white;
  color: #3b82f6;
  border: 1px solid #dbeafe;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-view-reply:hover { background: #eff6ff; }

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
}

.modal-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 600px;
  overflow: hidden;
  animation: modalScale 0.3s ease-out;
}

@keyframes modalScale {
  from { transform: scale(0.9); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.modal-header {
  padding: 16px 20px;
  background: #f8fafc;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 { font-size: 18px; margin: 0; color: #1e293b; }

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #94a3b8;
}

.modal-body {
  padding: 20px;
}

.feedback-info-preview {
  background: #f1f5f9;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.content-preview {
  font-size: 14px;
  color: #475569;
  margin-top: 8px;
  white-space: pre-wrap;
}

.form-group { margin-bottom: 20px; }
.form-group label { display: block; font-size: 14px; font-weight: 600; margin-bottom: 8px; color: #475569;}

.form-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 14px;
  resize: vertical;
}

.modal-footer {
  padding: 16px 20px;
  background: #f8fafc;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  border-top: 1px solid #e2e8f0;
}

.btn-cancel {
  background: white;
  border: 1px solid #cbd5e1;
  color: #64748b;
  padding: 8px 20px;
  border-radius: 6px;
  cursor: pointer;
}

.btn-submit {
  background: #1e40af;
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 6px;
  cursor: pointer;
}

.btn-submit:disabled { opacity: 0.6; cursor: not-allowed; }

/* Detail Items */
.detail-item { margin-bottom: 16px; }
.detail-item label { font-weight: 600; color: #64748b; font-size: 13px; margin-bottom: 4px; display: block; }
.detail-val { font-size: 15px; color: #1e293b; }
.content-box, .result-box {
  background: #f8fafc;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  max-height: 150px;
  overflow-y: auto;
  white-space: pre-wrap;
}

.type-tag { padding: 4px 12px; border-radius: 99px; font-size: 12px; font-weight: 500; }
.type-tag.bug { background: #fee2e2; color: #ef4444; }
.type-tag.feature { background: #dcfce7; color: #10b981; }

.status-tag { padding: 4px 12px; border-radius: 99px; font-size: 12px; font-weight: 500; }
.status-tag.resolved { background: #dcfce7; color: #059669; }

.btn-delete {
  background: white;
  color: #ef4444;
  border: 1px solid #fee2e2;
}

.btn-delete:hover { background: #fef2f2; }

.empty-state {
  text-align: center;
  padding: 48px;
  color: #94a3b8;
  background: white;
  border-radius: 12px;
  border: 1px dashed #e2e8f0;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 24px;
  margin-top: 32px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  background: white;
  border-radius: 8px;
  cursor: pointer;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 640px) {
  .stats-grid { grid-template-columns: 1fr; }
  .action-bar { flex-direction: column; align-items: stretch; }
}
</style>