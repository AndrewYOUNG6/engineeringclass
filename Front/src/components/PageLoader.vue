<template>
  <div class="page-loader" v-show="isLoading">
    <div class="loader-container">
      <div class="loader-spinner"></div>
      <div class="loader-text">{{ loadingText }}</div>
      <div class="loader-progress" v-if="progress > 0">
        <div class="progress-bar" :style="{ width: progress + '%' }"></div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PageLoader',
  data() {
    return {
      isLoading: false,
      loadingText: '页面加载中...',
      progress: 0,
      timer: null
    }
  },
  methods: {
    show(text = '页面加载中...') {
      this.loadingText = text
      this.isLoading = true
      this.progress = 0
      this.startProgress()
    },
    hide() {
      this.isLoading = false
      this.progress = 0
      if (this.timer) {
        clearInterval(this.timer)
        this.timer = null
      }
    },
    startProgress() {
      this.timer = setInterval(() => {
        if (this.progress < 90) {
          this.progress += Math.random() * 15 + 5
        } else if (this.progress < 100) {
          this.progress += Math.random() * 5 + 1
        }
      }, 200)
    }
  },
  mounted() {
    // 监听路由事件
    this.$router.beforeEach((to, from, next) => {
      this.show()
      next()
    })
    
    this.$router.afterEach(() => {
      setTimeout(() => {
        this.hide()
      }, 300)
    })
    
    this.$router.onError(() => {
      this.hide()
    })
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer)
    }
  }
}
</script>

<style scoped>
.page-loader {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.95);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(10px);
  transition: opacity 0.3s ease;
}

.loader-container {
  text-align: center;
  padding: 2rem;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(20px);
}

.loader-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid rgba(102, 126, 234, 0.1);
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loader-text {
  color: #667eea;
  font-size: 1.2rem;
  font-weight: 500;
  margin-bottom: 1rem;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.loader-progress {
  width: 200px;
  height: 4px;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 2px;
  overflow: hidden;
  margin: 0 auto;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 2px;
  transition: width 0.3s ease;
}

/* 加载动画效果 */
.page-loader.fade-enter-active,
.page-loader.fade-leave-active {
  transition: opacity 0.3s ease;
}

.page-loader.fade-enter-from,
.page-loader.fade-leave-to {
  opacity: 0;
}
</style>