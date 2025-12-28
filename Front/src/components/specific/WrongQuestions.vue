<template>
  <div class="wrong-questions-container">
    <div class="page-header">
      <h2 class="page-title">
        <i class="fas fa-bookmark"></i> 错题本
      </h2>
      <p class="page-description">收集和复习做错的题目，查漏补缺，提升学习效果</p>
    </div>

    <!-- Review Taking View -->
    <div v-if="isTakingReview" class="review-taking-view">
        <div class="taking-header">
             <h3>错题复习</h3>
             <button class="btn btn-danger" @click="finishReview(false)">结束复习</button>
        </div>
        <div class="question-area" v-if="currentQuestions.length > 0">
             <div class="q-progress">
                  题目 {{ currentQuestionIndex + 1 }} / {{ currentQuestions.length }}
             </div>
             <div class="q-card">
                 <div class="q-text">
                     {{ currentQuestions[currentQuestionIndex].content }}
                 </div>
                 <div class="q-opts" v-if="currentQuestions[currentQuestionIndex].options">
                      <div v-for="(v, k) in currentQuestions[currentQuestionIndex].options" 
                           :key="k" 
                           class="opt-row"
                           :class="{ 
                             'selected': userAnswers[currentQuestions[currentQuestionIndex].id] === k,
                             'correct': showAnswer[currentQuestions[currentQuestionIndex].id] && currentQuestions[currentQuestionIndex].correctAnswer === k
                           }">
                          <span class="opt-k">{{ k }}.</span> {{ v }}
                          <span v-if="showAnswer[currentQuestions[currentQuestionIndex].id] && currentQuestions[currentQuestionIndex].correctAnswer === k" class="correct-mark">
                            <i class="fas fa-check-circle"></i> 正确答案
                          </span>
                      </div>
                 </div>
                 
                 <!-- 显示答案区域 -->
                 <div v-if="showAnswer[currentQuestions[currentQuestionIndex].id]" class="answer-display-area">
                   <div class="answer-hint">
                     <i class="fas fa-lightbulb"></i>
                     <span>请自行核对答案，检查自己的理解是否正确</span>
                   </div>
                   <div class="correct-answer-display">
                     <strong>正确答案：</strong>{{ currentQuestions[currentQuestionIndex].correctAnswer }}
                   </div>
                   <div v-if="currentQuestions[currentQuestionIndex].explanation" class="answer-explanation-display">
                     <strong>解析：</strong>{{ currentQuestions[currentQuestionIndex].explanation }}
                   </div>
                 </div>
                 
                 <!-- 查看答案按钮 -->
                 <div class="view-answer-section" v-if="!showAnswer[currentQuestions[currentQuestionIndex].id]">
                   <button class="btn btn-primary btn-view-answer" @click="toggleShowAnswer(currentQuestions[currentQuestionIndex].id)">
                     <i class="fas fa-eye"></i> 查看答案
                   </button>
                 </div>
             </div>
             <div class="nav-btns">
                 <button class="btn" @click="prevQuestion" :disabled="currentQuestionIndex===0">上一题</button>
                 <button class="btn btn-primary" @click="nextQuestion" :disabled="currentQuestionIndex===currentQuestions.length-1">下一题</button>
             </div>
        </div>
    </div>

    <div v-else class="wrong-questions-tabs">
      <div class="tab-buttons">
        <button 
          v-for="tab in tabs" 
          :key="tab.id"
          :class="['tab-btn', { active: activeTab === tab.id }]"
          @click="switchTab(tab.id)"
        >
          {{ tab.name }}
        </button>
      </div>
    </div>

    <!-- 错题列表视图 -->
    <!-- 错题列表视图 -->
    <div v-if="!isTakingReview && activeTab === 'list'" class="wrong-questions-list-view">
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
          
          <select v-model="selectedType" class="filter-select">
            <option value="">全部题型</option>
            <option value="single">单选题</option>
            <option value="multiple">多选题</option>
            <option value="judge">判断题</option>
            <option value="fill">填空题</option>
            <option value="program">编程题</option>
          </select>
          
          <select v-model="sortBy" class="filter-select">
            <option value="time">按时间排序</option>
            <option value="difficulty">按难度排序</option>
          </select>
          
          <div class="search-box">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="搜索题目..." 
              class="search-input"
            />
            <button class="search-btn">
              <i class="fas fa-search"></i>
            </button>
          </div>
        </div>
        
        <div class="action-buttons-section">
          <button class="btn-action btn-export-action" @click="exportQuestions">
            <i class="fas fa-file-download"></i>
            <span>导出错题</span>
          </button>
          <button class="btn-action btn-danger-action" @click="clearAllQuestions">
            <i class="fas fa-trash-alt"></i>
            <span>清空错题本</span>
          </button>
        </div>
      </div>

      <div class="questions-list">
        <div 
          v-for="question in filteredQuestions" 
          :key="question.id"
          class="question-card"
        >
          <div class="question-header">
            <div class="question-meta">
              <span class="subject-tag">{{ question.subject }}</span>
              <span class="type-tag">{{ getQuestionTypeText(question.type) }}</span>
              <span class="difficulty-tag" :class="'difficulty-' + question.difficulty">
                {{ getDifficultyText(question.difficulty) }}
              </span>
              <span class="add-time">添加于 {{ question.addTime }}</span>
            </div>
            <div class="question-actions">
              <button class="action-btn" @click="toggleFavorite(question.id)">
                <i :class="question.favorite ? 'fas fa-heart' : 'far fa-heart'"></i>
              </button>
              <button class="action-btn" @click="removeQuestion(question.id)">
                <i class="fas fa-trash"></i>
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
                :class="{ 
                  'selected': isSelected(question, index),
                  'correct': isCorrectOption(question, index)
                }"
              >
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <span class="option-text">{{ option }}</span>
                <span v-if="isCorrectOption(question, index)" class="correct-indicator">
                  <i class="fas fa-check"></i>
                </span>
              </div>
            </div>
            
            <div class="answer-analysis" v-if="showAnalysis[question.id]">
              <div class="correct-answer">
                <strong>正确答案:</strong> {{ question.correctAnswer }}
              </div>
              <div class="answer-explanation">
                <strong>解析:</strong> {{ question.explanation }}
              </div>
              <div class="related-resources">
                <strong>相关资源:</strong>
                <div class="resource-tags">
                  <span 
                    v-for="resource in question.relatedResources" 
                    :key="resource.id"
                    class="resource-tag"
                  >
                    {{ resource.title }}
                  </span>
                </div>
              </div>
            </div>
          </div>
          
          <div class="question-footer">
            <button 
              class="btn btn-outline" 
              @click="toggleAnalysis(question.id)"
            >
              {{ showAnalysis[question.id] ? '隐藏解析' : '查看解析' }}
            </button>
            <button 
              class="btn btn-ai-analyze" 
              @click="analyzeQuestion(question)"
              :disabled="analyzingQuestions[question.id]"
            >
              <i class="fas" :class="analyzingQuestions[question.id] ? 'fa-spinner fa-spin' : 'fa-robot'"></i>
              {{ analyzingQuestions[question.id] ? 'AI 思考中...' : 'AI 指津' }}
            </button>
            <button class="btn btn-primary" @click="retestQuestion(question.id)">
              重新测试
            </button>
          </div>
          
          <!-- AI Analysis Result Section -->
          <div v-if="aiAnalyses[question.id]" class="ai-analysis-container">
            <div class="ai-header">
              <i class="fas fa-magic"></i> AI 深度解析
              <button class="close-ai-btn" @click="aiAnalyses[question.id] = null">
                <i class="fas fa-times"></i>
              </button>
            </div>
            <div class="ai-content" v-html="renderSimpleMarkdown(aiAnalyses[question.id])"></div>
          </div>
        </div>
      </div>
      
      <div class="pagination">
        <button 
          class="page-btn" 
          :disabled="currentPage === 1"
          @click="prevPage"
        >
          <i class="fas fa-chevron-left"></i>
        </button>
        <span class="page-info">
          第 {{ currentPage }} 页，共 {{ totalPages }} 页
        </span>
        <button 
          class="page-btn" 
          :disabled="currentPage === totalPages"
          @click="nextPage"
        >
          <i class="fas fa-chevron-right"></i>
        </button>
      </div>
    </div>

    <!-- 收藏夹视图 -->
    <!-- 收藏夹视图 -->
    <div v-if="!isTakingReview && activeTab === 'favorites'" class="favorites-view">
      <div class="favorites-header">
        <h3 class="favorites-title">我的收藏</h3>
        <p class="favorites-desc">您收藏的重要错题</p>
      </div>
      
      <div class="favorites-list">
        <div 
          v-for="question in favoriteQuestions" 
          :key="question.id"
          class="question-card"
        >
          <div class="question-header">
            <div class="question-meta">
              <span class="subject-tag">{{ question.subject }}</span>
              <span class="type-tag">{{ getQuestionTypeText(question.type) }}</span>
              <span class="difficulty-tag" :class="'difficulty-' + question.difficulty">
                {{ getDifficultyText(question.difficulty) }}
              </span>
            </div>
            <div class="question-actions">
              <button class="action-btn" @click="toggleFavorite(question.id)">
                <i class="fas fa-heart"></i>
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
                :class="{ 
                  'selected': isSelected(question, index),
                  'correct': isCorrectOption(question, index)
                }"
              >
                <span class="option-label">{{ String.fromCharCode(65 + index) }}.</span>
                <span class="option-text">{{ option }}</span>
                <span v-if="isCorrectOption(question, index)" class="correct-indicator">
                  <i class="fas fa-check"></i>
                </span>
              </div>
            </div>
            
            <div class="answer-analysis" v-if="showAnalysis[question.id]">
              <div class="correct-answer">
                <strong>正确答案:</strong> {{ question.correctAnswer }}
              </div>
              <div class="answer-explanation">
                <strong>解析:</strong> {{ question.explanation }}
              </div>
            </div>
          </div>
          
          <div class="question-footer">
            <button 
              class="btn btn-outline" 
              @click="toggleAnalysis(question.id)"
            >
              {{ showAnalysis[question.id] ? '隐藏解析' : '查看解析' }}
            </button>
            <button class="btn btn-primary" @click="retestQuestion(question.id)">
              重新测试
            </button>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script>
