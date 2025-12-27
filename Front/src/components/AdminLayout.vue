<template>
  <div class="admin-layout">
    <!-- 顶部导航栏 -->
    <nav class="admin-top-nav">
      <div class="nav-container">
        <div class="nav-logo">
          <router-link to="/" class="logo-link">
            <span>研途管理后台</span>
          </router-link>
        </div>
        <div class="nav-actions">
          <span class="admin-welcome">欢迎，{{ userRole === 'ADMIN' ? '管理员' : '老师' }}</span>
          <button class="logout-btn" @click="logout">
            <i class="fas fa-sign-out-alt"></i>
            退出登录
          </button>
        </div>
      </div>
    </nav>

    <div class="layout-container">
      <!-- 左侧导航栏 -->
      <aside class="admin-side-nav">
        <div class="side-nav-header">
          <h3 class="side-nav-title">管理功能</h3>
        </div>
        <ul class="side-nav-menu">
          <li v-for="item in menuItems" :key="item.to" class="side-nav-item">
            <router-link 
              v-if="hasPermission(item)"
              :to="item.to" 
              class="side-nav-link"
              active-class="active"
              exact-active-class="active"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              {{ item.text }}
            </router-link>
            <div 
              v-else
              class="side-nav-link disabled"
              :title="'没有权限访问'"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              {{ item.text }}
              <span class="no-permission-badge">无权限</span>
            </div>
          </li>
        </ul>
      </aside>

      <!-- 右侧内容区 -->
      <main class="admin-main-content">
        <div class="content-wrapper">
          <router-view></router-view>
        </div>
      </main>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AdminLayout',
  data() {
    return {
      userRole: '',
      userPermissions: [],
      menuItems: [
        { to: '/admin/overview', icon: '📊', text: '系统概览', permission: null }, // 系统概览不需要特定权限，有管理权限即可
        { to: '/admin/users', icon: '👥', text: '用户管理', permission: 'USER_MANAGEMENT' },
        { to: '/admin/logs', icon: '📋', text: '日志监控', permission: 'LOG_MONITORING' },
        { to: '/admin/feedbacks', icon: '💬', text: '意见反馈管理', permission: 'FEEDBACK_MANAGEMENT' },
        { to: '/admin/resources', icon: '📚', text: '学习资源管理', permission: 'RESOURCE_MANAGEMENT' },
        { to: '/admin/questions', icon: '❓', text: '问题管理', permission: 'QUESTION_MANAGEMENT' },
        { to: '/admin/exams', icon: '📝', text: '考试管理', permission: 'EXAM_MANAGEMENT' },
        { to: '/admin/carousel', icon: '🖼️', text: '轮播图管理', permission: 'CAROUSEL_MANAGEMENT' },
        { to: '/admin/announcements', icon: '📢', text: '公告管理', permission: 'ANNOUNCEMENT_MANAGEMENT' },
        { to: '/admin/roles', icon: '🔐', text: '权限管理', permission: 'USER_MANAGEMENT' }, // 权限管理需要用户管理权限
        { to: '/admin/settings', icon: '⚙️', text: '系统设置', permission: null } // 系统设置不需要特定权限
      ]
    }
  },
  created() {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || localStorage.getItem('user') || '{}');
    this.userRole = userInfo.role?.toUpperCase() || 'GUEST';
    
    // 从用户信息中获取权限列表
    // 权限可能在登录响应中，需要从localStorage获取
    // 如果登录时保存了permissions，则使用；否则尝试从userInfo中获取
    if (userInfo.permissions) {
      this.userPermissions = Array.isArray(userInfo.permissions) ? userInfo.permissions : [];
      console.log('从userInfo获取权限列表:', this.userPermissions);
    } else {
      // 如果没有权限信息，尝试从localStorage的permissions键获取
      try {
        const permissionsStr = localStorage.getItem('permissions');
        if (permissionsStr) {
          const parsed = JSON.parse(permissionsStr);
          this.userPermissions = Array.isArray(parsed) ? parsed : [];
          console.log('从localStorage获取权限列表:', this.userPermissions);
        }
      } catch (e) {
        console.error('解析权限信息失败:', e);
        this.userPermissions = [];
      }
    }
    
    // 调试：打印所有菜单项和权限检查结果
    console.log('用户权限列表:', this.userPermissions);
    console.log('菜单项:', this.menuItems);
  },
  methods: {
    hasPermission(item) {
      // 如果菜单项不需要特定权限（permission为null），则允许访问
      if (item.permission === null) {
        return true;
      }
      // 如果用户没有任何权限，不允许访问需要权限的菜单
      if (!this.userPermissions || this.userPermissions.length === 0) {
        return false;
      }
      // 检查用户是否有该权限
      return this.userPermissions.includes(item.permission);
    },
    logout() {
      // 清除本地存储的用户信息
      localStorage.removeItem('user');
      localStorage.removeItem('userInfo');
      localStorage.removeItem('permissions');
      
      // 跳转到登录页面
      window.location.href = '/login';
    }
  }
}
</script>

