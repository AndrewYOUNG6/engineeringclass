<template>
  <div class="resource-management">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-book"></i> 学习资源管理
      </h2>
      <button @click="showUploadDialog = true" class="btn-primary">
        <i class="fas fa-plus"></i> 上传新资源
      </button>
    </div>

    <!-- 资源列表 -->
    <div class="resource-list-container">
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="resources.length === 0 && !loading" class="empty-state">
        <p>暂无学习资源，点击"上传新资源"开始添加</p>
      </div>
      <template v-else>
        <table class="resource-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>标题</th>
              <th>学科</th>
              <th>类型</th>
              <th>难度</th>
              <th>文件</th>
              <th>下载次数</th>
              <th>浏览次数</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="resource in resources" :key="resource.id">
              <td>{{ resource.id }}</td>
              <td class="title-cell">{{ resource.title }}</td>
              <td>{{ resource.subject }}</td>
              <td>
                <span class="type-badge" :class="getTypeClass(resource.type)">
                  {{ getTypeLabel(resource.type) }}
                </span>
              </td>
              <td>
                <span class="difficulty-badge" :class="getDifficultyClass(resource.difficulty)">
                  {{ resource.difficulty }}
                </span>
              </td>
              <td>
                <a v-if="resource.url" :href="getFileUrl(resource.url)" target="_blank" class="file-link">
                  <i class="fas fa-external-link-alt"></i> 查看
                </a>
                <span v-else class="no-file">无文件</span>
              </td>
              <td>{{ resource.downloadCount || 0 }}</td>
              <td>{{ resource.viewCount || 0 }}</td>
              <td class="actions-cell">
                <button @click="editResource(resource)" class="btn-edit" title="编辑">
                  <i class="fas fa-edit"></i>
                </button>
                <button @click="deleteResource(resource.id)" class="btn-delete" title="删除">
                  <i class="fas fa-trash"></i>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <!-- 分页组件 -->
        <div v-if="totalPages > 1" class="pagination-container">
          <div class="pagination-info">
            共 {{ totalElements }} 条记录，第 {{ currentPage + 1 }} / {{ totalPages }} 页
          </div>
          <div class="pagination-controls">
            <button 
              @click="goToPage(0)" 
              :disabled="currentPage === 0 || loading"
              class="pagination-btn"
              title="首页"
            >
              <i class="fas fa-angle-double-left"></i>
            </button>
            <button 
              @click="goToPage(currentPage - 1)" 
              :disabled="currentPage === 0 || loading"
              class="pagination-btn"
              title="上一页"
            >
              <i class="fas fa-angle-left"></i>
            </button>
            
            <!-- 页码按钮 -->
            <template v-for="page in visiblePages" :key="page">
              <button
                v-if="page !== '...'"
                @click="goToPage(page - 1)"
                :class="['pagination-btn', 'page-number', { active: page - 1 === currentPage }]"
                :disabled="loading"
              >
                {{ page }}
              </button>
              <span v-else class="pagination-ellipsis">...</span>
            </template>
            
            <button 
              @click="goToPage(currentPage + 1)" 
              :disabled="currentPage >= totalPages - 1 || loading"
              class="pagination-btn"
              title="下一页"
            >
              <i class="fas fa-angle-right"></i>
            </button>
            <button 
              @click="goToPage(totalPages - 1)" 
              :disabled="currentPage >= totalPages - 1 || loading"
              class="pagination-btn"
              title="末页"
            >
              <i class="fas fa-angle-double-right"></i>
            </button>
          </div>
          <div class="pagination-size-selector">
            <label>每页显示：</label>
            <select v-model.number="pageSize" @change="handlePageSizeChange" :disabled="loading">
              <option :value="10">10</option>
              <option :value="20">20</option>
              <option :value="50">50</option>
              <option :value="100">100</option>
            </select>
          </div>
        </div>
      </template>
    </div>

    <!-- 上传/编辑对话框 -->
    <div v-if="showUploadDialog || editingResource" class="modal-overlay" @click="closeDialog">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editingResource ? '编辑资源' : '上传新资源' }}</h3>
          <button @click="closeDialog" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <form @submit.prevent="handleSubmit" class="resource-form">
          <div class="form-group">
            <label>标题 <span class="required">*</span></label>
            <input 
              v-model="formData.title" 
              type="text" 
              required 
              placeholder="请输入资源标题"
            />
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea 
              v-model="formData.description" 
              rows="3"
              placeholder="请输入资源描述"
            ></textarea>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>学科 <span class="required">*</span></label>
              <select v-model="formData.subject" required>
                <option value="">请选择</option>
                <option value="数据结构">数据结构</option>
                <option value="操作系统">操作系统</option>
                <option value="计算机网络">计算机网络</option>
                <option value="计算机组成原理">计算机组成原理</option>
                <option value="算法">算法</option>
              </select>
            </div>
            <div class="form-group">
              <label>类型 <span class="required">*</span></label>
              <select v-model="formData.type" required>
                <option value="">请选择</option>
                <option value="video">视频</option>
                <option value="document">文档</option>
                <option value="exercise">习题</option>
                <option value="image">图片</option>
                <option value="other">其他</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>难度 <span class="required">*</span></label>
              <select v-model="formData.difficulty" required>
                <option value="">请选择</option>
                <option value="初级">初级</option>
                <option value="中级">中级</option>
                <option value="高级">高级</option>
              </select>
            </div>
            <div class="form-group">
              <label>时长（分钟）</label>
              <input 
                v-model.number="formData.duration" 
                type="number" 
                min="0"
                placeholder="可选"
              />
            </div>
          </div>
          <div class="form-group">
            <label>标签（逗号分隔）</label>
            <input 
              v-model="formData.tags" 
              type="text" 
              placeholder="例如：数据结构,基础,导论"
            />
          </div>
          <div class="form-group" v-if="!editingResource">
            <label>文件 <span class="required">*</span></label>
            <input 
              type="file" 
              @change="handleFileSelect" 
              :required="!editingResource"
              ref="fileInput"
            />
            <div v-if="selectedFile" class="file-info">
              <i class="fas fa-file"></i> {{ selectedFile.name }} 
              ({{ formatFileSize(selectedFile.size) }})
            </div>
          </div>
          <div v-if="editingResource && editingResource.url" class="form-group">
            <label>当前文件</label>
            <a :href="getFileUrl(editingResource.url)" target="_blank" class="current-file-link">
              <i class="fas fa-link"></i> {{ editingResource.url }}
            </a>
          </div>
          <div class="form-actions">
            <button type="submit" :disabled="submitting" class="btn-submit">
              {{ submitting ? '提交中...' : (editingResource ? '更新' : '上传') }}
            </button>
            <button type="button" @click="closeDialog" class="btn-cancel">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, reactive, computed } from 'vue'
