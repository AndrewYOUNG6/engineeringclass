<template>
  <SideNavLayout 
    navTitle="关于研途"
    :navItems="aboutNavItems"
  >
    <div class="about-content">
      <router-view></router-view>
    </div>
  </SideNavLayout>
</template>

<script>
import SideNavLayout from '../components/SideNavLayout.vue'

export default {
  name: 'AboutIndex',
  components: {
    SideNavLayout
  },
  data() {
    return {
      aboutNavItems: [
        { path: '/about/platform', title: '平台介绍', icon: '🏢' },
        { path: '/about/features', title: '核心功能', icon: '⚡' },
        { path: '/about/team', title: '制作团队', icon: '👥' }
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

.about-content {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* 添加现代背景装饰 */
.about-content::before {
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
.about-content > * {
  position: relative;
  z-index: 2;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .about-content {
    background: linear-gradient(135deg, #f8fafc 0%, #edf2f7 100%);
  }
}
</style>