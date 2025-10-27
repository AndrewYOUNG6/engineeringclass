<template>
  <div class="social-login">
    <div class="social-login-buttons">
      <button 
        type="button" 
        class="social-btn social-btn-wechat"
        @click="handleSocialLogin('wechat')"
      >
        <i class="fab fa-weixin"></i>
        <span>{{ wechatTitle }}</span>
      </button>
      
      <button 
        type="button" 
        class="social-btn social-btn-qq"
        @click="handleSocialLogin('qq')"
      >
        <i class="fab fa-qq"></i>
        <span>{{ qqTitle }}</span>
      </button>
      
      <button 
        type="button" 
        class="social-btn social-btn-weibo"
        @click="handleSocialLogin('weibo')"
      >
        <i class="fab fa-weibo"></i>
        <span>{{ weiboTitle }}</span>
      </button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'SocialLogin',
  props: {
    wechatTitle: {
      type: String,
      default: '微信登录'
    },
    qqTitle: {
      type: String,
      default: 'QQ登录'
    },
    weiboTitle: {
      type: String,
      default: '微博登录'
    }
  },
  emits: ['social-login'],
  methods: {
    handleSocialLogin(provider) {
      this.$emit('social-login', provider)
    }
  }
}
</script>

<style scoped>
.social-login {
  margin: 2rem 0;
}

.social-login-buttons {
  display: flex;
  gap: 1.5rem;
  justify-content: center;
}

.social-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.2rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  background: var(--white);
  cursor: pointer;
  transition: var(--transition);
  font-size: 1.2rem;
  color: var(--text-medium);
}

.social-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  box-shadow: var(--shadow);
}

.social-btn i {
  font-size: 2.4rem;
  margin-bottom: 0.5rem;
}

.social-btn-wechat:hover {
  border-color: #07c160;
  color: #07c160;
}

.social-btn-qq:hover {
  border-color: #12b7f5;
  color: #12b7f5;
}

.social-btn-weibo:hover {
  border-color: #e6162d;
  color: #e6162d;
}

@media (max-width: 768px) {
  .social-login-buttons {
    flex-direction: column;
  }
}
</style>