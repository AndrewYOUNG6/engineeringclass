<template>
  <div class="role-management">
    <div class="page-header">
      <h2>权限管理</h2>
      <p>管理系统角色和权限，创建新角色并分配权限</p>
    </div>

    <div class="management-content">
      <!-- 操作栏 -->
      <div class="action-bar">
        <button @click="showCreateModal = true" class="btn-create">创建新角色</button>
        <button @click="loadRoles" class="btn-refresh">刷新</button>
      </div>

      <!-- 角色列表 -->
      <div class="role-list">
        <div v-for="role in roles" :key="role.id" class="role-card">
          <div class="role-header">
            <div class="role-info">
              <h3>{{ role.name }}</h3>
              <p class="role-code">{{ role.code }}</p>
              <p class="role-description">{{ role.description || '暂无描述' }}</p>
              <span v-if="role.isDefault" class="default-badge">默认角色</span>
            </div>
            <div class="role-actions">
              <button @click="editRole(role)" class="btn-edit">编辑</button>
              <button 
                v-if="!role.isDefault" 
                @click="deleteRole(role)" 
                class="btn-delete"
              >
                删除
              </button>
            </div>
          </div>
          <div class="permissions-section">
            <h4>权限列表：</h4>
            <div class="permissions-grid">
              <span 
                v-for="permission in role.permissions" 
                :key="permission.id"
                class="permission-badge"
              >
                {{ permission.name }}
              </span>
              <span v-if="!role.permissions || role.permissions.length === 0" class="no-permission">
                暂无权限
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 创建/编辑角色模态框 -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ showEditModal ? '编辑角色' : '创建新角色' }}</h3>
          <button @click="closeModal" class="modal-close">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>角色名称 *</label>
            <input 
              v-model="form.name" 
              type="text" 
              placeholder="请输入角色名称"
              :disabled="editingRole && editingRole.isDefault"
            />
          </div>
          <div class="form-group">
            <label>角色代码 *</label>
            <input 
              v-model="form.code" 
              type="text" 
              placeholder="请输入角色代码（英文大写，如：CUSTOM_ROLE）"
              :disabled="editingRole && editingRole.isDefault"
            />
          </div>
          <div class="form-group">
            <label>角色描述</label>
            <textarea 
              v-model="form.description" 
              placeholder="请输入角色描述"
              rows="3"
            ></textarea>
          </div>
          <div class="form-group">
            <label>分配权限 *</label>
            <div class="permissions-checkbox-list">
              <label 
                v-for="permission in allPermissions" 
                :key="permission.id"
                class="checkbox-item"
              >
                <input 
                  type="checkbox" 
                  :value="permission.id"
                  v-model="form.permissionIds"
                />
                <span>{{ permission.name }}</span>
                <small>{{ permission.description }}</small>
              </label>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn-cancel">取消</button>
          <button @click="saveRole" class="btn-save" :disabled="!isFormValid">
            {{ showEditModal ? '保存' : '创建' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'RoleManagement',
  data() {
    return {
      roles: [],
      allPermissions: [],
      showCreateModal: false,
      showEditModal: false,
      editingRole: null,
      form: {
        name: '',
        code: '',
        description: '',
        permissionIds: []
      }
    }
  },
  computed: {
    isFormValid() {
      return this.form.name.trim() !== '' && 
             this.form.code.trim() !== '' &&
             this.form.permissionIds.length > 0
    }
  },
  mounted() {
    this.loadRoles()
    this.loadPermissions()
  },
  methods: {
    async loadRoles() {
      try {
        const response = await apiClient.get('/api/admin/roles')
        if (response.data.success) {
          this.roles = response.data.data
        } else {
          alert('加载角色列表失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('加载角色列表失败:', error)
        alert('加载角色列表失败，请检查网络连接')
      }
    },
    async loadPermissions() {
      try {
        const response = await apiClient.get('/api/admin/roles/permissions')
        if (response.data.success) {
          this.allPermissions = response.data.data
        } else {
          alert('加载权限列表失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('加载权限列表失败:', error)
        alert('加载权限列表失败，请检查网络连接')
      }
    },
    editRole(role) {
      this.editingRole = role
      this.form = {
        name: role.name,
        code: role.code,
        description: role.description || '',
        permissionIds: role.permissions ? role.permissions.map(p => p.id) : []
      }
      this.showEditModal = true
    },
    async saveRole() {
      if (!this.isFormValid) {
        alert('请填写完整信息并至少选择一个权限')
        return
      }

      try {
        const url = this.showEditModal 
          ? `/api/admin/roles/${this.editingRole.id}`
          : '/api/admin/roles'
        const method = this.showEditModal ? 'put' : 'post'
        
        const response = await apiClient[method](url, {
          name: this.form.name,
          code: this.form.code,
          description: this.form.description,
          permissionIds: this.form.permissionIds
        })

        if (response.data.success) {
          alert(this.showEditModal ? '更新角色成功' : '创建角色成功')
          this.closeModal()
          this.loadRoles()
        } else {
          alert('操作失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('保存角色失败:', error)
        alert('操作失败: ' + (error.response?.data?.message || error.message))
      }
    },
    async deleteRole(role) {
      if (!confirm(`确定要删除角色"${role.name}"吗？此操作不可恢复。`)) {
        return
      }

      try {
        const response = await apiClient.delete(`/api/admin/roles/${role.id}`)
        if (response.data.success) {
          alert('删除角色成功')
          this.loadRoles()
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除角色失败:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    },
    closeModal() {
      this.showCreateModal = false
      this.showEditModal = false
      this.editingRole = null
      this.form = {
        name: '',
        code: '',
        description: '',
        permissionIds: []
      }
    }
  }
}
</script>

<style scoped>
.role-management {
  padding: 2rem;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 2rem;
}

.page-header h2 {
  font-size: 2.4rem;
  color: #1a1a1a;
  margin-bottom: 0.5rem;
}

.page-header p {
  color: #666;
  font-size: 1.4rem;
}

.management-content {
  background: white;
  border-radius: 1.2rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.action-bar {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
}

.btn-create, .btn-refresh {
  padding: 0.8rem 1.6rem;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-create {
  background: #0a84ff;
  color: white;
}

.btn-create:hover {
  background: #0b61a4;
}

.btn-refresh {
  background: #f0f2f5;
  color: #1a1a1a;
}

.btn-refresh:hover {
  background: #e4e6e9;
}

.role-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.role-card {
  border: 1px solid #eaecef;
  border-radius: 1.2rem;
  padding: 1.5rem;
  background: #fafbfc;
}

.role-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

.role-info h3 {
  font-size: 1.8rem;
  color: #1a1a1a;
  margin-bottom: 0.5rem;
}

.role-code {
  color: #666;
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
}

.role-description {
  color: #666;
  font-size: 1.4rem;
  margin-bottom: 0.5rem;
}

.default-badge {
  display: inline-block;
  padding: 0.2rem 0.8rem;
  background: #52c41a;
  color: white;
  border-radius: 0.4rem;
  font-size: 1.2rem;
}

.role-actions {
  display: flex;
  gap: 0.8rem;
}

.btn-edit, .btn-delete {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.3rem;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-edit {
  background: #0a84ff;
  color: white;
}

.btn-edit:hover {
  background: #0b61a4;
}

.btn-delete {
  background: #f5222d;
  color: white;
}

.btn-delete:hover {
  background: #cf1322;
}

.permissions-section {
  margin-top: 1.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid #eaecef;
}

.permissions-section h4 {
  font-size: 1.4rem;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.permissions-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 0.8rem;
}

.permission-badge {
  padding: 0.4rem 1rem;
  background: #e6f7ff;
  color: #0a84ff;
  border-radius: 0.6rem;
  font-size: 1.3rem;
}

.no-permission {
  color: #999;
  font-size: 1.3rem;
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
  border-radius: 1.2rem;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2rem;
  border-bottom: 1px solid #eaecef;
}

.modal-header h3 {
  font-size: 2rem;
  color: #1a1a1a;
}

.modal-close {
  background: none;
  border: none;
  font-size: 2.4rem;
  color: #666;
  cursor: pointer;
  padding: 0;
  width: 3rem;
  height: 3rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-body {
  padding: 2rem;
}

.form-group {
  margin-bottom: 2rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.8rem;
  font-size: 1.4rem;
  color: #1a1a1a;
  font-weight: 500;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 1rem;
  border: 1px solid #eaecef;
  border-radius: 0.8rem;
  font-size: 1.4rem;
}

.form-group input:disabled {
  background: #f5f7fa;
  color: #999;
}

.permissions-checkbox-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  max-height: 300px;
  overflow-y: auto;
  padding: 1rem;
  background: #fafbfc;
  border-radius: 0.8rem;
}

.checkbox-item {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  padding: 1rem;
  background: white;
  border-radius: 0.6rem;
  cursor: pointer;
  transition: all 0.3s;
}

.checkbox-item:hover {
  background: #f0f2f5;
}

.checkbox-item input[type="checkbox"] {
  margin-top: 0.2rem;
  width: 1.6rem;
  height: 1.6rem;
  cursor: pointer;
}

.checkbox-item span {
  font-size: 1.4rem;
  color: #1a1a1a;
  font-weight: 500;
}

.checkbox-item small {
  display: block;
  font-size: 1.2rem;
  color: #666;
  margin-top: 0.3rem;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  padding: 2rem;
  border-top: 1px solid #eaecef;
}

.btn-cancel, .btn-save {
  padding: 0.8rem 1.6rem;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background: #f0f2f5;
  color: #1a1a1a;
}

.btn-cancel:hover {
  background: #e4e6e9;
}

.btn-save {
  background: #0a84ff;
  color: white;
}

.btn-save:hover:not(:disabled) {
  background: #0b61a4;
}

.btn-save:disabled {
  background: #d9d9d9;
  cursor: not-allowed;
}
</style>

