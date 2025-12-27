<template>
  <div class="announcement-management">
    <div class="page-header">
      <h2>公告管理</h2>
      <p>发布和管理系统公告，公告将发送给所有开启系统通知的用户</p>
    </div>
    
    <div class="management-content">
      <!-- 操作按钮 -->
      <div class="action-bar">
        <button class="btn btn-primary" @click="showPublishModal = true">
          <i class="fas fa-plus"></i> 发布公告
        </button>
      </div>
      
      <!-- 公告列表 -->
      <div class="announcement-list-container">
        <div v-if="loading" class="loading-state">
          <i class="fas fa-spinner fa-spin"></i>
          <p>加载中...</p>
        </div>
        
        <div v-else-if="announcements.length === 0" class="empty-state">
          <i class="fas fa-bullhorn"></i>
          <p>暂无公告，点击"发布公告"添加</p>
        </div>
        
        <div v-else class="announcement-list">
          <div 
            v-for="announcement in announcements" 
            :key="announcement.id"
            class="announcement-item"
          >
            <div class="announcement-item-content">
              <div class="announcement-header">
                <h4>{{ announcement.title }}</h4>
                <span class="announcement-meta">
                  <i class="fas fa-users"></i> 已发送给 {{ announcement.sentCount || 0 }} 位用户
                </span>
              </div>
              <p class="announcement-content-preview">{{ announcement.content }}</p>
              <div class="announcement-footer">
                <span class="announcement-date">
                  <i class="fas fa-calendar"></i> {{ formatDate(announcement.createdAt) }}
                </span>
              </div>
            </div>
            <div class="announcement-item-actions">
              <button 
                class="btn-icon btn-danger" 
                @click="deleteAnnouncement(announcement.id)" 
                title="删除公告"
              >
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 分页 -->
      <div v-if="totalPages > 1" class="pagination-container">
        <button 
          class="btn btn-outline" 
          @click="changePage(currentPage - 1)"
          :disabled="currentPage === 0"
        >
          上一页
        </button>
        <span class="page-info">
          第 {{ currentPage + 1 }} / {{ totalPages }} 页，共 {{ total }} 条
        </span>
        <button 
          class="btn btn-outline" 
          @click="changePage(currentPage + 1)"
          :disabled="currentPage >= totalPages - 1"
        >
          下一页
        </button>
      </div>
    </div>
    
    <!-- 发布公告弹窗 -->
    <div v-if="showPublishModal" class="modal-overlay" @click.self="closePublishModal">
      <div class="modal-content announcement-publish-modal">
        <div class="modal-header">
          <h2>发布公告</h2>
          <button class="modal-close" @click="closePublishModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="publishAnnouncement">
            <div class="form-group">
              <label>公告标题 <span class="required">*</span></label>
              <input 
                type="text" 
                v-model="announcementForm.title" 
                placeholder="请输入公告标题"
                required
                maxlength="200"
              />
              <p class="form-hint">最多200个字符</p>
            </div>
            <div class="form-group">
              <label>公告内容 <span class="required">*</span></label>
              <textarea 
                v-model="announcementForm.content" 
                rows="10" 
                placeholder="请输入公告内容"
                required
              ></textarea>
              <p class="form-hint">公告将发送给所有开启系统通知的用户（包括教师和学生）</p>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closePublishModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="publishing">
                {{ publishing ? '发布中...' : '发布公告' }}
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
import apiClient from '@/api/request'

