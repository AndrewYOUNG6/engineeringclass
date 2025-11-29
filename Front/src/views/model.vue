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
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'learning-path' }" @click="switchPage('learning-path')">学习路径</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'exam-simulation' }" @click="switchPage('exam-simulation')">模拟考试</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'wrong-questions' }" @click="switchPage('wrong-questions')">错题本</a></li>
          <li><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'upload' }" @click="switchPage('upload')">文件上传</a></li>
          <li v-if="isInstructor"><a href="javascript:void(0)" class="nav-link" :class="{ active: currentPage === 'student-management' }" @click="switchPage('student-management')">学生管理</a></li>
        </ul>
        
        <!-- 搜索和用户操作区 -->
        <div class="nav-actions">
          <div class="search-bar">
            <i class="fas fa-search search-icon"></i>
            <input type="text" placeholder="搜索题目、知识点、课程..." v-model="searchQuery">
          </div>
          
          <!-- 用户面板 - 登录后显示 -->
          <div class="user-panel" v-if="userInfo && userInfo.name">
            <div class="user-info">
              <img :src="userInfo.avatar || '/default-avatar.svg'" :alt="userInfo.name" class="user-avatar">
              <span class="user-name">{{ userInfo.name }}</span>
              <button class="logout-btn" @click="logout">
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
        <!-- 文件上传页面 -->
        <div v-show="currentPage === 'upload'" class="page-content">
          <div class="section-header">
            <h2>大文件上传</h2>
            <button class="btn btn-outline" @click="switchPage('home')">
              ← 返回模型管理
            </button>
          </div>
          <FileUpload />
        </div>

        <!-- 首页 -->
        <div v-show="currentPage === 'home'" class="page-container">
          <div class="page-title">
            <i class="fas fa-home"></i>首页
          </div>
          
          <!-- Hero区域 -->
          <section class="hero">
            <h1 class="hero-title">计算机专业考研一站式学习平台</h1>
            <p class="hero-subtitle">精选408考研核心内容，海量真题与详解，专业学习社区，助你高效备考</p>
            <div class="search-box">
              <input type="text" placeholder="搜索科目、知识点或题目..." v-model="searchQuery">
              <button @click="performSearch"><i class="fas fa-search"></i> 搜索</button>
            </div>
          </section>
        
        <!-- 核心功能区域 -->
        <section class="features">
          <h2 class="section-title">核心学习功能</h2>
          <div class="feature-cards">
            <!-- 学习资料 -->
            <div class="card">
              <div class="card-img">
                <img src="https://images.unsplash.com/photo-1546552087-8190891036be?auto=format&fit=crop&w=500" alt="学习资料">
              </div>
              <div class="card-body">
                <i class="fas fa-book-reader card-icon"></i>
                <h3 class="card-title">系统性学习资料</h3>
                <p class="card-text">数据结构、操作系统、组成原理、计算机网络四大核心科目完整知识体系，覆盖所有考点重难点，层层递进式学习路径。</p>
                <button class="btn btn-outline" @click="switchPage('learning-resources')">开始学习</button>
              </div>
            </div>
            
            <!-- 真题练习 -->
            <div class="card">
              <div class="card-img">
                <img src="https://images.unsplash.com/photo-1503676260728-1c00da094a0b?auto=format&fit=crop&w=500" alt="真题练习">
              </div>
              <div class="card-body">
                <i class="fas fa-file-code card-icon"></i>
                <h3 class="card-title">真题严选精练</h3>
                <p class="card-text">20年经典考研真题，专业解析与完整答案，智能组卷与模拟考试，考点练习与错题回顾，针对性提升能力。</p>
                <button class="btn btn-outline">开始练习</button>
              </div>
            </div>
            
            <!-- 难点解析 -->
            <div class="card">
              <div class="card-img">
                <img src="https://images.unsplash.com/photo-1533750349088-cd871a92f312?auto=format&fit=crop&w=500" alt="难点解析">
              </div>
              <div class="card-body">
                <i class="fas fa-graduation-cap card-icon"></i>
                <h3 class="card-title">考点难点解析</h3>
                <p class="card-text">视频精讲、图文详解、知识图谱，突破学习瓶颈。常见混淆点清晰辨析，易错点深度剖析，提升学习效率。</p>
                <button class="btn btn-outline">立即探索</button>
              </div>
            </div>
            
            <!-- 学习社区 -->
            <div class="card">
              <div class="card-img">
                <img src="https://images.unsplash.com/photo-1607789382281-e427c937dfde?auto=format&fit=crop&w=500" alt="学习社区">
              </div>
              <div class="card-body">
                <i class="fas fa-comments card-icon"></i>
                <h3 class="card-title">学习互助社区</h3>
                <p class="card-text">与考友共同讨论学习难题，分享备考经验，获得导师专业解答。组队学习，相互监督，一路同行。</p>
                <button class="btn btn-outline" @click="switchPage('qa')">加入讨论</button>
              </div>
            </div>
          </div>
        </section>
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
              <div class="tree-node" :class="{ active: selectedSubject === 'data-structure' }" @click="selectSubject('data-structure')">
                <i class="fas fa-book"></i>
                <span class="tree-node-label">数据结构</span>
                <span class="tree-node-count">128</span>
              </div>
              <div class="tree-subnodes" v-if="selectedSubject === 'data-structure'">
                <div class="tree-node">
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">线性表</span>
                  <span class="tree-node-count">36</span>
                </div>
                <div class="tree-node">
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">树与二叉树</span>
                  <span class="tree-node-count">42</span>
                </div>
                <div class="tree-node">
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">图</span>
                  <span class="tree-node-count">25</span>
                </div>
                <div class="tree-node">
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">查找</span>
                  <span class="tree-node-count">15</span>
                </div>
                <div class="tree-node">
                  <i class="fas fa-bookmark"></i>
                  <span class="tree-node-label">排序</span>
                  <span class="tree-node-count">10</span>
                </div>
              </div>
              
              <!-- 操作系统 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'os' }" @click="selectSubject('os')">
                <i class="fas fa-desktop"></i>
                <span class="tree-node-label">操作系统</span>
                <span class="tree-node-count">98</span>
              </div>
              
              <!-- 计算机网络 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'network' }" @click="selectSubject('network')">
                <i class="fas fa-network-wired"></i>
                <span class="tree-node-label">计算机网络</span>
                <span class="tree-node-count">85</span>
              </div>
              
              <!-- 计算机组成原理 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'architecture' }" @click="selectSubject('architecture')">
                <i class="fas fa-microchip"></i>
                <span class="tree-node-label">计算机组成原理</span>
                <span class="tree-node-count">76</span>
              </div>
              
              <!-- 算法设计与分析 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'algorithm' }" @click="selectSubject('algorithm')">
                <i class="fas fa-code"></i>
                <span class="tree-node-label">算法设计与分析</span>
                <span class="tree-node-count">105</span>
              </div>
              
              <!-- C/C++程序设计 -->
              <div class="tree-node" :class="{ active: selectedSubject === 'programming' }" @click="selectSubject('programming')">
                <i class="fas fa-terminal"></i>
                <span class="tree-node-label">C/C++程序设计</span>
                <span class="tree-node-count">67</span>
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
                  
                  <!-- 上传资源按钮，仅指导者可见 -->
                  <div class="filter-btn" v-if="isInstructor" @click="handleUploadResource">
                    <i class="fas fa-upload"></i>上传资源
                  </div>
                </div>
                
                <div>
                  <select class="sort-select" v-model="sortBy">
                    <option value="newest">最新添加</option>
                    <option value="popular">热度排序</option>
                    <option value="easy-hard">难度从低到高</option>
                    <option value="hard-easy">难度从高到低</option>
                  </select>
                </div>
              </div>
            </div>
            
            <div class="resource-list">
              <!-- 资源项1 -->
              <div class="item-card">
                <div class="item-prefix">01</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">数据结构导论 - 基础数据结构总览与核心概念详解</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 1.5小时</div>
                    <div class="tag difficulty-easy">初级</div>
                    <div class="tag"><i class="fas fa-download"></i> 1024次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 2150次浏览</div>
                  </div>
                </div>
              </div>
              
              <!-- 资源项2 -->
              <div class="item-card">
                <div class="item-prefix">02</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">线索二叉树与二叉树非递归遍历专题讲解</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 2小时</div>
                    <div class="tag difficulty-medium">中级</div>
                    <div class="tag"><i class="fas fa-download"></i> 864次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 1862次浏览</div>
                  </div>
                </div>
              </div>
              
              <!-- 资源项3 -->
              <div class="item-card">
                <div class="item-prefix">03</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">图论算法实战：最短路径、最小生成树解题思路</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 3小时</div>
                    <div class="tag difficulty-hard">高级</div>
                    <div class="tag"><i class="fas fa-download"></i> 726次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 1560次浏览</div>
                  </div>
                </div>
              </div>
              
              <!-- 资源项4 -->
              <div class="item-card">
                <div class="item-prefix">04</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">排序算法大比拼：从插入排序到堆排序的全面解析</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 1.8小时</div>
                    <div class="tag difficulty-medium">中级</div>
                    <div class="tag"><i class="fas fa-download"></i> 920次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 1890次浏览</div>
                  </div>
                </div>
              </div>
              
              <!-- 资源项5 -->
              <div class="item-card">
                <div class="item-prefix">05</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">2023考研数据结构真题解析 - 清华大学</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 1.2小时</div>
                    <div class="tag difficulty-hard">高级</div>
                    <div class="tag"><i class="fas fa-download"></i> 1054次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 2560次浏览</div>
                  </div>
                </div>
              </div>
              
              <!-- 资源项6 -->
              <div class="item-card">
                <div class="item-prefix">06</div>
                <div class="item-main">
                  <h3 class="item-title"><a href="#">内部排序算法的性能比较与应用场景分析</a></h3>
                  <div class="item-meta">
                    <div class="tag"><i class="far fa-clock"></i> 1.5小时</div>
                    <div class="tag difficulty-medium">中级</div>
                    <div class="tag"><i class="fas fa-download"></i> 832次下载</div>
                    <div class="tag"><i class="far fa-eye"></i> 1720次浏览</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 右侧辅助信息 -->
          <div class="side-panel">
            <h3 class="side-header">我的学习进度</h3>
            <div class="chart-container" id="learning-progress-chart"></div>
            
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-number">42</div>
                <div class="stat-label">学习课程</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">128</div>
                <div class="stat-label">完成习题</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">39</div>
                <div class="stat-label">学习小时数</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">82%</div>
                <div class="stat-label">完成率</div>
              </div>
            </div>
            
            <div style="margin-top: 3rem">
              <h3 class="side-header">推荐资源</h3>
              <ul class="resource-list-side">
                <li class="resource-item">
                  <div class="resource-index">1</div>
                  <div class="resource-name">经典排序算法动图演示合集</div>
                  <div class="resource-difficulty difficulty-easy-bg">简单</div>
                </li>
                <li class="resource-item">
                  <div class="resource-index">2</div>
                  <div class="resource-name">红黑树原理与实现专题讲解</div>
                  <div class="resource-difficulty difficulty-hard-bg">困难</div>
                </li>
                <li class="resource-item">
                  <div class="resource-index">3</div>
                  <div class="resource-name">2022年考研操作系统真题分析</div>
                  <div class="resource-difficulty difficulty-medium-bg">中等</div>
                </li>
                <li class="resource-item">
                  <div class="resource-index">4</div>
                  <div class="resource-name">计算机组成原理核心概念30讲</div>
                  <div class="resource-difficulty difficulty-medium-bg">中等</div>
                </li>
                <li class="resource-item">
                  <div class="resource-index">5</div>
                  <div class="resource-name">TCP/IP协议栈详解</div>
                  <div class="resource-difficulty difficulty-easy-bg">简单</div>
                </li>
              </ul>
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
                  
                  <select class="sort-select" v-model="qaSortBy">
                    <option value="comprehensive">综合排序</option>
                    <option value="time">时间排序</option>
                    <option value="hot">热度排序</option>
                  </select>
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
                    <p class="question-summary">
                      {{ question.content.length > 150 ? question.content.substring(0, 150) + '...' : question.content }}
                    </p>
                    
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
                    
                    <!-- 回答问题按钮，仅指导者可见 -->
                    <div class="instructor-actions" v-if="isInstructor">
                      <button class="btn btn-outline" @click="handleAnswerQuestion(question.id)">
                        <i class="fas fa-reply"></i> 回答问题
                      </button>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-else class="empty-state">
                <i class="fas fa-question-circle"></i>
                <p>暂无问题，快来发起第一个提问吧！</p>
              </div>
            </div>
          </div>
          

        </div>
      </div>
      
        <!-- 学习路径页面 -->
        <div v-show="currentPage === 'learning-path'" class="page-container">
          <LearningPath />
        </div>
        
        <!-- 模拟考试页面 -->
        <div v-show="currentPage === 'exam-simulation'" class="page-container">
          <ExamSimulation />
        </div>
        
        <!-- 错题本页面 -->
        <div v-show="currentPage === 'wrong-questions'" class="page-container">
          <WrongQuestions />
        </div>
        
        <!-- 学生管理页面 -->
        <div v-show="currentPage === 'student-management' && isInstructor" class="page-container">
          <StudentManagement />
        </div>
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
                  @keydown.enter.prevent="addTag"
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
          <div class="question-content">
            <p>{{ selectedQuestion.content }}</p>
          </div>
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
    
    <!-- 页脚组件 -->
    <AppFooter />
  </div>