import { ref, computed, onMounted, reactive } from 'vue'
import apiClient from '../../api/request'

export default {
  name: 'WrongQuestions',
  setup() {
    const activeTab = ref('list')
    const selectedSubject = ref('')
    const selectedType = ref('')
    const sortBy = ref('time')
    const searchQuery = ref('')
    const currentPage = ref(1)
    const pageSize = ref(10)
    const showAnalysis = reactive({})
    const analyzingQuestions = reactive({})
    const aiAnalyses = reactive({})

    // Review Taking State
    const isTakingReview = ref(false)
    const currentReviewSession = ref(null)
    const currentQuestions = ref([])
    const currentQuestionIndex = ref(0)
    const userAnswers = ref({}) 
    const showAnswer = reactive({}) // 控制是否显示答案
    
    // 切换显示答案
    const toggleShowAnswer = (questionId) => {
      showAnswer[questionId] = !showAnswer[questionId]
    }

    const tabs = ref([
      { id: 'list', name: '错题列表' },
      { id: 'favorites', name: '我的收藏' }
    ])

    const switchTab = (tabId) => {
      activeTab.value = tabId
    }

    const mockQuestions = ref([])

    const fetchMistakes = async () => {
        try {
            const res = await apiClient.get('/api/mistakes');
            if (res.data.success) {
                // 从 localStorage 读取收藏的错题ID列表
                const favoriteMistakes = JSON.parse(localStorage.getItem('favoriteMistakes') || '[]')
                
                mockQuestions.value = res.data.data.map(mr => ({
                    id: mr.question.id,
                    reviewId: mr.id, // MistakeReview ID
                    subject: mr.question.knowledgePoint || '未分类',
                    subjectKey: mapSubjectToKey(mr.question.knowledgePoint), // 添加 filtering key
                    type: mapTypeToKey(mr.question.questionType), // Normalize type
                    difficulty: mapDifficulty(mr.question.difficultyLevel),
                    content: mr.question.content,
                    options: mr.question.options,
                    correctAnswer: mr.question.correctAnswer,
                    userAnswer: '', 
                    explanation: mr.question.explanation,
                    addTime: new Date(mr.createdAt).toLocaleDateString(),
                    rawTime: new Date(mr.createdAt).getTime(), // Store raw timestamp for sorting
                    favorite: favoriteMistakes.includes(mr.id) // 从 localStorage 同步收藏状态
                }))
            }
        } catch(e) { console.error('Fetch mistakes failed', e) }
    }
    
    // Helper to map backend subject text to filter keys
    const mapSubjectToKey = (kp) => {
       if(!kp) return 'other';
       if(kp.includes('数据结构')) return 'data-structure';
       if(kp.includes('操作系统')) return 'operating-system';
       if(kp.includes('网络')) return 'computer-network';
       if(kp.includes('数据库')) return 'database';
       if(kp.includes('算法')) return 'algorithm';
       return 'other';
    }

    // Helper to map backend generic types to filter keys
    const mapTypeToKey = (type) => {
        if(!type) return 'other';
        const t = type.toUpperCase();
        if(t.includes('SINGLE')) return 'single';
        if(t.includes('MULTIPLE')) return 'multiple';
        if(t.includes('TRUE') || t.includes('JUDGE')) return 'judge';
        if(t.includes('FILL')) return 'fill';
        if(t.includes('PROGRAM')) return 'program';
        return 'other';
    }
    
    const mapDifficulty = (level) => {
        if (!level) return 'medium';
        if (level <= 2) return 'easy';
        if (level >= 4) return 'hard';
        return 'medium';
    }

    const filteredQuestions = computed(() => {
      let result = mockQuestions.value.filter(question => {
        const matchesSubject = selectedSubject.value ? question.subjectKey === selectedSubject.value : true
        const matchesType = selectedType.value ? question.type === selectedType.value : true
        const matchesSearch = searchQuery.value ? 
          question.content.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesType && matchesSearch
      })
      
      // 排序
      if (sortBy.value === 'time') {
        result.sort((a, b) => b.rawTime - a.rawTime)
      } else if (sortBy.value === 'difficulty') {
        const difficultyOrder = { easy: 1, medium: 2, hard: 3 }
        result.sort((a, b) => difficultyOrder[b.difficulty] - difficultyOrder[a.difficulty])
      }
      
      // 分页
      const start = (currentPage.value - 1) * pageSize.value
      const end = start + pageSize.value
      return result.slice(start, end)
    })

    const totalPages = computed(() => {
      const total = mockQuestions.value.filter(question => {
        const matchesSubject = selectedSubject.value ? question.subjectKey === selectedSubject.value : true
        const matchesType = selectedType.value ? question.type === selectedType.value : true
        const matchesSearch = searchQuery.value ? 
          question.content.toLowerCase().includes(searchQuery.value.toLowerCase()) : true
        return matchesSubject && matchesType && matchesSearch
      }).length
      return Math.ceil(total / pageSize.value)
    })

    const favoriteQuestions = computed(() => {
      return mockQuestions.value.filter(question => question.favorite)
    })

    const getQuestionTypeText = (type) => {
      if (!type) return '未知题型'
      
      // 处理枚举值（如 SINGLE_CHOICE）和小写值（如 single）
      const upperType = type.toUpperCase()
      const typeMap = {
        // 枚举值
        'SINGLE_CHOICE': '单选题',
        'SINGLE': '单选题',
        'MULTIPLE_CHOICE': '多选题',
        'MULTIPLE': '多选题',
        'TRUE_FALSE': '判断题',
        'JUDGE': '判断题',
        'FILL_IN_BLANK': '填空题',
        'FILL': '填空题',
        'SHORT_ANSWER': '简答题',
        'PROGRAMMING': '编程题',
        'PROGRAM': '编程题',
        // 小写值（兼容）
        'single': '单选题',
        'multiple': '多选题',
        'judge': '判断题',
        'fill': '填空题',
        'program': '编程题'
      }
      return typeMap[upperType] || typeMap[type] || '未知题型'
    }

    const getDifficultyText = (difficulty) => {
      const difficultyMap = {
        easy: '简单',
        medium: '中等',
        hard: '困难'
      }
      return difficultyMap[difficulty] || '未知'
    }

    const isSelected = (question, optionIndex) => {
      if (!question.userAnswer) return false
      const userAnswers = question.userAnswer.split(',')
      return userAnswers.includes(String.fromCharCode(65 + optionIndex))
    }

    const isCorrectOption = (question, optionIndex) => {
      if (!question.correctAnswer) return false
      const correctAnswers = question.correctAnswer.split(',')
      return correctAnswers.includes(String.fromCharCode(65 + optionIndex))
    }

    const toggleAnalysis = (questionId) => {
      showAnalysis[questionId] = !showAnalysis[questionId]
    }

    const toggleFavorite = (questionId) => {
      const question = mockQuestions.value.find(q => q.id === questionId)
      if (question) {
        question.favorite = !question.favorite
        
        // 同步到 localStorage
        const favoriteMistakes = JSON.parse(localStorage.getItem('favoriteMistakes') || '[]')
        const reviewId = question.reviewId // 使用 MistakeReview ID
        
        if (question.favorite) {
          // 添加到收藏
          if (!favoriteMistakes.includes(reviewId)) {
            favoriteMistakes.push(reviewId)
            localStorage.setItem('favoriteMistakes', JSON.stringify(favoriteMistakes))
          }
        } else {
          // 从收藏中移除
          const index = favoriteMistakes.indexOf(reviewId)
          if (index > -1) {
            favoriteMistakes.splice(index, 1)
            localStorage.setItem('favoriteMistakes', JSON.stringify(favoriteMistakes))
          }
        }
      }
    }

    const removeQuestion = (questionId) => {
      if (!confirm('确定要从错题本中删除这道题吗？')) {
        return
      }
      const index = mockQuestions.value.findIndex(q => q.id === questionId)
      if (index !== -1) {
        mockQuestions.value.splice(index, 1)
      }
    }

    const retestQuestion = (questionId) => {
      // Retest single question -> maybe start a mini review with just this one?
      // For now, prompt user to use "Review Mode"
      alert('请使用"开始复习"功能进行系统性复习');
    }

    const startReview = async () => {
        try {
            const res = await apiClient.post('/api/mistakes/review/start');
            if (res.data.success) {
                const session = res.data.data;
                currentReviewSession.value = session;
                
                // Fetch Questions for this session
                const qRes = await apiClient.get(`/api/exam/sessions/${session.id}/questions`);
                if (qRes.data.success) {
                    currentQuestions.value = qRes.data.data.map(q => ({
                      ...q,
                      correctAnswer: q.correctAnswer,
                      explanation: q.explanation || ''
                    }));
                    isTakingReview.value = true;
                    currentQuestionIndex.value = 0;
                    userAnswers.value = {};
                    showAnswer.value = {}; // 重置答案显示状态
                } else {
                     alert('加载题目失败');
                }
            } else {
                alert('暂无需要复习的题目！');
            }
        } catch(e) { 
            console.error(e); 
            alert('开始复习失败: ' + (e.response?.data?.message || e.message || '未知错误'));
        }
    }
    
    const finishReview = async (auto=false) => {
        if (!auto && !confirm('确定要结束复习吗？')) return;
        try {
            if (currentReviewSession.value?.id) {
                await apiClient.post(`/api/exam/sessions/${currentReviewSession.value.id}/submit`);
            }
            alert('复习已完成！');
            isTakingReview.value = false;
            currentQuestions.value = [];
            showAnswer.value = {};
            fetchMistakes(); // refresh list
        } catch(e) { 
            console.error(e);
            // 即使提交失败也允许结束复习
            isTakingReview.value = false;
            currentQuestions.value = [];
            showAnswer.value = {};
        }
    }
    
    const nextQuestion = () => {
        if (currentQuestionIndex.value < currentQuestions.value.length - 1) currentQuestionIndex.value++;
    }
     const prevQuestion = () => {
        if (currentQuestionIndex.value > 0) currentQuestionIndex.value--;
    }

    const exportQuestions = () => {
      try {
        if (mockQuestions.value.length === 0) {
          alert('当前没有错题可以导出')
          return
        }

        // 准备导出数据
        const exportData = {
          exportTime: new Date().toLocaleString('zh-CN'),
          totalCount: mockQuestions.value.length,
          questions: mockQuestions.value.map(q => ({
            题目: q.content,
            题型: getQuestionTypeText(q.type),
            科目: q.subject,
            难度: getDifficultyText(q.difficulty),
            选项: q.options ? Object.entries(q.options).map(([k, v]) => `${k}. ${v}`).join('\n') : '',
            正确答案: q.correctAnswer || '',
            解析: q.explanation || '',
            添加时间: q.addTime
          }))
        }

        // 生成文本格式
        let textContent = `错题本导出\n`
        textContent += `导出时间: ${exportData.exportTime}\n`
        textContent += `总题数: ${exportData.totalCount}\n`
        textContent += `\n${'='.repeat(50)}\n\n`

        exportData.questions.forEach((q, index) => {
          textContent += `第 ${index + 1} 题\n`
          textContent += `题型: ${q.题型}\n`
          textContent += `科目: ${q.科目}\n`
          textContent += `难度: ${q.难度}\n`
          textContent += `题目: ${q.题目}\n`
          if (q.选项) {
            textContent += `选项:\n${q.选项}\n`
          }
          textContent += `正确答案: ${q.正确答案}\n`
          if (q.解析) {
            textContent += `解析: ${q.解析}\n`
          }
          textContent += `添加时间: ${q.添加时间}\n`
          textContent += `\n${'-'.repeat(50)}\n\n`
        })

        // 创建下载链接
        const blob = new Blob([textContent], { type: 'text/plain;charset=utf-8' })
        const url = URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `错题本_${new Date().toISOString().split('T')[0]}.txt`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)

        alert(`成功导出 ${exportData.totalCount} 道错题`)
      } catch (error) {
        console.error('导出错题失败:', error)
        alert('导出失败，请稍后重试')
      }
    }

    const clearAllQuestions = () => {
      if (confirm('确定要清空所有错题吗？此操作不可恢复。')) {
        mockQuestions.value = []
      }
    }

    const prevPage = () => {
      if (currentPage.value > 1) {
        currentPage.value--
      }
    }

    const nextPage = () => {
      if (currentPage.value < totalPages.value) {
        currentPage.value++
      }
    }

    // AI Analysis Function
    const analyzeQuestion = async (question) => {
      // Get the correct reviewId/mistakeId context if needed
      if (analyzingQuestions[question.id]) return

      analyzingQuestions[question.id] = true
      aiAnalyses[question.id] = null // Clear previous result

      try {
        const response = await apiClient.post('/api/ai/analyze', {
          questionContent: question.content,
          options: question.options ? Object.values(question.options).join(', ') : '',
          userAnswer: question.userAnswer || '未作答',
          correctAnswer: question.correctAnswer
        })

        if (response.data.success) {
          aiAnalyses[question.id] = response.data.data
        } else {
          alert('AI 分析失败: ' + response.data.message)
        }
      } catch (error) {
        console.error('AI Request Error:', error)
        alert('请求 AI 分析服务时发生错误，请稍后重试。')
      } finally {
        analyzingQuestions[question.id] = false
      }
    }

    // Simple Markdown Renderer
    const renderSimpleMarkdown = (text) => {
      if (!text) return ''
      let html = text
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;") // Basic sanitize
        
        // Headers (### )
        .replace(/^### (.*$)/gim, '<h3><i class="fas fa-bookmark" style="margin-right:8px;font-size:0.8em;"></i>$1</h3>')
        // Bold (**text**)
        .replace(/\*\*(.*?)\*\*/gim, '<strong>$1</strong>')
        // List items (- text)
        .replace(/^\s*-\s+(.*$)/gim, '<li>$1</li>')
        // New lines to <br>
        .replace(/\n/gim, '<br>')
      
      // Wrap lists
      // Note: This simple regex specific to our AI prompt format
      return html
    }


    onMounted(() => {
      fetchMistakes();
    })

    return {
      activeTab,
      selectedSubject,
      selectedType,
      sortBy,
      searchQuery,
      currentPage,
      pageSize,
      showAnalysis,
      analyzingQuestions,
      aiAnalyses,
      tabs,
      mockQuestions,
      filteredQuestions,
      totalPages,
      favoriteQuestions,
      switchTab,
      getQuestionTypeText,
      getDifficultyText,
      isSelected,
      isCorrectOption,
      toggleAnalysis,
      toggleFavorite,
      removeQuestion,
      retestQuestion,
      exportQuestions,
      clearAllQuestions,
      prevPage,
      nextPage,
      startReview,
      isTakingReview,
      currentQuestions,
      currentQuestionIndex,
      userAnswers,
      showAnswer,
      toggleShowAnswer,
      finishReview,
      prevQuestion,
      nextQuestion,
      analyzeQuestion,
      renderSimpleMarkdown
    }
  }
}
</script>