import apiClient from '@/api/request'

export default {
  name: 'ResourceManagement',
  setup() {
    const resources = ref([])
    const loading = ref(false)
    const showUploadDialog = ref(false)
    const editingResource = ref(null)
    const submitting = ref(false)
    const selectedFile = ref(null)
    const fileInput = ref(null)
    
    // 分页相关状态
    const currentPage = ref(0)
    const totalPages = ref(0)
    const totalElements = ref(0)
    const pageSize = ref(20)

    const formData = reactive({
      title: '',
      description: '',
      subject: '',
      type: '',
      difficulty: '',
      duration: null,
      tags: ''
    })

    // 计算可见的页码（显示当前页前后各2页）
    const visiblePages = computed(() => {
      const pages = []
      const total = totalPages.value
      const current = currentPage.value + 1
      
      if (total <= 7) {
        // 总页数少于等于7页，显示所有页码
        for (let i = 1; i <= total; i++) {
          pages.push(i)
        }
      } else {
        // 总页数大于7页，显示部分页码
        if (current <= 4) {
          // 当前页在前4页
          for (let i = 1; i <= 5; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          // 当前页在后4页
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) {
            pages.push(i)
          }
        } else {
          // 当前页在中间
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        }
      }
      return pages
    })

    // 加载资源列表（使用管理员专用接口，支持分页）
    const loadResources = async (page = null) => {
      loading.value = true
      try {
        const targetPage = page !== null ? page : currentPage.value
        const response = await apiClient.get('/api/resources/admin/all', {
          params: {
            page: targetPage,
            size: pageSize.value
          }
        })
        if (response.data.success) {
          const pageData = response.data.data
          resources.value = pageData.content || []
          // 保存分页信息
          totalPages.value = pageData.totalPages || 0
          currentPage.value = pageData.number || 0
          totalElements.value = pageData.totalElements || 0
        } else {
          alert('加载资源失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('加载资源失败:', error)
        alert('加载资源失败: ' + (error.response?.data?.message || error.message))
      } finally {
        loading.value = false
      }
    }

    // 跳转到指定页
    const goToPage = (page) => {
      if (page < 0 || page >= totalPages.value || page === currentPage.value) {
        return
      }
      loadResources(page)
      // 滚动到顶部
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    // 处理每页大小变化
    const handlePageSizeChange = () => {
      currentPage.value = 0 // 重置到第一页
      loadResources(0)
    }

    // 文件选择处理
    const handleFileSelect = (event) => {
      const file = event.target.files[0]
      if (file) {
        selectedFile.value = file
      }
    }

    // 提交表单（上传或更新）
    const handleSubmit = async () => {
      if (!editingResource.value && !selectedFile.value) {
        alert('请选择要上传的文件')
        return
      }

      submitting.value = true
      try {
        if (editingResource.value) {
          // 更新资源
          const updateData = { ...formData }
          if (formData.duration) {
            updateData.duration = parseInt(formData.duration)
          }
          if (formData.tags) {
            updateData.tags = formData.tags.split(',').map(t => t.trim()).filter(t => t)
          } else {
            updateData.tags = []
          }

          const response = await apiClient.put(`/api/resources/${editingResource.value.id}`, updateData)
          if (response.data.success) {
            alert('更新成功')
            closeDialog()
            loadResources(currentPage.value) // 保持在当前页
          } else {
            alert('更新失败: ' + response.data.message)
          }
        } else {
          // 上传新资源
          const formDataToSend = new FormData()
          formDataToSend.append('file', selectedFile.value)
          formDataToSend.append('title', formData.title)
          formDataToSend.append('description', formData.description || '')
          formDataToSend.append('subject', formData.subject)
          formDataToSend.append('type', formData.type)
          formDataToSend.append('difficulty', formData.difficulty)
          if (formData.duration) {
            formDataToSend.append('duration', formData.duration)
          }
          if (formData.tags) {
            formDataToSend.append('tags', formData.tags)
          }

          const response = await apiClient.post('/api/resources/upload', formDataToSend, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          })

          if (response.data.success) {
            alert('上传成功')
            closeDialog()
            loadResources(0) // 上传后回到第一页
          } else {
            alert('上传失败: ' + response.data.message)
          }
        }
      } catch (error) {
        console.error('提交失败:', error)
        alert('提交失败: ' + (error.response?.data?.message || error.message))
      } finally {
        submitting.value = false
      }
    }

    // 编辑资源
    const editResource = (resource) => {
      editingResource.value = resource
      formData.title = resource.title || ''
      formData.description = resource.description || ''
      formData.subject = resource.subject || ''
      formData.type = resource.type || ''
      formData.difficulty = resource.difficulty || ''
      formData.duration = resource.duration || null
      formData.tags = resource.tags ? resource.tags.join(', ') : ''
      showUploadDialog.value = true
    }

    // 删除资源
    const deleteResource = async (id) => {
      if (!confirm('确定要删除这个资源吗？')) {
        return
      }

      try {
        const response = await apiClient.delete(`/api/resources/${id}`)
        if (response.data.success) {
          alert('删除成功')
          // 如果当前页没有数据了，且不是第一页，则跳转到上一页
          if (resources.value.length === 1 && currentPage.value > 0) {
            loadResources(currentPage.value - 1)
          } else {
            loadResources(currentPage.value) // 保持在当前页
          }
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除失败:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    }

    // 关闭对话框
    const closeDialog = () => {
      showUploadDialog.value = false
      editingResource.value = null
      selectedFile.value = null
      // 重置表单
      formData.title = ''
      formData.description = ''
      formData.subject = ''
      formData.type = ''
      formData.difficulty = ''
      formData.duration = null
      formData.tags = ''
      if (fileInput.value) {
        fileInput.value.value = ''
      }
    }

    // 获取文件URL
    const getFileUrl = (url) => {
      if (!url) return '#'
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
      }
      // 如果URL已经是 /api/files/ 开头，直接返回
      if (url.startsWith('/api/files/')) {
        return url
      }
      // 否则添加前缀
      return `/api/files/${url}`
    }

    // 格式化文件大小
    const formatFileSize = (bytes) => {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }

    // 获取类型标签
    const getTypeLabel = (type) => {
      const labels = {
        video: '视频',
        document: '文档',
        exercise: '习题',
        image: '图片',
        other: '其他'
      }
      return labels[type] || type
    }

    // 获取类型样式类
    const getTypeClass = (type) => {
      return `type-${type}`
    }

    // 获取难度样式类
    const getDifficultyClass = (difficulty) => {
      const classes = {
        '初级': 'difficulty-easy',
        '中级': 'difficulty-medium',
        '高级': 'difficulty-hard'
      }
      return classes[difficulty] || ''
    }

    onMounted(() => {
      loadResources()
    })

    return {
      resources,
      loading,
      showUploadDialog,
      editingResource,
      submitting,
      selectedFile,
      fileInput,
      formData,
      // 分页相关
      currentPage,
      totalPages,
      totalElements,
      pageSize,
      visiblePages,
      goToPage,
      handlePageSizeChange,
      // 其他方法
      handleFileSelect,
      handleSubmit,
      editResource,
      deleteResource,
      closeDialog,
      getFileUrl,
      formatFileSize,
      getTypeLabel,
      getTypeClass,
      getDifficultyClass
    }
  }
}
</script>

<style scoped>
.resource-management {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e8e8e8;
}

.page-title {
  margin: 0;
  font-size: 1.8rem;
  color: #2c3e50;
  display: flex;
  align-items: center;
  gap: 12px;
}

.btn-primary {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(52, 152, 219, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.4);
}

.resource-list-container {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.loading, .empty-state {
  padding: 40px;
  text-align: center;
  color: #666;
}

.resource-table {
  width: 100%;
  border-collapse: collapse;
}

.resource-table thead {
  background: #f8f9fa;
}

.resource-table th {
  padding: 16px;
  text-align: left;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 2px solid #e8e8e8;
}

.resource-table td {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.title-cell {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-badge, .difficulty-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.type-video { background: #e3f2fd; color: #1976d2; }
.type-document { background: #f3e5f5; color: #7b1fa2; }
.type-exercise { background: #e8f5e9; color: #388e3c; }
.type-image { background: #fff3e0; color: #f57c00; }
.type-other { background: #f5f5f5; color: #616161; }

.difficulty-easy { background: #e8f5e9; color: #388e3c; }
.difficulty-medium { background: #fff3e0; color: #f57c00; }
.difficulty-hard { background: #ffebee; color: #c62828; }

.file-link {
  color: #3498db;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.file-link:hover {
  text-decoration: underline;
}

.no-file {
  color: #999;
  font-style: italic;
}

.actions-cell {
  display: flex;
  gap: 8px;
}

.btn-edit, .btn-delete {
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-edit {
  background: #3498db;
  color: white;
}

.btn-edit:hover {
  background: #2980b9;
}

.btn-delete {
  background: #e74c3c;
  color: white;
}

.btn-delete:hover {
  background: #c0392b;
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
  border-radius: 16px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-bottom: 1px solid #e8e8e8;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.5rem;
  color: #2c3e50;
}

.close-btn {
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
  border-radius: 50%;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.resource-form {
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #2c3e50;
}

.required {
  color: #e74c3c;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  transition: border-color 0.3s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.file-info {
  margin-top: 8px;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 6px;
  color: #666;
  font-size: 14px;
}

.current-file-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #3498db;
  text-decoration: none;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.current-file-link:hover {
  text-decoration: underline;
}

.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e8e8e8;
}

.btn-submit {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  transition: all 0.3s ease;
}

.btn-cancel:hover {
  background: #e8e8e8;
}

/* 分页组件样式 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-top: 1px solid #e8e8e8;
  background: #fafafa;
  flex-wrap: wrap;
  gap: 16px;
}

.pagination-info {
  color: #666;
  font-size: 14px;
}

.pagination-controls {
  display: flex;
  gap: 8px;
  align-items: center;
}

.pagination-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 12px;
  border: 1px solid #ddd;
  background: white;
  color: #333;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.pagination-btn:hover:not(:disabled) {
  background: #3498db;
  color: white;
  border-color: #3498db;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(52, 152, 219, 0.2);
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #f5f5f5;
}

.pagination-btn.page-number {
  min-width: 36px;
}

.pagination-btn.page-number.active {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border-color: #3498db;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(52, 152, 219, 0.3);
}

.pagination-ellipsis {
  padding: 0 8px;
  color: #999;
  font-size: 14px;
}

.pagination-size-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.pagination-size-selector label {
  margin: 0;
}

.pagination-size-selector select {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  background: white;
  color: #333;
  cursor: pointer;
  transition: border-color 0.3s ease;
}

.pagination-size-selector select:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
}

.pagination-size-selector select:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .resource-table {
    font-size: 14px;
  }
  
  .resource-table th,
  .resource-table td {
    padding: 8px;
  }
  
  .pagination-container {
    flex-direction: column;
    align-items: stretch;
  }
  
  .pagination-controls {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .pagination-info {
    text-align: center;
  }
  
  .pagination-size-selector {
    justify-content: center;
  }
}
</style>


