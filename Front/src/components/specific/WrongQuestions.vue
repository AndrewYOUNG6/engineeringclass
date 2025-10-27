<template>
  <div class="wrong-questions-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-bookmark"></i> 错题本
      </h2>
      <p class="page-description">收集和复习做错的题目，查漏补缺，提升学习效果</p>
    </div>

    <div class="wrong-questions-tabs">
      <div class="tab-buttons">
        <button 
          v-for="tab in tabs" 
          :key="tab.id"
          :class="['tab-btn', { active: activeTab === tab.id }]"
          @click="switchTab(tab.id)"
        >
          {{ tab.name }}
        </button>
      </div>
    </div>

    <!-- 错题列表视图 -->
    <div v-if="activeTab === 'list'" class="wrong-questions-list-view">
      <div class="filter-section">
        <div class="filter-controls">
          <select v-model="selectedSubject" class="filter-select">
            <option value="">全部科目</option>
            <option value="data-structure">数据结构</option>
            <option value="operating-system">操作系统</option>
            <option value="computer-network">计算机网络</option>
            <option value="database">数据库</option>
            <option value="algorithm">算法</option>
          </select>
          
          <select v-model="selectedType" class="filter-select">
            <option value="">全部题型</option>
            <option value="single">单选题</option>
            <option value="multiple">多选题</option>
            <option value="judge">判断题</option>
            <option value="fill">填空题</option>
            <option value="program">编程题</option>
          </select>
          
          <select v-model="sortBy" class="filter-select">
            <option value="time">按时间排序</option>
            <option value="error-rate">按错误率排序</option>
            <option value="difficulty">按难度排序</option>
          </select>
          
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="搜索题目..." 
              class="search-input"
            />
            <button class="search-btn">
              <i class="fas fa-search"></i>
            </button>
          </div>
        </div>
        
        <div class="action-buttons">
          <button class="btn btn-secondary" @click="exportQuestions">
            <i class="fas fa-download"></i> 导出错题
          </button>
          <button class="btn btn-danger" @click="clearAllQuestions">
            <i class="fas fa-trash"></i> 清空错题本
          </button>
        </div>
      </div>

      <div class="questions-list">
        <div 
          v-for="question in filteredQuestions" 
          :key="question.id"
          class="question-card"
        >
          <div class="question-header">
            <div class="question-meta">
              <span class="subject-tag">{{ question.subject }}</span>
              <span class="type-tag">{{ getQuestionTypeText(question.type) }}</span>
              <span class="difficulty-tag" :class="'difficulty-' + question.difficulty">
                {{ getDifficultyText(question.difficulty) }}
              </span>
              <span class="error-rate">{{ question.errorRate }}%错误率</span>
              <span class="add-time">添加于 {{ question.addTime }}</span>
            </div>
            <div class="question-actions">
              <button class="action-btn" @click="toggleFavorite(question.id)">
                <i :class="question.favorite ? 'fas fa-heart' : 'far fa-heart'"></i>
              </button>
              <button class="action-btn" @click="removeQuestion(question.id)">
                <i class="fas fa-trash"></i>
              </button>
            </div>
          </div>
          
          <div class="question-content">
            <p class="question-text">{{ question.content }}</p>
            
            <div class="question-options" v-if="question.options">
              <div 
                v-for="(option, index) in question.options" 
                :key="index"
                class="option"
                :class="{ 
                  'selected': isSelected(question, index),
                  'correct': isCorrectOption(question, index)
                }"
              >
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <span class="option-text">{{ option }}</span>
                <span v-if="isCorrectOption(question, index)" class="correct-indicator">
                  <i class="fas fa-check"></i>
                </span>
              </div>
            </div>
            
            <div class="answer-analysis" v-if="showAnalysis[question.id]">
              <div class="correct-answer">
                <strong>正确答案:</strong> {{ question.correctAnswer }}
              </div>
              <div class="answer-explanation">
                <strong>解析:</strong> {{ question.explanation }}
              </div>
              <div class="related-resources">
                <strong>相关资源:</strong>
                <div class="resource-tags">
                  <span 
                    v-for="resource in question.relatedResources" 
                    :key="resource.id"
                    class="resource-tag"
                  >
                    {{ resource.title }}
                  </span>
                </div>
              </div>
            </div>
          </div>
          
          <div class="question-footer">
            <button 
              class="btn btn-outline" 
              @click="toggleAnalysis(question.id)"
            >
              {{ showAnalysis[question.id] ? '隐藏解析' : '查看解析' }}
            </button>
            <button class="btn btn-primary" @click="retestQuestion(question.id)">
              重新测试
            </button>
          </div>
        </div>
      </div>
      
      <div class="pagination">
        <button 
          class="page-btn" 
          :disabled="currentPage === 1"
          @click="prevPage"
        >
          <i class="fas fa-chevron-left"></i>
        </button>
        <span class="page-info">
          第 {{ currentPage }} 页，共 {{ totalPages }} 页
        </span>
        <button 
          class="page-btn" 
          :disabled="currentPage === totalPages"
          @click="nextPage"
        >
          <i class="fas fa-chevron-right"></i>
        </button>
      </div>
    </div>

    <!-- 收藏夹视图 -->
    <div v-if="activeTab === 'favorites'" class="favorites-view">
      <div class="favorites-header">
        <h3 class="favorites-title">我的收藏</h3>
        <p class="favorites-desc">您收藏的重要错题</p>
      </div>
      
      <div class="favorites-list">
        <div 
          v-for="question in favoriteQuestions" 
          :key="question.id"
          class="question-card"
        >
          <div class="question-header">
            <div class="question-meta">
              <span class="subject-tag">{{ question.subject }}</span>
              <span class="type-tag">{{ getQuestionTypeText(question.type) }}</span>
              <span class="difficulty-tag" :class="'difficulty-' + question.difficulty">
                {{ getDifficultyText(question.difficulty) }}
              </span>
            </div>
            <div class="question-actions">
              <button class="action-btn" @click="toggleFavorite(question.id)">
                <i class="fas fa-heart"></i>
              </button>
            </div>
          </div>
          
          <div class="question-content">
            <p class="question-text">{{ question.content }}</p>
            
            <div class="question-options" v-if="question.options">
              <div 
                v-for="(option, index) in question.options" 
                :key="index"
                class="option"
                :class="{ 
                  'selected': isSelected(question, index),
                  'correct': isCorrectOption(question, index)
                }"
              >
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <span class="option-text">{{ option }}</span>
                <span v-if="isCorrectOption(question, index)" class="correct-indicator">
                  <i class="fas fa-check"></i>
                </span>
              </div>
            </div>
            
            <div class="answer-analysis" v-if="showAnalysis[question.id]">
              <div class="correct-answer">
                <strong>正确答案:</strong> {{ question.correctAnswer }}
              </div>
              <div class="answer-explanation">
                <strong>解析:</strong> {{ question.explanation }}
              </div>
            </div>
          </div>
          
          <div class="question-footer">
            <button 
              class="btn btn-outline" 
              @click="toggleAnalysis(question.id)"
            >
              {{ showAnalysis[question.id] ? '隐藏解析' : '查看解析' }}
            </button>
            <button class="btn btn-primary" @click="retestQuestion(question.id)">
              重新测试
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计分析视图 -->
    <div v-if="activeTab === 'statistics'" class="statistics-view">
      <div class="stats-header">
        <h3 class="stats-title">错题统计分析</h3>
      </div>
      
      <div class="stats-content">
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon bg-blue">
              <i class="fas fa-book"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalQuestions }}</div>
              <div class="stat-label">总错题数</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-green">
              <i class="fas fa-percentage"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.correctRate }}%</div>
              <div class="stat-label">整体正确率</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-orange">
              <i class="fas fa-star"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.favoriteCount }}</div>
              <div class="stat-label">收藏题目</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-purple">
              <i class="fas fa-history"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.retestCount }}</div>
              <div class="stat-label">重新测试</div>
            </div>
          </div>
        </div>
        
        <div class="charts-container">
          <div class="chart-card">
            <h4 class="chart-title">科目分布</h4>
            <div class="chart-wrapper">
              <div id="subject-distribution-chart" class="chart"></div>
            </div>
          </div>
          
          <div class="chart-card">
            <h4 class="chart-title">错误率分析</h4>
            <div class="chart-wrapper">
              <div id="error-rate-chart" class="chart"></div>
            </div>
          </div>
          
          <div class="chart-card">
            <h4 class="chart-title">难度分布</h4>
            <div class="chart-wrapper">
              <div id="difficulty-distribution-chart" class="chart"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, nextTick, reactive } from 'vue'