<style scoped>
/* 现代化样式重置 */
* {
  box-sizing: border-box;
}

.admin-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* 顶部导航栏 - 现代化设计 */
.admin-top-nav {
  background: #ffffff;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border-bottom: 1px solid #e8e8e8;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.nav-logo .logo-link {
  color: #2c3e50;
  text-decoration: none;
  font-size: 1.8rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
}

.nav-logo .logo-link:hover {
  color: #3498db;
  transform: translateY(-1px);
}

.nav-logo .logo-link::before {
  content: '🎯';
  font-size: 1.6rem;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

.admin-welcome {
  color: #666;
  font-size: 14px;
}

.logout-btn {
  background: #e74c3c;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.logout-btn:hover {
  background: #c0392b;
  transform: translateY(-1px);
}

/* 布局容器 */
.layout-container {
  flex: 1;
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  padding: 20px 40px;
  gap: 30px;
}

/* 侧边导航栏 - 现代化设计 */
.admin-side-nav {
  width: 280px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 24px 0;
  height: fit-content;
  position: sticky;
  top: 90px;
  margin: 20px 0;
  border: 1px solid #e8e8e8;
  transition: box-shadow 0.3s ease;
}

.admin-side-nav:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.side-nav-header {
  padding: 0 24px 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
}

.side-nav-title {
  margin: 0;
  font-size: 1.3rem;
  color: #2c3e50;
  font-weight: 600;
  text-align: center;
}

.side-nav-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.side-nav-item {
  margin: 0;
  padding: 0;
  list-style: none;
}

.side-nav-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 24px;
  color: #666;
  text-decoration: none;
  font-size: 15px;
  font-weight: 500;
  border-radius: 8px;
  margin: 4px 12px;
  transition: background-color 0.3s ease, color 0.3s ease;
  position: relative;
  z-index: 1;
  cursor: pointer;
  box-sizing: border-box;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.side-nav-link:hover {
  background-color: #f8f9fa;
  color: #3498db;
}

.side-nav-link.active {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.side-nav-link.active .nav-icon {
  filter: brightness(1.2);
}

.nav-icon {
  font-size: 1.2rem;
  width: 24px;
  text-align: center;
  transition: transform 0.3s ease;
}

.side-nav-link:hover .nav-icon {
  transform: scale(1.1);
}

.side-nav-link.disabled {
  cursor: not-allowed;
  opacity: 0.5;
  background-color: #f5f5f5;
  color: #999;
  position: relative;
}

.side-nav-link.disabled:hover {
  background-color: #f5f5f5;
  color: #999;
}

.no-permission-badge {
  margin-left: auto;
  padding: 2px 8px;
  background-color: #ff4d4f;
  color: white;
  border-radius: 4px;
  font-size: 11px;
  font-weight: normal;
}

/* 主内容区域 */
.admin-main-content {
  flex: 1;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  min-height: calc(100vh - 110px);
  overflow: hidden;
}

.content-wrapper {
  padding: 32px;
  height: 100%;
  overflow-y: auto;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .layout-container {
    flex-direction: column;
    padding: 20px;
  }
  
  .admin-side-nav {
    width: 100%;
    position: relative;
    top: 0;
    margin: 0 0 20px 0;
  }
  
  .nav-container {
    padding: 0 20px;
  }
}

@media (max-width: 768px) {
  .nav-container {
    padding: 0 15px;
  }
  
  .layout-container {
    padding: 15px;
  }
  
  .content-wrapper {
    padding: 20px;
  }
  
  .nav-menu {
    display: none;
  }
}
</style>