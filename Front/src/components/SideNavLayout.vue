<template>
  <div class="side-nav-layout">
    <!-- 顶部导航栏 -->
    <nav class="top-nav">
      <div class="nav-container">
        <div class="nav-logo">
          <router-link to="/" class="logo-link">
            <span>研途</span>
          </router-link>
        </div>
        <div class="nav-menu">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/resources" class="nav-link">题库</router-link>
          <router-link to="/learning-path" class="nav-link">学习路径</router-link>
          <router-link to="/profile" class="nav-link">个人中心</router-link>
        </div>
      </div>
    </nav>

    <div class="layout-container">
      <!-- 左侧导航栏 -->
      <aside class="side-nav">
        <div class="side-nav-header">
          <h3 class="side-nav-title">{{ navTitle }}</h3>
        </div>
        <ul class="side-nav-menu">
          <li 
            v-for="item in navItems" 
            :key="item.path"
            class="side-nav-item"
          >
            <router-link 
              :to="item.path" 
              class="side-nav-link"
              :class="{ active: $route.path === item.path }"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              {{ item.title }}
            </router-link>
          </li>
        </ul>
      </aside>

      <!-- 右侧内容区 -->
      <main class="main-content">
        <div class="content-wrapper">
          <slot></slot>
        </div>
      </main>
    </div>

    <!-- 底部页脚 -->
    <AppFooter />
  </div>
</template>

<script>
import AppFooter from './AppFooter.vue'

export default {
  name: 'SideNavLayout',
  components: {
    AppFooter
  },
  props: {
    navTitle: {
      type: String,
      required: true
    },
    navItems: {
      type: Array,
      required: true
    }
  }
}
</script>

<style scoped>
/* Apple风格样式重置 */
* {
  box-sizing: border-box;
}

.side-nav-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f7;
}

/* 顶部导航栏 - Apple风格 */
.top-nav {
  background: #ffffff;
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  border-bottom: 1px solid #e3e3e3;
  transition: background-color 0.3s ease;
}

.top-nav:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08); /* 简化阴影 */
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 80px;
}

.nav-logo .logo-link {
  color: #1a202c;
  text-decoration: none;
  font-size: 1.8rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
}

.nav-logo .logo-link:hover {
  color: #007aff;
  transform: translateY(-1px);
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.nav-logo .logo-link::before {
  content: '✨';
  font-size: 1.6rem;
  filter: drop-shadow(0 2px 4px rgba(102, 126, 234, 0.3));
}

.nav-menu {
  display: flex;
  gap: 24px;
  align-items: center;
}

.nav-link {
  color: #4a5568;
  text-decoration: none;
  font-weight: 600;
  padding: 12px 20px;
  border-radius: 12px;
  transition: color 0.2s ease, background-color 0.2s ease;
  position: relative;
}

.nav-link:hover {
  color: #667eea;
  background-color: rgba(102, 126, 234, 0.05);
}

.nav-link.router-link-active {
  color: white;
  background-color: #667eea; /* 简化为纯色背景 */
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2); /* 简化阴影 */
}

/* 布局容器 */
.layout-container {
  flex: 1;
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  padding: 20px 40px;
  gap: 40px;
}

/* 侧边导航栏 - Apple风格 */
.side-nav {
  width: 320px;
  background: #ffffff;
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-radius: 18px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 24px 0;
  height: fit-content;
  position: sticky;
  top: 100px;
  margin: 20px 0;
  border: 1px solid #e3e3e3;
  transition: box-shadow 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.side-nav:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.side-nav-header {
  padding: 0 32px 24px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.1);
  margin-bottom: 24px;
}