import * as echarts from 'echarts'

export default {
  name: 'WrongQuestions',
  setup() {
    const activeTab = ref('list')
    const selectedSubject = ref('')
    const selectedType = ref('')
    const sortBy = ref('time')
    const searchQuery = ref('')
    const currentPage = ref(1)
    const pageSize = ref(10)
    const showAnalysis = reactive({})

    const tabs = ref([
      { id: 'list', name: '错题列表' },
      { id: 'favorites', name: '我的收藏' },
      { id: 'statistics', name: '统计分析' }
    ])

    const switchTab = (tabId) => {
      activeTab.value = tabId
      // 在切换到统计标签时重新渲染图表
      if (tabId === 'statistics') {
        nextTick(() => {
          initCharts()
        })
      }
    }

    const mockQuestions = ref([
      {
        id: 1,
        subject: '数据结构',
        type: 'single',
        difficulty: 'medium',
        content: '在二叉搜索树中，中序遍历的结果是什么顺序？',
        options: [
          '随机顺序',
          '降序',
          '升序',
          '层次顺序'
        ],
        correctAnswer: 'C',
        userAnswer: 'B',
        errorRate: 65,
        explanation: '二叉搜索树的中序遍历会按照节点值的大小顺序访问节点，因此结果是升序排列。',
        relatedResources: [
          { id: 1, title: '二叉搜索树详解' },
          { id: 2, title: '树的遍历算法' }
        ],
        addTime: '2023-05-15',
        favorite: true
      },
      {
        id: 2,
        subject: '操作系统',
        type: 'multiple',
        difficulty: 'hard',
        content: '以下哪些是进程调度算法？',
        options: [
          '先来先服务(FCFS)',
          '最短作业优先(SJF)',
          '时间片轮转(RR)',
          '最短剩余时间优先(SRTF)'
        ],
        correctAnswer: 'A,B,C,D',
        userAnswer: 'A,C',
        errorRate: 58,
        explanation: '所有选项都是常见的进程调度算法，其中FCFS和SJF是不可抢占的，RR和SRTF是可抢占的。',
        relatedResources: [
          { id: 3, title: '进程调度算法详解' }
        ],
        addTime: '2023-05-14',
        favorite: false
      },
      {
        id: 3,
        subject: '计算机网络',
        type: 'judge',
        difficulty: 'medium',
        content: 'TCP协议提供的是无连接的数据传输服务。',
        options: null,
        correctAnswer: '错误',
        userAnswer: '正确',
        errorRate: 72,
        explanation: 'TCP协议提供的是面向连接的数据传输服务，而UDP才是无连接的协议。',
        relatedResources: [
          { id: 4, title: 'TCP与UDP协议对比' },
          { id: 5, title: '传输层协议详解' }
        ],
        addTime: '2023-05-12',
        favorite: true
      }
    ])

    const filteredQuestions = computed(() => {
      let result = mockQuestions.value.filter(question => {
        const matchesSubject = selectedSubject.value ? question.subject === selectedSubject.value : true
        const matchesType = selectedType.value ? question.type === selectedType.value : true
        const matchesSearch = searchQuery.value ? 
          question.content.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesType && matchesSearch
      })
      
      // 排序
      if (sortBy.value === 'time') {
        result.sort((a, b) => new Date(b.addTime) - new Date(a.addTime))
      } else if (sortBy.value === 'error-rate') {
        result.sort((a, b) => b.errorRate - a.errorRate)
      } else if (sortBy.value === 'difficulty') {
        const difficultyOrder = { easy: 1, medium: 2, hard: 3 }
        result.sort((a, b) => difficultyOrder[b.difficulty] - difficultyOrder[a.difficulty])
      }
      
      // 分页
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return result.slice(start, end)
    })

    const totalPages = computed(() => {
      const total = mockQuestions.value.filter(question => {
        const matchesSubject = selectedSubject.value ? question.subject === selectedSubject.value : true
        const matchesType = selectedType.value ? question.type === selectedType.value : true
        const matchesSearch = searchQuery.value ? 
          question.content.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesType && matchesSearch
      }).length
      return Math.ceil(total / pageSize.value)
    })

    const favoriteQuestions = computed(() => {
      return mockQuestions.value.filter(question => question.favorite)
    })

    const stats = ref({
      totalQuestions: 42,
      correctRate: 78,
      favoriteCount: 15,
      retestCount: 28
    })

    const getQuestionTypeText = (type) => {
      const typeMap = {
        single: '单选题',
        multiple: '多选题',
        judge: '判断题',
        fill: '填空题',
        program: '编程题'
      }
      return typeMap[type] || '未知题型'
    }

    const getDifficultyText = (difficulty) => {
      const difficultyMap = {
        easy: '简单',
        medium: '中等',
        hard: '困难'
      }
      return difficultyMap[difficulty] || '未知'
    }

    const isSelected = (question, optionIndex) => {
      if (!question.userAnswer) return false
      const userAnswers = question.userAnswer.split(',')
      return userAnswers.includes(String.fromCharCode(65 + optionIndex))
    }

    const isCorrectOption = (question, optionIndex) => {
      if (!question.correctAnswer) return false
      const correctAnswers = question.correctAnswer.split(',')
      return correctAnswers.includes(String.fromCharCode(65 + optionIndex))
    }

    const toggleAnalysis = (questionId) => {
      showAnalysis[questionId] = !showAnalysis[questionId]
    }

    const toggleFavorite = (questionId) => {
      const question = mockQuestions.value.find(q => q.id === questionId)
      if (question) {
        question.favorite = !question.favorite
      }
    }

    const removeQuestion = (questionId) => {
      const index = mockQuestions.value.findIndex(q => q.id === questionId)
      if (index !== -1) {
        mockQuestions.value.splice(index, 1)
      }
    }

    const retestQuestion = (questionId) => {
      console.log('重新测试题目:', questionId)
      // 这里可以添加实际的业务逻辑
    }

    const exportQuestions = () => {
      console.log('导出错题')
      // 这里可以添加实际的业务逻辑
    }

    const clearAllQuestions = () => {
      if (confirm('确定要清空所有错题吗？此操作不可恢复。')) {
        mockQuestions.value = []
      }
    }

    const prevPage = () => {
      if (currentPage.value > 1) {
        currentPage.value--
      }
    }

    const nextPage = () => {
      if (currentPage.value < totalPages.value) {
        currentPage.value++
      }
    }

    const initCharts = () => {
      // 初始化科目分布图表
      const subjectChartElement = document.getElementById('subject-distribution-chart')
      if (subjectChartElement) {
        const subjectChart = echarts.init(subjectChartElement)
        subjectChart.setOption({
          tooltip: {
            trigger: 'item'
          },
          legend: {
            bottom: '0%',
            left: 'center'
          },
          series: [{
            name: '科目分布',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 18,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: [
              { value: 15, name: '数据结构' },
              { value: 12, name: '操作系统' },
              { value: 8, name: '计算机网络' },
              { value: 5, name: '数据库' },
              { value: 2, name: '算法' }
            ]
          }]
        })
      }

      // 初始化错误率分析图表
      const errorRateChartElement = document.getElementById('error-rate-chart')
      if (errorRateChartElement) {
        const errorRateChart = echarts.init(errorRateChartElement)
        errorRateChart.setOption({
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: ['60-70%', '70-80%', '80-90%', '90-100%']
          },
          yAxis: {
            type: 'value',
            name: '题目数量'
          },
          series: [{
            data: [8, 15, 12, 9],
            type: 'bar',
            itemStyle: {
              color: '#0a84ff'
            }
          }]
        })
      }

      // 初始化难度分布图表
      const difficultyChartElement = document.getElementById('difficulty-distribution-chart')
      if (difficultyChartElement) {
        const difficultyChart = echarts.init(difficultyChartElement)
        difficultyChart.setOption({
          tooltip: {
            trigger: 'item'
          },
          legend: {
            bottom: '0%',
            left: 'center'
          },
          series: [{
            name: '难度分布',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 18,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: [
              { value: 12, name: '简单' },
              { value: 20, name: '中等' },
              { value: 10, name: '困难' }
            ]
          }]
        })
      }
    }

    onMounted(() => {
      // 初始化图表
      nextTick(() => {
        initCharts()
      })
    })

    return {
      activeTab,
      selectedSubject,
      selectedType,
      sortBy,
      searchQuery,
      currentPage,
      pageSize,
      showAnalysis,
      tabs,
      mockQuestions,
      filteredQuestions,
      totalPages,
      favoriteQuestions,
      stats,
      switchTab,
      getQuestionTypeText,
      getDifficultyText,
      isSelected,
      isCorrectOption,
      toggleAnalysis,
      toggleFavorite,
      removeQuestion,
      retestQuestion,
      exportQuestions,
      clearAllQuestions,
      prevPage,
      nextPage
    }
  }
}
</script>

