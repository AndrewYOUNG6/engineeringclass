<template>
  <div class="learning-path-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-route"></i> 学习路径
      </h2>
      <p class="page-description">规划你的学习路线，系统化掌握计算机科学核心知识</p>
    </div>

    <div class="path-selector">
      <div class="selector-tabs">
        <button 
          v-for="major in majors" 
          :key="major.id"
          :class="['tab-btn', { active: selectedMajor === major.id }]"
          @click="selectMajor(major.id)"
        >
          {{ major.name }}
        </button>
      </div>
    </div>

    <div class="path-content">
      <div class="timeline-container">
        <div class="timeline">
          <div 
            v-for="(stage, index) in learningStages" 
            :key="stage.id"
            class="timeline-item"
            :class="{ completed: stage.completed, current: stage.current }"
          >
            <div class="timeline-marker">
              <div class="marker-inner">
                <i :class="stage.icon"></i>
              </div>
              <div v-if="index !== learningStages.length - 1" class="connector"></div>
            </div>
            <div class="timeline-content">
              <h3 class="stage-title">{{ stage.title }}</h3>
              <p class="stage-description">{{ stage.description }}</p>
              <div class="stage-details">
                <div class="detail-item">
                  <i class="fas fa-clock"></i>
                  <span>{{ stage.duration }}</span>
                </div>
                <div class="detail-item">
                  <i class="fas fa-tasks"></i>
                  <span>{{ stage.topics }}个主题</span>
                </div>
                <div class="detail-item">
                  <i class="fas fa-file-alt"></i>
                  <span>{{ stage.resources }}个资源</span>
                </div>
              </div>
              <div class="stage-action">
                <button 
                  class="btn btn-primary"
                  @click="startStage(stage.id)"
                  :disabled="!canStartStage(stage)"
                >
                  {{ getStageActionText(stage) }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="path-sidebar">
        <div class="progress-card">
          <h3 class="card-title">学习进度</h3>
          <div class="progress-stats">
            <div class="stat-item">
              <div class="stat-value">{{ completedStages }}/{{ totalStages }}</div>
              <div class="stat-label">已完成阶段</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ progressPercentage }}%</div>
              <div class="stat-label">总体进度</div>
            </div>
          </div>
          <div class="progress-bar">
            <div 
              class="progress-fill" 
              :style="{ width: progressPercentage + '%' }"
            ></div>
          </div>
        </div>

        <div class="recommendations-card">
          <h3 class="card-title">推荐资源</h3>
          <div class="resource-list">
            <div 
              v-for="resource in recommendedResources" 
              :key="resource.id"
              class="resource-item"
            >
              <div class="resource-icon">
                <i :class="getResourceIcon(resource.type)"></i>
              </div>
              <div class="resource-info">
                <h4 class="resource-title">{{ resource.title }}</h4>
                <p class="resource-desc">{{ resource.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  name: 'LearningPath',
  setup() {
    const selectedMajor = ref('cs')

    const majors = ref([
      { id: 'cs', name: '计算机科学' },
      { id: 'se', name: '软件工程' },
      { id: 'ai', name: '人工智能' },
      { id: 'ds', name: '数据科学' }
    ])

    const learningStages = ref([
      {
        id: 1,
        title: '基础入门',
        description: '掌握计算机科学基础知识，为后续学习打下坚实基础',
        icon: 'fas fa-seedling',
        duration: '2周',
        topics: 12,
        resources: 24,
        completed: true,
        current: false
      },
      {
        id: 2,
        title: '数据结构与算法',
        description: '深入学习各种数据结构和算法，提升编程能力',
        icon: 'fas fa-project-diagram',
        duration: '4周',
        topics: 20,
        resources: 45,
        completed: true,
        current: false
      },
      {
        id: 3,
        title: '操作系统',
        description: '理解操作系统原理，掌握进程、内存管理等核心概念',
        icon: 'fas fa-desktop',
        duration: '3周',
        topics: 15,
        resources: 32,
        completed: false,
        current: true
      },
      {
        id: 4,
        title: '计算机网络',
        description: '学习网络协议、网络安全等知识，理解互联网工作原理',
        icon: 'fas fa-network-wired',
        duration: '3周',
        topics: 18,
        resources: 28,
        completed: false,
        current: false
      },
      {
        id: 5,
        title: '数据库系统',
        description: '掌握数据库设计与优化，学习SQL和NoSQL技术',
        icon: 'fas fa-database',
        duration: '2周',
        topics: 14,
        resources: 22,
        completed: false,
        current: false
      }
    ])

    const recommendedResources = ref([
      {
        id: 1,
        title: '算法导论精讲',
        description: 'MIT经典算法课程，深入浅出讲解核心算法',
        type: 'video'
      },
      {
        id: 2,
        title: '操作系统概念笔记',
        description: '涵盖进程管理、内存管理等核心知识点',
        type: 'document'
      },
      {
        id: 3,
        title: 'LeetCode刷题指南',
        description: '精选100道算法题，附详细解析',
        type: 'exercise'
      }
    ])

    const selectMajor = (majorId) => {
      selectedMajor.value = majorId
    }

    const startStage = (stageId) => {
      console.log('开始学习阶段:', stageId)
      // 这里可以添加实际的业务逻辑
    }

    const canStartStage = (stage) => {
      // 如果是第一个阶段或者前一个阶段已完成，则可以开始
      if (stage.id === 1) return true
      const prevStage = learningStages.value.find(s => s.id === stage.id - 1)
      return prevStage ? prevStage.completed : false
    }

    const getStageActionText = (stage) => {
      if (stage.completed) return '重新学习'
      if (stage.current) return '继续学习'
      if (canStartStage(stage)) return '开始学习'
      return '暂不可学'
    }

    const getResourceIcon = (type) => {
      const icons = {
        video: 'fas fa-play-circle',
        document: 'fas fa-file-alt',
        exercise: 'fas fa-list-ul'
      }
      return icons[type] || 'fas fa-file'
    }

    const completedStages = computed(() => {
      return learningStages.value.filter(stage => stage.completed).length
    })

    const totalStages = computed(() => {
      return learningStages.value.length
    })

    const progressPercentage = computed(() => {
      return Math.round((completedStages.value / totalStages.value) * 100)
    })

    return {
      selectedMajor,
      majors,
      learningStages,
      recommendedResources,
      selectMajor,
      startStage,
      canStartStage,
      getStageActionText,
      getResourceIcon,
      completedStages,
      totalStages,
      progressPercentage
    }
  }
}
</script>

<style scoped>
.learning-path-container {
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

.path-selector {
  margin-bottom: 3rem;
}

.selector-tabs {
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

.path-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 3rem;
}

.timeline-container {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.timeline {
  position: relative;
}

.timeline-item {
  display: flex;
  margin-bottom: 3rem;
  opacity: 0.7;
}

.timeline-item.completed {
  opacity: 1;
}

.timeline-item.current {
  opacity: 1;
}

.timeline-marker {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 2rem;
}

.marker-inner {
  width: 5rem;
  height: 5rem;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
  color: #666;
  z-index: 2;
}

.timeline-item.completed .marker-inner {
  background: #0a84ff;
  color: white;
}

.timeline-item.current .marker-inner {
  background: #52c41a;
  color: white;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(82, 196, 26, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(82, 196, 26, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(82, 196, 26, 0);
  }
}

.connector {
  width: 2px;
  height: 100%;
  background: #eaecef;
  position: absolute;
  top: 5rem;
  left: 50%;
  transform: translateX(-50%);
}

.timeline-content {
  flex: 1;
}

.stage-title {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #1a1a1a;
}

.timeline-item.completed .stage-title {
  color: #0a84ff;
}

.timeline-item.current .stage-title {
  color: #52c41a;
}

.stage-description {
  font-size: 1.6rem;
  color: #666;
  margin-bottom: 2rem;
}

.stage-details {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.4rem;
  color: #4d4d4d;
}

.stage-action .btn {
  padding: 0.8rem 2rem;
  font-size: 1.6rem;
}

.path-sidebar {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.progress-card, .recommendations-card {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-title {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #1a1a1a;
  padding-bottom: 1rem;
  border-bottom: 1px solid #eaecef;
}

.progress-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 2rem;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 2.4rem;
  font-weight: bold;
  color: #0a84ff;
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 1.4rem;
  color: #666;
}

.progress-bar {
  height: 1rem;
  background: #f0f2f5;
  border-radius: 0.5rem;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #0a84ff, #0b61a4);
  border-radius: 0.5rem;
  transition: width 0.5s ease;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.resource-item {
  display: flex;
  gap: 1.5rem;
  padding: 1.5rem;
  border-radius: 0.8rem;
  background: #f7f9fa;
  transition: all 0.3s ease;
}

.resource-item:hover {
  background: #eef1f3;
  transform: translateY(-2px);
}

.resource-icon {
  font-size: 2rem;
  color: #0a84ff;
  min-width: 4rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.resource-info {
  flex: 1;
}

.resource-title {
  font-size: 1.6rem;
  margin-bottom: 0.5rem;
  color: #1a1a1a;
}

.resource-desc {
  font-size: 1.4rem;
  color: #666;
}

@media (max-width: 992px) {
  .path-content {
    grid-template-columns: 1fr;
  }
  
  .path-sidebar {
    order: -1;
  }
}
</style>