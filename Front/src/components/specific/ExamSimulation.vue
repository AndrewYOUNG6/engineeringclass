<template>
  <div class="exam-simulation-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-vial"></i> 模拟考试
      </h2>
      <p class="page-description">通过模拟考试检验学习成果，查漏补缺</p>
    </div>

    <!-- Phase 1: Grading Wait Page -->
    <div v-if="examPhase === 'grading'" class="grading-wait-view">
      <div class="grading-card">
        <div class="grading-animation">
          <div class="spinner"></div>
          <div class="grading-icon">
            <i class="fas fa-check-double"></i>
          </div>
        </div>
        <h2>正在评判客观题...</h2>
        <p class="grading-hint">系统正在自动批改您的答卷</p>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: gradingProgress + '%' }"></div>
        </div>
        <p class="progress-text">{{ gradingProgress }}%</p>
      </div>
    </div>

    <!-- Phase 2: Self-Grading Page (for subjective questions) -->
    <div v-else-if="examPhase === 'self-grading'" class="self-grading-view">
      <div class="self-grading-header">
        <h2><i class="fas fa-edit"></i> 主观题自我评分</h2>
        <p>请根据参考答案，为您的主观题答案评分</p>
      </div>
      
      <div class="self-grading-list">
        <div 
          v-for="(question, index) in subjectiveQuestions" 
          :key="question.id"
          class="self-grade-card"
        >
          <div class="sg-card-header">
            <span class="sg-number">第 {{ question.questionNumber || (index + 1) }} 题</span>
            <span class="sg-type-badge">主观题</span>
            <span class="sg-max-score">满分: {{ question.score || 10 }}分</span>
          </div>
          
          <div class="sg-content">
            <div class="sg-section">
              <h4><i class="fas fa-question-circle"></i> 题目</h4>
              <p>{{ question.content }}</p>
            </div>
            
            <div class="sg-section sg-reference">
              <h4><i class="fas fa-lightbulb"></i> 参考答案</h4>
              <p>{{ question.correctAnswer || '暂无参考答案' }}</p>
            </div>
            
            <div class="sg-section sg-user-answer">
              <h4><i class="fas fa-user"></i> 您的答案</h4>
              <div class="user-answer-content" v-html="userAnswers[question.id] || '未作答'"></div>
            </div>
          </div>
          
          <div class="sg-score-input">
            <label>自评得分:</label>
            <input 
              type="number" 
              v-model.number="selfGrades[question.id]" 
              :min="0" 
              :max="question.score || 10"
              placeholder="0"
            />
            <span class="sg-max">/ {{ question.score || 10 }} 分</span>
          </div>
        </div>
      </div>
      
      <div class="self-grading-actions">
        <button class="btn-submit-grades" @click="submitSelfGrades">
          <i class="fas fa-check"></i> 提交自评，查看结果
        </button>
      </div>
    </div>

    <!-- Phase 3: Final Result View -->
    <div v-else-if="examPhase === 'result'" class="final-result-view">
      <div class="result-container">
        <div class="result-trophy">
          <i class="fas fa-trophy"></i>
        </div>
        <h2>考试完成</h2>
        
        <div class="total-score-card">
          <div class="score-circle">
            <span class="score-number">{{ examResult?.totalScore || 0 }}</span>
            <span class="score-unit">分</span>
          </div>
        </div>
        
        <div class="score-breakdown">
          <div class="breakdown-item">
            <div class="breakdown-icon bg-blue"><i class="fas fa-list-ol"></i></div>
            <div class="breakdown-info">
              <span class="breakdown-label">客观题得分</span>
              <span class="breakdown-value">{{ examResult?.objectiveScore || 0 }}分</span>
            </div>
          </div>
          <div class="breakdown-item">
            <div class="breakdown-icon bg-purple"><i class="fas fa-pen"></i></div>
            <div class="breakdown-info">
              <span class="breakdown-label">主观题得分</span>
              <span class="breakdown-value">{{ examResult?.subjectiveScore || 0 }}分</span>
            </div>
          </div>
          <div class="breakdown-item">
            <div class="breakdown-icon bg-green"><i class="fas fa-check-circle"></i></div>
            <div class="breakdown-info">
              <span class="breakdown-label">正确率</span>
              <span class="breakdown-value">{{ (examResult?.correctRate || 0).toFixed(1) }}%</span>
            </div>
          </div>
          <div class="breakdown-item">
            <div class="breakdown-icon bg-orange"><i class="fas fa-clock"></i></div>
            <div class="breakdown-info">
              <span class="breakdown-label">用时</span>
              <span class="breakdown-value">{{ formatExamDuration() }}</span>
            </div>
          </div>
        </div>
        
        <div class="answer-details" v-if="examResult?.details && examResult.details.length > 0">
          <h3>答题详情</h3>
          <div class="details-list">
            <div 
              v-for="(detail, index) in examResult.details" 
              :key="index"
              :class="['detail-card', detail.correct ? 'is-correct' : 'is-wrong']"
            >
              <!-- Header Row -->
              <div class="detail-header">
                <div class="detail-left">
                  <span class="q-num">第{{ index + 1 }}题</span>
                  <span :class="['status-badge', detail.correct ? 'badge-correct' : 'badge-wrong']">
                    <i :class="detail.correct ? 'fas fa-check' : 'fas fa-times'"></i>
                    {{ detail.correct ? '正确' : '错误' }}
                  </span>
                  <span class="q-type">{{ getQuestionTypeText(detail.type) }}</span>
                </div>
                <div class="detail-right">
                  <span class="q-score">{{ detail.correct ? '+' : '' }}{{ detail.score || 0 }}分</span>
                </div>
              </div>
              
              <!-- 题目内容 - 始终显示 -->
              <div class="question-content-display">
                <p class="question-text">{{ detail.content || '题目内容加载中...' }}</p>
              </div>
              
              <!-- Answer Info - 显示用户答案和正确答案 -->
              <div class="answer-info">
                <div class="answer-compare">
                  <span class="your-ans"><strong>你的答案:</strong> {{ detail.userAnswer || '未作答' }}</span>
                  <span class="correct-ans"><strong>正确答案:</strong> {{ detail.correctAnswer || '暂无' }}</span>
                </div>
              </div>
              
              <!-- Action Buttons - Only for wrong answers -->
              <div class="wrong-info" v-if="!detail.correct">
                
                <!-- Action Buttons - Only for wrong answers -->
                <div class="action-buttons">
                  <button type="button" class="act-btn act-mistake" @click.stop="addToMistakeBook(detail, index)">
                    <i class="fas fa-bookmark"></i> 添加错题本
                  </button>
                  <button type="button" class="act-btn act-discuss" @click.stop="goToDiscussion(detail)">
                    <i class="fas fa-comments"></i> 社区讨论
                  </button>
                  <button type="button" class="act-btn act-knowledge" @click.stop="goToKnowledgePoint(detail)">
                    <i class="fas fa-book"></i> 知识点
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="result-actions">
          <button class="btn-view-wrong" @click="viewWrongAnswers">
            <i class="fas fa-search"></i> 查看错题
          </button>
          <button class="btn-retry" @click="retryExam">
            <i class="fas fa-redo"></i> 再考一次
          </button>
          <button class="btn-back" @click="backToList">
            <i class="fas fa-arrow-left"></i> 返回列表
          </button>
        </div>
      </div>
    </div>

    <!-- Exam Taking View -->
    <div v-else-if="isTakingExam" class="exam-taking-view">
        <!-- Fixed Header Bar -->
        <div class="exam-header-bar">
          <div class="exam-header-content">
            <!-- Left Section: Title & Mode Toggle -->
            <div class="header-section header-left">
              <h3 class="exam-title-small">{{ currentExamSession?.examPaper?.title || '考试进行中' }}</h3>
              <button class="btn-mode-toggle" @click="viewMode = viewMode === 'single' ? 'full' : 'single'">
                <i :class="viewMode === 'single' ? 'fas fa-th-list' : 'fas fa-file-alt'"></i>
                <span>{{ viewMode === 'single' ? '整卷预览' : '逐题模式' }}</span>
              </button>
            </div>

            <!-- Center Section: Timer -->
            <div class="header-section header-center">
              <div class="timer-display">
                <i class="fas fa-clock"></i>
                <span class="time-text">{{ formattedTime }}</span>
              </div>
            </div>

            <!-- Right Section: Action Buttons -->
            <div class="header-section header-right">
              <button class="btn-action btn-save" @click="saveDraft">
                <i class="fas fa-save"></i>
                <span>暂存</span>
              </button>
              <button class="btn-action btn-submit-early" @click="finishExam(false)">
                <i class="fas fa-paper-plane"></i>
                <span>提前交卷</span>
              </button>
              <button class="btn-action btn-submit" @click="finishExam(false)">
                <i class="fas fa-check-circle"></i>
                <span>交卷</span>
              </button>
            </div>
          </div>
        </div>
        
        <div class="exam-content-wrapper">
          <!-- Answer Status Sidebar -->
          <div class="answer-sidebar">
            <h4>答题卡</h4>
            <div class="question-grid">
              <div
                v-for="(q, index) in currentQuestions"
                :key="q.id"
                :class="[
                  'question-num',
                  { 
                    'answered': answerStatus[q.id],
                    'current': currentQuestionIndex === index
                  }
                ]"
                @click="currentQuestionIndex = index"
              >
                {{ index + 1 }}
              </div>
            </div>
          </div>

          <!-- Single Question View -->
          <div class="question-area" v-if="viewMode === 'single' && currentQuestions.length > 0">
              <div class="question-progress">
                  题目 {{ currentQuestionIndex + 1 }} / {{ currentQuestions.length }}
              </div>
              
              <div class="current-question-card">
                  <div class="q-title">
                     <span class="q-type-badge">{{ getQuestionTypeText(currentQuestions[currentQuestionIndex].questionType) }}</span>
                     <span class="q-score">({{ currentQuestions[currentQuestionIndex].score || 5 }}分)</span>
                     {{ currentQuestions[currentQuestionIndex].content }}
                  </div>
                  
                  <!-- Options for objective questions -->
                  <div class="q-options" v-if="isObjectiveQuestion(currentQuestions[currentQuestionIndex].questionType)">
                       <div 
                         v-for="(val, key) in currentQuestions[currentQuestionIndex].options" 
                         :key="key" 
                         class="option-row"
                         :class="{ 'selected': userAnswers[currentQuestions[currentQuestionIndex].id] === key }"
                         @click="() => {
                             userAnswers[currentQuestions[currentQuestionIndex].id] = key;
                             answerStatus[currentQuestions[currentQuestionIndex].id] = true;
                             submitAnswer(currentQuestions[currentQuestionIndex].id, key);
                         }"
                       >
                           <span class="option-key">{{ key }}.</span>
                           <span class="option-val">{{ val }}</span>
                       </div>
                  </div>

                  <!-- Rich text editor for subjective questions -->
                  <div class="q-subjective" v-else>
                    <QuillEditor
                      v-model:content="userAnswers[currentQuestions[currentQuestionIndex].id]"
                      contentType="html"
                      theme="snow"
                      :toolbar="[
                        ['bold', 'italic', 'underline'],
                        [{ 'list': 'ordered'}, { 'list': 'bullet' }],
                        ['clean']
                      ]"
                      @update:content="() => {
                        answerStatus[currentQuestions[currentQuestionIndex].id] = true;
                        submitAnswer(currentQuestions[currentQuestionIndex].id, userAnswers[currentQuestions[currentQuestionIndex].id]);
                      }"
                      style="height: 200px; margin-bottom: 50px;"
                    />
                  </div>
              </div>
              
              <div class="taking-nav">
                   <button class="nav-btn nav-btn-prev" @click="prevQuestion" :disabled="currentQuestionIndex===0">
                      <i class="fas fa-chevron-left"></i>
                      <span>上一题</span>
                   </button>
                   <button class="nav-btn nav-btn-next" @click="nextQuestion" :disabled="currentQuestionIndex===currentQuestions.length-1">
                      <span>下一题</span>
                      <i class="fas fa-chevron-right"></i>
                   </button>
              </div>
          </div>

          <!-- Full Paper View -->
          <div class="full-paper-view" v-else-if="viewMode === 'full' && currentQuestions.length > 0">
            <div class="paper-header">
              <h3>试卷完整预览</h3>
              <p>共 {{ currentQuestions.length }} 题</p>
            </div>
            <div class="all-questions-container">
              <div 
                v-for="(question, index) in currentQuestions"
                :key="question.id"
                class="full-question-card"
              >
                <div class="q-header-full">
                  <span class="q-number">第 {{ index + 1 }} 题</span>
                  <span class="q-type-badge">{{ getQuestionTypeText(question.questionType) }}</span>
                  <span class="q-score">({{ question.score || 5 }}分)</span>
                </div>
                <div class="q-content-full">{{ question.content }}</div>

                <!-- Options for objective questions -->
                <div class="q-options-full" v-if="isObjectiveQuestion(question.questionType)">
                  <div 
                    v-for="(val, key) in question.options" 
                    :key="key" 
                    class="option-row"
                    :class="{ 'selected': userAnswers[question.id] === key }"
                    @click="() => {
                        userAnswers[question.id] = key;
                        answerStatus[question.id] = true;
                        submitAnswer(question.id, key);
                    }"
                  >
                    <span class="option-key">{{ key }}.</span>
                    <span class="option-val">{{ val }}</span>
                  </div>
                </div>

                <!-- Rich text editor for subjective questions -->
                <div class="q-subjective-full" v-else>
                  <QuillEditor
                    v-model:content="userAnswers[question.id]"
                    contentType="html"
                    theme="snow"
                    :toolbar="[
                      ['bold', 'italic', 'underline'],
                      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
                      ['clean']
                    ]"
                    @update:content="() => {
                      answerStatus[question.id] = true;
                      submitAnswer(question.id, userAnswers[question.id]);
                    }"
                    style="height: 150px; margin-bottom: 40px;"
                  />
                </div>
              </div>
            </div>
          </div>
        </div>
    </div>

    <!-- Submit Confirmation Dialog -->
    <div v-if="showSubmitDialog" class="dialog-overlay" @click.self="cancelSubmit">
      <div class="submit-dialog">
        <div class="submit-dialog-icon">
          <i class="fas fa-exclamation-circle"></i>
        </div>
        <h3>确认交卷</h3>
        <p class="submit-dialog-message">您确定要提交试卷吗？</p>
        <div class="submit-dialog-stats">
          <div class="stat-item">
            <span class="label">已答题目：</span>
            <span class="value">{{ Object.keys(answerStatus).filter(k => answerStatus[k]).length }} / {{ currentQuestions.length }}</span>
          </div>
        </div>
        <div class="submit-dialog-actions">
          <button class="btn-dialog btn-cancel" @click="cancelSubmit">
            <i class="fas fa-times"></i> 再检查一下
          </button>
          <button class="btn-dialog btn-confirm" @click="confirmSubmit">
            <i class="fas fa-check"></i> 确定交卷
          </button>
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
      
      <!-- Loading Overlay -->
      <div v-if="isLoadingRandom" class="loading-overlay">
        <div class="loading-spinner">
          <div class="spinner-icon">
            <i class="fas fa-circle-notch fa-spin"></i>
          </div>
          <p>正在生成试卷，请稍候...</p>
        </div>
      </div>
      
      <div class="subject-cards" :class="{ 'loading-disabled': isLoadingRandom }">
        <div 
          v-for="subject in subjects" 
          :key="subject.key"
          class="subject-card"
          :class="{ 'disabled': isLoadingRandom }"
          @click="!isLoadingRandom && startRandomExam(subject.key)"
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
          <button class="start-btn" :disabled="isLoadingRandom">
            <template v-if="isLoadingRandom">
              <i class="fas fa-spinner fa-spin"></i> 加载中...
            </template>
            <template v-else>
              <i class="fas fa-play"></i> 开始挑战
            </template>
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
              <span class="stat-item" :class="exam.isPublic ? 'status-open' : 'status-closed'">
                <i :class="exam.isPublic ? 'fas fa-unlock' : 'fas fa-lock'"></i>
                {{ exam.isPublic ? '已开考' : '未开考' }}
              </span>
              <span class="stat-item">
                <i class="fas fa-clock"></i>
                {{ exam.duration }}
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

    <!-- 考试历史记录视图 -->
    <div v-if="!isTakingExam && !isShowingResult && activeTab === 'history'" class="exam-history-view">
      <div class="history-header">
        <h3 class="history-title">
          <i class="fas fa-history"></i> 考试历史记录
        </h3>
      </div>
      
      <!-- 统计面板 -->
      <div class="exam-statistics-panel" v-if="examStatistics">
        <div class="stats-grid">
          <div class="stat-card stat-primary">
            <div class="stat-icon">
              <i class="fas fa-file-alt"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem !important; font-weight: 700 !important; color: #1a1a1a !important; display: block !important; opacity: 1 !important; visibility: visible !important;">
                {{ examStatistics.completedExamCount !== undefined ? examStatistics.completedExamCount : '加载中' }}
              </div>
              <div class="stat-label">已完成试卷</div>
            </div>
          </div>
          
          <div class="stat-card stat-success">
            <div class="stat-icon">
              <i class="fas fa-check-circle"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem !important; font-weight: 700 !important; color: #1a1a1a !important; display: block !important; opacity: 1 !important; visibility: visible !important;">
                {{ examStatistics.accuracyRate !== undefined ? (examStatistics.accuracyRate).toFixed(1) + '%' : '加载中' }}
              </div>
              <div class="stat-label">总体正确率</div>
            </div>
          </div>
          
          <div class="stat-card stat-warning">
            <div class="stat-icon">
              <i class="fas fa-star"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem !important; font-weight: 700 !important; color: #1a1a1a !important; display: block !important; opacity: 1 !important; visibility: visible !important;">
                {{ examStatistics.averageScore !== undefined ? (examStatistics.averageScore).toFixed(1) : '加载中' }}
              </div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
          
          <div class="stat-card stat-danger">
            <div class="stat-icon">
              <i class="fas fa-trophy"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem !important; font-weight: 700 !important; color: #1a1a1a !important; display: block !important; opacity: 1 !important; visibility: visible !important;">
                {{ examStatistics.highestScore !== undefined ? examStatistics.highestScore : '加载中' }}
              </div>
              <div class="stat-label">最高分</div>
            </div>
          </div>
          
          <div class="stat-card stat-secondary">
            <div class="stat-icon">
              <i class="fas fa-arrow-down"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem !important; font-weight: 700 !important; color: #1a1a1a !important; display: block !important; opacity: 1 !important; visibility: visible !important;">
                {{ examStatistics.lowestScore !== undefined ? examStatistics.lowestScore : '加载中' }}
              </div>
              <div class="stat-label">最低分</div>
            </div>
          </div>
          
          <div class="stat-card stat-info">
            <div class="stat-icon">
              <i class="fas fa-chart-line"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value" style="font-size: 3.2rem; font-weight: 700; color: #1a1a1a; display: block;">{{ examStatistics.totalQuestions || 0 }}</div>
              <div class="stat-label">累计答题数</div>
            </div>
          </div>
        </div>
        
        <!-- 科目统计 -->
        <div class="subject-stats" v-if="examStatistics.subjectStatistics && examStatistics.subjectStatistics.length > 0">
          <h4 class="subject-stats-title"><i class="fas fa-book"></i> 各科目表现</h4>
          <div class="subject-stats-list">
            <div 
              v-for="subjectStat in examStatistics.subjectStatistics" 
              :key="subjectStat.subject"
              class="subject-stat-item"
            >
              <div class="subject-name">{{ subjectStat.subject }}</div>
              <div class="subject-details">
                <span class="subject-count">{{ subjectStat.examCount }}次考试</span>
                <span class="subject-avg">平均分: {{ (subjectStat.averageScore || 0).toFixed(1) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="history-list">
        <div 
          v-for="(exam, index) in examHistory" 
          :key="exam.id"
          class="history-item"
          :class="{'passed': exam.score >= exam.passScore}"
        >
          <div class="history-number">{{ index + 1 }}</div>
          <div class="history-content">
            <div class="history-header">
              <h4 class="history-exam-title">{{ exam.paperTitle }}</h4>
              <span class="history-status" :class="exam.score >= exam.passScore ? 'status-pass' : 'status-fail'">
                {{ exam.score >= exam.passScore ? '通过' : '未通过' }}
              </span>
            </div>
            <div class="history-details">
              <div class="history-detail-item">
                <i class="fas fa-star"></i>
                <span>得分：<strong>{{ exam.score }}</strong> / {{ exam.totalScore }}</span>
              </div>
              <div class="history-detail-item">
                <i class="fas fa-chart-bar"></i>
                <span>正确率：<strong>{{ exam.correctRate }}%</strong></span>
              </div>
              <div class="history-detail-item">
                <i class="fas fa-clock"></i>
                <span>用时：{{ exam.duration }}</span>
              </div>
              <div class="history-detail-item">
                <i class="fas fa-calendar"></i>
                <span>{{ exam.date }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="examHistory.length === 0" class="empty-history">
          <i class="fas fa-inbox"></i>
          <p>暂无考试记录</p>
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
        <div class="wrong-questions-list">
          <h4 class="list-title">错题列表</h4>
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
                </div>
                <div class="question-actions">
                  <button class="action-btn answer-toggle-btn" @click="toggleAnswer(question.id)">
                    <i :class="question.showAnswer ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                    {{ question.showAnswer ? '隐藏答案' : '显示答案' }}
                  </button>
                  <button class="action-btn" @click="toggleWrongQuestionFavorite(question.id)" :class="{ 'favorited': question.favorite }">
                    <i :class="question.favorite ? 'fas fa-bookmark' : 'far fa-bookmark'"></i> 
                    {{ question.favorite ? '已收藏' : '收藏' }}
                  </button>
                  <button class="action-btn delete-btn" @click="deleteWrongQuestion(question.id)">
                    <i class="fas fa-trash"></i> 删除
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
                <div class="answer-section" v-if="question.showAnswer">
                  <div class="correct-answer">
                    <i class="fas fa-check-circle"></i>
                    <strong>正确答案：</strong> {{ question.correctAnswer }}
                  </div>
                  <div class="answer-hint">
                    <i class="fas fa-info-circle"></i>
                    请自己查看答案并核对，加深印象
                  </div>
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
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'

export default {
  name: 'ExamSimulation',
  components: {
    QuillEditor
  },
  setup() {
    const activeTab = ref('list')
    const selectedSubject = ref('')
    const difficultyFilter = ref('')
    const searchQuery = ref('')
    const analysisSubject = ref('')
    const analysisType = ref('')

    const isTakingExam = ref(false)
    const isShowingResult = ref(false)
    const examResult = ref(null)
    const currentExamSession = ref(null)
    const currentQuestions = ref([]
)
    const currentQuestionIndex = ref(0)
    const userAnswers = ref({}) 
    const answerStatus = ref({})  // Track answered/unanswered status
    const viewMode = ref('single')  // 'single' or 'full'
    const showSubmitDialog = ref(false)  // Show submit confirmation dialog
    
    // New: Grading flow states
    const examPhase = ref('list')  // 'list' | 'taking' | 'grading' | 'self-grading' | 'result'
    const gradingProgress = ref(0)  // 0-100
    const subjectiveQuestions = ref([])  // Questions that need self-grading
    const selfGrades = ref({})  // { questionId: score }
    const objectiveResult = ref(null)  // Objective questions result
    const examStartTime = ref(null)  // When exam started
    const isLoadingRandom = ref(false)  // Loading state for random challenge
    
    const timeLeft = ref(0);
    const formattedTime = computed(() => {
      const minutes = Math.floor(timeLeft.value / 60);
      const seconds = timeLeft.value % 60;
      return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    });
    let timerInterval = null;

    const examTabs = ref([
      { id: 'list', name: '试卷列表' },
      { id: 'history', name: '考试历史' },
      { id: 'analysis', name: '错题分析' }
    ])

    const switchTab = (tabId) => {
      activeTab.value = tabId
      // 在切换到历史或分析标签时重新获取数据
      if (tabId === 'history') {
        fetchExamHistory()
        fetchExamStatistics()  // 同时获取统计数据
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
              difficulty: p.difficulty || 'medium',
              questionCount: p.questionCount || 0,
              duration: (p.duration || 90) + '分钟',
              durationRaw: p.duration || 90,
              totalScore: p.totalScore || 0,
              isPublic: p.isPublic || false
            }))
        } else {
          alert('加载试卷列表失败: ' + (response.data.message || '未知错误'))
        }
      } catch (error) {
        console.error('Fetch exams failed', error)
        alert('加载试卷列表错误: ' + (error.response?.data?.message || error.message || '网络错误'))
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

    const wrongQuestionsStats = ref({
      total: 0,
      correctRate: 0,
      recent: 0
    })

    const wrongQuestions = ref([])

    const examHistory = ref([])
    
    // 考试统计数据
    const examStatistics = ref(null)

    const isLoadingWrongQuestions = ref(false)

    
    // 获取考试统计数据
    const fetchExamStatistics = async () => {
      try {
        console.log('开始获取考试统计数据...')
        const response = await apiClient.get('/api/exam/statistics')
        console.log('API响应:', response.data)
        if (response.data.success) {
          examStatistics.value = response.data.data
          console.log('统计数据已加载:', examStatistics.value)
          console.log('最高分:', examStatistics.value?.highestScore)
          console.log('最低分:', examStatistics.value?.lowestScore)
          console.log('平均分:', examStatistics.value?.averageScore)
        } else {
          console.error('API返回失败:', response.data.message)
        }
      } catch (error) {
        console.error('获取考试统计失败:', error)
        console.error('错误详情:', error.response?.data)
      }
    }
    
    // 获取考试历史记录
    const fetchExamHistory = async () => {
      try {
        const response = await apiClient.get('/api/exam/history')
        if (response.data.success) {
          examHistory.value = response.data.data.map(session => {
            const startTime = new Date(session.startTime)
            const endTime = new Date(session.endTime)
            const duration = Math.round((endTime - startTime) / 60000) // minutes
            const durationStr = duration < 60 ? `${duration}分钟` : `${Math.floor(duration/60)}小时${duration%60}分钟`
            
            const totalScore = session.paper?.totalScore || 100
            const userScore = session.totalScore || 0
            const passScore = Math.round(totalScore * 0.6) // 60%及格
            const correctRate = totalScore > 0 ? Math.round((userScore / totalScore) * 100) : 0
            
            return {
              id: session.id,
              paperTitle: session.paper?.title || '未知试卷',
              score: userScore,
              totalScore: totalScore,
              passScore: passScore,
              correctRate: correctRate,
              duration: durationStr,
              date: startTime.toLocaleString('zh-CN', { 
                year: 'numeric', 
                month: '2-digit', 
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit'
              })
            }
          })
        }
      } catch (error) {
        console.error('获取考试历史失败:', error)
      }
    }

    // 获取错题数据
    const fetchWrongQuestions = async () => {
      try {
        isLoadingWrongQuestions.value = true
        const response = await apiClient.get('/api/mistakes/stats')
        if (response.data.success) {
          const stats = response.data.data
          wrongQuestionsStats.value = {
            total: stats.totalMistakes || 0,
            correctRate: 0, // 后端暂未提供，可以后续计算
            recent: stats.dueReviews || 0
          }
        }

        // 获取错题列表
        const mistakesResponse = await apiClient.get('/api/mistakes')
        if (mistakesResponse.data.success) {
          // 从 localStorage 读取收藏的错题ID列表
          const favoriteMistakes = JSON.parse(localStorage.getItem('favoriteMistakes') || '[]')
          
          wrongQuestions.value = mistakesResponse.data.data.map(mistake => ({
            id: mistake.id, // MistakeReview ID
            questionId: mistake.question?.id, // Question ID
            subject: mistake.question?.knowledgePoint || '未分类',
            type: mistake.question?.questionType?.toLowerCase() || 'single',
            content: mistake.question?.content || '',
            options: mistake.question?.options || null,
            correctAnswer: mistake.question?.correctAnswer || '',
            showAnswer: false,  // 默认不显示答案
            favorite: favoriteMistakes.includes(mistake.id)  // 从 localStorage 同步收藏状态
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
      if (!type) return '主观题'
      const upperType = type.toUpperCase()
      const typeMap = {
        SINGLE_CHOICE: '单选题',
        SINGLE: '单选题',
        MULTIPLE_CHOICE: '多选题',
        MULTIPLE: '多选题',
        TRUE_FALSE: '判断题',
        JUDGE: '判断题',
        FILL_IN_BLANK: '填空题',
        FILL: '填空题',
        SUBJECTIVE: '主观题',
        ESSAY: '主观题',
        SHORT_ANSWER: '主观题'
      }
      return typeMap[upperType] || '主观题'
    }

    // Helper function to check if question is objective (has options)
    const isObjectiveQuestion = (type) => {
      if (!type) return false
      const upperType = type.toUpperCase()
      return ['SINGLE_CHOICE', 'SINGLE', 'MULTIPLE_CHOICE', 'MULTIPLE', 'TRUE_FALSE', 'JUDGE'].includes(upperType)
    }

    const initCharts = () => {
      // Charts removed - now using simple stat cards
      // If needed in future, chart initialization code can be added here
    }

    onMounted(() => {
      fetchExams();
      fetchExamHistory(); // 添加获取考试历史记录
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

    // 随机考试方法 - 从现有试卷中随机选择
    const startRandomExam = async (subjectKey) => {
      try {
        // 1. 按科目筛选试卷
        let availableExams = mockExams.value
        
        // 如果指定了科目，进行筛选
        if (subjectKey) {
          availableExams = mockExams.value.filter(exam => {
            // 匹配科目名称或试卷标题包含科目关键词
            return exam.subject === subjectKey || 
                   exam.title.includes(subjectKey) ||
                   exam.subject.includes(subjectKey)
          })
        }
        
        // 2. 检查是否有可用试卷
        if (availableExams.length === 0) {
          alert('该科目暂无可用试卷，请选择其他科目或在试卷列表中选择')
          return
        }
        
        // 3. 随机选择一个试卷
        const randomIndex = Math.floor(Math.random() * availableExams.length)
        const selectedExam = availableExams[randomIndex]
        
        // 4. 显示确认对话框
        const confirmMsg = `🎲 随机挑战\n\n随机选中：${selectedExam.title}\n科目：${selectedExam.subject}\n题目数：${selectedExam.questionCount}题\n时长：${selectedExam.duration}\n总分：${selectedExam.totalScore}分\n\n确定开始考试吗？`
        
        if (confirm(confirmMsg)) {
          // 5. 开始考试
          await startExam(selectedExam.id)
        }
      } catch (error) {
        console.error('随机挑战失败:', error)
        alert('随机挑战失败，请稍后重试: ' + (error.message || '未知错误'))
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
        const sessionResponse = await apiClient.post('/api/exam/sessions', {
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
        answerStatus.value = {}  // Initialize answer status
        
        // 3. 设置考试时长并开始计时
        timeLeft.value = (session.examPaper.duration || 90) * 60
        examStartTime.value = new Date().toISOString()  // Record start time
        startTimer()
        
        // 4. 进入考试模式
        isTakingExam.value = true
        examPhase.value = 'taking'  // Set phase to taking
        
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
      console.log('finishExam called, isTimeout:', isTimeout)
      console.log('currentExamSession:', currentExamSession.value)
      
      if (!isTimeout) {
        // 显示自定义确认对话框
        showSubmitDialog.value = true
        return
      }
      
      // 实际提交逻辑（从confirmSubmit调用）
      await doSubmitExam()
    }
    
    // 实际执行交卷 - 新的分阶段评分流程
    const doSubmitExam = async () => {
      try {
        // Phase 1: Show grading animation
        isTakingExam.value = false
        examPhase.value = 'grading'
        gradingProgress.value = 0
        
        // Clear timer
        if (timerInterval) {
          clearInterval(timerInterval)
          timerInterval = null
        }
        
        // Animate progress bar
        const progressInterval = setInterval(() => {
          if (gradingProgress.value < 90) {
            gradingProgress.value += 10
          }
        }, 200)
        
        // Submit to backend for objective grading
        console.log('Submitting exam session:', currentExamSession.value.id)
        const response = await apiClient.post(`/api/exam/sessions/${currentExamSession.value.id}/submit`)
        console.log('Submit response:', response.data)
        
        clearInterval(progressInterval)
        gradingProgress.value = 100
        
        if (response.data.success) {
          // Store objective grading result
          objectiveResult.value = response.data.data
          
          // Wait a moment for user to see 100%
          await new Promise(resolve => setTimeout(resolve, 500))
          
          // Check if there are subjective questions that need self-grading
          const subjective = findSubjectiveQuestions()
          
          if (subjective.length > 0) {
            // Phase 2: Self-grading for subjective questions
            subjectiveQuestions.value = subjective
            selfGrades.value = {}  // Initialize self-grades
            subjective.forEach(q => {
              selfGrades.value[q.id] = 0  // Default to 0
            })
            examPhase.value = 'self-grading'
          } else {
            // No subjective questions, go directly to results
            calculateFinalResult()
            examPhase.value = 'result'
          }
        } else {
          examPhase.value = 'list'
          alert('交卷失败: ' + (response.data.message || '未知错误'))
        }
      } catch (error) {
        console.error('交卷失败:', error)
        examPhase.value = 'list'
        alert('交卷失败，请稍后重试: ' + (error.response?.data?.message || error.message))
      }
    }
    
    // Find subjective questions from current questions
    const findSubjectiveQuestions = () => {
      return currentQuestions.value.filter(q => {
        const type = (q.questionType || '').toUpperCase()
        return !['SINGLE_CHOICE', 'SINGLE', 'MULTIPLE_CHOICE', 'MULTIPLE', 'TRUE_FALSE', 'JUDGE'].includes(type)
      }).map((q, index) => ({
        ...q,
        questionNumber: currentQuestions.value.indexOf(q) + 1
      }))
    }
    
    // Submit self-grading scores
    const submitSelfGrades = async () => {
      try {
        // Submit each subjective question score to backend
        const sessionId = currentExamSession.value?.id
        if (sessionId) {
          for (const question of subjectiveQuestions.value) {
            const score = selfGrades.value[question.id] || 0
            await apiClient.post(`/api/exam/sessions/${sessionId}/score-subjective`, {
              questionId: question.id,
              score: score
            })
          }
        }
        
        // Recalculate total subjective score
        let subjectiveScore = 0
        Object.keys(selfGrades.value).forEach(qId => {
          const score = selfGrades.value[qId] || 0
          subjectiveScore += score
        })
        
        // Fetch updated result from backend after subjective scoring
        if (sessionId) {
          const response = await apiClient.get(`/api/exam/sessions/${sessionId}/result`)
          if (response.data.success) {
            objectiveResult.value = response.data.data
          }
        }
        
        // Combine with objective result
        calculateFinalResult(subjectiveScore)
        examPhase.value = 'result'
      } catch (error) {
        console.error('提交主观题评分失败:', error)
        alert('提交评分失败，请重试')
      }
    }
    
    // Calculate final exam result - USE BACKEND DATA
    const calculateFinalResult = (subjectiveScore = 0) => {
      const objResult = objectiveResult.value || {}
      
      // Use backend-provided values directly
      const totalScore = objResult.totalScore || 0
      const correctCount = objResult.correctCount || 0
      const wrongCount = objResult.wrongCount || 0
      const correctRate = objResult.correctRate || 0
      
      // Generate details from studyRecords if available
      let details = []
      if (objResult.details && Array.isArray(objResult.details)) {
        // 优先使用后端返回的完整 details (包含正确答案)
        details = objResult.details
      } else if (objResult.studyRecords && Array.isArray(objResult.studyRecords)) {
        details = objResult.studyRecords.map((record, index) => ({
          questionNumber: index + 1,
          questionId: record.question?.id || record.questionId,
          type: record.question?.questionType || 'UNKNOWN',
          content: record.question?.content || '',
          knowledgePoint: record.question?.knowledgePoint || '',
          correct: record.isCorrect === true,  // 明确检查是否为true
          score: record.score || 0,
          userAnswer: record.userAnswer || '',
          correctAnswer: record.question?.correctAnswer || '',
          reviewId: record.id  // 保存reviewId用于删除
        }))
      } else {
        // Fallback: generate from currentQuestions
        details = generateResultDetailsFromQuestions()
      }
      
      examResult.value = {
        totalScore: totalScore + subjectiveScore,
        objectiveScore: totalScore,
        subjectiveScore: subjectiveScore,
        correctCount: correctCount,
        wrongCount: wrongCount,
        correctRate: correctRate,
        details: details
      }
      
      console.log('Final exam result:', examResult.value)
      console.log('Backend studyRecords:', objResult.studyRecords)
    }
    
    // Fallback: Generate result details from questions (if studyRecords not available)
    const generateResultDetailsFromQuestions = () => {
      return currentQuestions.value.map((q, index) => {
        const isObjective = isObjectiveQuestion(q.questionType)
        const userAns = userAnswers.value[q.id]
        const correctAns = q.correctAnswer
        
        let isCorrect = false
        if (isObjective && userAns && correctAns) {
          const type = (q.questionType || '').toUpperCase()
          if (type === 'MULTIPLE_CHOICE' || type === 'MULTIPLE') {
            const userParts = String(userAns).split(',').map(s => s.trim().toUpperCase()).filter(s => s).sort()
            const correctParts = String(correctAns).split(',').map(s => s.trim().toUpperCase()).filter(s => s).sort()
            isCorrect = JSON.stringify(userParts) === JSON.stringify(correctParts)
          } else {
            isCorrect = String(userAns).trim().toUpperCase() === String(correctAns).trim().toUpperCase()
          }
        } else if (!isObjective) {
          isCorrect = true
        }
        
        return {
          questionNumber: index + 1,
          questionId: q.id,
          type: q.questionType,
          content: q.content,
          knowledgePoint: q.knowledgePoint,
          correct: isCorrect,
          score: isObjective ? (isCorrect ? (q.score || 5) : 0) : (selfGrades.value[q.id] || 0),
          userAnswer: userAns,
          correctAnswer: correctAns
        }
      })
    }
    
    // Generate result details for each question - FIXED: case-insensitive comparison
    const generateResultDetails = () => {
      // Use backend data if available
      const objResult = objectiveResult.value || {}
      if (objResult.studyRecords && Array.isArray(objResult.studyRecords)) {
        return objResult.studyRecords.map((record, index) => ({
          questionNumber: index + 1,
          questionId: record.question?.id,
          type: record.question?.questionType || 'UNKNOWN',
          content: record.question?.content || '',
          knowledgePoint: record.question?.knowledgePoint || '',
          correct: record.isCorrect || false,
          score: record.score || 0,
          userAnswer: record.userAnswer || '',
          correctAnswer: record.question?.correctAnswer || ''
        }))
      }
      return generateResultDetailsFromQuestions()
    }
    
    // Format exam duration
    const formatExamDuration = () => {
      if (!examStartTime.value) return '未知'
      const end = new Date()
      const start = new Date(examStartTime.value)
      const diff = Math.floor((end - start) / 1000)  // seconds
      const minutes = Math.floor(diff / 60)
      const seconds = diff % 60
      return `${minutes}分${seconds}秒`
    }
    
    // Add wrong answer to mistake book
    const addToMistakeBook = async (detail, index) => {
      try {
        const questionId = detail.questionId
        if (!questionId) {
          alert('无法获取题目信息')
          return
        }
        
        const response = await apiClient.post('/api/mistakes', {
          questionId: questionId,
          userAnswer: detail.userAnswer || '',
          examSessionId: currentExamSession.value?.id
        })
        
        if (response.data.success || response.status === 200) {
          // Mark as added in details
          if (examResult.value?.details?.[index]) {
            examResult.value.details[index].addedToMistakeBook = true
          }
          alert('✅ 已成功添加到错题本！\n\n可以在"错题分析"标签页查看。')
        } else {
          alert('添加失败: ' + (response.data.message || '未知错误'))
        }
      } catch (error) {
        console.error('添加到错题本失败:', error)
        // Check if already exists
        if (error.response?.status === 409 || error.response?.data?.message?.includes('已存在')) {
          alert('该题目已在错题本中')
        } else {
          alert('添加失败: ' + (error.response?.data?.message || error.message))
        }
      }
    }

    // Navigate to discussion forum
    const goToDiscussion = (detail) => {
      // Navigate to QA page with question context
      const topic = encodeURIComponent(detail.content?.substring(0, 50) || '考试问题讨论')
      window.location.href = `/model?page=qa&topic=${topic}`
    }

    // Navigate to learning resources for knowledge point
    const goToKnowledgePoint = (detail) => {
      // Navigate to resources page with knowledge point filter
      const kp = encodeURIComponent(detail.knowledgePoint || '')
      window.location.href = `/model?page=resources&search=${kp}`
    }
    
    // View wrong answers - navigate to mistake book
    const viewWrongAnswers = () => {
      window.location.href = '/model?page=mistakebook'
    }
    
    // Retry the same exam
    const retryExam = () => {
      if (currentExamSession.value?.examPaper?.id) {
        examPhase.value = 'list'
        examResult.value = null
        startExam(currentExamSession.value.examPaper.id)
      }
    }
    
    // Go back to exam list
    const backToList = () => {
      examPhase.value = 'list'
      examResult.value = null
      objectiveResult.value = null
      subjectiveQuestions.value = []
      selfGrades.value = {}
      currentQuestions.value = []
      userAnswers.value = {}
      answerStatus.value = {}
    }
    
    // 确认提交
    const confirmSubmit = async () => {
      showSubmitDialog.value = false
      await doSubmitExam()
    }
    
    // 取消提交
    const cancelSubmit = () => {
      showSubmitDialog.value = false
    }

    // 关闭结果页
    const closeResult = () => {
      backToList()
    }

    // 暂存试卷
    const saveDraft = () => {
      // Just show a message - answers are already auto-saved via submitAnswer
      const answeredCount = Object.keys(answerStatus.value).filter(k => answerStatus.value[k]).length
      alert(`已暂存！已答题目: ${answeredCount}/${currentQuestions.value.length}`)
    }

    return {
      activeTab,
      selectedSubject,
      difficultyFilter,
      searchQuery,
      analysisSubject,
      analysisType,
      examTabs,
      mockExams,
      filteredExams,
      wrongQuestionsStats,
      wrongQuestions,
      examHistory,
      examStatistics,
      fetchExamStatistics,
      switchTab,
      getDifficultyText,
      getQuestionTypeText,
      isObjectiveQuestion,
      startExam,
      isTakingExam,
      currentQuestions,
      currentQuestionIndex,
      currentExamSession,
      userAnswers,
      answerStatus,
      viewMode,
      // New grading flow
      examPhase,
      gradingProgress,
      subjectiveQuestions,
      selfGrades,
      objectiveResult,
      examStartTime,
      submitSelfGrades,
      formatExamDuration,
      viewWrongAnswers,
      retryExam,
      backToList,
      // Wrong answer actions
      addToMistakeBook,
      goToDiscussion,
      goToKnowledgePoint,
      formattedTime,
      submitAnswer,
      finishExam,
      saveDraft,
      nextQuestion,
      prevQuestion,
      isShowingResult,
      examResult,
      closeResult,
      subjects,
      startRandomExam,
      isLoadingRandom,
      showInstructionsDialog,
      selectedPaper,
      showExamInstructions,
      confirmStartExam,
      showSubmitDialog,
      confirmSubmit,
      cancelSubmit,
      nextQuestion,
      prevQuestion,
      toggleAnswer: (questionId) => {
        const question = wrongQuestions.value.find(q => q.id === questionId)
        if (question) {
          question.showAnswer = !question.showAnswer
        }
      },
      toggleWrongQuestionFavorite: async (mistakeId) => {
        try {
          // 找到对应的错题
          const wrongQuestion = wrongQuestions.value.find(q => q.id === mistakeId)
          if (!wrongQuestion) {
            alert('未找到该错题')
            return
          }

          // 切换收藏状态
          wrongQuestion.favorite = !wrongQuestion.favorite

          // 确保题目已添加到错题本（如果还没有）
          // 由于错题分析中的题目已经来自错题本，这里主要是更新收藏状态
          // 收藏状态是前端管理的，所以只需要更新本地状态即可
          
          if (wrongQuestion.favorite) {
            // 如果收藏，提示用户可以在错题本的"我的收藏"中查看
            // 由于错题本中的收藏是前端本地管理的，我们需要通过某种方式同步
            // 这里我们使用 localStorage 来存储收藏的题目ID
            const favoriteMistakes = JSON.parse(localStorage.getItem('favoriteMistakes') || '[]')
            if (!favoriteMistakes.includes(mistakeId)) {
              favoriteMistakes.push(mistakeId)
              localStorage.setItem('favoriteMistakes', JSON.stringify(favoriteMistakes))
            }
            alert('已收藏！您可以在错题本的"我的收藏"中查看')
          } else {
            // 取消收藏
            const favoriteMistakes = JSON.parse(localStorage.getItem('favoriteMistakes') || '[]')
            const index = favoriteMistakes.indexOf(mistakeId)
            if (index > -1) {
              favoriteMistakes.splice(index, 1)
              localStorage.setItem('favoriteMistakes', JSON.stringify(favoriteMistakes))
            }
            alert('已取消收藏')
          }
        } catch (error) {
          console.error('收藏操作失败:', error)
          alert('收藏操作失败，请稍后重试')
        }
      },
      deleteWrongQuestion: async (questionId) => {
        if (!confirm('确定要删除这道错题吗？')) {
          return
        }
        try {
          // questionId is actually the mistake review ID in wrongQuestions list
          const response = await apiClient.delete(`/api/mistakes/${questionId}`)
          if (response.data.success) {
            // Remove from local list
            wrongQuestions.value = wrongQuestions.value.filter(q => q.id !== questionId)
            alert('已删除该错题')
            // Refresh stats
            fetchWrongQuestions()
          } else {
            alert('删除失败: ' + (response.data.message || '未知错误'))
          }
        } catch (error) {
          console.error('删除错题失败:', error)
          alert('删除失败: ' + (error.response?.data?.message || error.message))
        }
      }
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

/* 考试历史记录样式 */
.exam-history-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.exam-history-view .history-header {
  margin-bottom: 2rem;
}

.exam-history-view .history-title {
  font-size: 2rem;
  color: #1a1a1a;
  display: flex;
  align-items: center;
  gap: 1rem;
}

/* Status indicators for exam open/closed */
.status-open {
  color: #34c759;
  font-weight: 600;
}

.status-closed {
  color: #ff3b30;
  font-weight: 600;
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

.action-btn.favorited {
  background: #fff7e6;
  color: #faad14;
}

.action-btn.favorited:hover {
  background: #ffecc7;
}

.delete-btn {
  background: #ffe5e5;
  color: #ff3b30;
}

.delete-btn:hover {
  background: #ffcccc;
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

.answer-section {
  margin-top: 1.5rem;
  padding: 1.5rem;
  background: #f0f9ff;
  border-left: 3px solid #0a84ff;
  border-radius: 0.6rem;
}

.correct-answer {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  font-size: 1.5rem;
  color: #52c41a;
  font-weight: 500;
  margin-bottom: 1rem;
}

.correct-answer i {
  font-size: 1.6rem;
}

.answer-hint {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  font-size: 1.3rem;
  color: #666;
  font-style: italic;
  padding: 0.8rem;
  background: #fff3cd;
  border-radius: 0.4rem;
}

.answer-hint i {
  color: #ff9800;
  font-size: 1.4rem;
}

.answer-toggle-btn {
  background: #e6f7ff !important;
  color: #0a84ff !important;
  border: 1px solid #91d5ff !important;
}

.answer-toggle-btn:hover {
  background: #bae7ff !important;
}

/* Taking Exam Styles */
/* ==================== EXAM TAKING VIEW ==================== */
.exam-taking-view {
    min-height: 100vh;
    background: #f5f7fa;
    padding: 0;
}

/* Fixed Header Bar */
.exam-header-bar {
    position: sticky;
    top: 0;
    left: 0;
    right: 0;
    background: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    z-index: 1000;
    border-bottom: 3px solid #0a84ff;
}

.exam-header-content {
    max-width: 1400px;
    margin: 0 auto;
    padding: 1.5rem 2rem;
    display: grid;
    grid-template-columns: 1fr auto 1fr;
    gap: 2rem;
    align-items: center;
}

/* Header Sections */
.header-section {
    display: flex;
    align-items: center;
    gap: 1.5rem;
}

.header-left {
    justify-content: flex-start;
}

.header-center {
    justify-content: center;
}

.header-right {
    justify-content: flex-end;
}

/* Exam Title */
.exam-title-small {
    font-size: 1.6rem;
    font-weight: 600;
    color: #333;
    margin: 0;
    padding-right: 1.5rem;
    border-right: 2px solid #e8e8e8;
}

/* Mode Toggle Button */
.btn-mode-toggle {
    display: flex;
    align-items: center;
    gap: 0.6rem;
    padding: 0.8rem 1.5rem;
    background: #f0f2f5;
    border: 1px solid #d9d9d9;
    border-radius: 0.6rem;
    font-size: 1.4rem;
    color: #333;
    cursor: pointer;
    transition: all 0.2s;
}

.btn-mode-toggle:hover {
    background: #e6f7ff;
    border-color: #91caff;
    color: #1890ff;
}

.btn-mode-toggle i {
    font-size: 1.4rem;
}

/* Timer Display */
.timer-display {
    display: flex;
    align-items: center;
    gap: 1rem;
    padding: 1rem 2.5rem;
    background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
    border-radius: 0.8rem;
    box-shadow: 0 2px 8px rgba(255, 77, 79, 0.3);
}

.timer-display i {
    font-size: 2rem;
    color: white;
}

.time-text {
    font-size: 2.4rem;
    font-weight: bold;
    color: white;
    font-family: 'Courier New', monospace;
    letter-spacing: 0.1rem;
}

/* Action Buttons */
.btn-action {
    display: flex;
    align-items: center;
    gap: 0.6rem;
    padding: 0.9rem 1.8rem;
    border: none;
    border-radius: 0.6rem;
    font-size: 1.5rem;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.btn-action i {
    font-size: 1.5rem;
}

.btn-action:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-action:active {
    transform: translateY(0);
}

/* Save Button */
.btn-save {
    background: #52c41a;
    color: white;
}

.btn-save:hover {
    background: #73d13d;
}

/* Early Submit Button */
.btn-submit-early {
    background: #faad14;
    color: white;
}

.btn-submit-early:hover {
    background: #ffc53d;
}

/* Submit Button */
.btn-submit {
    background: #ff4d4f;
    color: white;
}

.btn-submit:hover {
    background: #ff7875;
}

/* Exam Content Wrapper with Sidebar */
.exam-content-wrapper {
    max-width: 1400px;
    margin: 0 auto;
    padding: 2rem;
    display: flex;
    gap: 2rem;
    background: white;
    min-height: calc(100vh - 120px);
}

/* Answer Status Sidebar */
.answer-sidebar {
    width: 200px;
    background: #f7f9fa;
    padding: 1.5rem;
    border-radius: 1rem;
    flex-shrink: 0;
    position: sticky;
    top: 2rem;
    max-height: calc(100vh - 4rem);
    overflow-y: auto;
}
.answer-sidebar h4 {
    font-size: 1.6rem;
    margin-bottom: 1.5rem;
    color: #333;
    text-align: center;
}
.question-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 0.8rem;
}
.question-num {
    width: 35px;
    height: 35px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid #d9d9d9;
    border-radius: 0.5rem;
    font-size: 1.3rem;
    cursor: pointer;
    transition: all 0.2s;
    background: white;
}
.question-num:hover {
    border-color: #1890ff;
    transform: scale(1.05);
}
.question-num.answered {
    background: #52c41a;
    color: white;
    border-color: #52c41a;
}
.question-num.current {
    background: #1890ff;
    color: white;
    border-color: #1890ff;
    font-weight: bold;
}

.question-area {
    flex: 1;
}
.question-progress {
    font-size: 1.4rem;
    color: #666;
    margin-bottom: 1.5rem;
    text-align: center;
}
.current-question-card {
    margin-bottom: 2rem;
    background: #fafafa;
    padding: 2rem;
    border-radius: 1rem;
}
.q-title {
    font-size: 1.7rem;
    margin-bottom: 2rem;
    line-height: 1.6;
    color: #333;
}
.q-type-badge {
    background: #0a84ff;
    color: white;
    padding: 0.3rem 0.8rem;
    border-radius: 0.5rem;
    font-size: 1.3rem;
    margin-right: 1rem;
}
.q-score {
    color: #ff4d4f;
    font-weight: bold;
    margin-left: 0.5rem;
}
.option-row {
    display: flex;
    padding: 1.2rem 1.5rem;
    border: 2px solid #e8e8e8;
    border-radius: 0.8rem;
    margin-bottom: 1rem;
    cursor: pointer;
    transition: all 0.3s;
    background: white;
}
.option-row:hover {
    background: #f0f7ff;
    border-color: #91caff;
}
.option-row.selected {
    background: #e6f7ff;
    border-color: #1890ff;
    box-shadow: 0 2px 8px rgba(24, 144, 255, 0.2);
}
.option-key {
    font-weight: bold;
    margin-right: 1rem;
    min-width: 2.5rem;
    color: #1890ff;
}
.option-val {
    flex: 1;
}
/* Navigation Buttons */
.taking-nav {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 2rem;
    margin-top: 3rem;
    padding-top: 2rem;
    border-top: 1px solid #e8e8e8;
}

.nav-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.8rem;
    padding: 1.2rem 2.5rem;
    border: 2px solid #d9d9d9;
    border-radius: 0.8rem;
    font-size: 1.6rem;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s;
    background: white;
    color: #333;
    min-width: 140px;
}

.nav-btn i {
    font-size: 1.6rem;
}

.nav-btn:not(:disabled):hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.nav-btn-prev:not(:disabled):hover {
    background: #f0f2f5;
    border-color: #91caff;
    color: #1890ff;
}

.nav-btn-next {
    background: #1890ff;
    color: white;
    border-color: #1890ff;
}

.nav-btn-next:not(:disabled):hover {
    background: #40a9ff;
    border-color: #40a9ff;
}

.nav-btn:disabled {
    opacity: 0.5;
    cursor: not-allowed;
    background: #f5f5f5;
    color: #999;
    border-color: #d9d9d9;
}

.nav-btn:disabled:hover {
    transform: none;
    box-shadow: none;
}

/* Rich Text Editor for Subjective Questions */
.q-subjective {
    margin-top: 2rem;
}

/* Full Paper View */
.full-paper-view {
    flex: 1;
}
.paper-header {
    text-align: center;
    margin-bottom: 2rem;
    padding-bottom: 1rem;
    border-bottom: 2px solid #eee;
}
.paper-header h3 {
    font-size: 2rem;
    color: #333;
    margin-bottom: 0.5rem;
}
.paper-header p {
    color: #666;
    font-size: 1.4rem;
}
.all-questions-container {
    max-height: calc(100vh - 200px);
    overflow-y: auto;
    padding-right: 1rem;
}
.full-question-card {
    background: #fafafa;
    padding: 2rem;
    border-radius: 1rem;
    margin-bottom: 2rem;
    border: 1px solid #e8e8e8;
}
.q-header-full {
    display: flex;
    align-items: center;
    gap: 1rem;
    margin-bottom: 1.5rem;
    padding-bottom: 1rem;
    border-bottom: 1px solid #e8e8e8;
}
.q-number {
    font-size: 1.6rem;
    font-weight: bold;
    color: #1890ff;
}
.q-content-full {
    font-size: 1.6rem;
    line-height: 1.6;
    margin-bottom: 1.5rem;
    color: #333;
}
.q-options-full {
    margin-top: 1rem;
}
.q-subjective-full {
    margin-top: 1rem;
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

.subject-card.disabled {
  opacity: 0.6;
  pointer-events: none;
  cursor: not-allowed;
}

.loading-overlay {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  padding: 3rem;
  border-radius: 1.5rem;
  margin-bottom: 2rem;
}

.loading-spinner {
  text-align: center;
}

.spinner-icon {
  margin-bottom: 1.5rem;
}

.spinner-icon i {
  font-size: 4rem;
  color: #0a84ff;
}

.loading-spinner p {
  font-size: 1.8rem;
  color: #64748b;
  margin: 0;
}

.loading-disabled {
  opacity: 0.7;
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

/* Submit Dialog Styles */
.submit-dialog {
  background: white;
  padding: 3rem;
  border-radius: 1.6rem;
  max-width: 480px;
  width: 90%;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}
.submit-dialog-icon { font-size: 5rem; color: #faad14; margin-bottom: 1.5rem; }
.submit-dialog h3 { font-size: 2.2rem; color: #333; margin-bottom: 1rem; }
.submit-dialog-message { font-size: 1.6rem; color: #666; margin-bottom: 2rem; }
.submit-dialog-stats { background: #f7f9fa; padding: 1.5rem; border-radius: 0.8rem; margin-bottom: 2.5rem; }
.submit-dialog-stats .stat-item { display: flex; justify-content: center; gap: 1rem; font-size: 1.6rem; }
.submit-dialog-stats .label { color: #666; }
.submit-dialog-stats .value { color: #1890ff; font-weight: bold; font-size: 1.8rem; }
.submit-dialog-actions { display: flex; justify-content: center; gap: 1.5rem; }
.btn-dialog { display: flex; align-items: center; gap: 0.6rem; padding: 1.2rem 2.5rem; border: none; border-radius: 0.8rem; font-size: 1.6rem; font-weight: 500; cursor: pointer; transition: all 0.3s; min-width: 150px; }
.btn-cancel { background: #f0f2f5; color: #333; }
.btn-cancel:hover { background: #e6e8eb; }
.btn-confirm { background: #ff4d4f; color: white; }
.btn-confirm:hover { background: #ff7875; }

/* ==================== GRADING WAIT PAGE ==================== */
.grading-wait-view {
  min-height: 80vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2rem;
  padding: 4rem;
}

.grading-card {
  background: white;
  padding: 4rem 6rem;
  border-radius: 2rem;
  text-align: center;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.grading-animation {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 2rem;
}

.spinner {
  position: absolute;
  width: 100%;
  height: 100%;
  border: 6px solid #f0f0f0;
  border-top: 6px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.grading-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 3rem;
  color: #667eea;
}

.grading-card h2 {
  font-size: 2.4rem;
  color: #333;
  margin-bottom: 1rem;
}

.grading-hint {
  font-size: 1.6rem;
  color: #666;
  margin-bottom: 2rem;
}

.progress-bar {
  width: 300px;
  height: 12px;
  background: #e9e9e9;
  border-radius: 6px;
  margin: 0 auto;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 6px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 1.8rem;
  color: #667eea;
  font-weight: bold;
  margin-top: 1rem;
}

/* ==================== SELF-GRADING PAGE ==================== */
.self-grading-view {
  background: white;
  padding: 3rem;
  border-radius: 2rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.self-grading-header {
  text-align: center;
  margin-bottom: 3rem;
  padding-bottom: 2rem;
  border-bottom: 2px solid #f0f0f0;
}

.self-grading-header h2 {
  font-size: 2.6rem;
  color: #333;
  margin-bottom: 0.5rem;
}

.self-grading-header h2 i {
  color: #1890ff;
  margin-right: 1rem;
}

.self-grading-header p {
  font-size: 1.6rem;
  color: #666;
}

.self-grading-list {
  max-width: 900px;
  margin: 0 auto;
}

.self-grade-card {
  background: #f9fafb;
  border-radius: 1.2rem;
  padding: 2rem;
  margin-bottom: 2rem;
  border: 1px solid #e8e8e8;
}

.sg-card-header {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  margin-bottom: 1.5rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #e8e8e8;
}

.sg-number {
  font-size: 1.6rem;
  font-weight: 600;
  color: #333;
}

.sg-type-badge {
  background: #e6f7ff;
  color: #1890ff;
  padding: 0.4rem 1rem;
  border-radius: 4px;
  font-size: 1.3rem;
}

.sg-max-score {
  margin-left: auto;
  font-size: 1.4rem;
  color: #ff4d4f;
  font-weight: 500;
}

.sg-content {
  margin-bottom: 1.5rem;
}

.sg-section {
  margin-bottom: 1.5rem;
}

.sg-section h4 {
  font-size: 1.4rem;
  color: #666;
  margin-bottom: 0.8rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.sg-section h4 i {
  color: #1890ff;
}

.sg-section p {
  font-size: 1.6rem;
  color: #333;
  line-height: 1.6;
  padding: 1rem;
  background: white;
  border-radius: 0.6rem;
}

.sg-reference h4 i { color: #faad14; }
.sg-reference p { background: #fffbe6; border: 1px solid #ffe58f; }

.sg-user-answer h4 i { color: #52c41a; }
.user-answer-content { 
  font-size: 1.6rem;
  padding: 1rem;
  background: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 0.6rem;
}

.sg-score-input {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 1rem;
  padding-top: 1rem;
  border-top: 1px dashed #e8e8e8;
}

.sg-score-input label {
  font-size: 1.6rem;
  color: #333;
  font-weight: 500;
}

.sg-score-input input {
  width: 80px;
  padding: 0.8rem 1rem;
  border: 2px solid #d9d9d9;
  border-radius: 0.6rem;
  font-size: 1.8rem;
  font-weight: bold;
  text-align: center;
  color: #1890ff;
}

.sg-score-input input:focus {
  border-color: #1890ff;
  outline: none;
}

.sg-max {
  font-size: 1.6rem;
  color: #666;
}

.self-grading-actions {
  text-align: center;
  margin-top: 3rem;
}

.btn-submit-grades {
  display: inline-flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem 4rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 1rem;
  font-size: 1.8rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-submit-grades:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

/* ==================== FINAL RESULT PAGE ==================== */
.final-result-view {
  min-height: 80vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border-radius: 2rem;
  padding: 3rem;
}

.result-container {
  background: white;
  padding: 4rem;
  border-radius: 2rem;
  text-align: center;
  max-width: 700px;
  width: 100%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.result-trophy {
  font-size: 6rem;
  color: #ffc107;
  margin-bottom: 1rem;
  animation: bounce 1s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.result-container h2 {
  font-size: 2.8rem;
  color: #333;
  margin-bottom: 2rem;
}

.total-score-card {
  margin-bottom: 3rem;
}

.score-circle {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border-radius: 50%;
  color: white;
}

.score-number {
  font-size: 4.5rem;
  font-weight: bold;
  line-height: 1;
}

.score-unit {
  font-size: 1.8rem;
}

.score-breakdown {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
  margin-bottom: 3rem;
}

.breakdown-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  background: #f9fafb;
  border-radius: 1rem;
}

.breakdown-icon {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.6rem;
}

.bg-blue { background: #1890ff; }
.bg-purple { background: #722ed1; }
.bg-green { background: #52c41a; }
.bg-orange { background: #fa8c16; }

.breakdown-info {
  text-align: left;
}

.breakdown-label {
  display: block;
  font-size: 1.3rem;
  color: #999;
}

.breakdown-value {
  font-size: 1.8rem;
  font-weight: bold;
  color: #333;
}

.answer-details {
  text-align: left;
  margin-bottom: 2rem;
  max-height: 400px;
  overflow-y: auto;
  padding-right: 1rem;
}

.answer-details h3 {
  font-size: 1.8rem;
  color: #333;
  margin-bottom: 1rem;
}

.details-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

/* New Card-based Detail Layout */
.detail-card {
  padding: 1rem 1.2rem;
  background: #f8f9fa;
  border-radius: 0.6rem;
  border: 1px solid #e9ecef;
}

.detail-card.is-correct {
  background: #f6ffed;
  border-color: #b7eb8f;
}

.detail-card.is-wrong {
  background: #fff2f0;
  border-color: #ffccc7;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-left {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.q-num {
  font-weight: 600;
  font-size: 1.4rem;
  color: #333;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.2rem 0.6rem;
  border-radius: 0.3rem;
  font-size: 1.2rem;
  font-weight: 500;
}

.badge-correct {
  background: #d9f7be;
  color: #389e0d;
}

.badge-wrong {
  background: #ffccc7;
  color: #cf1322;
}

.q-type {
  font-size: 1.2rem;
  color: #666;
}

.q-score {
  font-size: 1.4rem;
  font-weight: 600;
  color: #1890ff;
}

/* Wrong Answer Info Section */
.wrong-info {
  margin-top: 0.8rem;
  padding-top: 0.8rem;
  border-top: 1px dashed #ffccc7;
}

.answer-compare {
  display: flex;
  gap: 2rem;
  margin-bottom: 0.8rem;
  font-size: 1.3rem;
}

.your-ans {
  color: #cf1322;
}

.correct-ans {
  color: #389e0d;
}

/* Action Buttons - Clean Layout */
.action-buttons {
  display: flex;
  gap: 0.6rem;
}

.act-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.4rem 0.8rem;
  border-radius: 0.3rem;
  font-size: 1.2rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.act-mistake {
  background: #fff7e6;
  color: #d46b08;
  border-color: #ffd591;
}

.act-discuss {
  background: #e6f7ff;
  color: #096dd9;
  border-color: #91d5ff;
}

.act-knowledge {
  background: #f6ffed;
  color: #389e0d;
  border-color: #b7eb8f;
}

.act-btn:hover {
  filter: brightness(0.95);
  transform: translateY(-1px);
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 1.5rem;
  flex-wrap: wrap;
}

/* ===== 考试历史记录样式 ===== */
.exam-history-section {
  margin-top: 4rem;
  background: white;
  border-radius: 1.6rem;
  padding: 3rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.history-title {
  font-size: 2.2rem;
  color: #1a1a1a;
  margin-bottom: 2.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.history-title i {
  color: #0a84ff;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.history-item {
  display: flex;
  gap: 2rem;
  padding: 2rem;
  border: 2px solid #eaecef;
  border-radius: 1.2rem;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.history-item:hover {
  border-color: #0a84ff;
  box-shadow: 0 6px 16px rgba(10, 132, 255, 0.15);
  transform: translateX(5px);
}

.history-item.passed {
  border-left: 5px solid #34c759;
}

.history-number {
  width: 4rem;
  height: 4rem;
  border-radius: 50%;
  background: linear-gradient(135deg, #0a84ff, #0066cc);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  font-weight: bold;
  flex-shrink: 0;
}

.history-content {
  flex: 1;
  min-width: 0;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  gap: 1rem;
  flex-wrap: wrap;
}

.history-exam-title {
  font-size: 1.8rem;
  color: #1a1a1a;
  margin: 0;
  font-weight: 600;
}

.history-status {
  padding: 0.5rem 1.2rem;
  border-radius: 2rem;
  font-size: 1.3rem;
  font-weight: 600;
}

.status-pass {
  background: #d9f3e1;
  color: #1e7f3f;
}

.status-fail {
  background: #ffe5e5;
  color: #d32f2f;
}

.history-details {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
}

.history-detail-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  font-size: 1.5rem;
  color: #666;
}

.history-detail-item i {
  color: #0a84ff;
  font-size: 1.4rem;
}

.history-detail-item strong {
  color: #1a1a1a;
  font-weight: 600;
}

.empty-history {
  text-align: center;
  padding: 6rem 2rem;
  color: #999;
}

.empty-history i {
  font-size: 6rem;
  margin-bottom: 2rem;
  opacity: 0.3;
}

.empty-history p {
  font-size: 1.6rem;
}

.btn-view-wrong, .btn-retry, .btn-back {
  display: inline-flex;
  align-items: center;
  gap: 0.8rem;
  padding: 1.2rem 2.5rem;
  border: none;
  border-radius: 0.8rem;
  font-size: 1.5rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-view-wrong {
  background: #1890ff;
  color: white;
}

.btn-retry {
  background: #52c41a;
  color: white;
}

.btn-back {
  background: #f0f2f5;
  color: #333;
}

.btn-view-wrong:hover, .btn-retry:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-back:hover {
  background: #e6e8eb;
}

/* 统计面板样式 */
.exam-statistics-panel {
  margin-bottom: 30px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-primary .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-success .stat-icon {
  background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
}

.stat-warning .stat-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-danger .stat-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-secondary .stat-icon {
  background: linear-gradient(135deg, #a8c0ff 0%, #3f2b96 100%);
}

.stat-info .stat-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 3.2rem !important;
  font-weight: 700 !important;
  color: #1a1a1a !important;
  line-height: 1.2;
  margin-bottom: 0.5rem;
  display: block;
}

.stat-label {
  font-size: 1.4rem;
  color: #666;
  font-weight: 500;
  display: block;
}

.subject-stats {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.subject-stats-title {
  font-size: 16px;
  color: #2c3e50;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.subject-stats-title i {
  color: #667eea;
  font-size: 18px;
}

.subject-stats-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}

.subject-stat-item {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 3px solid #667eea;
  transition: background 0.2s;
}

.subject-stat-item:hover {
  background: #e9ecef;
}

.subject-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 6px;
  font-size: 14px;
}

.subject-details {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #6c757d;
}

.subject-count,
.subject-avg {
  display: inline-block;
}
</style>