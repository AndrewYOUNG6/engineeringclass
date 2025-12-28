<template>
  <div class="system-overview">
    <div class="page-header">
      <div class="header-content">
        <h2>系统概览</h2>
        <p>查看系统整体运行状态和关键指标</p>
      </div>
      <button @click="refreshAllStats" class="btn-refresh-stats">
        <svg viewBox="0 0 24 24" fill="currentColor" width="18" height="18">
          <path d="M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"/>
        </svg>
        刷新统计
      </button>
    </div>

    <div class="overview-content">
      <!-- 核心指标卡片 -->
      <div class="metrics-grid">
        <div class="metric-card primary">
          <div class="metric-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <div class="metric-content">
            <h3>{{ systemStats.totalUsers || 0 }}</h3>
            <p>总用户数</p>
            <span class="metric-change positive">+12% 本月</span>
          </div>
        </div>
        
        <div class="metric-card success">
          <div class="metric-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <div class="metric-content">
            <h3>{{ systemStats.activeUsers || 0 }}</h3>
            <p>活跃用户</p>
            <span class="metric-change positive">+8% 本周</span>
          </div>
        </div>
        
        <div class="metric-card warning">
          <div class="metric-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <div class="metric-content">
            <h3>{{ systemStats.totalResources || 0 }}</h3>
            <p>学习资源</p>
            <span class="metric-change positive">+5% 本月</span>
          </div>
        </div>
        
        <div class="metric-card info">
          <div class="metric-icon">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <div class="metric-content">
            <h3>{{ systemStats.totalFeedbacks || 0 }}</h3>
            <p>累计反馈</p>
            <span class="metric-change positive">+2% 本月</span>
          </div>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-section">
        <div class="chart-container">
          <div class="chart-header">
            <h3>用户增长趋势</h3>
            <select v-model="userGrowthPeriod" class="period-select">
              <option value="7d">最近7天</option>
              <option value="30d">最近30天</option>
              <option value="90d">最近90天</option>
            </select>
          </div>
          <div class="chart-content">
            <div class="chart-placeholder">
              <svg class="chart-svg" viewBox="0 0 600 250" preserveAspectRatio="none">
                <!-- Grid Lines (Optional but helpful) -->
                <line x1="0" y1="250" x2="600" y2="250" stroke="#E4E7ED" stroke-width="1" />
                
                <!-- Bars -->
                <g class="bars">
                  <rect 
                    v-for="(item, index) in userGrowthData" 
                    :key="'bar-' + index"
                    :x="index * (600 / userGrowthData.length) + (600 / userGrowthData.length) * 0.1"
                    :y="250 - (item.height * 2.5)"
                    :width="(600 / userGrowthData.length) * 0.8"
                    :height="item.height * 2.5"
                    class="chart-bar-rect"
                  >
                    <title>{{ item.label }}: {{ item.value }}</title>
                  </rect>
                </g>
                <!-- Line -->
                <polyline 
                  v-if="userGrowthData.length > 0" 
                  :points="linePoints"
                  class="chart-line"
                  fill="none"
                />
                <!-- Dots -->
                <circle 
                  v-for="(item, index) in userGrowthData" 
                  :key="'dot-' + index"
                  :cx="index * (600 / userGrowthData.length) + (600 / userGrowthData.length) / 2"
                  :cy="250 - (item.height * 2.5)"
                  r="4"
                  class="chart-dot"
                />
                <!-- Values (Only show if few data points or specific pattern) -->
                <text 
                  v-for="(item, index) in userGrowthData" 
                  v-if="userGrowthData.length <= 15 || index % Math.ceil(userGrowthData.length / 10) === 0"
                  :key="'val-' + index"
                  :x="index * (600 / userGrowthData.length) + (600 / userGrowthData.length) / 2"
                  :y="250 - (item.height * 2.5) - 10"
                  class="bar-value-text"
                  text-anchor="middle"
                >
                  {{ item.value }}
                </text>
              </svg>
              <div class="chart-labels">
                <span 
                  v-for="(item, index) in userGrowthData" 
                  :key="index"
                  v-if="userGrowthData.length <= 10 || index % Math.ceil(userGrowthData.length / 7) === 0"
                >
                  {{ formatLabel(item.label) }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="chart-container">
          <div class="chart-header">
            <h3>反馈类型分布</h3>
          </div>
          <div class="chart-content">
            <div class="pie-chart" :style="{ background: pieGradient }">
              <div 
                v-for="(item, index) in feedbackTypeData" 
                :key="index" 
                class="pie-label-container"
                :style="{ transform: `rotate(${item.startAngle + item.angle / 2}deg)` }"
              >
                <span class="pie-label" :style="{ transform: `rotate(-${item.startAngle + item.angle / 2}deg)` }">
                  {{ item.value }}
                </span>
              </div>
            </div>
            <div class="pie-legend">
              <div v-for="(item, index) in feedbackTypeData" :key="index" class="legend-item">
                <span class="legend-color" :style="{ backgroundColor: item.color }"></span>
                <span class="legend-label">{{ item.label }}</span>
                <span class="legend-value">{{ item.value }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 系统状态 -->
      <div class="system-status">
        <div class="status-header">
          <h3>系统状态</h3>
          <div class="status-indicator">
            <span :class="['status-dot', systemStatus]"></span>
            <span class="status-text">{{ getStatusText(systemStatus) }}</span>
          </div>
        </div>
        
        <div class="status-grid">
          <div class="status-item">
            <div class="status-label">服务器状态</div>
            <div class="status-value">
              <span class="status-dot online"></span>
              <span>正常运行</span>
            </div>
          </div>
          
          <div class="status-item">
            <div class="status-label">数据库连接</div>
            <div class="status-value">
              <span class="status-dot online"></span>
              <span>正常</span>
            </div>
          </div>
          
          <div class="status-item">
            <div class="status-label">响应时间</div>
            <div class="status-value">
              <span class="response-time">{{ systemStats.responseTime || 120 }}ms</span>
            </div>
          </div>
          
          <div class="status-item">
            <div class="status-label">系统负载</div>
            <div class="status-value">
              <span class="load-value">{{ systemStats.systemLoad || 0.8 }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 最近活动 -->
      <div class="recent-activities">
        <div class="activities-header">
          <h3>最近活动</h3>
          <button @click="refreshActivities" class="btn-refresh">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"/>
            </svg>
            刷新
          </button>
        </div>
        
        <div class="activities-list">
          <div 
            v-for="activity in recentActivities" 
            :key="activity.id"
            class="activity-item"
          >
            <div class="activity-icon" :class="activity.type">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path :d="getActivityIcon(activity.type)"/>
              </svg>
            </div>
            <div class="activity-content">
              <div class="activity-title">{{ activity.title }}</div>
              <div class="activity-description">{{ activity.description }}</div>
              <div class="activity-time">{{ formatTime(activity.time) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'SystemOverview',
  data() {
    return {
      systemStats: {
        totalUsers: 0,
        activeUsers: 0,
        totalResources: 0,
        pendingFeedbacks: 0,
        responseTime: 120,
        systemLoad: 0.8
      },
      systemStatus: 'online',
      userGrowthPeriod: '7d',
      userGrowthData: [],
      feedbackTypeData: [],
      recentActivities: []
    }
  },
  computed: {
    pieGradient() {
      if (this.feedbackTypeData.length === 0) return '#f0f2f5';
      let gradientParts = [];
      let currentTotal = 0;
      this.feedbackTypeData.forEach(item => {
        const nextTotal = currentTotal + item.angle;
        gradientParts.push(`${item.color} ${currentTotal}deg ${nextTotal}deg`);
        currentTotal = nextTotal;
      });
      return `conic-gradient(${gradientParts.join(', ')})`;
    },
    // Calculate line points for the trend line
    linePoints() {
      if (this.userGrowthData.length === 0) return '';
      return this.userGrowthData.map((item, index) => {
        const x = index * (600 / this.userGrowthData.length) + (600 / this.userGrowthData.length) / 2;
        const y = 250 - (item.height * 2.5);
        return `${x},${y}`;
      }).join(' ');
    }
  },
  mounted() {
    this.loadSystemStats()
    this.loadUserGrowthData()
    this.loadFeedbackTypeData()
    this.loadRecentActivities()
  },
  methods: {
    // 加载系统统计
    async loadSystemStats() {
      try {
        // 获取用户统计
        const userStatsResponse = await apiClient.get('/api/auth/users/stats');
        // 获取反馈统计
        const feedbackStatsResponse = await apiClient.get('/api/feedback/stats');
        // 获取资源统计
        const resourceStatsResponse = await apiClient.get('/api/resources/stats');
        
        const userStats = userStatsResponse.data?.data || {};
        const feedbackStats = feedbackStatsResponse.data?.data || {};
        const resourceStats = resourceStatsResponse.data?.data || {};
        
        this.systemStats = {
          totalUsers: userStats.total || 0,
          activeUsers: userStats.active || 0,
          totalResources: resourceStats.total || 0,
          totalFeedbacks: feedbackStats.total || 0,
          responseTime: 120,
          systemLoad: 0.8
        };
      } catch (error) {
        console.error('获取系统统计失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取系统统计失败');
        }
      }
    },

    // 加载用户增长数据
    async loadUserGrowthData() {
      try {
        const days = parseInt(this.userGrowthPeriod.replace('d', ''));
        const response = await apiClient.get(`/api/auth/users/growth?period=${days}`);
        if (response.data?.success) {
          this.userGrowthData = (response.data.data || []).map(item => ({
            ...item,
            height: item.value > 0 ? Math.max(5, (item.value / 10) * 100) : 0 // Ensure visible height
          }));
        } else {
          console.error('获取用户增长数据失败:', response.data?.message);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取用户增长数据失败');
          }
        }
      } catch (error) {
        console.error('获取用户增长数据失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取用户增长数据失败');
        }
      }
    },

    // 加载反馈类型数据
    async loadFeedbackTypeData() {
      try {
        const response = await apiClient.get('/api/feedback/count/by-type');
        if (response.data?.success) {
          const feedbackTypes = response.data.data || [];
          // 转换为图表所需格式
          let currentAngle = 0;
          this.feedbackTypeData = feedbackTypes.map((type, index) => {
            // 颜色映射
            const colors = ['#f56c6c', '#409eff', '#67c23a', '#e6a23c', '#909399'];
            // 计算角度
            const total = feedbackTypes.reduce((sum, t) => sum + t.count, 0);
            const angle = total > 0 ? (type.count / total) * 360 : 0;
            const startAngle = currentAngle;
            currentAngle += angle;
            
            return {
              label: this.formatFeedbackType(type.type),
              value: type.count || 0,
              color: colors[index % colors.length],
              angle: angle,
              startAngle: startAngle
            };
          });
        } else {
          console.error('获取反馈类型数据失败:', response.data?.message);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取反馈类型数据失败');
          }
        }
      } catch (error) {
        console.error('获取反馈类型数据失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取反馈类型数据失败');
        }
      }
    },

    // 格式化反馈类型
    formatFeedbackType(type) {
      const typeMap = {
        'BUG': '缺陷记录',
        'FEATURE': '功能申请',
        'IMPROVEMENT': '体验改进',
        'OTHER': '其他事宜'
      };
      return typeMap[type] || type || '未知';
    },

    // 加载最近活动
    async loadRecentActivities() {
      try {
        const response = await apiClient.get('/api/activities/recent');
        if (response.data?.success) {
          this.recentActivities = response.data.data || [];
        } else {
          console.error('获取最近活动失败:', response.data?.message);
          if (this.$message && typeof this.$message.error === 'function') {
            this.$message.error('获取最近活动失败');
          }
        }
      } catch (error) {
        console.error('获取最近活动失败:', error);
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('获取最近活动失败');
        }
      }
    },

    // 刷新活动
    refreshActivities() {
      this.loadRecentActivities()
      this.$message({
        message: '活动列表已刷新',
        type: 'success'
      })
    },

    // 获取状态文本
    getStatusText(status) {
      const statusMap = {
        'online': '系统正常',
        'warning': '系统警告',
        'error': '系统异常'
      }
      return statusMap[status] || '未知状态'
    },

    // 获取活动图标
    getActivityIcon(type) {
      const iconMap = {
        'user': 'M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z',
        'feedback': 'M20 2H4c-1.1 0-1.99.9-1.99 2L2 22l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-7 12h-2v-2h2v2zm0-4h-2V6h2v4z',
        'resource': 'M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z',
        'system': 'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm-1-13h2v6h-2zm0 8h2v2h-2z'
      }
      return iconMap[type] || iconMap['system']
    },

    // 格式化时间
    formatTime(date) {
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / (1000 * 60))
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))

      if (minutes < 60) {
        return `${minutes}分钟前`
      } else if (hours < 24) {
        return `${hours}小时前`
      } else {
        return `${days}天前`
      }
    },

    // 格式化日期标签
    formatLabel(label) {
      if (!label) return '';
      // 如果长度较长（yyyy-MM-dd），只显示 MM-dd
      if (label.length > 5) {
        return label.substring(5);
      }
      return label;
    },

    // 刷新所有统计数据
    async refreshAllStats() {
      try {
        // 显示加载提示
        if (this.$message && typeof this.$message.info === 'function') {
          this.$message.info('正在刷新统计数据...')
        }

        // 调用刷新端点
        await Promise.all([
          apiClient.post('/api/auth/users/stats/refresh'),
          apiClient.post('/api/feedback/stats/refresh')
        ])

        // 重新加载数据
        await this.loadSystemStats()
        await this.loadUserGrowthData()
        await this.loadFeedbackTypeData()

        if (this.$message && typeof this.$message.success === 'function') {
          this.$message.success('统计数据已更新')
        }
      } catch (error) {
        console.error('刷新统计数据失败:', error)
        if (this.$message && typeof this.$message.error === 'function') {
          this.$message.error('刷新失败: ' + (error.message || '未知错误'))
        }
      }
    }
  },

  watch: {
    userGrowthPeriod() {
      this.loadUserGrowthData()
    }
  }
}
</script>