.side-nav-title {
  color: #1a202c;
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.side-nav-title::before {
  content: '🎯';
  font-size: 1.6rem;
  filter: drop-shadow(0 2px 4px rgba(102, 126, 234, 0.3));
}

.side-nav-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.side-nav-item {
  margin: 0;
}

.side-nav-link {
  display: flex;
  align-items: center;
  padding: 18px 32px;
  color: #4a5568;
  text-decoration: none;
  transition: color 0.2s ease, background-color 0.2s ease, border-color 0.2s ease;
  border-left: 4px solid transparent;
  font-weight: 600;
  position: relative;
}

.side-nav-link:hover {
  background: rgba(0, 122, 255, 0.04);
  color: #007aff;
  border-left-color: #007aff;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.side-nav-link.active {
  background: rgba(0, 122, 255, 0.08);
  color: #007aff;
  border-left-color: #007aff;
  font-weight: 700;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.nav-icon {
  margin-right: 16px;
  font-size: 1.4rem;
  width: 28px;
  text-align: center;
}

/* 主内容区 - Apple风格 */
.main-content {
  flex: 1;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  min-height: 600px;
  margin: 20px 0;
  border: 1px solid #e3e3e3;
  transition: box-shadow 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.main-content:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
}

.content-wrapper {
  padding: 40px;
}

/* 响应式设计 - 现代化适配 */
@media (max-width: 1200px) {
  .layout-container {
    max-width: 1200px;
    padding: 0 20px;
    gap: 30px;
  }
  
  .nav-container {
    padding: 0 30px;
  }
  
  .side-nav {
    width: 300px;
  }
}

@media (max-width: 1024px) {
  .nav-container {
    padding: 0 20px;
  }
  
  .layout-container {
    flex-direction: column;
    padding: 0 20px;
    gap: 20px;
  }
  
  .side-nav {
    width: 100%;
    position: static;
    margin: 20px 0;
    padding: 24px 0;
  }
  
  .side-nav-menu {
    display: flex;
    overflow-x: auto;
    padding: 0 20px;
    gap: 12px;
    scrollbar-width: none; /* Firefox */
  }
  
  .side-nav-menu::-webkit-scrollbar {
    display: none; /* Chrome, Safari */
  }
  
  .side-nav-link {
    white-space: nowrap;
    padding: 16px 24px;
    border-radius: 12px;
    border-left: none;
    border-bottom: 4px solid transparent;
    min-width: fit-content;
  }
  
  .side-nav-link:hover,
  .side-nav-link.active {
    border-left: none;
    border-bottom-color: #667eea;
    transform: translateY(-4px);
  }
  
  .main-content {
    margin: 20px 0;
    padding: 30px;
  }
  
  .content-wrapper {
    padding: 30px;
  }
}

@media (max-width: 768px) {
  .nav-container {
    padding: 0 16px;
    height: 70px;
  }
  
  .nav-logo .logo-link {
    font-size: 1.6rem;
  }
  
  .nav-menu {
    gap: 16px;
  }
  
  .nav-link {
    padding: 10px 16px;
    font-size: 0.95rem;
    border-radius: 10px;
  }
  
  .layout-container {
    padding: 0 16px;
    gap: 16px;
  }
  
  .side-nav {
    padding: 20px 0;
    margin: 16px 0;
    border-radius: 20px;
  }
  
  .side-nav-header {
    padding: 0 20px 20px;
  }
  
  .side-nav-title {
    font-size: 1.4rem;
  }
  
  .side-nav-link {
    padding: 14px 20px;
    font-size: 0.95rem;
    gap: 12px;
  }
  
  .nav-icon {
    font-size: 1.2rem;
    width: 24px;
  }
  
  .main-content {
    padding: 24px;
    margin: 16px 0;
    border-radius: 20px;
  }
  
  .content-wrapper {
    padding: 24px;
  }
}

@media (max-width: 480px) {
  .nav-container {
    padding: 0 12px;
  }
  
  .nav-logo .logo-link {
    font-size: 1.4rem;
  }
  
  .nav-menu {
    gap: 12px;
  }
  
  .nav-link {
    padding: 8px 12px;
    font-size: 0.9rem;
  }
  
  .layout-container {
    padding: 0 12px;
  }
  
  .side-nav {
    padding: 16px 0;
    margin: 12px 0;
    border-radius: 18px;
  }
  
  .side-nav-header {
    padding: 0 16px 16px;
  }
  
  .side-nav-title {
    font-size: 1.3rem;
  }
  
  .side-nav-link {
    padding: 12px 16px;
    font-size: 0.9rem;
    gap: 10px;
  }
  
  .main-content {
    padding: 20px;
    margin: 12px 0;
    border-radius: 18px;
  }
  
  .content-wrapper {
    padding: 20px;
  }
}
</style>