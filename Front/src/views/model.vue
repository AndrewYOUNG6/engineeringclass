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
          
          <!-- 轮播图区域 -->
          <section class="carousel-section">
            <div class="carousel-container">
              <!-- 轮播图 -->
              <div 
                class="carousel-wrapper" 
                v-if="carouselImages.length > 0"
                @mouseenter="stopCarouselAutoPlay"
                @mouseleave="startCarouselAutoPlay"
              >
                <div class="carousel-slides" :style="{ transform: `translateX(-${currentCarouselIndex * 100}%)` }">
                  <div 
                    v-for="(image, index) in carouselImages" 
                    :key="image.id || index"
                    class="carousel-slide"
                    @click="handleCarouselClick(image)"
                  >
                    <img :src="getImageUrl(image.url)" :alt="image.title || '轮播图'" />
                    <div v-if="image.title || image.description" class="carousel-caption">
                      <h3 v-if="image.title">{{ image.title }}</h3>
                      <p v-if="image.description">{{ image.description }}</p>
                    </div>
                  </div>
                </div>
                
                <!-- 左右切换按钮 -->
                <button class="carousel-btn carousel-btn-prev" @click="prevCarousel" v-if="carouselImages.length > 1">
                  <i class="fas fa-chevron-left"></i>
                </button>
                <button class="carousel-btn carousel-btn-next" @click="nextCarousel" v-if="carouselImages.length > 1">
                  <i class="fas fa-chevron-right"></i>
                </button>
                
                <!-- 指示器 -->
                <div class="carousel-indicators" v-if="carouselImages.length > 1">
                  <span 
                    v-for="(image, index) in carouselImages" 
                    :key="index"
                    class="indicator"
                    :class="{ active: currentCarouselIndex === index }"
                    @click="goToCarousel(index)"
                  ></span>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-else class="carousel-empty">
                <i class="fas fa-images"></i>
                <p>暂无轮播图</p>
              </div>
              
              <!-- 管理员/教师上传按钮 -->
              <div v-if="isInstructor || isAdmin" class="carousel-admin-panel">
                <button class="btn btn-primary" @click="showCarouselUploadModal = true">
                  <i class="fas fa-plus"></i> 上传轮播图
                </button>
                <button class="btn btn-outline" @click="showCarouselManageModal = true" v-if="carouselImages.length > 0">
                  <i class="fas fa-cog"></i> 管理轮播图
                </button>
              </div>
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
                    <i class="fas fa-upload"></i>上传资源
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
                  <div class="filter-btn" :class="{ active: myResourceSubFilter === 'published' }" @click="myResourceSubFilter = 'published'">
                    <i class="fas fa-check-circle"></i>已发布
                  </div>
                  <div class="filter-btn" :class="{ active: myResourceSubFilter === 'draft' }" @click="myResourceSubFilter = 'draft'">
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
                <div class="publish-mode-tabs">
                  <button 
                    class="mode-tab" 
                    :class="{ active: publishMode === 'text' }"
                    @click="publishMode = 'text'"
                  >
                    <i class="fas fa-file-alt"></i> 纯文本资源
                  </button>
                  <button 
                    class="mode-tab" 
                    :class="{ active: publishMode === 'file' }"
                    @click="publishMode = 'file'"
                  >
                    <i class="fas fa-upload"></i> 文件资源
                  </button>
                </div>
              </div>
              
              <!-- 纯文本资源发布表单 -->
              <div v-if="publishMode === 'text'" class="publish-form text-resource-form">
                <form @submit.prevent="handlePublishTextResource">
                  <div class="form-group">
                    <label>标题 <span class="required">*</span></label>
                    <input v-model="textResourceForm.title" type="text" required placeholder="请输入资源标题" />
                  </div>
                  
                  <div class="form-row">
                    <div class="form-group">
                      <label>科目 <span class="required">*</span></label>
                      <select v-model="textResourceForm.subject" required @change="loadChaptersForSubject(textResourceForm.subject)">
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
                      <select v-model="textResourceForm.chapter" required :disabled="!textResourceForm.subject || loadingChapters">
                        <option value="">
                          {{ !textResourceForm.subject ? '请先选择科目' : (loadingChapters ? '加载中...' : (chaptersLoadError ? '加载失败，请重试' : (availableChapters.length === 0 ? '暂无章节' : '请选择章节'))) }}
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
              
                  <div class="form-group">
                    <label>内容 <span class="required">*</span></label>
                    <div class="editor-wrapper">
                      <Toolbar 
                        :editor="textResourceEditorRef" 
                        :defaultConfig="textResourceEditorConfig.toolbarConfig || {}"
                        style="border-bottom: 1px solid #ccc;"
                      />
                      <Editor
                        v-model="textResourceForm.content"
                        :defaultConfig="textResourceEditorConfig"
                        style="height: 300px; overflow-y: hidden;"
                        @onCreated="handleTextResourceEditorCreated"
                      />
                    </div>
                  </div>
                  
                  <div class="form-group">
                    <label>标签（逗号分隔）</label>
                    <input v-model="textResourceForm.tags" type="text" placeholder="例如：基础,入门,导论" />
              </div>
              
                  <div class="form-group">
                    <label>发布状态</label>
                    <select v-model="textResourceForm.status">
                      <option value="PUBLISHED">立即发布</option>
                      <option value="DRAFT">保存为草稿</option>
                    </select>
                  </div>
                  
                  <div class="form-actions">
                    <button type="button" @click="resetTextForm" class="btn-cancel">取消</button>
                    <button type="submit" class="btn-submit" :disabled="publishingTextResource">
                      <i class="fas fa-spinner fa-spin" v-if="publishingTextResource"></i>
                      {{ editingResourceId ? (textResourceForm.status === 'DRAFT' ? '更新草稿' : '更新资源') : (textResourceForm.status === 'DRAFT' ? '保存草稿' : '发布资源') }}
                    </button>
                </div>
                </form>
              </div>
              
              <!-- 文件资源上传表单 -->
              <div v-if="publishMode === 'file'" class="publish-form file-resource-form">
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
                    <input v-model="uploadForm.title" type="text" required placeholder="请输入资源标题" />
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
                    <label>文件 <span class="required">*</span></label>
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
                    <label>描述</label>
                    <textarea v-model="uploadForm.description" rows="3" placeholder="请输入资源描述"></textarea>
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
                    <button type="submit" class="btn-submit" :disabled="uploading || (!selectedFile && !editingResourceId)">
                      <i class="fas fa-spinner fa-spin" v-if="uploading"></i>
                      {{ editingResourceId ? (uploadForm.status === 'DRAFT' ? '更新草稿' : '更新资源') : (uploadForm.status === 'DRAFT' ? '保存草稿' : '上传资源') }}
                    </button>
                  </div>
                </form>
              </div>
            </div>

            <div class="resource-list">
              <!-- 加载状态 -->
              <div v-if="resourcesLoading" class="loading-state">
                <div class="loading-spinner">
                  <i class="fas fa-spinner fa-spin"></i>
                </div>
                <p>加载中...</p>
              </div>
              
              <!-- 空状态 -->
              <div v-else-if="filteredResources.length === 0" class="empty-state">
                <div class="empty-icon">
                  <i class="fas fa-folder-open"></i>
                </div>
                <h3>暂无学习资源</h3>
                <p v-if="resourceSearchQuery">没有找到与"{{ resourceSearchQuery }}"相关的资源</p>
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
                      <img :src="getVideoThumbnail(resource.url)" alt="视频缩略图" @error="handleImageError" />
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
              <div class="pagination" v-if="totalPages > 1">
                <button 
                  class="page-btn" 
                  @click="goToPage(currentPageNum - 1)" 
                  :disabled="currentPageNum === 1"
                >
                  <i class="fas fa-chevron-left"></i> 上一页
                </button>
                <span class="page-info">第 {{ currentPageNum }} / {{ totalPages }} 页（共 {{ filteredResources.length }} 条）</span>
                <button 
                  class="page-btn" 
                  @click="goToPage(currentPageNum + 1)" 
                  :disabled="currentPageNum === totalPages"
                >
                  下一页 <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>
          </div>
          
          <!-- 右侧辅助信息 -->
          <div class="side-panel">
            <!-- 只在学生界面显示"我的学习进度" -->
            <div v-if="!isInstructor">
              <h3 class="side-header">我的学习进度</h3>
              <div class="chart-container" id="learning-progress-chart"></div>
            </div>
            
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
            
            <div style="margin-top: 3rem" v-if="recommendedResources.length > 0">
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
                <input v-model="uploadForm.title" type="text" required placeholder="请输入资源标题" />
              </div>
              
              <div class="form-group">
                <label>描述</label>
                <textarea v-model="uploadForm.description" rows="3" placeholder="请输入资源描述"></textarea>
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
                  {{ uploading ? '上传中...' : '上传资源' }}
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
        <div v-show="currentPage === 'exam-paper-management' && isInstructor" class="page-container">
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
import { ref, computed, onMounted, nextTick, watch } from 'vue'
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
    const searchQuery = ref('')
    const selectedSubject = ref('data-structure')
    const selectedChapter = ref(null) // 选中的章节
    const expandedSubjects = ref(['data-structure']) // 展开的科目列表
    const currentFilter = ref('all')
    const sortBy = ref('newest')
    const myResourceSubFilter = ref('published') // "我的发布"模式下的子筛选：'published'（已发布）或 'draft'（草稿箱）
    const qaFilter = ref('newest')
    const qaSortBy = ref('comprehensive')
    const resources = ref([]) // 学习资源列表
    const resourcesLoading = ref(false) // 资源加载状态
    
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
    
    // 纯文本资源编辑器配置
    const textResourceEditorConfig = {
      placeholder: '请输入资源内容...',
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
    
    // 纯文本资源编辑器创建回调
    const handleTextResourceEditorCreated = (editor) => {
      textResourceEditorRef.value = editor
      console.log('纯文本资源编辑器初始化成功')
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
          // 设置用户角色，默认为'student'，统一转换为小写
          const role = storedUserInfo.role
          userRole.value = role ? role.toLowerCase() : 'student'
          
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
        expandedSubjects.value.splice(index, 1)
        // 如果收起科目，清除章节选择
        if (selectedSubject.value === subject) {
          selectedChapter.value = null
        }
      } else {
        expandedSubjects.value.push(subject)
      }
      selectedSubject.value = subject
      showPublishSection.value = false // 选择学科时关闭发布区域
    }
    
    // 选择章节
    const selectChapter = async (subject, chapter) => {
      selectedChapter.value = chapter
      showPublishSection.value = false // 选择章节时关闭发布区域
      // 根据科目和章节加载资源
      await loadResourcesByChapter(subject, chapter)
    }
    
    // 根据章节加载资源
    const loadResourcesByChapter = async (subject, chapter) => {
      resourcesLoading.value = true
      try {
        const response = await apiClient.get(`/api/resources/subject/${encodeURIComponent(subject)}/chapter/${encodeURIComponent(chapter)}`)
        if (response.data.success) {
          resources.value = response.data.data || []
        } else {
          console.error('加载章节资源失败:', response.data.message)
        }
      } catch (error) {
        console.error('加载章节资源失败:', error)
      } finally {
        resourcesLoading.value = false
      }
    }
    
    // 获取章节资源数量
    const getChapterCount = (subject, chapter) => {
      if (!resources.value || resources.value.length === 0) return 0
      return resources.value.filter(r => r.subject === subject && r.chapter === chapter).length
    }

    const selectSubject = (subject) => {
      selectedSubject.value = subject
      selectedChapter.value = null // 清除章节选择
    }

    const setFilter = (filter) => {
      currentFilter.value = filter
      showPublishSection.value = false // 切换筛选时关闭发布区域
      if (filter === 'my' && isInstructor.value) {
        loadMyResources() // "我的发布"需要加载我的资源
        myResourceSubFilter.value = 'published' // 默认显示已发布
      } else {
        loadResources()  // 重新加载所有资源
      }
    }
    
    // "我的发布"相关状态
    const myResources = ref([])  // 存储"我的发布"列表
    const loadingMyResources = ref(false)
    
    // 加载我的发布
    const loadMyResources = async () => {
      if (!isInstructor.value || !userInfo.value) {
        return
      }
      
      loadingMyResources.value = true
      try {
        // 添加时间戳防止缓存
        const response = await apiClient.get('/api/resources/my-resources', {
          headers: {
            'X-User-Id': userInfo.value.id
          },
          params: {
            _t: Date.now() // 防止缓存
          }
        })
        
        if (response.data.success) {
          const newMyResources = response.data.data || []
          console.log('加载我的发布成功，共', newMyResources.length, '条资源')
          myResources.value = newMyResources
        } else {
          console.error('加载我的发布失败:', response.data.message)
          myResources.value = []
        }
      } catch (error) {
        console.error('加载我的发布异常:', error)
        myResources.value = []
      } finally {
        loadingMyResources.value = false
      }
    }

    const setQAFilter = (filter) => {
      qaFilter.value = filter
      // 立即重新加载问题列表
      if (currentPage.value === 'qa') {
        loadQuestions()
      }
    }

    // 根据当前页面执行不同的搜索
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
      if (!keyword || !keyword.trim()) {
        // 如果关键词为空，重新加载所有问题
        await loadQuestions()
        return
      }
      
      qaLoading.value = true
      try {
        const response = await apiClient.get('/api/qa/questions/search', {
          params: {
            keyword: keyword.trim(),
            page: 0,
            size: 20
          }
        })
        
        if (response.data.success) {
          qaQuestions.value = response.data.data || []
          console.log('搜索问题成功，找到', qaQuestions.value.length, '条结果')
        } else {
          console.error('搜索问题失败:', response.data.message)
          qaQuestions.value = []
        }
      } catch (error) {
        console.error('搜索问题错误:', error)
        qaQuestions.value = []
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

    // 加载学习资源
    const loadResources = async () => {
      resourcesLoading.value = true
      try {
        // 添加时间戳防止缓存
        const response = await apiClient.get('/api/resources', {
          params: {
            _t: Date.now() // 防止缓存
          }
        })
        if (response.data.success) {
          const newResources = response.data.data || []
          console.log('加载资源成功，共', newResources.length, '条资源')
          resources.value = newResources
        } else {
          console.error('加载资源失败:', response.data.message)
        }
        // 加载推荐资源
        await fetchRecommendedResources()
      } catch (error) {
        console.error('加载资源失败:', error)
      } finally {
        resourcesLoading.value = false
      }
    }

    // 资源发布相关状态
    const showPublishSection = ref(false) // 控制"发布新资源"区域的显示
    const publishMode = ref('text') // 'text' 或 'file'
    const availableChapters = ref([]) // 当前科目可用的章节列表
    const loadingChapters = ref(false) // 正在加载章节列表
    const chaptersLoadError = ref('') // 章节加载错误信息
    const publishingTextResource = ref(false) // 正在发布纯文本资源
    const editingResourceId = ref(null) // 正在编辑的资源ID（null表示新建）
    
    // 纯文本资源表单
    const textResourceForm = ref({
      title: '',
      subject: '',
      chapter: '',
      content: '',
      tags: '',
      status: 'PUBLISHED'
    })
    
    // 富文本编辑器实例
    const textResourceEditorRef = ref(null)
    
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
      duration: null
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
            type: uploadForm.value.type,
            difficulty: uploadForm.value.difficulty,
            status: uploadForm.value.status || 'PUBLISHED',
            duration: uploadForm.value.duration || null,
            tags: uploadForm.value.tags ? uploadForm.value.tags.split(',').map(t => t.trim()) : []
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
      
      // 新建资源或更新资源时需要上传新文件
      if (!selectedFile.value) {
        alert('请选择文件')
        return
      }
      
      uploading.value = true
      uploadProgress.value = 0
      
      try {
        const formData = new FormData()
        formData.append('file', selectedFile.value)
        formData.append('title', uploadForm.value.title)
        formData.append('description', uploadForm.value.description || '')
        formData.append('subject', uploadForm.value.subject)
        formData.append('chapter', uploadForm.value.chapter || '')
        formData.append('type', uploadForm.value.type)
        formData.append('difficulty', uploadForm.value.difficulty)
        formData.append('status', uploadForm.value.status || 'PUBLISHED')
        if (uploadForm.value.duration) {
          formData.append('duration', uploadForm.value.duration)
        }
        if (uploadForm.value.tags) {
          formData.append('tags', uploadForm.value.tags)
        }
        
        // 如果是编辑模式，添加资源ID
        if (editingResourceId.value) {
          formData.append('resourceId', editingResourceId.value)
        }
        
        // 注意：FormData 会自动设置正确的 Content-Type（包括 boundary）
        // 请求拦截器会删除默认的 application/json，让浏览器自动设置
        const response = await apiClient.post('/api/resources/upload', formData, {
          onUploadProgress: (progressEvent) => {
            if (progressEvent.total) {
              uploadProgress.value = Math.round((progressEvent.loaded * 100) / progressEvent.total)
            }
          }
        })
        
        if (response.data.success) {
          // 根据状态显示不同的提示信息
          if (uploadForm.value.status === 'DRAFT') {
            alert('保存成功，前往草稿箱查看')
          } else {
            alert(editingResourceId.value ? '资源更新成功！' : '资源上传成功！')
          }
          resetFileForm()
          // 重新加载资源列表（无论当前筛选模式）
          await loadResources()
          // 如果是教师，总是重新加载"我的发布"列表（确保"我的发布"模式能看到新资源）
          if (isInstructor.value) {
            await loadMyResources()
          }
          showPublishSection.value = false // 发布成功后关闭发布区域
        } else {
          alert((editingResourceId.value ? '更新' : '上传') + '失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('上传失败:', error)
        alert((editingResourceId.value ? '更新' : '上传') + '失败: ' + (error.response?.data?.message || error.message))
      } finally {
        uploading.value = false
        uploadProgress.value = 0
      }
    }
    
    // 处理文件资源发布（新表单）
    const handlePublishFileResource = async () => {
      if (!selectedFile.value) {
        alert('请选择文件')
        return
      }
      await handleResourceUpload()
    }
    
    // 处理纯文本资源发布
    const handlePublishTextResource = async () => {
      if (!textResourceForm.value.title || !textResourceForm.value.subject || !textResourceForm.value.chapter) {
        alert('请填写完整的资源信息')
        return
      }
      
      // 直接使用 v-model 绑定的内容，编辑器会自动更新
      const content = textResourceForm.value.content
      if (!content || content.trim() === '' || content === '<p><br></p>') {
        alert('请输入资源内容')
        return
      }
      
      publishingTextResource.value = true
      
      try {
        const resourceData = {
          title: textResourceForm.value.title,
          subject: textResourceForm.value.subject,
          chapter: textResourceForm.value.chapter,
          content: content,
          type: 'text',
          resourceMode: 'TEXT',
          status: textResourceForm.value.status || 'PUBLISHED',
          tags: textResourceForm.value.tags ? textResourceForm.value.tags.split(',').map(t => t.trim()) : []
        }
        
        let response
        // 判断是更新还是新建
        if (editingResourceId.value) {
          // 更新已有资源
          response = await apiClient.put(`/api/resources/${editingResourceId.value}`, resourceData, {
            headers: {
              'X-User-Id': userInfo.value.id,
              'X-User-Role': userInfo.value.role
            }
          })
        } else {
          // 新建资源
          response = await apiClient.post('/api/resources/text', resourceData)
        }
        
        if (response.data.success) {
          // 根据状态显示不同的提示信息
          if (textResourceForm.value.status === 'DRAFT') {
            alert('保存成功，前往草稿箱查看')
          } else {
            alert(editingResourceId.value ? '资源更新成功！' : '资源发布成功！')
          }
          resetTextForm()
          // 重新加载资源列表（无论当前筛选模式）
          await loadResources()
          // 如果是教师，总是重新加载"我的发布"列表（确保"我的发布"模式能看到新资源）
          if (isInstructor.value) {
            await loadMyResources()
          }
          showPublishSection.value = false // 发布成功后关闭发布区域
        } else {
          alert((editingResourceId.value ? '更新' : '发布') + '失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('发布失败:', error)
        alert((editingResourceId.value ? '更新' : '发布') + '失败: ' + (error.response?.data?.message || error.message))
      } finally {
        publishingTextResource.value = false
      }
    }
    
    // 加载指定科目的章节列表
    const loadChaptersForSubject = async (subject) => {
      // 清除之前的章节选择
      if (publishMode.value === 'text') {
        textResourceForm.value.chapter = ''
      } else {
        uploadForm.value.chapter = ''
      }
      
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
    
    // 重置纯文本资源表单
    const resetTextForm = () => {
      textResourceForm.value = {
        title: '',
        subject: '',
        chapter: '',
        content: '',
        tags: '',
        status: 'PUBLISHED'
      }
      if (textResourceEditorRef.value) {
        textResourceEditorRef.value.clear()
      }
      availableChapters.value = []
      editingResourceId.value = null // 清除编辑ID
      showPublishSection.value = false // 关闭发布区域
    }
    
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
        duration: null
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
    watch(() => textResourceForm.value.subject, (newSubject) => {
      if (newSubject && publishMode.value === 'text') {
        loadChaptersForSubject(newSubject)
      }
    })
    
    watch(() => uploadForm.value.subject, (newSubject) => {
      if (newSubject && publishMode.value === 'file') {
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
        if (myResourceSubFilter.value === 'published') {
          // 只显示已发布的资源
          filtered = filtered.filter(r => r.status === 'PUBLISHED')
        } else if (myResourceSubFilter.value === 'draft') {
          // 只显示草稿资源
          filtered = filtered.filter(r => r.status === 'DRAFT')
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
    const pageSize = ref(6) // 每页最多展示6条资源
    
    // 处理资源搜索
    const handleResourceSearch = () => {
      currentPageNum.value = 1 // 搜索时重置到第一页
    }
    
    // 分页后的资源列表
    const paginatedResources = computed(() => {
      const start = (currentPageNum.value - 1) * pageSize.value
      const end = start + pageSize.value
      return filteredResources.value.slice(start, end)
    })
    
    // 总页数
    const totalPages = computed(() => {
      return Math.ceil(filteredResources.value.length / pageSize.value)
    })
    
    // 跳转到指定页
    const goToPage = (page) => {
      if (page >= 1 && page <= totalPages.value) {
        currentPageNum.value = page
        // 滚动到顶部
        window.scrollTo({ top: 0, behavior: 'smooth' })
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
    
    // 编辑资源
    const editResource = (resource) => {
      // 保存正在编辑的资源ID
      editingResourceId.value = resource.id
      
      if (resource.resourceMode === 'TEXT') {
        // 编辑纯文本资源
        publishMode.value = 'text'
        textResourceForm.value = {
          title: resource.title,
          subject: resource.subject,
          chapter: resource.chapter || '',
          content: resource.content || '',
          tags: resource.tags ? resource.tags.join(',') : '',
          status: resource.status || 'PUBLISHED'
        }
        // 显示发布区域
        showPublishSection.value = true
        // 滚动到发布区域
        nextTick(() => {
          const publishSection = document.querySelector('.resource-publish-section')
          if (publishSection) {
            publishSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
          }
          // 编辑器内容会通过 v-model 自动更新，如果需要手动设置可以使用：
          if (textResourceEditorRef.value && resource.content) {
            textResourceEditorRef.value.setHtml(resource.content)
            // 同时更新表单数据
            textResourceForm.value.content = resource.content
          }
        })
      } else {
        // 编辑文件资源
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
          duration: resource.duration || null
        }
        // 保存当前文件的URL，用于显示
        currentFileUrl.value = resource.url || null
        // 显示发布区域
        showPublishSection.value = true
        // 滚动到发布区域
        nextTick(() => {
          const publishSection = document.querySelector('.resource-publish-section')
          if (publishSection) {
            publishSection.scrollIntoView({ behavior: 'smooth', block: 'start' })
          }
        })
      }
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
        } else {
          alert('删除失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('删除失败:', error)
        alert('删除失败: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // 获取视频缩略图（占位符）
    const getVideoThumbnail = (url) => {
      // 这里可以后续实现视频缩略图生成
      // 暂时返回一个占位图
      return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgZmlsbD0iIzMzMzMzMyIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjZmZmIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+5LiK5LygPC90ZXh0Pjwvc3ZnPg=='
    }
    
    // 处理图片加载错误
    const handleImageError = (event) => {
      event.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEyMCIgZmlsbD0iI2VlZSIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+5Zu+54mH5pyq5Yqg6L29PC90ZXh0Pjwvc3ZnPg=='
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
    
    // 预览资源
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
      selectedResource.value = resource
      showResourcePreview.value = true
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
    
    // 推荐资源数据（从后端获取）
    const recommendedResources = ref([])
    
    // 获取推荐资源（从后端获取，按浏览量排序前5名）
    const fetchRecommendedResources = async () => {
      try {
        const response = await apiClient.get('/api/resources/recommended')
        if (response.data.success) {
          recommendedResources.value = response.data.data || []
        } else {
          console.error('获取推荐资源失败:', response.data.message)
          recommendedResources.value = []
        }
      } catch (error) {
        console.error('获取推荐资源失败:', error)
        recommendedResources.value = []
      }
    }
    
    // 获取学科资源数量
    const getSubjectCount = (subjectName) => {
      return resources.value.filter(r => r.subject === subjectName).length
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
    
    // 监听筛选条件变化，重置页码
    watch([selectedSubject, currentFilter, sortBy, resourceSearchQuery], () => {
      currentPageNum.value = 1
    })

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
    watch(currentPage, (newPage, oldPage) => {
      // 页面切换时清空搜索关键词，避免跨页面搜索混乱
      if (newPage !== oldPage) {
        searchQuery.value = ''
        // 如果是学习资源页面，也清空资源搜索关键词
        if (newPage === 'learning-resources') {
          resourceSearchQuery.value = ''
        }
      }
      
      if (newPage === 'qa') {
        loadQuestions()
        fetchStatistics()
      } else if (newPage === 'learning-resources') {
        loadResources()
      }
    })

    // 组件挂载时加载资源
    onMounted(() => {
      if (currentPage.value === 'learning-resources') {
        loadResources()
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

    // 上传图片函数（改为使用简单上传接口，不依赖分片和 Redis）
    const uploadImage = async (file, insertFn) => {
      // 创建FormData对象
      const formData = new FormData()
      formData.append('file', file)
      
      try {
        // 发送上传请求到新的简单图片上传接口
        const response = await apiClient.post('/api/simple-upload/image', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
        // 检查响应结果
        if (response.data.success) {
          // 后端已经返回可直接访问的图片URL
          const imageUrl = response.data.url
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
    
    // 跳转到个人中心
    const goToProfile = () => {
      router.push('/profile')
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
      textResourceEditorConfig,
      handleCreated,
      handleAnswerEditorCreated,
      handleTextResourceEditorCreated,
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
      textResourceForm,
      textResourceEditorRef,
      publishingTextResource,
      availableChapters,
      loadingChapters,
      chaptersLoadError,
      handlePublishTextResource,
      handlePublishFileResource,
      loadChaptersForSubject,
      resetTextForm,
      resetFileForm,
      triggerFileInput,
      clearSelectedFile,
      // 我的发布相关
      myResources,
      loadingMyResources,
      loadMyResources,
      myResourceSubFilter,
      // 新增的资源相关功能
      resourceSearchQuery,
      handleResourceSearch,
      paginatedResources,
      currentPageNum,
      totalPages,
      goToPage,
      getResourceTypeIcon,
      getTextPreview,
      canManageResource,
      editResource,
      deleteResource,
      getVideoThumbnail,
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
      getSubjectCount,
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
      handleAnswerUpdated,
      viewResource,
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
      handleCarouselClick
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
  margin-bottom: 2rem;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-input-wrapper .search-icon {
  position: absolute;
  left: 1.5rem;
  color: var(--text-light);
  font-size: 1.4rem;
}

.search-input {
  width: 100%;
  padding: 1.2rem 1.5rem 1.2rem 4.5rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  font-size: 1.4rem;
  transition: var(--transition);
}

.search-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(10, 132, 255, 0.1);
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
  padding: 2rem;
  background: var(--white);
  border: 1px solid var(--border-color);
  border-radius: 1rem;
  transition: var(--transition);
  gap: 1.5rem;
}

.resource-card:hover {
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(10, 132, 255, 0.1);
  transform: translateY(-2px);
}

/* 资源类型图标 */
.resource-icon {
  width: 5rem;
  height: 5rem;
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  flex-shrink: 0;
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
  gap: 0.4rem;
  padding: 0.4rem 1rem;
  background: var(--bg-light);
  border-radius: 1.6rem;
  font-size: 1.2rem;
  color: var(--text-medium);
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
  padding: 6rem 2rem;
}

.empty-icon {
  font-size: 6rem;
  color: var(--text-light);
  margin-bottom: 2rem;
  opacity: 0.5;
}

.empty-state h3 {
  font-size: 2rem;
  color: var(--text-dark);
  margin-bottom: 1rem;
}

.empty-state p {
  font-size: 1.4rem;
  color: var(--text-medium);
  margin-bottom: 2rem;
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

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 2rem;
  margin-top: 3rem;
  padding: 2rem;
}

.page-btn {
  padding: 1rem 2rem;
  border: 1px solid var(--border-color);
  border-radius: 0.8rem;
  background: var(--white);
  color: var(--text-dark);
  font-size: 1.4rem;
  cursor: pointer;
  transition: var(--transition);
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.page-btn:hover:not(:disabled) {
  background: var(--primary-color);
  color: var(--white);
  border-color: var(--primary-color);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 1.4rem;
  color: var(--text-medium);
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

</style>