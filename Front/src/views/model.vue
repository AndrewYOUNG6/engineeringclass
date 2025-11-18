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
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'home' }" @click="switchPage('home')">首页</a></li>
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'learning-resources' }" @click="switchPage('learning-resources')">学习资源</a></li>
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'qa' }" @click="switchPage('qa')">疑点解答</a></li>
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'learning-path' }" @click="switchPage('learning-path')">学习路径</a></li>
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'exam-simulation' }" @click="switchPage('exam-simulation')">模拟考试</a></li>
          <li><a href="#" class="nav-link" :class="{ active: currentPage === 'wrong-questions' }" @click="switchPage('wrong-questions')">错题本</a></li>
          <li><router-link to="/upload" class="nav-link">文件上传</router-link></li>
          <li v-if="isInstructor"><a href="#" class="nav-link" :class="{ active: currentPage === 'student-management' }" @click="switchPage('student-management')">学生管理</a></li>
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
              <img :src="userInfo.avatar || '/default-avatar.png'" :alt="userInfo.name" class="user-avatar">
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

      <!-- 首页 -->
      <div class="page-container" v-if="currentPage === 'home'">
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
      <div class="page-container" v-if="currentPage === 'learning-resources'">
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
      <div class="page-container" v-if="currentPage === 'qa'">
        <!-- 疑点解答内容 -->
        <div class="three-column-layout">
          <!-- 左侧统计信息 -->
          <div class="side-panel">
            <h3 class="side-header">问答统计</h3>
            <div class="chart-container">
              <div id="qa-stats-chart" style="width: 100%; height: 100%"></div>
            </div>
            
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-number">1,234</div>
                <div class="stat-label">总问题数</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">86%</div>
                <div class="stat-label">解决率</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">45</div>
                <div class="stat-label">今日新增</div>
              </div>
              <div class="stat-card">
                <div class="stat-number">12</div>
                <div class="stat-label">待解决</div>
              </div>
            </div>
            
            <h3 class="side-header">热门标签</h3>
            <ul class="resource-list-side">
              <li class="resource-item">
                <span class="resource-index">1</span>
                <span class="resource-title">数据结构</span>
                <span class="resource-count">234</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">2</span>
                <span class="resource-title">操作系统</span>
                <span class="resource-count">198</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">3</span>
                <span class="resource-title">计算机网络</span>
                <span class="resource-count">176</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">4</span>
                <span class="resource-title">数据库</span>
                <span class="resource-count">154</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">5</span>
                <span class="resource-title">算法</span>
                <span class="resource-count">123</span>
              </li>
            </ul>
          </div>
          
          <!-- 中间问题列表 -->
          <div class="main-content">
            <div class="content-header">
              <div class="qa-top">
                <h2 class="section-title">疑点解答</h2>
                <div class="qa-actions">
                  <button class="btn btn-primary" @click="$router.push('/ask')">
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
              <div class="question-item">
                <div class="question-votes">
                  <button class="vote-btn up">
                    <i class="fas fa-chevron-up"></i>
                  </button>
                  <span class="vote-count">24</span>
                  <button class="vote-btn down">
                    <i class="fas fa-chevron-down"></i>
                  </button>
                </div>
                
                <div class="question-main">
                  <h3 class="question-title">
                    <a href="#">关于二叉搜索树的中序遍历问题</a>
                    <span class="status-badge solved">已解决</span>
                  </h3>
                  <p class="question-summary">
                    在学习二叉搜索树时，我对中序遍历的结果有些疑惑。为什么中序遍历的结果总是有序的？有没有特殊情况？
                  </p>
                  
                  <div class="question-meta">
                    <div class="tags">
                      <span class="tag">数据结构</span>
                      <span class="tag">二叉树</span>
                      <span class="tag">遍历算法</span>
                    </div>
                    
                    <div class="meta-info">
                      <span><i class="fas fa-user"></i> 张三</span>
                      <span><i class="fas fa-clock"></i> 2小时前</span>
                      <span><i class="fas fa-comments"></i> 5回答</span>
                      <span><i class="fas fa-eye"></i> 127浏览</span>
                    </div>
                  </div>
                  
                  <!-- 回答问题按钮，仅指导者可见 -->
                  <div class="instructor-actions" v-if="isInstructor">
                    <button class="btn btn-outline" @click="handleAnswerQuestion(1)">
                      <i class="fas fa-reply"></i> 回答问题
                    </button>
                  </div>
                </div>
              </div>
              
              <div class="question-item">
                <div class="question-votes">
                  <button class="vote-btn up">
                    <i class="fas fa-chevron-up"></i>
                  </button>
                  <span class="vote-count">18</span>
                  <button class="vote-btn down">
                    <i class="fas fa-chevron-down"></i>
                  </button>
                </div>
                
                <div class="question-main">
                  <h3 class="question-title">
                    <a href="#">TCP三次握手过程中的状态转换</a>
                    <span class="status-badge unsolved">未解决</span>
                  </h3>
                  <p class="question-summary">
                    在TCP三次握手过程中，客户端和服务器端的状态是如何转换的？SYN洪水攻击是如何利用这个过程的？
                  </p>
                  
                  <div class="question-meta">
                    <div class="tags">
                      <span class="tag">计算机网络</span>
                      <span class="tag">TCP</span>
                      <span class="tag">网络安全</span>
                    </div>
                    
                    <div class="meta-info">
                      <span><i class="fas fa-user"></i> 李四</span>
                      <span><i class="fas fa-clock"></i> 4小时前</span>
                      <span><i class="fas fa-comments"></i> 3回答</span>
                      <span><i class="fas fa-eye"></i> 98浏览</span>
                    </div>
                  </div>
                  
                  <!-- 回答问题按钮，仅指导者可见 -->
                  <div class="instructor-actions" v-if="isInstructor">
                    <button class="btn btn-outline" @click="handleAnswerQuestion(2)">
                      <i class="fas fa-reply"></i> 回答问题
                    </button>
                  </div>
                </div>
              </div>
              
              <div class="question-item">
                <div class="question-votes">
                  <button class="vote-btn up">
                    <i class="fas fa-chevron-up"></i>
                  </button>
                  <span class="vote-count">15</span>
                  <button class="vote-btn down">
                    <i class="fas fa-chevron-down"></i>
                  </button>
                </div>
                
                <div class="question-main">
                  <h3 class="question-title">
                    <a href="#">数据库事务的ACID特性实现原理</a>
                    <span class="status-badge solved">已解决</span>
                  </h3>
                  <p class="question-summary">
                    数据库事务的ACID特性是如何实现的？特别是隔离性和持久性，底层用了哪些技术？
                  </p>
                  
                  <div class="question-meta">
                    <div class="tags">
                      <span class="tag">数据库</span>
                      <span class="tag">事务</span>
                      <span class="tag">并发控制</span>
                    </div>
                    
                    <div class="meta-info">
                      <span><i class="fas fa-user"></i> 王五</span>
                      <span><i class="fas fa-clock"></i> 1天前</span>
                      <span><i class="fas fa-comments"></i> 7回答</span>
                      <span><i class="fas fa-eye"></i> 215浏览</span>
                    </div>
                  </div>
                  
                  <!-- 回答问题按钮，仅指导者可见 -->
                  <div class="instructor-actions" v-if="isInstructor">
                    <button class="btn btn-outline" @click="handleAnswerQuestion(3)">
                      <i class="fas fa-reply"></i> 回答问题
                    </button>
                  </div>
                </div>
              </div>
              
              <div class="question-item">
                <div class="question-votes">
                  <button class="vote-btn up">
                    <i class="fas fa-chevron-up"></i>
                  </button>
                  <span class="vote-count">12</span>
                  <button class="vote-btn down">
                    <i class="fas fa-chevron-down"></i>
                  </button>
                </div>
                
                <div class="question-main">
                  <h3 class="question-title">
                    <a href="#">进程调度算法的比较与选择</a>
                    <span class="status-badge unsolved">未解决</span>
                  </h3>
                  <p class="question-summary">
                    在不同的应用场景下，如何选择合适的进程调度算法？各种算法的优缺点是什么？
                  </p>
                  
                  <div class="question-meta">
                    <div class="tags">
                      <span class="tag">操作系统</span>
                      <span class="tag">进程管理</span>
                      <span class="tag">调度算法</span>
                    </div>
                    
                    <div class="meta-info">
                      <span><i class="fas fa-user"></i> 赵六</span>
                      <span><i class="fas fa-clock"></i> 1天前</span>
                      <span><i class="fas fa-comments"></i> 4回答</span>
                      <span><i class="fas fa-eye"></i> 156浏览</span>
                    </div>
                  </div>
                  
                  <!-- 回答问题按钮，仅指导者可见 -->
                  <div class="instructor-actions" v-if="isInstructor">
                    <button class="btn btn-outline" @click="handleAnswerQuestion(4)">
                      <i class="fas fa-reply"></i> 回答问题
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 右侧辅助信息 -->
          <div class="side-panel">
            <h3 class="side-header">本周热门问题</h3>
            <ul class="resource-list-side">
              <li class="resource-item">
                <span class="resource-title">关于B+树索引的实现原理</span>
                <span class="resource-count">89</span>
              </li>
              <li class="resource-item">
                <span class="resource-title">虚拟内存管理中的页面置换算法</span>
                <span class="resource-count">76</span>
              </li>
              <li class="resource-item">
                <span class="resource-title">Dijkstra算法的时间复杂度分析</span>
                <span class="resource-count">65</span>
              </li>
              <li class="resource-item">
                <span class="resource-title">HTTP与HTTPS的区别及安全性</span>
                <span class="resource-count">58</span>
              </li>
              <li class="resource-item">
                <span class="resource-title">死锁的四个必要条件及处理方法</span>
                <span class="resource-count">52</span>
              </li>
            </ul>
            
            <h3 class="side-header">答题达人榜</h3>
            <ul class="resource-list-side">
              <li class="resource-item">
                <span class="resource-index">1</span>
                <span class="resource-title">计算机大神</span>
                <span class="resource-count">142</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">2</span>
                <span class="resource-title">代码诗人</span>
                <span class="resource-count">128</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">3</span>
                <span class="resource-title">算法专家</span>
                <span class="resource-count">96</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">4</span>
                <span class="resource-title">网络达人</span>
                <span class="resource-count">87</span>
              </li>
              <li class="resource-item">
                <span class="resource-index">5</span>
                <span class="resource-title">数据库专家</span>
                <span class="resource-count">75</span>
              </li>
            </ul>
          </div>
        </div>
      </div>
      
      <!-- 学习路径页面 -->
      <div class="page-container" v-if="currentPage === 'learning-path'">
        <LearningPath />
      </div>
      
      <!-- 模拟考试页面 -->
      <div class="page-container" v-if="currentPage === 'exam-simulation'">
        <ExamSimulation />
      </div>
      
      <!-- 错题本页面 -->
      <div class="page-container" v-if="currentPage === 'wrong-questions'">
        <WrongQuestions />
      </div>
      
      <!-- 学生管理页面 -->
      <div class="page-container" v-if="currentPage === 'student-management' && isInstructor">
        <StudentManagement />
      </div>
    </div>
    
    <!-- 页脚组件 -->
    <AppFooter />
  </div>
