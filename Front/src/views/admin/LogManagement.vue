<template>
  <div class="log-management">
    <div class="page-header">
      <h2>日志监控</h2>
      <p>查看用户登录日志和操作日志，监控系统使用情况</p>
    </div>

    <!-- 标签页切换 -->
    <div class="tabs">
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'login' }"
        @click="activeTab = 'login'"
      >
        <i class="fas fa-sign-in-alt"></i> 登录日志
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'operation' }"
        @click="activeTab = 'operation'"
      >
        <i class="fas fa-tasks"></i> 操作日志
      </button>
    </div>

    <!-- 登录日志 -->
    <div v-show="activeTab === 'login'" class="log-content">
      <!-- 搜索筛选栏 -->
      <div class="filter-bar">
        <div class="filter-group">
          <label>用户ID:</label>
          <input 
            type="number" 
            v-model="loginFilters.userId" 
            placeholder="输入用户ID"
            class="filter-input"
          />
        </div>
        <div class="filter-group">
          <label>状态:</label>
          <select v-model="loginFilters.status" class="filter-select">
            <option value="">全部</option>
            <option value="SUCCESS">成功</option>
            <option value="FAILED">失败</option>
          </select>
        </div>
        <div class="filter-group">
          <label>开始时间:</label>
          <input 
            type="datetime-local" 
            v-model="loginFilters.startTime"
            class="filter-input"
          />
        </div>
        <div class="filter-group">
          <label>结束时间:</label>
          <input 
            type="datetime-local" 
            v-model="loginFilters.endTime"
            class="filter-input"
          />
        </div>
        <button class="btn btn-primary" @click="searchLoginLogs">
          <i class="fas fa-search"></i> 查询
        </button>
        <button class="btn btn-outline" @click="resetLoginFilters">
          <i class="fas fa-redo"></i> 重置
        </button>
        <button class="btn btn-success" @click="exportLoginLogs" :disabled="loginLogsLoading">
          <i class="fas fa-file-excel"></i> 导出Excel
        </button>
      </div>

      <!-- 统计信息 -->
      <div class="stats-cards" v-if="loginStatistics">
        <div class="stat-card">
          <div class="stat-icon success"></div>
          <div class="stat-info">
            <h3>{{ loginStatistics.totalLogins || 0 }}</h3>
            <p>总登录次数</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon success"></div>
          <div class="stat-info">
            <h3>{{ loginStatistics.successLogins || 0 }}</h3>
            <p>成功登录</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon failed"></div>
          <div class="stat-info">
            <h3>{{ loginStatistics.failedLogins || 0 }}</h3>
            <p>失败登录</p>
          </div>
        </div>
      </div>

      <!-- 登录日志表格 -->
      <div class="table-container">
        <table class="log-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户ID</th>
              <th>用户名</th>
              <th>邮箱</th>
              <th>状态</th>
              <th>失败原因</th>
              <th>登录时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loginLogsLoading">
              <td colspan="7" class="loading-cell">
                <i class="fas fa-spinner fa-spin"></i> 加载中...
              </td>
            </tr>
            <tr v-else-if="loginLogs.length === 0">
              <td colspan="7" class="empty-cell">
                暂无登录日志
              </td>
            </tr>
            <tr v-else v-for="log in loginLogs" :key="log.id">
              <td>{{ log.id }}</td>
              <td>{{ log.userId || '-' }}</td>
              <td>{{ log.username || '-' }}</td>
              <td>{{ log.email || '-' }}</td>
              <td>
                <span class="status-badge" :class="log.loginStatus === 'SUCCESS' ? 'success' : 'failed'">
                  {{ log.loginStatus === 'SUCCESS' ? '成功' : '失败' }}
                </span>
              </td>
              <td>{{ log.failureReason || '-' }}</td>
              <td>{{ formatDateTime(log.loginTime) }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <button 
          @click="changeLoginPage(currentLoginPage - 1)" 
          :disabled="currentLoginPage <= 1"
          class="page-btn"
        >
          上一页
        </button>
        <span class="page-info">第 {{ currentLoginPage }} 页，共 {{ totalLoginPages }} 页，共 {{ totalLoginItems }} 条</span>
        <button 
          @click="changeLoginPage(currentLoginPage + 1)" 
          :disabled="currentLoginPage >= totalLoginPages"
          class="page-btn"
        >
          下一页
        </button>
      </div>
    </div>

    <!-- 操作日志 -->
    <div v-show="activeTab === 'operation'" class="log-content">
      <!-- 搜索筛选栏 -->
      <div class="filter-bar">
        <div class="filter-group">
          <label>用户ID:</label>
          <input 
            type="number" 
            v-model="operationFilters.userId" 
            placeholder="输入用户ID"
            class="filter-input"
          />
        </div>
        <div class="filter-group">
          <label>操作类型:</label>
          <select v-model="operationFilters.operationType" class="filter-select">
            <option value="">全部</option>
            <option value="CREATE">创建</option>
            <option value="UPDATE">更新</option>
            <option value="DELETE">删除</option>
            <option value="QUERY">查询</option>
            <option value="UPLOAD">上传</option>
            <option value="DOWNLOAD">下载</option>
          </select>
        </div>
        <div class="filter-group">
          <label>模块:</label>
          <input 
            type="text" 
            v-model="operationFilters.module" 
            placeholder="输入模块名称"
            class="filter-input"
          />
        </div>
        <div class="filter-group">
          <label>状态:</label>
          <select v-model="operationFilters.status" class="filter-select">
            <option value="">全部</option>
            <option value="SUCCESS">成功</option>
            <option value="FAILED">失败</option>
          </select>
        </div>
        <div class="filter-group">
          <label>开始时间:</label>
          <input 
            type="datetime-local" 
            v-model="operationFilters.startTime"
            class="filter-input"
          />
        </div>
        <div class="filter-group">
          <label>结束时间:</label>
          <input 
            type="datetime-local" 
            v-model="operationFilters.endTime"
            class="filter-input"
          />
        </div>
        <button class="btn btn-primary" @click="searchOperationLogs">
          <i class="fas fa-search"></i> 查询
        </button>
        <button class="btn btn-outline" @click="resetOperationFilters">
          <i class="fas fa-redo"></i> 重置
        </button>
        <button class="btn btn-success" @click="exportOperationLogs" :disabled="operationLogsLoading">
          <i class="fas fa-file-excel"></i> 导出Excel
        </button>
      </div>

      <!-- 操作日志表格 -->
      <div class="table-container">
        <table class="log-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户ID</th>
              <th>用户名</th>
              <th>操作类型</th>
              <th>模块</th>
              <th>操作描述</th>
              <th>请求方法</th>
              <th>请求URL</th>
              <th>状态</th>
              <th>执行时间(ms)</th>
              <th>操作时间</th>
              <th>详情</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="operationLogsLoading">
              <td colspan="12" class="loading-cell">
                <i class="fas fa-spinner fa-spin"></i> 加载中...
              </td>
            </tr>
            <tr v-else-if="operationLogs.length === 0">
              <td colspan="12" class="empty-cell">
                暂无操作日志
              </td>
            </tr>
            <tr v-else v-for="log in operationLogs" :key="log.id">
              <td>{{ log.id }}</td>
              <td>{{ log.userId || '-' }}</td>
              <td>{{ log.username || '-' }}</td>
              <td>
                <span class="type-badge" :class="getOperationTypeClass(log.operationType)">
                  {{ log.operationType }}
                </span>
              </td>
              <td>{{ log.module || '-' }}</td>
              <td>{{ log.operationDesc || '-' }}</td>
              <td>{{ log.requestMethod || '-' }}</td>
              <td class="url-cell">{{ truncateUrl(log.requestUrl) }}</td>
              <td>
                <span class="status-badge" :class="log.status === 'SUCCESS' ? 'success' : 'failed'">
                  {{ log.status === 'SUCCESS' ? '成功' : '失败' }}
                </span>
              </td>
              <td>{{ log.executionTime || '-' }}</td>
              <td>{{ formatDateTime(log.operationTime) }}</td>
              <td>
                <button 
                  class="btn-detail" 
                  @click="showOperationDetail(log)"
                  title="查看详情"
                >
                  <i class="fas fa-eye"></i>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <button 
          @click="changeOperationPage(currentOperationPage - 1)" 
          :disabled="currentOperationPage <= 1"
          class="page-btn"
        >
          上一页
        </button>
        <span class="page-info">第 {{ currentOperationPage }} 页，共 {{ totalOperationPages }} 页，共 {{ totalOperationItems }} 条</span>
        <button 
          @click="changeOperationPage(currentOperationPage + 1)" 
          :disabled="currentOperationPage >= totalOperationPages"
          class="page-btn"
        >
          下一页
        </button>
      </div>
    </div>

    <!-- 操作日志详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click.self="showDetailModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>操作日志详情</h3>
          <button class="modal-close" @click="showDetailModal = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body" v-if="selectedLog">
          <div class="detail-item">
            <label>用户ID:</label>
            <span>{{ selectedLog.userId || '-' }}</span>
          </div>
          <div class="detail-item">
            <label>用户名:</label>
            <span>{{ selectedLog.username || '-' }}</span>
          </div>
          <div class="detail-item">
            <label>操作类型:</label>
            <span>{{ selectedLog.operationType }}</span>
          </div>
          <div class="detail-item">
            <label>模块:</label>
            <span>{{ selectedLog.module || '-' }}</span>
          </div>
          <div class="detail-item">
            <label>操作描述:</label>
            <span>{{ selectedLog.operationDesc || '-' }}</span>
          </div>
          <div class="detail-item">
            <label>请求方法:</label>
            <span>{{ selectedLog.requestMethod }}</span>
          </div>
          <div class="detail-item">
            <label>请求URL:</label>
            <span class="url-text">{{ selectedLog.requestUrl }}</span>
          </div>
          <div class="detail-item">
            <label>请求参数:</label>
            <pre class="params-text">{{ formatJson(selectedLog.requestParams) }}</pre>
          </div>
          <div class="detail-item">
            <label>User-Agent:</label>
            <span class="user-agent-text">{{ selectedLog.userAgent || '-' }}</span>
          </div>
          <div class="detail-item">
            <label>状态:</label>
            <span class="status-badge" :class="selectedLog.status === 'SUCCESS' ? 'success' : 'failed'">
              {{ selectedLog.status === 'SUCCESS' ? '成功' : '失败' }}
            </span>
          </div>
          <div class="detail-item" v-if="selectedLog.errorMessage">
            <label>错误信息:</label>
            <span class="error-text">{{ selectedLog.errorMessage }}</span>
          </div>
          <div class="detail-item">
            <label>执行时间:</label>
            <span>{{ selectedLog.executionTime }}ms</span>
          </div>
          <div class="detail-item">
            <label>操作时间:</label>
            <span>{{ formatDateTime(selectedLog.operationTime) }}</span>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-outline" @click="showDetailModal = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'LogManagement',
  data() {
    return {
      activeTab: 'login',
      
      // 登录日志相关
      loginLogs: [],
      loginLogsLoading: false,
      loginStatistics: null,
      currentLoginPage: 1,
      pageSize: 20,
      totalLoginPages: 1,
      totalLoginItems: 0,
      loginFilters: {
        userId: '',
        status: '',
        startTime: '',
        endTime: ''
      },
      
      // 操作日志相关
      operationLogs: [],
      operationLogsLoading: false,
      currentOperationPage: 1,
      totalOperationPages: 1,
      totalOperationItems: 0,
      operationFilters: {
        userId: '',
        operationType: '',
        module: '',
        status: '',
        startTime: '',
        endTime: ''
      },
      
      // 详情弹窗
      showDetailModal: false,
      selectedLog: null
    }
  },
  mounted() {
    this.loadLoginLogs()
    this.loadLoginStatistics()
    this.loadOperationLogs()
  },
  methods: {
    // 加载登录日志
    async loadLoginLogs() {
      this.loginLogsLoading = true
      try {
        const params = {
          page: this.currentLoginPage - 1,
          size: this.pageSize
        }
        
        if (this.loginFilters.userId) {
          params.userId = this.loginFilters.userId
        }
        if (this.loginFilters.status) {
          params.status = this.loginFilters.status
        }
        if (this.loginFilters.startTime) {
          params.startTime = this.formatDateTimeForApi(this.loginFilters.startTime)
        }
        if (this.loginFilters.endTime) {
          params.endTime = this.formatDateTimeForApi(this.loginFilters.endTime)
        }
        
        const response = await apiClient.get('/api/admin/logs/login', { params })
        
        if (response.data.success) {
          this.loginLogs = response.data.data || []
          this.totalLoginItems = response.data.totalElements || 0
          this.totalLoginPages = response.data.totalPages || 1
        } else {
          console.error('加载登录日志失败:', response.data.message)
          this.loginLogs = []
        }
      } catch (error) {
        console.error('加载登录日志错误:', error)
        this.loginLogs = []
      } finally {
        this.loginLogsLoading = false
      }
    },
    
    // 加载登录统计
    async loadLoginStatistics() {
      try {
        const params = {}
        if (this.loginFilters.startTime) {
          params.startTime = this.formatDateTimeForApi(this.loginFilters.startTime)
        }
        if (this.loginFilters.endTime) {
          params.endTime = this.formatDateTimeForApi(this.loginFilters.endTime)
        }
        
        const response = await apiClient.get('/api/admin/logs/login/statistics', { params })
        
        if (response.data.success) {
          this.loginStatistics = response.data.data || {}
        }
      } catch (error) {
        console.error('加载登录统计错误:', error)
      }
    },
    
    // 加载操作日志
    async loadOperationLogs() {
      this.operationLogsLoading = true
      try {
        const params = {
          page: this.currentOperationPage - 1,
          size: this.pageSize
        }
        
        if (this.operationFilters.userId) {
          params.userId = this.operationFilters.userId
        }
        if (this.operationFilters.operationType) {
          params.operationType = this.operationFilters.operationType
        }
        if (this.operationFilters.module) {
          params.module = this.operationFilters.module
        }
        if (this.operationFilters.status) {
          params.status = this.operationFilters.status
        }
        if (this.operationFilters.startTime) {
          params.startTime = this.formatDateTimeForApi(this.operationFilters.startTime)
        }
        if (this.operationFilters.endTime) {
          params.endTime = this.formatDateTimeForApi(this.operationFilters.endTime)
        }
        
        const response = await apiClient.get('/api/admin/logs/operation', { params })
        
        if (response.data.success) {
          this.operationLogs = response.data.data || []
          this.totalOperationItems = response.data.totalElements || 0
          this.totalOperationPages = response.data.totalPages || 1
        } else {
          console.error('加载操作日志失败:', response.data.message)
          this.operationLogs = []
        }
      } catch (error) {
        console.error('加载操作日志错误:', error)
        this.operationLogs = []
      } finally {
        this.operationLogsLoading = false
      }
    },
    
    // 搜索登录日志
    searchLoginLogs() {
      this.currentLoginPage = 1
      this.loadLoginLogs()
      this.loadLoginStatistics()
    },
    
    // 搜索操作日志
    searchOperationLogs() {
      this.currentOperationPage = 1
      this.loadOperationLogs()
    },
    
    // 重置登录日志筛选
    resetLoginFilters() {
      this.loginFilters = {
        userId: '',
        status: '',
        startTime: '',
        endTime: ''
      }
      this.currentLoginPage = 1
      this.loadLoginLogs()
      this.loadLoginStatistics()
    },
    
    // 重置操作日志筛选
    resetOperationFilters() {
      this.operationFilters = {
        userId: '',
        operationType: '',
        module: '',
        status: '',
        startTime: '',
        endTime: ''
      }
      this.currentOperationPage = 1
      this.loadOperationLogs()
    },
    
    // 切换登录日志页码
    changeLoginPage(page) {
      if (page >= 1 && page <= this.totalLoginPages) {
        this.currentLoginPage = page
        this.loadLoginLogs()
      }
    },
    
    // 切换操作日志页码
    changeOperationPage(page) {
      if (page >= 1 && page <= this.totalOperationPages) {
        this.currentOperationPage = page
        this.loadOperationLogs()
      }
    },
    
    // 显示操作日志详情
    showOperationDetail(log) {
      this.selectedLog = log
      this.showDetailModal = true
    },
    
    // 格式化日期时间
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '-'
      try {
        const date = new Date(dateTimeStr)
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit'
        })
      } catch (e) {
        return dateTimeStr
      }
    },
    
    // 格式化日期时间为API格式
    formatDateTimeForApi(dateTimeStr) {
      if (!dateTimeStr) return ''
      // 将本地日期时间转换为ISO格式
      const date = new Date(dateTimeStr)
      return date.toISOString()
    },
    
    // 截断URL显示
    truncateUrl(url) {
      if (!url) return '-'
      if (url.length > 50) {
        return url.substring(0, 50) + '...'
      }
      return url
    },
    
    // 获取操作类型样式类
    getOperationTypeClass(type) {
      const typeMap = {
        'CREATE': 'create',
        'UPDATE': 'update',
        'DELETE': 'delete',
        'QUERY': 'query',
        'UPLOAD': 'upload',
        'DOWNLOAD': 'download'
      }
      return typeMap[type] || 'default'
    },
    
    // 格式化JSON
    formatJson(jsonStr) {
      if (!jsonStr) return '-'
      try {
        const obj = JSON.parse(jsonStr)
        return JSON.stringify(obj, null, 2)
      } catch (e) {
        return jsonStr
      }
    },
    
    // 导出登录日志为Excel
    async exportLoginLogs() {
      try {
        const params = {}
        
        if (this.loginFilters.userId) {
          params.userId = this.loginFilters.userId
        }
        if (this.loginFilters.status) {
          params.status = this.loginFilters.status
        }
        if (this.loginFilters.startTime) {
          params.startTime = this.formatDateTimeForApi(this.loginFilters.startTime)
        }
        if (this.loginFilters.endTime) {
          params.endTime = this.formatDateTimeForApi(this.loginFilters.endTime)
        }
        
        const response = await apiClient.get('/api/admin/logs/login/export', {
          params,
          responseType: 'blob'
        })
        
        // 创建下载链接
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        
        // 从响应头获取文件名，如果没有则使用默认名称
        const contentDisposition = response.headers['content-disposition']
        let fileName = '登录日志.xlsx'
        if (contentDisposition) {
          const fileNameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
          if (fileNameMatch && fileNameMatch[1]) {
            fileName = decodeURIComponent(fileNameMatch[1].replace(/['"]/g, ''))
          }
        }
        
        link.setAttribute('download', fileName)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        
        alert('导出成功')
      } catch (error) {
        console.error('导出登录日志失败:', error)
        alert('导出失败: ' + (error.response?.data?.message || error.message))
      }
    },
    
    // 导出操作日志为Excel
    async exportOperationLogs() {
      try {
        const params = {}
        
        if (this.operationFilters.userId) {
          params.userId = this.operationFilters.userId
        }
        if (this.operationFilters.operationType) {
          params.operationType = this.operationFilters.operationType
        }
        if (this.operationFilters.module) {
          params.module = this.operationFilters.module
        }
        if (this.operationFilters.status) {
          params.status = this.operationFilters.status
        }
        if (this.operationFilters.startTime) {
          params.startTime = this.formatDateTimeForApi(this.operationFilters.startTime)
        }
        if (this.operationFilters.endTime) {
          params.endTime = this.formatDateTimeForApi(this.operationFilters.endTime)
        }
        
        const response = await apiClient.get('/api/admin/logs/operation/export', {
          params,
          responseType: 'blob'
        })
        
        // 创建下载链接
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        
        // 从响应头获取文件名，如果没有则使用默认名称
        const contentDisposition = response.headers['content-disposition']
        let fileName = '操作日志.xlsx'
        if (contentDisposition) {
          const fileNameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
          if (fileNameMatch && fileNameMatch[1]) {
            fileName = decodeURIComponent(fileNameMatch[1].replace(/['"]/g, ''))
          }
        }
        
        link.setAttribute('download', fileName)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        
        alert('导出成功')
      } catch (error) {
        console.error('导出操作日志失败:', error)
        alert('导出失败: ' + (error.response?.data?.message || error.message))
      }
    }
  }
}
</script>

<style scoped>
.log-management {
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

/* 标签页 */
.tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  border-bottom: 2px solid #e8e8e8;
}

.tab-btn {
  padding: 12px 24px;
  background: none;
  border: none;
  border-bottom: 2px solid transparent;
  cursor: pointer;
  font-size: 15px;
  color: #666;
  transition: all 0.2s;
  margin-bottom: -2px;
}

.tab-btn:hover {
  color: #0071e3;
}

.tab-btn.active {
  color: #0071e3;
  border-bottom-color: #0071e3;
  font-weight: 500;
}

.tab-btn i {
  margin-right: 8px;
}

/* 日志内容 */
.log-content {
  background: #ffffff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #e8e8e8;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
}

.filter-input,
.filter-select {
  padding: 6px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  min-width: 150px;
}

.filter-input:focus,
.filter-select:focus {
  outline: none;
  border-color: #0071e3;
}

.btn {
  padding: 8px 16px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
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

.btn-success {
  background: #28a745;
  color: white;
}

.btn-success:hover {
  background: #218838;
}

.btn-success:disabled {
  background: #6c757d;
  cursor: not-allowed;
  opacity: 0.6;
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.success {
  background: #d4edda;
  color: #155724;
}

.stat-icon.failed {
  background: #f8d7da;
  color: #721c24;
}

.stat-icon.users {
  background: #d1ecf1;
  color: #0c5460;
}

.stat-info h3 {
  margin: 0 0 4px 0;
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
}

.stat-info p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

/* 表格 */
.table-container {
  overflow-x: auto;
  margin-bottom: 24px;
}

.log-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.log-table thead {
  background: #f8f9fa;
}

.log-table th {
  padding: 12px;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 2px solid #e8e8e8;
  white-space: nowrap;
}

.log-table td {
  padding: 12px;
  border-bottom: 1px solid #e8e8e8;
  color: #666;
}

.log-table tbody tr:hover {
  background: #f8f9fa;
}

.loading-cell,
.empty-cell {
  text-align: center;
  padding: 40px !important;
  color: #999;
}

/* 状态标签 */
.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: #d4edda;
  color: #155724;
}

.status-badge.failed {
  background: #f8d7da;
  color: #721c24;
}

/* 操作类型标签 */
.type-badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge.create {
  background: #d1ecf1;
  color: #0c5460;
}

.type-badge.update {
  background: #fff3cd;
  color: #856404;
}

.type-badge.delete {
  background: #f8d7da;
  color: #721c24;
}

.type-badge.query {
  background: #d4edda;
  color: #155724;
}

.type-badge.upload,
.type-badge.download {
  background: #d1ecf1;
  color: #0c5460;
}

.type-badge.default {
  background: #e2e3e5;
  color: #383d41;
}

.url-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.btn-detail {
  background: none;
  border: none;
  color: #0071e3;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.2s;
}

.btn-detail:hover {
  background: #f0f7ff;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  border-color: #0071e3;
  color: #0071e3;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

/* 弹窗 */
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
  border-radius: 8px;
  max-width: 800px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e8e8e8;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.modal-close {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
  padding: 4px;
  border-radius: 4px;
  transition: background 0.2s;
}

.modal-close:hover {
  background: #f5f5f5;
}

.modal-body {
  padding: 24px;
}

.detail-item {
  margin-bottom: 16px;
}

.detail-item label {
  display: inline-block;
  width: 120px;
  font-weight: 500;
  color: #333;
  vertical-align: top;
}

.detail-item span {
  color: #666;
}

.url-text {
  word-break: break-all;
  display: inline-block;
  max-width: 600px;
}

.params-text {
  background: #f8f9fa;
  padding: 12px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 200px;
  overflow-y: auto;
  margin: 8px 0 0 0;
  white-space: pre-wrap;
  word-break: break-all;
}

.user-agent-text {
  word-break: break-all;
  display: inline-block;
  max-width: 600px;
}

.error-text {
  color: #dc3545;
  word-break: break-all;
}

.modal-footer {
  padding: 16px 24px;
  border-top: 1px solid #e8e8e8;
  display: flex;
  justify-content: flex-end;
}

/* 响应式 */
@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
  }
  
  .filter-group {
    width: 100%;
  }
  
  .filter-input,
  .filter-select {
    flex: 1;
  }
  
  .log-table {
    font-size: 12px;
  }
  
  .log-table th,
  .log-table td {
    padding: 8px;
  }
}
</style>

