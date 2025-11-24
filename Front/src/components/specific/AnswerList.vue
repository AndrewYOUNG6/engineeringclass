<template>
  <div class="answer-list-container">
    <div class="answer-list-header">
      <h3>{{ answers.length }} 条回答</h3>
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
    
    <div v-if="loading" class="loading-container">
      <i class="fas fa-spinner fa-spin"></i> 加载回答中...
    </div>
    
    <div v-else-if="answers.length > 0" class="answers-container">
      <div 
        v-for="(answer, index) in answers" 
        :key="answer.id" 
        class="answer-item"
        :class="{ 'best-answer': answer.isAccepted }"
      >
        <div class="answer-header">
          <div class="answer-author">
            <img 
              :src="answer.user?.avatar || '/default-avatar.svg'" 
              :alt="answer.user?.name || '匿名用户'" 
              class="author-avatar"
            >
            <div class="author-info">
              <span class="author-name">{{ answer.user?.name || '匿名用户' }}</span>
              <span class="answer-time">{{ formatTime(answer.createdAt) }}</span>
            </div>
          </div>
          
          <div v-if="answer.isAccepted" class="best-answer-badge">
            <i class="fas fa-check-circle"></i> 最佳答案
          </div>
        </div>
        
        <div class="answer-content">
          <p>{{ answer.content }}</p>
        </div>
        
        <div class="answer-actions">
          <button class="action-btn" @click="likeAnswer(answer.id)">
            <i class="fas fa-thumbs-up"></i>
            <span>{{ answer.likeCount || 0 }}</span>
          </button>
          
          <button class="action-btn" @click="dislikeAnswer(answer.id)">
            <i class="fas fa-thumbs-down"></i>
          </button>
          
          <button 
            v-if="userInfo && userInfo.id === answer.user?.id" 
            class="action-btn"
            @click="editAnswer(answer.id)"
          >
            <i class="fas fa-edit"></i> 编辑
          </button>
          
          <button 
            v-if="userInfo && userInfo.id === answer.user?.id" 
            class="action-btn"
            @click="deleteAnswer(answer.id)"
          >
            <i class="fas fa-trash"></i> 删除
          </button>
          
          <button 
            v-if="isQuestionOwner && !hasAcceptedAnswer" 
            class="action-btn accept-btn"
            @click="acceptAnswer(answer.id)"
          >
            <i class="fas fa-check"></i> 采纳为最佳答案
          </button>
        </div>
      </div>
    </div>
    
    <div v-else class="empty-state">
      <i class="fas fa-comment-slash"></i>
      <p>暂无回答，快来抢沙发吧！</p>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue'

