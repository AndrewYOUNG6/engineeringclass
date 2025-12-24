<template>
  <div class="exam-paper-management">
    <h1 class="page-title">试卷管理</h1>

    <div class="toolbar">
      <div class="search-group">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="按试卷标题搜索..."
          @keyup.enter="loadPapers"
        />
        <select v-model="filterStatus" @change="loadPapers">
          <option value="">全部状态</option>
          <option value="DRAFT">草稿</option>
          <option value="PUBLISHED">已发布</option>
          <option value="DISABLED">已禁用</option>
        </select>
        <button @click="loadPapers">搜索</button>
        <button v-if="searchKeyword || filterStatus" class="link-btn" @click="resetFilters">重置</button>
      </div>
      <div class="action-group">
        <button class="primary-btn" @click="showAddPaperDialog">创建试卷</button>
      </div>
    </div>

    <table class="paper-table">
      <thead>
        <tr>
          <th style="width: 60px;">ID</th>
          <th>试卷标题</th>
          <th style="width: 80px;">总分</th>
          <th style="width: 80px;">时长(分钟)</th>
          <th style="width: 120px;">状态</th>
          <th style="width: 120px;">创建人</th>
          <th style="width: 160px;">创建时间</th>
          <th style="width: 120px;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="8" class="center">
            加载中...
          </td>
        </tr>
        <tr v-else-if="papers.length === 0">
          <td colspan="8" class="center">
            暂无试卷
          </td>
        </tr>
        <tr v-for="paper in papers" :key="paper.id">
          <td>{{ paper.id }}</td>
          <td>
            <div class="title-cell">
              <div class="title-text" :title="paper.title">{{ paper.title }}</div>
              <div class="description-text" v-if="paper.description">{{ paper.description }}</div>
            </div>
          </td>
          <td>{{ paper.totalScore || 0 }}</td>
          <td>{{ paper.duration || 0 }}</td>
          <td>
            <span :class="['status-badge', getStatusClass(paper.status)]">
              {{ getStatusName(paper.status) }}
            </span>
          </td>
          <td>{{ paper.createdBy?.name || paper.createdBy?.username || '未知' }}</td>
          <td>{{ formatDateTime(paper.createdAt) }}</td>
          <td>
            <div class="action-buttons">
              <button class="edit-btn" @click="showEditPaperDialog(paper)">编辑</button>
              <button class="view-btn" @click="showPaperQuestions(paper)">题目</button>
              <template v-if="paper.status === 'DRAFT'">
                <button class="publish-btn" @click="publishPaper(paper)">发布</button>
              </template>
              <template v-else-if="paper.status === 'PUBLISHED'">
                <button class="unpublish-btn" @click="unpublishPaper(paper)">撤销发布</button>
                <button class="disable-btn" @click="disablePaper(paper)">禁用</button>
              </template>
              <template v-else-if="paper.status === 'DISABLED'">
                <button class="enable-btn" @click="enablePaper(paper)">启用</button>
              </template>
              <button class="danger-btn" @click="confirmDeletePaper(paper.id)">删除</button>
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

    <!-- 添加/编辑试卷对话框 -->
    <div v-if="showPaperDialog" class="dialog-overlay">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>{{ editingPaper ? '编辑试卷' : '创建试卷' }}</h3>
          <button class="close-btn" @click="closePaperDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="savePaper">
            <div class="form-group">
              <label>试卷标题 <span class="required">*</span></label>
              <input
                v-model="formData.title"
                type="text"
                placeholder="请输入试卷标题"
                required
              />
            </div>

            <div class="form-group">
              <label>科目 <span class="required">*</span></label>
              <select v-model="formData.subject" required>
                <option value="">请选择科目</option>
                <option value="数据结构">数据结构</option>
                <option value="操作系统">操作系统</option>
                <option value="计算机网络">计算机网络</option>
                <option value="计算机组成原理">计算机组成原理</option>
                <option value="数据库">数据库</option>
                <option value="算法">算法</option>
              </select>
            </div>

            <div class="form-group">
              <label>试卷描述</label>
              <textarea
                v-model="formData.description"
                rows="3"
                placeholder="请输入试卷描述"
              ></textarea>
            </div>

            <div class="form-group">
              <label>试卷总分</label>
              <input
                v-model.number="formData.totalScore"
                type="number"
                min="0"
                step="1"
                placeholder="请输入试卷总分"
              />
            </div>

            <div class="form-group">
              <label>考试时长(分钟)</label>
              <input
                v-model.number="formData.duration"
                type="number"
                min="1"
                step="1"
                placeholder="请输入考试时长"
              />
            </div>

            <div class="form-group">
              <label class="checkbox-label">
                <input
                  v-model="formData.isPublic"
                  type="checkbox"
                />
                公开试卷(允许所有学生查看)
              </label>
            </div>

            <div class="form-group">
              <label>定时发布</label>
              <input
                v-model="formData.scheduledPublishTime"
                type="datetime-local"
                placeholder="可选:设置自动发布时间"
              />
              <small class="help-text">留空表示手动发布,填写则在指定时间自动发布</small>
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closePaperDialog">取消</button>
              <button type="submit" class="primary-btn">{{ editingPaper ? '保存修改' : '创建试卷' }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 试卷题目管理对话框 -->
    <div v-if="showPaperQuestionsDialog" class="dialog-overlay">
      <div class="dialog-content large">
        <div class="dialog-header">
          <h3>试卷题目管理 - {{ selectedPaper?.title }}</h3>
          <button class="close-btn" @click="closePaperQuestionsDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div class="paper-questions-toolbar">
            <div class="search-group">
              <input
                v-model="questionSearchKeyword"
                type="text"
                placeholder="搜索题目..."
                @keyup.enter="loadAvailableQuestions"
              />
              <button @click="loadAvailableQuestions">搜索</button>
              <button v-if="questionSearchKeyword" class="link-btn" @click="resetQuestionFilters">重置</button>
            </div>
            <div class="action-group">
              <button class="primary-btn" @click="showCreateQuestionDialog">+ 新建题目</button>
            </div>
          </div>

          <div class="paper-questions-container">
            <!-- 左侧：可用题目列表 -->
            <div class="available-questions-panel">
              <h4>可用题目</h4>
              <div class="available-questions-list" v-if="availableQuestions.length > 0">
                <div
                  v-for="question in availableQuestions"
                  :key="question.id"
                  class="available-question-item"
                  @click="showAddQuestionToPaperDialog(question)"
                >
                  <div class="question-item-header">
                    <span class="question-id">ID: {{ question.id }}</span>
                    <span class="question-type">{{ getQuestionTypeName(question.questionType) }}</span>
                    <span class="question-score">分值: {{ question.score || 0 }}</span>
                  </div>
                  <div class="question-content" :title="question.content">
                    {{ question.content.substring(0, 100) }}{{ question.content.length > 100 ? '...' : '' }}
                  </div>
                  <div class="question-footer">
                    <span class="difficulty">难度: {{ question.difficultyLevel || 3 }}</span>
                    <span class="knowledge-point">{{ question.knowledgePoint || '未分类' }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="no-questions">
                {{ loadingAvailableQuestions ? '加载中...' : '暂无可用题目' }}
              </div>
            </div>

            <!-- 右侧：试卷已添加题目 -->
            <div class="paper-questions-panel">
              <h4>试卷题目 ({{ paperQuestions.length }}题)</h4>
              <div class="paper-questions-list" v-if="paperQuestions.length > 0">
                <div
                  v-for="paperQuestion in paperQuestions"
                  :key="paperQuestion.id"
                  class="paper-question-item"
                >
                  <div class="question-item-header">
                    <span class="question-order">第{{ paperQuestion.questionOrder }}题</span>
                    <span class="question-type">{{ getQuestionTypeName(paperQuestion.question.questionType) }}</span>
                    <span class="question-score">分值: {{ paperQuestion.score || 0 }}</span>
                    <button class="remove-question-btn" @click.stop="removeQuestionFromPaper(paperQuestion)">
                      删除
                    </button>
                  </div>
                  <div class="question-content" :title="paperQuestion.question.content">
                    {{ paperQuestion.question.content.substring(0, 120) }}{{ paperQuestion.question.content.length > 120 ? '...' : '' }}
                  </div>
                  <div class="question-footer">
                    <span class="difficulty">难度: {{ paperQuestion.question.difficultyLevel || 3 }}</span>
                    <span class="knowledge-point">{{ paperQuestion.question.knowledgePoint || '未分类' }}</span>
                    <button class="edit-question-btn" @click.stop="showEditPaperQuestionDialog(paperQuestion)">
                      编辑序号/分值
                    </button>
                    <button class="duplicate-edit-btn" @click.stop="duplicateAndEditQuestion(paperQuestion.question)">
                      复制并编辑内容
                    </button>
                  </div>
                </div>
              </div>
              <div v-else class="no-questions">
                请从左侧选择题目添加到试卷
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加题目到试卷对话框 -->
    <div v-if="showAddQuestionToPaperDialogVisible" class="dialog-overlay">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>添加题目到试卷</h3>
          <button class="close-btn" @click="closeAddQuestionToPaperDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="addQuestionToPaper">
            <div class="form-group">
              <label>题目内容</label>
              <div class="question-preview">{{ selectedQuestion?.content }}</div>
            </div>

            <div class="form-group">
              <label>题目类型</label>
              <div>{{ getQuestionTypeName(selectedQuestion?.questionType) }}</div>
            </div>

            <div class="form-group">
              <label>默认分值</label>
              <div>{{ selectedQuestion?.score || 0 }}</div>
            </div>

            <div class="form-group">
              <label>试卷中分值</label>
              <input
                v-model.number="newQuestionScore"
                type="number"
                min="0"
                step="1"
                placeholder="请输入题目在试卷中的分值"
                required
              />
            </div>

            <div class="form-group">
              <label>题目顺序</label>
              <input
                v-model.number="newQuestionOrder"
                type="number"
                min="1"
                step="1"
                placeholder="请输入题目顺序"
                required
              />
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closeAddQuestionToPaperDialog">取消</button>
              <button type="submit" class="primary-btn">添加到试卷</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑试卷题目对话框 -->
    <div v-if="showEditPaperQuestionDialogVisible" class="dialog-overlay">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>编辑试卷题目</h3>
          <button class="close-btn" @click="closeEditPaperQuestionDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="updatePaperQuestion">
            <div class="form-group">
              <label>题目内容</label>
              <div class="question-preview">{{ editingPaperQuestion?.question?.content }}</div>
            </div>

            <div class="form-group">
              <label>题目顺序</label>
              <input
                v-model.number="editingPaperQuestionOrder"
                type="number"
                min="1"
                step="1"
                placeholder="请输入题目顺序"
                required
              />
            </div>

            <div class="form-group">
              <label>题目分值</label>
              <input
                v-model.number="editingPaperQuestionScore"
                type="number"
                min="0"
                step="1"
                placeholder="请输入题目分值"
                required
              />
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closeEditPaperQuestionDialog">取消</button>
              <button type="submit" class="primary-btn">保存修改</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 完整题目编辑对话框（复制并编辑） -->
    <div v-if="showFullQuestionEditDialog" class="dialog-overlay">
      <div class="dialog-content large">
        <div class="dialog-header">
          <h3>编辑题目内容</h3>
          <button class="close-btn" @click="closeFullQuestionEditDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveFullQuestionEdit">
            <div class="form-group">
              <label>题目内容 <span class="required">*</span></label>
              <textarea
                v-model="editingFullQuestion.content"
                rows="4"
                placeholder="请输入题目内容"
                required
              ></textarea>
            </div>

            <div class="form-group">
              <label>题目类型</label>
              <div class="readonly-text">{{ getQuestionTypeName(editingFullQuestion.questionType) }}</div>
              <small class="help-text">提示：题目类型无法修改，如需更改请重新创建题目</small>
            </div>

            <div class="form-group" v-if="needsOptionsForFullEdit">
              <label>选项 <span class="required">*</span></label>
              <div class="options-editor">
                <div v-for="(option, key) in editingFullQuestion.options" :key="key" class="option-row">
                  <span class="option-label">{{ key }}:</span>
                  <input
                    v-model="editingFullQuestion.options[key]"
                    type="text"
                    :placeholder="'选项 ' + key"
                    required
                  />
                </div>
              </div>
            </div>

            <div class="form-group">
              <label>正确答案 <span class="required">*</span></label>
              <input
                v-model="editingFullQuestion.correctAnswer"
                type="text"
                placeholder="例如: A 或 A,B,C 或 正确"
                required
              />
              <small class="help-text">单选填A/B/C等，多选填A,B,C，判断填"正确"或"错误"</small>
            </div>

            <div class="form-group">
              <label>分值</label>
              <input
                v-model.number="editingFullQuestion.score"
                type="number"
                min="1"
                placeholder="默认分值"
              />
            </div>

            <div class="form-group">
              <label>难度等级 (1-5)</label>
              <input
                v-model.number="editingFullQuestion.difficultyLevel"
                type="number"
                min="1"
                max="5"
                placeholder="1=很简单, 5=很难"
              />
            </div>

            <div class="form-group">
              <label>知识点</label>
              <input
                v-model="editingFullQuestion.knowledgePoint"
                type="text"
                placeholder="例如: 数据结构-栈"
              />
            </div>

            <div class="form-group">
              <label>题目解析</label>
              <textarea
                v-model="editingFullQuestion.explanation"
                rows="3"
                placeholder="可选：题目解析说明"
              ></textarea>
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closeFullQuestionEditDialog">取消</button>
              <button type="submit" class="primary-btn">保存并添加到试卷</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 试卷统计弹窗 -->
    <div v-if="showStatsDialog" class="dialog-overlay">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>试卷统计 - {{ selectedPaper?.title }}</h3>
          <button class="close-btn" @click="closeStatsDialog">×</button>
        </div>
        <div class="dialog-body">
          <div v-if="loadingStats" class="stats-loading">
            加载统计数据中...
          </div>
          <div v-else-if="paperStats" class="stats-container">
            <div class="stats-grid">
              <div class="stat-card">
                <div class="stat-label">参加人数</div>
                <div class="stat-value">{{ paperStats.totalAttempts || 0 }}</div>
              </div>
              <div class="stat-card">
                <div class="stat-label">平均分</div>
                <div class="stat-value">{{ paperStats.averageScore || 0 }}</div>
              </div>
              <div class="stat-card">
                <div class="stat-label">最高分</div>
                <div class="stat-value">{{ paperStats.highestScore || 0 }}</div>
              </div>
              <div class="stat-card">
                <div class="stat-label">最低分</div>
                <div class="stat-value">{{ paperStats.lowestScore || 0 }}</div>
              </div>
              <div class="stat-card">
                <div class="stat-label">及格率</div>
                <div class="stat-value">{{ paperStats.passRate || 0 }}%</div>
              </div>
            </div>
          </div>
          <div v-else class="stats-empty">
            暂无统计数据
          </div>
        </div>
      </div>
    </div>

    <!-- 创建题目对话框 -->
    <div v-if="showCreateQuestionDialogVisible" class="dialog-overlay">
      <div class="dialog-content large">
        <div class="dialog-header">
          <h3>新建题目</h3>
          <button class="close-btn" @click="closeCreateQuestionDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="createQuestion">
            <div class="form-group">
              <label>题目类型 <span class="required">*</span></label>
              <select v-model="newQuestion.questionType" required @change="onQuestionTypeChange">
                <option value="">请选择题目类型</option>
                <option value="SINGLE_CHOICE">单选题</option>
                <option value="MULTIPLE_CHOICE">多选题</option>
                <option value="TRUE_FALSE">判断题</option>
                <option value="FILL_BLANK">填空题</option>
                <option value="SHORT_ANSWER">简答题</option>
              </select>
            </div>

            <div class="form-group">
              <label>题目内容 <span class="required">*</span></label>
              <textarea
                v-model="newQuestion.content"
                rows="3"
                placeholder="请输入题目内容"
                required
              ></textarea>
            </div>

            <div class="form-group" v-if="needsOptions">
              <label>选项 <span class="required">*</span></label>
              <div class="options-editor">
                <div v-for="(option, key) in newQuestion.options" :key="key" class="option-row">
                  <span class="option-label">{{ key }}:</span>
                  <input
                    v-model="newQuestion.options[key]"
                    type="text"
                    :placeholder="'选项 ' + key"
                    required
                  />
                </div>
              </div>
            </div>

            <div class="form-group">
              <label>正确答案 <span class="required">*</span></label>
              <input
                v-model="newQuestion.correctAnswer"
                type="text"
                placeholder="例如: A 或 A,B,C 或 正确 或具体答案"
                required
              />
              <small class="help-text">单选填A/B/C等，多选填A,B,C，判断填"正确"或"错误"</small>
            </div>

            <div class="form-group">
              <label>分值</label>
              <input
                v-model.number="newQuestion.score"
                type="number"
                min="1"
                placeholder="默认分值"
              />
            </div>

            <div class="form-group">
              <label>难度等级 (1-5)</label>
              <input
                v-model.number="newQuestion.difficultyLevel"
                type="number"
                min="1"
                max="5"
                placeholder="1=很简单, 5=很难"
              />
            </div>

            <div class="form-group">
              <label>知识点</label>
              <input
                v-model="newQuestion.knowledgePoint"
                type="text"
                placeholder="例如: 数据结构-栈"
              />
            </div>

            <div class="form-group">
              <label>题目解析</label>
              <textarea
                v-model="newQuestion.explanation"
                rows="2"
                placeholder="可选：题目解析说明"
              ></textarea>
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closeCreateQuestionDialog">取消</button>
              <button type="submit" class="primary-btn">创建并添加到试卷</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '@/api/request.js'

export default {
  name: 'ExamPaperManagement',
  data() {
    return {
      loading: false,
      papers: [],
      searchKeyword: '',
      filterStatus: '',
      currentPage: 1,
      pageSize: 20,
      totalPages: 1,
      pageSize: 20,
      totalPages: 1,
      showPaperDialog: false,
      editingPaper: false,
      formData: {
        title: '',
        subject: '',
        description: '',
        totalScore: 100,
        duration: 120,
        isPublic: true,
        scheduledPublishTime: null
      },
      showPaperQuestionsDialog: false,
      selectedPaper: null,
      availableQuestions: [],
      paperQuestions: [],
      questionSearchKeyword: '',
      loadingAvailableQuestions: false,
      showAddQuestionToPaperDialogVisible: false,
      selectedQuestion: null,
      newQuestionScore: 10,
      newQuestionOrder: 1,
      showEditPaperQuestionDialogVisible: false,
      editingPaperQuestion: null,
      editingPaperQuestionOrder: 1,
      editingPaperQuestionScore: 10,
      showStatsDialog: false,
      loadingStats: false,
      paperStats: null,
      showCreateQuestionDialogVisible: false,
      newQuestion: {
        content: '',
        questionType: '',
        options: {},
        correctAnswer: '',
        score: 5,
        difficultyLevel: 3,
        knowledgePoint: '',
        explanation: ''
      },
      showFullQuestionEditDialog: false,
      editingFullQuestion: {
        id: null,
        content: '',
        questionType: '',
        options: {},
        correctAnswer: '',
        score: 5,
        difficultyLevel: 3,
        knowledgePoint: '',
        explanation: ''
      }
    }
  },
  computed: {
    needsOptions() {
      return ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE'].includes(this.newQuestion.questionType)
    },
    needsOptionsForFullEdit() {
      return ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE'].includes(this.editingFullQuestion.questionType)
    }
  },
  created() {
    this.loadPapers()
  },
  methods: {
    async loadPapers() {
      this.loading = true
      try {
        let url = `/api/papers?page=${this.currentPage - 1}&size=${this.pageSize}`
        if (this.searchKeyword) {
          url += `&keyword=${encodeURIComponent(this.searchKeyword)}`
        }
        if (this.filterStatus) {
          url += `&status=${this.filterStatus}`
        }
        const res = await apiClient.get(url)
        const data = res.data
        if (data.success) {
          this.papers = data.content || []
          this.totalPages = data.totalPages || 1
        } else {
          // 如果是权限错误，不显示 alert，只记录日志
          if (data.message && data.message.includes('Unauthorized')) {
            console.error('权限不足:', data.message)
            // 路由守卫应该已经拦截了，但如果还是到了这里，重定向到首页
            this.$router.push('/')
          } else {
            alert(data.message || '获取试卷列表失败')
          }
        }
      } catch (e) {
        console.error('加载试卷列表失败', e)
        // 如果是权限错误，不显示 alert
        if (e.response?.data?.message && e.response.data.message.includes('Unauthorized')) {
          console.error('权限不足:', e.response.data.message)
          this.$router.push('/')
        } else {
          alert('加载试卷列表失败，请稍后重试')
        }
      } finally {
        this.loading = false
      }
    },
    resetFilters() {
      this.searchKeyword = ''
      this.filterStatus = ''
      this.loadPapers()
    },
    getStatusName(status) {
      const statusMap = {
        'DRAFT': '草稿',
        'PUBLISHED': '已发布',
        'DISABLED': '已禁用'
      }
      return statusMap[status] || status
    },
    getStatusClass(status) {
      const statusClassMap = {
        'DRAFT': 'draft',
        'PUBLISHED': 'published',
        'DISABLED': 'disabled'
      }
      return statusClassMap[status] || ''
    },
    getQuestionTypeName(type) {
      const typeMap = {
        'SINGLE_CHOICE': '单选题',
        'MULTIPLE_CHOICE': '多选题',
        'TRUE_FALSE': '判断题',
        'FILL_BLANK': '填空题',
        'SHORT_ANSWER': '简答题'
      }
      return typeMap[type] || type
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
    showAddPaperDialog() {
      this.editingPaper = false
      this.formData = {
        title: '',
        subject: '',
        description: '',
        totalScore: 100,
        duration: 120,
        isPublic: true,
        scheduledPublishTime: null
      }
      this.showPaperDialog = true
    },
    showEditPaperDialog(paper) {
      this.editingPaper = true
      this.formData = {
        title: paper.title,
        subject: paper.subject || '',
        description: paper.description,
        totalScore: paper.totalScore,
        duration: paper.duration,
        isPublic: paper.isPublic !== undefined ? paper.isPublic : true,
        scheduledPublishTime: paper.scheduledPublishTime ? paper.scheduledPublishTime.substring(0, 16) : null
      }
      this.selectedPaper = paper
      this.showPaperDialog = true
    },
    closePaperDialog() {
      this.showPaperDialog = false
      this.selectedPaper = null
    },
    async savePaper() {
      try {
        let url = '/api/papers'
        let method = 'post' // axios instance methods are lowercase
        if (this.editingPaper && this.selectedPaper) {
          url += `/${this.selectedPaper.id}`
          method = 'put'
        }

        let res
        if (method === 'put') {
            res = await apiClient.put(url, this.formData)
        } else {
            res = await apiClient.post(url, this.formData)
        }

        const data = res.data
        if (data.success) {
          alert(this.editingPaper ? '试卷修改成功' : '试卷创建成功')
          this.closePaperDialog()
          this.loadPapers()
        } else {
          alert(data.message || '操作失败')
        }
      } catch (e) {
        console.error('保存试卷失败', e)
        alert('保存试卷失败，请稍后重试')
      }
    },
    showPaperQuestions(paper) {
      this.selectedPaper = paper
      this.showPaperQuestionsDialog = true
      this.loadPaperQuestions()
      this.loadAvailableQuestions()
    },
    closePaperQuestionsDialog() {
      this.showPaperQuestionsDialog = false
      this.selectedPaper = null
      this.availableQuestions = []
      this.paperQuestions = []
      this.questionSearchKeyword = ''
    },
    async loadPaperQuestions() {
      if (!this.selectedPaper) return
      try {
        const res = await apiClient.get(`/api/papers/${this.selectedPaper.id}/questions`)
        const data = res.data
        if (data.success) {
          this.paperQuestions = data.data || [] // 注意：通常后端返回的结构是 data.data
        } else {
          // Fallback if structure is different
           this.paperQuestions = data || []
        }
      } catch (e) {
        console.error('加载试卷题目失败', e)
        alert('加载试卷题目失败，请稍后重试')
      }
    },
    async loadAvailableQuestions() {
      this.loadingAvailableQuestions = true
      try {
        let url = `/api/questions?page=0&size=50`
        if (this.questionSearchKeyword) {
          url += `&keyword=${encodeURIComponent(this.questionSearchKeyword)}`
        }
        const res = await apiClient.get(url)
        const data = res.data
        if (data.success) {
          this.availableQuestions = data.content || []
        } else {
          alert(data.message || '获取可用题目失败')
        }
      } catch (e) {
        console.error('加载可用题目失败', e)
        alert('加载可用题目失败，请稍后重试')
      } finally {
        this.loadingAvailableQuestions = false
      }
    },
    resetQuestionFilters() {
      this.questionSearchKeyword = ''
      this.loadAvailableQuestions()
    },
    showAddQuestionToPaperDialog(question) {
      this.selectedQuestion = question
      this.newQuestionScore = question.score || 10
      this.newQuestionOrder = this.paperQuestions.length + 1
      this.showAddQuestionToPaperDialogVisible = true
    },
    closeAddQuestionToPaperDialog() {
      this.showAddQuestionToPaperDialogVisible = false
      this.selectedQuestion = null
    },
    async addQuestionToPaper() {
      if (!this.selectedPaper || !this.selectedQuestion) return
      try {
        const payload = {
            questionId: this.selectedQuestion.id,
            order: this.newQuestionOrder,
            score: this.newQuestionScore
        }
        const res = await apiClient.post(`/api/papers/${this.selectedPaper.id}/questions`, payload)

        const data = res.data
        if (data.success) {
          alert('题目添加成功')
          this.closeAddQuestionToPaperDialog()
          this.loadPaperQuestions()
        } else {
          alert(data.message || '添加题目失败')
        }
      } catch (e) {
        console.error('添加题目到试卷失败', e)
        alert('添加题目到试卷失败，请稍后重试')
      }
    },
    showEditPaperQuestionDialog(paperQuestion) {
      this.editingPaperQuestion = paperQuestion
      this.editingPaperQuestionOrder = paperQuestion.questionOrder
      this.editingPaperQuestionScore = paperQuestion.score
      this.showEditPaperQuestionDialogVisible = true
    },
    closeEditPaperQuestionDialog() {
      this.showEditPaperQuestionDialogVisible = false
      this.editingPaperQuestion = null
    },
    async updatePaperQuestion() {
      if (!this.selectedPaper || !this.editingPaperQuestion) return
      try {
        const payload = {
            order: this.editingPaperQuestionOrder,
            score: this.editingPaperQuestionScore
        }
        const res = await apiClient.put(`/api/papers/${this.selectedPaper.id}/questions/${this.editingPaperQuestion.question.id}`, payload)
        
        const data = res.data
        if (data.success) {
          alert('题目更新成功')
          this.closeEditPaperQuestionDialog()
          this.loadPaperQuestions()
        } else {
          alert(data.message || '更新题目失败')
        }
      } catch (e) {
        console.error('更新试卷题目失败', e)
        alert('更新试卷题目失败，请稍后重试')
      }
    },
    async removeQuestionFromPaper(paperQuestion) {
      if (!this.selectedPaper) return
      if (!confirm('确定要从试卷中移除该题目吗？')) return
      try {
        const res = await apiClient.delete(`/api/papers/${this.selectedPaper.id}/questions/${paperQuestion.question.id}`)
        const data = res.data
        if (data.success) {
          alert('题目移除成功')
          this.loadPaperQuestions()
        } else {
          alert(data.message || '移除题目失败')
        }
      } catch (e) {
        console.error('从试卷移除题目失败', e)
        alert('从试卷移除题目失败，请稍后重试')
      }
    },
    async publishPaper(paper) {
      if (!confirm('确定要发布该试卷吗？发布后学生将可以参加考试。')) return
      try {
        const res = await apiClient.post(`/api/papers/${paper.id}/publish`)
        const data = res.data
        if (data.success) {
          alert('试卷发布成功')
          this.loadPapers()
        } else {
          alert(data.message || '发布失败')
        }
      } catch (e) {
        console.error('发布试卷失败', e)
        alert('发布试卷失败，请稍后重试')
      }
    },
    async unpublishPaper(paper) {
      if (!confirm('确定要撤销发布该试卷吗？撤销后学生将无法参加该考试。')) return
      try {
        const res = await apiClient.post(`/api/papers/${paper.id}/unpublish`)
        const data = res.data
        if (data.success) {
          alert('试卷撤销发布成功')
          this.loadPapers()
        } else {
          alert(data.message || '撤销发布失败')
        }
      } catch (e) {
        console.error('撤销发布试卷失败', e)
        alert('撤销发布试卷失败，请稍后重试')
      }
    },
    async disablePaper(paper) {
      if (!confirm('确定要禁用该试卷吗？禁用后学生将无法参加该考试。')) return
      try {
        const res = await apiClient.post(`/api/papers/${paper.id}/disable`)
        const data = res.data
        if (data.success) {
          alert('试卷禁用成功')
          this.loadPapers()
        } else {
          alert(data.message || '禁用失败')
        }
      } catch (e) {
        console.error('禁用试卷失败', e)
        alert('禁用试卷失败，请稍后重试')
      }
    },
    async enablePaper(paper) {
      try {
        const res = await apiClient.post(`/api/papers/${paper.id}/enable`)
        const data = res.data
        if (data.success) {
          alert('试卷启用成功')
          this.loadPapers()
        } else {
          alert(data.message || '启用失败')
        }
      } catch (e) {
        console.error('启用试卷失败', e)
        alert('启用试卷失败，请稍后重试')
      }
    },
    async confirmDeletePaper(id) {
      if (!confirm('确定要删除该试卷吗？该操作不可恢复。')) return
      try {
        const res = await apiClient.delete(`/api/papers/${id}`)
        const data = res.data
        if (data.success) {
          alert('试卷删除成功')
          this.loadPapers()
        } else {
          alert(data.message || '删除失败')
        }
      } catch (e) {
        console.error('删除试卷失败', e)
        alert('删除试卷失败，请稍后重试')
      }
    },

    // 显示试卷统计
    async showPaperStats(paper) {
      this.selectedPaper = paper
      this.showStatsDialog = true
      await this.loadPaperStats()
    },

    // 关闭统计弹窗
    closeStatsDialog() {
      this.showStatsDialog = false
      this.selectedPaper = null
      this.paperStats = null
    },

    // 加载试卷统计数据
    async loadPaperStats() {
      if (!this.selectedPaper) return
      this.loadingStats = true
      try {
        const res = await apiClient.get(`/api/exam/papers/${this.selectedPaper.id}/stats`)
        const data = res.data
        if (data.success) {
          this.paperStats = data.data
        } else {
          alert(data.message || '获取统计数据失败')
        }
      } catch (e) {
        console.error('加载统计数据失败', e)
        alert('加载统计数据失败，请稍后重试')
      } finally {
        this.loadingStats = false
      }
    },

    // 显示创建题目对话框
    showCreateQuestionDialog() {
      this.newQuestion = {
        content: '',
        questionType: '',
        options: {},
        correctAnswer: '',
        score: 5,
        difficultyLevel: 3,
        knowledgePoint: '',
        explanation: ''
      }
      this.showCreateQuestionDialogVisible = true
    },

    // 关闭创建题目对话框
    closeCreateQuestionDialog() {
      this.showCreateQuestionDialogVisible = false
    },

    // 题目类型改变时，初始化选项
    onQuestionTypeChange() {
      if (this.newQuestion.questionType === 'SINGLE_CHOICE' || this.newQuestion.questionType === 'MULTIPLE_CHOICE') {
        this.newQuestion.options = {
          A: '',
          B: '',
          C: '',
          D: ''
        }
      } else if (this.newQuestion.questionType === 'TRUE_FALSE') {
        this.newQuestion.options = {
          A: '正确',
          B: '错误'
        }
      } else {
        this.newQuestion.options = {}
      }
    },

    // 创建题目并添加到试卷
    async createQuestion() {
      try {
        // 1. 先创建题目
        const questionData = {
          content: this.newQuestion.content,
          questionType: this.newQuestion.questionType,
          options: this.newQuestion.options,
          correctAnswer: this.newQuestion.correctAnswer,
          score: this.newQuestion.score || 5,
          difficultyLevel: this.newQuestion.difficultyLevel || 3,
          knowledgePoint: this.newQuestion.knowledgePoint || '',
          explanation: this.newQuestion.explanation || ''
        }

        const res = await apiClient.post('/api/questions', questionData)
        const data = res.data

        if (!data.success) {
          alert(data.message || '创建题目失败')
          return
        }

        const createdQuestion = data.data
        alert('题目创建成功！')

        // 2. 如果在试卷题目管理对话框中，自动添加到试卷
        if (this.selectedPaper) {
          const addPayload = {
            questionId: createdQuestion.id,
            order: this.paperQuestions.length + 1,
            score: createdQuestion.score || 5
          }
          
          const addRes = await apiClient.post(`/api/papers/${this.selectedPaper.id}/questions`, addPayload)
          
          if (addRes.data.success) {
            alert('题目已添加到试卷！')
            // 重新加载试卷题目列表
            await this.loadPaperQuestions()
          } else {
            alert('添加到试卷失败: ' + (addRes.data.message || ''))
          }
        }

        // 3. 关闭对话框并刷新可用题目列表
        this.closeCreateQuestionDialog()
        this.loadAvailableQuestions()

      } catch (e) {
        console.error('创建题目失败', e)
        alert('创建题目失败，请稍后重试: ' + (e.response?.data?.message || e.message))
      }
    },

    // 复制并编辑题目
    async duplicateAndEditQuestion(question) {
      try {
        // 1. 调用后端API复制题目
        const res = await apiClient.post(`/api/questions/${question.id}/duplicate`)
        const data = res.data

        if (!data.success) {
          alert(data.message || '复制题目失败')
          return
        }

        const duplicatedQuestion = data.data

        // 2. 打开编辑对话框，加载复制后的题目数据
        this.editingFullQuestion = {
          id: duplicatedQuestion.id,
          content: duplicatedQuestion.content,
          questionType: duplicatedQuestion.questionType,
          options: duplicatedQuestion.options || {},
          correctAnswer: duplicatedQuestion.correctAnswer,
          score: duplicatedQuestion.score || 5,
          difficultyLevel: duplicatedQuestion.difficultyLevel || 3,
          knowledgePoint: duplicatedQuestion.knowledgePoint || '',
          explanation: duplicatedQuestion.explanation || ''
        }

        this.showFullQuestionEditDialog = true
      } catch (e) {
        console.error('复制题目失败', e)
        alert('复制题目失败，请稍后重试: ' + (e.response?.data?.message || e.message))
      }
    },

    closeFullQuestionEditDialog() {
      this.showFullQuestionEditDialog = false
      this.editingFullQuestion = {
        id: null,
        content: '',
        questionType: '',
        options: {},
        correctAnswer: '',
        score: 5,
        difficultyLevel: 3,
        knowledgePoint: '',
        explanation: ''
      }
    },

    // 保存完整题目编辑并添加到试卷
    async saveFullQuestionEdit() {
      try {
        // 1. 更新题目内容
        const questionData = {
          content: this.editingFullQuestion.content,
          questionType: this.editingFullQuestion.questionType,
          options: this.editingFullQuestion.options,
          correctAnswer: this.editingFullQuestion.correctAnswer,
          score: this.editingFullQuestion.score,
          difficultyLevel: this.editingFullQuestion.difficultyLevel,
          knowledgePoint: this.editingFullQuestion.knowledgePoint,
          explanation: this.editingFullQuestion.explanation
        }

        const updateRes = await apiClient.put(`/api/questions/${this.editingFullQuestion.id}`, questionData)
        if (!updateRes.data.success) {
          alert(updateRes.data.message || '更新题目失败')
          return
        }

        // 2. 将更新后的题目添加到当前试卷
        const addRes = await apiClient.post(`/api/papers/${this.selectedPaper.id}/questions`, {
          questionId: this.editingFullQuestion.id,
          score: this.editingFullQuestion.score,
          order: this.paperQuestions.length + 1  // 使用 order 而不是 questionOrder
        })

        if (addRes.data.success) {
          alert('题目已成功编辑并添加到试卷！')
          this.closeFullQuestionEditDialog()
          // 刷新试卷题目列表
          this.loadPaperQuestions()
          // 刷新可用题目列表
          this.loadAvailableQuestions()
        } else {
          alert(addRes.data.message || '添加题目到试卷失败')
        }
      } catch (e) {
        console.error('保存题目失败', e)
        alert('保存题目失败，请稍后重试: ' + (e.response?.data?.message || e.message))
      }
    }
  },
}
</script>

<style scoped>
.exam-paper-management {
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

.search-group input,
.search-group select {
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

.paper-table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.paper-table th,
.paper-table td {
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  vertical-align: top;
}

.paper-table th {
  background: #f5f7fa;
  text-align: left;
  font-weight: 600;
}

.center {
  text-align: center;
}

.title-cell {
  max-width: 300px;
}

.title-text {
  font-weight: 500;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.description-text {
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.draft {
  background: #f5f7fa;
  color: #909399;
}

.status-badge.published {
  background: #e1f3d8;
  color: #67c23a;
}

.status-badge.disabled {
  background: #fef0f0;
  color: #f56c6c;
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

.edit-btn {
  background: #ecf5ff;
  color: #409eff;
  border-color: #d9ecff;
}

.view-btn {
  background: #f0f9eb;
  color: #67c23a;
  border-color: #e1f3d8;
}

.publish-btn {
  background: #e1f3d8;
  color: #67c23a;
  border-color: #c2e7b0;
}

.unpublish-btn {
  background: #f5f7fa;
  color: #909399;
  border-color: #e4e7ed;
}

.disable-btn {
  background: #fef0f0;
  color: #f56c6c;
  border-color: #fbc4c4;
}

.enable-btn {
  background: #ecf5ff;
  color: #409eff;
  border-color: #d9ecff;
}

.danger-btn {
  background: #fef0f0;
  color: #f56c6c;
  border-color: #fbc4c4;
}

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
  max-width: 1200px;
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

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-weight: 500;
  color: #303133;
}

.form-group input,
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 8px 12px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.required {
  color: #f56c6c;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.cancel-btn {
  padding: 6px 12px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
  cursor: pointer;
}

.dialog-footer .primary-btn {
  padding: 6px 16px;
}

/* 试卷题目管理 */
.paper-questions-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.paper-questions-container {
  display: flex;
  gap: 16px;
  height: 60vh;
}

.available-questions-panel,
.paper-questions-panel {
  flex: 1;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.available-questions-panel h4,
.paper-questions-panel h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
}

.available-questions-list,
.paper-questions-list {
  flex: 1;
  overflow-y: auto;
}

.available-question-item,
.paper-question-item {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.available-question-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.question-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 12px;
  color: #909399;
}

.question-id {
  font-weight: 600;
}

.question-type {
  background: #ecf5ff;
  color: #409eff;
  padding: 2px 6px;
  border-radius: 4px;
}

.question-score {
  font-weight: 600;
  color: #e6a23c;
}

.question-content {
  margin-bottom: 8px;
  font-size: 13px;
  color: #303133;
  max-height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.question-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.question-footer button {
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 11px;
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
  cursor: pointer;
}

.remove-question-btn {
  background: #fef0f0 !important;
  color: #f56c6c !important;
  border-color: #fbc4c4 !important;
}

.edit-question-btn {
  background: #ecf5ff !important;
  color: #409eff !important;
  border-color: #d9ecff !important;
}

.no-questions {
  text-align: center;
  color: #909399;
  padding: 20px;
}

.question-preview {
  padding: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 13px;
  color: #303133;
}

/* 统计相关样式 */
.stats-btn {
  background: #67c23a !important;
  color: #fff !important;
  border-color: #67c23a !important;
}

.stats-btn:hover {
  background: #85ce61 !important;
}

.stats-loading {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.stats-container {
  padding: 20px 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
}

.stat-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  border: 1px solid #ebeef5;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #409eff;
}

.stats-empty {
  text-align: center;
  padding: 40px;
  color: #909399;
}

/* 复制并编辑按钮样式 */
.duplicate-edit-btn {
  padding: 4px 8px;
  font-size: 13px;
  background: #67c23a;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  margin-left: 4px;
}

.duplicate-edit-btn:hover {
  background: #85ce61;
}

/* 只读文本样式 */
.readonly-text {
  padding: 8px 12px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
}
</style>