</template>

<script>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import apiClient from '@/api/request'
import LearningPath from '@/components/specific/LearningPath.vue'
import ExamSimulation from '@/components/specific/ExamSimulation.vue'
import WrongQuestions from '@/components/specific/WrongQuestions.vue'
import StudentManagement from '@/components/specific/StudentManagement.vue'
import FileUpload from '@/components/specific/FileUpload.vue'
import AppFooter from '@/components/AppFooter.vue'
import AnswerList from '@/components/specific/AnswerList.vue'

export default {
  name: 'Model',
  components: {
    LearningPath,
    ExamSimulation,
    WrongQuestions,
    StudentManagement,
    FileUpload,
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
      'learning-path', 
      'exam-simulation', 
      'wrong-questions', 
      'upload', 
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
    const searchQuery = ref('')
    const selectedSubject = ref('data-structure')
    const currentFilter = ref('all')
    const sortBy = ref('newest')
    const qaFilter = ref('newest')
    const qaSortBy = ref('comprehensive')
    
    // 提问相关状态
    const showAskModal = ref(false)
    const showQuestionDetailModal = ref(false)
    const showAnswerModal = ref(false)
    const submittingQuestion = ref(false)
    const submittingAnswer = ref(false)
    const qaLoading = ref(false)
    const qaQuestions = ref([])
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
      const role = userRole.value?.toLowerCase()
      return role === 'instructor' || role === 'admin'
    })
    
    // wangEditor回调函数
    const handleCreated = (editor) => {
      editorRef.value = editor
    }
    
    const handleAnswerEditorCreated = (editor) => {
      answerEditorRef.value = editor
    }
    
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

    // 在组件挂载时获取用户信息并验证页面状态
    onMounted(async () => {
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
          // 设置用户角色，默认为'student'
          userRole.value = storedUserInfo.role || 'student'
          
          // 用户角色更新后，再次验证页面权限
          if (currentPage.value === 'student-management' && !isInstructor.value) {
            console.warn('用户角色更新后，没有权限访问学生管理页面，重置为首页')
            currentPage.value = 'home'
          }
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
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
      
      // 使用nextTick确保DOM完全渲染后再初始化图表
      nextTick(() => {
        // 确保DOM元素存在后再初始化图表
        const progressChartElement = document.getElementById('learning-progress-chart');
        const qaChartElement = document.getElementById('qa-stats-chart');
        
        if (progressChartElement) {
          // 初始化学习进度图表
          const progressChart = echarts.init(progressChartElement)
          progressChart.setOption({
            tooltip: {
              trigger: 'item'
            },
            series: [{
              name: '学习进度',
              type: 'pie',
              radius: ['40%', '70%'],
              avoidLabelOverlap: false,
              itemStyle: {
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
                { value: 45, name: '数据结构' },
                { value: 25, name: '操作系统' },
                { value: 15, name: '计算机网络' },
                { value: 10, name: '组成原理' },
                { value: 5, name: '算法' }
              ]
            }]
          })
        }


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

      if (route.path !== '/model') {
        router.push({
          path: '/model',
          query: {
            ...route.query,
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
      }
    )

    watch(
      currentPage,
      (page) => {
        if (route.query.page === page) return
        router.replace({
          path: route.path,
          query: { 
            ...route.query,
            page
          }
        })
      }
    )

    const selectSubject = (subject) => {
      selectedSubject.value = subject
    }

    const setFilter = (filter) => {
      currentFilter.value = filter
    }

    const setQAFilter = (filter) => {
      qaFilter.value = filter
    }

    const performSearch = () => {
      if (searchQuery.value.trim()) {
        // 执行搜索逻辑
        console.log('搜索:', searchQuery.value)
      }
    }

    // 处理上传资源按钮点击事件
    const handleUploadResource = () => {
      // 使用组件内部状态切换到文件上传页面
      console.log('切换到文件上传页面')
      switchPage('upload')
    }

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
          alert(data.message || '发布问题失败')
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
      
      qaLoading.value = true
      
      try {
        const type = qaFilter.value === 'newest' ? 'latest' : 
                     qaFilter.value === 'hot' ? 'hot' :
                     qaFilter.value === 'unsolved' ? 'unsolved' : 'solved'
        
        const response = await fetch(`/api/qa/questions?type=${type}&page=0&size=20`)
        const data = await response.json()
        
        if (data.success) {
          qaQuestions.value = data.data || []
        } else {
          console.error('加载问题列表失败:', data.message)
          qaQuestions.value = []
        }
      } catch (error) {
        console.error('加载问题列表错误:', error)
        qaQuestions.value = []
      } finally {
        qaLoading.value = false
      }
    }
    
        // 查看问题详情
    const viewQuestionDetail = async (questionId) => {
      try {
        const response = await fetch(`/api/qa/questions/${questionId}`)
        const data = await response.json()
        
        if (data.success) {
          selectedQuestion.value = data.data
          showQuestionDetailModal.value = true
        } else {
          console.error('获取问题详情失败:', data.message)
          alert('获取问题详情失败: ' + data.message)
        }
      } catch (error) {
        console.error('获取问题详情错误:', error)
        alert('获取问题详情时出现错误，请稍后重试')
      }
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
    
    // 获取标签统计数据
    const fetchTagStatistics = async () => {
      try {
        const response = await fetch('/api/qa/tag-statistics')
        const data = await response.json()
        
        if (data.success) {
          // 转换为数组并按数量排序
          const tagArray = Object.entries(data.data).map(([tag, count]) => ({
            tag,
            count
          }))
          
          // 按数量降序排序，取前5个
          hotTags.value = tagArray
            .sort((a, b) => b.count - a.count)
            .slice(0, 5)
        }
      } catch (error) {
        console.error('获取标签统计数据失败:', error)
      }
    }
    

    
    // 监听qaFilter变化，重新加载问题
    watch(qaFilter, () => {
      if (currentPage.value === 'qa') {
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
    watch(currentPage, (newPage) => {
      if (newPage === 'qa') {
        loadQuestions()
        fetchStatistics()
      }
    })

    // 上传图片函数
    const uploadImage = async (file, insertFn) => {
      // 创建FormData对象
      const formData = new FormData()
      formData.append('file', file)
      formData.append('fileName', file.name)
      formData.append('fileIdentifier', Date.now() + '-' + Math.random().toString(36).substr(2, 9))
      formData.append('chunkNumber', 1)
      formData.append('totalChunks', 1)
      
      try {
        // 发送上传请求
        const response = await apiClient.post('/api/upload/chunk', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        // 检查响应结果
        if (response.data.success) {
          // 插入图片到编辑器
          // 注意：这里需要根据后端返回的数据结构调整
          const imageUrl = `/api/files/${response.data.filePath || response.data.fileIdentifier}`
          insertFn(imageUrl)
        } else {
          console.error('图片上传失败:', response.data.message)
          alert('图片上传失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('图片上传异常:', error)
        alert('图片上传异常: ' + error.message)
      }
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

    return {
      currentPage,
      userRole,
      userInfo,
      isInstructor,
      isAdmin,
      searchQuery,
      selectedSubject,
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
      questionForm,
      answerForm,
      tagInput,
      selectedQuestion,
      stats,
      hotTags,

      switchPage,
      selectSubject,
      setFilter,
      setQAFilter,
      performSearch,
      handleUploadResource,
      handleAnswerQuestion,
      openAnswerModal,
      closeAnswerModal,
      submitAnswer,
      logout,
      closeAskModal,
      closeQuestionDetailModal,
      addTag,
      removeTag,
      submitQuestion,
      loadQuestions,
      viewQuestionDetail,
      formatTime,
      formatDate,
      fetchStatistics,
      fetchTagStatistics,
      uploadImage,

      handleAnswerAccepted,
      handleAnswerDeleted,
      handleAnswerUpdated
    }
  }
}
</script>

<style>
:root {
  font-size: 62.5%; /* 1rem = 10px */
  --primary-color: #0a84ff;
  --secondary-color: #0b61a4;
  --accent-color: #096dd9;
  --text-dark: #1a1a1a;
  --text-medium: #4d4d4d;
  --text-light: #666;
  --bg-soft: #f0f2f5;
  --bg-light: #f7f9fa;
  --border-color: #eaecef;
  --success-green: #52c41a;
  --warning-yellow: #faad14;
  --danger-red: #f5222d;
  --white: #ffffff;
  --card-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  --transition: all 0.3s ease;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background-color: var(--bg-soft);
  color: var(--text-dark);
  line-height: 1.6;
  padding: 2rem;
  padding-top: 9rem; /* 为固定导航栏留出空间 */
  scroll-behavior: smooth;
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

.feature-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(30rem, 1fr));
  gap: 3rem;
}

.card {
  background: var(--white);
  border-radius: 1.6rem;
  overflow: hidden;
  box-shadow: var(--card-shadow);
  transition: var(--transition);
}

.card:hover {
  transform: translateY(-0.5rem);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.card-img {
  height: 20rem;
  overflow: hidden;
}

.card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: var(--transition);
}

.card:hover .card-img img {
  transform: scale(1.1);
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
  background: var(--bg-light);
  border-radius: 1rem;
  padding: 2rem;
}

.sidebar-header {
  font-size: 1.8rem;
  font-weight: 600;
  margin-bottom: 2rem;
  color: var(--text-dark);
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
  transition: var(--transition);
  color: var(--text-medium);
}

.tree-node:hover,
.tree-node.active {
  background-color: var(--primary-color);
  color: var(--white);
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
  border-left: 2px solid var(--border-color);
  padding-left: 1rem;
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
}

.filter-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 1rem 1.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  cursor: pointer;
  transition: var(--transition);
  color: var(--text-medium);
}

.filter-btn:hover,
.filter-btn.active {
  background-color: var(--primary-color);
  color: var(--white);
  border-color: var(--primary-color);
}

.sort-select {
  padding: 1rem 1.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  background-color: var(--white);
  cursor: pointer;
}

.resource-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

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
  background: var(--bg-light);
  border-radius: 1rem;
  padding: 2rem;
}

.side-header {
  font-size: 1.8rem;
  font-weight: 600;
  margin-bottom: 2rem;
  color: var(--text-dark);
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
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3rem;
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
    flex-wrap: wrap;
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
</style>