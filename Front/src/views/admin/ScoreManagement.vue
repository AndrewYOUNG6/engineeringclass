<template>
  <div class="score-management">
    <h1 class="page-title">成绩管理</h1>

    <div class="toolbar">
      <div class="search-group">
        <select v-model="selectedPaper" @change="loadScores">
          <option value="">全部试卷</option>
          <option v-for="paper in papers" :key="paper.id" :value="paper.id">
            {{ paper.title }} (ID: {{ paper.id }})
          </option>
        </select>
        <select v-model="selectedStudent" @change="loadScores">
          <option value="">全部学生</option>
          <option v-for="student in students" :key="student.id" :value="student.id">
            {{ student.name }} ({{ student.username }})
          </option>
        </select>
        <select v-model="scoreStatus" @change="loadScores">
          <option value="">全部状态</option>
          <option value="DOING">进行中</option>
          <option value="FINISHED">已完成</option>
        </select>
        <button @click="loadScores">搜索</button>
        <button v-if="selectedPaper || selectedStudent || scoreStatus" class="link-btn" @click="resetFilters">重置</button>
      </div>
      <div class="action-group">
        <button class="primary-btn" @click="loadScores">刷新</button>
      </div>
    </div>

    <!-- 成绩统计概览 -->
    <div class="stats-overview" v-if="scoreStats">
      <div class="stat-card">
        <div class="stat-title">平均分</div>
        <div class="stat-value">{{ scoreStats.averageScore.toFixed(1) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">最高分</div>
        <div class="stat-value">{{ scoreStats.highestScore }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">最低分</div>
        <div class="stat-value">{{ scoreStats.lowestScore }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">参考人数</div>
        <div class="stat-value">{{ scoreStats.totalExams }}</div>
      </div>
    </div>

    <!-- 成绩列表 -->
    <table class="score-table">
      <thead>
        <tr>
          <th style="width: 60px;">ID</th>
          <th>学生</th>
          <th>试卷</th>
          <th style="width: 80px;">总分</th>
          <th style="width: 100px;">考试状态</th>
          <th style="width: 160px;">开始时间</th>
          <th style="width: 160px;">结束时间</th>
          <th style="width: 80px;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="8" class="center">
            加载中...
          </td>
        </tr>
        <tr v-else-if="scores.length === 0">
          <td colspan="8" class="center">
            暂无成绩数据
          </td>
        </tr>
        <tr v-for="score in scores" :key="score.id">
          <td>{{ score.id }}</td>
          <td>{{ score.user?.name || score.user?.username || '未知' }}</td>
          <td>{{ score.paper?.title || '未知试卷' }}</td>
          <td>{{ score.totalScore || 0 }}</td>
          <td>
            <span :class="['status-badge', getStatusClass(score.status)]">
              {{ getStatusName(score.status) }}
            </span>
          </td>
          <td>{{ formatDateTime(score.startTime) }}</td>
          <td>{{ score.endTime ? formatDateTime(score.endTime) : '-' }}</td>
          <td>
            <div class="action-buttons">
              <button class="view-btn" @click="viewScoreDetails(score)">查看</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 分页 -->
    <div class="pagination" v-if="totalPages > 1">
      <button @click="currentPage = 1" :disabled="currentPage === 1">首页</button>
      <button @click="currentPage--" :disabled="currentPage === 1">上一页</button>
      <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页</span>
      <button @click="currentPage++" :disabled="currentPage === totalPages">下一页</button>
      <button @click="currentPage = totalPages" :disabled="currentPage === totalPages">末页</button>
    </div>

    <!-- 成绩详情对话框 -->
    <div v-if="showScoreDetailsDialog" class="dialog-overlay">
      <div class="dialog-content large">
        <div class="dialog-header">
          <h3>成绩详情</h3>
          <button class="close-btn" @click="closeScoreDetailsDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div v-if="selectedScore" class="score-details">
            <div class="detail-section">
              <h4>考试基本信息</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <span class="detail-label">学生姓名：</span>
                  <span class="detail-value">{{ selectedScore.user?.name || selectedScore.user?.username }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">试卷名称：</span>
                  <span class="detail-value">{{ selectedScore.paper?.title }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">考试状态：</span>
                  <span class="detail-value">{{ getStatusName(selectedScore.status) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">考试总分：</span>
                  <span class="detail-value">{{ selectedScore.totalScore || 0 }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">开始时间：</span>
                  <span class="detail-value">{{ formatDateTime(selectedScore.startTime) }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">结束时间：</span>
                  <span class="detail-value">{{ selectedScore.endTime ? formatDateTime(selectedScore.endTime) : '未结束' }}</span>
                </div>
              </div>
            </div>

            <!-- 这里可以扩展显示详细的答题情况，例如每道题的得分等 -->
            <div class="detail-section">
              <h4>答题详情</h4>
              <div class="no-details">目前不支持查看详细答题情况</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ScoreManagement',
  data() {
    return {
      loading: false,
      scores: [],
      papers: [],
      students: [],
      selectedPaper: '',
      selectedStudent: '',
      scoreStatus: '',
      currentPage: 1,
      pageSize: 20,
      totalPages: 1,
      showScoreDetailsDialog: false,
      selectedScore: null,
      scoreStats: {
        averageScore: 0,
        highestScore: 0,
        lowestScore: 0,
        totalExams: 0
      }
    }
  },
  created() {
    this.loadPapers()
    this.loadStudents()
    this.loadScores()
  },
  methods: {
    async loadPapers() {
      try {
        const res = await fetch(`/api/papers?page=0&size=100`)
        const data = await res.json()
        if (data.success) {
          this.papers = data.content || []
        }
      } catch (e) {
        console.error('加载试卷列表失败', e)
      }
    },
    async loadStudents() {
      try {
        const res = await fetch(`/api/users?role=STUDENT`)
        const data = await res.json()
        if (data.success) {
          this.students = data || []
        }
      } catch (e) {
        console.error('加载学生列表失败', e)
      }
    },
    async loadScores() {
      this.loading = true
      try {
        let url = `/api/scores?page=${this.currentPage - 1}&size=${this.pageSize}`
        
        // 添加筛选条件
        if (this.selectedPaper) {
          url += `&paperId=${this.selectedPaper}`
        }
        if (this.selectedStudent) {
          url += `&studentId=${this.selectedStudent}`
        }
        if (this.scoreStatus) {
          url += `&status=${this.scoreStatus}`
        }
        
        const res = await fetch(url)
        const data = await res.json()
        if (data.success) {
          this.scores = data.content || []
          this.totalPages = data.totalPages || 1
          this.calculateStats()
        } else {
          alert(data.message || '获取成绩失败')
        }
      } catch (e) {
        console.error('加载成绩列表失败', e)
        alert('加载成绩列表失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    resetFilters() {
      this.selectedPaper = ''
      this.selectedStudent = ''
      this.scoreStatus = ''
      this.loadScores()
    },
    getStatusName(status) {
      const statusMap = {
        'DOING': '进行中',
        'FINISHED': '已完成'
      }
      return statusMap[status] || status
    },
    getStatusClass(status) {
      const statusClassMap = {
        'DOING': 'doing',
        'FINISHED': 'finished'
      }
      return statusClassMap[status] || ''
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      try {
        const d = new Date(dateTime)
        return d.toLocaleString('zh-CN')
      } catch (e) {
        return dateTime
      }
    },
    viewScoreDetails(score) {
      this.selectedScore = score
      this.showScoreDetailsDialog = true
    },
    closeScoreDetailsDialog() {
      this.showScoreDetailsDialog = false
      this.selectedScore = null
    },
    calculateStats() {
      // 计算成绩统计信息
      const scoredScores = this.scores.filter(score => score.status === 'FINISHED' && score.totalScore !== null)
      
      if (scoredScores.length === 0) {
        this.scoreStats = {
          averageScore: 0,
          highestScore: 0,
          lowestScore: 0,
          totalExams: 0
        }
        return
      }
      
      const totalScore = scoredScores.reduce((sum, score) => sum + score.totalScore, 0)
      const averageScore = totalScore / scoredScores.length
      const highestScore = Math.max(...scoredScores.map(score => score.totalScore))
      const lowestScore = Math.min(...scoredScores.map(score => score.totalScore))
      
      this.scoreStats = {
        averageScore,
        highestScore,
        lowestScore,
        totalExams: scoredScores.length
      }
    }
  }
}
</script>

<style scoped>
.score-management {
  padding: 20px;
}

.page-title {
  margin: 0 0 16px 0;
  font-size: 22px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
  flex-wrap: wrap;
}

.search-group {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.search-group select,
.search-group input {
  padding: 6px 10px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  min-width: 180px;
}

.search-group button {
  padding: 6px 12px;
  border-radius: 4px;
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
  cursor: pointer;
}

.search-group .link-btn {
  border: none;
  background: transparent;
  color: #409eff;
}

.action-group {
  display: flex;
  gap: 8px;
}

.primary-btn {
  padding: 6px 12px;
  border-radius: 4px;
  border: 1px solid #409eff;
  background: #409eff;
  color: #fff;
  cursor: pointer;
}

/* 成绩统计概览 */
.stats-overview {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.stat-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  min-width: 120px;
  flex: 1;
  max-width: 200px;
  text-align: center;
}

.stat-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

/* 成绩表格 */
.score-table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.score-table th,
.score-table td {
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  vertical-align: top;
}

.score-table th {
  background: #f5f7fa;
  text-align: left;
  font-weight: 600;
}

.center {
  text-align: center;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.doing {
  background: #ecf5ff;
  color: #409eff;
}

.status-badge.finished {
  background: #e1f3d8;
  color: #67c23a;
}

.action-buttons {
  display: flex;
  gap: 4px;
  flex-direction: column;
}

.action-buttons button {
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid transparent;
  cursor: pointer;
  font-size: 12px;
}

.view-btn {
  background: #f0f9eb;
  color: #67c23a;
  border-color: #e1f3d8;
}

/* 分页 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 16px;
}

.pagination button {
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  background: #fff;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #606266;
}

/* 对话框样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-content {
  background: #fff;
  border-radius: 8px;
  width: 90%;
  max-width: 700px;
  max-height: 90vh;
  overflow-y: auto;
}

.dialog-content.large {
  max-width: 1000px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.dialog-header h3 {
  margin: 0;
  font-size: 18px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #909399;
}

.dialog-body {
  padding: 16px;
}

/* 成绩详情 */
.score-details {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-section {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}

.detail-section h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #303133;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 12px;
}

.detail-item {
  display: flex;
  gap: 8px;
  align-items: center;
}

.detail-label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.detail-value {
  color: #303133;
}

.no-details {
  text-align: center;
  color: #909399;
  padding: 20px;
}
</style>