<template>
  <div id="app">
    <!-- 整个应用容器 -->
    <div class="container">
      <!-- 固定顶部导航栏 -->
      <nav class="navbar">
        <!-- Logo区域 -->
        <router-link class="logo" to="/model">
          <div class="logo-icon">
            <svg width="48" height="48" viewBox="0 0 32 32">
              <path d="M16 2L2 10.6667L16 19.3333L30 10.6667L16 2Z" class="book"/>
              <path d="M2 10.6667V21.3333L16 30L30 21.3333V10.6667" stroke="#1a1a1a" stroke-width="2" fill="none"/>
              <path d="M16 19.3333V30" stroke="#1a1a1a" stroke-width="2" fill="none"/>
            </svg>
          </div>
          <span>研途</span>
        </router-link>
        
        <!-- 导航链接 -->
        <ul class="nav-links">
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'home' }" @click="switchPage('home')">首页</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'learning-resources' }" @click="switchPage('learning-resources')">学习资源</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'qa' }" @click="switchPage('qa')">疑点解答</a></li>
          <!-- <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'learning-path' }" @click="switchPage('learning-path')">学习路径</a></li> -->
          <!-- LearningPath组件文件不存在，已删除 -->
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'exam-simulation' }" @click="switchPage('exam-simulation')">模拟考试</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'wrong-questions' }" @click="switchPage('wrong-questions')">错题本</a></li>
          <li v-if="isInstructor"><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'exam-paper-management' }" @click="switchPage('exam-paper-management')">试卷管理</a></li>
          <!-- <li v-if="isInstructor"><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'student-management' }" @click="switchPage('student-management')">学生管理</a></li> -->
          <!-- StudentManagement组件文件不存在，暂时注释 -->
        </ul>
        
        <!-- 搜索和用户操作区 -->
        <div class="nav-actions">
          <div class="search-bar">
            <i class="fas fa-search search-icon" @click="performSearch" style="cursor: pointer;"></i>
            <input type="text" :placeholder="getSearchPlaceholder()" v-model="searchQuery" @keyup.enter="performSearch" @input="handleSearchInput">
          </div>
          
          <!-- 用户面板 - 登录后显示 -->
          <div class="user-panel" v-if="userInfo && userInfo.name">
            <!-- 通知铃铛图标 -->
            <div class="notification-bell" @click="goToNotifications" title="我的通知">
              <i class="fas fa-bell"></i>
              <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
            </div>
            <div class="user-info" @click="goToProfile" style="cursor: pointer;">
              <img :src="userInfo.avatar || '/default-avatar.svg'" :alt="userInfo.name" class="user-avatar">
              <span class="user-name">{{ userInfo.name }}</span>
              <button class="logout-btn" @click.stop="logout">
                <i class="fas fa-sign-out-alt"></i>
                退出
              </button>
            </div>
          </div>
          
          <!-- 登录/注册按钮 - 未登录时显示 -->
          <div class="auth-buttons" v-else>
            <button class="btn btn-outline" @click="$router.push('/login')">登录</button>
            <button class="btn btn-primary" @click="$router.push('/register')">注册</button>
          </div>
        </div>
      </nav>

      <!-- 主内容区域 - 使用互斥条件渲染 -->
      <main class="main-content">
        <!-- 首页 -->
        <!-- 首页 - Redesigned -->
        <div v-show="currentPage === 'home'" class="page-container home-v2">
          
          <!-- Hero Section V2 - Typography & Layout Updated -->
          <section class="hero-v2">
            <div class="hero-content">
              <div class="hero-text">
                <h1 class="hero-greeting">
                  <span v-if="userInfo && userInfo.name">早安，{{ userInfo.name }}! 🌞</span>
                  <span v-else>你好，考研人! 👋</span>
                </h1>
                <p class="hero-quote">"既然选择了远方，便只顾风雨兼程。"</p>
                <div class="hero-stats" v-if="userInfo">
                   <!-- Only show exam countdown here, move others to widgets -->
                  <div class="stat-pill">
                    <i class="fas fa-bullseye"></i> 距离考研仅剩 <span class="highlight">372</span> 天
                  </div>
                </div>
              </div>
              <div class="hero-search">
                  <!-- Larger search bar -->
                <div class="glass-search-bar huge">
                  <i class="fas fa-search"></i>
                  <input type="text" placeholder="搜索知识点、真题、或者是你的错题..." v-model="searchQuery" @keyup.enter="performSearch">
                  <button @click="performSearch">Go</button>
                </div>
              </div>
            </div>
            <!-- Decorative Background Elements -->
            <div class="hero-bg-circle c1"></div>
            <div class="hero-bg-circle c2"></div>
          </section>

          <!-- NEW: Featured Carousel -->
          <section class="featured-carousel-section">
             <div class="carousel-container">
                <div class="carousel-track" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
                   <!-- Slide 1: Welcome -->
                   <div class="carousel-slide slide-1">
                      <div class="slide-content">
                         <h2>研途漫漫，亦是灿灿</h2>
                         <p>新版首页上线，助你高效备考，一战成硕！</p>
                         <button class="slide-btn" @click="switchPage('exam-simulation')">立即刷题</button>
                      </div>
                   </div>
                   <!-- Slide 2: Review Mistake -->
                   <div class="carousel-slide slide-2">
                      <div class="slide-content">
                         <h2>温故而知新</h2>
                         <p>错题本功能升级，智能推荐复习计划。</p>
                         <button class="slide-btn" @click="switchPage('wrong-questions')">查看错题</button>
                      </div>
                   </div>
                   <!-- Slide 3: Resources -->
                   <div class="carousel-slide slide-3">
                      <div class="slide-content">
                         <h2>海量资料免费阅</h2>
                         <p>涵盖数据结构、操作系统等核心课程精华讲义。</p>
                         <button class="slide-btn" @click="switchPage('learning-resources')">浏览资料</button>
                      </div>
                   </div>
                </div>
                <div class="carousel-indicators">
                   <span v-for="(n, index) in 3" :key="index" :class="{ active: currentSlide === index }" @click="setSlide(index)"></span>
                </div>
             </div>
          </section>

          <!-- Main Dashboard Grid -->
          <div class="dashboard-grid">
            
            <!-- Left Column: Primary Actions & Content -->
            <div class="dashboard-left">
              
              <!-- Quick Actions - Clean Design -->
              <section class="dashboard-section">
                <div class="section-header">
                  <h3>🚀 快速开始</h3>
                </div>
                <div class="clean-actions-grid">
                  <div class="clean-card" @click="currentPage = 'exam-simulation'">
                    <div class="clean-icon purple-bg">
                      <i class="fas fa-pencil-alt"></i>
                    </div>
                    <h4>智能练习</h4>
                    <p>开始刷题</p>
                  </div>
                  <div class="clean-card" @click="currentPage = 'wrong-questions'">
                    <div class="clean-icon orange-bg">
                      <i class="fas fa-exclamation-circle"></i>
                    </div>
                    <h4>错题复习</h4>
                    <p>巩固薄弱点</p>
                  </div>
                  <div class="clean-card" @click="currentPage = 'learning-resources'">
                    <div class="clean-icon green-bg">
                      <i class="fas fa-book"></i>
                    </div>
                    <h4>知识库</h4>
                    <p>浏览资源</p>
                  </div>
                  <div class="clean-card" @click="currentPage = 'qa'">
                    <div class="clean-icon blue-bg">
                      <i class="fas fa-comments"></i>
                    </div>
                    <h4>问题讨论</h4>
                    <p>社区互助</p>
                  </div>
                </div>
              </section>

              <!-- Recommendation Cards Grid - 3 Independent Cards -->
              <section class="dashboard-section">
                <div class="section-header">
                  <h3>📌 个性化推荐</h3>
                </div>
                
                <div class="recommendation-cards-grid">
                  <!-- Card 1: Random Challenge -->
                  <div class="recommendation-card daily-question-card">
                    <div class="card-header">
                      <h4>🎲 随机挑战</h4>
                    </div>
                    <div class="card-body">
                      <div v-if="dailyQuestion" class="real-content-box">
                        <div class="q-tag">{{ dailyQuestion.knowledgePoint || '核心知识' }}</div>
                        <p class="q-text">{{ dailyQuestion.content }}</p>
                        <div class="q-meta">
                          <span>难度: {{ dailyQuestion.difficulty || '中等' }}</span>
                          <span>类型: {{ dailyQuestion.questionType || '单选题' }}</span>
                        </div>
                      </div>
                      <div v-else class="empty-placeholder">
                        <i class="fas fa-dice"></i>
                        <p>努力挑选题目中...</p>
                      </div>
                      <button class="card-action-btn" @click="switchPage('exam-simulation')">
                        <i class="fas fa-play-circle"></i> 开始挑战
                      </button>
                    </div>
                  </div>

                  <!-- Card 2: Featured Resources -->
                  <div class="recommendation-card featured-resources-card" @click="switchPage('learning-resources')" style="cursor: pointer;">
                    <div class="card-header">
                      <h4>⭐ 精选资源</h4>
                    </div>
                    <div class="card-body">
                      <ul v-if="recommendedResources.length > 0" class="resource-mini-list">
                        <li v-for="res in recommendedResources.slice(0, 3)" :key="res.id">
                          <i :class="getResourceTypeIcon(res)"></i>
                          <span class="res-title">{{ res.title }}</span>
                        </li>
                      </ul>
                      <div v-else class="empty-placeholder">
                        <i class="fas fa-book"></i>
                        <p>点击浏览学习资源</p>
                      </div>
                      <button class="card-action-btn" @click.stop="switchPage('learning-resources')">
                        <i class="fas fa-arrow-right"></i> 浏览更多
                      </button>
                    </div>
                  </div>

                  <!-- Card 3: Hot Discussions -->
                  <div class="recommendation-card hot-discussions-card" @click="switchPage('qa')" style="cursor: pointer;">
                    <div class="card-header">
                      <h4>🔥 热门讨论</h4>
                    </div>
                    <div class="card-body">
                      <ul v-if="hotDiscussions.length > 0" class="discussion-mini-list">
                        <li v-for="q in hotDiscussions.slice(0, 3)" :key="q.id">
                          <span class="disc-title-small">{{ q.title }}</span>
                          <span class="disc-count">{{ q.answerCount }} 回答</span>
                        </li>
                      </ul>
                      <div v-else class="empty-placeholder">
                        <i class="fas fa-comments"></i>
                        <p>点击查看学习讨论</p>
                      </div>
                      <button class="card-action-btn" @click.stop="switchPage('qa')">
                        <i class="fas fa-arrow-right"></i> 进入社区
                      </button>
                    </div>
                  </div>
                </div>
              </section>


            </div>

            <!-- Right Column: Stats & Calendar -->
            <div class="dashboard-right">
              
              <!-- User Stats Card - Redesigned with Visualization -->
              <div class="modern-stats-card">
                <div class="stats-header">
                  <h3><i class="fas fa-chart-line"></i> 学习统计</h3>
                  <button class="refresh-btn" @click="fetchUserStats" title="刷新数据">
                    <i class="fas fa-sync-alt"></i>
                  </button>
                </div>
                
                <!-- Progress Chart Row -->
                <div class="progress-row">
                  <div class="circular-progress">
                    <svg viewBox="0 0 120 120" class="progress-ring">
                      <circle cx="60" cy="60" r="52" class="progress-ring-bg"></circle>
                      <circle cx="60" cy="60" r="52" class="progress-ring-fill"
                        :style="{ strokeDashoffset: getProgressOffset(Math.min(userStats?.studyDays || 0, 100)) }"
                      ></circle>
                    </svg>
                    <div class="progress-text">
                      <div class="progress-value">{{ userStats?.studyDays || 0 }}</div>
                      <div class="progress-label">学习天数</div>
                    </div>
                  </div>
                  <div class="stats-mini-grid">
                    <div class="mini-stat">
                      <div class="mini-icon purple">
                        <i class="fas fa-clipboard-check"></i>
                      </div>
                      <div class="mini-info">
                        <div class="mini-value">{{ userStats?.totalExams || 0 }}</div>
                        <div class="mini-label">完成试卷</div>
                      </div>
                    </div>
                    <div class="mini-stat">
                      <div class="mini-icon orange">
                        <i class="fas fa-times-circle"></i>
                      </div>
                      <div class="mini-info">
                        <div class="mini-value">{{ userStats?.mistakeCount || 0 }}</div>
                        <div class="mini-label">错题总数</div>
                      </div>
                    </div>
                  </div>
                </div>
                
                <!-- Mini Trend Chart -->
                <div v-if="userStats?.totalExams > 0" class="mini-trend">
                  <div class="trend-label">
                    <i class="fas fa-chart-area"></i> 成绩趋势
                  </div>
                  <div class="score-mini-chart" ref="scoreTrendChart"></div>
                </div>
                <div v-else class="no-data-hint">
                  <i class="fas fa-info-circle"></i>
                  开始你的第一场考试吧！
                </div>
              </div>

               <!-- Calendar Widget -->
               <div class="widget-card calendar-widget">
                <div class="widget-header">
                  <h3>📅 备考日历</h3>
                  <div class="calendar-nav">
                    <button @click="prevMonth" class="cal-nav-btn">
                      <i class="fas fa-chevron-left"></i>
                    </button>
                    <span class="current-month">{{ calendarMonthDisplay }}</span>
                    <button @click="nextMonth" class="cal-nav-btn">
                      <i class="fas fa-chevron-right"></i>
                    </button>
                  </div>
                </div>
                <!-- Dynamic calendar -->
                <div class="simple-calendar">
                    <div class="cal-week-row header">
                        <span>日</span><span>一</span><span>二</span><span>三</span><span>四</span><span>五</span><span>六</span>
                    </div>
                    <div class="cal-week-row" v-for="(week, index) in calendarWeeks" :key="index">
                        <span 
                          v-for="(day, dayIndex) in week" 
                          :key="dayIndex"
                          :class="{ 
                            'dim': !day.isCurrentMonth, 
                            'today': day.isToday,
                            'has-activity': day.hasActivity,
                            'special-date': day.specialDate,
                            'exam-date': day.specialDate && day.specialDate.type === 'exam',
                            'holiday-date': day.specialDate && day.specialDate.type === 'holiday',
                            'important-date': day.specialDate && day.specialDate.type === 'important'
                          }"
                          :title="day.specialDate ? day.specialDate.title : ''"
                          @click="selectDate(day)"
                        >
                          {{ day.date }}
                          <i v-if="day.specialDate" :class="'fas ' + day.specialDate.icon + ' date-icon'"></i>
                        </span>
                    </div>
                </div>
                
                <!-- Calendar Legend -->
                <div class="calendar-legend">
                  <div class="legend-item">
                    <span class="legend-dot exam-dot"></span>
                    <span class="legend-text">考试</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot holiday-dot"></span>
                    <span class="legend-text">节日</span>
                  </div>
                  <div class="legend-item">
                    <span class="legend-dot important-dot"></span>
                    <span class="legend-text">重要</span>
                  </div>
                </div>
                
                <div class="countdown-mini">
                    <span>距离初试还有 <strong>{{ daysUntilExam }}</strong> 天</span>
                </div>

                <!-- Selected Date Detail Display -->
                <transition name="fade">
                  <div v-if="selectedDateInfo" class="selected-date-detail" :class="selectedDateInfo.type">
                    <div class="detail-header">
                      <i :class="'fas ' + (selectedDateInfo.icon || 'fa-info-circle')"></i>
                      <span class="detail-date">{{ selectedDateInfo.formattedDate }}</span>
                    </div>
                    <div class="detail-content">
                      <span class="detail-title">{{ selectedDateInfo.title }}</span>
                      <span v-if="selectedDateInfo.type === 'holiday'" class="detail-badge">假期</span>
                    </div>
                  </div>
                  <div v-else class="selected-date-empty">
                    <p>点击日期查看活动详情</p>
                  </div>
                </transition>
              </div>

            </div>
          </div>
        </div>
      
        <!-- 学习资源模块 -->
        <div v-show="currentPage === 'learning-resources'" class="page-container">
        <div class="page-title">
          <i class="fas fa-book"></i>学习资源库
        </div>
        
        <div class="three-column-layout">
          <!-- 左侧知识体系导航 -->
          <div class="sidebar">
            <div class="sidebar-header">知识体系</div>
            <div class="tree-nav">
              <!-- 数据结构 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'data-structure' }" @click="toggleSubject('data-structure')">
                <i class="fas fa-book"></i>
                <span class="tree-node-label">数据结构</span>
                <span class="tree-node-count">{{ getSubjectCount('数据结构') }}</span>
                <i class="fas fa-chevron-down expand-icon" :class="{ rotated: expandedSubjects.includes('data-structure') }"></i>
              </div>
              <div class="tree-subnodes" v-if="expandedSubjects.includes('data-structure')">
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '线性表' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '线性表')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">线性表</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '线性表') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '栈和队列' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '栈和队列')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">栈和队列</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '栈和队列') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '树与二叉树' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '树与二叉树')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">树与二叉树</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '树与二叉树') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '图' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '图')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">图</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '图') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '查找' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '查找')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">查找</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '查找') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '排序' && selectedSubject === 'data-structure' }" 
                  @click.stop="selectChapter('数据结构', '排序')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">排序</span>
                  <span class="tree-node-count">{{ getChapterCount('数据结构', '排序') }}</span>
                </div>
              </div>
              
              <!-- 操作系统 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'os' }" @click="toggleSubject('os')">
                <i class="fas fa-desktop"></i>
                <span class="tree-node-label">操作系统</span>
                <span class="tree-node-count">{{ getSubjectCount('操作系统') }}</span>
                <i class="fas fa-chevron-down expand-icon" :class="{ rotated: expandedSubjects.includes('os') }"></i>
              </div>
              <div class="tree-subnodes" v-if="expandedSubjects.includes('os')">
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '进程管理' && selectedSubject === 'os' }" 
                  @click.stop="selectChapter('操作系统', '进程管理')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">进程管理</span>
                  <span class="tree-node-count">{{ getChapterCount('操作系统', '进程管理') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '内存管理' && selectedSubject === 'os' }" 
                  @click.stop="selectChapter('操作系统', '内存管理')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">内存管理</span>
                  <span class="tree-node-count">{{ getChapterCount('操作系统', '内存管理') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '文件系统' && selectedSubject === 'os' }" 
                  @click.stop="selectChapter('操作系统', '文件系统')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">文件系统</span>
                  <span class="tree-node-count">{{ getChapterCount('操作系统', '文件系统') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '设备管理' && selectedSubject === 'os' }" 
                  @click.stop="selectChapter('操作系统', '设备管理')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">设备管理</span>
                  <span class="tree-node-count">{{ getChapterCount('操作系统', '设备管理') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '死锁' && selectedSubject === 'os' }" 
                  @click.stop="selectChapter('操作系统', '死锁')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">死锁</span>
                  <span class="tree-node-count">{{ getChapterCount('操作系统', '死锁') }}</span>
                </div>
              </div>
              
              <!-- 计算机网络 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'network' }" @click="toggleSubject('network')">
                <i class="fas fa-network-wired"></i>
                <span class="tree-node-label">计算机网络</span>
                <span class="tree-node-count">{{ getSubjectCount('计算机网络') }}</span>
                <i class="fas fa-chevron-down expand-icon" :class="{ rotated: expandedSubjects.includes('network') }"></i>
              </div>
              <div class="tree-subnodes" v-if="expandedSubjects.includes('network')">
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '物理层' && selectedSubject === 'network' }" 
                  @click.stop="selectChapter('计算机网络', '物理层')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">物理层</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机网络', '物理层') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '数据链路层' && selectedSubject === 'network' }" 
                  @click.stop="selectChapter('计算机网络', '数据链路层')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">数据链路层</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机网络', '数据链路层') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '网络层' && selectedSubject === 'network' }" 
                  @click.stop="selectChapter('计算机网络', '网络层')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">网络层</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机网络', '网络层') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '传输层' && selectedSubject === 'network' }" 
                  @click.stop="selectChapter('计算机网络', '传输层')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">传输层</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机网络', '传输层') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '应用层' && selectedSubject === 'network' }" 
                  @click.stop="selectChapter('计算机网络', '应用层')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">应用层</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机网络', '应用层') }}</span>
                </div>
              </div>
              
              <!-- 计算机组成原理 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'architecture' }" @click="toggleSubject('architecture')">
                <i class="fas fa-microchip"></i>
                <span class="tree-node-label">计算机组成原理</span>
                <span class="tree-node-count">{{ getSubjectCount('计算机组成原理') }}</span>
                <i class="fas fa-chevron-down expand-icon" :class="{ rotated: expandedSubjects.includes('architecture') }"></i>
              </div>
              <div class="tree-subnodes" v-if="expandedSubjects.includes('architecture')">
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '数据表示' && selectedSubject === 'architecture' }" 
                  @click.stop="selectChapter('计算机组成原理', '数据表示')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">数据表示</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机组成原理', '数据表示') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '运算器' && selectedSubject === 'architecture' }" 
                  @click.stop="selectChapter('计算机组成原理', '运算器')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">运算器</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机组成原理', '运算器') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '存储器' && selectedSubject === 'architecture' }" 
                  @click.stop="selectChapter('计算机组成原理', '存储器')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">存储器</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机组成原理', '存储器') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '指令系统' && selectedSubject === 'architecture' }" 
                  @click.stop="selectChapter('计算机组成原理', '指令系统')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">指令系统</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机组成原理', '指令系统') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === 'CPU' && selectedSubject === 'architecture' }" 
                  @click.stop="selectChapter('计算机组成原理', 'CPU')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">CPU</span>
                  <span class="tree-node-count">{{ getChapterCount('计算机组成原理', 'CPU') }}</span>
                </div>
              </div>
              
              <!-- 算法设计与分析 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'algorithm' }" @click="toggleSubject('algorithm')">
                <i class="fas fa-code"></i>
                <span class="tree-node-label">算法设计与分析</span>
                <span class="tree-node-count">{{ getSubjectCount('算法设计与分析') }}</span>
                <i class="fas fa-chevron-down expand-icon" :class="{ rotated: expandedSubjects.includes('algorithm') }"></i>
              </div>
              <div class="tree-subnodes" v-if="expandedSubjects.includes('algorithm')">
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '排序算法' && selectedSubject === 'algorithm' }" 
                  @click.stop="selectChapter('算法设计与分析', '排序算法')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">排序算法</span>
                  <span class="tree-node-count">{{ getChapterCount('算法设计与分析', '排序算法') }}</span>
              </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '查找算法' && selectedSubject === 'algorithm' }" 
                  @click.stop="selectChapter('算法设计与分析', '查找算法')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">查找算法</span>
                  <span class="tree-node-count">{{ getChapterCount('算法设计与分析', '查找算法') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '图算法' && selectedSubject === 'algorithm' }" 
                  @click.stop="selectChapter('算法设计与分析', '图算法')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">图算法</span>
                  <span class="tree-node-count">{{ getChapterCount('算法设计与分析', '图算法') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '动态规划' && selectedSubject === 'algorithm' }" 
                  @click.stop="selectChapter('算法设计与分析', '动态规划')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">动态规划</span>
                  <span class="tree-node-count">{{ getChapterCount('算法设计与分析', '动态规划') }}</span>
                </div>
                <div 
                  class="tree-node chapter-node" 
                  :class="{ active: selectedChapter === '贪心算法' && selectedSubject === 'algorithm' }" 
                  @click.stop="selectChapter('算法设计与分析', '贪心算法')"
                >
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">贪心算法</span>
                  <span class="tree-node-count">{{ getChapterCount('算法设计与分析', '贪心算法') }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 中间资源列表 -->
          <div class="main-content">
            <div class="content-header">
              <div class="section-header">
                <div class="filter-section">
                  <div class="filter-btn" :class="{ active: currentFilter === 'all' }" @click="setFilter('all')">
                    <i class="fas fa-book-open"></i>全部
                  </div>
                  <div class="filter-btn" :class="{ active: currentFilter === 'video' }" @click="setFilter('video')">
                    <i class="fas fa-play-circle"></i>视频课程
                  </div>
                  <div class="filter-btn" :class="{ active: currentFilter === 'document' }" @click="setFilter('document')">
                    <i class="fas fa-file-alt"></i>讲义资料
                  </div>
                  <div class="filter-btn" :class="{ active: currentFilter === 'exercise' }" @click="setFilter('exercise')">
                    <i class="fas fa-list-ul"></i>习题精讲
                  </div>
                  <div class="filter-btn" :class="{ active: currentFilter === 'test' }" @click="setFilter('test')">
                    <i class="fas fa-vials"></i>模拟试题
                  </div>
                  <div class="filter-btn" @click="showPublishSection = true" v-if="isInstructor">
                    <i class="fas fa-upload"></i>发布
                  </div>
                </div>
                
                <div class="sort-section">
                  <select class="sort-select" v-model="sortBy">
                    <option value="newest">最新添加</option>
                    <option value="popular">热度排序</option>
                    <option value="easy-hard">难度从低到高</option>
                    <option value="hard-easy">难度从高到低</option>
                  </select>
                  <div class="filter-btn" :class="{ active: currentFilter === 'my' }" @click="setFilter('my')" v-if="isInstructor" style="margin-left: 1rem;">
                    <i class="fas fa-user"></i>我的发布
                  </div>
                </div>
                
                <!-- 我的发布子筛选 -->
                <div v-if="currentFilter === 'my' && isInstructor" class="my-resource-sub-filter">
                  <div class="filter-btn" :class="{ active: myResourceSubFilter === 'published' }" @click="handleMyResourceSubFilterChange('published')">
                    <i class="fas fa-check-circle"></i>已发布
                  </div>
                  <div class="filter-btn" :class="{ active: myResourceSubFilter === 'draft' }" @click="handleMyResourceSubFilterChange('draft')">
                    <i class="fas fa-file-alt"></i>草稿箱
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 资源搜索框 -->
            <div class="resource-search-box">
              <div class="search-input-wrapper">
                <i class="fas fa-search search-icon"></i>
                <input 
                  type="text" 
                  v-model="resourceSearchQuery" 
                  placeholder="搜索资源标题、描述或标签..."
                  class="search-input"
                  @input="handleResourceSearch"
                />
                <button 
                  v-if="resourceSearchQuery" 
                  @click="resourceSearchQuery = ''" 
                  class="clear-search-btn"
                >
                  <i class="fas fa-times"></i>
                </button>
                  </div>
            </div>

            <!-- 资源发布区域（仅教师可见） -->
            <div v-if="isInstructor && showPublishSection" class="resource-publish-section">
              <div class="publish-header">
                <h3 class="publish-title">
                  <i class="fas fa-plus-circle"></i> 发布新资源
                </h3>
              </div>
              
              <!-- 文件资源上传表单 -->
              <div class="publish-form file-resource-form">
                <form @submit.prevent="handlePublishFileResource">
                  <!-- 编辑模式提示 -->
                  <div v-if="editingResourceId" class="edit-mode-notice" style="background: #e3f2fd; padding: 1rem; border-radius: 0.5rem; margin-bottom: 1.5rem; border-left: 4px solid #2196f3;">
                    <i class="fas fa-info-circle" style="color: #2196f3; margin-right: 0.5rem;"></i>
                    <span>正在编辑资源，不选择新文件将只更新资源信息</span>
                    <div v-if="currentFileUrl" style="margin-top: 0.5rem; font-size: 0.9em;">
                      <span>当前文件：</span>
                      <a :href="getResourceFileUrl(currentFileUrl)" target="_blank" style="color: #1976d2; text-decoration: underline;">
                        {{ uploadForm.title || '查看文件' }}
                      </a>
                    </div>
                  </div>
                  
                  <div class="form-group">
                    <label>标题 <span class="required">*</span></label>
                    <input v-model="uploadForm.title" type="text" required placeholder="请输入标题" />
                  </div>
                  
                  <div class="form-row">
                    <div class="form-group">
                      <label>科目 <span class="required">*</span></label>
                      <select v-model="uploadForm.subject" required @change="loadChaptersForSubject(uploadForm.subject)">
                        <option value="">请选择</option>
                        <option value="数据结构">数据结构</option>
                        <option value="操作系统">操作系统</option>
                        <option value="计算机网络">计算机网络</option>
                        <option value="计算机组成原理">计算机组成原理</option>
                        <option value="算法设计与分析">算法设计与分析</option>
                      </select>
                    </div>
                    <div class="form-group">
                      <label>章节 <span class="required">*</span></label>
                      <select v-model="uploadForm.chapter" required :disabled="!uploadForm.subject || loadingChapters">
                        <option value="">
                          {{ !uploadForm.subject ? '请先选择科目' : (loadingChapters ? '加载中...' : (chaptersLoadError ? '加载失败，请重试' : (availableChapters.length === 0 ? '暂无章节' : '请选择章节'))) }}
                        </option>
                        <option v-for="chapter in availableChapters" :key="chapter" :value="chapter">
                          {{ chapter }}
                        </option>
                      </select>
                      <div v-if="chaptersLoadError" class="error-message" style="color: #f56c6c; font-size: 12px; margin-top: 4px;">
                        {{ chaptersLoadError }}
                      </div>
                    </div>
              </div>
              
                  <div class="form-row">
                    <div class="form-group">
                      <label>资源类型 <span class="required">*</span></label>
                      <select v-model="uploadForm.type" required>
                        <option value="">请选择</option>
                        <option value="video">视频课程</option>
                        <option value="document">讲义资料</option>
                        <option value="exercise">习题精讲</option>
                        <option value="test">模拟试题</option>
                        <option value="image">图片</option>
                        <option value="other">其他</option>
                      </select>
                  </div>
                    <div class="form-group">
                      <label>难度等级</label>
                      <select v-model="uploadForm.difficulty">
                        <option value="初级">初级</option>
                        <option value="中级">中级</option>
                        <option value="高级">高级</option>
                      </select>
                </div>
              </div>
                  
                  <div class="form-group">
                    <label>文件（可选）</label>
                    <div class="file-upload-area" @click="triggerFileInput" :class="{ 'has-file': selectedFile }">
                      <input 
                        ref="fileInput" 
                        type="file" 
                        @change="handleFileSelect" 
                        style="display: none;"
                        accept=".pdf,.doc,.docx,.mp4,.avi,.mov,.jpg,.jpeg,.png,.gif"
                      />
                      <div v-if="!selectedFile" class="file-upload-placeholder">
                        <i class="fas fa-cloud-upload-alt"></i>
                        <p>点击选择文件或拖拽文件到此处</p>
                        <p class="file-hint">支持 PDF、DOC、MP4、JPG 等格式</p>
                      </div>
                      <div v-else class="file-selected">
                        <i class="fas fa-file"></i>
                        <span>{{ selectedFile.name }}</span>
                        <span class="file-size">({{ formatFileSize(selectedFile.size) }})</span>
                        <button type="button" @click.stop="clearSelectedFile" class="btn-remove-file">
                          <i class="fas fa-times"></i>
                        </button>
                      </div>
                    </div>
                  </div>
                  
                  <div class="form-group">
                    <label>内容</label>
                    <textarea
                      v-model="uploadForm.content"
                      rows="10"
                      placeholder="请输入内容"
                      style="width: 100%; resize: vertical;"
                    ></textarea>
                  </div>
                  
                  <div class="form-group">
                    <label>描述</label>
                    <textarea v-model="uploadForm.description" rows="3" placeholder="请输入描述"></textarea>
                  </div>
                  
                  <div class="form-group">
                    <label>标签（逗号分隔）</label>
                    <input v-model="uploadForm.tags" type="text" placeholder="例如：基础,入门,导论" />
                  </div>
                  
                  <div class="form-group">
                    <label>发布状态</label>
                    <select v-model="uploadForm.status">
                      <option value="PUBLISHED">立即发布</option>
                      <option value="DRAFT">保存为草稿</option>
                    </select>
                  </div>
                  
                  <div v-if="uploading" class="upload-progress">
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
                    </div>
                    <p>上传进度: {{ uploadProgress }}%</p>
                  </div>
                  
                  <div class="form-actions">
                    <button type="button" @click="resetFileForm" class="btn-cancel">取消</button>
                    <button type="submit" class="btn-submit" :disabled="uploading">
                      <i class="fas fa-spinner fa-spin" v-if="uploading"></i>
                      {{ editingResourceId ? (uploadForm.status === 'DRAFT' ? '更新草稿' : '更新资源') : (uploadForm.status === 'DRAFT' ? '保存草稿' : '发布') }}
                    </button>
                  </div>
                </form>
              </div>
            </div>

            <div class="resource-list">
              <!-- 加载状态 -->
              <div v-if="(currentFilter === 'my' && isInstructor) ? loadingMyResources : resourcesLoading" class="loading-state">
                <div class="loading-spinner">
                  <i class="fas fa-spinner fa-spin"></i>
                </div>
                <p>加载中...</p>
              </div>
              
              <!-- 空状态 -->
              <div v-else-if="(currentFilter === 'my' && isInstructor) ? (paginatedResources.length === 0) : (resources.length === 0)" class="empty-state">
                <div class="empty-icon">
                  <i class="fas fa-folder-open"></i>
                </div>
                <h3>暂无学习资源</h3>
                <p v-if="resourceSearchQuery">没有找到与"{{ resourceSearchQuery }}"相关的资源</p>
                <p v-else-if="currentFilter === 'my' && isInstructor && myResourceSubFilter === 'published'">暂无已发布的资源</p>
                <p v-else-if="currentFilter === 'my' && isInstructor && myResourceSubFilter === 'draft'">暂无草稿资源</p>
                <p v-else-if="selectedSubject || currentFilter !== 'all'">当前筛选条件下没有资源，试试其他筛选条件</p>
                <p v-else>还没有上传任何学习资源</p>
              </div>
              
              <!-- 资源列表 -->
              <div v-else class="resource-cards">
                <div 
                  v-for="(resource, index) in paginatedResources" 
                  :key="resource.id" 
                  class="resource-card"
                  :class="{ 'draft-resource': resource.status === 'DRAFT' }"
                >
                  <!-- 资源类型图标 -->
                  <div class="resource-icon" :class="'type-' + resource.type">
                    <i :class="getResourceTypeIcon(resource)"></i>
                  </div>
                  
                  <!-- 资源内容 -->
                  <div class="resource-content">
                    <div class="resource-header">
                      <h3 class="resource-title">
                        <a 
                          v-if="resource.url || resource.resourceMode === 'TEXT'" 
                          href="javascript:void(0)"
                          @click="previewResource(resource)"
                        >
                          {{ resource.title }}
                        </a>
                        <span v-else>{{ resource.title }}</span>
                        <span v-if="resource.status === 'DRAFT'" class="draft-badge">草稿</span>
                      </h3>
                      <div class="resource-actions" v-if="canManageResource(resource)">
                        <button 
                          class="action-btn" 
                          @click="editResource(resource)" 
                          title="编辑"
                        >
                          <i class="fas fa-edit"></i>
                        </button>
                        <button 
                          class="action-btn" 
                          @click="deleteResource(resource.id)" 
                          title="删除"
                        >
                          <i class="fas fa-trash"></i>
                        </button>
                      </div>
                      <div class="resource-actions" v-else>
                        <button 
                          class="action-btn" 
                          @click.stop="previewResource(resource)" 
                          title="预览"
                          v-if="isPreviewable(resource.type) || resource.resourceMode === 'TEXT'"
                        >
                          <i class="fas fa-eye"></i>
                        </button>
                        <button 
                          class="action-btn" 
                          @click.stop="downloadResource(resource)" 
                          title="下载"
                          v-if="resource.url"
                        >
                          <i class="fas fa-download"></i>
                        </button>
                      </div>
                    </div>
                    
                    <!-- 章节标签 -->
                    <div v-if="resource.chapter" class="resource-chapter">
                      <i class="fas fa-bookmark"></i> {{ resource.chapter }}
                    </div>
                    
                    <!-- 文本资源：显示摘要 -->
                    <div v-if="resource.resourceMode === 'TEXT'" class="resource-text-preview">
                      <div v-html="getTextPreview(resource.content)"></div>
                    </div>
                    
                    <!-- 文件资源：显示文件信息 -->
                    <div v-else-if="resource.resourceMode === 'FILE'">
                      <p v-if="resource.description" class="resource-description">{{ resource.description }}</p>
                      <div class="file-meta">
                        <span v-if="resource.fileSize">
                          <i class="fas fa-file"></i> {{ formatFileSize(resource.fileSize) }}
                        </span>
                        <span v-if="resource.fileName">
                          <i class="fas fa-file-alt"></i> {{ resource.fileName }}
                        </span>
                      </div>
                    </div>
                    
                    <!-- 视频资源：显示缩略图 -->
                    <div 
                      v-if="resource.type === 'video' && resource.url" 
                      class="resource-video-thumbnail"
                      @click.stop="previewResource(resource)"
                      style="cursor: pointer;"
                    >
                      <!-- 显示生成的缩略图或占位图 -->
                      <img 
                        :src="getVideoThumbnail(resource)" 
                        alt="视频缩略图" 
                        @error="handleImageError"
                        class="video-thumbnail-img"
                        @load="onThumbnailLoad(resource)"
                      />
                      <div class="play-overlay">
                        <i class="fas fa-play"></i>
                      </div>
                    </div>
                    
                    <!-- 图片资源：显示缩略图 -->
                    <div v-if="resource.type === 'image' && resource.url" class="resource-image-thumbnail">
                      <img :src="getResourceFileUrl(resource.url)" :alt="resource.title" @error="handleImageError" />
                    </div>
                    
                    <!-- 标签 -->
                    <div class="resource-tags" v-if="resource.tags && resource.tags.length > 0">
                      <span v-for="tag in resource.tags.slice(0, 5)" :key="tag" class="tag-item">
                        <i class="fas fa-tag"></i> {{ tag }}
                      </span>
                      <span v-if="resource.tags.length > 5" class="tag-more">+{{ resource.tags.length - 5 }}</span>
                    </div>
                    
                    <!-- 元信息 -->
                    <div class="resource-meta">
                      <span class="meta-item">
                        <i class="fas fa-book"></i> {{ resource.subject }}
                      </span>
                      <span class="meta-item" :class="'difficulty-' + getDifficultyClass(resource.difficulty)" v-if="resource.difficulty">
                        <i class="fas fa-signal"></i> {{ resource.difficulty }}
                      </span>
                      <span class="meta-item" v-if="resource.fileSize">
                        <i class="fas fa-file"></i> {{ formatFileSize(resource.fileSize) }}
                      </span>
                      <span class="meta-item" v-if="resource.duration">
                        <i class="far fa-clock"></i> {{ formatDuration(resource.duration) }}
                      </span>
                    </div>
                    
                    <!-- 统计信息 -->
                    <div class="resource-stats">
                      <span class="stat-item">
                        <i class="far fa-eye"></i> {{ resource.viewCount || 0 }} 次浏览
                      </span>
                      <span class="stat-item">
                        <i class="fas fa-download"></i> {{ resource.downloadCount || 0 }} 次下载
                      </span>
                      <span class="stat-item" v-if="resource.createdAt">
                        <i class="far fa-calendar"></i> {{ formatDate(resource.createdAt) }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 分页 -->
              <div class="pagination" v-if="computedTotalResources > 0">
                <button 
                  class="page-btn" 
                  @click="goToPage(currentPageNum - 1)" 
                  :disabled="currentPageNum === 1 || computedTotalPages <= 1"
                  v-if="computedTotalPages > 1"
                >
                  <i class="fas fa-chevron-left"></i> 上一页
                </button>
                <span class="page-info">第 {{ currentPageNum }} / {{ computedTotalPages }} 页（共 {{ computedTotalResources }} 条）</span>
                <button 
                  class="page-btn" 
                  @click="goToPage(currentPageNum + 1)" 
                  :disabled="currentPageNum === computedTotalPages || computedTotalPages <= 1"
                  v-if="computedTotalPages > 1"
                >
                  下一页 <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>
          </div>
          
          <!-- 右侧辅助信息 -->
          <div class="side-panel">
            <div v-if="recommendedResources.length > 0">
              <h3 class="side-header">推荐资源</h3>
              <ul class="resource-list-side">
                <li 
                  v-for="(resource, index) in recommendedResources" 
                  :key="resource.id" 
                  class="resource-item"
                  @click="viewResource(resource)"
                >
                  <div class="resource-index">{{ index + 1 }}</div>
                  <div class="resource-name">{{ resource.title }}</div>
                  <div class="resource-difficulty" :class="'difficulty-' + getDifficultyClass(resource.difficulty) + '-bg'">
                    {{ resource.difficulty }}
                  </div>
                </li>
              </ul>
            </div>
            
            <!-- 最近浏览 -->
            <div style="margin-top: 3rem" v-if="recentResources.length > 0">
              <h3 class="side-header">最近浏览</h3>
              <ul class="resource-list-side">
                <li 
                  v-for="resource in recentResources.slice(0, 5)" 
                  :key="resource.id" 
                  class="resource-item recent-item"
                  @click="viewResource(resource)"
                >
                  <div class="resource-name">{{ resource.title }}</div>
                  <i class="fas fa-chevron-right"></i>
                </li>
              </ul>
            </div>
          </div>
        </div>
        
        <!-- 上传资源对话框 -->
        <div v-if="showUploadDialog" class="modal-overlay" @click="closeUploadDialog">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h3>上传学习资源</h3>
              <button @click="closeUploadDialog" class="close-btn">
                <i class="fas fa-times"></i>
              </button>
            </div>
            <form @submit.prevent="handleResourceUpload" class="resource-upload-form">
              <!-- 文件选择 -->
              <div class="form-group">
                <label>文件 <span class="required">*</span></label>
                <input 
                  type="file" 
                  ref="fileInput"
                  @change="handleFileSelect"
                  required
                  class="file-input"
                />
                <div v-if="selectedFile" class="file-info">
                  <p>文件名: {{ selectedFile.name }}</p>
                  <p>文件大小: {{ formatFileSize(selectedFile.size) }}</p>
                </div>
              </div>
              
              <!-- 资源信息表单 -->
              <div class="form-group">
                <label>标题 <span class="required">*</span></label>
                <input v-model="uploadForm.title" type="text" required placeholder="请输入标题" />
              </div>
              
              <div class="form-group">
                <label>描述</label>
                <textarea v-model="uploadForm.description" rows="3" placeholder="请输入描述"></textarea>
              </div>
              
              <div class="form-row">
                <div class="form-group">
                  <label>学科 <span class="required">*</span></label>
                  <select v-model="uploadForm.subject" required>
                    <option value="">请选择</option>
                    <option value="数据结构">数据结构</option>
                    <option value="操作系统">操作系统</option>
                    <option value="计算机网络">计算机网络</option>
                    <option value="计算机组成原理">计算机组成原理</option>
                    <option value="算法">算法</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>类型 <span class="required">*</span></label>
                  <select v-model="uploadForm.type" required>
                    <option value="">请选择</option>
                    <option value="video">视频</option>
                    <option value="document">文档</option>
                    <option value="exercise">习题</option>
                    <option value="image">图片</option>
                    <option value="other">其他</option>
                  </select>
                </div>
              </div>
              
              <div class="form-row">
                <div class="form-group">
                  <label>难度 <span class="required">*</span></label>
                  <select v-model="uploadForm.difficulty" required>
                    <option value="">请选择</option>
                    <option value="初级">初级</option>
                    <option value="中级">中级</option>
                    <option value="高级">高级</option>
                  </select>
                </div>
                <div class="form-group">
                  <label>时长（分钟）</label>
                  <input v-model.number="uploadForm.duration" type="number" min="0" placeholder="可选" />
                </div>
              </div>
              
              <div class="form-group">
                <label>标签（逗号分隔）</label>
                <input v-model="uploadForm.tags" type="text" placeholder="例如：数据结构,基础,导论" />
              </div>
              
              <!-- 上传进度 -->
              <div v-if="uploading" class="upload-progress">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
                </div>
                <p>上传进度: {{ uploadProgress }}%</p>
              </div>
              
              <!-- 提交按钮 -->
              <div class="form-actions">
                <button type="button" @click="closeUploadDialog" class="btn-cancel">取消</button>
                <button type="submit" :disabled="uploading || !selectedFile" class="btn-submit">
                  {{ uploading ? '发布中...' : '发布' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
      
      <!-- 资源预览模态框 -->
      <div v-if="showResourcePreview && selectedResource" class="modal-overlay" @click="closeResourcePreview">
        <div class="modal-content resource-preview-modal" @click.stop>
          <div class="modal-header">
            <h3>{{ selectedResource.title }}</h3>
            <button @click="closeResourcePreview" class="close-btn">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <div class="modal-body">
            <div v-if="selectedResource.description" class="resource-preview-description">
              <p>{{ selectedResource.description }}</p>
            </div>
            
            <div class="resource-preview-meta">
              <div class="meta-row">
                <span class="meta-label">学科：</span>
                <span class="meta-value">{{ selectedResource.subject }}</span>
              </div>
              <div class="meta-row">
                <span class="meta-label">类型：</span>
                <span class="meta-value">
                  <i :class="getResourceTypeIcon(selectedResource.type)"></i>
                  {{ getResourceTypeLabel(selectedResource.type) }}
                </span>
              </div>
              <div class="meta-row">
                <span class="meta-label">难度：</span>
                <span class="meta-value" :class="'difficulty-' + getDifficultyClass(selectedResource.difficulty)">
                  {{ selectedResource.difficulty }}
                </span>
              </div>
              <div class="meta-row" v-if="selectedResource.fileSize">
                <span class="meta-label">文件大小：</span>
                <span class="meta-value">{{ formatFileSize(selectedResource.fileSize) }}</span>
              </div>
              <div class="meta-row" v-if="selectedResource.duration">
                <span class="meta-label">时长：</span>
                <span class="meta-value">{{ formatDuration(selectedResource.duration) }}</span>
              </div>
            </div>
            
            <div v-if="selectedResource.tags && selectedResource.tags.length > 0" class="resource-preview-tags">
              <span class="tags-label">标签：</span>
              <span v-for="tag in selectedResource.tags" :key="tag" class="tag-item">
                <i class="fas fa-tag"></i> {{ tag }}
              </span>
            </div>
            
            <!-- 视频预览 -->
            <div v-if="selectedResource.type === 'video' && selectedResource.url" class="resource-preview-video">
              <video 
                :src="getResourceFileUrl(selectedResource.url)" 
                controls 
                class="preview-video"
                preload="metadata"
                crossorigin="anonymous"
                @error="handleVideoError"
              >
                您的浏览器不支持视频播放。
              </video>
            </div>
            
            <!-- 图片预览 -->
            <div v-if="selectedResource.type === 'image' && selectedResource.url" class="resource-preview-image">
              <img :src="getResourceFileUrl(selectedResource.url)" :alt="selectedResource.title" class="preview-image" />
            </div>
            
            <!-- 文档预览提示 -->
            <div v-if="selectedResource.type === 'document' && selectedResource.url" class="resource-preview-document">
              <div class="document-preview-info">
                <i class="fas fa-file-alt"></i>
                <p>文档文件，请点击下方按钮查看或下载</p>
              </div>
            </div>
            
            <div class="resource-preview-actions">
              <button class="btn-preview-action" @click="downloadResource(selectedResource)" v-if="selectedResource.url">
                <i class="fas fa-download"></i> 下载资源
              </button>
              <a 
                :href="getResourceFileUrl(selectedResource.url)" 
                target="_blank" 
                class="btn-preview-action"
                v-if="selectedResource.url"
                @click="recordResourceView(selectedResource)"
              >
                <i class="fas fa-external-link-alt"></i> 在新窗口打开
              </a>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 疑点解答页面 -->
      <div class="page-container" v-show="currentPage === 'qa'">
        <!-- 疑点解答内容 -->
        <div class="three-column-layout">
          <!-- 左侧统计信息 -->
          <div class="side-panel">
            <h3 class="side-header">问答统计</h3>
            
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-number">{{ stats.totalQuestions.toLocaleString() }}</div>
                <div class="stat-label">总问题数</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">{{ Math.round(stats.solvedRate) }}%</div>
                <div class="stat-label">解决率</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">{{ stats.todayNew }}</div>
                <div class="stat-label">今日新增</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">{{ stats.unsolved }}</div>
                <div class="stat-label">待解决</div>
              </div>
            </div>
            
            <h3 class="side-header">热门标签</h3>
            <ul class="resource-list-side">
              <li v-for="(tag, index) in hotTags" :key="tag.tag" class="resource-item">
                <span class="resource-index">{{ index + 1 }}</span>
                <span class="resource-title">{{ tag.tag }}|{{ tag.count }}次</span>
              </li>
            </ul>
          </div>
          
          <!-- 中间问题列表 -->
          <div class="main-content">
            <div class="content-header">
              <div class="qa-top">
                <h2 class="section-title">疑点解答</h2>
                <div class="qa-actions">
                  <button class="btn btn-primary" @click="showAskModal = true">
                    <i class="fas fa-plus"></i> 发起提问
                  </button>
                  
                  <div class="filter-section">
                    <div class="filter-btn" :class="{ active: qaFilter === 'newest' }" @click="setQAFilter('newest')">
                      <i class="fas fa-clock"></i>最新
                    </div>
                    <div class="filter-btn" :class="{ active: qaFilter === 'hot' }" @click="setQAFilter('hot')">
                      <i class="fas fa-fire"></i>热门
                    </div>
                    <div class="filter-btn" :class="{ active: qaFilter === 'unsolved' }" @click="setQAFilter('unsolved')">
                      <i class="fas fa-question-circle"></i>未解决
                    </div>
                    <div class="filter-btn" :class="{ active: qaFilter === 'solved' }" @click="setQAFilter('solved')">
                      <i class="fas fa-check-circle"></i>已解决
                    </div>
                  </div>
                  
                 
                </div>
              </div>
            </div>
            
            <div class="qa-list">
              <!-- 加载状态 -->
              <div v-if="qaLoading" class="loading-container">
                <i class="fas fa-spinner fa-spin"></i> 加载中...
              </div>
              
              <!-- 问题列表 -->
              <div v-else-if="qaQuestions.length > 0">
                <div v-for="(question, index) in qaQuestions" :key="question.id" class="question-item">
                  <div class="question-sequence">
                    <span class="sequence-number">{{ index + 1 }}</span>
                  </div>
                  
                  <div class="question-main">
                    <h3 class="question-title">
                      <a href="javascript:void(0)" @click="viewQuestionDetail(question.id)">{{ question.title }}</a>
                      <span class="status-badge" :class="question.isSolved ? 'solved' : 'unsolved'">
                        {{ question.isSolved ? '已解决' : '未解决' }}
                      </span>
                    </h3>
                    <!-- 使用 v-html 展示问题摘要中的富文本（包括图片） -->
                    <div
                      class="question-summary"
                      v-html="question.content.length > 150 ? (question.content.substring(0, 150) + '...') : question.content"
                    ></div>
                    
                    <div class="question-meta">
                      <div class="tags">
                        <span v-for="tag in question.tags" :key="tag" class="tag">{{ tag }}</span>
                      </div>
                      
                      <div class="meta-info">
                        <span><i class="fas fa-user"></i> {{ question.user?.name || question.user?.username || '匿名' }}</span>
                        <span><i class="fas fa-clock"></i> {{ formatTime(question.createdAt) }}</span>
                        <span><i class="fas fa-comments"></i> {{ question.answerCount }}回答</span>
                        <span><i class="fas fa-eye"></i> {{ question.viewCount }}浏览</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-else class="empty-state">
                <i class="fas fa-question-circle"></i>
                <p>暂无问题，快来发起第一个提问吧！</p>
              </div>
              
              <!-- 分页控件 -->
              <div v-if="!qaLoading && qaTotal > 0" class="qa-pagination-wrapper">
                <div class="pagination">
                  <button 
                    class="page-btn" 
                    :disabled="qaCurrentPage === 1"
                    @click="qaPrevPage"
                    title="上一页"
                  >
                    <i class="fas fa-chevron-left"></i>
                  </button>
                  
                  <!-- 页码按钮 -->
                  <div class="page-numbers">
                    <button
                      v-for="page in getPageNumbers()"
                      :key="page"
                      class="page-number-btn"
                      :class="{ active: page === qaCurrentPage, ellipsis: page === '...' }"
                      :disabled="page === '...'"
                      @click="page !== '...' && qaGoToPage(page)"
                    >
                      {{ page }}
                    </button>
                  </div>
                  
                  <button 
                    class="page-btn" 
                    :disabled="qaCurrentPage === qaTotalPages"
                    @click="qaNextPage"
                    title="下一页"
                  >
                    <i class="fas fa-chevron-right"></i>
                  </button>
                </div>
                
                <div class="pagination-info">
                  <span class="page-info">
                    第 {{ qaCurrentPage }} / {{ qaTotalPages }} 页，共 {{ qaTotal }} 条
                  </span>
                  <div class="page-size-selector">
                    <label>每页显示：</label>
                    <select v-model="qaPageSize" @change="handlePageSizeChange" class="page-size-select">
                      <option :value="10">10</option>
                      <option :value="20">20</option>
                      <option :value="30">30</option>
                      <option :value="50">50</option>
                    </select>
                  </div>
                </div>
              </div>
            </div>
          </div>
          

        </div>
      </div>
      
        <!-- 学习路径页面 -->
        <!-- <div v-show="currentPage === 'learning-path'" class="page-container">
          <LearningPath />
        </div> -->
        <!-- LearningPath组件文件不存在，已删除 -->
        
        <!-- 模拟考试页面 -->
        <div v-show="currentPage === 'exam-simulation'" class="page-container">
          <ExamSimulation />
        </div>
        
        <!-- 错题本页面 -->
        <div v-show="currentPage === 'wrong-questions'" class="page-container">
          <WrongQuestions />
        </div>
        
        <!-- 试卷管理页面 -->
        <div v-if="currentPage === 'exam-paper-management' && isInstructor" class="page-container">
          <ExamPaperManagement />
        </div>
        
        <!-- 学生管理页面 -->
        <!-- <div v-show="currentPage === 'student-management' && isInstructor" class="page-container">
          <StudentManagement />
        </div> -->
        <!-- StudentManagement组件文件不存在，暂时注释 -->
      </main>
    </div>
    
    <!-- 提问弹窗 -->
    <div v-if="showAskModal" class="modal-overlay" @click.self="closeAskModal">
      <div class="modal-content ask-modal">
        <div class="modal-header">
          <h2>发起提问</h2>
          <button class="modal-close" @click="closeAskModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <form @submit.prevent="submitQuestion">
            <div class="form-group">
              <label for="question-title">问题标题 <span class="required">*</span></label>
              <input 
                type="text" 
                id="question-title" 
                v-model="questionForm.title" 
                placeholder="请输入问题标题"
                required
                maxlength="200"
                class="form-input"
              >
            </div>
            
            <div class="form-group">
              <label for="question-content">问题详细 <span class="required">*</span></label>
              <div style="border: 1px solid #ccc; z-index: 100;">
                <Toolbar
                  id="question-content-toolbar"
                  :editor="editorRef"
                  :defaultConfig="editorConfig.toolbarConfig || {}"
                  mode="default"
                  style="border-bottom: 1px solid #ccc;"
                />
                <Editor
                  id="question-content-editor"
                  :defaultConfig="editorConfig"
                  mode="default"
                  style="height: 300px; overflow-y: hidden;"
                  @onCreated="handleCreated"
                  @onChange="handleChange"
                />
              </div>
            </div>
            
            <div class="form-group">
              <label for="question-tags">标签（可选）</label>
              <div class="tags-input-container">
                <div class="tags-display">
                  <span v-for="(tag, index) in questionForm.tags" :key="index" class="tag-input">
                    {{ tag }}
                    <button type="button" @click="removeTag(index)" class="tag-remove">
                      <i class="fas fa-times"></i>
                    </button>
                  </span>
                </div>
                <input 
                  type="text" 
                  id="question-tags" 
                  v-model="tagInput" 
                  @keydown.enter.prevent.stop="addTag"
                  placeholder="输入标签后按回车添加"
                  class="form-input"
                >
              </div>
              <p class="form-hint">常用标签：数据结构、操作系统、计算机网络、组成原理、算法</p>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closeAskModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="submittingQuestion">
                {{ submittingQuestion ? '提交中...' : '发布问题' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 问题详情弹窗 -->
    <div v-if="showQuestionDetailModal" class="modal-overlay" @click.self="closeQuestionDetailModal">
      <div class="modal-content question-detail-modal">
        <div class="modal-header">
          <h2>{{ selectedQuestion.title }}</h2>
          <button class="modal-close" @click="closeQuestionDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <!-- 使用 v-html 渲染富文本内容，以显示图片等 HTML 元素 -->
          <div class="question-content" v-html="selectedQuestion.content"></div>
          <div class="question-meta">
            <div class="question-tags" v-if="selectedQuestion.tags && selectedQuestion.tags.length > 0">
              <span 
                v-for="tag in selectedQuestion.tags" 
                :key="tag" 
                class="tag"
              >
                {{ tag }}
              </span>
            </div>
            <div class="question-info">
              <span>浏览: {{ selectedQuestion.viewCount || 0 }}</span>
              <span>回答: {{ selectedQuestion.answerCount || 0 }}</span>
              <span v-if="selectedQuestion.user">提问者: {{ selectedQuestion.user.name }}</span>
              <span>时间: {{ formatDate(selectedQuestion.createdAt) }}</span>
            </div>
          </div>
          
          <!-- 评论区 -->
          <AnswerList 
            :question-id="selectedQuestion.id" 
            :user-info="userInfo"
            :is-question-owner="userInfo && userInfo.id === selectedQuestion.user?.id"
            @answer-accepted="handleAnswerAccepted"
            @answer-deleted="handleAnswerDeleted"
            @answer-updated="handleAnswerUpdated"
          />
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="openAnswerModal()">回答问题</button>
          <button class="btn btn-outline" @click="closeQuestionDetailModal">关闭</button>
        </div>
      </div>
    </div>
    
    <!-- 回答问题弹窗 -->
    <div v-if="showAnswerModal" class="modal-overlay" @click.self="closeAnswerModal">
      <div class="modal-content answer-modal">
        <div class="modal-header">
          <h2>回答问题</h2>
          <button class="modal-close" @click="closeAnswerModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        
        <div class="modal-body">
          <form @submit.prevent="submitAnswer">
            <div class="form-group">
              <label for="answer-content">您的回答 <span class="required">*</span></label>
              <div style="border: 1px solid #ccc; z-index: 100;">
                <Toolbar
                  id="answer-content-toolbar"
                  :editor="answerEditorRef"
                  :defaultConfig="answerEditorConfig.toolbarConfig || {}"
                  mode="default"
                  style="border-bottom: 1px solid #ccc;"
                />
                <Editor
                  id="answer-content-editor"
                  :defaultConfig="answerEditorConfig"
                  mode="default"
                  style="height: 300px; overflow-y: hidden;"
                  @onCreated="handleAnswerEditorCreated"
                  @onChange="handleAnswerChange"
                />
              </div>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closeAnswerModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="submittingAnswer">
                {{ submittingAnswer ? '提交中...' : '提交回答' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 轮播图上传弹窗 -->
    <div v-if="showCarouselUploadModal" class="modal-overlay" @click.self="closeCarouselUploadModal">
      <div class="modal-content carousel-upload-modal">
        <div class="modal-header">
          <h2>上传轮播图</h2>
          <button class="modal-close" @click="closeCarouselUploadModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="uploadCarouselImage">
            <div class="form-group">
              <label>图片文件 <span class="required">*</span></label>
              <input 
                type="file" 
                ref="carouselFileInput"
                @change="handleCarouselFileSelect" 
                accept="image/*"
                required
              />
              <p class="form-hint">支持 JPG、PNG、GIF 格式，建议尺寸 1920x600px，大小不超过 5MB</p>
              <div v-if="carouselPreviewUrl" class="image-preview">
                <img :src="carouselPreviewUrl" alt="预览" />
              </div>
            </div>
            <div class="form-group">
              <label>标题</label>
              <input type="text" v-model="carouselForm.title" placeholder="可选，轮播图标题" />
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea v-model="carouselForm.description" rows="3" placeholder="可选，轮播图描述"></textarea>
            </div>
            <div class="form-group">
              <label>链接地址</label>
              <input type="url" v-model="carouselForm.linkUrl" placeholder="可选，点击轮播图跳转的链接" />
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-outline" @click="closeCarouselUploadModal">取消</button>
              <button type="submit" class="btn btn-primary" :disabled="uploadingCarousel || !carouselForm.file">
                {{ uploadingCarousel ? '上传中...' : '上传' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 轮播图管理弹窗 -->
    <div v-if="showCarouselManageModal" class="modal-overlay" @click.self="showCarouselManageModal = false">
      <div class="modal-content carousel-manage-modal">
        <div class="modal-header">
          <h2>管理轮播图</h2>
          <button class="modal-close" @click="showCarouselManageModal = false">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="carousel-list">
            <div 
              v-for="(image, index) in carouselImages" 
              :key="image.id"
              class="carousel-item-manage"
            >
              <div class="carousel-item-preview">
                <img :src="getImageUrl(image.url)" :alt="image.title || '轮播图'" />
                <div class="carousel-item-info">
                  <h4>{{ image.title || '未命名' }}</h4>
                  <p v-if="image.description">{{ image.description }}</p>
                </div>
              </div>
              <div class="carousel-item-actions">
                <button class="btn-icon" @click="moveCarouselUp(index)" :disabled="index === 0" title="上移">
                  <i class="fas fa-arrow-up"></i>
                </button>
                <button class="btn-icon" @click="moveCarouselDown(index)" :disabled="index === carouselImages.length - 1" title="下移">
                  <i class="fas fa-arrow-down"></i>
                </button>
                <button class="btn-icon btn-danger" @click="deleteCarouselImage(image.id)" title="删除">
                  <i class="fas fa-trash"></i>
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="saveCarouselOrder">保存排序</button>
          <button class="btn btn-outline" @click="showCarouselManageModal = false">关闭</button>
        </div>
      </div>
    </div>
    
    <!-- 页脚组件 -->
    <AppFooter />
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import apiClient from '@/api/request'
// import LearningPath from '@/components/specific/LearningPath.vue' // 组件文件不存在，已删除
import ExamSimulation from '@/components/specific/ExamSimulation.vue'
import WrongQuestions from '@/components/specific/WrongQuestions.vue'
// import StudentManagement from '@/components/specific/StudentManagement.vue' // 文件不存在，暂时注释
import ExamPaperManagement from '@/views/admin/ExamPaperManagement.vue'
import AppFooter from '@/components/AppFooter.vue'
import AnswerList from '@/components/specific/AnswerList.vue'

export default {
  name: 'Model',
  components: {
    // LearningPath, // 组件文件不存在，已删除
    ExamSimulation,
    WrongQuestions,
    // StudentManagement, // 文件不存在，暂时注释
    ExamPaperManagement,
    AppFooter,
    AnswerList,
    Editor,
    Toolbar
  },
  setup() {
    const validPages = [
      'home', 
      'learning-resources', 
      'qa', 
      // 'learning-path', // LearningPath组件已删除
      'exam-simulation', 
      'wrong-questions', 
      'exam-paper-management',
      'student-management'
    ]

    const router = useRouter()
    const route = useRoute()

    const resolvePage = (page) => {
      if (typeof page !== 'string') return 'home'
      return validPages.includes(page) ? page : 'home'
    }

    const currentPage = ref(resolvePage(route.query.page))
    const userRole = ref('') // 用户角色：'student', 'instructor', 'admin'
    const userInfo = ref(null) // 用户信息
    const showUserMenu = ref(false) // 是否显示用户菜单
    const unreadCount = ref(0) // 未读消息数量
    const searchQuery = ref('')
    const selectedSubject = ref('data-structure')
    const selectedChapter = ref(null) // 选中的章节
    const expandedSubjects = ref(['data-structure']) // 展开的科目列表
    const currentFilter = ref('all')
    const sortBy = ref('newest')
    const myResourceSubFilter = ref('published') // "我的发布"模式下的子筛选：'published'（已发布）或 'draft'（草稿箱）
    const qaFilter = ref('newest')
    const qaSortBy = ref('comprehensive')
    const resources = ref([]) // 学习资源列表（用于显示，会根据筛选条件过滤）
    const allResources = ref([]) // 所有资源列表（用于统计，不进行过滤）
    const resourcesLoading = ref(false) // 资源加载状态
    const videoThumbnails = ref({}) // 视频缩略图缓存
    
    // 轮播图相关状态
    const carouselImages = ref([]) // 轮播图列表
    const currentCarouselIndex = ref(0) // 当前轮播图索引
    const carouselAutoPlayTimer = ref(null) // 自动播放定时器
    const showCarouselUploadModal = ref(false) // 显示上传弹窗
    const showCarouselManageModal = ref(false) // 显示管理弹窗
    const uploadingCarousel = ref(false) // 正在上传
    const carouselFileInput = ref(null) // 文件输入引用
    const carouselPreviewUrl = ref('') // 预览图片URL
    const carouselForm = ref({
      file: null,
      title: '',
      description: '',
      linkUrl: ''
    })
    
    // 提问相关状态
    const showAskModal = ref(false)
    
    // Home V2 Data
    const recommendedResources = ref([]) // Top popular resources
    const recommendedReviews = ref([]) // Mistake review plan
    const personalizedResources = ref([]) // AI个性化推荐资源
    const personalizedLoading = ref(false) // 个性化推荐加载状态
    const recommendationTab = ref('popular') // 'popular', 'personalized' or 'review'
    const currentSlide = ref(0)
    const carouselInterval = ref(null)
    const userStats = ref({ totalExams: 0, mistakeCount: 0, averageScore: 0 }) // User statistics for dashboard
    const showQuestionDetailModal = ref(false)
    const showAnswerModal = ref(false)
    const submittingQuestion = ref(false)
    const submittingAnswer = ref(false)
    const qaLoading = ref(false)
    const qaQuestions = ref([])
    const qaCurrentPage = ref(1) // 当前页码（从1开始）
    const qaTotalPages = ref(1) // 总页数
    const qaPageSize = ref(10) // 每页显示数量
    const qaTotal = ref(0) // 总记录数
    const qaSearchKeyword = ref('') // 当前搜索关键词
    const questionForm = ref({
      title: '',
      content: '',
      tags: []
    })
    const answerForm = ref({
      content: ''
    })
    const tagInput = ref('')
    const selectedQuestion = ref({})
    const scoreTrendChart = ref(null) // ECharts instance for score trend
    
    // Calendar state
    const currentCalendarYear = ref(new Date().getFullYear())
    const currentCalendarMonth = ref(new Date().getMonth()) // 0-11
    const calendarWeeks = ref([])
    const daysUntilExam = ref(0)
    
    // Recommendation cards data
    const dailyQuestion = ref(null)
    const featuredResources = ref([])
    const hotDiscussions = ref([])
    const recentActivities = ref({
      resources: [],
      exams: [],
      discussions: []
    })
    
    // wangEditor相关状态
    const editorRef = ref()
    const answerEditorRef = ref()
    const toolbarRef = ref()
    
    // wangEditor配置
    const editorConfig = {
      placeholder: '请输入问题详细内容...',
      MENU_CONF: {
        // 配置图片上传
        uploadImage: {
          server: '/api/upload/chunk',
          fieldName: 'file',
          maxFileSize: 5 * 1024 * 1024, // 最大文件大小 5M
          headers: {},
          withCredentials: false,
          timeout: 10 * 1000, // 超时时间 10s
          // 自定义上传图片
          customUpload(file, insertFn) {
            uploadImage(file, insertFn)
          }
        }
      }
    }
    
    const answerEditorConfig = {
      placeholder: '请输入您的回答...',
      MENU_CONF: {
        // 配置图片上传
        uploadImage: {
          server: '/api/upload/chunk',
          fieldName: 'file',
          maxFileSize: 5 * 1024 * 1024, // 最大文件大小 5M
          headers: {},
          withCredentials: false,
          timeout: 10 * 1000, // 超时时间 10s
          // 自定义上传图片
          customUpload(file, insertFn) {
            uploadImage(file, insertFn)
          }
        }
      }
    }
    
    // 资源发布内容已改为纯文本 textarea，不再使用富文本编辑器
    
    // 统计数据
    const stats = ref({
      totalQuestions: 0,
      solvedRate: 0,
      todayNew: 0,
      unsolved: 0
    })
    
    // 热门标签数据
    const hotTags = ref([])
    


    // 检查用户是否为指导者
    const isInstructor = computed(() => {
      // 支持大小写不敏感的角色判断
      // 只包含教师，不包含管理员（管理员有独立的管理后台）
      const role = userRole.value?.toLowerCase()
      return role === 'instructor' || role === 'teacher'
    })
    
    // wangEditor回调函数
    const handleCreated = (editor) => {
      editorRef.value = editor
    }
    
    const handleAnswerEditorCreated = (editor) => {
      answerEditorRef.value = editor
    }
    
    // 资源发布内容已改为纯文本 textarea，不再使用富文本编辑器回调
    
    const handleChange = (editor) => {
      // 更新问题内容
      questionForm.value.content = editor.getHtml()
    }
    
    const handleAnswerChange = (editor) => {
      // 更新回答内容
      answerForm.value.content = editor.getHtml()
    }

    // 检查用户是否为管理员
    const isAdmin = computed(() => {
      // 支持大小写不敏感的角色判断
      const role = userRole.value?.toLowerCase()
      return role === 'admin'
    })
    
    // Calendar computed property for display
    const calendarMonthDisplay = computed(() => {
      return `${currentCalendarYear.value}年${currentCalendarMonth.value + 1}月`
    })

    
    // Special dates configuration (can be loaded from API)
    const specialDates = ref({
      // 2025年剩余重要日期
      '2025-12-13': { type: 'exam', title: '模拟考试 (第一轮)', icon: 'fa-file-alt' },
      '2025-12-14': { type: 'exam', title: '模拟考试 (第二轮)', icon: 'fa-file-alt' },
      '2025-12-25': { type: 'holiday', title: '圣诞节', icon: 'fa-gift' },
      '2025-12-26': { type: 'important', title: '考研冲刺阶段', icon: 'fa-star' },
      '2025-12-31': { type: 'important', title: '跨年总结', icon: 'fa-hourglass-end' },
      
      // 2026年重要日期
      '2026-01-01': { type: 'holiday', title: '元旦节 假期', icon: 'fa-calendar-day' },
      '2026-01-28': { type: 'holiday', title: '除夕 假期', icon: 'fa-firecracker' },
      '2026-01-29': { type: 'holiday', title: '春节 假期', icon: 'fa-dragon' },
      '2026-02-14': { type: 'holiday', title: '情人节', icon: 'fa-heart' },
      '2026-03-05': { type: 'important', title: '开学复习周', icon: 'fa-book-open' },
      '2026-04-04': { type: 'holiday', title: '清明节 假期', icon: 'fa-leaf' },
      '2026-05-01': { type: 'holiday', title: '劳动节 假期', icon: 'fa-tools' },
      '2026-06-01': { type: 'holiday', title: '儿童节', icon: 'fa-child' },
      '2026-06-19': { type: 'holiday', title: '端午节 假期', icon: 'fa-ship' },
      '2026-09-10': { type: 'important', title: '教师节', icon: 'fa-apple-alt' },
      '2026-09-25': { type: 'holiday', title: '中秋节 假期', icon: 'fa-moon' },
      '2026-10-01': { type: 'holiday', title: '国庆节 假期', icon: 'fa-flag' },
      '2026-12-21': { type: 'exam', title: '2027年全国硕士研究生招生考试', icon: 'fa-university' },
    })

    const selectedDateInfo = ref(null)
    
    // Helper: Get full date string in YYYY-MM-DD format
    const getFullDate = (year, month, day) => {
      let normalizedMonth = month
      let normalizedYear = year
      
      if (month < 0) {
        normalizedMonth = 11
        normalizedYear = year - 1
      } else if (month > 11) {
        normalizedMonth = 0
        normalizedYear = year + 1
      }
      
      const monthStr = String(normalizedMonth + 1).padStart(2, '0')
      const dayStr = String(day).padStart(2, '0')
      return `${normalizedYear}-${monthStr}-${dayStr}`
    }
    
    // Check if date has special event
    const hasSpecialDate = (fullDate) => {
      return !!specialDates.value[fullDate]
    }
    
    // Generate calendar weeks
    const generateCalendar = () => {
      const year = currentCalendarYear.value
      const month = currentCalendarMonth.value
      const today = new Date()
      
      // First day of the month
      const firstDay = new Date(year, month, 1)
      const firstDayOfWeek = firstDay.getDay() // 0 = Sunday
      
      // Last day of the month
      const lastDay = new Date(year, month + 1, 0)
      const lastDate = lastDay.getDate()
      
      // Previous month's last date
      const prevMonthLastDate = new Date(year, month, 0).getDate()
      
      console.log('Generating calendar for:', year, month + 1, 'First day:', firstDayOfWeek, 'Last date:', lastDate)
      
      const weeks = []
      let currentWeek = []
      
      // Fill in previous month's dates
      for (let i = firstDayOfWeek - 1; i >= 0; i--) {
        const date = prevMonthLastDate - i
        const fullDate = getFullDate(year, month - 1, date)
        currentWeek.push({
          date,
          isCurrentMonth: false,
          isToday: false,
          hasActivity: hasSpecialDate(fullDate),
          fullDate,
          specialDate: specialDates.value[fullDate] || null
        })
      }
      
      // Fill in current month's dates
      for (let date = 1; date <= lastDate; date++) {
        const isToday = today.getFullYear() === year && 
                       today.getMonth() === month && 
                       today.getDate() === date
        
        const fullDate = getFullDate(year, month, date)
        
        currentWeek.push({
          date,
          isCurrentMonth: true,
          isToday,
          hasActivity: hasSpecialDate(fullDate),
          fullDate,
          specialDate: specialDates.value[fullDate] || null
        })
        
        if (currentWeek.length === 7) {
          weeks.push(currentWeek)
          currentWeek = []
        }
      }
      
      // Fill in next month's dates
      if (currentWeek.length > 0) {
        let nextDate = 1
        while (currentWeek.length < 7) {
          const fullDate = getFullDate(year, month + 1, nextDate)
          currentWeek.push({
            date: nextDate++,
            isCurrentMonth: false,
            isToday: false,
            hasActivity: hasSpecialDate(fullDate),
            fullDate,
            specialDate: specialDates.value[fullDate] || null
          })
        }
        weeks.push(currentWeek)
      }
      
      calendarWeeks.value = weeks
      console.log('Calendar generated:', weeks.length, 'weeks', weeks)
    }
    
    // Calendar navigation with 5-year range limit
    const minYear = 2020  // Allow going back 5 years from 2025
    const maxYear = new Date().getFullYear() + 1  // Allow navigation to the next year
    
    const prevMonth = () => {
      console.log('prevMonth clicked, current:', currentCalendarYear.value, currentCalendarMonth.value)
      if (currentCalendarMonth.value === 0) {
        // Prevent going before minYear
        if (currentCalendarYear.value > minYear) {
          currentCalendarMonth.value = 11
          currentCalendarYear.value--
        }
      } else {
        currentCalendarMonth.value--
      }
      generateCalendar()
    }
    
    const nextMonth = () => {
      console.log('nextMonth clicked, current:', currentCalendarYear.value, currentCalendarMonth.value)
      if (currentCalendarMonth.value === 11) {
        // Prevent going beyond maxYear
        if (currentCalendarYear.value < maxYear) {
          currentCalendarMonth.value = 0
          currentCalendarYear.value++
        }
      } else {
        currentCalendarMonth.value++
      }
      generateCalendar()
    }
    
    const selectDate = (day) => {
      if (day.specialDate) {
        selectedDateInfo.value = {
          ...day.specialDate,
          formattedDate: day.fullDate
        }
      } else if (day.isCurrentMonth) {
        selectedDateInfo.value = {
          type: 'none',
          title: '暂无安排',
          icon: 'fa-calendar-check',
          formattedDate: day.fullDate
        }
      } else {
        selectedDateInfo.value = null
      }
    }
    
    // Calculate days until exam (假设考研时间是每年12月底)
    const calculateDaysUntilExam = () => {
      const today = new Date()
      const currentYear = today.getFullYear()
      // 假设考研日期是下一年的12月25日
      let examDate = new Date(currentYear + 1, 11, 25) // 2025-12-25
      
      // 如果今年还没到12月25日,就用今年的
      const thisYearExam = new Date(currentYear, 11, 25)
      if (today < thisYearExam) {
        examDate = thisYearExam
      }
      
      const diffTime = examDate - today
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
      daysUntilExam.value = diffDays
    }
    
    // 获取个性化推荐资源（基于用户操作日志的AI推荐）
    const fetchPersonalizedRecommendations = async () => {
      if (!userInfo.value || !userInfo.value.id) {
        console.log('用户未登录，跳过个性化推荐')
        // 只有在没有现有数据时才清空
        if (personalizedResources.value.length === 0) {
          personalizedResources.value = []
        }
        return
      }
      
      personalizedLoading.value = true
      try {
        const response = await apiClient.get('/api/resources/personalized', {
          headers: {
            'X-User-Id': userInfo.value.id.toString()
          }
        })
        
        if (response.data.success) {
          personalizedResources.value = response.data.data || []
          console.log('个性化推荐加载成功:', personalizedResources.value.length, '个资源')
        } else {
          console.error('获取个性化推荐失败:', response.data.message)
          // 失败时不清空，保留已有数据
          // personalizedResources.value = [] // 已删除，保留已有数据
        }
      } catch (error) {
        console.error('获取个性化推荐异常:', error)
        // 失败时不清空，保留已有数据
        // personalizedResources.value = [] // 已删除，保留已有数据
      } finally {
        personalizedLoading.value = false
      }
    }

    // 在组件挂载时获取用户信息并验证页面状态
    onMounted(async () => {
      // 从路由 query 参数中读取页面参数，确保与路由同步
      const pageFromRoute = resolvePage(route.query.page)
      if (pageFromRoute !== currentPage.value) {
        currentPage.value = pageFromRoute
      }
      
      // 验证初始页面状态，如果无效则重置为首页
      if (!validPages.includes(currentPage.value)) {
        console.warn('初始页面状态无效，自动重置为首页')
        currentPage.value = 'home'
      } else if (currentPage.value === 'student-management' && !isInstructor.value) {
        // 即使页面状态有效，但如果是学生管理页面且用户没有权限，也重置为首页
        console.warn('没有权限访问学生管理页面，自动重置为首页')
        currentPage.value = 'home'
      }
      
      // 从本地存储获取用户信息
      // 支持从'user'或'userInfo'中获取用户信息
      let storedUserInfo = {}
      try {
        // 尝试从'user'键获取用户信息（模拟登录API保存的方式）
        const userStr = localStorage.getItem('user')
        if (userStr) {
          storedUserInfo = JSON.parse(userStr)
        } else {
          // 尝试从'userInfo'键获取用户信息（旧方式）
          const userInfoStr = localStorage.getItem('userInfo')
          if (userInfoStr) {
            storedUserInfo = JSON.parse(userInfoStr)
          }
        }
        
        // 将用户信息保存到响应式变量中
        if (Object.keys(storedUserInfo).length > 0) {
          userInfo.value = storedUserInfo
          // 设置用户角色，默认为'student'，统一转换为小写
          const role = storedUserInfo.role
          userRole.value = role ? role.toLowerCase() : 'student'
          
          // 用户角色更新后，再次验证页面权限
          if (currentPage.value === 'student-management' && !isInstructor.value) {
            console.warn('用户角色更新后，没有权限访问学生管理页面，重置为首页')
            currentPage.value = 'home'
          }
          
          // 加载未读消息数量
          await loadUnreadCount()
          // 启动定期刷新
          startUnreadCountRefresh()
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
      
      // 如果当前是学习资源页面，加载所有资源用于统计
      if (currentPage.value === 'learning-resources') {
        loadAllResourcesForStats().catch(err => {
          console.warn('加载所有资源用于统计失败:', err)
        })
      }
      
      // 为了调试，打印用户信息
      console.log('当前用户信息:', userInfo.value)
      console.log('当前用户角色:', userRole.value)
      
      // 如果当前页面是问答页面，则加载问题列表和统计数据
      if (currentPage.value === 'qa') {
        await loadQuestions()
        await fetchStatistics()
        await fetchTagStatistics()
      }
      
      // Home V2 Init
      if (currentPage.value === 'home') {
          startCarousel();
          fetchRecommendedResources();
          fetchPersonalizedRecommendations(); // 加载个性化推荐
          fetchHotDiscussions(); // 加载热门讨论
          fetchDailyQuestion(); // 加载每日挑战题目
          if (userInfo.value) {
             fetchReviewPlan();
             // Initialize score trend chart
             initScoreTrendChart();
          }
          // Initialize calendar
          generateCalendar();
          calculateDaysUntilExam();
          
      }
      
      // 使用nextTick确保DOM完全渲染后再初始化图表
      nextTick(() => {
        // 确保DOM元素存在后再初始化图表
        const qaChartElement = document.getElementById('qa-stats-chart');


      })
    })

    const switchPage = (page) => {
      if (validPages.includes(page)) {
        if (page === 'student-management' && !isInstructor.value) {
          console.warn('没有权限访问学生管理页面，默认跳转到首页')
          currentPage.value = 'home'
        } else {
          currentPage.value = page
        }
      } else {
        console.warn('无效的页面状态:', page, '，默认跳转到首页')
        currentPage.value = 'home'
      }

      // 如果不在 /model 路径，先跳转到 /model，并设置正确的 page 参数
      // currentPage 的 watch 会自动同步 URL，但为了确保立即生效，这里也处理一下
      if (route.path !== '/model') {
        router.push({
          path: '/model',
          query: {
            page: currentPage.value
          }
        })
      }
    }

    watch(
      () => route.query.page,
      (page) => {
        const normalizedPage = resolvePage(page)
        if (currentPage.value !== normalizedPage) {
          currentPage.value = normalizedPage
        }
      },
      { immediate: true } // 确保组件挂载时立即执行，处理从其他页面跳转过来的情况
    )
    
    // 监听路由路径变化，确保从详情页跳转回来时能正确同步
    watch(
      () => route.path,
      (path) => {
        // 当路径变为 /model 时，确保 currentPage 与 query.page 同步
        if (path === '/model') {
          const pageFromRoute = resolvePage(route.query.page)
          if (currentPage.value !== pageFromRoute) {
            currentPage.value = pageFromRoute
          }
        }
      },
      { immediate: true }
    )

    watch(
      currentPage,
      (page) => {
        // 只有在 /model 路径下才更新 query 参数
        if (route.path !== '/model') {
          // 如果不在 /model 路径，先跳转到 /model
          router.push({
            path: '/model',
            query: {
              page
            }
          })
          return
        }
        
        // 如果 query.page 已经和当前页面一致，不需要更新
        if (route.query.page === page) return
        
        // 更新 query 参数
        router.replace({
          path: '/model',
          query: { 
            ...route.query,
            page
          }
        })
      }
    )

    // 科目和章节映射
    const subjectMap = {
      'data-structure': '数据结构',
      'os': '操作系统',
      'network': '计算机网络',
      'architecture': '计算机组成原理',
      'algorithm': '算法设计与分析'
    }
    
    // 切换科目展开/收起
    const toggleSubject = (subject) => {
      const index = expandedSubjects.value.indexOf(subject)
      if (index > -1) {
        // 收起科目
        expandedSubjects.value.splice(index, 1)
        // 如果当前选中的学科是这个学科，清除章节和学科选择
        if (selectedSubject.value === subject) {
          selectedChapter.value = null
          selectedSubject.value = null
        }
      } else {
        // 展开科目
        expandedSubjects.value.push(subject)
        // 设置 selectedSubject 用于 UI 高亮，但清除章节选择，这样不会触发过滤
        selectedSubject.value = subject
        selectedChapter.value = null // 清除章节选择，点击学科时不进行过滤
      }
      showPublishSection.value = false // 选择学科时关闭发布区域
      // 不调用 loadResources()，因为清除 selectedChapter 后，应该显示所有资源
    }
    
    // 选择章节
    const selectChapter = async (subject, chapter) => {
      // 中文学科名称到学科代码的映射
      const subjectNameToCode = {
        '数据结构': 'data-structure',
        '操作系统': 'os',
        '计算机网络': 'network',
        '计算机组成原理': 'architecture',
        '算法设计与分析': 'algorithm',
        'C/C++程序设计': 'programming'
      }
      
      // 根据中文学科名称找到对应的学科代码
      selectedSubject.value = subjectNameToCode[subject] || null
      selectedChapter.value = chapter
      showPublishSection.value = false // 选择章节时关闭发布区域
      currentPageNum.value = 1 // 重置到第一页
      // 使用统一的loadResources函数，它会根据selectedChapter自动筛选
      await loadResourcesWithCache()
    }
    
    // 根据章节加载资源（已废弃，现在使用loadResources统一处理）
    const loadResourcesByChapter = async (subject, chapter) => {
      // 这个方法保留用于兼容，但实际使用loadResources
      currentPageNum.value = 1
      await loadResources()
    }
    
    // 获取章节资源数量
    const getChapterCount = (subject, chapter) => {
      if (!allResources.value || allResources.value.length === 0) return 0
      return allResources.value.filter(r => r.subject === subject && r.chapter === chapter).length
    }

    const selectSubject = (subject) => {
      selectedSubject.value = subject
      selectedChapter.value = null // 清除章节选择
    }

    const setFilter = (filter) => {
      console.log('[setFilter] 调用，filter:', filter, 'isInstructor:', isInstructor.value, 'userInfo:', userInfo.value)
      currentFilter.value = filter
      showPublishSection.value = false // 切换筛选时关闭发布区域
      if (filter === 'my' && isInstructor.value) {
        console.log('[setFilter] 进入"我的发布"分支，准备加载资源')
        loadMyResources() // "我的发布"需要加载我的资源
        myResourceSubFilter.value = 'published' // 默认显示已发布
        console.log('[setFilter] 已设置子筛选为:', myResourceSubFilter.value)
      } else {
        console.log('[setFilter] 进入其他筛选分支，filter:', filter)
        loadResourcesWithCache()  // 重新加载所有资源
      }
    }
    
    // 处理"我的发布"子筛选变化
    const handleMyResourceSubFilterChange = (filter) => {
      console.log('[handleMyResourceSubFilterChange] 子筛选变化:', filter, '当前值:', myResourceSubFilter.value)
      myResourceSubFilter.value = filter
      console.log('[handleMyResourceSubFilterChange] 子筛选已更新为:', myResourceSubFilter.value, '当前资源数:', myResources.value.length)
      // 过滤逻辑在 computed 中自动处理，这里只需要确保数据已加载
      if (myResources.value.length === 0 && !loadingMyResources.value) {
        console.log('[handleMyResourceSubFilterChange] 数据为空，开始加载')
        // 如果还没有加载数据，先加载
        loadMyResources()
      } else {
        console.log('[handleMyResourceSubFilterChange] 已有数据，资源总数:', myResources.value.length, '当前子筛选:', myResourceSubFilter.value)
      }
    }
    
    // "我的发布"相关状态
    const myResources = ref([])  // 存储"我的发布"列表
    const loadingMyResources = ref(false)
    
    // 加载我的发布
    const loadMyResources = async () => {
      console.log('[loadMyResources] 函数被调用')
      console.log('[loadMyResources] isInstructor:', isInstructor.value, 'userInfo:', userInfo.value)
      if (!isInstructor.value || !userInfo.value) {
        console.warn('[loadMyResources] 条件不满足，提前返回。isInstructor:', isInstructor.value, 'userInfo存在:', !!userInfo.value)
        return
      }
      
      console.log('[loadMyResources] 开始加载，userId:', userInfo.value.id)
      loadingMyResources.value = true
      try {
        // 我的资源接口（不使用缓存，因为需要实时数据）
        console.log('[loadMyResources] 发送请求到 /api/resources/my-resources')
        const response = await apiClient.get('/api/resources/my-resources', {
          headers: {
            'X-User-Id': userInfo.value.id
          }
          // 移除时间戳参数，但我的资源接口通常不需要缓存
        })
        
        console.log('[loadMyResources] 收到响应:', response.status, response.data)
        if (response.data.success) {
          const newMyResources = response.data.data || []
          console.log('[loadMyResources] 加载我的发布成功，共', newMyResources.length, '条资源')
          // 添加调试：检查资源状态
          if (newMyResources.length > 0) {
            console.log('[loadMyResources] 第一条资源的状态:', newMyResources[0].status, '完整数据:', JSON.stringify(newMyResources[0], null, 2))
            const statusCount = {
              PUBLISHED: newMyResources.filter(r => r.status === 'PUBLISHED').length,
              DRAFT: newMyResources.filter(r => r.status === 'DRAFT').length,
              other: newMyResources.filter(r => r.status !== 'PUBLISHED' && r.status !== 'DRAFT').length
            }
            console.log('[loadMyResources] 资源状态统计:', statusCount)
          }
          myResources.value = newMyResources
          
          // 资源加载完成后，自动为视频资源生成缩略图
          nextTick(() => {
            myResources.value.forEach(resource => {
              if (resource.type === 'video' && resource.url && resource.id && !videoThumbnails.value[resource.id]) {
                // 延迟生成，避免阻塞页面渲染
                setTimeout(() => {
                  generateVideoThumbnail(resource)
                }, 100)
              }
            })
          })
        } else {
          console.error('[loadMyResources] 加载我的发布失败:', response.data.message)
          myResources.value = []
        }
      } catch (error) {
        console.error('[loadMyResources] 加载我的发布异常:', error)
        console.error('[loadMyResources] 错误详情:', error.response?.data || error.message)
        myResources.value = []
      } finally {
        loadingMyResources.value = false
        console.log('[loadMyResources] 加载完成，loadingMyResources设置为false')
      }
    }

    const setQAFilter = (filter) => {
      qaFilter.value = filter
      // 立即重新加载问题列表
      if (currentPage.value === 'qa') {
        loadQuestions()
      }
    }

    // Home V2 Methods
    const setSlide = (index) => {
        currentSlide.value = index;
    }

    const startCarousel = () => {
        // Clear existing interval if any
        stopCarousel();
        carouselInterval.value = setInterval(() => {
            currentSlide.value = (currentSlide.value + 1) % 3;
        }, 5000);
    }

    const stopCarousel = () => {
        if (carouselInterval.value) {
            clearInterval(carouselInterval.value);
            carouselInterval.value = null;
        }
    }

    const fetchRecommendedResources = async () => {
        try {
            resourcesLoading.value = true;
            const res = await apiClient.get('/api/resources/recommended');
            if (res.data.success) {
                recommendedResources.value = res.data.data || [];
            }
        } catch (error) {
            console.error('Failed to fetch recommended resources', error);
        } finally {
            resourcesLoading.value = false;
        }
    }

    const fetchReviewPlan = async () => {
        if (!userInfo.value) return;
        try {
            const res = await apiClient.get('/api/mistakes/review-plan', {
                 headers: { 'X-User-Id': userInfo.value.id }
            });
            if (res.data.success) {
                recommendedReviews.value = res.data.data || [];
                // Auto switch to review tab if there are mistakes
                if (recommendedReviews.value.length > 0) {
                    recommendationTab.value = 'review';
                }
            }
        } catch (error) {
            console.error('Failed to fetch review plan', error);
        }
    }

    const startReview = (mistake) => {
        // Navigate or start review session
        // For now, just go to wrong questions page
        switchPage('wrong-questions');
    }

    // 获取热门讨论
    const fetchHotDiscussions = async () => {
      try {
        const response = await fetch('/api/qa/questions?type=hot&page=0&size=3')
        const data = await response.json()
        if (data.success) {
          hotDiscussions.value = data.data || []
        }
      } catch (error) {
        console.error('Failed to fetch hot discussions', error)
      }
    }

    // 获取随机题目（每日挑战）
    const fetchDailyQuestion = async () => {
      try {
        const response = await apiClient.get('/api/questions/random')
        if (response.data.success) {
          dailyQuestion.value = response.data.data
        }
      } catch (error) {
        console.error('Failed to fetch daily question', error)
      }
    }



    const performSearch = async () => {
      const query = searchQuery.value.trim()
      if (!query) {
        return
      }
      
      // 根据当前页面执行不同的搜索逻辑
      switch (currentPage.value) {
        case 'learning-resources':
          // 学习资源页面：同步搜索关键词到资源搜索框
          resourceSearchQuery.value = query
          currentPageNum.value = 1 // 重置到第一页
          break
          
        case 'qa':
          // 疑点解答页面：调用后端API搜索问题
          qaCurrentPage.value = 1 // 搜索时重置到第一页
          await searchQuestions(query)
          break
          
        // case 'learning-path': // LearningPath组件已删除
        //   // 学习路径页面：搜索学习路径相关内容
        //   console.log('搜索学习路径:', query)
        //   // TODO: 实现学习路径搜索功能
        //   break
          
        case 'exam-simulation':
          // 模拟考试页面：搜索考试题目
          console.log('搜索模拟考试:', query)
          // TODO: 实现模拟考试搜索功能
          break
          
        case 'wrong-questions':
          // 错题本页面：搜索错题
          console.log('搜索错题本:', query)
          // TODO: 实现错题本搜索功能
          break
          
        case 'home':
        default:
          // 首页：执行全局搜索或跳转到学习资源页面搜索
          resourceSearchQuery.value = query
          switchPage('learning-resources')
          break
      }
    }
    
    // 搜索疑点解答问题
    const searchQuestions = async (keyword) => {
      // 保存搜索关键词
      qaSearchKeyword.value = keyword ? keyword.trim() : ''
      
      if (!qaSearchKeyword.value) {
        // 如果关键词为空，重新加载所有问题
        qaCurrentPage.value = 1 // 重置到第一页
        await loadQuestions()
        return
      }
      
      qaLoading.value = true
      try {
        // 使用当前页码（后端从0开始，前端从1开始，所以需要减1）
        const page = qaCurrentPage.value - 1
        const size = qaPageSize.value
        
        const response = await apiClient.get('/api/qa/questions/search', {
          params: {
            keyword: qaSearchKeyword.value,
            page: page,
            size: size
          }
        })
        
        if (response.data.success) {
          qaQuestions.value = response.data.data || []
          // 更新分页信息
          qaTotalPages.value = response.data.totalPages || 1
          qaTotal.value = response.data.total || 0
          qaPageSize.value = response.data.size || 10
          
          // 如果当前页码大于总页数，重置到第一页
          if (qaCurrentPage.value > qaTotalPages.value && qaTotalPages.value > 0) {
            qaCurrentPage.value = 1
            // 重新搜索
            return searchQuestions(qaSearchKeyword.value)
          }
          
          console.log('搜索问题成功，找到', qaQuestions.value.length, '条结果')
        } else {
          console.error('搜索问题失败:', response.data.message)
          qaQuestions.value = []
          qaTotalPages.value = 1
          qaTotal.value = 0
        }
      } catch (error) {
        console.error('搜索问题错误:', error)
        qaQuestions.value = []
        qaTotalPages.value = 1
        qaTotal.value = 0
      } finally {
        qaLoading.value = false
      }
    }
    
    // 根据当前页面返回搜索框占位符文本
    const getSearchPlaceholder = () => {
      switch (currentPage.value) {
        case 'learning-resources':
          return '搜索学习资源、课程、知识点...'
        case 'qa':
          return '搜索问题、疑点、解答...'
        // case 'learning-path': // LearningPath组件已删除
        //   return '搜索学习路径、课程计划...'
        case 'exam-simulation':
          return '搜索考试题目、模拟试卷...'
        case 'wrong-questions':
          return '搜索错题、知识点...'
        case 'home':
        default:
          return '搜索题目、知识点、课程...'
      }
    }
    
    // 处理搜索输入框变化，当清空时恢复显示所有内容
    const handleSearchInput = () => {
      const query = searchQuery.value.trim()
      if (!query) {
        // 如果搜索关键词被清空，恢复显示所有内容
        switch (currentPage.value) {
          case 'learning-resources':
            resourceSearchQuery.value = ''
            break
          case 'qa':
            loadQuestions()
            break
          // 其他页面的清空逻辑可以在后续添加
        }
      }
    }

    // 加载学习资源（使用分页接口）
    const loadResources = async () => {
      resourcesLoading.value = true
      try {
        // 构建查询参数
        const params = {
          page: currentPageNum.value - 1, // 后端从0开始，前端从1开始
          size: pageSize.value
          // 移除时间戳参数，让后端Redis缓存生效
        }
        
        // 根据筛选条件添加参数
        const subjectMap = {
          'data-structure': '数据结构',
          'os': '操作系统',
          'network': '计算机网络',
          'architecture': '计算机组成原理',
          'algorithm': '算法设计与分析',
          'programming': 'C/C++程序设计'
        }
        
        // 定义不进行学科过滤的排序方式（仅在没有选择章节时生效）
        const noSubjectFilterSorts = ['newest', 'popular', 'easy-hard', 'hard-easy']
        
        // 如果选择了章节，无论排序方式如何，都按章节过滤
        if (selectedChapter.value && currentFilter.value !== 'my') {
          const subjectName = subjectMap[selectedSubject.value]
          if (subjectName) {
            params.subject = subjectName
          }
          params.chapter = selectedChapter.value
        } 
        // 如果没有选择章节，且排序方式不是"最新添加"、"热度排序"、"难度排序"，进行学科过滤
        else if (!selectedChapter.value && currentFilter.value !== 'my' && !noSubjectFilterSorts.includes(sortBy.value) && selectedSubject.value) {
          const subjectName = subjectMap[selectedSubject.value]
          if (subjectName) {
            params.subject = subjectName
          }
        }
        // 如果没有选择章节，且排序方式是"最新添加"、"热度排序"、"难度排序"，不进行学科过滤，显示所有资源
        
        // 添加类型筛选
        if (currentFilter.value !== 'all' && currentFilter.value !== 'my') {
          const typeMap = {
            'video': 'video',
            'document': 'document',
            'exercise': 'exercise',
            'test': 'exercise'
          }
          const type = typeMap[currentFilter.value]
          if (type) {
            params.type = type
          }
        }
        
        // 添加搜索关键词
        if (resourceSearchQuery.value && resourceSearchQuery.value.trim()) {
          params.keyword = resourceSearchQuery.value.trim()
        }
        
        // 添加排序参数
        if (sortBy.value === 'newest') {
          params.sortBy = 'createdAt'
          params.sortDir = 'desc'
        } else if (sortBy.value === 'popular') {
          params.sortBy = 'viewCount'
          params.sortDir = 'desc'
        } else if (sortBy.value === 'easy-hard') {
          // 难度从低到高
          params.sortBy = 'difficulty'
          params.sortDir = 'asc'
        } else if (sortBy.value === 'hard-easy') {
          // 难度从高到低
          params.sortBy = 'difficulty'
          params.sortDir = 'desc'
        } else {
          params.sortBy = 'createdAt'
          params.sortDir = 'desc'
        }
        
        // 调用分页接口（已移除时间戳，使用后端Redis缓存）
        const response = await apiClient.get('/api/resources/page', { params })
        
        if (response.data.success) {
          const pageData = response.data.data || {}
          resources.value = pageData.content || []
          totalResources.value = pageData.totalElements || 0
          totalPages.value = pageData.totalPages || 1
          console.log('加载资源成功，当前页:', currentPageNum.value, '共', totalResources.value, '条资源，', totalPages.value, '页', response.data.message?.includes('缓存') ? '(缓存)' : '')
          
          // 资源加载完成后，自动为视频资源生成缩略图（异步，不阻塞）
          nextTick(() => {
            resources.value.forEach(resource => {
              if (resource.type === 'video' && resource.url && resource.id && !videoThumbnails.value[resource.id]) {
                // 延迟生成，避免阻塞页面渲染
                setTimeout(() => {
                  generateVideoThumbnail(resource)
                }, 100)
              }
            })
          })
          
          // 返回数据以便缓存
          return {
            data: pageData,
            success: true
          }
        } else {
          console.error('加载资源失败:', response.data.message)
          // 只有在没有现有数据时才清空，避免覆盖已有数据
          if (resources.value.length === 0) {
            resources.value = []
            totalResources.value = 0
            totalPages.value = 1
          }
          return { success: false }
        }
        // 加载推荐资源（异步，不阻塞主流程）
        fetchRecommendedResources().catch(err => {
          console.warn('加载推荐资源失败:', err)
        })
      } catch (error) {
        console.error('加载资源失败:', error)
        // 只有在没有现有数据时才清空，避免覆盖已有数据
        if (resources.value.length === 0) {
          resources.value = []
          totalResources.value = 0
          totalPages.value = 1
        }
      } finally {
        resourcesLoading.value = false
      }
    }

    // 加载所有资源用于统计（不进行筛选和分页）
    const loadAllResourcesForStats = async () => {
      try {
        // 先获取第一页，了解总页数
        const firstPageResponse = await apiClient.get('/api/resources/page', { 
          params: {
            page: 0,
            size: 1000 // 每页1000条，减少请求次数
          }
        })
        
        if (firstPageResponse.data.success) {
          const pageData = firstPageResponse.data.data || {}
          const totalPages = pageData.totalPages || 1
          const allResourcesList = [...(pageData.content || [])]
          
          // 如果有多页，需要获取所有页
          if (totalPages > 1) {
            // 创建所有剩余页的请求
            const promises = []
            for (let page = 1; page < totalPages; page++) {
              promises.push(
                apiClient.get('/api/resources/page', {
                  params: {
                    page: page,
                    size: 1000
                  }
                }).then(res => {
                  if (res.data.success && res.data.data) {
                    return res.data.data.content || []
                  }
                  return []
                }).catch(err => {
                  console.warn(`加载第${page + 1}页资源失败:`, err)
                  return []
                })
              )
            }
            
            // 并发请求所有剩余页
            const results = await Promise.all(promises)
            results.forEach(pageResources => {
              allResourcesList.push(...pageResources)
            })
          }
          
          allResources.value = allResourcesList
          console.log('加载所有资源用于统计成功，共', allResources.value.length, '条')
        }
      } catch (error) {
        console.error('加载所有资源用于统计失败:', error)
        // 失败时使用当前 resources.value 作为后备（如果存在）
        if (resources.value.length > 0) {
          allResources.value = resources.value
        }
      }
    }

    // 资源发布相关状态
    const showPublishSection = ref(false) // 控制"发布新资源"区域的显示
    // publishMode 已废弃（历史上区分纯文本/文件资源），现在只有单一发布表单
    const publishMode = ref('file') // 保留兼容性：固定为 file
    const availableChapters = ref([]) // 当前科目可用的章节列表
    const loadingChapters = ref(false) // 正在加载章节列表
    const chaptersLoadError = ref('') // 章节加载错误信息
    const editingResourceId = ref(null) // 正在编辑的资源ID（null表示新建）
    // 资源发布内容改为纯文本 textarea，不再维护 textResourceEditorRef
    
    // 上传资源相关状态
    const showUploadDialog = ref(false)
    const selectedFile = ref(null)
    const uploading = ref(false)
    const uploadProgress = ref(0)
    const fileInput = ref(null)
    const uploadForm = ref({
      title: '',
      description: '',
      subject: '',
      chapter: '',
      type: '',
      difficulty: '',
      tags: '',
      status: 'PUBLISHED',
      duration: null,
      content: ''
    })
    const currentFileUrl = ref(null) // 当前编辑资源的文件URL（用于显示）

    // 处理上传资源按钮点击事件（保留兼容性，但实际使用新的发布区域）
    const handleUploadResource = () => {
      // 滚动到发布区域
      publishMode.value = 'file'
      nextTick(() => {
        const publishSection = document.querySelector('.resource-publish-section')
        if (publishSection) {
          publishSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
        }
      })
    }

    // 关闭上传对话框
    const closeUploadDialog = () => {
      showUploadDialog.value = false
      selectedFile.value = null
      uploadForm.value = {
        title: '',
        description: '',
        subject: '',
        type: '',
        difficulty: '',
        duration: null,
        tags: ''
      }
      uploadProgress.value = 0
      if (fileInput.value) {
        fileInput.value.value = ''
      }
    }

    // 处理文件选择
    const handleFileSelect = (event) => {
      selectedFile.value = event.target.files[0]
    }

    // 格式化文件大小
    const formatFileSize = (bytes) => {
      if (bytes === 0) return '0 Bytes'
      const k = 1024
      const sizes = ['Bytes', 'KB', 'MB', 'GB', 'TB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }

    // 处理资源上传（文件资源）
    const handleResourceUpload = async () => {
      // 如果是编辑模式且没有选择新文件，只更新元数据
      if (editingResourceId.value && !selectedFile.value) {
        try {
          const resourceData = {
            title: uploadForm.value.title,
            description: uploadForm.value.description || '',
            subject: uploadForm.value.subject,
            chapter: uploadForm.value.chapter || '',
            type: 'text',
            difficulty: uploadForm.value.difficulty,
            status: uploadForm.value.status || 'PUBLISHED',
            duration: uploadForm.value.duration || null,
            tags: uploadForm.value.tags ? uploadForm.value.tags.split(',').map(t => t.trim()) : [],
            content: uploadForm.value.content || ''
          }
          
          const response = await apiClient.put(`/api/resources/${editingResourceId.value}`, resourceData, {
            headers: {
              'X-User-Id': userInfo.value.id,
              'X-User-Role': userInfo.value.role
            }
          })
          
          if (response.data.success) {
            // 根据状态显示不同的提示信息
            if (uploadForm.value.status === 'DRAFT') {
              alert('保存成功，前往草稿箱查看')
            } else {
              alert('资源更新成功！')
            }
            resetFileForm()
            await loadResources()
            if (isInstructor.value) {
              await loadMyResources()
            }
            // 更新所有资源用于统计
            loadAllResourcesForStats().catch(err => {
              console.warn('更新所有资源用于统计失败:', err)
            })
            showPublishSection.value = false
          } else {
            alert('更新失败: ' + response.data.message)
          }
        } catch (error) {
          console.error('更新失败:', error)
          alert('更新失败: ' + (error.response?.data?.message || error.message))
        }
        return
      }
      
      uploading.value = true
      uploadProgress.value = 0
      
      try {
        // 1) 先上传文件（如果选择了文件）
        let uploadedUrl = null
        let uploadedFileName = null
        let uploadedFileSize = null
        
        const file = selectedFile.value
        if (file) {
          uploadedFileName = file.name
          uploadedFileSize = file.size
          
          const BIG_FILE_THRESHOLD = 5 * 1024 * 1024 // 5MB：大文件走 multipart
          
          if (file.size > BIG_FILE_THRESHOLD) {
            // 大文件：COS multipart（init/part/complete）
            const initRes = await apiClient.post('/api/upload/multipart/init', null, {
              params: {
                fileName: file.name,
                contentType: file.type || ''
              }
            })
            if (!initRes.data.success) throw new Error(initRes.data.message || '初始化分片上传失败')
            
            const { uploadId, cosKey } = initRes.data.data || initRes.data
            
            const chunkSize = 5 * 1024 * 1024 // 5MB
            const totalParts = Math.ceil(file.size / chunkSize)
            const parts = []
            
            for (let partNumber = 1; partNumber <= totalParts; partNumber++) {
              const start = (partNumber - 1) * chunkSize
              const end = Math.min(file.size, start + chunkSize)
              const blob = file.slice(start, end)
              
              const partForm = new FormData()
              partForm.append('cosKey', cosKey)
              partForm.append('uploadId', uploadId)
              partForm.append('partNumber', partNumber)
              partForm.append('file', blob, file.name)
              
              const partRes = await apiClient.post('/api/upload/multipart/part', partForm, {
                headers: { 'Content-Type': 'multipart/form-data' }
              })
              if (!partRes.data.success) throw new Error(partRes.data.message || `分片${partNumber}上传失败`)
              
              // 记录 ETag，用于 complete（不依赖Redis）
              const etag = partRes.data.etag || partRes.data.data?.etag
              if (!etag) throw new Error(`分片${partNumber}缺少etag`)
              parts.push({ partNumber, etag })
              
              uploadProgress.value = Math.round((partNumber * 100) / totalParts)
            }
            
            const completeRes = await apiClient.post('/api/upload/multipart/complete', { parts }, {
              params: { cosKey, uploadId },
              headers: { 'Content-Type': 'application/json' }
            })
            if (!completeRes.data.success) throw new Error(completeRes.data.message || '合并失败')
            uploadedUrl = completeRes.data.url || completeRes.data.data?.url
          } else {
            // 小文件：直传 COS（不分片）
            const fd = new FormData()
            fd.append('file', file)
            const upRes = await apiClient.post('/api/upload/file', fd, {
              headers: { 'Content-Type': 'multipart/form-data' },
              timeout: 60000  // 60秒超时，文件上传可能需要较长时间
            })
            if (!upRes.data.success) throw new Error(upRes.data.message || '上传失败')
            uploadedUrl = upRes.data.url
          }
        }
        
        // 2) 保存资源（纯文本/文件资源统一走 /api/resources 或 PUT /api/resources/{id}）
          const noFileTextType = 'text'
          const resourceData = {
          title: uploadForm.value.title,
          description: uploadForm.value.description || '',
          subject: uploadForm.value.subject,
          chapter: uploadForm.value.chapter || '',
            type: uploadedUrl ? uploadForm.value.type : noFileTextType,
          difficulty: uploadForm.value.difficulty,
          status: uploadForm.value.status || 'PUBLISHED',
          duration: uploadForm.value.duration || null,
          tags: uploadForm.value.tags ? uploadForm.value.tags.split(',').map(t => t.trim()).filter(Boolean) : [],
          content: uploadForm.value.content || '',
          resourceMode: uploadedUrl ? 'FILE' : 'TEXT',
          url: uploadedUrl,
          fileName: uploadedFileName,
          fileSize: uploadedFileSize
        }
        
        let saveRes
        if (editingResourceId.value) {
          saveRes = await apiClient.put(`/api/resources/${editingResourceId.value}`, resourceData, {
            headers: { 'X-User-Id': userInfo.value.id, 'X-User-Role': userInfo.value.role },
            timeout: 60000  // 60秒超时，资源发布可能需要较长时间处理
          })
        } else {
          saveRes = await apiClient.post('/api/resources', resourceData, {
            headers: { 'X-User-Id': userInfo.value.id },
            timeout: 60000  // 60秒超时，资源发布可能需要较长时间处理
          })
        }
        
        if (!saveRes.data.success) throw new Error(saveRes.data.message || '保存资源失败')
        
        if (uploadForm.value.status === 'DRAFT') {
          alert('保存成功，前往草稿箱查看')
        } else {
          alert('发布成功！')
        }
        
        resetFileForm()
        await loadResources()
        if (isInstructor.value) await loadMyResources()
        // 更新所有资源用于统计
        loadAllResourcesForStats().catch(err => {
          console.warn('更新所有资源用于统计失败:', err)
        })
        showPublishSection.value = false
      } catch (error) {
        console.error('发布失败:', error)
        alert('发布失败: ' + (error.response?.data?.message || error.message))
      } finally {
        uploading.value = false
        uploadProgress.value = 0
      }
    }
    
    // 处理文件资源发布（新表单）
    const handlePublishFileResource = async () => {
      await handleResourceUpload()
    }
    
    // 加载指定科目的章节列表
    const loadChaptersForSubject = async (subject) => {
      // 清除之前的章节选择（单一表单）
      uploadForm.value.chapter = ''
      
      if (!subject) {
        availableChapters.value = []
        loadingChapters.value = false
        chaptersLoadError.value = ''
        return
      }
      
      loadingChapters.value = true
      chaptersLoadError.value = ''
      availableChapters.value = []
      
      try {
        console.log('开始加载章节，科目:', subject)
        console.log('API URL:', `/api/resources/chapters/${encodeURIComponent(subject)}`)
        
        const response = await apiClient.get(`/api/resources/chapters/${encodeURIComponent(subject)}`, {
          timeout: 10000  // 10秒超时
        })
        
        console.log('章节API响应状态:', response.status)
        console.log('章节API响应数据:', response.data)
        
        if (response.data && response.data.success) {
          availableChapters.value = response.data.data || []
          console.log('加载章节成功:', subject, '章节数量:', availableChapters.value.length, availableChapters.value)
          if (availableChapters.value.length === 0) {
            chaptersLoadError.value = '该科目暂无章节数据，请联系管理员添加'
          } else {
            chaptersLoadError.value = ''  // 清除错误信息
          }
        } else {
          const errorMsg = response.data?.message || '未知错误'
          console.error('加载章节失败 - 响应数据:', response.data)
          chaptersLoadError.value = `加载失败: ${errorMsg}`
          availableChapters.value = []
        }
      } catch (error) {
        console.error('加载章节异常 - 完整错误信息:', error)
        console.error('错误响应:', error.response)
        console.error('错误状态码:', error.response?.status)
        console.error('错误数据:', error.response?.data)
        
        let errorMsg = '网络错误，请检查后端服务是否正常运行'
        if (error.response) {
          // 服务器返回了响应
          errorMsg = error.response.data?.message || `服务器错误 (${error.response.status})`
        } else if (error.request) {
          // 请求已发出但没有收到响应
          errorMsg = '无法连接到服务器，请检查后端服务是否启动（端口 8080）'
        } else {
          // 请求配置出错
          errorMsg = error.message || '请求配置错误'
        }
        
        chaptersLoadError.value = `加载失败: ${errorMsg}`
        availableChapters.value = []
        
        // 如果是 401 错误，可能是权限问题，但不应该退出登录（因为这是公开接口）
        if (error.response?.status === 401) {
          console.warn('章节接口返回401，但这是公开接口，可能是配置问题')
          chaptersLoadError.value = '权限错误：章节接口应该是公开的，请联系管理员检查配置'
        }
      } finally {
        loadingChapters.value = false
        console.log('章节加载完成，最终状态:', {
          loading: loadingChapters.value,
          chapters: availableChapters.value.length,
          error: chaptersLoadError.value
        })
      }
    }
    
    // resetTextForm 已废弃：不再有“纯文本资源独立窗口”
    
    // 重置文件资源表单
    const resetFileForm = () => {
      uploadForm.value = {
        title: '',
        description: '',
        subject: '',
        chapter: '',
        type: '',
        difficulty: '',
        tags: '',
        status: 'PUBLISHED',
        duration: null,
        content: ''
      }
      selectedFile.value = null
      uploadProgress.value = 0
      editingResourceId.value = null // 清除编辑ID
      currentFileUrl.value = null // 清除当前文件URL
      showPublishSection.value = false // 关闭发布区域
      if (fileInput.value) {
        fileInput.value.value = ''
      }
      availableChapters.value = []
    }
    
    // 监听科目变化，自动加载章节（使用 watch 作为备用方案）
    watch(() => uploadForm.value.subject, (newSubject) => {
      if (newSubject) {
        loadChaptersForSubject(newSubject)
      }
    })
    
    // 触发文件选择
    const triggerFileInput = () => {
      if (fileInput.value) {
        fileInput.value.click()
      }
    }
    
    // 清除选中的文件
    const clearSelectedFile = () => {
      selectedFile.value = null
      if (fileInput.value) {
        fileInput.value.value = ''
      }
    }
    

    // 获取文件URL
    const getResourceFileUrl = (url) => {
      if (!url) return '#'
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
      }
      if (url.startsWith('/api/files/')) {
        return url
      }
      return `/api/files/${url}`
    }

    // 获取过滤后的资源
    const filteredResources = computed(() => {
      // 根据筛选条件选择数据源
      let sourceResources = []
      if (currentFilter.value === 'my' && isInstructor.value) {
        // "我的发布"模式：使用 myResources
        sourceResources = myResources.value
      } else {
        // 其他模式：使用 resources
        sourceResources = resources.value
      }
      
      let filtered = sourceResources

      // 搜索过滤
      if (resourceSearchQuery.value && resourceSearchQuery.value.trim()) {
        const query = resourceSearchQuery.value.toLowerCase().trim()
        filtered = filtered.filter(r => {
          const titleMatch = r.title?.toLowerCase().includes(query)
          const descMatch = r.description?.toLowerCase().includes(query)
          const tagMatch = r.tags?.some(tag => tag.toLowerCase().includes(query))
          const subjectMatch = r.subject?.toLowerCase().includes(query)
          return titleMatch || descMatch || tagMatch || subjectMatch
        })
      }

      // "我的发布"模式下的子筛选：已发布或草稿箱
      if (currentFilter.value === 'my' && isInstructor.value) {
        console.log('[filteredResources] 开始过滤我的发布，子筛选:', myResourceSubFilter.value, '资源总数:', filtered.length)
        if (myResourceSubFilter.value === 'published') {
          // 只显示已发布的资源
          const beforeCount = filtered.length
          filtered = filtered.filter(r => {
            const match = r.status === 'PUBLISHED'
            if (!match && beforeCount <= 10) {
              console.log('[filteredResources] 过滤掉资源:', r.id, r.title, '状态:', r.status)
            }
            return match
          })
          console.log('[filteredResources] 已发布过滤：从', beforeCount, '条过滤到', filtered.length, '条')
        } else if (myResourceSubFilter.value === 'draft') {
          // 只显示草稿资源
          const beforeCount = filtered.length
          filtered = filtered.filter(r => {
            const match = r.status === 'DRAFT'
            if (!match && beforeCount <= 10) {
              console.log('[filteredResources] 过滤掉资源:', r.id, r.title, '状态:', r.status)
            }
            return match
          })
          console.log('[filteredResources] 草稿过滤：从', beforeCount, '条过滤到', filtered.length, '条')
        } else {
          console.warn('[filteredResources] 未知的子筛选值:', myResourceSubFilter.value)
        }
      }

      // 按学科过滤（在"我的发布"模式和"最新添加"排序时跳过学科过滤）
      if (currentFilter.value !== 'my' && sortBy.value !== 'newest') {
        const subjectMap = {
          'data-structure': '数据结构',
          'os': '操作系统',
          'network': '计算机网络',
          'architecture': '计算机组成原理',
          'algorithm': '算法设计与分析',  // 修复：后端返回的是"算法设计与分析"，不是"算法"
          'programming': 'C/C++程序设计'
        }
        const subjectName = subjectMap[selectedSubject.value]
        if (subjectName) {
          filtered = filtered.filter(r => r.subject === subjectName)
        }
      }

      // 按类型过滤（排除"我的发布"筛选）
      if (currentFilter.value !== 'all' && currentFilter.value !== 'my') {
        const typeMap = {
          'video': 'video',
          'document': 'document',
          'exercise': 'exercise',
          'test': 'exercise' // 模拟试题也归类为exercise
        }
        const type = typeMap[currentFilter.value]
        if (type) {
          filtered = filtered.filter(r => r.type === type)
        }
      }

      // 排序
      if (sortBy.value === 'newest') {
        filtered = [...filtered].sort((a, b) => {
          // 优先按创建时间排序，如果没有则按ID
          if (a.createdAt && b.createdAt) {
            return new Date(b.createdAt) - new Date(a.createdAt)
          }
          return (b.id || 0) - (a.id || 0)
        })
      } else if (sortBy.value === 'popular') {
        filtered = [...filtered].sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
      } else if (sortBy.value === 'easy-hard') {
        const difficultyOrder = { '初级': 1, '中级': 2, '高级': 3 }
        filtered = [...filtered].sort((a, b) => 
          (difficultyOrder[a.difficulty] || 0) - (difficultyOrder[b.difficulty] || 0)
        )
      } else if (sortBy.value === 'hard-easy') {
        const difficultyOrder = { '初级': 1, '中级': 2, '高级': 3 }
        filtered = [...filtered].sort((a, b) => 
          (difficultyOrder[b.difficulty] || 0) - (difficultyOrder[a.difficulty] || 0)
        )
      }

      return filtered
    })

    // 资源搜索相关
    const resourceSearchQuery = ref('')
    const currentPageNum = ref(1)
    const pageSize = ref(20) // 每页最多展示20条资源（与后端默认值一致）
    const totalResources = ref(0) // 总资源数（从后端获取）
    const totalPages = ref(1) // 总页数（从后端获取）
    
    // 防抖函数
    const debounce = (func, wait) => {
      let timeout
      return function executedFunction(...args) {
        const later = () => {
          clearTimeout(timeout)
          func(...args)
        }
        clearTimeout(timeout)
        timeout = setTimeout(later, wait)
      }
    }
    
    // 请求去重：存储正在进行的请求
    const pendingLoadRequests = new Map()
    
    // 前端内存缓存（5分钟过期）
    const resourceCache = new Map()
    const CACHE_TTL = 5 * 60 * 1000 // 5分钟
    
    // 带缓存的加载资源函数
    const loadResourcesWithCache = async () => {
      // 生成缓存key（包含所有查询参数）
      const cacheKey = `${currentPageNum.value}-${selectedSubject.value}-${selectedChapter.value}-${currentFilter.value}-${sortBy.value}-${resourceSearchQuery.value}`
      
      // 检查内存缓存
      const cached = resourceCache.get(cacheKey)
      if (cached && Date.now() - cached.timestamp < CACHE_TTL) {
        // 验证缓存数据有效性
        if (cached.data && (cached.data.content || cached.data.totalElements !== undefined)) {
          console.log('从内存缓存加载资源，缓存key:', cacheKey)
          resources.value = cached.data.content || []
          totalResources.value = cached.data.totalElements || 0
          totalPages.value = cached.data.totalPages || 1
          resourcesLoading.value = false
          
          // 即使使用缓存，也要加载推荐资源（异步，不阻塞）
          fetchRecommendedResources().catch(err => {
            console.warn('加载推荐资源失败:', err)
          })
          
          return Promise.resolve()
        } else {
          // 缓存数据无效，清除缓存并继续加载
          console.warn('缓存数据无效，清除缓存并重新加载')
          resourceCache.delete(cacheKey)
        }
      }
      
      // 如果已有相同请求在进行，返回该请求的Promise
      if (pendingLoadRequests.has(cacheKey)) {
        console.log('请求已在进行中，等待结果...')
        return pendingLoadRequests.get(cacheKey)
      }
      
      // 创建新请求
      const requestPromise = loadResources().then((result) => {
        // 请求成功后，缓存结果
        if (result && result.success && result.data) {
          resourceCache.set(cacheKey, {
            data: result.data,
            timestamp: Date.now()
          })
          
          // 限制缓存大小，避免内存泄漏（最多保留50个缓存项）
          if (resourceCache.size > 50) {
            const firstKey = resourceCache.keys().next().value
            resourceCache.delete(firstKey)
            console.log('缓存已满，删除最旧的缓存项')
          }
        } else if (resources.value.length > 0 || totalResources.value === 0) {
          // 如果loadResources没有返回数据，使用当前状态缓存
          resourceCache.set(cacheKey, {
            data: {
              content: resources.value,
              totalElements: totalResources.value,
              totalPages: totalPages.value
            },
            timestamp: Date.now()
          })
        }
        return result
      }).catch((error) => {
        console.error('后台更新资源失败:', error)
        // 失败时不覆盖已有数据，返回失败标记
        return { success: false }
      }).finally(() => {
        pendingLoadRequests.delete(cacheKey)
      })
      
      pendingLoadRequests.set(cacheKey, requestPromise)
      return requestPromise
    }
    
    // 处理资源搜索（添加防抖）
    const handleResourceSearch = debounce(() => {
      currentPageNum.value = 1 // 搜索时重置到第一页
      loadResourcesWithCache() // 重新加载数据
    }, 500) // 500ms防抖
    
    // 分页后的资源列表
    const paginatedResources = computed(() => {
      // 在"我的发布"模式下，使用过滤后的资源（包括状态过滤），并实现前端分页
      if (currentFilter.value === 'my' && isInstructor.value) {
        const filtered = filteredResources.value
        const start = (currentPageNum.value - 1) * pageSize.value
        const end = start + pageSize.value
        return filtered.slice(start, end)
      }
      // 其他模式：直接返回resources，因为后端已经分页了
      return resources.value
    })
    
    // 计算总资源数和总页数（在"我的发布"模式下使用过滤后的数量）
    const computedTotalResources = computed(() => {
      if (currentFilter.value === 'my' && isInstructor.value) {
        // "我的发布"模式：使用过滤后的资源数量
        return filteredResources.value.length
      }
      // 其他模式：使用后端返回的总数
      return totalResources.value
    })
    
    const computedTotalPages = computed(() => {
      if (currentFilter.value === 'my' && isInstructor.value) {
        // "我的发布"模式：根据过滤后的资源数量和每页大小计算
        const filteredCount = filteredResources.value.length
        return Math.max(1, Math.ceil(filteredCount / pageSize.value))
      }
      // 其他模式：使用后端返回的总页数
      return totalPages.value
    })
    
    // 跳转到指定页
    const goToPage = (page) => {
      // 在"我的发布"模式下，使用计算后的总页数
      const maxPage = currentFilter.value === 'my' && isInstructor.value 
        ? computedTotalPages.value 
        : totalPages.value
      
      if (page >= 1 && page <= maxPage) {
        currentPageNum.value = page
        // 在"我的发布"模式下，不需要重新加载数据（前端过滤）
        if (currentFilter.value === 'my' && isInstructor.value) {
          // 前端过滤模式，只需要滚动到顶部
          window.scrollTo({ top: 0, behavior: 'smooth' })
        } else {
          // 其他模式：重新加载数据
          loadResources()
          // 滚动到顶部
          window.scrollTo({ top: 0, behavior: 'smooth' })
        }
      }
    }
    
    // 获取资源类型图标
    const getResourceTypeIcon = (resource) => {
      // 如果传入的是对象，获取其类型
      const type = typeof resource === 'string' ? resource : (resource?.type || 'other')
      const resourceMode = typeof resource === 'object' ? resource?.resourceMode : null
      
      // 文本资源使用特殊图标
      if (resourceMode === 'TEXT' || type === 'text') {
        return 'fas fa-file-alt'
      }
      
      const iconMap = {
        'video': 'fas fa-play-circle',
        'document': 'fas fa-file-alt',
        'exercise': 'fas fa-list-ul',
        'image': 'fas fa-image',
        'text': 'fas fa-file-alt',
        'other': 'fas fa-file'
      }
      return iconMap[type] || 'fas fa-file'
    }
    
    // 获取文本资源预览（前200字）
    const getTextPreview = (content) => {
      if (!content) return ''
      // 移除HTML标签，获取纯文本
      const text = content.replace(/<[^>]*>/g, '')
      // 截取前200字
      const preview = text.length > 200 ? text.substring(0, 200) + '...' : text
      return preview
    }
    
    // 检查用户是否有权限管理资源
    const canManageResource = (resource) => {
      if (!isInstructor.value) return false
      if (!userInfo.value) return false
      
      // 管理员可以管理所有资源
      if (userRole.value?.toLowerCase() === 'admin') {
        return true
      }
      
      // 教师只能管理自己发布的资源
      const userId = userInfo.value.id
      // 优先使用 createdById（后端返回的字段），如果没有则尝试从 createdBy 对象获取
      const createdById = resource.createdById || 
                         (resource.createdBy && (typeof resource.createdBy === 'object' ? resource.createdBy.id : resource.createdBy))
      
      if (!createdById) return false
      
      return userId === createdById
    }
    
    // 导航到指定页面
    const navigateTo = (page) => {
      currentPage.value = page
      // 滚动到顶部
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }
    
    // 根据科目返回图标颜色类
    const getIconColorClass = (subject) => {
      const colorMap = {
        '数据结构': 'purple-bg',
        '操作系统': 'orange-bg',
        '计算机网络': 'green-bg',
        '计算机组成原理': 'blue-bg',
        '算法设计与分析': 'purple-bg'
      }
      return colorMap[subject] || 'purple-bg'
    }
    
    // 获取用户统计数据
    const fetchUserStats = async () => {
      if (!userInfo.value) return
      
      try {
        // 获取考试统计
        const examStatsResponse = await apiClient.get('/api/exam/stats', {
          headers: {
            'X-User-Id': userInfo.value.id
          }
        })
        
        // 获取错题统计
        const mistakeStatsResponse = await apiClient.get('/api/mistakes/stats', {
          headers: {
            'X-User-Id': userInfo.value.id
          }
        })
        
        if (examStatsResponse.data.success && mistakeStatsResponse.data.success) {
          const examStats = examStatsResponse.data.data
          const mistakeStats = mistakeStatsResponse.data.data
          
          // 计算学习天数（从注册日期到现在）
          let studyDays = 0
          if (userInfo.value.createdAt) {
            const registrationDate = new Date(userInfo.value.createdAt)
            const today = new Date()
            const diffTime = Math.abs(today - registrationDate)
            studyDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
          }
          
          userStats.value = {
            totalExams: examStats.totalExams || 0,
            studyDays: studyDays,
            mistakeCount: mistakeStats.totalMistakes || 0
          }
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
        // 保持默认值
        userStats.value = { totalExams: 0, mistakeCount: 0, studyDays: 0 }
      }
    }
    
    // 计算环形进度条偏移（满分100）
    const getProgressOffset = (score) => {
      const radius = 52
      const circumference = 2 * Math.PI * radius
      const progress = (score || 0) / 100
      return circumference * (1 - progress)
    }
    
    // 编辑资源
    const editResource = (resource) => {
      // 保存正在编辑的资源ID
      editingResourceId.value = resource.id

      // 统一表单（无“纯文本/文件”双窗口）
      publishMode.value = 'file'
      uploadForm.value = {
        title: resource.title,
        description: resource.description || '',
        subject: resource.subject,
        chapter: resource.chapter || '',
        type: resource.type || '',
        difficulty: resource.difficulty || '',
        tags: resource.tags ? resource.tags.join(',') : '',
        status: resource.status || 'PUBLISHED',
        duration: resource.duration || null,
        content: resource.content || ''
      }
      currentFileUrl.value = resource.url || null
      selectedFile.value = null

      showPublishSection.value = true
      nextTick(() => {
        const publishSection = document.querySelector('.resource-publish-section')
        if (publishSection) {
          publishSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
        }
      })
    }
    
    // 删除资源
    const deleteResource = async (resourceId) => {
      if (!confirm('确定要删除这个资源吗？此操作不可恢复。')) {
        return
      }
      
      try {
        const response = await apiClient.delete(`/api/resources/${resourceId}`)
        if (response.data.success) {
          alert('资源删除成功')
          await loadResources()
          // 如果当前在"我的发布"模式，也重新加载我的发布
          if (currentFilter.value === 'my' && isInstructor.value) {
            await loadMyResources()
          }
          // 更新所有资源用于统计
          loadAllResourcesForStats().catch(err => {
            console.warn('更新所有资源用于统计失败:', err)
          })
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除失败:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 获取视频缩略图（优先使用已生成的缩略图或后端提供的缩略图）
    const getVideoThumbnail = (resource) => {
      // 如果传入的是字符串（兼容旧代码），转换为对象
      if (typeof resource === 'string') {
        resource = { url: resource, id: null }
      }
      
      if (!resource || !resource.url) {
        return getDefaultVideoPlaceholder()
      }
      
      // 优先使用已生成的缩略图
      if (resource.id && videoThumbnails.value[resource.id]) {
        return videoThumbnails.value[resource.id]
      }
      
      // 如果后端提供了缩略图 URL，使用它
      if (resource.thumbnailUrl) {
        return getResourceFileUrl(resource.thumbnailUrl)
      }
      
      // 返回美观的渐变占位图（不再是黑色）
      return getDefaultVideoPlaceholder()
    }
    
    // 获取默认的视频占位图（美观的渐变设计）
    const getDefaultVideoPlaceholder = () => {
      return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjI0MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48ZGVmcz48bGluZWFyR3JhZGllbnQgaWQ9ImciIHgxPSIwJSIgeTE9IjAlIiB4Mj0iMTAwJSIgeTI9IjEwMCUiPjxzdG9wIG9mZnNldD0iMCUiIHN0b3AtY29sb3I9IiM2NjdlZWEiLz48c3RvcCBvZmZzZXQ9IjEwMCUiIHN0b3AtY29sb3I9IiM3NjRiYTIiLz48L2xpbmVhckdyYWRpZW50PjwvZGVmcz48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjI0MCIgZmlsbD0idXJsKCNnKSIvPjxjaXJjbGUgY3g9IjIwMCIgY3k9IjEyMCIgcj0iNDAiIGZpbGw9InJnYmEoMjU1LDI1NSwyNTUsMC45KSIvPjxwYXRoIGQ9Ik0xODUgMTIwIEwxOTUgMTEwIEwyMDUgMTIwIEwxOTUgMTMwIFoiIGZpbGw9IiM2NjdlZWEiLz48dGV4dCB4PSIyMDAiIHk9IjE4MCIgZm9udC1zaXplPSIxOCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZm9udC1mYW1pbHk9IkFyaWFsLCBzYW5zLXNlcmlmIiBmb250LXdlaWdodD0iNTAwIj7kuIrkvKA8L3RleHQ+PC9zdmc+'
    }
    
    // 生成视频缩略图（动态从视频第一帧提取）
    const generateVideoThumbnail = (resource) => {
      // 如果已经生成过或没有资源ID/URL，直接返回
      if (!resource || !resource.url || !resource.id) {
        return
      }
      
      if (videoThumbnails.value[resource.id]) {
        return // 已经生成过
      }
      
      const videoUrl = getResourceFileUrl(resource.url)
      console.log('尝试生成视频缩略图:', {
        resourceId: resource.id,
        originalUrl: resource.url,
        videoUrl: videoUrl,
        resourceType: resource.type
      })
      
      // 创建隐藏的 video 元素来生成缩略图
      const video = document.createElement('video')
      video.preload = 'metadata'
      // 先不设置 crossOrigin，如果失败再尝试（腾讯云 COS 如果配置了 CORS 可以支持）
      video.muted = true // 静音以避免自动播放限制
      video.playsInline = true
      
      let retryCount = 0
      let hasRetried = false
      
      // 视频加载错误处理（添加详细错误信息）
      const handleVideoError = (e) => {
        const videoElement = e.target
        const error = videoElement.error
        
        let errorMessage = '未知错误'
        if (error) {
          switch (error.code) {
            case error.MEDIA_ERR_ABORTED:
              errorMessage = '视频加载被中止'
              break
            case error.MEDIA_ERR_NETWORK:
              errorMessage = '网络错误，无法加载视频'
              break
            case error.MEDIA_ERR_DECODE:
              errorMessage = '视频解码失败，格式可能不支持'
              break
            case error.MEDIA_ERR_SRC_NOT_SUPPORTED:
              errorMessage = '视频格式不支持或源文件不存在'
              break
            default:
              errorMessage = `错误代码: ${error.code}`
          }
        }
        
        console.warn('视频加载失败:', {
          resourceId: resource.id,
          videoUrl: videoUrl,
          error: errorMessage,
          errorCode: error?.code,
          networkState: videoElement.networkState,
          readyState: videoElement.readyState,
          retryCount: retryCount,
          crossOrigin: video.crossOrigin
        })
        
        // 重试策略：先尝试不使用 CORS，如果失败再尝试使用 CORS（腾讯云 COS 需要配置 CORS）
        if (!hasRetried && video.crossOrigin === null) {
          console.log('尝试使用 CORS 重新加载视频（腾讯云 COS 需要配置 CORS）')
          hasRetried = true
          retryCount++
          // 移除旧的事件监听器，添加新的
          video.removeEventListener('error', handleVideoError)
          video.crossOrigin = 'anonymous'
          video.src = videoUrl
          video.addEventListener('error', handleVideoError, { once: true })
          video.load()
          return
        }
        
        // 如果还是失败，使用占位图
        console.warn('视频加载最终失败，使用占位图')
        videoThumbnails.value[resource.id] = getDefaultVideoPlaceholder()
        // 清理 video 元素
        video.removeEventListener('error', handleVideoError)
        video.removeEventListener('loadedmetadata', handleLoadedMetadata)
        video.removeEventListener('seeked', handleSeeked)
        video.src = ''
        video.load()
      }
      
      // 视频元数据加载完成
      const handleLoadedMetadata = () => {
        try {
          // 跳转到第一帧（0.1秒位置，避免某些视频第一帧是黑屏）
          const seekTime = Math.min(0.1, video.duration / 10)
          video.currentTime = seekTime
        } catch (e) {
          console.warn('设置视频时间失败:', e)
          // 如果设置失败，尝试使用 0
          try {
            video.currentTime = 0
          } catch (e2) {
            console.error('无法设置视频时间:', e2)
            videoThumbnails.value[resource.id] = getDefaultVideoPlaceholder()
            return
          }
        }
      }
      
      // 视频跳转到指定时间后，捕获帧
      const handleSeeked = () => {
        try {
          const canvas = document.createElement('canvas')
          // 使用视频的实际尺寸，但限制最大尺寸以提高性能
          const maxWidth = 400
          const maxHeight = 240
          
          let width = video.videoWidth || maxWidth
          let height = video.videoHeight || maxHeight
          
          // 按比例缩放
          if (width > maxWidth || height > maxHeight) {
            const ratio = Math.min(maxWidth / width, maxHeight / height)
            width = width * ratio
            height = height * ratio
          }
          
          canvas.width = width
          canvas.height = height
          
          const ctx = canvas.getContext('2d')
          ctx.drawImage(video, 0, 0, width, height)
          
          // 将 canvas 转换为 base64 图片
          const thumbnailUrl = canvas.toDataURL('image/jpeg', 0.85)
          videoThumbnails.value[resource.id] = thumbnailUrl
          
          console.log('视频缩略图生成成功:', resource.id)
          
          // 清理 video 元素
          video.src = ''
          video.load()
        } catch (e) {
          console.error('生成视频缩略图失败:', e)
          // 生成失败时，使用占位图
          videoThumbnails.value[resource.id] = getDefaultVideoPlaceholder()
        }
      }
      
      // 添加事件监听器
      video.addEventListener('error', handleVideoError, { once: true })
      video.addEventListener('loadedmetadata', handleLoadedMetadata, { once: true })
      video.addEventListener('seeked', handleSeeked, { once: true })
      
      // 开始加载视频（先尝试不使用 CORS）
      video.src = videoUrl
      video.load()
    }
    
    // 处理图片加载错误
    const handleImageError = (event) => {
      // 使用美观的错误占位图
      event.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjI0MCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48ZGVmcz48bGluZWFyR3JhZGllbnQgaWQ9ImUiIHgxPSIwJSIgeTE9IjAlIiB4Mj0iMTAwJSIgeTI9IjEwMCUiPjxzdG9wIG9mZnNldD0iMCUiIHN0b3AtY29sb3I9IiNmNWY1ZjUiLz48c3RvcCBvZmZzZXQ9IjEwMCUiIHN0b3AtY29sb3I9IiNlZWVlZWUiLz48L2xpbmVhckdyYWRpZW50PjwvZGVmcz48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjI0MCIgZmlsbD0idXJsKCNlKSIvPjxjaXJjbGUgY3g9IjIwMCIgY3k9IjEyMCIgcj0iNDAiIGZpbGw9IiNmZmZmZmYiIHN0cm9rZT0iI2RkZCIgc3Ryb2tlLXdpZHRoPSIyIi8+PHBhdGggZD0iTTE4NSAxMTAgTDIxNSAxMTAgTTIwMCA5NSBMMjAwIDEyNSIgc3Ryb2tlPSIjOTk5IiBzdHJva2Utd2lkdGg9IjMiIHN0cm9rZS1saW5lY2FwPSJyb3VuZCIvPjx0ZXh0IHg9IjIwMCIgeT0iMTgwIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmb250LWZhbWlseT0iQXJpYWwsIHNhbnMtc2VyaWYiPuaXoOazleWKoOi9vTwvdGV4dD48L3N2Zz4='
    }
    
    // 缩略图加载完成时的处理（作为后备方案）
    const onThumbnailLoad = (resource) => {
      // 如果占位图加载成功但还没有生成动态缩略图，尝试生成
      if (resource && resource.id && resource.url && resource.type === 'video' && !videoThumbnails.value[resource.id]) {
        // 延迟生成，避免阻塞页面渲染
        setTimeout(() => {
          generateVideoThumbnail(resource)
        }, 300)
      }
    }
    
    // 处理视频加载错误
    const handleVideoError = (event) => {
      console.error('视频加载失败:', event)
      const video = event.target
      const videoUrl = video.src
      console.error('视频URL:', videoUrl)
      // 可以显示错误提示
      alert('视频加载失败，请检查网络连接或稍后重试。\n视频URL: ' + videoUrl)
    }
    
    // 获取资源类型标签
    const getResourceTypeLabel = (type) => {
      const labelMap = {
        'video': '视频',
        'document': '文档',
        'exercise': '习题',
        'image': '图片',
        'other': '其他'
      }
      return labelMap[type] || '其他'
    }
    
    // 获取难度样式类
    const getDifficultyClass = (difficulty) => {
      if (difficulty === '初级') return 'easy'
      if (difficulty === '中级') return 'medium'
      if (difficulty === '高级') return 'hard'
      return 'easy'
    }
    
    // 格式化时长
    const formatDuration = (minutes) => {
      if (!minutes) return ''
      const hours = Math.floor(minutes / 60)
      const mins = minutes % 60
      if (hours > 0) {
        return `${hours}小时${mins}分钟`
      }
      return `${mins}分钟`
    }
    
    // 判断资源是否可预览
    const isPreviewable = (type) => {
      return ['video', 'image', 'document'].includes(type)
    }
    
    // 预览资源 - 改为路由跳转到详情页面
    const previewResource = async (resource) => {
      if (!resource || !resource.id) {
        console.error('预览资源失败：资源信息不完整', resource)
        return
      }
      console.log('预览资源:', resource.id, resource.title)
      // 统计浏览量（不等待完成，避免阻塞UI）
      recordResourceView(resource).catch(error => {
        console.error('浏览量统计失败:', error)
      })
      // 改为路由跳转，而不是弹窗
      router.push(`/resource/${resource.id}`)
    }
    
    // 下载资源
    const downloadResource = async (resource) => {
      if (!resource || !resource.id) {
        console.error('下载资源失败：资源信息不完整', resource)
        return
      }
      
      if (!resource.url) {
        alert('资源文件不存在')
        return
      }
      
      console.log('下载资源:', resource.id, resource.title)
      
      try {
        // 增加下载次数统计（不等待完成，避免阻塞下载）
        apiClient.post(`/api/resources/${resource.id}/download`)
          .then(response => {
            console.log('下载统计成功:', response.data)
            // 刷新资源列表以更新下载次数和推荐列表（延迟更长时间，确保异步更新完成）
            setTimeout(() => {
              loadResources()
              fetchRecommendedResources()
            }, 1000) // 增加到1秒，确保异步更新完成
          })
          .catch(e => {
            console.error('下载统计失败:', e)
            // 即使统计失败，也继续下载
          })
        // 打开下载链接
        const link = document.createElement('a')
        link.href = getResourceFileUrl(resource.url)
        link.download = resource.fileName || resource.title
        link.target = '_blank'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
      } catch (error) {
        console.error('下载失败:', error)
        // 即使API失败，也尝试直接下载
        window.open(getResourceFileUrl(resource.url), '_blank')
      }
    }
    
    // 记录资源浏览
    const recordResourceView = async (resource) => {
      if (!resource || !resource.id) {
        console.warn('资源信息不完整，无法统计浏览量', resource)
        return
      }
      console.log('开始统计浏览量，资源ID:', resource.id)
      try {
        // 调用接口统计浏览量（会自动增加 view_count）
        const response = await apiClient.get(`/api/resources/${resource.id}`)
        console.log('浏览量统计接口调用成功:', response.data)
        // 添加到最近浏览
        addToRecentResources(resource)
        // 刷新资源列表以更新浏览量显示（延迟更长时间，确保异步更新完成）
        setTimeout(() => {
          loadResources()
          fetchRecommendedResources() // 刷新推荐列表
        }, 1000) // 增加到1秒，确保异步更新完成
      } catch (error) {
        console.error('记录浏览失败:', error)
        // 即使统计失败，也不阻止预览
      }
    }
    
    // 添加到最近浏览
    const addToRecentResources = (resource) => {
      try {
        let recent = JSON.parse(localStorage.getItem('recentResources') || '[]')
        // 移除已存在的相同资源
        recent = recent.filter(r => r.id !== resource.id)
        // 添加到开头
        recent.unshift({
          id: resource.id,
          title: resource.title,
          url: resource.url
        })
        // 只保留最近10个
        recent = recent.slice(0, 10)
        localStorage.setItem('recentResources', JSON.stringify(recent))
      } catch (error) {
        console.error('保存最近浏览失败:', error)
      }
    }
    
    // 获取最近浏览的资源
    const recentResources = computed(() => {
      try {
        const recent = JSON.parse(localStorage.getItem('recentResources') || '[]')
        // 从当前资源列表中匹配完整信息
        return recent.map(r => {
          return resources.value.find(res => res.id === r.id) || r
        }).filter(r => r)
      } catch (error) {
        return []
      }
    })
    
    // 推荐资源数据（已在上方定义，此处删除重复声明）
    
    // 获取推荐资源（已在上方定义，此处删除重复声明）


    
    // 获取学科资源数量
    const getSubjectCount = (subjectName) => {
      if (!allResources.value || allResources.value.length === 0) return 0
      return allResources.value.filter(r => r.subject === subjectName).length
    }
    
    // 查看资源
    const viewResource = (resource) => {
      if (resource.url) {
        recordResourceView(resource)
        window.open(getResourceFileUrl(resource.url), '_blank')
      } else {
        previewResource(resource)
      }
    }
    
    // 资源预览相关
    const showResourcePreview = ref(false)
    const selectedResource = ref(null)
    
    // 关闭资源预览
    const closeResourcePreview = () => {
      showResourcePreview.value = false
      selectedResource.value = null
    }
    
    // 监听筛选条件变化，重置页码并重新加载（添加防抖）
    // 改为监听 selectedChapter 而不是 selectedSubject，这样点击学科时不会触发加载
    watch([selectedChapter, currentFilter, sortBy, resourceSearchQuery], 
      debounce(() => {
        currentPageNum.value = 1
        // 如果不是"我的发布"模式，重新加载资源
        if (currentFilter.value !== 'my') {
          loadResourcesWithCache()
        }
      }, 300) // 300ms防抖
    )

    // 处理回答问题按钮点击事件
    const handleAnswerQuestion = (questionId) => {
      console.log('回答问题按钮被点击，问题ID:', questionId)
      // 关闭问题详情弹窗
      closeQuestionDetailModal()
      // 显示回答问题的输入框或跳转到回答页面
      alert(`用户将要回答问题ID: ${questionId}，请在此处添加回答问题的具体实现逻辑`)
      // 这里可以添加回答问题的逻辑，例如显示回答输入框
    }
    
    // 打开回答问题弹窗
    const openAnswerModal = () => {
      // 确保selectedQuestion已经有完整数据
      if (!selectedQuestion.value || !selectedQuestion.value.id) {
        alert('问题信息不完整，请重新选择问题')
        return
      }
      
      answerForm.value.content = ''
      showQuestionDetailModal.value = false
      showAnswerModal.value = true
    }
    
    // 关闭回答问题弹窗
    const closeAnswerModal = () => {
      showAnswerModal.value = false
      answerForm.value.content = ''
    }
    
    // 提交回答
    const submitAnswer = async () => {
      // 检查用户是否已登录
      if (!userInfo.value || !userInfo.value.id) {
        alert('请先登录')
        return
      }
      
      // 检查回答内容
      if (!answerForm.value.content.trim()) {
        alert('请输入回答内容')
        return
      }
      
      // 检查问题信息是否完整
      if (!selectedQuestion.value || !selectedQuestion.value.id) {
        alert('问题信息不完整，请重新选择问题')
        return
      }
      
      // 确保questionId和userId是有效数字
      const questionId = selectedQuestion.value.id;
      const userId = userInfo.value.id;
      
      if (!questionId || isNaN(questionId)) {
        alert('问题ID无效，请重新选择问题')
        return
      }
      
      if (!userId || isNaN(userId)) {
        alert('用户ID无效，请重新登录')
        return
      }
      
      submittingAnswer.value = true
      
      try {
        // 将所有参数都放在请求体中发送
        const response = await fetch(`/api/qa/answers`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            questionId: questionId,
            userId: userId,
            content: answerForm.value.content.trim()
          })
        })
        
        const data = await response.json()
        
        if (data.success) {
          alert('回答提交成功！')
          closeAnswerModal()
          // 重新加载问题列表和统计数据
          loadQuestions()
          fetchStatistics()
        } else {
          alert(data.message || '提交回答失败')
        }
      } catch (error) {
        console.error('提交回答错误:', error)
        alert('提交回答时出现错误，请稍后重试')
      } finally {
        submittingAnswer.value = false
      }
    }
    
    // 关闭提问弹窗
    const closeAskModal = () => {
      showAskModal.value = false
      questionForm.value = {
        title: '',
        content: '',
        tags: []
      }
      tagInput.value = ''
    }
    
    // 添加标签
    const addTag = () => {
      const tag = tagInput.value.trim()
      if (tag && !questionForm.value.tags.includes(tag)) {
        questionForm.value.tags.push(tag)
        tagInput.value = ''
      }
    }
    
    // 移除标签
    const removeTag = (index) => {
      questionForm.value.tags.splice(index, 1)
    }
    
    // 提交问题
    const submitQuestion = async () => {
      if (!userInfo.value || !userInfo.value.id) {
        alert('请先登录')
        return
      }
      
      if (!questionForm.value.title.trim() || !questionForm.value.content.trim()) {
        alert('请填写问题标题和内容')
        return
      }
      
      submittingQuestion.value = true
      
      try {
        const response = await fetch('/api/qa/questions', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            title: questionForm.value.title.trim(),
            content: questionForm.value.content.trim(),
            tags: questionForm.value.tags,
            userId: userInfo.value.id
          })
        })
        
        const data = await response.json()
        
        if (data.success) {
          alert('问题发布成功！')
          closeAskModal()
          // 重新加载问题列表和统计数据
          loadQuestions()
          fetchStatistics()
        } else {
          // 如果包含敏感词，显示具体的关键词
          if (data.forbiddenKeywords && data.forbiddenKeywords.length > 0) {
            alert(`内容包含敏感词，无法发布：\n${data.forbiddenKeywords.join('、')}\n\n请修改后重试`)
          } else {
            alert(data.message || '发布问题失败')
          }
        }
      } catch (error) {
        console.error('发布问题错误:', error)
        alert('发布问题时出现错误，请稍后重试')
      } finally {
        submittingQuestion.value = false
      }
    }
    
    // 加载问题列表
    const loadQuestions = async () => {
      if (currentPage.value !== 'qa') return
      
      // 如果有搜索关键词，使用搜索功能
      if (qaSearchKeyword.value && qaSearchKeyword.value.trim()) {
        await searchQuestions(qaSearchKeyword.value)
        return
      }
      
      qaLoading.value = true
      
      try {
        const type = qaFilter.value === 'newest' ? 'latest' : 
                     qaFilter.value === 'hot' ? 'hot' :
                     qaFilter.value === 'unsolved' ? 'unsolved' : 'solved'
        
        // 使用当前页码（后端从0开始，前端从1开始，所以需要减1）
        const page = qaCurrentPage.value - 1
        const size = qaPageSize.value
        
        const response = await fetch(`/api/qa/questions?type=${type}&page=${page}&size=${size}`)
        const data = await response.json()
        
        if (data.success) {
          qaQuestions.value = data.data || []
          // 更新分页信息
          qaTotalPages.value = data.totalPages || 1
          qaTotal.value = data.total || 0
          qaPageSize.value = data.size || 10
          
          // 如果当前页码大于总页数，重置到第一页
          if (qaCurrentPage.value > qaTotalPages.value && qaTotalPages.value > 0) {
            qaCurrentPage.value = 1
            // 重新加载
            return loadQuestions()
          }
        } else {
          console.error('加载问题列表失败:', data.message)
          qaQuestions.value = []
          qaTotalPages.value = 1
          qaTotal.value = 0
        }
      } catch (error) {
        console.error('加载问题列表错误:', error)
        qaQuestions.value = []
        qaTotalPages.value = 1
        qaTotal.value = 0
      } finally {
        qaLoading.value = false
      }
    }
    
    // 上一页
    const qaPrevPage = () => {
      if (qaCurrentPage.value > 1) {
        qaCurrentPage.value--
        loadQuestions()
        // 滚动到顶部
        window.scrollTo({ top: 0, behavior: 'smooth' })
      }
    }
    
    // 下一页
    const qaNextPage = () => {
      if (qaCurrentPage.value < qaTotalPages.value) {
        qaCurrentPage.value++
        loadQuestions()
        // 滚动到顶部
        window.scrollTo({ top: 0, behavior: 'smooth' })
      }
    }
    
    // 跳转到指定页
    const qaGoToPage = (page) => {
      if (page >= 1 && page <= qaTotalPages.value && page !== qaCurrentPage.value) {
        qaCurrentPage.value = page
        loadQuestions()
        // 滚动到顶部
        window.scrollTo({ top: 0, behavior: 'smooth' })
      }
    }
    
    // 获取要显示的页码数组（带省略号）
    const getPageNumbers = () => {
      const total = qaTotalPages.value
      const current = qaCurrentPage.value
      const pages = []
      
      if (total <= 7) {
        // 如果总页数不超过7页，显示所有页码
        for (let i = 1; i <= total; i++) {
          pages.push(i)
        }
      } else {
        // 总页数超过7页，显示部分页码和省略号
        if (current <= 4) {
          // 当前页在前4页
          for (let i = 1; i <= 5; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          // 当前页在后4页
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) {
            pages.push(i)
          }
        } else {
          // 当前页在中间
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        }
      }
      
      return pages
    }
    
    // 处理每页显示数量变化
    const handlePageSizeChange = () => {
      qaCurrentPage.value = 1 // 重置到第一页
      loadQuestions()
    }
    
        // 查看问题详情 - 跳转到详情页面
    const viewQuestionDetail = (questionId) => {
      router.push(`/question/${questionId}`)
    }
    
    // 关闭问题详情弹窗
    const closeQuestionDetailModal = () => {
      showQuestionDetailModal.value = false
      selectedQuestion.value = {}
    }
    
    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return '未知时间'
      
      try {
        const date = new Date(dateString)
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: 'long',
          day: 'numeric',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (e) {
        return dateString
      }
    }
    
    // 格式化时间
    const formatTime = (timeStr) => {
      if (!timeStr) return '未知时间'
      
      try {
        const time = new Date(timeStr)
        const now = new Date()
        const diff = now - time
        
        const minutes = Math.floor(diff / 60000)
        const hours = Math.floor(diff / 3600000)
        const days = Math.floor(diff / 86400000)
        
        if (minutes < 1) return '刚刚'
        if (minutes < 60) return `${minutes}分钟前`
        if (hours < 24) return `${hours}小时前`
        if (days < 7) return `${days}天前`
        
        return time.toLocaleDateString('zh-CN')
      } catch (e) {
        return timeStr
      }
    }
    
    // 获取统计数据
    const fetchStatistics = async () => {
      try {
        console.log('正在获取统计数据...')
        const response = await fetch('/api/qa/statistics')
        const data = await response.json()
        
        console.log('获取到的统计数据:', data)
        
        if (data.success) {
          stats.value.totalQuestions = data.data.totalQuestions || 0
          stats.value.solvedRate = data.data.solveRate || 0  // 注意这里字段名是solveRate而不是solvedRate
          stats.value.todayNew = data.data.todayNew || 0
          stats.value.unsolved = data.data.unsolved || 0
          
          console.log('更新后的stats对象:', stats.value)
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    }
    
    // 获取标签统计数据（后端已按点击量降序排序并返回前5名）
    const fetchTagStatistics = async () => {
      try {
        const response = await fetch('/api/qa/tag-statistics')
        const data = await response.json()
        
        if (data.success) {
          // 转换为数组（后端已按点击量排序并限制为前5名）
          const tagArray = Object.entries(data.data).map(([tag, count]) => ({
            tag,
            count
          }))
          
          // 后端已排序并限制为前5名，这里保留排序和slice作为容错处理
          hotTags.value = tagArray
            .sort((a, b) => b.count - a.count)
            .slice(0, 5)
        }
      } catch (error) {
        console.error('获取标签统计数据失败:', error)
      }
    }
    

    
    // 监听qaFilter变化，重新加载问题（重置到第一页）
    watch(qaFilter, () => {
      if (currentPage.value === 'qa') {
        qaCurrentPage.value = 1 // 切换筛选条件时重置到第一页
        qaSearchKeyword.value = '' // 清除搜索关键词
        loadQuestions()
      }
    })
    
        // 处理回答被采纳事件
    const handleAnswerAccepted = async (answerId) => {
      console.log('回答被采纳:', answerId)
      // 重新加载问题列表以更新回答数和状态
      await loadQuestions()
      
      // 更新统计数据（解决率、待解决数量等）
      await fetchStatistics()
      
      // 特别处理当前选中问题的状态更新
      if (selectedQuestion.value && selectedQuestion.value.id) {
        try {
          // 立即获取最新的问题详情，确保状态已更新
          const response = await fetch(`/api/qa/questions/${selectedQuestion.value.id}`)
          const data = await response.json()
          
          if (data.success) {
            selectedQuestion.value = data.data
          }
        } catch (error) {
          console.error('更新问题详情失败:', error)
        }
      }
    }
    
    // 处理回答被删除事件
    const handleAnswerDeleted = (answerId) => {
      console.log('回答被删除:', answerId)
      // 重新加载问题列表以更新回答数
      loadQuestions()
    }
    
    // 处理回答被更新事件
    const handleAnswerUpdated = (answerId) => {
      console.log('回答被更新:', answerId)
      // 重新加载问题列表以更新回答数
      loadQuestions()
    }

    // 监听currentPage变化，切换到qa页面时加载问题和统计数据
    watch(currentPage, (newPage, oldPage) => {
      // 页面切换时清空搜索关键词，避免跨页面搜索混乱
      if (newPage !== oldPage) {
        searchQuery.value = ''
        // 如果是学习资源页面，也清空资源搜索关键词
        if (newPage === 'learning-resources') {
          resourceSearchQuery.value = ''
          
          // 如果 allResources 为空，加载所有资源用于统计
          if (allResources.value.length === 0) {
            loadAllResourcesForStats().catch(err => {
              console.warn('加载所有资源用于统计失败:', err)
            })
          }
          
          // 确保加载推荐资源和热门标签（不阻塞主流程）
          fetchRecommendedResources().catch(err => {
            console.warn('加载推荐资源失败:', err)
          })
          fetchTagStatistics().catch(err => {
            console.warn('加载热门标签失败:', err)
          })
          
          // 检查缓存，如果有有效缓存则立即显示，后台更新
          const cacheKey = `${currentPageNum.value}-${selectedSubject.value}-${selectedChapter.value}-${currentFilter.value}-${sortBy.value}-${resourceSearchQuery.value}`
          const cached = resourceCache.get(cacheKey)
          if (cached && Date.now() - cached.timestamp < CACHE_TTL) {
            // 验证缓存数据有效性
            if (cached.data && (cached.data.content || cached.data.totalElements !== undefined)) {
              // 立即显示缓存数据，提升页面切换速度
              resources.value = cached.data.content || []
              totalResources.value = cached.data.totalElements || 0
              totalPages.value = cached.data.totalPages || 1
              resourcesLoading.value = false
              // 后台静默更新数据
              loadResourcesWithCache().then((result) => {
                // 只有在成功时才更新数据，失败时保留缓存数据
                if (!result || !result.success) {
                  console.warn('后台更新失败，保留现有缓存数据')
                }
              }).catch(err => {
                console.warn('后台更新资源失败:', err)
                // 失败时不做任何操作，保留现有数据
              })
            } else {
              // 缓存数据无效，清除缓存并正常加载
              console.warn('缓存数据无效，清除缓存并重新加载')
              resourceCache.delete(cacheKey)
              loadResourcesWithCache()
            }
          } else {
            // 没有缓存，正常加载
            loadResourcesWithCache()
          }
        }
      }
      
      if (newPage === 'qa') {
        loadQuestions()
        fetchStatistics()
      } else if (newPage === 'home') {
        // 切换到首页时，加载首页数据
        startCarousel()
        fetchRecommendedResources().catch(err => {
          console.warn('加载推荐资源失败:', err)
        })
        fetchPersonalizedRecommendations().catch(err => {
          console.warn('加载个性化推荐失败:', err)
        })
        if (userInfo.value) {
          fetchReviewPlan().catch(err => {
            console.warn('加载复习计划失败:', err)
          })
          initScoreTrendChart()
        }
        generateCalendar()
        calculateDaysUntilExam()
      }
    })

    // 组件挂载时加载资源
    onMounted(() => {
      if (currentPage.value === 'learning-resources') {
        // 先加载推荐资源和热门标签（不阻塞主流程）
        fetchRecommendedResources().catch(err => {
          console.warn('加载推荐资源失败:', err)
        })
        fetchTagStatistics().catch(err => {
          console.warn('加载热门标签失败:', err)
        })
        
        // 先检查缓存，如果有则立即显示，提升LCP性能
        const cacheKey = `${currentPageNum.value}-${selectedSubject.value}-${selectedChapter.value}-${currentFilter.value}-${sortBy.value}-${resourceSearchQuery.value}`
        const cached = resourceCache.get(cacheKey)
        if (cached && Date.now() - cached.timestamp < CACHE_TTL) {
          // 立即显示缓存数据，提升首次加载速度
          resources.value = cached.data.content || []
          totalResources.value = cached.data.totalElements || 0
          totalPages.value = cached.data.totalPages || 1
          resourcesLoading.value = false
          // 后台静默更新数据
          loadResourcesWithCache().catch(err => {
            console.warn('后台更新资源失败:', err)
          })
        } else {
          // 没有缓存，正常加载
          loadResourcesWithCache()
        }
      }
      // 加载轮播图
      loadCarouselImages()
    })
    
    // 轮播图相关函数
    // 加载轮播图列表
    const loadCarouselImages = async () => {
      try {
        const response = await apiClient.get('/api/carousel')
        if (response.data.success) {
          carouselImages.value = response.data.data || []
          // 如果有轮播图，启动自动播放
          if (carouselImages.value.length > 1) {
            startCarouselAutoPlay()
          }
        } else {
          console.error('加载轮播图失败:', response.data.message)
        }
      } catch (error) {
        console.error('加载轮播图错误:', error)
        // 如果API不存在，使用空数组（后续创建API后会自动生效）
        carouselImages.value = []
      }
    }
    
    // 启动自动播放
    const startCarouselAutoPlay = () => {
      if (carouselAutoPlayTimer.value) {
        clearInterval(carouselAutoPlayTimer.value)
      }
      carouselAutoPlayTimer.value = setInterval(() => {
        if (carouselImages.value.length > 1) {
          nextCarousel()
        }
      }, 5000) // 每5秒切换一次
    }
    
    // 停止自动播放
    const stopCarouselAutoPlay = () => {
      if (carouselAutoPlayTimer.value) {
        clearInterval(carouselAutoPlayTimer.value)
        carouselAutoPlayTimer.value = null
      }
    }
    
    // 上一张
    const prevCarousel = () => {
      if (carouselImages.value.length === 0) return
      currentCarouselIndex.value = (currentCarouselIndex.value - 1 + carouselImages.value.length) % carouselImages.value.length
    }
    
    // 下一张
    const nextCarousel = () => {
      if (carouselImages.value.length === 0) return
      currentCarouselIndex.value = (currentCarouselIndex.value + 1) % carouselImages.value.length
    }
    
    // 跳转到指定索引
    const goToCarousel = (index) => {
      if (index >= 0 && index < carouselImages.value.length) {
        currentCarouselIndex.value = index
      }
    }
    
    // 处理文件选择
    const handleCarouselFileSelect = (event) => {
      const file = event.target.files[0]
      if (file) {
        // 验证文件类型
        if (!file.type.startsWith('image/')) {
          alert('请选择图片文件')
          return
        }
        // 验证文件大小（5MB）
        if (file.size > 5 * 1024 * 1024) {
          alert('图片大小不能超过 5MB')
          return
        }
        carouselForm.value.file = file
        // 创建预览
        const reader = new FileReader()
        reader.onload = (e) => {
          carouselPreviewUrl.value = e.target.result
        }
        reader.readAsDataURL(file)
      }
    }
    
    // 上传轮播图
    const uploadCarouselImage = async () => {
      if (!carouselForm.value.file) {
        alert('请选择图片文件')
        return
      }
      
      uploadingCarousel.value = true
      try {
        // 先上传图片
        const formData = new FormData()
        formData.append('file', carouselForm.value.file)
        
        const uploadResponse = await apiClient.post('/api/simple-upload/image', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        if (!uploadResponse.data.success) {
          alert('图片上传失败: ' + uploadResponse.data.message)
          return
        }
        
        const imageUrl = uploadResponse.data.url
        
        // 保存轮播图信息
        const carouselData = {
          url: imageUrl,
          title: carouselForm.value.title || '',
          description: carouselForm.value.description || '',
          linkUrl: carouselForm.value.linkUrl || '',
          order: carouselImages.value.length // 默认添加到末尾
        }
        
        const response = await apiClient.post('/api/carousel', carouselData, {
          headers: {
            'X-User-Id': userInfo.value?.id,
            'X-User-Role': userInfo.value?.role
          }
        })
        
        if (response.data.success) {
          alert('轮播图上传成功！')
          // 重置表单
          carouselForm.value = {
            file: null,
            title: '',
            description: '',
            linkUrl: ''
          }
          carouselPreviewUrl.value = ''
          if (carouselFileInput.value) {
            carouselFileInput.value.value = ''
          }
          showCarouselUploadModal.value = false
          // 重新加载轮播图列表
          await loadCarouselImages()
        } else {
          alert('保存轮播图失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('上传轮播图错误:', error)
        alert('上传失败: ' + (error.response?.data?.message || error.message))
      } finally {
        uploadingCarousel.value = false
      }
    }
    
    // 关闭上传弹窗并重置表单
    const closeCarouselUploadModal = () => {
      showCarouselUploadModal.value = false
      // 重置表单
      carouselForm.value = {
        file: null,
        title: '',
        description: '',
        linkUrl: ''
      }
      carouselPreviewUrl.value = ''
      if (carouselFileInput.value) {
        carouselFileInput.value.value = ''
      }
    }
    
    // 打开上传弹窗时重置表单
    watch(showCarouselUploadModal, (newVal) => {
      if (newVal) {
        // 重置表单
        carouselForm.value = {
          file: null,
          title: '',
          description: '',
          linkUrl: ''
        }
        carouselPreviewUrl.value = ''
        if (carouselFileInput.value) {
          carouselFileInput.value.value = ''
        }
      }
    })
    
    // 删除轮播图
    const deleteCarouselImage = async (id) => {
      if (!confirm('确定要删除这张轮播图吗？')) {
        return
      }
      
      try {
        const response = await apiClient.delete(`/api/carousel/${id}`, {
          headers: {
            'X-User-Id': userInfo.value?.id,
            'X-User-Role': userInfo.value?.role
          }
        })
        
        if (response.data.success) {
          alert('删除成功！')
          await loadCarouselImages()
          // 如果删除后没有轮播图了，关闭管理弹窗
          if (carouselImages.value.length === 0) {
            showCarouselManageModal.value = false
          }
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除轮播图错误:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 上移
    const moveCarouselUp = (index) => {
      if (index > 0) {
        const temp = carouselImages.value[index]
        carouselImages.value[index] = carouselImages.value[index - 1]
        carouselImages.value[index - 1] = temp
      }
    }
    
    // 下移
    const moveCarouselDown = (index) => {
      if (index < carouselImages.value.length - 1) {
        const temp = carouselImages.value[index]
        carouselImages.value[index] = carouselImages.value[index + 1]
        carouselImages.value[index + 1] = temp
      }
    }
    
    // 保存排序
    const saveCarouselOrder = async () => {
      try {
        const orders = carouselImages.value.map((img, index) => ({
          id: img.id,
          order: index
        }))
        
        const response = await apiClient.put('/api/carousel/order', { orders }, {
          headers: {
            'X-User-Id': userInfo.value?.id,
            'X-User-Role': userInfo.value?.role
          }
        })
        
        if (response.data.success) {
          alert('排序保存成功！')
          await loadCarouselImages()
          showCarouselManageModal.value = false
        } else {
          alert('保存排序失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('保存排序错误:', error)
        alert('保存排序失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 获取图片URL
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http://') || url.startsWith('https://')) {
        return url
      }
      // 如果是相对路径，添加API前缀
      if (url.startsWith('/api/')) {
        return url
      }
      return '/api' + url
    }
    
    // 处理轮播图点击
    const handleCarouselClick = (image) => {
      if (image.linkUrl) {
        window.open(image.linkUrl, '_blank')
      }
    }

    // 禁用富文本图片上传（全站：问答/回答等富文本不允许上传图片）
    const uploadImage = async () => {
      alert('已禁用富文本图片/视频等上传功能')
    }

    // 退出登录
    const logout = () => {
      // 清除localStorage中的用户信息
      localStorage.removeItem('user')
      localStorage.removeItem('userInfo')
      
      // 清空用户信息
      userInfo.value = null
      userRole.value = 'student'
      
      // 使用nextTick确保DOM更新完成后执行
      nextTick(() => {
        // 如果界面仍未更新，强制刷新页面
        window.location.reload()
      })
    }
    
    // 跳转到个人中心
    const goToProfile = () => {
      router.push('/profile')
    }
    
    // 跳转到个人中心的通知页面
    const goToNotifications = () => {
      router.push('/profile?tab=messages')
    }
    
    // 加载未读消息数量
    const loadUnreadCount = async () => {
      try {
        if (!userInfo.value?.id) {
          unreadCount.value = 0
          return
        }
        
        const response = await apiClient.get('/api/notifications/unread-count')
        
        if (response.data.success) {
          unreadCount.value = response.data.data || 0
        } else {
          unreadCount.value = 0
        }
      } catch (error) {
        console.error('加载未读消息数量失败:', error)
        unreadCount.value = 0
      }
    }
    
    // 定期刷新未读消息数量的定时器
    let unreadCountTimer = null
    
    // 启动定期刷新未读消息数量
    const startUnreadCountRefresh = () => {
      // 清除已有定时器
      if (unreadCountTimer) {
        clearInterval(unreadCountTimer)
      }
      // 每30秒刷新一次未读消息数量
      unreadCountTimer = setInterval(() => {
        if (userInfo.value?.id) {
          loadUnreadCount()
        }
      }, 30000)
    }
    
    // 停止定期刷新
    const stopUnreadCountRefresh = () => {
      if (unreadCountTimer) {
        clearInterval(unreadCountTimer)
        unreadCountTimer = null
      }
    }
    
    // 组件卸载时清理定时器
    onUnmounted(() => {
      stopUnreadCountRefresh()
    })

    // Initialize score trend chart
    const initScoreTrendChart = async () => {
      // 首先获取统计数据
      await fetchUserStats()
      
      // 如果没有考试记录，不初始化图表
      if (!userStats.value || userStats.value.totalExams === 0) {
        return
      }
      
      try {
        // Fetch exam history
        const response = await apiClient.get('/api/exam/history', {
          headers: {
            'X-User-Id': userInfo.value?.id
          }
        })
        
        if (response.data.success && response.data.data) {
          const examHistory = response.data.data.slice(0, 10).reverse() // Last 10 exams, oldest first
          
          
          // Note: userStats (totalExams, averageScore, mistakeCount) are already 
          // fetched from backend API in fetchUserStats(), so we don't recalculate here
          
          
          // Prepare chart data
          const dates = examHistory.map((exam, index) => `第${index + 1}次`)
          const scores = examHistory.map(exam => exam.totalScore || 0)
          
          // Initialize chart
          nextTick(() => {
            if (scoreTrendChart.value) {
              const chartInstance = echarts.init(scoreTrendChart.value)
              chartInstance.setOption({
                tooltip: {
                  trigger: 'axis',
                  formatter: '{b}: {c}分'
                },
                grid: {
                  left: '8%',
                  right: '8%',
                  top: '10%',
                  bottom: '10%'
                },
                xAxis: {
                  type: 'category',
                  data: dates,
                  show: false
                },
                yAxis: {
                  type: 'value',
                  show: false
                },
                series: [{
                  data: scores,
                  type: 'line',
                  smooth: true,
                  lineStyle: {
                    color: '#667eea',
                    width: 2
                  },
                  itemStyle: {
                    color: '#667eea',
                    width: 3
                  },
                  areaStyle: {
                    color: {
                      type: 'linear',
                      x: 0,
                      y: 0,
                      x2: 0,
                      y2: 1,
                      colorStops: [
                        { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
                        { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
                      ]
                    }
                  }
                }]
              })
            }
          })
        }
      } catch (error) {
        console.error('Failed to initialize score trend chart:', error)
      }
    }

    return {
      currentPage,
      userRole,
      userInfo,
      isInstructor,
      isAdmin,
      searchQuery,
      selectedSubject,
      selectedChapter,
      expandedSubjects,
      currentFilter,
      sortBy,
      qaFilter,
      qaSortBy,
      showAskModal,
      showQuestionDetailModal,
      showAnswerModal,
      editorRef,
      answerEditorRef,
      toolbarRef,
      editorConfig,
      answerEditorConfig,
      handleCreated,
      handleAnswerEditorCreated,
      handleChange,
      handleAnswerChange,
      submittingQuestion,
      submittingAnswer,
      qaLoading,
      qaQuestions,
      qaCurrentPage,
      qaTotalPages,
      qaPageSize,
      qaTotal,
      questionForm,
      answerForm,
      tagInput,
      selectedQuestion,
      stats,
      hotTags,

      switchPage,
      selectSubject,
      toggleSubject,
      selectChapter,
      loadResourcesByChapter,
      getChapterCount,
      setFilter,
      setQAFilter,
      performSearch,
      searchQuestions,
      getSearchPlaceholder,
      handleSearchInput,
      handleUploadResource,
      resources,
      resourcesLoading,
      filteredResources,
      loadResources,
      loadResourcesWithCache,
      getResourceFileUrl,
      showUploadDialog,
      selectedFile,
      uploading,
      uploadProgress,
      fileInput,
      uploadForm,
      closeUploadDialog,
      handleFileSelect,
      formatFileSize,
      handleResourceUpload,
      // 资源发布相关
      showPublishSection,
      publishMode,
      // textResourceEditorRef 已废弃
      availableChapters,
      loadingChapters,
      chaptersLoadError,
      handlePublishFileResource,
      loadChaptersForSubject,
      resetFileForm,
      triggerFileInput,
      clearSelectedFile,
      // 我的发布相关
      myResources,
      loadingMyResources,
      loadMyResources,
      myResourceSubFilter,
      handleMyResourceSubFilterChange,
      // 新增的资源相关功能
      resourceSearchQuery,
      handleResourceSearch,
      paginatedResources,
      currentPageNum,
      totalPages,
      totalResources,
      computedTotalResources,
      computedTotalPages,
      goToPage,
      getResourceTypeIcon,
      getTextPreview,
      canManageResource,
      editResource,
      deleteResource,
      getVideoThumbnail,
      generateVideoThumbnail,
      videoThumbnails,
      onThumbnailLoad,
      handleImageError,
      handleVideoError,
      getDifficultyClass,
      formatDuration,
      isPreviewable,
      previewResource,
      downloadResource,
      recordResourceView,
      recentResources,
      recommendedResources,
      recommendedReviews,
      recommendationTab,
      currentSlide,
      setSlide,
      startReview,
      viewResource,
      getSubjectCount,
      userStats,
      showResourcePreview,
      selectedResource,
      closeResourcePreview,
      getResourceTypeLabel,
      handleAnswerQuestion,
      openAnswerModal,
      closeAnswerModal,
      submitAnswer,
      logout,
      goToProfile,
      goToNotifications,
      loadUnreadCount,
      unreadCount,
      closeAskModal,
      closeQuestionDetailModal,
      addTag,
      removeTag,
      submitQuestion,
      loadQuestions,
      viewQuestionDetail,
      qaPrevPage,
      qaNextPage,
      qaGoToPage,
      getPageNumbers,
      handlePageSizeChange,
      formatTime,
      formatDate,
      fetchStatistics,
      fetchTagStatistics,
      uploadImage,

      handleAnswerAccepted,
      handleAnswerDeleted,
      handleAnswerUpdated,
      // 新增方法
      navigateTo,
      getIconColorClass,
      fetchUserStats,
      getProgressOffset,
      // 轮播图相关
      carouselImages,
      currentCarouselIndex,
      showCarouselUploadModal,
      showCarouselManageModal,
      uploadingCarousel,
      carouselFileInput,
      carouselPreviewUrl,
      carouselForm,
      prevCarousel,
      nextCarousel,
      goToCarousel,
      handleCarouselFileSelect,
      uploadCarouselImage,
      closeCarouselUploadModal,
      deleteCarouselImage,
      moveCarouselUp,
      moveCarouselDown,
      saveCarouselOrder,
      getImageUrl,
      handleCarouselClick,
      scoreTrendChart,
      initScoreTrendChart,
      // Calendar
      calendarMonthDisplay,
      calendarWeeks,
      daysUntilExam,
      prevMonth,
      nextMonth,
      selectDate,
      // Recommendation cards
      dailyQuestion,
      featuredResources,
      hotDiscussions,
      recentActivities
    }
  }
}
</script>

<style>
/* 导入Google字体 */
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap');

/* 全局样式和变量 */
:root {
  font-size: 62.5%; /* 1rem = 10px */
  --primary-color: #0a84ff;
  --secondary-color: #5ac8fa;
  --accent-purple: #667eea;
  --accent-purple-dark: #764ba2;
  --text-dark: #1d1d1f;
  --text-medium: #6e6e73;
  --text-light: #86868b;
  --bg-soft: #f5f5f7;
  --bg-light: #f7f9fa;
  --border-color: #eaecef;
  --success-green: #52c41a;
  --warning-yellow: #faad14;
  --danger-red: #f5222d;
  --white: #ffffff;
  --card-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  --card-shadow-hover: 0 8px 24px rgba(0, 0, 0, 0.12);
  --transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background-color: var(--bg-soft);
  color: var(--text-dark);
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
  line-height: 1.6;
  padding: 2rem;
  padding-top: 9rem; /* 为固定导航栏留出空间 */
  scroll-behavior: smooth;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.container {
  max-width: 144rem;
  margin: 0 auto;
}

.page-container {
  margin-bottom: 5rem;
  border-radius: 1.6rem;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  background-color: var(--white);
}

.page-title {
  padding: 1.5rem 3rem;
  background-color: #e6f7ff;
  border-bottom: 1px solid var(--border-color);
  font-size: 1.8rem;
  font-weight: 600;
  color: var(--primary-color);
  display: flex;
  align-items: center;
}

.page-title i {
  margin-right: 1rem;
  font-size: 2rem;
}

/* 导航样式 */
.navbar {
  display: flex;
  align-items: center;
  padding: 0 3rem;
  height: 7rem;
  background-color: var(--white);
  border-bottom: 1px solid var(--border-color);
  justify-content: space-between;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-dark);
  font-weight: 600;
  font-size: 2rem;
  height: 100%;
  padding: 0 1rem;
}

.logo-icon {
  margin-right: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-icon .book {
  fill: var(--primary-color);
}

.nav-links {
  display: flex;
  list-style: none;
  gap: 3rem;
}

.nav-link {
  text-decoration: none;
  color: var(--text-medium);
  font-size: 1.6rem;
  font-weight: 500;
  padding: 1rem 0;
  position: relative;
  transition: var(--transition);
}

.nav-link:hover,
.nav-link.active {
  color: var(--primary-color);
}

.nav-link.active::after {
  content: '';
  position: absolute;
  bottom: -1rem;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: var(--primary-color);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.search-bar {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 1.5rem;
  color: var(--text-light);
  font-size: 1.4rem;
}

.search-bar input {
  padding: 1rem 1.5rem 1rem 4rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  width: 25rem;
  transition: var(--transition);
}

.search-bar input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(10, 132, 255, 0.1);
}

/* 用户面板样式 */
.user-panel {
  position: relative;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.notification-bell {
  position: relative;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
}

.notification-bell:hover {
  background-color: rgba(10, 132, 255, 0.1);
}

.notification-bell i {
  font-size: 1.6rem;
  color: var(--text-medium);
  transition: color 0.3s ease;
}

.notification-bell:hover i {
  color: var(--primary-color);
}

.notification-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: linear-gradient(135deg, #ff4d4f, #ff7875);
  color: white;
  font-size: 0.7rem;
  font-weight: 600;
  padding: 0.15rem 0.4rem;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(255, 77, 79, 0.4);
  border: 2px solid white;
  line-height: 1.2;
  transform: translate(25%, -25%);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: translate(25%, -25%) scale(1);
  }
  50% {
    transform: translate(25%, -25%) scale(1.1);
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: rgba(10, 132, 255, 0.1);
  padding: 0.5rem 1rem;
  border-radius: 2rem;
  transition: all 0.3s ease;
}

.user-info:hover {
  background-color: rgba(10, 132, 255, 0.2);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.user-name {
  color: var(--text-dark);
  font-weight: 500;
  font-size: 1.4rem;
}

.logout-btn {
  background: none;
  border: none;
  color: var(--text-light);
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.2rem 0.5rem;
  border-radius: 0.4rem;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.logout-btn:hover {
  background-color: rgba(245, 34, 45, 0.1);
  color: var(--danger-red);
}

.auth-buttons {
  display: flex;
  gap: 1rem;
  align-items: baseline;
  justify-content: center;
}

.btn {
  padding: 0 2.5rem;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  font-weight: 500;
  cursor: pointer;
  transition: var(--transition);
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  min-width: unset;
  height: 4rem;
  line-height: 1;
  vertical-align: middle;
}

.btn-primary {
  background-color: var(--primary-color);
  color: var(--white);
  border: 1px solid var(--primary-color);
  box-sizing: border-box;
  height: 4rem;
  line-height: 3.8rem;
}

.btn-primary:hover {
  background-color: var(--secondary-color);
}

.btn-outline {
  background-color: transparent;
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
  box-sizing: border-box;
  height: 4rem;
  line-height: 3.8rem;
}

.btn-outline:hover {
  background-color: var(--primary-color);
  color: var(--white);
}

/* Hero区域样式 */
.hero {
  padding: 6rem 3rem;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: var(--white);
}

.hero-title {
  font-size: 4rem;
  font-weight: 700;
  margin-bottom: 2rem;
  line-height: 1.2;
}

.hero-subtitle {
  font-size: 1.8rem;
  margin-bottom: 4rem;
  opacity: 0.9;
  max-width: 80rem;
  margin-left: auto;
  margin-right: auto;
}

.search-box {
  display: flex;
  max-width: 60rem;
  margin: 0 auto;
  background: var(--white);
  border-radius: 1rem;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.search-box input {
  flex: 1;
  padding: 2rem;
  border: none;
  font-size: 1.6rem;
  outline: none;
}

.search-box button {
  padding: 0 3rem;
  background-color: var(--primary-color);
  color: var(--white);
  border: none;
  font-size: 1.6rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
}

.search-box button:hover {
  background-color: var(--secondary-color);
}

/* 轮播图区域样式 */
.carousel-section {
  padding: 3rem;
  background: var(--white);
}

.carousel-container {
  max-width: 120rem;
  margin: 0 auto;
  position: relative;
}

.carousel-wrapper {
  position: relative;
  width: 100%;
  height: 40rem;
  overflow: hidden;
  border-radius: 1.6rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.carousel-slides {
  display: flex;
  transition: transform 0.5s ease-in-out;
  height: 100%;
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
  cursor: pointer;
}

.carousel-slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), transparent);
  color: var(--white);
  padding: 3rem;
  text-align: left;
}

.carousel-caption h3 {
  font-size: 2.4rem;
  margin-bottom: 1rem;
  font-weight: 600;
}

.carousel-caption p {
  font-size: 1.6rem;
  opacity: 0.9;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.9);
  border: none;
  width: 4.5rem;
  height: 4.5rem;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  color: var(--text-dark);
  transition: var(--transition);
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.carousel-btn:hover {
  background: var(--white);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.carousel-btn-prev {
  left: 2rem;
}

.carousel-btn-next {
  right: 2rem;
}

.carousel-indicators {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 1rem;
  z-index: 10;
}

.indicator {
  width: 1rem;
  height: 1rem;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: var(--transition);
}

.indicator.active {
  background: var(--white);
  width: 2.5rem;
  border-radius: 0.5rem;
}

.carousel-empty {
  height: 20rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-medium);
  border: 2px dashed var(--border-color);
  border-radius: 1.6rem;
}

.carousel-empty i {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.carousel-admin-panel {
  margin-top: 2rem;
  display: flex;
  gap: 1rem;
  justify-content: center;
  align-items: stretch;
}

.carousel-admin-panel .btn {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 3.8rem;
  padding: 0 1.2rem;
  font-size: 1.4rem;
  gap: 0.5rem;
  min-width: auto;
  width: auto;
  margin: 0;
  box-sizing: border-box;
  line-height: 1;
  flex-shrink: 0;
}

.carousel-admin-panel .btn-primary {
  height: 3.8rem;
  line-height: 1;
  border: 1px solid var(--primary-color);
  box-sizing: border-box;
}

.carousel-admin-panel .btn-outline {
  height: 3.8rem;
  line-height: 1;
  border: 1px solid var(--primary-color);
  box-sizing: border-box;
}

/* 轮播图上传弹窗样式 */
.carousel-upload-modal {
  max-width: 60rem;
}

.image-preview {
  margin-top: 1.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  max-height: 30rem;
  object-fit: contain;
}

.form-hint {
  font-size: 1.2rem;
  color: var(--text-medium);
  margin-top: 0.5rem;
}

/* 轮播图管理弹窗样式 */
.carousel-manage-modal {
  max-width: 80rem;
}

.carousel-list {
  max-height: 50rem;
  overflow-y: auto;
}

.carousel-item-manage {
  display: flex;
  align-items: center;
  gap: 2rem;
  padding: 1.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  margin-bottom: 1rem;
}

.carousel-item-preview {
  flex: 1;
  display: flex;
  gap: 1.5rem;
  align-items: center;
}

.carousel-item-preview img {
  width: 12rem;
  height: 8rem;
  object-fit: cover;
  border-radius: 0.6rem;
}

.carousel-item-info h4 {
  font-size: 1.6rem;
  margin-bottom: 0.5rem;
  color: var(--text-dark);
}

.carousel-item-info p {
  font-size: 1.4rem;
  color: var(--text-medium);
}

.carousel-item-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-icon {
  width: 3.5rem;
  height: 3.5rem;
  border: 1px solid var(--border-color);
  background: var(--white);
  border-radius: 0.6rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  color: var(--text-dark);
  transition: var(--transition);
}

.btn-icon:hover:not(:disabled) {
  background: var(--bg-light);
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.btn-icon:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-icon.btn-danger:hover:not(:disabled) {
  background: var(--danger-red);
  border-color: var(--danger-red);
  color: var(--white);
}

/* 核心功能区域样式 */
.features {
  padding: 6rem 3rem;
}

.section-title {
  font-size: 3rem;
  text-align: center;
  margin-bottom: 4rem;
  color: var(--text-dark);
}

/* Quick Actions - Enhanced */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(22rem, 1fr));
  gap: 2.4rem;
  margin-bottom: 4rem;
}

.action-card {
  background: white;
  border-radius: 1.6rem;
  padding: 2.8rem 2.4rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 2px solid transparent;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
}

.action-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.4), transparent);
  transition: left 0.6s;
}

.action-card:hover::before {
  left: 100%;
}

.action-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
  border-color: var(--primary-color);
}

.action-card .icon-box {
  width: 6.4rem;
  height: 6.4rem;
  margin: 0 auto 2rem;
  border-radius: 1.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 3rem;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  color: var(--primary-color);
  transition: var(--transition);
}

.action-card:hover .icon-box {
  transform: scale(1.1) rotate(5deg);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.card-body {
  padding: 3rem;
}

.card-icon {
  font-size: 3rem;
  color: var(--primary-color);
  margin-bottom: 1.5rem;
}

.card-title {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: var(--text-dark);
}

.card-text {
  font-size: 1.4rem;
  color: var(--text-medium);
  line-height: 1.6;
  margin-bottom: 2rem;
}

/* 学习资源页面样式 */
.three-column-layout {
  display: grid;
  grid-template-columns: 28rem 1fr 32rem;
  gap: 3rem;
  padding: 3rem;
}

.sidebar {
  background: linear-gradient(180deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 1.2rem;
  padding: 2.4rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.sidebar-header {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 2rem;
  color: var(--text-dark);
  padding-bottom: 1rem;
  border-bottom: 2px solid rgba(10, 132, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.tree-nav {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.tree-node {
  display: flex;
  align-items: center;
  padding: 1rem 1.5rem;
  border-radius: 0.8rem;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  color: var(--text-medium);
  border-left: 3px solid transparent;
  position: relative;
}

.tree-node:hover {
  border-left-color: var(--primary-color);
  background: linear-gradient(90deg, rgba(10, 132, 255, 0.05) 0%, transparent 100%);
  transform: translateX(4px);
  color: var(--primary-color);
}

.tree-node.active {
  border-left-color: var(--primary-color);
  background: linear-gradient(90deg, rgba(10, 132, 255, 0.1) 0%, transparent 100%);
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.1);
  color: var(--primary-color);
  font-weight: 600;
}

.tree-node i {
  margin-right: 1rem;
  font-size: 1.4rem;
}

.tree-node-label {
  flex: 1;
  font-size: 1.4rem;
  font-weight: 500;
}

.tree-node-count {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.tree-subnodes {
  margin-left: 2rem;
  border-left: 2px solid rgba(10, 132, 255, 0.1);
  padding-left: 1rem;
  margin-top: 0.5rem;
  margin-bottom: 0.5rem;
}

.tree-subnodes .tree-node {
  padding: 0.8rem 1rem;
}

.main-content {
  min-height: 60rem;
  padding-top: 9rem; /* 为固定导航栏留出空间 */
}

.content-header {
  margin-bottom: 3rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.filter-section {
  display: flex;
  gap: 1rem;
  flex-wrap: nowrap; /* 确保按钮横向排列，不换行 */
  align-items: center;
}

.sort-section {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.my-resource-sub-filter {
  display: flex;
  gap: 0.75rem;
  margin-top: 1rem;
  padding: 1rem;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 1rem 1.8rem;
  border: 2px solid rgba(0, 0, 0, 0.08);
  border-radius: 1rem;
  font-size: 1.4rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  color: var(--text-medium);
  background: #ffffff;
  position: relative;
  overflow: hidden;
}

.filter-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(10, 132, 255, 0.1);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.filter-btn:hover::before {
  width: 300px;
  height: 300px;
}

.filter-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.15);
}

.filter-btn.active {
  background: linear-gradient(135deg, var(--primary-color) 0%, #764ba2 100%);
  color: #ffffff;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(10, 132, 255, 0.3);
  transform: translateY(-2px);
}

/* 上传资源按钮特殊样式 */
.upload-resource-btn {
  background-color: #28a745;
  color: var(--white);
  border-color: #28a745;
  font-weight: 600;
  margin-left: auto; /* 自动靠右对齐 */
}

.upload-resource-btn:hover {
  background-color: #218838;
  border-color: #1e7e34;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(40, 167, 69, 0.3);
}

.upload-resource-btn i {
  font-size: 1.1em;
}

/* 上传资源按钮特殊样式 */
.upload-resource-btn {
  background-color: #28a745;
  color: var(--white);
  border-color: #28a745;
  font-weight: 600;
  margin-left: auto; /* 自动靠右对齐 */
}

.upload-resource-btn:hover {
  background-color: #218838;
  border-color: #1e7e34;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(40, 167, 69, 0.3);
}

.upload-resource-btn i {
  font-size: 1.1em;
}

.sort-select {
  padding: 1rem 1.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  background-color: var(--white);
  cursor: pointer;
}

/* 资源搜索框 */
.resource-search-box {
  margin-bottom: 2.4rem;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  background: #ffffff;
  border-radius: 1.2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.search-input-wrapper:focus-within {
  box-shadow: 0 4px 16px rgba(10, 132, 255, 0.15);
  border-color: var(--primary-color);
}

.search-input-wrapper .search-icon {
  position: absolute;
  left: 1.8rem;
  color: var(--text-light);
  font-size: 1.6rem;
  z-index: 1;
  transition: color 0.3s ease;
}

.search-input-wrapper:focus-within .search-icon {
  color: var(--primary-color);
}

.search-input {
  width: 100%;
  padding: 1.4rem 1.8rem 1.4rem 5rem;
  border: none;
  border-radius: 1.2rem;
  font-size: 1.4rem;
  transition: all 0.3s ease;
  background: transparent;
}

.search-input:focus {
  outline: none;
}

.clear-search-btn {
  position: absolute;
  right: 1.5rem;
  background: none;
  border: none;
  color: var(--text-light);
  cursor: pointer;
  padding: 0.5rem;
  font-size: 1.2rem;
  transition: var(--transition);
}

.clear-search-btn:hover {
  color: var(--text-dark);
}

/* 资源列表 */
.resource-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.resource-cards {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.resource-card {
  display: flex;
  align-items: flex-start;
  padding: 2.4rem;
  background: linear-gradient(135deg, #ffffff 0%, #fafbfc 100%);
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 1.6rem;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  gap: 2rem;
  position: relative;
  overflow: hidden;
}

.resource-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, var(--primary-color) 0%, #764ba2 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.resource-card:hover {
  border-color: rgba(10, 132, 255, 0.2);
  box-shadow: 0 8px 24px rgba(10, 132, 255, 0.12);
  transform: translateY(-4px);
}

.resource-card:hover::before {
  opacity: 1;
}

/* Resource Items - Enhanced */
.resource-item-v2 {
  display: flex;
  align-items: center;
  padding: 2rem;
  background: white;
  border-radius: 1.4rem;
  margin-bottom: 1.6rem;
  cursor: pointer;
  transition: var(--transition);
  border: 2px solid var(--border-color);
  gap: 1.8rem;
}

.resource-item-v2:hover {
  border-color: var(--primary-color);
  box-shadow: 0 8px 24px rgba(10, 132, 255, 0.12);
  transform: translateX(8px);
}

.resource-item-v2 .res-icon {
  width: 5.6rem;
  height: 5.6rem;
  border-radius: 1.2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  flex-shrink: 0;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  color: var(--primary-color);
  transition: var(--transition);
}

.resource-item-v2:hover .res-icon {
  transform: scale(1.1) rotate(-5deg);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.resource-item-v2 .res-content {
  flex: 1;
}

.resource-item-v2 h4 {
  font-size: 1.7rem;
  font-weight: 700;
  color: var(--text-dark);
  margin-bottom: 1rem;
  line-height: 1.4;
  letter-spacing: -0.2px;
  transition: var(--transition);
}

.resource-item-v2:hover h4 {
  color: var(--primary-color);
}

.resource-item-v2 .res-meta {
  display: flex;
  gap: 1.6rem;
  align-items: center;
  font-size: 1.3rem;
  color: var(--text-medium);
}

.resource-item-v2 .res-meta .tag {
  padding: 0.4rem 1.2rem;
  background: var(--bg-light);
  border-radius: 0.6rem;
  font-size: 1.2rem;
  font-weight: 600;
  transition: var(--transition);
}

.resource-item-v2:hover .res-meta .tag {
  background: #e6f7ff;
  color: var(--primary-color);
}

/* AI标签特殊样式 */
.resource-item-v2 .res-meta .ai-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.85; }
}

/* 资源类型图标 */
.resource-icon {
  width: 6rem;
  height: 6rem;
  border-radius: 1.4rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.6rem;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.resource-card:hover .resource-icon {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.resource-icon.type-video {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.resource-icon.type-document {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.resource-icon.type-exercise {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.resource-icon.type-image {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.resource-icon.type-other {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

/* 资源内容 */
.resource-content {
  flex: 1;
  min-width: 0;
}

.resource-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1rem;
  gap: 1rem;
}

.resource-title {
  font-size: 1.8rem;
  font-weight: 600;
  margin: 0;
  flex: 1;
}

.resource-title a {
  color: var(--text-dark);
  text-decoration: none;
  transition: var(--transition);
}

.resource-title a:hover {
  color: var(--primary-color);
}

.resource-actions {
  display: flex;
  gap: 0.5rem;
  flex-shrink: 0;
}

.action-btn {
  width: 3.2rem;
  height: 3.2rem;
  border: 1px solid var(--border-color);
  border-radius: 0.6rem;
  background: var(--white);
  color: var(--text-medium);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: var(--transition);
}

.action-btn:hover {
  background: var(--primary-color);
  color: var(--white);
  border-color: var(--primary-color);
}

.resource-description {
  font-size: 1.4rem;
  color: var(--text-medium);
  margin-bottom: 1rem;
  line-height: 1.6;
}

/* 资源标签 */
.resource-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.8rem;
  margin-bottom: 1rem;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1.2rem;
  background: linear-gradient(135deg, rgba(10, 132, 255, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  border-radius: 2rem;
  font-size: 1.2rem;
  color: var(--text-medium);
  border: 1px solid rgba(10, 132, 255, 0.1);
  transition: all 0.3s ease;
  font-weight: 500;
}

.tag-item:hover {
  background: linear-gradient(135deg, rgba(10, 132, 255, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.2);
}

.tag-item i {
  font-size: 1rem;
  color: var(--primary-color);
}

.tag-more {
  display: inline-flex;
  align-items: center;
  padding: 0.4rem 1rem;
  color: var(--text-light);
  font-size: 1.2rem;
}

/* 资源元信息 */
.resource-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.2rem;
  color: var(--text-medium);
}

.meta-item i {
  color: var(--text-light);
}

/* 资源统计 */
.resource-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border-color);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.2rem;
  color: var(--text-light);
}

.stat-item i {
  color: var(--text-light);
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 4rem 2rem;
}

.loading-spinner {
  font-size: 3rem;
  color: var(--primary-color);
  margin-bottom: 1rem;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 8rem 2rem;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 1.6rem;
  border: 2px dashed rgba(0, 0, 0, 0.08);
}

.empty-icon {
  font-size: 8rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 2rem;
  opacity: 0.6;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-20px); }
}

.empty-state h3 {
  font-size: 2.4rem;
  color: var(--text-dark);
  margin-bottom: 1rem;
  font-weight: 700;
}

.empty-state p {
  font-size: 1.5rem;
  color: var(--text-medium);
  margin-bottom: 2rem;
  line-height: 1.6;
}

.btn-upload-empty {
  padding: 1.2rem 2.4rem;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  display: inline-flex;
  align-items: center;
  gap: 0.8rem;
}

.btn-upload-empty:hover {
  background: #218838;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(40, 167, 69, 0.3);
}

/* Tabs - Enhanced with Clean Design */
.tabs-header {
  display: flex;
  gap: 0.8rem;
  margin-bottom: 2.4rem;
  border-bottom: none;
  padding-bottom: 0;
}

.tab-btn {
  padding: 1rem 2rem;
  background: #f7fafc;
  border: none;
  border-radius: 0.8rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 1.4rem;
  font-weight: 600;
  color: #718096;
  white-space: nowrap;
}

.tab-btn:hover {
  background: #edf2f7;
  color: #4a5568;
  transform: translateY(-2px);
}

.tab-btn.active {
  background: white;
  color: #2d3748;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
  margin-top: 4rem;
  padding: 2.4rem;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 1.2rem;
}

.page-btn {
  padding: 1.2rem 2.4rem;
  border: 2px solid rgba(0, 0, 0, 0.08);
  border-radius: 1rem;
  background: #ffffff;
  color: var(--text-dark);
  font-size: 1.4rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.page-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, var(--primary-color) 0%, #764ba2 100%);
  color: #ffffff;
  border-color: transparent;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 1.4rem;
  color: var(--text-medium);
  font-weight: 500;
}

/* 答疑解惑分页样式 */
.qa-pagination-wrapper {
  margin-top: 3rem;
  padding: 2rem 0;
}

.qa-pagination-wrapper .pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0.8rem;
  margin-bottom: 1.5rem;
}

.page-numbers {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.page-number-btn {
  min-width: 4rem;
  height: 4rem;
  padding: 0 1.2rem;
  border: 2px solid rgba(0, 0, 0, 0.08);
  border-radius: 0.8rem;
  background: #ffffff;
  color: var(--text-dark);
  font-size: 1.4rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.page-number-btn:hover:not(:disabled):not(.active):not(.ellipsis) {
  background: linear-gradient(135deg, var(--primary-color) 0%, #764ba2 100%);
  color: #ffffff;
  border-color: transparent;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.page-number-btn.active {
  background: linear-gradient(135deg, var(--primary-color) 0%, #764ba2 100%);
  color: #ffffff;
  border-color: transparent;
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
  font-weight: 600;
}

.page-number-btn.ellipsis {
  cursor: default;
  border: none;
  background: transparent;
  box-shadow: none;
  color: var(--text-light);
}

.page-number-btn.ellipsis:hover {
  background: transparent;
  transform: none;
  box-shadow: none;
}

.page-number-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
  padding: 1.5rem 2rem;
  background: #f8f9fa;
  border-radius: 0.8rem;
}

.pagination-info .page-info {
  font-size: 1.3rem;
  color: var(--text-medium);
  font-weight: 500;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.page-size-selector label {
  font-size: 1.3rem;
  color: var(--text-medium);
  font-weight: 500;
}

.page-size-select {
  padding: 0.6rem 1.2rem;
  border: 2px solid rgba(0, 0, 0, 0.08);
  border-radius: 0.6rem;
  background: #ffffff;
  color: var(--text-dark);
  font-size: 1.3rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  outline: none;
}

.page-size-select:hover {
  border-color: var(--primary-color);
}

.page-size-select:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
}

/* 旧样式保留（兼容） */
.item-card {
  display: flex;
  align-items: center;
  padding: 2rem;
  background: var(--white);
  border: 1px solid var(--border-color);
  border-radius: 1rem;
  transition: var(--transition);
}

.item-card:hover {
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.1);
}

.item-prefix {
  font-size: 2rem;
  font-weight: 700;
  color: var(--primary-color);
  margin-right: 2rem;
  min-width: 4rem;
}

.item-main {
  flex: 1;
}

.item-title {
  font-size: 1.6rem;
  margin-bottom: 1rem;
}

.item-title a {
  color: var(--text-dark);
  text-decoration: none;
  transition: var(--transition);
}

.item-title a:hover {
  color: var(--primary-color);
}

.item-meta {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
}

.tag {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 1.2rem;
  color: var(--text-light);
}

.difficulty-easy {
  color: var(--success-green);
  font-weight: 600;
}

.difficulty-medium {
  color: var(--warning-yellow);
  font-weight: 600;
}

.difficulty-hard {
  color: var(--danger-red);
  font-weight: 600;
}

.side-panel {
  background: linear-gradient(180deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 1.2rem;
  padding: 2.4rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 2rem;
}

.side-header {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  color: var(--text-dark);
  padding-bottom: 1rem;
  border-bottom: 2px solid rgba(10, 132, 255, 0.1);
}



.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-bottom: 3rem;
}

.stat-card {
  background: var(--white);
  padding: 1.5rem;
  border-radius: 0.8rem;
  text-align: center;
  box-shadow: var(--card-shadow);
}

.stat-number {
  font-size: 2.4rem;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 0.5rem;
}

.stat-label {
  font-size: 1.2rem;
  color: var(--text-light);
}

.resource-list-side {
  list-style: none;
}

.resource-item {
  display: flex;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid var(--border-color);
}

.resource-index {
  width: 2.4rem;
  height: 2.4rem;
  background: var(--primary-color);
  color: var(--white);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  font-weight: 600;
  margin-right: 1rem;
}

.resource-name {
  flex: 1;
  font-size: 1.4rem;
  color: var(--text-dark);
}

.resource-difficulty {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.resource-title {
  flex: 1;
}

.difficulty-easy-bg {
  background: rgba(82, 196, 26, 0.1);
  color: var(--success-green);
}

.difficulty-medium-bg {
  background: rgba(250, 173, 20, 0.1);
  color: var(--warning-yellow);
}

.difficulty-hard-bg {
  background: rgba(245, 34, 45, 0.1);
  color: var(--danger-red);
}

/* Q&A页面样式 */
.qa-top {
  padding: 3rem;
  border-bottom: 1px solid var(--border-color);
}

.qa-actions {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 2rem;
  margin-bottom: 3rem;
  flex-wrap: wrap; /* 允许整体换行，但筛选按钮内部不换行 */
}

.qa-stats {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 3rem;
  align-items: center;
}

.stat-chart {
  height: 20rem;
}

.stat-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 2rem;
}

.stat-item {
  text-align: center;
  padding: 1.5rem;
  background: var(--bg-light);
  border-radius: 0.8rem;
}

.stat-item .stat-number {
  font-size: 2.4rem;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 0.5rem;
}

.stat-item .stat-label {
  font-size: 1.2rem;
  color: var(--text-light);
}

.qa-list {
  padding: 3rem;
}

.question-item {
  display: flex;
  gap: 2rem;
  padding: 2rem 0;
  border-bottom: 1px solid var(--border-color);
}

.question-votes {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  min-width: 6rem;
}

.question-sequence {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 6rem;
}

.sequence-number {
  font-size: 1.8rem;
  font-weight: 600;
  color: var(--text-dark);
}



.question-content {
  flex: 1;
}

.question-title {
  font-size: 1.8rem;
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.question-title a {
  color: var(--text-dark);
  text-decoration: none;
  transition: var(--transition);
}

.question-title a:hover {
  color: var(--primary-color);
}

.status-badge {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.status-badge.solved {
  background: rgba(82, 196, 26, 0.1);
  color: var(--success-green);
}

.status-badge.unsolved {
  background: rgba(250, 173, 20, 0.1);
  color: var(--warning-yellow);
}

.question-excerpt {
  font-size: 1.4rem;
  color: var(--text-medium);
  line-height: 1.6;
  margin-bottom: 1.5rem;
}

.question-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
}

.tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.tags .tag {
  background: rgba(10, 132, 255, 0.1);
  color: var(--primary-color);
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 500;
}

.meta-info {
  display: flex;
  gap: 1.5rem;
  font-size: 1.2rem;
  color: var(--text-light);
}

.meta-info span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

/* 简洁的快速操作卡片 - 参考图片风格 */
.clean-actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 2rem;
  margin-top: 2rem;
}

.clean-card {
  background: white;
  border-radius: 1.2rem;
  padding: 2.4rem 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid #f0f0f5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.clean-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border-color: #e0e0eb;
}

.clean-icon {
  width: 5.6rem;
  height: 5.6rem;
  border-radius: 1.2rem;
  margin: 0 auto 1.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  color: white;
  transition: all 0.3s ease;
}

.clean-card:hover .clean-icon {
  transform: scale(1.1);
}

/* 柔和的图标背景色 */
.purple-bg {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.orange-bg {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.green-bg {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.blue-bg {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.clean-card h4 {
  font-size: 1.6rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 0.6rem;
}

.clean-card p {
  font-size: 1.3rem;
  color: #718096;
  margin: 0;
}

@media (max-width: 1024px) {
  .clean-actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .clean-actions-grid {
    grid-template-columns: 1fr;
  }
}

/* 简洁的推荐卡片列表 */
.clean-recommend-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.6rem;
  margin-top: 2rem;
}

.clean-recommend-card {
  background: white;
  border-radius: 1.2rem;
  padding: 2rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid #f0f0f5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: relative;
}

.clean-recommend-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border-color: #e0e0eb;
}

/* AI卡片特殊样式 */
.clean-recommend-card.ai-card {
  border-color: #e6e6ff;
  background: linear-gradient(135deg, #ffffff 0%, #f8f8ff 100%);
}

.clean-recommend-card.ai-card:hover {
  border-color: #667eea;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
}

/* AI徽章 */
.ai-badge {
  position: absolute;
  top: 1.2rem;
  right: 1.2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0.4rem 0.8rem;
  border-radius: 0.6rem;
  font-size: 1.1rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.recommend-icon {
  width: 4.8rem;
  height: 4.8rem;
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
  color: white;
  margin-bottom: 1.2rem;
  transition: all 0.3s ease;
}

.clean-recommend-card:hover .recommend-icon {
  transform: scale(1.1);
}

.recommend-info h5 {
  font-size: 1.5rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 0.8rem;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommend-meta {
  display: flex;
  align-items: center;
  gap: 1.2rem;
  font-size: 1.2rem;
}

.view-count {
  color: #718096;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.subject-tag {
  padding: 0.3rem 0.8rem;
  background: #f7fafc;
  border-radius: 0.4rem;
  color: #4a5568;
  font-weight: 500;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #718096;
}

.loading-state i {
  font-size: 3rem;
  margin-bottom: 1rem;
  color: #667eea;
}

.loading-state p {
  font-size: 1.4rem;
  margin: 0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #a0aec0;
}

.empty-state i {
  font-size: 4rem;
  margin-bottom: 1.2rem;
  color: #cbd5e0;
}

.empty-state p {
  font-size: 1.5rem;
  font-weight: 600;
  color: #718096;
  margin: 0 0 0.6rem 0;
}

.empty-state span {
  font-size: 1.3rem;
  color: #a0aec0;
}

.empty-state.special i {
  color: #ffc107;
}

@media (max-width: 768px) {
  .clean-recommend-list {
    grid-template-columns: 1fr;
  }
}

/* 现代化的学习统计卡片 */
.modern-stats-card {
  background: white;
  border-radius: 1.6rem;
  padding: 2.4rem;
  margin-bottom: 2.4rem;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2.4rem;
}

.stats-header h3 {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2d3748;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  margin: 0;
}

.stats-header h3 i {
  color: #667eea;
}

.refresh-btn {
  width: 3.2rem;
  height: 3.2rem;
  border-radius: 0.8rem;
  border: none;
  background: #f7fafc;
  color: #718096;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.refresh-btn:hover {
  background: #e6f7ff;
  color: #667eea;
  transform: rotate(180deg);
}

/* Progress Row with Chart and Mini Stats */
.progress-row {
  display: flex;
  gap: 1.6rem;
  margin-bottom: 1.6rem;
}

/* Circular Progress Chart */
.circular-progress {
  position: relative;
  width: 12rem;
  height: 12rem;
  flex-shrink: 0;
}

.progress-ring {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.progress-ring-bg {
  fill: none;
  stroke: #f0f0f5;
  stroke-width: 8;
}

.progress-ring-fill {
  fill: none;
  stroke: url(#progress-gradient);
  stroke-width: 8;
  stroke-linecap: round;
  stroke-dasharray: 326.73; /* 2 * PI * 52 */
  transition: stroke-dashoffset 1s ease;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.progress-value {
  font-size: 3.2rem;
  font-weight: 700;
  color: #667eea;
  line-height: 1;
  margin-bottom: 0.4rem;
}

.progress-label {
  font-size: 1.2rem;
  color: #718096;
  font-weight: 500;
}

/* Mini Stats Grid */
.stats-mini-grid {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.mini-stat {
  background: #f7fafc;
  border-radius: 1rem;
  padding: 1.2rem;
  display: flex;
  align-items: center;
  gap: 1.2rem;
  transition: all 0.3s ease;
}

.mini-stat:hover {
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.mini-icon {
  width: 4rem;
  height: 4rem;
  border-radius: 0.8rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.6rem;
  color: white;
  flex-shrink: 0;
}

.mini-icon.purple {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.mini-icon.orange {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.mini-info {
  flex: 1;
}

.mini-value {
  font-size: 2rem;
  font-weight: 700;
  color: #2d3748;
  line-height: 1;
  margin-bottom: 0.2rem;
}

.mini-label {
  font-size: 1.1rem;
  color: #718096;
  font-weight: 500;
}

/* Mini Trend Chart Section */
.mini-trend {
  margin-top: 1.6rem;
  padding-top: 1.6rem;
  border-top: 1px solid #f0f0f5;
}

.trend-label {
  font-size: 1.3rem;
  font-weight: 600;
  color: #4a5568;
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.trend-label i {
  color: #667eea;
}

.score-mini-chart {
  height: 80px;
  width: 100%;
}

/* No Data Hint */
.no-data-hint {
  text-align: center;
  padding: 1.6rem;
  margin-top: 1.6rem;
  background: #f7fafc;
  border-radius: 0.8rem;
  color: #a0aec0;
  font-size: 1.3rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.6rem;
}

.no-data-hint i {
  font-size: 1.6rem;
  color: #cbd5e0;
}

/* Remove old stat item styles */
.stats-grid-modern,
.modern-stat-item,
.stat-icon,
.stat-info,
.stat-value {
  display: none !important;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .three-column-layout {
    grid-template-columns: 25rem 1fr 30rem;
    gap: 2rem;
  }
}

@media (max-width: 992px) {
  .three-column-layout {
    grid-template-columns: 1fr;
    gap: 3rem;
  }
  
  .qa-stats {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
  
  .stat-info {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    height: auto;
    padding: 2rem;
    gap: 2rem;
  }
  
  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
    gap: 1.5rem;
  }
  
  .nav-actions {
    flex-direction: column;
    gap: 1.5rem;
    width: 100%;
  }
  
  .search-bar input {
    width: 100%;
  }
  
  .auth-buttons {
    width: 100%;
    justify-content: center;
  }
  
  .hero-title {
    font-size: 3rem;
  }
  
  .feature-cards {
    grid-template-columns: 1fr;
  }
  
  .section-header {
    flex-direction: column;
    gap: 2rem;
    align-items: stretch;
  }
  
  .filter-section {
    flex-wrap: nowrap; /* 保持横向排列 */
    justify-content: flex-start;
    overflow-x: auto; /* 如果空间不够，允许横向滚动 */
  }
  
  .upload-resource-btn {
    margin-left: 0; /* 在小屏幕上取消自动靠右 */
    width: 100%;
    justify-content: center;
  }
  
  .qa-actions {
    flex-direction: column;
    gap: 2rem;
  }
  
  .question-item {
    flex-direction: column;
    gap: 1.5rem;
  }
  
  .question-votes {
    flex-direction: row;
    justify-content: center;
  }
  
  .question-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .stat-info {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  body {
    padding: 1rem;
  }
  
  .page-container {
    margin-bottom: 2rem;
  }
  
  .hero {
    padding: 4rem 2rem;
  }
  
  .hero-title {
    font-size: 2.4rem;
  }
  
  .features {
    padding: 4rem 2rem;
  }
  
  .three-column-layout {
    padding: 2rem;
  }
  
  .qa-top,
  .qa-list {
    padding: 2rem;
  }
  
  .stat-info {
    grid-template-columns: 1fr;
  }
}

/* 加载和空状态 */
.loading-container {
  text-align: center;
  padding: 4rem;
  color: var(--text-medium);
  font-size: 1.6rem;
}

.loading-container i {
  font-size: 2.4rem;
  margin-right: 1rem;
}

.empty-state {
  text-align: center;
  padding: 6rem 2rem;
  color: var(--text-light);
}

.empty-state i {
  font-size: 4.8rem;
  margin-bottom: 2rem;
  color: var(--text-light);
  opacity: 0.5;
}

.empty-state p {
  font-size: 1.6rem;
}

/* 提问弹窗样式 */
.modal-overlay {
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
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.ask-modal {
  background: var(--white);
  border-radius: 1.6rem;
  width: 90%;
  max-width: 70rem;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(3rem);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.hero-greeting {
  font-size: 3.6rem;
  font-weight: 800;
  margin-bottom: 1.5rem;
  letter-spacing: -0.8px;
  position: relative;
  z-index: 1;
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.hero-greeting .wave {
  display: inline-block;
  animation: wave 2s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% { transform: rotate(0deg); }
  25% { transform: rotate(20deg); }
  75% { transform: rotate(-10deg); }
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 2.4rem 3rem;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h2 {
  font-size: 2.4rem;
  font-weight: 600;
  color: var(--text-dark);
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 2rem;
  color: var(--text-light);
  cursor: pointer;
  padding: 0.5rem;
  transition: var(--transition);
}

.modal-close:hover {
  color: var(--text-dark);
}

.modal-body {
  padding: 3rem;
}

.modal-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
  padding: 2rem 3rem;
  border-top: 1px solid var(--border-color);
  text-align: center;
}

.modal-footer .btn.btn-outline,
.modal-footer .btn.btn-primary {
  flex: 0 0 auto;
  min-width: 12rem;
  width: auto;
  margin: 0;
}

.modal-footer .btn {
  flex: 0 0 auto;
  min-width: 10rem;
  width: auto;
}

.form-group {
  margin-bottom: 2.4rem;
}

.form-group label {
  display: block;
  font-size: 1.4rem;
  font-weight: 500;
  color: var(--text-dark);
  margin-bottom: 0.8rem;
}

.form-group .required {
  color: var(--danger-red);
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 1.2rem 1.6rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.6rem;
  font-family: inherit;
  transition: var(--transition);
  background: var(--white);
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
}

.form-textarea {
  resize: vertical;
  min-height: 12rem;
}

.tags-input-container {
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  padding: 1rem;
  min-height: 5rem;
  background: var(--white);
}

.tags-display {
  display: flex;
  flex-wrap: wrap;
  gap: 0.8rem;
  margin-bottom: 0.8rem;
}

.tag-input {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: var(--primary-color);
  color: var(--white);
  border-radius: 1.6rem;
  font-size: 1.4rem;
}

.tag-remove {
  background: none;
  border: none;
  color: var(--white);
  cursor: pointer;
  padding: 0;
  font-size: 1.2rem;
  line-height: 1;
  transition: var(--transition);
}

.tag-remove:hover {
  opacity: 0.8;
}

.tags-input-container .form-input {
  border: none;
  padding: 0.5rem 0;
}

.tags-input-container .form-input:focus {
  box-shadow: none;
}

.form-hint {
  font-size: 1.2rem;
  color: var(--text-light);
  margin-top: 0.5rem;
}

/* 问题详情弹窗样式 */
.question-detail-modal {
  background: var(--white);
  border-radius: 1.6rem;
  width: 90%;
  max-width: 80rem;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease;
}

.question-detail-modal .modal-body {
  padding: 3rem;
}

.question-content {
  margin-bottom: 2.4rem;
  font-size: 1.6rem;
  line-height: 1.8;
  color: var(--text-medium);
}

.question-meta {
  border-top: 1px solid var(--border-color);
  padding-top: 2rem;
}

.question-tags {
  margin-bottom: 1.5rem;
}

.question-tags .tag {
  display: inline-block;
  padding: 0.5rem 1rem;
  background: var(--primary-color);
  color: var(--white);
  border-radius: 1.6rem;
  font-size: 1.2rem;
  margin-right: 0.8rem;
  margin-bottom: 0.8rem;
}

.question-info {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  font-size: 1.4rem;
  color: var(--text-light);
}

.question-info span {
  display: flex;
  align-items: center;
}

.question-info span::before {
  content: "•";
  margin-right: 0.5rem;
}

/* 回答问题弹窗样式 */
.answer-modal {
  background: var(--white);
  border-radius: 1.6rem;
  width: 90%;
  max-width: 80rem;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease;
}

.answer-modal .modal-body {
  padding: 3rem;
}
/* 上传资源对话框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  padding: 24px;
  max-width: 600px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #333;
}

.resource-upload-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.form-group .required {
  color: #f56c6c;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #409EFF;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.file-input {
  padding: 8px;
}

.file-info {
  margin-top: 10px;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
}

.file-info p {
  margin: 4px 0;
}

.upload-progress {
  margin-top: 10px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background-color: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background-color: #409EFF;
  transition: width 0.3s;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.btn-cancel,
.btn-submit {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #333;
}

.btn-cancel:hover {
  background-color: #e0e0e0;
}

.btn-submit {
  background-color: #409EFF;
  color: white;
}

.btn-submit:hover:not(:disabled) {
  background-color: #66b1ff;
}

.btn-submit:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

/* 资源预览模态框样式 */
.resource-preview-modal {
  max-width: 900px;
  width: 95%;
}

.resource-preview-description {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: var(--bg-light);
  border-radius: 0.8rem;
}

.resource-preview-description p {
  margin: 0;
  font-size: 1.4rem;
  line-height: 1.6;
  color: var(--text-dark);
}

.resource-preview-meta {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: var(--bg-light);
  border-radius: 0.8rem;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.meta-label {
  font-weight: 600;
  color: var(--text-medium);
  font-size: 1.3rem;
}

.meta-value {
  color: var(--text-dark);
  font-size: 1.3rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.resource-preview-tags {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: var(--bg-light);
  border-radius: 0.8rem;
}

.tags-label {
  font-weight: 600;
  color: var(--text-medium);
  font-size: 1.3rem;
  margin-right: 1rem;
}

.resource-preview-video,
.resource-preview-image {
  margin-bottom: 2rem;
  text-align: center;
}

.preview-video {
  width: 100%;
  max-width: 800px;
  border-radius: 0.8rem;
  background: #000;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  border-radius: 0.8rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.resource-preview-document {
  margin-bottom: 2rem;
  padding: 3rem;
  text-align: center;
  background: var(--bg-light);
  border-radius: 0.8rem;
}

.document-preview-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
}

.document-preview-info i {
  font-size: 4rem;
  color: var(--primary-color);
}

.document-preview-info p {
  font-size: 1.4rem;
  color: var(--text-medium);
  margin: 0;
}

.resource-preview-actions {
  display: flex;
  gap: 1rem;
  justify-content: center;
  padding-top: 2rem;
  border-top: 1px solid var(--border-color);
}

.btn-preview-action {
  padding: 1rem 2rem;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.4rem;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  display: inline-flex;
  align-items: center;
  gap: 0.8rem;
  text-decoration: none;
}

.btn-preview-action:first-child {
  background: var(--primary-color);
  color: white;
}

.btn-preview-action:first-child:hover {
  background: #0056b3;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.3);
}

.btn-preview-action:last-child {
  background: var(--white);
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
}

.btn-preview-action:last-child:hover {
  background: var(--primary-color);
  color: white;
}

/* 最近浏览项样式 */
.recent-item {
  cursor: pointer;
  transition: var(--transition);
}

.recent-item:hover {
  background: var(--bg-light);
  padding-left: 1rem;
}

.recent-item i {
  color: var(--text-light);
  font-size: 1.2rem;
}

.difficulty-easy-bg {
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.difficulty-medium-bg {
  background: rgba(250, 173, 20, 0.1);
  color: #faad14;
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.difficulty-hard-bg {
  background: rgba(245, 34, 45, 0.1);
  color: #f5222d;
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
  font-weight: 600;
}

/* 资源发布区域样式 */
.resource-publish-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid #e0e0e0;
}

.publish-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e0e0e0;
}

.publish-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.publish-mode-tabs {
  display: flex;
  gap: 12px;
}

.mode-tab {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background: white;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.mode-tab:hover {
  border-color: #4caf50;
  color: #4caf50;
}

.mode-tab.active {
  background: #4caf50;
  color: white;
  border-color: #4caf50;
}

.file-upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 32px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.file-upload-area:hover {
  border-color: #4caf50;
  background: #f0f9f0;
}

.file-upload-area.has-file {
  border-color: #4caf50;
  background: #f0f9f0;
}

.file-upload-placeholder {
  color: #666;
}

.file-upload-placeholder i {
  font-size: 48px;
  color: #999;
  margin-bottom: 12px;
}

.file-hint {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.file-selected {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  background: white;
  border-radius: 6px;
}

.file-selected i {
  font-size: 24px;
  color: #4caf50;
}

.file-size {
  color: #999;
  font-size: 12px;
}

.btn-remove-file {
  background: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 4px 8px;
  cursor: pointer;
}

/* 章节节点样式 */
.chapter-node {
  padding-left: 32px !important;
  font-size: 14px;
}

.chapter-node.active {
  background: #e8f5e9;
  color: #4caf50;
  font-weight: 600;
}

.expand-icon {
  margin-left: auto;
  transition: transform 0.3s;
  font-size: 12px;
}

.expand-icon.rotated {
  transform: rotate(180deg);
}

/* 草稿资源样式 */
.draft-resource {
  opacity: 0.8;
  border-left: 4px solid #ff9800;
}

.draft-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #ff9800;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  margin-left: 8px;
  font-weight: normal;
}

/* 资源章节标签 */
.resource-chapter {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  background: #e3f2fd;
  color: #1976d2;
  border-radius: 12px;
  font-size: 12px;
  margin-bottom: 8px;
}

/* 文本资源预览 */
.resource-text-preview {
  margin: 12px 0;
  padding: 12px;
  background: #f5f5f5;
  border-radius: 6px;
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  max-height: 120px;
  overflow: hidden;
}

/* 视频/图片缩略图 */
.resource-video-thumbnail,
.resource-image-thumbnail {
  margin: 12px 0;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  max-height: 200px;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.resource-video-thumbnail:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.resource-video-thumbnail img,
.resource-image-thumbnail img {
  width: 100%;
  height: auto;
  display: block;
}

.play-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  cursor: pointer;
}

.file-meta {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  font-size: 12px;
  color: #666;
}

.file-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 编辑器包装器 */
.editor-wrapper {
  border: 1px solid #ddd;
  border-radius: 6px;
  overflow: hidden;
}

.editor-wrapper .w-e-text-container {
  min-height: 300px;
}
/* 新首页样式 */
.quick-section { margin: 3rem 0; }
.quick-btns { display: grid; grid-template-columns: repeat(6, 1fr); gap: 1.5rem; }
.qbtn { background: white; border: 1px solid #e0e0e0; border-radius: 1rem; padding: 2rem 1rem; text-align: center; cursor: pointer; transition: all 0.2s; }
.qbtn:hover { border-color: #0a84ff; box-shadow: 0 2px 8px rgba(10,132,255,0.15); transform: translateY(-2px); }
.qicon { font-size: 3rem; margin-bottom: 0.8rem; }
.qbtn div:last-child { font-size: 1.3rem; color: #333; font-weight: 500; }

.home-main { display: grid; grid-template-columns: 1.5fr 1fr; gap: 2rem; margin: 3rem 0; }
.hcard { background: white; border: 1px solid #e0e0e0; border-radius: 1rem; padding: 2rem; margin-bottom: 2rem; }
.hcard-title { font-size: 1.6rem; margin-bottom: 1.5rem; color: #333; font-weight: 600; }

.rec-list { display: flex; flex-direction: column; gap: 1.2rem; }
.rec-item { padding: 1.2rem; border: 1px solid #f0f0f0; border-radius: 0.8rem; cursor: pointer; transition: all 0.2s; }
.rec-item:hover { border-color: #0a84ff; background: #f8f9fa; }
.rec-name { font-size: 1.4rem; color: #333; margin-bottom: 0.6rem; font-weight: 500; }
.rec-tags { display: flex; gap: 0.8rem; }
.rec-tags span { font-size: 1.2rem; padding: 0.3rem 0.8rem; border-radius: 0.4rem; background: #f0f0f0; color: #666; }

.stats-boxes { display: grid; grid-template-columns: repeat(2, 1fr); gap: 1.2rem; }
.sbox { text-align: center; padding: 1.5rem; border: 1px solid #f0f0f0; border-radius: 0.8rem; }
.snum { font-size: 2.8rem; color: #0a84ff; font-weight: 600; margin-bottom: 0.5rem; }
.slabel { font-size: 1.3rem; color: #666; }

.mini-cal { margin-top: 1rem; }
.cal-head { text-align: center; margin-bottom: 1rem; font-size: 1.4rem; font-weight: 500; }
.cal-days { display: grid; grid-template-columns: repeat(7, 1fr); gap: 0.4rem; margin-bottom: 0.4rem; }
.cal-days div { text-align: center; font-size: 1.2rem; color: #999; padding: 0.5rem 0; font-weight: 500; }
.cal-dates { display: grid; grid-template-columns: repeat(7, 1fr); gap: 0.4rem; }
.cdate { aspect-ratio: 1; display: flex; align-items: center; justify-content: center; font-size: 1.3rem; border-radius: 0.5rem; cursor: pointer; }
.cdate.today { background: #0a84ff; color: white; font-weight: 600; }

.countdown-wrap { margin-top: 1.5rem; padding-top: 1.5rem; border-top: 1px solid #f0f0f0; }
.cd-item { display: flex; justify-content: space-between; align-items: center; padding: 0.8rem 0; }
.cd-item span:first-child { font-size: 1.3rem; color: #666; }
.cd-num { font-size: 1.6rem; color: #ff6b00; font-weight: 600; }

@media (max-width: 1200px) { 
  .home-main { grid-template-columns: 1fr; }
  .quick-btns { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) { 
  .quick-btns { grid-template-columns: repeat(2, 1fr); }
  .stats-boxes { grid-template-columns: 1fr; }
}

/* Reset & Variables for Home V2 */
.home-v2 {
  --primary-color: #667eea;
  --secondary-color: #764ba2;
  --text-dark: #2d3748;
  --text-gray: #718096;
  --bg-light: #f7fafc;
  --card-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  font-family: 'Inter', system-ui, -apple-system, sans-serif;
  color: var(--text-dark);
}

/* Hero Section (Home V2) - Enhanced */
.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 5rem 3rem;
  text-align: center;
  border-radius: 2.4rem;
  margin-bottom: 3rem;
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.35);
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at top right, rgba(255,255,255,0.1) 0%, transparent 60%);
  pointer-events: none;
}
.hero-v2 {
  position: relative;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%); /* Fresh gradient */
  padding: 4rem 2rem;
  border-radius: 1rem;
  margin-bottom: 2rem;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 280px;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.15);
}

.hero-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 900px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 1.5rem;
}

.hero-bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10px);
}
.c1 { width: 300px; height: 300px; top: -100px; left: -100px; }
.c2 { width: 200px; height: 200px; bottom: -50px; right: -50px; }

.hero-greeting {
  font-size: 2.2rem;
  font-weight: 800;
  color: #2d3748;
  margin: 0;
  text-shadow: 0 2px 4px rgba(255,255,255,0.5);
}

.hero-quote {
  font-size: 1rem;
  color: #4a5568;
  margin-top: 5px;
  font-style: italic;
  opacity: 0.9;
}

.hero-stats {
  display: flex;
  gap: 1rem;
  margin-top: 0.5rem;
}

.stat-pill {
  background: rgba(255, 255, 255, 0.8);
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 600;
  color: #555;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.stat-pill .highlight {
  color: #e53e3e;
  font-weight: 800;
  font-size: 1.1em;
}

/* Glass Search Bar */
.glass-search-bar {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(12px);
  padding: 0.5rem 0.8rem;
  border-radius: 50px;
  width: 100%;
  max-width: 500px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.18);
  transition: all 0.3s ease;
}

.glass-search-bar:focus-within {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px rgba(31, 38, 135, 0.15);
  background: rgba(255, 255, 255, 0.95);
}

.glass-search-bar i {
  color: var(--primary-color);
  margin: 0 10px;
  font-size: 1.1rem;
}

.glass-search-bar input {
  border: none;
  outline: none;
  background: transparent;
  width: 100%;
  font-size: 1rem;
  color: #333;
  padding: 0.5rem 0;
}

.glass-search-bar button {
  background: var(--primary-color);
  color: white;
  border: none;
  border-radius: 20px;
  padding: 0.4rem 1.2rem;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
  margin-left: 0.5rem;
}

.glass-search-bar button:hover {
  background: var(--secondary-color);
}

/* Dashboard Layout */
.dashboard-grid {
  display: grid;
  grid-template-columns: 2.5fr 1fr;
  gap: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

@media (max-width: 960px) {
  .dashboard-grid {
    grid-template-columns: 1fr; /* Stack on mobile/tablet */
  }
}

/* Dashboard Section */
.dashboard-section {
  background: white;
  border-radius: 1.6rem;
  padding: 2.4rem;
  margin-bottom: 2.4rem;
  box-shadow: var(--card-shadow);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.section-header h3 {
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-dark);
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

/* 现代卡片样式 - 全面升级 */

/* 快速操作网格 */
.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.2rem;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.2rem;
  border-radius: 0.8rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
  background: #fff;
  box-shadow: 0 2px 10px rgba(0,0,0,0.03);
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 15px rgba(0,0,0,0.08);
}

.action-card.primary { background: linear-gradient(145deg, #eef2ff, #fff); border-left: 4px solid #667eea; }
.action-card.success { background: linear-gradient(145deg, #f0fff4, #fff); border-left: 4px solid #48bb78; }
.action-card.info { background: linear-gradient(145deg, #ebf8ff, #fff); border-left: 4px solid #4299e1; }
.action-card.warning { background: linear-gradient(145deg, #fffff0, #fff); border-left: 4px solid #ecc94b; }

.action-card .icon-box {
  width: 45px;
  height: 45px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
}

.action-card.primary .icon-box { background: rgba(102, 126, 234, 0.15); color: #667eea; }
.action-card.success .icon-box { background: rgba(72, 187, 120, 0.15); color: #48bb78; }
.action-card.info .icon-box { background: rgba(66, 153, 225, 0.15); color: #4299e1; }
.action-card.warning .icon-box { background: rgba(236, 201, 75, 0.15); color: #ecc94b; }

.action-info h4 {
  margin: 0;
  font-size: 1rem;
  font-weight: 700;
  color: #2d3748;
}

.action-info p {
  margin: 2px 0 0;
  font-size: 0.8rem;
  color: #718096;
}

/* Resource List V2 */
.resource-list-v2 {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.resource-item-v2 {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 0.8rem;
  background: #f8f9fa;
  transition: background 0.2s;
}

.resource-item-v2:hover {
  background: #f1f3f5;
}

.res-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.1rem;
  background: #fff;
  box-shadow: 0 2px 5px rgba(0,0,0,0.05);
}
.res-icon.file { color: #e53e3e; } /* PDF red */
.res-icon.video { color: #3182ce; } /* Video blue */
.res-icon.exam { color: #805ad5; } /* Exam purple */

.res-content {
  flex: 1;
}

.res-content h4 {
  margin: 0;
  font-size: 0.95rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 0.3rem;
  cursor: pointer;
}
.res-content h4:hover { color: var(--primary-color); }

.res-meta {
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 0.8rem;
  color: #a0aec0;
}

.res-meta .tag {
  background: #edf2f7;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 0.7rem;
  color: #718096;
}

.btn-sm {
  padding: 0.3rem 0.8rem;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  background: white;
  color: #4a5568;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.2s;
}
.btn-sm:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

/* Widget Cards (Right Column) */
.widget-card {
  background: #fff;
  border-radius: 1rem;
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: var(--card-shadow);
}

.widget-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}
.widget-header h3 { margin: 0; font-size: 1.1rem; color: #2d3748; }

.stats-grid-v2 {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.8rem;
  margin-bottom: 1.5rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.stat-val {
  font-size: 1.4rem;
  font-weight: 800;
  color: var(--primary-color);
}

.stat-label {
  font-size: 0.8rem;
  color: #718096;
  margin-top: 2px;
}

/* Mini Chart Placeholder */
.mini-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  height: 80px;
  padding-top: 1rem;
  border-top: 1px dashed #e2e8f0;
}

.chart-bar {
  width: 15%;
  background: #e2e8f0;
  border-radius: 4px 4px 0 0;
  transition: height 0.5s ease;
}
.chart-bar.active { background: var(--primary-color); }

/* Calendar Widget */
.simple-calendar {
  margin-bottom: 1rem;
}
.cal-week-row {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  margin-bottom: 0.5rem;
}
.cal-week-row.header span {
  font-size: 0.8rem;
  color: #a0aec0;
  font-weight: 600;
}
.cal-week-row span {
  font-size: 0.9rem;
  padding: 0.3rem 0;
}
.cal-week-row .today {
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  width: 24px;   /* Set a fixed width */
  height: 24px;  /* Set a fixed height */
  line-height: 24px; /* Center text vertically */
  margin: 0 auto; /* Center visually in the grid cell */
  display: block; /* Ensure block layout for width/margin to work */
}
.cal-week-row .dim { color: #cbd5e0; }

.countdown-mini {
  background: #fff5f5;
  color: #e53e3e;
  padding: 0.8rem;
  border-radius: 0.5rem;
  text-align: center;
  font-size: 0.9rem;
  font-weight: 500;
}

/* Recommendation Cards Grid - New Design */
.recommendation-cards-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

@media (max-width: 960px) {
  .recommendation-cards-grid {
    grid-template-columns: 1fr;
  }
}

.recommendation-card {
  background: #fff;
  border-radius: 1.2rem;
  padding: 1.8rem;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
}

.recommendation-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.12);
}

.recommendation-card .card-header {
  margin-bottom: 1.2rem;
  padding-bottom: 0.8rem;
  border-bottom: 2px solid #f0f0f0;
}

.recommendation-card .card-header h4 {
  margin: 0;
  font-size: 1.25rem;  /* Increased from default */
  font-weight: 700;
  color: #2d3748;
}

.recommendation-card .card-body {
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

/* Daily Question Card */
.daily-question-card {
  border-top: 4px solid #667eea;
}

.question-preview {
  flex: 1;
}

.question-text {
  font-size: 1.05rem;  /* Increased font size */
  line-height: 1.6;
  color: #4a5568;
  margin-bottom: 1rem;
}

.question-meta {
  display: flex;
  gap: 0.8rem;
  margin-bottom: 1rem;
}

.difficulty-badge {
  padding: 0.4rem 0.8rem;
  border-radius: 1rem;
  font-size: 0.9rem;  /* Increased font size */
  font-weight: 600;
}

.difficulty-easy { background: #c6f6d5; color: #22543d; }
.difficulty-medium { background: #feebc8; color: #7c2d12; }
.difficulty-hard { background: #fed7d7; color: #742a2a; }
.difficulty-初级 { background: #c6f6d5; color: #22543d; }
.difficulty-中等 { background: #feebc8; color: #7c2d12; }
.difficulty-困难 { background: #fed7d7; color: #742a2a; }

.knowledge-tag {
  padding: 0.4rem 0.8rem;
  background: #e6fffa;
  color: #234e52;
  border-radius: 1rem;
  font-size: 0.9rem;  /* Increased font size */
}

.card-action-btn {
  width: 100%;
  padding: 0.8rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.05rem;  /* Increased font size */
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.card-action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* Featured Resources Card */
.featured-resources-card {
  border-top: 4px solid #f6ad55;
}

.resource-mini-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.resource-mini-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 0.8rem;
  cursor: pointer;
  transition: all 0.2s;
}

.resource-mini-item:hover {
  background: #e9ecef;
  transform: translateX(4px);
}

.resource-mini-icon {
  width: 40px;
  height: 40px;
  border-radius: 0.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  flex-shrink: 0;
}

.resource-mini-info {
  flex: 1;
  min-width: 0;
}

.resource-mini-info h5 {
  margin: 0 0 0.3rem 0;
  font-size: 1rem;  /* Increased font size */
  font-weight: 600;
  color: #2d3748;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.resource-mini-info .view-count {
  font-size: 0.85rem;  /* Increased font size */
  color: #718096;
}

.resource-mini-info .view-count i {
  margin-right: 0.3rem;
}

/* Hot Discussions Card */
.hot-discussions-card {
  border-top: 4px solid #fc8181;
}

.discussion-mini-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
}

.discussion-mini-item {
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 0.8rem;
  cursor: pointer;
  transition: all 0.2s;
}

.discussion-mini-item:hover {
  background: #e9ecef;
  transform: translateX(4px);
}

.discussion-mini-info h5 {
  margin: 0 0 0.5rem 0;
  font-size: 1rem;  /* Increased font size */
  font-weight: 600;
  color: #2d3748;
}

.discussion-stats {
  display: flex;
  gap: 1rem;
  font-size: 0.85rem;  /* Increased font size */
  color: #718096;
}

.discussion-stats span {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.discussion-stats i {
  font-size: 0.9rem;
}

/* Empty Placeholder */
.empty-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2.5rem 1rem;
  text-align: center;
  color: #a0aec0;
  min-height: 160px;
}

.empty-placeholder i {
  font-size: 2.5rem;
  margin-bottom: 0.8rem;
  opacity: 0.5;
}

.empty-placeholder p {
  margin: 0;
  font-size: 1rem;  /* Increased font size */
}

/* Recent Activities Section */
.recent-activities-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

@media (max-width: 960px) {
  .recent-activities-grid {
    grid-template-columns: 1fr;
  }
}

.recent-activity-card {
  background: #fff;
  border-radius: 1.2rem;
  padding: 1.5rem;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  border: 1px solid #e2e8f0;
}

.activity-card-header {
  margin-bottom: 1.2rem;
  padding-bottom: 0.8rem;
  border-bottom: 2px solid #f0f0f0;
}

.activity-card-header h4 {
  margin: 0;
  font-size: 1.1rem;  /* Increased font size */
  font-weight: 700;
  color: #2d3748;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.activity-card-header h4 i {
  font-size: 1rem;
}

.activity-card-body {
  min-height: 180px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 0.6rem;
  cursor: pointer;
  transition: all 0.2s;
}

.activity-item:hover {
  background: #e9ecef;
  transform: translateX(3px);
}

.activity-icon {
  font-size: 1.2rem;
  color: #667eea;
  width: 32px;
  flex-shrink: 0;
}

.activity-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.activity-title {
  font-size: 0.95rem;  /* Increased font size */
  font-weight: 600;
  color: #2d3748;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.activity-time {
  font-size: 0.8rem;  /* Increased font size */
  color: #a0aec0;
}

.empty-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem 1rem;
  text-align: center;
  color: #cbd5e0;
  min-height: 140px;
}

.empty-hint i {
  font-size: 2rem;
  margin-bottom: 0.6rem;
  opacity: 0.5;
}

.empty-hint span {
  font-size: 0.95rem;  /* Increased font size */
}

/* Calendar enlargement - Updated sizes */
.calendar-widget {
  padding: 2rem 1.8rem;  /* Increased padding */
  min-height: 350px;  /* Increased min-height */
}

.simple-calendar .cal-week-row.header span {
  font-size: 1rem;  /* Increased from 0.8rem */
  padding: 0.6rem 0;
}

.simple-calendar .cal-week-row span {
  font-size: 1.1rem;  /* Increased from 0.9rem */
  padding: 0.5rem 0;
}

.simple-calendar .cal-week-row .today {
  width: 32px;   /* Increased from 24px */
  height: 32px;  /* Increased from 24px */
  line-height: 32px;  /* Increased from 24px */
  font-size: 1.1rem;
  font-weight: 700;
}

.current-month {
  font-size: 1.5rem;  /* Increased from 1.3rem */
  font-weight: 700;
}

.countdown-mini {
  font-size: 1.05rem;  /* Increased from 0.9rem */
  padding: 1rem;  /* Increased padding */
}

.countdown-mini strong {
  font-size: 1.3rem;  /* Make the number larger */
  font-weight: 800;
}

/* Calendar Special Dates */
.simple-calendar .special-date {
  position: relative;
  font-weight: 700;
  border-radius: 50%;
}

.simple-calendar .special-date.exam-date {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  color: #0369a1;
}

.simple-calendar .special-date.holiday-date {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #92400e;
}

.simple-calendar .special-date.important-date {
  background: linear-gradient(135deg, #fce7f3 0%, #fbcfe8 100%);
  color: #9f1239;
}

.simple-calendar .special-date .date-icon {
  position: absolute;
  bottom: 2px;
  right: 4px;
  font-size: 0.6rem;
  opacity: 0.8;
}

.simple-calendar .special-date:hover {
  transform: scale(1.15);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

/* Calendar Legend */
.calendar-legend {
  display: flex;
  justify-content: center;
  gap: 1.2rem;
  margin: 1rem 0 0.5rem 0;
  padding: 0.8rem;
  background: #f8f9fa;
  border-radius: 0.6rem;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-dot.exam-dot {
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
}

.legend-dot.holiday-dot {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
}

.legend-dot.important-dot {
  background: linear-gradient(135deg, #ec4899 0%, #db2777 100%);
}

.legend-text {
  font-size: 0.85rem;
  color: #64748b;
  font-weight: 500;
}

/* Selected Date Details Styling */
.selected-date-detail {
  margin-top: 1.5rem;
  padding: 1.2rem;
  border-radius: 1rem;
  background: white;
  border: 1px solid #edf2f7;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  animation: slideUp 0.3s ease-out;
}

.selected-date-detail.exam { border-left: 4px solid #0ea5e9; background: #f0f9ff; }
.selected-date-detail.holiday { border-left: 4px solid #fbbf24; background: #fffbeb; }
.selected-date-detail.important { border-left: 4px solid #ec4899; background: #fdf2f8; }
.selected-date-detail.none { border-left: 4px solid #cbd5e1; background: #f8fafc; }

.detail-header {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  margin-bottom: 0.6rem;
  color: #475569;
}

.detail-header i { font-size: 1.2rem; }
.detail-date { font-size: 0.9rem; font-weight: 600; }

.detail-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #1e293b;
}

.detail-badge {
  background: #f59e0b;
  color: white;
  padding: 0.2rem 0.6rem;
  border-radius: 2rem;
  font-size: 0.8rem;
  font-weight: 600;
}

.selected-date-empty {
  margin-top: 1.5rem;
  padding: 1.2rem;
  text-align: center;
  color: #94a3b8;
  font-size: 0.9rem;
  border: 1px dashed #e2e8f0;
  border-radius: 1rem;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.3s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

</style>

<style scoped>
/* Featured Carousel */
.featured-carousel-section {
  margin-bottom: 2rem;
  border-radius: 1rem;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  position: relative;
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 300px;
  overflow: hidden;
  background: #333;
}

.carousel-track {
  display: flex;
  width: 100%;
  height: 100%;
  transition: transform 0.6s ease-in-out;
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Slide Backgrounds */
.slide-1 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.slide-2 { background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%); }
.slide-3 { background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%); }

.slide-content {
  text-align: center;
  color: white;
  z-index: 2;
  max-width: 600px;
  padding: 2rem;
}

.slide-content h2 {
  font-size: 2.5rem;
  font-weight: 800;
  margin-bottom: 1rem;
  text-shadow: 0 2px 10px rgba(0,0,0,0.2);
}

.slide-content p {
  font-size: 1.2rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.slide-btn {
  background: white;
  color: var(--primary-color);
  border: none;
  padding: 0.8rem 2rem;
  border-radius: 50px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
}

.slide-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.3);
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
  z-index: 3;
}

.carousel-indicators span {
  width: 10px;
  height: 10px;
  background: rgba(255,255,255,0.4);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
}

.carousel-indicators span.active {
  background: white;
  transform: scale(1.2);
}

/* Typography Improvements */
.glass-search-bar.huge {
    padding: 1rem 1.5rem;
    max-width: 650px;
}
.glass-search-bar.huge input {
    font-size: 1.1rem;
}
.glass-search-bar.huge i {
    font-size: 1.3rem;
}

.tabs-header {
    gap: 1.5rem;
    justify-content: flex-start;
}

.tab-btn {
    font-size: 1.1rem;
    font-weight: 600;
    color: #a0aec0;
    cursor: pointer;
    padding-bottom: 0.5rem;
    border-bottom: 3px solid transparent;
    transition: all 0.3s;
}

.tab-btn.active {
    color: var(--primary-color);
    border-bottom-color: var(--primary-color);
}

.empty-text {
    text-align: center;
    padding: 2rem;
    color: #a0aec0;
    font-style: italic;
}

/* Calendar Navigation Styles */
.calendar-nav {
    display: flex;
    align-items: center;
    gap: 0.8rem;
}

.cal-nav-btn {
    background: transparent;
    border: 1px solid #e2e8f0;
    border-radius: 0.4rem;
    padding: 0.4rem 0.6rem;
    cursor: pointer;
    color: var(--text-medium);
    transition: all 0.2s;
    font-size: 1.2rem;
}

.cal-nav-btn:hover {
    background: var(--bg-light);
    border-color: var(--primary-color);
    color: var(--primary-color);
}

.current-month {
    font-size: 1.3rem;
    font-weight: 600;
    color: var(--text-dark);
    min-width: 120px;
    text-align: center;
}

.simple-calendar .cal-week-row span {
    cursor: pointer;
    transition: all 0.2s;
}

.simple-calendar .cal-week-row span:not(.header span):hover {
    background: var(--bg-light);
    transform: scale(1.1);
}

.simple-calendar .cal-week-row span.has-activity {
    position: relative;
}

.simple-calendar .cal-week-row span.has-activity::after {
    content: '';
    position: absolute;
    bottom: 2px;
    left: 50%;
    transform: translateX(-50%);
    width: 4px;
    height: 4px;
    background: var(--primary-color);
    border-radius: 50%;
}

/* New Content Styles for Recommendation Cards */
.real-content-box {
  background: #f8fafc;
  padding: 1.2rem;
  border-radius: 0.8rem;
  border: 1px dashed #cbd5e0;
  margin-bottom: 1rem;
  flex: 1;
}

.q-tag {
  display: inline-block;
  background: #ebf4ff;
  color: #5a67d8;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 700;
  margin-bottom: 0.6rem;
}

.q-text {
  font-size: 0.95rem;
  color: #2d3748;
  line-height: 1.5;
  margin-bottom: 0.8rem;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.q-meta {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
  color: #718096;
}

.res-title {
  font-weight: 600;
  color: #2d3748;
  font-size: 0.95rem;
}

.disc-title-small {
  font-weight: 600;
  color: #2d3748;
  display: block;
  margin-bottom: 0.2rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 0.95rem;
}

.disc-count {
  font-size: 0.8rem;
  color: #718096;
}

.resource-mini-list, .discussion-mini-list {
  list-style: none;
  padding: 0;
  margin: 0;
  flex: 1;
}

.resource-mini-list li, .discussion-mini-list li {
  list-style: none;
  padding: 0.8rem;
  background: #f8fafc;
  border-radius: 0.8rem;
  margin-bottom: 0.6rem;
  transition: all 0.2s;
  border: 1px solid #edf2f7;
}

.resource-mini-list li:hover, .discussion-mini-list li:hover {
  background: #edf2f7;
  transform: translateX(3px);
}

.resource-mini-list li i {
  color: var(--primary-color);
  margin-right: 0.8rem;
  width: 20px;
  text-align: center;
}
</style>
