<template>
  <aside :class="['sidebar', { 'sidebar-collapsed': collapsed }]">
    <div class="sidebar-header">
      <slot name="header">
        <div v-if="!collapsed" class="sidebar-logo">
          <Logo />
        </div>
        <button @click="toggleCollapse" class="collapse-btn">
          <i :class="['fas', collapsed ? 'fa-arrow-right' : 'fa-arrow-left']"></i>
        </button>
      </slot>
    </div>
    
    <nav class="sidebar-nav">
      <ul class="nav-list">
        <li v-for="item in menuItems" :key="item.name" class="nav-item">
          <router-link 
            :to="item.path" 
            class="nav-link" 
            :class="{ 'nav-link-active': isActive(item.path) }"
            @click="handleNavClick"
          >
            <i :class="['nav-icon', item.icon]"></i>
            <span v-if="!collapsed" class="nav-text">{{ item.name }}</span>
          </router-link>
        </li>
      </ul>
    </nav>
    
    <div class="sidebar-footer">
      <slot name="footer">
        <div v-if="!collapsed && user" class="user-info">
          <div class="user-avatar">
            <i class="fas fa-user-circle"></i>
          </div>
          <div v-if="!collapsed" class="user-details">
            <p class="user-name">{{ user.name }}</p>
            <p class="user-role">{{ user.role }}</p>
          </div>
        </div>
      </slot>
    </div>
  </aside>
</template>

<script>
import Logo from '@/components/common/Logo.vue'

export default {
  name: 'Sidebar',
  components: {
    Logo
  },
  props: {
    menuItems: {
      type: Array,
      default: () => []
    },
    user: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      collapsed: false
    }
  },
  methods: {
    toggleCollapse() {
      this.collapsed = !this.collapsed
      this.$emit('collapse', this.collapsed)
    },
    isActive(path) {
      return this.$route.path === path
    },
    handleNavClick() {
      // 在移动端可能需要点击后自动收起侧边栏
      this.$emit('nav-click')
    }
  }
}
</script>

<style scoped>
.sidebar {
  background: var(--white);
  box-shadow: var(--shadow);
  height: 100vh;
  position: fixed;
  top: 0;
  left: 0;
  width: 25rem;
  display: flex;
  flex-direction: column;
  transition: var(--transition);
  z-index: 90;
}

.sidebar-collapsed {
  width: 7rem;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2rem;
  border-bottom: 1px solid var(--border-color);
}

.sidebar-logo {
  flex: 1;
}

.collapse-btn {
  background: none;
  border: none;
  color: var(--text-medium);
  cursor: pointer;
  font-size: 1.6rem;
  transition: var(--transition);
}

.collapse-btn:hover {
  color: var(--primary-color);
}

.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 2rem 0;
}

.nav-list {
  list-style: none;
}

.nav-item {
  margin-bottom: 0.5rem;
}

.nav-link {
  display: flex;
  align-items: center;
  padding: 1.5rem 2rem;
  text-decoration: none;
  color: var(--text-medium);
  transition: var(--transition);
  font-size: 1.6rem;
}

.nav-link:hover,
.nav-link-active {
  background: var(--bg-soft);
  color: var(--primary-color);
}

.nav-icon {
  width: 2rem;
  text-align: center;
  margin-right: 1.5rem;
  font-size: 1.8rem;
}

.nav-text {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sidebar-footer {
  padding: 2rem;
  border-top: 1px solid var(--border-color);
}

.user-info {
  display: flex;
  align-items: center;
}

.user-avatar {
  font-size: 3rem;
  color: var(--text-light);
  margin-right: 1rem;
}

.user-details {
  flex: 1;
  overflow: hidden;
}

.user-name {
  font-weight: 600;
  color: var(--text-dark);
  margin: 0;
  font-size: 1.4rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  color: var(--text-light);
  margin: 0;
  font-size: 1.2rem;
}
</style>