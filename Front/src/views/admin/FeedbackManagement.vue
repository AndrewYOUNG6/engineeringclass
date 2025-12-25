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
              @click="updateStatus(feedback, 'RESOLVED')" 
              class="btn-resolve"
              v-if="feedback.status !== 'RESOLVED'"
            >
              标记为已解决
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
      loading: false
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
            createdAt: feedback.createdAt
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

    // 更新反馈状态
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