<template>
  <SideNavLayout 
    navTitle="技术支持"
    :navItems="supportNavItems"
  >
    <div class="support-content">
      <router-view></router-view>
    </div>
  </SideNavLayout>
</template>

<script>
import SideNavLayout from '../components/SideNavLayout.vue'

export default {
  name: 'SupportIndex',
  components: {
    SideNavLayout
  },
  data() {
    return {
      supportNavItems: [
        { path: '/support/help', title: '使用帮助', icon: '📖' },
        { path: '/support/faq', title: '常见问题', icon: '❓' },
        { path: '/support/feedback', title: '意见反馈', icon: '💬' },
        { path: '/support/about', title: '关于我们', icon: '🎓' },
        { path: '/support/privacy', title: '隐私政策', icon: '🔒' },
        { path: '/support/terms', title: '服务条款', icon: '📋' }
      ]
    }
  }
}
</script>

<style scoped>
/* Apple风格样式重置 */
* {
  box-sizing: border-box;
}

.support-content {
  min-height: 100vh;
  background: linear-gradient(180deg, #ffffff 0%, #f5f5f7 100%);
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* Apple风格装饰性背景 */
.support-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 50% 0%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 50% 100%, rgba(200, 200, 200, 0.05) 0%, transparent 50%);
  pointer-events: none;
  z-index: 1;
}

/* 确保内容在背景之上 */
.support-content > * {
  position: relative;
  z-index: 2;
}
</style>