<style scoped>
/* AI Analysis Button & Container Styles */
.btn-ai-analyze {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.8rem 1.6rem;
  background: linear-gradient(135deg, #722ed1 0%, #b37feb 100%);
  color: white;
  border: none;
  border-radius: 0.8rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 6px rgba(114, 46, 209, 0.25);
}

.btn-ai-analyze:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(114, 46, 209, 0.4);
}

.btn-ai-analyze:disabled {
  opacity: 0.7;
  cursor: wait;
}

.ai-analysis-container {
  margin: 1.5rem 0 0;
  padding: 1.5rem;
  background-color: #f9f0ff;
  border: 1px solid #d3adf7;
  border-radius: 1rem;
  position: relative;
  animation: fadeIn 0.5s ease;
}

.ai-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  color: #722ed1;
  font-weight: bold;
  font-size: 1.5rem;
  border-bottom: 1px dashed #d3adf7;
  padding-bottom: 0.8rem;
}

.close-ai-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 1.2rem;
  padding: 0.2rem;
}

.close-ai-btn:hover {
  color: #ff4d4f;
}

.ai-content {
  color: #1a1a1a;
  line-height: 1.7;
  font-size: 1.5rem;
}

/* Markdown Styles Shim */
.ai-content :deep(h3) {
  font-size: 1.6rem;
  color: #531dab;
  margin: 1.5rem 0 0.8rem;
}

