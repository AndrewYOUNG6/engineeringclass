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
/* 现代化样式重置 */
* {
  box-sizing: border-box;
}

.support-content {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* 添加现代背景装饰 */
.support-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 20%, rgba(102, 126, 234, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(118, 75, 162, 0.05) 0%, transparent 50%);
  pointer-events: none;
  z-index: 1;
}

/* 确保内容在背景之上 */
.support-content > * {
  position: relative;
  z-index: 2;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .support-content {
    background: linear-gradient(135deg, #f8fafc 0%, #edf2f7 100%);
  }
}
</style>