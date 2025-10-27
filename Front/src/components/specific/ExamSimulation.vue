<template>
  <div class="exam-simulation-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-vial"></i> 模拟考试
      </h2>
      <p class="page-description">通过模拟考试检验学习成果，查漏补缺</p>
    </div>

    <div class="exam-tabs">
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

    <!-- 考试列表视图 -->
    <div v-if="activeTab === 'list'" class="exam-list-view">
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
              @click="startExam(exam.id)"
            >
              开始考试
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 考试统计视图 -->
    <div v-if="activeTab === 'stats'" class="exam-stats-view">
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
    <div v-if="activeTab === 'analysis'" class="exam-analysis-view">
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
import { ref, computed, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'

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

    const examTabs = ref([
      { id: 'list', name: '试卷列表' },
      { id: 'stats', name: '考试统计' },
      { id: 'analysis', name: '错题分析' }
    ])

    const switchTab = (tabId) => {
      activeTab.value = tabId
      // 在切换到统计或分析标签时重新渲染图表
      if (tabId === 'stats' || tabId === 'analysis') {
        nextTick(() => {
          initCharts()
        })
      }
    }

    const mockExams = ref([
      {
        id: 1,
        title: '数据结构基础测试卷',
        subject: '数据结构',
        difficulty: 'easy',
        questionCount: 50,
        duration: '90分钟',
        totalScore: 100,
        participants: 1240,
        averageScore: 78,
        lastTaken: '2023-05-15'
      },
      {
        id: 2,
        title: '操作系统核心概念测试',
        subject: '操作系统',
        difficulty: 'medium',
        questionCount: 40,
        duration: '75分钟',
        totalScore: 100,
        participants: 980,
        averageScore: 65,
        lastTaken: '2023-05-14'
      },
      {
        id: 3,
        title: '计算机网络协议专项测试',
        subject: '计算机网络',
        difficulty: 'hard',
        questionCount: 35,
        duration: '60分钟',
        totalScore: 100,
        participants: 720,
        averageScore: 58,
        lastTaken: '2023-05-12'
      },
      {
        id: 4,
        title: '算法设计与分析期末模拟',
        subject: '算法',
        difficulty: 'hard',
        questionCount: 30,
        duration: '120分钟',
        totalScore: 120,
        participants: 560,
        averageScore: 72,
        lastTaken: '2023-05-10'
      },
      {
        id: 5,
        title: '数据库系统原理测试卷',
        subject: '数据库',
        difficulty: 'medium',
        questionCount: 45,
        duration: '90分钟',
        totalScore: 100,
        participants: 890,
        averageScore: 70,
        lastTaken: '2023-05-08'
      }
    ])

    const filteredExams = computed(() => {
      return mockExams.value.filter(exam => {
        const matchesSubject = selectedSubject.value ? exam.subject === selectedSubject.value : true
        const matchesDifficulty = difficultyFilter.value ? exam.difficulty === difficultyFilter.value : true
        const matchesSearch = searchQuery.value ? exam.title.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesDifficulty && matchesSearch
      })
    })

    const examStats = ref({
      totalExams: 24,
      completedExams: 18,
      averageScore: 72.5,
      highestScore: 96
    })

    const wrongQuestionsStats = ref({
      total: 42,
      correctRate: 78,
      recent: 8
    })

    const wrongQuestions = ref([
      {
        id: 1,
        subject: '数据结构',
        type: 'single',
        content: '在二叉搜索树中，中序遍历的结果是什么顺序？',
        options: [
          '随机顺序',
          '降序',
          '升序',
          '层次顺序'
        ],
        correctAnswer: 'C',
        errorRate: 65
      },
      {
        id: 2,
        subject: '操作系统',
        type: 'multiple',
        content: '以下哪些是进程调度算法？',
        options: [
          '先来先服务(FCFS)',
          '最短作业优先(SJF)',
          '时间片轮转(RR)',
          '最短剩余时间优先(SRTF)'
        ],
        correctAnswer: 'A,B,C,D',
        errorRate: 58
      },
      {
        id: 3,
        subject: '计算机网络',
        type: 'judge',
        content: 'TCP协议提供的是无连接的数据传输服务。',
        options: null,
        correctAnswer: '错误',
        errorRate: 72
      }
    ])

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

    const startExam = (examId) => {
      console.log('开始考试:', examId)
      // 这里可以添加实际的业务逻辑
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
      // 初始化图表
      nextTick(() => {
        initCharts()
      })
    })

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
      startExam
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
</style>