<template>
  <header class="header">
    <div class="container">
      <div class="header-content">
        <div class="header-left">
          <slot name="logo">
            <Logo />
          </slot>
        </div>
        
        <div class="header-center">
          <slot name="navigation">
            <nav class="nav">
              <router-link to="/" class="nav-link" active-class="active">首页</router-link>
              <router-link to="/courses" class="nav-link" active-class="active">课程</router-link>
              <router-link to="/resources" class="nav-link" active-class="active">资源</router-link>
              <router-link to="/community" class="nav-link" active-class="active">社区</router-link>
              <router-link to="/upload" class="nav-link" active-class="active">文件上传</router-link>
            </nav>
          </slot>
        </div>
        
        <div class="header-right">
          <slot name="actions">
            <div v-if="isLoggedIn" class="user-actions">
              <router-link to="/dashboard" class="btn btn-outline">控制台</router-link>
              <button @click="logout" class="btn btn-secondary">退出</button>
            </div>
            <div v-else class="auth-actions">
              <router-link to="/login" class="btn btn-outline">登录</router-link>
              <router-link to="/register" class="btn btn-primary">注册</router-link>
            </div>
          </slot>
        </div>
      </div>
    </div>
  </header>
</template>

<script>
import Logo from '@/components/common/Logo.vue'

export default {
  name: 'Header',
  components: {
    Logo
  },
  props: {
    isLoggedIn: {
      type: Boolean,
      default: false
    }
  },
  emits: ['logout'],
  methods: {
    logout() {
      this.$emit('logout')
    }
  }
}
</script>

<style scoped>
.header {
  background: var(--white);
  box-shadow: var(--shadow);
  position: sticky;
  top: 0;
  z-index: 100;
}

.container {
  max-width: 120rem;
  margin: 0 auto;
  padding: 0 2rem;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 6rem;
}

.header-left,
.header-center,
.header-right {
  display: flex;
  align-items: center;
}

.nav {
  display: flex;
  gap: 3rem;
}

.nav-link {
  color: var(--text-medium);
  text-decoration: none;
  font-weight: 500;
  transition: var(--transition);
  padding: 0.8rem 1.2rem;
  border-radius: 0.6rem;
}

.nav-link:hover,
.nav-link.active {
  color: var(--primary-color);
  background: var(--bg-soft);
}

.btn {
  padding: 0.8rem 1.6rem;
  border-radius: 0.6rem;
  font-size: 1.4rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition);
  border: 1px solid transparent;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-primary {
  background: var(--primary-color);
  color: var(--white);
}

.btn-outline {
  background: transparent;
  color: var(--primary-color);
  border-color: var(--primary-color);
}

.btn-secondary {
  background: var(--bg-light);
  color: var(--text-medium);
  border-color: var(--border-color);
}

.user-actions,
.auth-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}
</style>