</template>

<script>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import * as echarts from 'echarts'
import LearningPath from '@/components/specific/LearningPath.vue'
import ExamSimulation from '@/components/specific/ExamSimulation.vue'
import WrongQuestions from '@/components/specific/WrongQuestions.vue'
import StudentManagement from '@/components/specific/StudentManagement.vue'
import AppFooter from '@/components/AppFooter.vue'

export default {
  name: 'Model',
  components: {
    LearningPath,
    ExamSimulation,
    WrongQuestions,
    StudentManagement,
    AppFooter
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const currentPage = ref('home')
    const userRole = ref('') // 用户角色：'student', 'instructor', 'admin'
    const userInfo = ref(null) // 用户信息
    const showUserMenu = ref(false) // 是否显示用户菜单
    const searchQuery = ref('')
    const selectedSubject = ref('data-structure')
    const currentFilter = ref('all')
    const sortBy = ref('newest')
    const qaFilter = ref('newest')
    const qaSortBy = ref('comprehensive')

    // 检查用户是否为指导者
    const isInstructor = computed(() => {
      // 支持大小写不敏感的角色判断
      const role = userRole.value?.toLowerCase()
      return role === 'instructor' || role === 'admin'
    })

    // 检查用户是否为管理员
    const isAdmin = computed(() => {
      // 支持大小写不敏感的角色判断
      const role = userRole.value?.toLowerCase()
      return role === 'admin'
    })

    // 在组件挂载时获取用户信息
    onMounted(() => {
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
        }
      } catch (e) {
        console.error('解析用户信息失败:', e)
      }
      
      // 为了调试，打印用户信息
      console.log('当前用户信息:', userInfo.value)
      console.log('当前用户角色:', userRole.value)
      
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

        // 初始化问题统计图表
        if (qaChartElement) {
          const qaChart = echarts.init(qaChartElement)
          qaChart.setOption({
            tooltip: {
              trigger: 'axis'
            },
            legend: {
              data: ['提问数', '解决数'],
              textStyle: {
                color: '#1a1a1a'
              }
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '3%',
              containLabel: true
            },
            xAxis: {
              type: 'category',
              boundaryGap: false,
              data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
              axisLine: {
                lineStyle: {
                  color: '#909399'
                }
              },
              axisLabel: {
                color: '#666'
              }
            },
            yAxis: {
              type: 'value',
              axisLine: {
                lineStyle: {
                  color: '#909399'
                }
              },
              axisLabel: {
                color: '#666'
              },
              splitLine: {
                lineStyle: {
                  color: '#f0f2f5'
                }
              }
            },
            series: [
              {
                name: '提问数',
                type: 'line',
                data: [12, 15, 8, 20, 18, 25, 30]
              },
              {
                name: '解决数',
                type: 'line',
                data: [5, 12, 9, 15, 14, 20, 26]
              }
            ]
          })
        }
      })
    })

    const switchPage = (page) => {
      currentPage.value = page
      // 如果当前不在model页面，先跳转到model页面
      if (route.path !== '/model') {
        router.push('/model')
      }
    }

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
      // 跳转到文件上传页面
      console.log('跳转到文件上传页面')
      $router.push('/upload')
    }

    // 处理回答问题按钮点击事件
    const handleAnswerQuestion = (questionId) => {
      console.log('回答问题按钮被点击，问题ID:', questionId)
      alert(`回答问题功能待实现，问题ID: ${questionId}`)
      // 这里可以添加回答问题的逻辑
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

    onMounted(() => {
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

        // 初始化问题统计图表
        if (qaChartElement) {
          const qaChart = echarts.init(qaChartElement)
          qaChart.setOption({
            tooltip: {
              trigger: 'axis'
            },
            legend: {
              data: ['提问数', '解决数'],
              textStyle: {
                color: '#1a1a1a'
              }
            },
            grid: {
              left: '3%',
              right: '4%',
              bottom: '3%',
              containLabel: true
            },
            xAxis: {
              type: 'category',
              boundaryGap: false,
              data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
              axisLine: {
                lineStyle: {
                  color: '#909399'
                }
              },
              axisLabel: {
                color: '#666'
              }
            },
            yAxis: {
              type: 'value',
              axisLine: {
                lineStyle: {
                  color: '#909399'
                }
              },
              axisLabel: {
                color: '#666'
              },
              splitLine: {
                lineStyle: {
                  color: '#f0f2f5'
                }
              }
            },
            series: [
              {
                name: '提问数',
                type: 'line',
                data: [12, 15, 8, 20, 18, 25, 30]
              },
              {
                name: '解决数',
                type: 'line',
                data: [5, 12, 9, 15, 14, 20, 26]
              }
            ]
          })
        }
      })
    })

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
      switchPage,
      selectSubject,
      setFilter,
      setQAFilter,
      performSearch,
      handleUploadResource,
      handleAnswerQuestion,
      logout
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
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
      'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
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
  min-width: 8rem;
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

.chart-container {
  height: 20rem;
  margin-bottom: 2rem;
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

.vote-btn {
  background: none;
  border: none;
  color: var(--text-light);
  cursor: pointer;
  font-size: 1.6rem;
  transition: var(--transition);
  padding: 0.5rem;
}

.vote-btn:hover {
  color: var(--primary-color);
}

.vote-count {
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
</style>