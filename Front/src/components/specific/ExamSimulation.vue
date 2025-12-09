<template>
  <div class="exam-simulation-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-vial"></i> 模拟考试
      </h2>
      <p class="page-description">通过模拟考试检验学习成果，查漏补缺</p>
    </div>

    <!-- Result View -->
    <div v-if="isShowingResult" class="exam-result-view">
         <div class="result-card">
              <div class="result-header">
                  <i class="fas fa-trophy result-icon"></i>
                  <h3>考试结束</h3>
                  <div class="score-display">
                      <span class="score-val">{{ examResult.examSession.totalScore }}</span>
                      <span class="score-label">分</span>
                  </div>
              </div>
              <div class="result-stats">
                   <div class="r-stat-item">
                       <span class="label">正确题数</span>
                       <span class="val green">{{ examResult.correctCount }}</span>
                   </div>
                   <div class="r-stat-item">
                       <span class="label">错误题数</span>
                       <span class="val red">{{ examResult.wrongCount }}</span>
                   </div>
                   <div class="r-stat-item">
                       <span class="label">正确率</span>
                       <span class="val blue">{{ examResult.correctRate.toFixed(1) }}%</span>
                   </div>
              </div>
              <div class="result-actions">
                   <button class="btn btn-primary" @click="closeResult">查看错题</button>
                   <button class="btn btn-outline" @click="closeResult">返回列表</button>
              </div>
         </div>
    </div>

    <!-- Exam Taking View -->
    <div v-else-if="isTakingExam" class="exam-taking-view">
        <div class="taking-header">
            <div class="timer-box">
                <i class="fas fa-clock"></i> {{ formattedTime }}
            </div>
            <button class="btn btn-danger" @click="finishExam(false)">交卷</button>
        </div>
        
        <div class="question-area" v-if="currentQuestions.length > 0">
             <div class="question-progress">
                  题目 {{ currentQuestionIndex + 1 }} / {{ currentQuestions.length }}
             </div>
             
             <div class="current-question-card">
                 <div class="q-title">
                    <span class="q-type-badge">{{ getQuestionTypeText(currentQuestions[currentQuestionIndex].questionType) }}</span>
                    {{ currentQuestions[currentQuestionIndex].content }}
                 </div>
                 
                 <div class="q-options">
                      <div 
                        v-for="(val, key) in currentQuestions[currentQuestionIndex].options" 
                        :key="key" 
                        class="option-row"
                        :class="{ 'selected': userAnswers[currentQuestions[currentQuestionIndex].id] === key }"
                        @click="() => {
                            userAnswers[currentQuestions[currentQuestionIndex].id] = key;
                            submitAnswer(currentQuestions[currentQuestionIndex].id, key);
                        }"
                      >
                          <span class="option-key">{{ key }}.</span>
                          <span class="option-val">{{ val }}</span>
                      </div>
                 </div>
             </div>
             
             <div class="taking-nav">
                  <button class="btn btn-outline" @click="prevQuestion" :disabled="currentQuestionIndex===0">上一题</button>
                  <button class="btn btn-primary" @click="nextQuestion" :disabled="currentQuestionIndex===currentQuestions.length-1">下一题</button>
             </div>
        </div>
    </div>

    <div v-else class="exam-tabs">
      <div class="tab-buttons">
        <button 
          v-for="tab in examTabs" 
          :key="tab.id"
          :class="['tab-btn', { active: activeTab === tab.id }]"
          @click="switchTab(tab.id)"
        >
          {{ tab.name }}
        </button>
      </div>
    </div>

    <!-- Tab Navigation -->
    <div v-if="!isTakingExam && !isShowingResult" class="tab-navigation">
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'list' }"
        @click="activeTab = 'list'"
      >
        <i class="fas fa-list"></i> 试卷列表
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'random' }"
        @click="activeTab = 'random'"
      >
        <i class="fas fa-random"></i> 随机挑战
      </button>
    </div>

    <!-- Random Challenge View -->
    <div v-if="!isTakingExam && !isShowingResult && activeTab === 'random'" class="random-challenge-view">
      <div class="challenge-header">
        <h3><i class="fas fa-trophy"></i> 随机挑战模式</h3>
        <p class="challenge-desc">从题库中随机抽取20道题目,快速测试你的知识水平!</p>
      </div>
      
      <div class="subject-cards">
        <div 
          v-for="subject in subjects" 
          :key="subject.key"
          class="subject-card"
          @click="startRandomExam(subject.key)"
        >
          <div class="subject-icon" :style="{ background: subject.color }">
            <i :class="subject.icon"></i>
          </div>
          <h4 class="subject-name">{{ subject.name }}</h4>
          <p class="subject-desc">{{ subject.desc }}</p>
          <div class="subject-stats">
            <span><i class="fas fa-question-circle"></i> 20题</span>
            <span><i class="fas fa-clock"></i> 60分钟</span>
          </div>
          <button class="start-btn">
            <i class="fas fa-play"></i> 开始挑战
          </button>
        </div>
      </div>
    </div>

    <!-- 考试注意事项对话框 -->
    <div v-if="showInstructionsDialog" class="dialog-overlay" @click.self="showInstructionsDialog = false">
      <div class="instructions-dialog">
        <h3><i class="fas fa-info-circle"></i> 考试须知</h3>
        <div class="instructions-content">
          <div class="instruction-item">
            <i class="fas fa-clock"></i>
            <span>考试时长：{{ selectedPaper?.duration || 90 }}分钟</span>
          </div>
          <div class="instruction-item">
            <i class="fas fa-file-alt"></i>
            <span>题目数量：{{ selectedPaper?.questionCount || 0 }}题</span>
          </div>
          <div class="instruction-item">
            <i class="fas fa-star"></i>
            <span>总分：{{ selectedPaper?.totalScore || 100 }}分</span>
          </div>
          <div class="instruction-item">
            <i class="fas fa-exclamation-triangle"></i>
            <span>考试开始后不可暂停，请确保网络稳定</span>
          </div>
          <div class="instruction-item">
            <i class="fas fa-check-circle"></i>
            <span>答题完成后请及时提交，超时将自动提交</span>
          </div>
        </div>
        <div class="dialog-actions">
          <button class="btn btn-outline" @click="showInstructionsDialog = false">取消</button>
          <button class="btn btn-primary" @click="confirmStartExam">开始考试</button>
        </div>
      </div>
    </div>

    <!-- 考试列表视图 -->
    <!-- 考试列表视图 -->
    <div v-if="!isTakingExam && !isShowingResult && activeTab === 'list'" class="exam-list-view">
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
          
          <select v-model="difficultyFilter" class="filter-select">
            <option value="">全部难度</option>
            <option value="easy">简单</option>
            <option value="medium">中等</option>
            <option value="hard">困难</option>
          </select>
          
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="搜索试卷..." 
              class="search-input"
            />
            <button class="search-btn">
              <i class="fas fa-search"></i>
            </button>
          </div>
        </div>
      </div>

      <div class="exam-grid">
        <div 
          v-for="exam in filteredExams" 
          :key="exam.id"
          class="exam-card"
        >
          <div class="exam-header">
            <h3 class="exam-title">{{ exam.title }}</h3>
            <div class="exam-meta">
              <span class="meta-item">
                <i class="fas fa-book"></i>
                {{ exam.subject }}
              </span>
              <span class="meta-item difficulty" :class="'difficulty-' + exam.difficulty">
                {{ getDifficultyText(exam.difficulty) }}
              </span>
            </div>
          </div>
          
          <div class="exam-details">
            <div class="detail-row">
              <span class="detail-label">题目数量:</span>
              <span class="detail-value">{{ exam.questionCount }}题</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">考试时长:</span>
              <span class="detail-value">{{ exam.duration }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">总分:</span>
              <span class="detail-value">{{ exam.totalScore }}分</span>
            </div>
          </div>
          
          <div class="exam-footer">
            <div class="exam-stats">
              <span class="stat-item">
                <i class="fas fa-users"></i>
                {{ exam.participants }}人参加
              </span>
              <span class="stat-item">
                <i class="fas fa-star"></i>
                {{ exam.averageScore }}分平均分
              </span>
            </div>
            <button 
              class="btn btn-primary start-btn"
              @click="showExamInstructions(exam)"
            >
              开始考试
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 考试统计视图 -->
    <!-- 考试统计视图 -->
    <div v-if="!isTakingExam && !isShowingResult && activeTab === 'stats'" class="exam-stats-view">
      <div class="stats-header">
        <h3 class="stats-title">考试统计</h3>
        <div class="stats-period">
          <select v-model="statsPeriod" class="period-select">
            <option value="week">近一周</option>
            <option value="month">近一月</option>
            <option value="quarter">近三月</option>
            <option value="year">近一年</option>
          </select>
        </div>
      </div>

      <div class="stats-content">
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon bg-blue">
              <i class="fas fa-file-alt"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ examStats.totalExams }}</div>
              <div class="stat-label">总考试数</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-green">
              <i class="fas fa-check-circle"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ examStats.completedExams }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-orange">
              <i class="fas fa-chart-line"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ examStats.averageScore }}分</div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon bg-purple">
              <i class="fas fa-trophy"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ examStats.highestScore }}分</div>
              <div class="stat-label">最高分</div>
            </div>
          </div>
        </div>

        <div class="charts-container">
          <div class="chart-card">
            <h4 class="chart-title">成绩趋势</h4>
            <div class="chart-wrapper">
              <div id="score-trend-chart" class="chart"></div>
            </div>
          </div>
          
          <div class="chart-card">
            <h4 class="chart-title">科目分布</h4>
            <div class="chart-wrapper">
              <div id="subject-distribution-chart" class="chart"></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 错题分析视图 -->
    <!-- 错题分析视图 -->
    <div v-if="!isTakingExam && !isShowingResult && activeTab === 'analysis'" class="exam-analysis-view">
      <div class="analysis-header">
        <h3 class="analysis-title">错题分析</h3>
        <div class="analysis-filters">
          <select v-model="analysisSubject" class="filter-select">
            <option value="">全部科目</option>
            <option value="data-structure">数据结构</option>
            <option value="operating-system">操作系统</option>
            <option value="computer-network">计算机网络</option>
            <option value="database">数据库</option>
          </select>
          
          <select v-model="analysisType" class="filter-select">
            <option value="">全部题型</option>
            <option value="single">单选题</option>
            <option value="multiple">多选题</option>
            <option value="judge">判断题</option>
            <option value="fill">填空题</option>
          </select>
        </div>
      </div>

      <div class="analysis-content">
        <div class="wrong-questions-summary">
          <div class="summary-card">
            <h4 class="summary-title">错题概览</h4>
            <div class="summary-stats">
              <div class="stat-item">
                <div class="stat-number">{{ wrongQuestionsStats.total }}</div>
                <div class="stat-desc">总错题数</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ wrongQuestionsStats.correctRate }}%</div>
                <div class="stat-desc">正确率</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ wrongQuestionsStats.recent }}</div>
                <div class="stat-desc">最近错题</div>
              </div>
            </div>
          </div>
        </div>

        <div class="wrong-questions-list">
          <h4 class="list-title">高频错题</h4>
          <div class="questions-container">
            <div 
              v-for="question in wrongQuestions" 
              :key="question.id"
              class="question-item"
            >
              <div class="question-header">
                <div class="question-meta">
                  <span class="subject-tag">{{ question.subject }}</span>
                  <span class="type-tag">{{ getQuestionTypeText(question.type) }}</span>
                  <span class="error-rate">{{ question.errorRate }}%错误率</span>
                </div>
                <div class="question-actions">
                  <button class="action-btn">
                    <i class="fas fa-redo"></i> 重做
                  </button>
                  <button class="action-btn">
                    <i class="fas fa-bookmark"></i> 收藏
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
                  >
                    {{ String.fromCharCode(65 + index) }}. {{ option }}
                  </div>
                </div>
                <div class="correct-answer">
                  <strong>正确答案:</strong> {{ question.correctAnswer }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, nextTick, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import apiClient from '../../api/request'

export default {
  name: 'ExamSimulation',
  setup() {
    const activeTab = ref('list')
    const selectedSubject = ref('')
    const difficultyFilter = ref('')
    const searchQuery = ref('')
    const statsPeriod = ref('month')
    const analysisSubject = ref('')
    const analysisType = ref('')

    const isTakingExam = ref(false)
    const isShowingResult = ref(false)
    const examResult = ref(null)
    const currentExamSession = ref(null)
    const currentQuestions = ref([])
    const currentQuestionIndex = ref(0)
    const userAnswers = ref({}) 
    const timeLeft = ref(0);
    const formattedTime = computed(() => {
      const minutes = Math.floor(timeLeft.value / 60);
      const seconds = timeLeft.value % 60;
      return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    });
    let timerInterval = null;

    const examTabs = ref([
      { id: 'list', name: '试卷列表' },
      { id: 'stats', name: '考试统计' },
      { id: 'analysis', name: '错题分析' }
    ])

    const switchTab = (tabId) => {
      activeTab.value = tabId
      // 在切换到统计或分析标签时重新获取数据和渲染图表
      if (tabId === 'stats') {
        fetchExamStats()
        nextTick(() => {
          initCharts()
        })
      } else if (tabId === 'analysis') {
        fetchWrongQuestions()
        nextTick(() => {
          initCharts()
        })
      }
    }

    const mockExams = ref([])

    const fetchExams = async () => {
      try {
        const response = await apiClient.get('/api/exam/papers')
        if (response.data.success) {
           mockExams.value = response.data.data.map(p => ({
             id: p.id,
             title: p.title,
             subject: p.subject || '未分类',
             difficulty: 'medium', // Default
             questionCount: p.paperQuestions ? p.paperQuestions.length : 0,
             duration: (p.duration || 90) + '分钟',
             durationRaw: p.duration || 90,
             totalScore: p.totalScore,
             participants: 0,
             averageScore: 0
           }))
        }
      } catch (error) {
        console.error('Fetch exams failed', error)
      }
    }

    const filteredExams = computed(() => {
      return mockExams.value.filter(exam => {
        const matchesSubject = selectedSubject.value ? exam.subject === selectedSubject.value : true
        const matchesDifficulty = difficultyFilter.value ? exam.difficulty === difficultyFilter.value : true
        const matchesSearch = searchQuery.value ? exam.title.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesDifficulty && matchesSearch
      })
    })

    const examStats = ref({
      totalExams: 0,
      completedExams: 0,
      averageScore: 0,
      highestScore: 0
    })

    const wrongQuestionsStats = ref({
      total: 0,
      correctRate: 0,
      recent: 0
    })

    const wrongQuestions = ref([])

    const isLoadingStats = ref(false)
    const isLoadingWrongQuestions = ref(false)

    // 获取考试统计数据
    const fetchExamStats = async () => {
      try {
        isLoadingStats.value = true
        const response = await apiClient.get('/api/exam/stats')
        if (response.data.success) {
          const stats = response.data.data
          examStats.value = {
            totalExams: stats.totalExams || 0,
            completedExams: stats.finishedExams || 0,
            averageScore: Math.round(stats.averageScore || 0),
            highestScore: stats.highestScore || 0
          }
        }
      } catch (error) {
        console.error('获取考试统计失败:', error)
      } finally {
        isLoadingStats.value = false
      }
    }

    // 获取错题数据
    const fetchWrongQuestions = async () => {
      try {
        isLoadingWrongQuestions.value = true
        const response = await apiClient.get('/api/mistakes/stats')
        if (response.data.success) {
          wrongQuestionsStats.value = response.data.data
        }

        // 获取错题列表
        const mistakesResponse = await apiClient.get('/api/mistakes')
        if (mistakesResponse.data.success) {
          wrongQuestions.value = mistakesResponse.data.data.map(mistake => ({
            id: mistake.id,
            subject: mistake.question?.knowledgePoint || '未分类',
            type: mistake.question?.questionType?.toLowerCase() || 'single',
            content: mistake.question?.content || '',
            options: mistake.question?.options || null,
            correctAnswer: mistake.question?.correctAnswer || '',
            errorRate: mistake.errorCount || 0
          }))
        }
      } catch (error) {
        console.error('获取错题数据失败:', error)
      } finally {
        isLoadingWrongQuestions.value = false
      }
    }

    const getDifficultyText = (difficulty) => {
      const difficultyMap = {
        easy: '简单',
        medium: '中等',
        hard: '困难'
      }
      return difficultyMap[difficulty] || '未知'
    }

    const getQuestionTypeText = (type) => {
      const typeMap = {
        single: '单选题',
        multiple: '多选题',
        judge: '判断题',
        fill: '填空题'
      }
      return typeMap[type] || '未知题型'
    }

    const initCharts = () => {
      // 初始化成绩趋势图表
      const scoreTrendChartElement = document.getElementById('score-trend-chart')
      if (scoreTrendChartElement) {
        const scoreTrendChart = echarts.init(scoreTrendChartElement)
        scoreTrendChart.setOption({
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: ['1月', '2月', '3月', '4月', '5月']
          },
          yAxis: {
            type: 'value',
            name: '分数'
          },
          series: [{
            data: [65, 72, 68, 75, 72.5],
            type: 'line',
            smooth: true,
            itemStyle: {
              color: '#0a84ff'
            },
            areaStyle: {
              color: 'rgba(10, 132, 255, 0.1)'
            }
          }]
        })
      }

      // 初始化科目分布图表
      const subjectDistributionChartElement = document.getElementById('subject-distribution-chart')
      if (subjectDistributionChartElement) {
        const subjectDistributionChart = echarts.init(subjectDistributionChartElement)
        subjectDistributionChart.setOption({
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
              { value: 35, name: '数据结构' },
              { value: 25, name: '操作系统' },
              { value: 20, name: '计算机网络' },
              { value: 15, name: '数据库' },
              { value: 5, name: '算法' }
            ]
          }]
        })
      }
    }

    onMounted(() => {
      fetchExams();
      fetchExamStats();
      fetchWrongQuestions();
      // 初始化图表
      nextTick(() => {
        initCharts()
      })
    })
    
    onUnmounted(() => {
        if(timerInterval) clearInterval(timerInterval);
    })

    // 随机挑战科目配置 - 精美渐变设计
    const subjects = ref([
      {
        key: '数据结构',
        name: '数据结构',
        desc: '栈、队列、树、图等数据结构',
        icon: 'fas fa-project-diagram',
        color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
      },
      {
        key: '操作系统',
        name: '操作系统',
        desc: '进程管理、内存管理、文件系统',
        icon: 'fas fa-desktop',
        color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
      },
      {
        key: '计算机网络',
        name: '计算机网络',
        desc: 'TCP/IP、HTTP、网络协议',
        icon: 'fas fa-network-wired',
        color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'  
      },
      {
        key: '计算机组成原理',
        name: '计算机组成原理',
        desc: 'CPU、存储器、指令系统',
        icon: 'fas fa-microchip',
        color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
      }
    ])

    // 随机考试方法
    const startRandomExam = async (subject) => {
      try {
        const response = await apiClient.post('/api/exam/random', {
          subject: subject
        })
        
        if (response.data.success) {
          const session = response.data.data
          await startExam(session.examPaper.id)
        } else {
          alert('创建随机考试失败: ' + (response.data.message || ''))
        }
      } catch (error) {
        console.error('创建随机考试失败:', error)
        alert('创建随机考试失败，请稍后重试')
      }
    }

    // 考试相关状态
    const showInstructionsDialog = ref(false)
    const selectedPaper = ref(null)

    // 显示考试须知
    const showExamInstructions = (exam) => {
      selectedPaper.value = exam
      showInstructionsDialog.value = true
    }

    // 确认开始考试
    const confirmStartExam = async () => {
      showInstructionsDialog.value = false
      await startExam(selectedPaper.value.id)
    }

    // 开始考试
    const startExam = async (paperId) => {
      try {
        // 1. 创建考试会话
        const sessionResponse = await apiClient.post('/api/exam/start', {
          paperId: paperId
        })
        
        if (!sessionResponse.data.success) {
          alert('创建考试会话失败: ' + sessionResponse.data.message)
          return
        }
        
        const session = sessionResponse.data.data
        currentExamSession.value = session
        
        // 2. 获取考试题目
        const questionsResponse = await apiClient.get(`/api/exam/sessions/${session.id}/questions`)
        
        if (!questionsResponse.data.success) {
          alert('加载题目失败')
          return
        }
        
        currentQuestions.value = questionsResponse.data.data || []
        currentQuestionIndex.value = 0
        userAnswers.value = {}
        
        // 3. 设置考试时长并开始计时
        timeLeft.value = (session.examPaper.duration || 90) * 60
        startTimer()
        
        // 4. 进入考试模式
        isTakingExam.value = true
        
      } catch (error) {
        console.error('开始考试失败:', error)
        alert('开始考试失败，请稍后重试')
      }
    }

    // 开始计时器
    const startTimer = () => {
      if (timerInterval) clearInterval(timerInterval)
      
      timerInterval = setInterval(() => {
        if (timeLeft.value > 0) {
          timeLeft.value--
        } else {
          // 时间到，自动交卷
          finishExam(true)
        }
      }, 1000)
    }

    // 提交答案
    const submitAnswer = async (questionId, answer) => {
      try {
        await apiClient.post(`/api/exam/sessions/${currentExamSession.value.id}/answer`, {
          questionId: questionId,
          answer: answer
        })
      } catch (error) {
        console.error('提交答案失败:', error)
      }
    }

    // 下一题
    const nextQuestion = () => {
      if (currentQuestionIndex.value < currentQuestions.value.length - 1) {
        currentQuestionIndex.value++
      }
    }

    // 上一题
    const prevQuestion = () => {
      if (currentQuestionIndex.value > 0) {
        currentQuestionIndex.value--
      }
    }

    // 完成考试
    const finishExam = async (isTimeout = false) => {
      if (!isTimeout) {
        if (!confirm('确定要交卷吗？')) return
      }
      
      try {
        const response = await apiClient.post(`/api/exam/sessions/${currentExamSession.value.id}/submit`)
        
        if (response.data.success) {
          examResult.value = response.data.data
          isTakingExam.value = false
          isShowingResult.value = true
          
          if (timerInterval) {
            clearInterval(timerInterval)
            timerInterval = null
          }
        }
      } catch (error) {
        console.error('交卷失败:', error)
        alert('交卷失败，请稍后重试')
      }
    }

    // 关闭结果页
    const closeResult = () => {
      examResult.value = null
      isShowingResult.value = false
    }

    return {
      activeTab,
      selectedSubject,
      difficultyFilter,
      searchQuery,
      statsPeriod,
      analysisSubject,
      analysisType,
      examTabs,
      mockExams,
      filteredExams,
      examStats,
      wrongQuestionsStats,
      wrongQuestions,
      switchTab,
      getDifficultyText,
      getQuestionTypeText,
      startExam,
      isTakingExam,
      currentQuestions,
      currentQuestionIndex,
      currentExamSession,
      userAnswers,
      formattedTime,
      submitAnswer,
      finishExam,
      nextQuestion,
      prevQuestion,
      isShowingResult,
      examResult,
      closeResult,
      subjects,
      startRandomExam,
      showInstructionsDialog,
      selectedPaper,
      showExamInstructions,
      confirmStartExam,
      nextQuestion,
      prevQuestion
    }
  }
}
</script>