export default {
  name: 'AnnouncementManagement',
  setup() {
    const announcements = ref([])
    const loading = ref(false)
    const showPublishModal = ref(false)
    const publishing = ref(false)
    const currentPage = ref(0)
    const totalPages = ref(1)
    const total = ref(0)
    const pageSize = 20
    
    const announcementForm = ref({
      title: '',
      content: ''
    })
    
    // 加载公告列表
    const loadAnnouncements = async () => {
      loading.value = true
      try {
        const response = await apiClient.get('/api/admin/notifications', {
          params: {
            page: currentPage.value,
            size: pageSize
          }
        })
        
        if (response.data.success) {
          announcements.value = response.data.data || []
          totalPages.value = response.data.totalPages || 1
          total.value = response.data.total || 0
        } else {
          alert('加载公告列表失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('加载公告列表失败:', error)
        alert('加载公告列表失败: ' + (error.response?.data?.message || error.message))
      } finally {
        loading.value = false
      }
    }
    
    // 发布公告
    const publishAnnouncement = async () => {
      if (!announcementForm.value.title || !announcementForm.value.content) {
        alert('请填写公告标题和内容')
        return
      }
      
      publishing.value = true
      try {
        const response = await apiClient.post('/api/admin/notifications', {
          title: announcementForm.value.title,
          content: announcementForm.value.content
        }, {
          timeout: 60000  // 60秒超时，公告发布可能需要较长时间处理
        })
        
        if (response.data.success) {
          alert('公告发布成功！')
          closePublishModal()
          loadAnnouncements() // 重新加载列表
        } else {
          alert('发布公告失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('发布公告失败:', error)
        alert('发布公告失败: ' + (error.response?.data?.message || error.message))
      } finally {
        publishing.value = false
      }
    }
    
    // 删除公告
    const deleteAnnouncement = async (id) => {
      if (!confirm('确定要删除这条公告吗？删除后所有用户将无法再看到这条公告。')) {
        return
      }
      
      try {
        const response = await apiClient.delete(`/api/admin/notifications/${id}`)
        
        if (response.data.success) {
          alert('公告删除成功！')
          loadAnnouncements() // 重新加载列表
        } else {
          alert('删除公告失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除公告失败:', error)
        alert('删除公告失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 关闭发布弹窗
    const closePublishModal = () => {
      showPublishModal.value = false
      announcementForm.value = {
        title: '',
        content: ''
      }
    }
    
    // 切换页码
    const changePage = (page) => {
      if (page >= 0 && page < totalPages.value) {
        currentPage.value = page
        loadAnnouncements()
      }
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    }
    
    onMounted(() => {
      loadAnnouncements()
    })
    
    return {
      announcements,
      loading,
      showPublishModal,
      publishing,
      announcementForm,
      currentPage,
      totalPages,
      total,
      loadAnnouncements,
      publishAnnouncement,
      deleteAnnouncement,
      closePublishModal,
      changePage,
      formatDate
    }
  }
}
</script>

<style scoped>
.announcement-management {
  padding: 0;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e8e8e8;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #2c3e50;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.management-content {
  background: #ffffff;
  border-radius: 8px;
  padding: 24px;
}

.action-bar {
  margin-bottom: 24px;
  display: flex;
  justify-content: flex-end;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.3);
}

.btn-outline {
  background: white;
  color: #3498db;
  border: 1px solid #3498db;
}

.btn-outline:hover:not(:disabled) {
  background: #f8f9fa;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.announcement-list-container {
  min-height: 400px;
}

.loading-state, .empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.loading-state i, .empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
  display: block;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.announcement-item:hover {
  border-color: #3498db;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.announcement-item-content {
  flex: 1;
}

.announcement-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.announcement-header h4 {
  margin: 0;
  font-size: 18px;
  color: #2c3e50;
  font-weight: 600;
}

.announcement-meta {
  font-size: 12px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

.announcement-content-preview {
  margin: 0 0 12px 0;
  color: #555;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.announcement-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.announcement-date {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.announcement-item-actions {
  display: flex;
  gap: 8px;
  margin-left: 16px;
}

.btn-icon {
  padding: 8px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: transparent;
  color: #666;
}

.btn-icon:hover {
  background: #f0f0f0;
}

.btn-icon.btn-danger {
  color: #e74c3c;
}

.btn-icon.btn-danger:hover {
  background: #fee;
  color: #c0392b;
}

.pagination-container {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}

.page-info {
  color: #666;
  font-size: 14px;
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
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  max-width: 600px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.announcement-publish-modal {
  width: 90%;
  max-width: 700px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e8e8e8;
}

.modal-header h2 {
  margin: 0;
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.modal-close:hover {
  background: #f0f0f0;
  color: #333;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
}

.required {
  color: #e74c3c;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.1);
}

.form-group textarea {
  resize: vertical;
  font-family: inherit;
}

.form-hint {
  margin: 6px 0 0 0;
  font-size: 12px;
  color: #999;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}
</style>