<style scoped>
.wrong-questions-container {
  padding: 2rem;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
}

.page-title {
  font-size: 2.4rem;
  color: #0a84ff;
  margin-bottom: 1rem;
}

.page-description {
  font-size: 1.6rem;
  color: #666;
}

.wrong-questions-tabs {
  margin-bottom: 3rem;
}

.tab-buttons {
  display: flex;
  justify-content: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.tab-btn {
  padding: 1rem 2rem;
  background: #f0f2f5;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.6rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn:hover {
  background: #e1e5ea;
}

.tab-btn.active {
  background: #0a84ff;
  color: white;
}

/* 错题列表样式 */
.wrong-questions-list-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-section {
  margin-bottom: 3rem;
}

.filter-controls {
  display: flex;
  gap: 2rem;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 2rem;
}

.action-buttons {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.filter-select {
  padding: 0.8rem 1.2rem;
  border: 1px solid #eaecef;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  background: white;
}

.search-box {
  display: flex;
  align-items: center;
}

.search-input {
  padding: 0.8rem 1.2rem;
  border: 1px solid #eaecef;
  border-radius: 0.8rem 0 0 0.8rem;
  font-size: 1.4rem;
  width: 20rem;
}

.search-btn {
  padding: 0.8rem 1.2rem;
  background: #0a84ff;
  color: white;
  border: none;
  border-radius: 0 0.8rem 0.8rem 0;
  cursor: pointer;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  margin-bottom: 3rem;
}

.question-card {
  border: 1px solid #eaecef;
  border-radius: 1.2rem;
  padding: 2rem;
  transition: all 0.3s ease;
}

.question-card:hover {
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.question-meta {
  display: flex;
  gap: 1rem;
  align-items: center;
  flex-wrap: wrap;
}

.subject-tag, .type-tag, .difficulty-tag {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
}

.subject-tag {
  background: rgba(10, 132, 255, 0.1);
  color: #0a84ff;
}

.type-tag {
  background: rgba(114, 46, 209, 0.1);
  color: #722ed1;
}

.difficulty-tag {
  font-weight: 500;
}

.difficulty-easy {
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
}

.difficulty-medium {
  background: rgba(250, 173, 20, 0.1);
  color: #faad14;
}

.difficulty-hard {
  background: rgba(245, 34, 45, 0.1);
  color: #f5222d;
}

.error-rate {
  font-size: 1.2rem;
  color: #f5222d;
  font-weight: 500;
}

.add-time {
  font-size: 1.2rem;
  color: #999;
}

.question-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.4rem;
  cursor: pointer;
  color: #666;
}

.action-btn:hover {
  background: #e1e5ea;
}

.action-btn .fas.fa-heart {
  color: #f5222d;
}

.question-content {
  margin-bottom: 2rem;
}

.question-text {
  font-size: 1.6rem;
  margin-bottom: 1.5rem;
  color: #1a1a1a;
  line-height: 1.6;
}

.question-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.option {
  padding: 1.2rem;
  border: 1px solid #eaecef;
  border-radius: 0.6rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 1.4rem;
  transition: all 0.3s ease;
}

.option.selected {
  border-color: #0a84ff;
  background: rgba(10, 132, 255, 0.05);
}

.option.correct {
  border-color: #52c41a;
  background: rgba(82, 196, 26, 0.05);
}

.option-label {
  font-weight: 500;
  min-width: 2rem;
}

.option-text {
  flex: 1;
}

.correct-indicator {
  color: #52c41a;
  font-weight: bold;
}

.answer-analysis {
  padding: 1.5rem;
  background: #f7f9fa;
  border-radius: 0.6rem;
  margin-top: 1.5rem;
}

.correct-answer, .answer-explanation {
  margin-bottom: 1rem;
  font-size: 1.4rem;
}

.answer-explanation {
  line-height: 1.6;
}

.related-resources {
  font-size: 1.4rem;
}

.resource-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-top: 0.5rem;
}

.resource-tag {
  padding: 0.3rem 0.8rem;
  background: rgba(10, 132, 255, 0.1);
  color: #0a84ff;
  border-radius: 1rem;
  font-size: 1.2rem;
}

.question-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn-outline {
  padding: 0.8rem 1.5rem;
  font-size: 1.4rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
}

.page-btn {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.4rem;
  cursor: pointer;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 1.4rem;
  color: #666;
}

/* 收藏夹样式 */
.favorites-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.favorites-header {
  margin-bottom: 3rem;
  text-align: center;
}

.favorites-title {
  font-size: 2rem;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.favorites-desc {
  font-size: 1.6rem;
  color: #666;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 统计分析样式 */
.statistics-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stats-header {
  margin-bottom: 3rem;
  text-align: center;
}

.stats-title {
  font-size: 2rem;
  color: #1a1a1a;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(25rem, 1fr));
  gap: 2rem;
  margin-bottom: 3rem;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 2rem;
  background: #f7f9fa;
  border-radius: 1.2rem;
}

.stat-icon {
  width: 6rem;
  height: 6rem;
  border-radius: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  color: white;
}

.bg-blue {
  background: linear-gradient(135deg, #0a84ff, #0b61a4);
}

.bg-green {
  background: linear-gradient(135deg, #52c41a, #3aab0d);
}

.bg-orange {
  background: linear-gradient(135deg, #faad14, #d99500);
}

.bg-purple {
  background: linear-gradient(135deg, #722ed1, #531dab);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 2.4rem;
  font-weight: bold;
  color: #1a1a1a;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 1.4rem;
  color: #666;
}

.charts-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(40rem, 1fr));
  gap: 2rem;
}

.chart-card {
  background: #f7f9fa;
  border-radius: 1.2rem;
  padding: 2rem;
}

.chart-title {
  font-size: 1.8rem;
  margin-bottom: 1.5rem;
  color: #1a1a1a;
}

.chart-wrapper {
  height: 30rem;
}

.chart {
  width: 100%;
  height: 100%;
}

@media (max-width: 768px) {
  .filter-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .question-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .question-footer {
    justify-content: center;
  }
  
  .charts-container {
    grid-template-columns: 1fr;
  }
}
</style>