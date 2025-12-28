<template>
  <div class="user-management">
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户，分配角色权限</p>
    </div>

    <div class="management-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon users"></div>
          <div class="stat-info">
            <h3>{{ userStats.totalUsers || 0 }}</h3>
            <p>总用户数</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon active"></div>
          <div class="stat-info">
            <h3>{{ userStats.activeUsers || 0 }}</h3>
            <p>活跃用户</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon students"></div>
          <div class="stat-info">
            <h3>{{ userStats.studentUsers || 0 }}</h3>
            <p>学生用户</p>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon teachers"></div>
          <div class="stat-info">
            <h3>{{ userStats.teacherUsers || 0 }}</h3>
            <p>教师用户</p>
          </div>
        </div>
      </div>

      <!-- 搜索和操作栏 -->
      <div class="action-bar">
        <div class="search-section">
          <input 
            v-model="searchQuery" 
            type="text" 
            placeholder="搜索用户名、邮箱或手机号"
            class="search-input"
            @keyup.enter="searchUsers"
          />
          <button @click="searchUsers" class="btn-search">搜索</button>
        </div>
        <div class="filter-section">
          <select v-model="roleFilter" class="filter-select">
            <option value="">全部角色</option>
            <option value="STUDENT">学生</option>
            <option value="TEACHER">教师</option>
            <option value="ADMIN">管理员</option>
          </select>
          <select v-model="statusFilter" class="filter-select">
            <option value="">全部状态</option>
            <option value="active">活跃</option>
            <option value="inactive">未激活</option>
            <option value="banned">已禁用</option>
          </select>
          <button @click="refreshData" class="btn-refresh">刷新数据</button>
        </div>
      </div>

      <!-- 用户列表 -->
      <div class="user-table-container">
        <table class="user-table">
          <thead>
            <tr>
              <th>用户ID</th>
              <th>用户名</th>
              <th>邮箱</th>
              <th>角色</th>
              <th>状态</th>
              <th>注册时间</th>
              <th>最后登录</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in userList" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.email }}</td>
              <td>
                <span :class="['role-badge', user.role.toLowerCase()]">
                  {{ formatRole(user.role) }}
                </span>
              </td>
              <td>
                <span :class="['status-badge', user.status]">
                  {{ formatStatus(user.status) }}
                </span>
              </td>
              <td>{{ formatDate(user.createdAt) }}</td>
              <td>{{ formatDate(user.lastLoginAt) }}</td>
              <td>
                <div class="action-buttons">
                  <button @click="editUser(user)" class="btn-edit">编辑</button>
                  <button @click="changeUserStatus(user)" class="btn-status">
                    {{ (user.status === 'active' || user.status === 'ACTIVE') ? '禁用' : '启用' }}
                  </button>
                  <button @click="deleteUser(user)" class="btn-delete">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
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

    <!-- 编辑用户对话框 -->
    <div v-if="showEditDialog" class="modal-overlay" @click="closeEditDialog">
      <div class="modal-dialog" @click.stop>
        <div class="modal-header">
          <h3>编辑用户信息</h3>
          <button @click="closeEditDialog" class="btn-close">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveUser">
            <div class="form-group">
              <label>用户名</label>
              <input type="text" v-model="editForm.username" disabled class="form-input disabled" />
            </div>
            <div class="form-group">
              <label>真实姓名 *</label>
              <input 
                type="text" 
                v-model="editForm.name" 
                class="form-input" 
                required
                placeholder="请输入真实姓名"
              />
            </div>
            <div class="form-group">
              <label>邮箱 *</label>
              <input 
                type="email" 
                v-model="editForm.email" 
                class="form-input" 
                required
                placeholder="请输入邮箱"
              />
            </div>
            <div class="form-group">
              <label>手机号</label>
              <input 
                type="text" 
                v-model="editForm.phoneNumber" 
                class="form-input"
                placeholder="请输入手机号"
              />
            </div>
            <div class="form-group">
              <label>角色 *</label>
              <select v-model=" editForm.role" class="form-select" required>
                <option value="STUDENT">学生</option>
                <option value="TEACHER">教师</option>
                <option value="ADMIN">管理员</option>
              </select>
            </div>
          </form>
        </div>
        <div class="modal-footer">
          <button @click="closeEditDialog" class="btn-cancel">取消</button>
          <button @click="saveUser" class="btn-save">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'UserManagement',
  data() {
    return {
      // 定时器
      refreshTimer: null,
      refreshInterval: 30000, // 30秒刷新一次
      // 用户统计数据
      userStats: {
        totalUsers: 0,
        activeUsers: 0,
        studentUsers: 0,
        teacherUsers: 0
      },
      userList: [],
      searchQuery: '',
      roleFilter: '',
      statusFilter: '',
      currentPage: 1,
      pageSize: 10,
      totalPages: 1,
      totalItems: 0,
      // 编辑对话框
      showEditDialog: false,
      editForm: {
        id: null,
        username: '',
        name: '',
        email: '',
        phoneNumber: '',
        role: 'STUDENT'
      }
    }
  },
  mounted() {
    this.loadUserStats()
    this.loadUsers()
    // 启动定时刷新
    this.startAutoRefresh()
  },
  beforeDestroy() {
    // 清理定时器
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    // 启动自动刷新
    startAutoRefresh() {
      // 清理现有定时器
      if (this.refreshTimer) {
        clearInterval(this.refreshTimer)
      }
      
      // 设置新的定时器
      this.refreshTimer = setInterval(() => {
        this.loadUserStats()
        this.loadUsers()
      }, this.refreshInterval)
    },
    
    // 手动刷新数据
    refreshData() {
      // 检查是否有$message对象及其方法
      if (this.$message && typeof this.$message === 'object' && typeof this.$message.info === 'function') {
        this.$message.info('正在刷新数据...')
      } else {
        console.log('正在刷新数据...')
      }
      this.loadUserStats()
      this.loadUsers()
    },
    
    // 加载用户统计数据
    async loadUserStats() {
      try {
        const response = await apiClient.get('/api/auth/users/stats');
        const result = response.data;
        if (result.success) {
          this.userStats = {
            totalUsers: result.data.totalUsers || 0,
            activeUsers: result.data.activeUsers || 0,
            studentUsers: result.data.studentUsers || 0,
            teacherUsers: result.data.teacherUsers || 0
          };
        } else {
          console.error('获取用户统计失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          // 显示错误信息
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取用户统计失败: ' + (result?.message || '未知错误'));
          }
        }
      } catch (error) {
        console.error('获取用户统计失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取用户统计失败: ' + (error.response?.data?.message || error.message || '未知错误'));
        }
      }
    },

    // 加载用户列表
    async loadUsers() {
      try {
        this.loading = true;
        const params = {
          page: this.currentPage - 1,
          size: this.pageSize,
          search: this.searchQuery || undefined,
          role: this.roleFilter || undefined,
          status: this.statusFilter !== 'all' ? this.statusFilter : undefined
        };
        
        const response = await apiClient.get('/api/auth/users', { params });
        const result = response.data;
        
        if (result.success) {
          this.userList = (result.data.content || []).map(user => ({
            id: user.id,
            username: user.username,
            email: user.email,
            role: user.role,
            status: user.status,
            createdAt: user.createdAt,
            lastLoginAt: user.lastLoginAt,
            profile: user.profile || {}
          }));
          this.totalItems = result.data.totalElements || 0;
          this.totalPages = result.data.totalPages || 1;
        } else {
          console.error('获取用户列表失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取用户列表失败: ' + (result?.message || '未知错误'));
          }
        }
      } catch (error) {
        console.error('获取用户列表失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取用户列表失败: ' + (error.response?.data?.message || error.message || '未知错误'));
        }
      } finally {
        this.loading = false;
      }
    },

    // 搜索用户
    searchUsers() {
      this.currentPage = 1
      this.loadUsers()
    },

    // 切换页面
    changePage(page) {
      if (page < 1 || page > this.totalPages) return
      this.currentPage = page
      this.loadUsers()
    },

    // 编辑用户
    editUser(user) {
      this.editForm = {
        id: user.id,
        username: user.username,
        name: user.profile?.name || user.name || '',
        email: user.email,
        phoneNumber: user.profile?.phoneNumber || user.phoneNumber || '',
        role: user.role
      }
      this.showEditDialog = true
    },

    // 关闭编辑对话框
    closeEditDialog() {
      this.showEditDialog = false
      this.editForm = {
        id: null,
        username: '',
        name: '',
        email: '',
        phoneNumber: '',
        role: 'STUDENT'
      }
    },

    // 保存用户
    async saveUser() {
      // 表单验证
      if (!this.editForm.name || !this.editForm.name.trim()) {
        alert('请输入真实姓名')
        return
      }
      
      if (!this.editForm.email || !this.editForm.email.trim()) {
        alert('请输入邮箱')
        return
      }

      // 验证邮箱格式
      const emailRegex = /^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\.[A-Za-z]{2,})$/
      if (!emailRegex.test(this.editForm.email)) {
        alert('邮箱格式无效')
        return
      }

      try {
        const updateData = {
          name: this.editForm.name.trim(),
          email: this.editForm.email.trim(),
          phoneNumber: this.editForm.phoneNumber ? this.editForm.phoneNumber.trim() : null,
          role: this.editForm.role
        }

        const response = await apiClient.put(`/api/auth/users/${this.editForm.id}`, updateData)
        const result = response.data

        if (result.success) {
          alert('用户信息更新成功')
          this.closeEditDialog()
          // 刷新列表
          await this.loadUsers()
          await this.loadUserStats()
        } else {
          alert(result.message || '更新用户信息失败')
        }
      } catch (error) {
        console.error('更新用户失败:', error)
        const errorMsg = error.response?.data?.message || error.message || '更新用户时发生错误'
        alert(errorMsg)
      }
    },

    // 切换用户状态
    async changeUserStatus(user) {
      try {
        const newStatus = (user.status === 'active' || user.status === 'ACTIVE') ? 'banned' : 'active'
        
        const response = await apiClient.put(`/api/auth/users/${user.id}/status`, {
          status: newStatus
        });
        const result = response.data;
        if (result.success) {
          // 优先使用 $message，如果不存在则使用 alert
          if (this.$message && typeof this.$message === 'object' && typeof this.$message.success === 'function') {
            this.$message.success('用户状态更新成功');
          } else {
            alert('用户状态更新成功');
          }
          // 自动刷新用户列表和统计信息
          await this.loadUserStats();
          await this.loadUsers();
        } else {
          console.error('更新用户状态失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          // 优先使用 $message，如果不存在则使用 alert
          if (this.$message && typeof this.$message === 'object' && typeof this.$message.error === 'function') {
            this.$message.error(result.message || '更新用户状态失败');
          } else {
            alert(result.message || '更新用户状态失败');
          }
        }
      } catch (error) {
        console.error('更新用户状态失败:', error);
        // 优先使用 $message，如果不存在则使用 alert
        if (this.$message && typeof this.$message === 'object' && typeof this.$message.error === 'function') {
          this.$message.error('更新用户状态时发生错误');
        } else {
          alert('更新用户状态时发生错误');
        }
      }
    },

    // 删除用户
    async deleteUser(user) {
      // 弹出确认对话框
      if (!confirm('确定删除该用户吗')) {
        // 点击"否"，取消操作，无需提示
        return
      }

      // 点击"是"，执行删除操作
      try {
        const response = await apiClient.delete(`/api/auth/users/${user.id}`);
        const result = response.data;
        if (result.success) {
          // 使用 alert 显示成功提示
          alert('删除成功');
          // 自动刷新用户列表和统计信息
          await this.loadUserStats();
          // 先刷新列表
          await this.loadUsers();
          // 如果当前页没有数据了，自动跳转到上一页
          if (this.userList.length === 0 && this.currentPage > 1) {
            this.currentPage = this.currentPage - 1;
            await this.loadUsers();
          }
        } else {
          console.error('删除用户失败:', result?.message || `HTTP错误! 状态: ${response.status}`);
          // 使用 alert 显示错误提示
          alert(result.message || '删除用户失败');
        }
      } catch (error) {
        console.error('删除用户失败:', error);
        // 使用 alert 显示错误提示
        alert('删除用户时发生错误');
      }
    },

    // 格式化角色显示
    formatRole(role) {
      const roleMap = {
        'STUDENT': '学生',
        'TEACHER': '教师',
        'ADMIN': '管理员'
      }
      return roleMap[role] || role
    },

    // 格式化状态显示
    formatStatus(status) {
      const statusMap = {
        'active': '活跃',
        'inactive': '未激活',
        'banned': '已禁用'
      }
      return statusMap[status] || status
    },

    // 格式化日期
    formatDate(dateString) {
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
  },
  watch: {
    roleFilter() {
      this.currentPage = 1
      this.loadUsers()
    },
    statusFilter() {
      this.currentPage = 1
      this.loadUsers()
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  color: #333;
  font-size: 28px;
  margin-bottom: 8px;
}

.page-header p {
  color: #666;
  font-size: 16px;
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
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  transition: transform 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  margin-right: 20px;
  background-size: 30px;
  background-position: center;
  background-repeat: no-repeat;
}

.stat-icon.users {
  background-color: #e3f2fd;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" fill="%231976d2" viewBox="0 0 24 24"><path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>');
}

.stat-icon.active {
  background-color: #e8f5e8;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" fill="%234caf50" viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>');
}

.stat-icon.students {
  background-color: #fff3e0;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" fill="%23ff9800" viewBox="0 0 24 24"><path d="M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82zM12 3L1 9l11 6 9-4.91V17h2V9L12 3z"/></svg>');
}

.stat-icon.teachers {
  background-color: #f3e5f5;
  background-image: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" fill="%239c27b0" viewBox="0 0 24 24"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/></svg>');
}

.stat-info h3 {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin: 0 0 4px 0;
}

.stat-info p {
  color: #666;
  font-size: 14px;
  margin: 0;
}

/* 操作栏 */
.action-bar {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.search-section {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  width: 250px;
  transition: border-color 0.3s ease;
}

.search-input:focus {
  outline: none;
  border-color: #1976d2;
}

.btn-search {
  padding: 10px 20px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.btn-search:hover {
  background: #1565c0;
}

.filter-section {
  display: flex;
  gap: 10px;
  align-items: center;
}

.filter-select {
  padding: 10px 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  cursor: pointer;
  transition: border-color 0.3s ease;
}

.filter-select:focus {
  outline: none;
  border-color: #1976d2;
}

.btn-refresh {
  padding: 10px 20px;
  background: #4caf50;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.btn-refresh:hover {
  background: #45a049;
}

/* 用户表格 */
.user-table-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow-x: auto;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th {
  background: #f5f5f5;
  padding: 15px;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 2px solid #e0e0e0;
  white-space: nowrap;
}

.user-table td {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  white-space: nowrap;
}

.user-table tr:hover {
  background: #fafafa;
}

/* 角色标签 */
.role-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}

.role-badge.student {
  background: #e3f2fd;
  color: #1976d2;
}

.role-badge.teacher {
  background: #f3e5f5;
  color: #9c27b0;
}

.role-badge.admin {
  background: #ffebee;
  color: #f44336;
}

/* 状态标签 */
.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: #e8f5e8;
  color: #4caf50;
}

.status-badge.inactive {
  background: #fff3e0;
  color: #ff9800;
}

.status-badge.banned {
  background: #ffebee;
  color: #f44336;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 8px;
}

.action-buttons button {
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-edit {
  background: #1976d2;
  color: white;
}

.btn-edit:hover {
  background: #1565c0;
}

.btn-status {
  background: #4caf50;
  color: white;
}

.btn-status:hover {
  background: #45a049;
}

.btn-delete {
  background: #f44336;
  color: white;
}

.btn-delete:hover {
  background: #d32f2f;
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
  padding: 10px 20px;
  border: 2px solid #e0e0e0;
  background: white;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  border-color: #1976d2;
  color: #1976d2;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-section,
  .filter-section {
    width: 100%;
    justify-content: center;
  }
  
  .search-input {
    flex: 1;
  }
  
  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }
  
  .user-table {
    font-size: 14px;
  }
  
  .user-table th,
  .user-table td {
    padding: 10px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}

/* 模态对话框样式 */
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

.modal-dialog {
  background: white;
  border-radius: 12px;
  padding: 0;
  max-width: 500px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.btn-close {
  background: none;
  border: none;
  font-size: 28px;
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

.btn-close:hover {
  background: #f5f5f5;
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
  font-size: 14px;
}

.form-input,
.form-select {
  width: 100%;
  padding: 10px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  transition: border-color 0.3s ease;
}

.form-input:focus,
.form-select:focus {
  outline: none;
  border-color: #1976d2;
}

.form-input.disabled {
  background: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

.modal-footer {
  padding: 16px 24px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.btn-cancel,
.btn-save {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel {
  background: #f5f5f5;
  color: #666;
}

.btn-cancel:hover {
  background: #e0e0e0;
}

.btn-save {
  background: #1976d2;
  color: white;
}

.btn-save:hover {
  background: #1565c0;
}

@media (max-width: 480px) {
  .user-management {
    padding: 15px;
  }
  
  .page-header h2 {
    font-size: 24px;
  }
  
  .stat-card {
    padding: 20px;
  }
  
  .stat-info h3 {
    font-size: 24px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>