<style scoped>
.exam-simulation-container {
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

.exam-tabs {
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

/* 考试列表样式 */
.exam-list-view {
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

.exam-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(35rem, 1fr));
  gap: 2rem;
}

.exam-card {
  border: 1px solid #eaecef;
  border-radius: 1.2rem;
  padding: 2rem;
  transition: all 0.3s ease;
}

.exam-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.exam-header {
  margin-bottom: 1.5rem;
}

.exam-title {
  font-size: 1.8rem;
  margin-bottom: 1rem;
  color: #1a1a1a;
}

.exam-meta {
  display: flex;
  gap: 1.5rem;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.4rem;
  color: #666;
}

.difficulty {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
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

.exam-details {
  margin-bottom: 2rem;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.8rem;
}

.detail-label {
  font-size: 1.4rem;
  color: #666;
}

.detail-value {
  font-size: 1.4rem;
  font-weight: 500;
  color: #1a1a1a;
}

.exam-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-stats {
  display: flex;
  gap: 1.5rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.2rem;
  color: #666;
}

.start-btn {
  padding: 0.8rem 2rem;
  font-size: 1.6rem;
}

/* 考试统计样式 */
.exam-stats-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3rem;
}

.stats-title {
  font-size: 2rem;
  color: #1a1a1a;
}

.period-select {
  padding: 0.8rem 1.2rem;
  border: 1px solid #eaecef;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  background: white;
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

/* 错题分析样式 */
.exam-analysis-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.analysis-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3rem;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.analysis-title {
  font-size: 2rem;
  color: #1a1a1a;
}

.analysis-filters {
  display: flex;
  gap: 1.5rem;
}

.summary-card {
  background: #f7f9fa;
  border-radius: 1.2rem;
  padding: 2rem;
  margin-bottom: 3rem;
}

.summary-title {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #1a1a1a;
}

.summary-stats {
  display: flex;
  justify-content: space-around;
  gap: 1rem;
  flex-wrap: wrap;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 2.8rem;
  font-weight: bold;
  color: #0a84ff;
  margin-bottom: 0.5rem;
}

.stat-desc {
  font-size: 1.4rem;
  color: #666;
}

.list-title {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #1a1a1a;
}

.questions-container {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.question-item {
  border: 1px solid #eaecef;
  border-radius: 1.2rem;
  padding: 2rem;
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
}

.subject-tag, .type-tag {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  background: rgba(10, 132, 255, 0.1);
  color: #0a84ff;
}

.error-rate {
  font-size: 1.2rem;
  color: #f5222d;
  font-weight: 500;
}

.question-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: #f0f2f5;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.2rem;
  cursor: pointer;
}

.action-btn:hover {
  background: #e1e5ea;
}

.question-content {
  padding-top: 1.5rem;
  border-top: 1px solid #eaecef;
}

.question-text {
  font-size: 1.6rem;
  margin-bottom: 1.5rem;
  color: #1a1a1a;
}

.question-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.option {
  padding: 1rem;
  background: #f7f9fa;
  border-radius: 0.6rem;
  font-size: 1.4rem;
}

.correct-answer {
  padding: 1rem;
  background: rgba(82, 196, 26, 0.1);
  border-radius: 0.6rem;
  font-size: 1.4rem;
  color: #52c41a;
  font-weight: 500;
}

/* Taking Exam Styles */
.exam-taking-view {
    background: white;
    padding: 2rem;
    border-radius: 1.2rem;
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}
.taking-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 2rem;
    border-bottom: 1px solid #eee;
    padding-bottom: 1rem;
}
.timer-box {
    font-size: 1.8rem;
    font-weight: bold;
    color: #ff4d4f;
}
.question-progress {
    font-size: 1.4rem;
    color: #666;
    margin-bottom: 1rem;
}
.current-question-card {
    margin-bottom: 2rem;
}
.q-title {
    font-size: 1.6rem;
    margin-bottom: 1.5rem;
    line-height: 1.5;
}
.q-type-badge {
    background: #0a84ff;
    color: white;
    padding: 0.2rem 0.6rem;
    border-radius: 0.4rem;
    font-size: 1.2rem;
    margin-right: 0.8rem;
}
.option-row {
    display: flex;
    padding: 1rem;
    border: 1px solid #eee;
    border-radius: 0.8rem;
    margin-bottom: 0.8rem;
    cursor: pointer;
    transition: all 0.2s;
}
.option-row:hover {
    background: #f5f7fa;
}
.option-row.selected {
    background: #e6f7ff;
    border-color: #1890ff;
}
.option-key {
    font-weight: bold;
    margin-right: 1rem;
    min-width: 2rem;
}
.taking-nav {
    display: flex;
    justify-content: space-between;
    margin-top: 2rem;
}

/* Result View Styles */
.exam-result-view {
    background: white;
    padding: 3rem;
    border-radius: 1.2rem;
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
    text-align: center;
}
.result-card {
    max-width: 600px;
    margin: 0 auto;
}
.result-header {
    margin-bottom: 3rem;
}
.result-icon {
    font-size: 6rem;
    color: #faad14;
    margin-bottom: 1.5rem;
}
.score-display {
    margin-top: 1rem;
}
.score-val {
    font-size: 4rem;
    font-weight: bold;
    color: #0a84ff;
}
.score-label {
    font-size: 1.6rem;
    color: #666;
    margin-left: 0.5rem;
}
.result-stats {
    display: flex;
    justify-content: space-around;
    margin-bottom: 3rem;
    padding: 2rem;
    background: #f7f9fa;
    border-radius: 1rem;
}
.r-stat-item {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
}
.r-stat-item .val {
    font-size: 2rem;
    font-weight: bold;
}
.r-stat-item .val.green { color: #52c41a; }
.r-stat-item .val.red { color: #f5222d; }
.r-stat-item .val.blue { color: #0a84ff; }
.result-actions {
    display: flex;
    justify-content: center;
    gap: 1.5rem;
}

@media (max-width: 768px) {
  .filter-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .exam-footer {
    flex-direction: column;
    gap: 1.5rem;
    align-items: flex-start;
  }
  
  .analysis-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .analysis-filters {
    width: 100%;
  }
  
  .question-header {
    flex-direction: column;
    align-items: flex-start;
  }
}

/* Tab Navigation - 精美设计 */
.tab-navigation {
  display: flex;
  gap: 1.6rem;
  margin-bottom: 3.2rem;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 0.8rem;
  border-radius: 1.6rem;
  box-shadow: 0 0.4rem 1.5rem rgba(0, 0, 0, 0.1);
}

.tab-btn {
  flex: 1;
  padding: 1.4rem 2.4rem;
  border: none;
  border-radius: 1.2rem;
  background: transparent;
  color: #64748b;
  font-size: 1.5rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn i {
  margin-right: 0.8rem;
}

.tab-btn:hover {
  color: #475569;
  transform: translateY(-0.2rem);
}

.tab-btn.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 0.8rem 2.5rem rgba(102, 126, 234, 0.4);
}

.random-challenge-view {
  animation: fadeIn 0.6s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(2rem); }
  to { opacity: 1; transform: translateY(0); }
}

.challenge-header {
  text-align: center;
  margin-bottom: 4rem;
}

.challenge-header h3 {
  font-size: 3rem;
  color: #1e293b;
  margin-bottom: 1.5rem;
  font-weight: 700;
}

.challenge-header i {
  color: #f59e0b;
  margin-right: 1rem;
}

.challenge-desc {
  font-size: 1.6rem;
  color: #64748b;
}

.subject-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(26rem, 1fr));
  gap: 3rem;
}

.subject-card {
  background: white;
  border-radius: 2rem;
  padding: 3rem 2rem;
  box-shadow: 0 1rem 3rem rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.subject-card:hover {
  transform: translateY(-1rem);
  box-shadow: 0 2rem 5rem rgba(0, 0, 0, 0.15);
}

.subject-icon {
  width: 7rem;
  height: 7rem;
  border-radius: 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 2rem;
  box-shadow: 0 0.5rem 2rem rgba(0, 0, 0, 0.1);
}

.subject-icon i {
  font-size: 3.2rem;
  color: white;
}

.subject-name {
  font-size: 2rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 1rem;
  text-align: center;
}

.subject-desc {
  font-size: 1.3rem;
  color: #64748b;
  text-align: center;
  margin-bottom: 1.5rem;
  min-height: 3.5rem;
}

.subject-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 2rem;
  padding: 1.5rem 0;
  border-top: 1px solid #e2e8f0;
  border-bottom: 1px solid #e2e8f0;
}

.subject-stats span {
  font-size: 1.2rem;
  color: #475569;
  font-weight: 600;
}

.subject-stats i {
  color: #667eea;
  margin-right: 0.5rem;
}

.start-btn {
  width: 100%;
  padding: 1.2rem;
  border: none;
  border-radius: 1rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 1.4rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 0.3rem 1rem rgba(102, 126, 234, 0.3);
}

.start-btn:hover {
  transform: translateY(-0.2rem);
  box-shadow: 0 0.5rem 1.5rem rgba(102, 126, 234, 0.5);
}

.start-btn i {
  margin-right: 0.8rem;
}

/* 考试须知对话框 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.instructions-dialog {
  background: white;
  border-radius: 1.6rem;
  padding: 3rem;
  max-width: 50rem;
  width: 90%;
  box-shadow: 0 1rem 4rem rgba(0, 0, 0, 0.2);
}

.instructions-dialog h3 {
  font-size: 2.4rem;
  color: #1e293b;
  margin-bottom: 2rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.instructions-dialog h3 i {
  color: #0a84ff;
}

.instructions-content {
  margin-bottom: 2.5rem;
}

.instruction-item {
  display: flex;
  align-items: center;
  gap: 1.2rem;
  padding: 1.2rem;
  margin-bottom: 1rem;
  background: #f7f9fa;
  border-radius: 0.8rem;
  font-size: 1.5rem;
}

.instruction-item i {
  color: #0a84ff;
  font-size: 1.8rem;
  min-width: 2rem;
}

.dialog-actions {
  display: flex;
  gap: 1.2rem;
  justify-content: flex-end;
}

.dialog-actions .btn {
  padding: 1rem 2.4rem;
  border-radius: 0.8rem;
  font-size: 1.5rem;
  cursor: pointer;
  border: none;
  transition: all 0.3s ease;
}

.dialog-actions .btn-outline {
  background: white;
  border: 1px solid #d1d5db;
  color: #4b5563;
}

.dialog-actions .btn-outline:hover {
  background: #f3f4f6;
}

.dialog-actions .btn-primary {
  background: linear-gradient(135deg, #0a84ff 0%, #0b61a4 100%);
  color: white;
}

.dialog-actions .btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 0.4rem 1.2rem rgba(10, 132, 255, 0.3);
}
</style>