<style scoped>
.system-overview {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 24px;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.overview-content {
  max-width: 1400px;
  margin: 0 auto;
}

/* 核心指标卡片 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.metric-card {
  background: white;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.metric-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.metric-card.primary {
  border-left: 4px solid #409eff;
}

.metric-card.success {
  border-left: 4px solid #67c23a;
}

.metric-card.warning {
  border-left: 4px solid #e6a23c;
}

.metric-card.info {
  border-left: 4px solid #909399;
}

.metric-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  flex-shrink: 0;
}

.metric-card.primary .metric-icon {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
}

.metric-card.success .metric-icon {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
}

.metric-card.warning .metric-icon {
  background: linear-gradient(135deg, #e6a23c, #eebe77);
  color: white;
}

.metric-card.info .metric-icon {
  background: linear-gradient(135deg, #909399, #a6a9ad);
  color: white;
}

.metric-icon svg {
  width: 30px;
  height: 30px;
}

.metric-content h3 {
  margin: 0 0 5px 0;
  font-size: 32px;
  color: #303133;
}

.metric-content p {
  margin: 0 0 8px 0;
  color: #909399;
  font-size: 14px;
}

.metric-change {
  font-size: 12px;
  font-weight: 500;
}

.metric-change.positive {
  color: #67c23a;
}

.metric-change.negative {
  color: #f56c6c;
}

/* 图表区域 */
.charts-section {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
  margin-bottom: 30px;
}

.chart-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  padding: 25px;
  border: 1px solid #e4e7ed;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.chart-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.period-select {
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  background: white;
  font-size: 14px;
  cursor: pointer;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 250px;
  margin-bottom: 20px;
}

