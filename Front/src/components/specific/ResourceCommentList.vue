<template>
  <div class="comment-list-container">
    <div class="comment-list-header">
      <h3>{{ comments.length }} 条评论</h3>
      <div class="sort-options">
        <span 
          v-for="option in sortOptions" 
          :key="option.value"
          class="sort-option"
          :class="{ active: currentSort === option.value }"
          @click="changeSort(option.value)"
        >
          {{ option.label }}
        </span>
      </div>
    </div>
    
    <!-- 评论输入框 -->
    <div v-if="userInfo" class="comment-input-section">
      <div class="comment-input-header">
        <img 
          :src="userInfo.avatar || '/default-avatar.svg'" 
          :alt="userInfo.name" 
          class="user-avatar-small"
        >
        <span class="user-name-small">{{ userInfo.name }}</span>
      </div>
      <div class="comment-input-wrapper">
        <textarea
          v-model="newComment"
          placeholder="写下你的评论..."
          class="comment-textarea"
          rows="4"
        ></textarea>
        <div class="comment-input-actions">
          <button 
            class="btn btn-primary btn-small" 
            @click="submitComment"
            :disabled="!newComment.trim() || submitting"
          >
            <i class="fas fa-paper-plane"></i> {{ submitting ? '发布中...' : '发布评论' }}
          </button>
        </div>
      </div>
    </div>
    <div v-else class="login-prompt">
      <p>请先<a href="/login" @click.prevent="$router.push('/login')">登录</a>后发表评论</p>
    </div>
    
    <div v-if="loading" class="loading-container">
      <i class="fas fa-spinner fa-spin"></i> 加载评论中...
    </div>
    
    <div v-else-if="comments.length > 0" class="comments-container">
      <div 
        v-for="comment in sortedComments" 
        :key="comment.id" 
        class="comment-item"
        :class="{ 'pinned': comment.isPinned, 'replying': replyingTo === comment.id }"
      >
        <div class="comment-header">
          <div class="comment-author">
            <img 
              :src="comment.user?.avatar || '/default-avatar.svg'" 
              :alt="comment.user?.name || '匿名用户'" 
              class="author-avatar"
            >
            <div class="author-info">
              <span class="author-name">{{ comment.user?.name || '匿名用户' }}</span>
              <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
            </div>
          </div>
          
          <div class="comment-badges">
            <span v-if="comment.isPinned" class="pinned-badge">
              <i class="fas fa-thumbtack"></i> 置顶
            </span>
            <span v-if="comment.user?.id === resourceCreatorId" class="creator-badge">
              <i class="fas fa-crown"></i> 发布者
            </span>
          </div>
        </div>
        
        <div class="comment-content" v-html="comment.content"></div>
        
        <div class="comment-actions">
          <button 
            class="action-btn like-btn"
            :class="{ 'liked': comment.isLiked }"
            @click="toggleLike(comment)"
          >
            <i class="fas" :class="comment.isLiked ? 'fa-thumbs-up' : 'fa-thumbs-up'"></i>
            <span>{{ comment.likeCount || 0 }}</span>
          </button>
          
          <button 
            class="action-btn reply-btn"
            @click="toggleReply(comment.id)"
          >
            <i class="fas fa-reply"></i> 回复
          </button>
          
          <button 
            v-if="isResourceOwner || (userInfo && userInfo.id === comment.user?.id)" 
            class="action-btn"
            @click="deleteComment(comment.id)"
          >
            <i class="fas fa-trash"></i> 删除
          </button>
          
          <button 
            v-if="isResourceOwner && !comment.isPinned" 
            class="action-btn pin-btn"
            @click="pinComment(comment.id)"
          >
            <i class="fas fa-thumbtack"></i> 置顶
          </button>
          
          <button 
            v-if="isResourceOwner && comment.isPinned" 
            class="action-btn unpin-btn"
            @click="unpinComment(comment.id)"
          >
            <i class="fas fa-thumbtack"></i> 取消置顶
          </button>
        </div>
        
        <!-- 回复输入框 -->
        <div v-if="replyingTo === comment.id" class="reply-input-section">
          <div class="reply-input-wrapper">
            <textarea
              v-model="replyContent"
              :placeholder="`回复 ${comment.user?.name || '匿名用户'}：`"
              class="reply-textarea"
              rows="3"
            ></textarea>
            <div class="reply-input-actions">
              <button 
                class="btn btn-primary btn-small" 
                @click="submitReply(comment.id)"
                :disabled="!replyContent.trim() || submitting"
              >
                回复
              </button>
              <button 
                class="btn btn-outline btn-small" 
                @click="cancelReply"
              >
                取消
              </button>
            </div>
          </div>
        </div>
        
        <!-- 回复列表 -->
        <div v-if="comment.replies && comment.replies.length > 0" class="replies-container">
          <div 
            v-for="reply in comment.replies" 
            :key="reply.id" 
            class="reply-item"
          >
            <div class="reply-header">
              <img 
                :src="reply.user?.avatar || '/default-avatar.svg'" 
                :alt="reply.user?.name || '匿名用户'" 
                class="reply-avatar"
              >
              <div class="reply-info">
                <span class="reply-author">{{ reply.user?.name || '匿名用户' }}</span>
                <span class="reply-time">{{ formatTime(reply.createdAt) }}</span>
              </div>
            </div>
            <div class="reply-content" v-html="reply.content"></div>
            <div class="reply-actions">
              <button 
                class="action-btn like-btn small"
                :class="{ 'liked': reply.isLiked }"
                @click="toggleLikeReply(reply, comment.id)"
              >
                <i class="fas fa-thumbs-up"></i>
                <span>{{ reply.likeCount || 0 }}</span>
              </button>
              <button 
                v-if="isResourceOwner || (userInfo && userInfo.id === reply.user?.id)" 
                class="action-btn small"
                @click="deleteReply(reply.id, comment.id)"
              >
                <i class="fas fa-trash"></i> 删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="empty-state">
      <i class="fas fa-comment-slash"></i>
      <p>暂无评论，快来抢沙发吧！</p>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import apiClient from '@/api/request'