export default {
  name: 'AnswerList',
  props: {
    questionId: {
      type: Number,
      required: true
    },
    userInfo: {
      type: Object,
      default: () => null
    },
    isQuestionOwner: {
      type: Boolean,
      default: false
    }
  },
  emits: ['answer-accepted', 'answer-deleted', 'answer-updated'],
  setup(props, { emit }) {
    const answers = ref([])
    const loading = ref(false)
    const currentSort = ref('createdAt')
    const hasAcceptedAnswer = ref(false)
    
    const sortOptions = [
      { label: '默认排序', value: 'createdAt' },
      { label: '点赞最多', value: 'likeCount' },
      { label: '最新发表', value: 'newest' }
    ]
    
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
    
    // 加载回答列表
    const loadAnswers = async () => {
      if (!props.questionId) return
      
      loading.value = true
      
      try {
        const response = await fetch(`/api/qa/answers/question/${props.questionId}`)
        const data = await response.json()
        
        if (data.success) {
          answers.value = data.data || []
          // 检查是否有被采纳的最佳答案
          hasAcceptedAnswer.value = answers.value.some(answer => answer.isAccepted)
        } else {
          console.error('加载回答列表失败:', data.message)
          answers.value = []
        }
      } catch (error) {
        console.error('加载回答列表错误:', error)
        answers.value = []
      } finally {
        loading.value = false
      }
    }
    
    // 改变排序方式
    const changeSort = (sortType) => {
      currentSort.value = sortType
      // 这里可以重新加载数据或在前端排序
      // 简化处理，实际项目中可能需要重新请求数据
    }
    
    // 点赞回答
    const likeAnswer = (answerId) => {
      // 这里可以实现点赞功能
      console.log('点赞回答:', answerId)
    }
    
    // 点踩回答
    const dislikeAnswer = (answerId) => {
      // 这里可以实现点踩功能
      console.log('点踩回答:', answerId)
    }
    
    // 编辑回答
    const editAnswer = (answerId) => {
      // 这里可以实现编辑功能
      console.log('编辑回答:', answerId)
    }
    
    // 删除回答
    const deleteAnswer = async (answerId) => {
      if (!confirm('确定要删除这条回答吗？')) return
      
      try {
        const response = await fetch(`/api/qa/answers/${answerId}`, {
          method: 'DELETE'
        })
        
        const data = await response.json()
        
        if (data.success) {
          alert('回答删除成功')
          // 重新加载回答列表
          loadAnswers()
          // 通知父组件回答已删除
          emit('answer-deleted', answerId)
        } else {
          alert(data.message || '删除回答失败')
        }
      } catch (error) {
        console.error('删除回答错误:', error)
        alert('删除回答时出现错误，请稍后重试')
      }
    }
    
    // 采纳为最佳答案
    const acceptAnswer = async (answerId) => {
      try {
        const response = await fetch(`/api/qa/answers/${answerId}/accept`, {
          method: 'POST'
        })
        
        const data = await response.json()
        
        if (data.success) {
          alert('已采纳为最佳答案')
          // 重新加载回答列表
          loadAnswers()
          // 通知父组件回答已被采纳
          emit('answer-accepted', answerId)
          hasAcceptedAnswer.value = true
        } else {
          alert(data.message || '采纳最佳答案失败')
        }
      } catch (error) {
        console.error('采纳最佳答案错误:', error)
        alert('采纳最佳答案时出现错误，请稍后重试')
      }
    }
    
    // 监听问题ID变化，重新加载回答
    watch(() => props.questionId, (newQuestionId) => {
      if (newQuestionId) {
        loadAnswers()
      }
    })
    
    // 组件挂载时加载回答
    onMounted(() => {
      loadAnswers()
    })
    
    return {
      answers,
      loading,
      currentSort,
      sortOptions,
      hasAcceptedAnswer,
      formatTime,
      loadAnswers,
      changeSort,
      likeAnswer,
      dislikeAnswer,
      editAnswer,
      deleteAnswer,
      acceptAnswer
    }
  }
}
</script>

<style scoped>
.answer-list-container {
  margin-top: 20px;
  border-top: 1px solid #e1e4e8;
  padding-top: 20px;
}

.answer-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.answer-list-header h3 {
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

.loading-container {
  text-align: center;
  padding: 40px 0;
  color: #586069;
}

.answers-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.answer-item {
  padding: 20px;
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  background-color: #fff;
  transition: box-shadow 0.2s;
}

.answer-item:hover {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.answer-item.best-answer {
  border-color: #28a745;
  background-color: #f6fff9;
}

.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.answer-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-avatar {
  width: 32px;
  height: 32px;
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

.answer-time {
  font-size: 12px;
  color: #586069;
}

.best-answer-badge {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #28a745;
  font-size: 14px;
  font-weight: 500;
}

.answer-content {
  margin-bottom: 15px;
  line-height: 1.6;
  color: #24292e;
}

.answer-content p {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.answer-actions {
  display: flex;
  gap: 15px;
  align-items: center;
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
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s;
}

.action-btn:hover {
  background-color: #f6f8fa;
  color: #0366d6;
}

.action-btn.accept-btn:hover {
  color: #28a745;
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
  .answer-list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .sort-options {
    align-self: flex-end;
  }
  
  .answer-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .answer-actions {
    flex-wrap: wrap;
  }
}
</style>