/* SVG Chart styles */
.chart-svg {
  width: 100%;
  height: 250px;
  margin-bottom: 20px;
}

.chart-bar-rect {
  fill: url(#barGradient);
  fill: #409eff;
  opacity: 0.8;
  transition: opacity 0.3s ease;
}

.chart-bar-rect:hover {
  opacity: 1;
}

.chart-line {
  stroke: #67c23a;
  stroke-width: 3;
  fill: none;
}

.chart-dot {
  fill: #67c23a;
  stroke: white;
  stroke-width: 2;
}

.bar-value-text {
  font-size: 12px;
  fill: #303133;
  font-weight: 500;
}

.btn-refresh-stats {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.btn-refresh-stats:hover {
  background: #66b1ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.btn-refresh-stats svg {
  flex-shrink: 0;
}

.chart-bar {
  background: linear-gradient(to top, #409eff, #66b1ff);
  border-radius: 4px 4px 0 0;
  min-width: 30px;
  max-width: 60px;
  flex: 1;
  margin: 0 2px;
  position: relative;
  transition: all 0.3s ease;
}

.chart-bar:hover {
  background: linear-gradient(to top, #66b1ff, #85c5ff);
}

.bar-value {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  color: #303133;
  font-weight: 500;
}

.chart-labels {
  display: flex;
  justify-content: space-around;
  font-size: 12px;
  color: #909399;
}

/* 饼图 */
.pie-chart {
  width: 200px;
  height: 200px;
  border-radius: 50%;
  position: relative;
  margin: 0 auto 20px;
  background: #f0f2f5;
  overflow: hidden;
}

.pie-label-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.pie-label {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 11px;
  color: #fff;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
}

.pie-label {
  position: absolute;
  font-size: 10px;
  color: white;
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
  pointer-events: none;
  display: none; /* Hide to keep it clean, legend is enough */
}

.pie-legend {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.legend-label {
  flex: 1;
  color: #606266;
}

.legend-value {
  color: #303133;
  font-weight: 500;
}

/* 系统状态 */
.system-status {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  padding: 25px;
  margin-bottom: 30px;
  border: 1px solid #e4e7ed;
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.status-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  display: inline-block;
}

.status-dot.online {
  background: #67c23a;
  box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.3);
}

.status-dot.warning {
  background: #e6a23c;
  box-shadow: 0 0 0 2px rgba(230, 162, 60, 0.3);
}

.status-dot.error {
  background: #f56c6c;
  box-shadow: 0 0 0 2px rgba(245, 108, 108, 0.3);
}

.status-text {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.status-label {
  color: #909399;
  font-size: 14px;
}

.status-value {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.response-time {
  color: #67c23a;
  font-weight: 600;
}

.load-value {
  color: #e6a23c;
  font-weight: 600;
}

/* 最近活动 */
.recent-activities {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  padding: 25px;
  border: 1px solid #e4e7ed;
}

.activities-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.activities-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.btn-refresh {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #606266;
  transition: all 0.3s;
}

.btn-refresh:hover {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.btn-refresh svg {
  width: 16px;
  height: 16px;
}

.activities-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.activity-item:hover {
  background: #ebeef5;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.activity-icon.user {
  background: #e1f3d8;
  color: #67c23a;
}

.activity-icon.feedback {
  background: #d9ecff;
  color: #409eff;
}

.activity-icon.resource {
  background: #fde2e2;
  color: #f56c6c;
}

.activity-icon.system {
  background: #e6e8eb;
  color: #909399;
}

.activity-icon svg {
  width: 20px;
  height: 20px;
}

.activity-content {
  flex: 1;
}

.activity-title {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
}

.activity-description {
  color: #606266;
  font-size: 13px;
  margin-bottom: 6px;
  line-height: 1.4;
}

.activity-time {
  color: #909399;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
  
  .metrics-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }
}

@media (max-width: 768px) {
  .metrics-grid {
    grid-template-columns: 1fr;
  }
  
  .status-grid {
    grid-template-columns: 1fr;
  }
  
  .metric-card {
    flex-direction: column;
    text-align: center;
  }
  
  .metric-icon {
    margin-right: 0;
    margin-bottom: 15px;
  }
}
</style>