export default {
  name: 'ResourceCommentList',
  props: {
    resourceId: {
      type: Number,
      required: true
    },
    userInfo: {
      type: Object,
      default: () => null
    },
    isResourceOwner: {
      type: Boolean,
      default: false
    },
    resourceCreatorId: {
      type: Number,
      default: null
    }
  },
  emits: ['comment-added', 'comment-deleted'],
  setup(props, { emit }) {
    const comments = ref([])
    const loading = ref(false)
    const currentSort = ref('createdAt')
    const newComment = ref('')
    const submitting = ref(false)
    const replyingTo = ref(null)
    const replyContent = ref('')
    
    const sortOptions = [
      { label: '默认排序', value: 'createdAt' },
      { label: '点赞最多', value: 'likeCount' },
      { label: '最新发表', value: 'newest' }
    ]
    
    // 排序后的评论列表
    const sortedComments = computed(() => {
      const sorted = [...comments.value]
      
      // 置顶评论优先
      sorted.sort((a, b) => {
        if (a.isPinned && !b.isPinned) return -1
        if (!a.isPinned && b.isPinned) return 1
        return 0
      })
      
      // 然后按选择的排序方式排序
      if (currentSort.value === 'likeCount') {
        sorted.sort((a, b) => {
          if (a.isPinned && !b.isPinned) return -1
          if (!a.isPinned && b.isPinned) return 1
          return (b.likeCount || 0) - (a.likeCount || 0)
        })
      } else if (currentSort.value === 'newest') {
        sorted.sort((a, b) => {
          if (a.isPinned && !b.isPinned) return -1
          if (!a.isPinned && b.isPinned) return 1
          return new Date(b.createdAt) - new Date(a.createdAt)
        })
      }
      
      return sorted
    })
    
    // 格式化时间
    const formatTime = (dateString) => {
      if (!dateString) return '未知时间'
      
      try {
        const date = new Date(dateString)
        const now = new Date()
        const diff = now - date
        
        // 如果是今天
        if (date.toDateString() === now.toDateString()) {
          const hours = date.getHours().toString().padStart(2, '0')
          const minutes = date.getMinutes().toString().padStart(2, '0')
          return `${hours}:${minutes}`
        }
        
        // 如果是昨天
        const yesterday = new Date(now)
        yesterday.setDate(yesterday.getDate() - 1)
        if (date.toDateString() === yesterday.toDateString()) {
          return '昨天'
        }
        
        // 如果是今年
        if (date.getFullYear() === now.getFullYear()) {
          const month = (date.getMonth() + 1).toString().padStart(2, '0')
          const day = date.getDate().toString().padStart(2, '0')
          return `${month}-${day}`
        }
        
        // 其他情况显示完整日期
        const year = date.getFullYear()
        const month = (date.getMonth() + 1).toString().padStart(2, '0')
        const day = date.getDate().toString().padStart(2, '0')
        return `${year}-${month}-${day}`
      } catch (error) {
        console.error('时间格式化错误:', error)
        return '未知时间'
      }
    }
    
    // 加载评论列表
    const loadComments = async () => {
      if (!props.resourceId) return
      
      loading.value = true
      
      try {
        // 假设后端API: GET /api/resources/{resourceId}/comments
        const response = await apiClient.get(`/api/resources/${props.resourceId}/comments`)
        
        if (response.data.success) {
          comments.value = response.data.data || []
        } else {
          console.error('加载评论列表失败:', response.data.message)
          comments.value = []
        }
      } catch (error) {
        console.error('加载评论列表错误:', error)
        // 如果接口不存在，使用模拟数据
        comments.value = []
      } finally {
        loading.value = false
      }
    }
    
    // 提交评论
    const submitComment = async () => {
      if (!props.userInfo || !newComment.value.trim()) return
      
      submitting.value = true
      
      try {
        const response = await apiClient.post(`/api/resources/${props.resourceId}/comments`, {
          content: newComment.value.trim(),
          userId: props.userInfo.id
        })
        
        if (response.data.success) {
          newComment.value = ''
          await loadComments()
          emit('comment-added')
        } else {
          alert(response.data.message || '发布评论失败')
        }
      } catch (error) {
        console.error('发布评论错误:', error)
        alert('发布评论时出现错误，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
    
    // 切换点赞
    const toggleLike = async (comment) => {
      if (!props.userInfo) {
        alert('请先登录')
        return
      }
      
      try {
        const response = await apiClient.post(`/api/resources/comments/${comment.id}/like`, {
          userId: props.userInfo.id
        })
        
        if (response.data.success) {
          comment.isLiked = !comment.isLiked
          comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
        } else {
          alert(response.data.message || '操作失败')
        }
      } catch (error) {
        console.error('点赞错误:', error)
        // 如果接口不存在，前端模拟
        comment.isLiked = !comment.isLiked
        comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
      }
    }
    
    // 切换回复输入框
    const toggleReply = (commentId) => {
      if (replyingTo.value === commentId) {
        replyingTo.value = null
        replyContent.value = ''
      } else {
        replyingTo.value = commentId
        replyContent.value = ''
      }
    }
    
    // 取消回复
    const cancelReply = () => {
      replyingTo.value = null
      replyContent.value = ''
    }
    
    // 提交回复
    const submitReply = async (commentId) => {
      if (!props.userInfo || !replyContent.value.trim()) return
      
      submitting.value = true
      
      try {
        const response = await apiClient.post(`/api/resources/comments/${commentId}/replies`, {
          content: replyContent.value.trim(),
          userId: props.userInfo.id
        })
        
        if (response.data.success) {
          replyContent.value = ''
          replyingTo.value = null
          await loadComments()
        } else {
          alert(response.data.message || '回复失败')
        }
      } catch (error) {
        console.error('回复错误:', error)
        alert('回复时出现错误，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
    
    // 点赞回复
    const toggleLikeReply = async (reply, commentId) => {
      if (!props.userInfo) {
        alert('请先登录')
        return
      }
      
      try {
        const response = await apiClient.post(`/api/resources/replies/${reply.id}/like`, {
          userId: props.userInfo.id
        })
        
        if (response.data.success) {
          reply.isLiked = !reply.isLiked
          reply.likeCount = (reply.likeCount || 0) + (reply.isLiked ? 1 : -1)
        } else {
          alert(response.data.message || '操作失败')
        }
      } catch (error) {
        console.error('点赞回复错误:', error)
        // 如果接口不存在，前端模拟
        reply.isLiked = !reply.isLiked
        reply.likeCount = (reply.likeCount || 0) + (reply.isLiked ? 1 : -1)
      }
    }
    
    // 删除评论
    const deleteComment = async (commentId) => {
      if (!confirm('确定要删除这条评论吗？')) return
      
      try {
        const response = await apiClient.delete(`/api/resources/comments/${commentId}`)
        
        if (response.data.success) {
          await loadComments()
          emit('comment-deleted', commentId)
        } else {
          alert(response.data.message || '删除评论失败')
        }
      } catch (error) {
        console.error('删除评论错误:', error)
        alert('删除评论时出现错误，请稍后重试')
      }
    }
    
    // 删除回复
    const deleteReply = async (replyId, commentId) => {
      if (!confirm('确定要删除这条回复吗？')) return
      
      try {
        const response = await apiClient.delete(`/api/resources/replies/${replyId}`)
        
        if (response.data.success) {
          await loadComments()
        } else {
          alert(response.data.message || '删除回复失败')
        }
      } catch (error) {
        console.error('删除回复错误:', error)
        alert('删除回复时出现错误，请稍后重试')
      }
    }
    
    // 置顶评论
    const pinComment = async (commentId) => {
      try {
        const response = await apiClient.post(`/api/resources/comments/${commentId}/pin`)
        
        if (response.data.success) {
          await loadComments()
        } else {
          alert(response.data.message || '置顶失败')
        }
      } catch (error) {
        console.error('置顶评论错误:', error)
        alert('置顶评论时出现错误，请稍后重试')
      }
    }
    
    // 取消置顶
    const unpinComment = async (commentId) => {
      try {
        const response = await apiClient.post(`/api/resources/comments/${commentId}/unpin`)
        
        if (response.data.success) {
          await loadComments()
        } else {
          alert(response.data.message || '取消置顶失败')
        }
      } catch (error) {
        console.error('取消置顶错误:', error)
        alert('取消置顶时出现错误，请稍后重试')
      }
    }
    
    // 改变排序方式
    const changeSort = (sortType) => {
      currentSort.value = sortType
    }
    
    // 监听资源ID变化，重新加载评论
    watch(() => props.resourceId, (newResourceId) => {
      if (newResourceId) {
        loadComments()
      }
    })
    
    // 组件挂载时加载评论
    onMounted(() => {
      loadComments()
    })
    
    return {
      comments,
      loading,
      currentSort,
      sortOptions,
      sortedComments,
      newComment,
      submitting,
      replyingTo,
      replyContent,
      formatTime,
      loadComments,
      submitComment,
      toggleLike,
      toggleReply,
      cancelReply,
      submitReply,
      toggleLikeReply,
      deleteComment,
      deleteReply,
      pinComment,
      unpinComment,
      changeSort
    }
  }
}
</script>

<style scoped>
.comment-list-container {
  margin-top: 2rem;
  border-top: 1px solid #e1e4e8;
  padding-top: 2rem;
}

.comment-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.comment-list-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #24292e;
}

.sort-options {
  display: flex;
  gap: 15px;
}

.sort-option {
  cursor: pointer;
  color: #586069;
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s;
}

.sort-option:hover {
  background-color: #f6f8fa;
}

.sort-option.active {
  color: #0366d6;
  background-color: #f1f8ff;
  font-weight: 500;
}

.comment-input-section {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: #f8f9fa;
  border-radius: 8px;
}

.comment-input-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 1rem;
}

.user-avatar-small {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name-small {
  font-weight: 500;
  color: #24292e;
  font-size: 14px;
}

.comment-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.comment-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  font-size: 14px;
  font-family: inherit;
  resize: vertical;
  outline: none;
  transition: border-color 0.2s;
}

.comment-textarea:focus {
  border-color: #0366d6;
}

.comment-input-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-small {
  padding: 6px 16px;
  font-size: 13px;
}

.login-prompt {
  text-align: center;
  padding: 2rem;
  color: #586069;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 2rem;
}

.login-prompt a {
  color: #0366d6;
  text-decoration: none;
}

.login-prompt a:hover {
  text-decoration: underline;
}

.loading-container {
  text-align: center;
  padding: 40px 0;
  color: #586069;
}

.comments-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.comment-item {
  padding: 1.5rem;
  border: 1px solid #e1e4e8;
  border-radius: 8px;
  background-color: #fff;
  transition: box-shadow 0.2s;
}

.comment-item:hover {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.comment-item.pinned {
  border-color: #28a745;
  background-color: #f6fff9;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.comment-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 600;
  color: #24292e;
  font-size: 14px;
}

.comment-time {
  font-size: 12px;
  color: #586069;
}

.comment-badges {
  display: flex;
  gap: 8px;
}

.pinned-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: #28a745;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.creator-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: #ffc107;
  color: #333;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.comment-content {
  margin-bottom: 1rem;
  line-height: 1.6;
  color: #24292e;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 15px;
  align-items: center;
  flex-wrap: wrap;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  background: none;
  border: none;
  color: #586069;
  font-size: 14px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.2s;
}

.action-btn:hover {
  background-color: #f6f8fa;
  color: #0366d6;
}

.action-btn.like-btn.liked {
  color: #0366d6;
  background-color: #f1f8ff;
}

.action-btn.small {
  font-size: 12px;
  padding: 4px 8px;
}

.reply-input-section {
  margin-top: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 6px;
}

.reply-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reply-textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  font-size: 13px;
  font-family: inherit;
  resize: vertical;
  outline: none;
}

.reply-input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.replies-container {
  margin-top: 1rem;
  padding-left: 1.5rem;
  border-left: 2px solid #e1e4e8;
}

.reply-item {
  padding: 1rem;
  margin-bottom: 0.75rem;
  background: #f8f9fa;
  border-radius: 6px;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 0.5rem;
}

.reply-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.reply-info {
  display: flex;
  gap: 8px;
  align-items: center;
}

.reply-author {
  font-weight: 500;
  color: #24292e;
  font-size: 13px;
}

.reply-time {
  font-size: 12px;
  color: #586069;
}

.reply-content {
  margin-bottom: 0.5rem;
  line-height: 1.5;
  color: #24292e;
  font-size: 13px;
  word-break: break-word;
}

.reply-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #586069;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 15px;
  color: #d1d5da;
}

.empty-state p {
  margin: 0;
  font-size: 16px;
}

@media (max-width: 768px) {
  .comment-list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .comment-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .comment-actions {
    flex-wrap: wrap;
  }
}
</style>