.ai-content :deep(strong) {
  color: #722ed1;
  font-weight: 600;
}

.ai-content :deep(li) {
  list-style-type: disc;
  margin-left: 1.5rem;
  margin-bottom: 0.5rem;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.wrong-questions-container {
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

.wrong-questions-tabs {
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

/* 错题列表样式 */
.wrong-questions-list-view {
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
  margin-bottom: 2rem;
}

.action-buttons-section {
  display: flex;
  gap: 1.5rem;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 1.2rem;
  margin-top: 2rem;
}

.btn-action {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 1.2rem 2.4rem;
  border: none;
  border-radius: 1rem;
  font-size: 1.6rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.btn-action i {
  font-size: 1.8rem;
}

.btn-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}

.btn-action:active {
  transform: translateY(0);
}

.btn-primary-action {
  background: linear-gradient(135deg, #0a84ff 0%, #0066cc 100%);
  color: white;
}

.btn-primary-action:hover {
  background: linear-gradient(135deg, #0066cc 0%, #0052a3 100%);
}

.btn-export-action {
  background: linear-gradient(135deg, #34c759 0%, #2ea94a 100%);
  color: white;
}

.btn-export-action:hover {
  background: linear-gradient(135deg, #2ea94a 0%, #248a3d 100%);
}

.btn-danger-action {
  background: linear-gradient(135deg, #ff3b30 0%, #d32f2f 100%);
  color: white;
}

.btn-danger-action:hover {
  background: linear-gradient(135deg, #d32f2f 0%, #b71c1c 100%);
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

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 2.5rem;
  margin-bottom: 3rem;
  margin-top: 2rem;
}

.question-card {
  border: 2px solid #eaecef;
  border-radius: 1.6rem;
  padding: 2.5rem;
  transition: all 0.3s ease;
  background: white;
}

.question-card:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
  border-color: #0a84ff;
  transform: translateY(-2px);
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
  flex-wrap: wrap;
}

.subject-tag, .type-tag, .difficulty-tag {
  padding: 0.3rem 0.8rem;
  border-radius: 1rem;
  font-size: 1.2rem;
}

.subject-tag {
  background: rgba(10, 132, 255, 0.1);
  color: #0a84ff;
}

.type-tag {
  background: rgba(114, 46, 209, 0.1);
  color: #722ed1;
}

.difficulty-tag {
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

.error-rate {
  font-size: 1.2rem;
  color: #f5222d;
  font-weight: 500;
}

.add-time {
  font-size: 1.2rem;
  color: #999;
}

.question-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.4rem;
  cursor: pointer;
  color: #666;
}

.action-btn:hover {
  background: #e1e5ea;
}

.action-btn .fas.fa-heart {
  color: #f5222d;
}

.question-content {
  margin-bottom: 2rem;
}

.question-text {
  font-size: 1.6rem;
  margin-bottom: 1.5rem;
  color: #1a1a1a;
  line-height: 1.6;
}

.question-options {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.option {
  padding: 1.2rem;
  border: 1px solid #eaecef;
  border-radius: 0.6rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 1.4rem;
  transition: all 0.3s ease;
}

.option.selected {
  border-color: #0a84ff;
  background: rgba(10, 132, 255, 0.05);
}

.option.correct {
  border-color: #52c41a;
  background: rgba(82, 196, 26, 0.05);
}

.option-label {
  font-weight: 500;
  min-width: 2rem;
}

.option-text {
  flex: 1;
}

.correct-indicator {
  color: #52c41a;
  font-weight: bold;
}

.answer-analysis {
  padding: 1.5rem;
  background: #f7f9fa;
  border-radius: 0.6rem;
  margin-top: 1.5rem;
}

.correct-answer, .answer-explanation {
  margin-bottom: 1rem;
  font-size: 1.4rem;
}

.answer-explanation {
  line-height: 1.6;
}

.related-resources {
  font-size: 1.4rem;
}

.resource-tags {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-top: 0.5rem;
}

.resource-tag {
  padding: 0.3rem 0.8rem;
  background: rgba(10, 132, 255, 0.1);
  color: #0a84ff;
  border-radius: 1rem;
  font-size: 1.2rem;
}

.question-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  flex-wrap: wrap;
}

.btn-outline {
  padding: 0.8rem 1.5rem;
  font-size: 1.4rem;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
}

.page-btn {
  width: 3.5rem;
  height: 3.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border: none;
  border-radius: 0.6rem;
  font-size: 1.4rem;
  cursor: pointer;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 1.4rem;
  color: #666;
}

/* 收藏夹样式 */
.favorites-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.favorites-header {
  margin-bottom: 3rem;
  text-align: center;
}

.favorites-title {
  font-size: 2rem;
  color: #1a1a1a;
  margin-bottom: 1rem;
}

.favorites-desc {
  font-size: 1.6rem;
  color: #666;
}

.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 统计分析样式 */
.statistics-view {
  background: white;
  border-radius: 1.6rem;
  padding: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stats-header {
  margin-bottom: 3rem;
  text-align: center;
}

.stats-title {
  font-size: 2rem;
  color: #1a1a1a;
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

/* Review Taking View Styles */
.review-taking-view {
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
.taking-header h3 {
    font-size: 2rem;
    color: #1a1a1a;
}
.q-progress {
    font-size: 1.4rem;
    color: #666;
    margin-bottom: 1rem;
}
.q-card {
    margin-bottom: 2rem;
    padding: 2rem;
    background: #f7f9fa;
    border-radius: 1rem;
}
.q-text {
    font-size: 1.6rem;
    margin-bottom: 1.5rem;
    line-height: 1.6;
    color: #1a1a1a;
}
.opt-row {
    display: flex;
    align-items: center;
    padding: 1rem;
    border: 1px solid #eaecef;
    border-radius: 0.8rem;
    margin-bottom: 0.8rem;
    transition: all 0.2s;
    background: white;
}
.opt-row.selected {
    background: #e6f7ff;
    border-color: #1890ff;
}
.opt-row.correct {
    background: #f6ffed;
    border-color: #52c41a;
}
.opt-k {
    font-weight: bold;
    margin-right: 1rem;
    min-width: 2rem;
}
.correct-mark {
    margin-left: auto;
    color: #52c41a;
    font-weight: bold;
    display: flex;
    align-items: center;
    gap: 0.5rem;
}
.view-answer-section {
    margin-top: 2rem;
    text-align: center;
}
.btn-view-answer {
    padding: 1rem 2rem;
    font-size: 1.6rem;
    border-radius: 0.8rem;
}
.answer-display-area {
    margin-top: 2rem;
    padding: 1.5rem;
    background: white;
    border-radius: 0.8rem;
    border: 2px solid #52c41a;
}
.answer-hint {
    display: flex;
    align-items: center;
    gap: 0.8rem;
    padding: 1rem;
    background: #fff7e6;
    border-left: 4px solid #faad14;
    border-radius: 0.4rem;
    margin-bottom: 1rem;
    color: #ad6800;
    font-size: 1.4rem;
}
.answer-hint i {
    font-size: 1.6rem;
}
.correct-answer-display {
    font-size: 1.6rem;
    color: #1a1a1a;
    margin-bottom: 1rem;
    padding: 1rem;
    background: #f6ffed;
    border-radius: 0.4rem;
}
.answer-explanation-display {
    font-size: 1.4rem;
    color: #666;
    line-height: 1.6;
    padding: 1rem;
    background: #f7f9fa;
    border-radius: 0.4rem;
}
.nav-btns {
    display: flex;
    justify-content: space-between;
    margin-top: 2rem;
    gap: 1rem;
}
.nav-btns .btn {
    padding: 1rem 2rem;
    font-size: 1.4rem;
    border-radius: 0.8rem;
}

@media (max-width: 768px) {
  .filter-controls {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .question-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .question-footer {
    justify-content: center;
  }
  
  .charts-container {
    grid-template-columns: 1fr;
  }
}
</style>