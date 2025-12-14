<template>
  <div class="exam-question-management">
    <h1 class="page-title">题目管理</h1>

    <div class="toolbar">
      <div class="search-group">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="按题目内容搜索..."
          @keyup.enter="loadQuestions"
        />
        <select v-model="filterType" @change="loadQuestions">
          <option value="all">全部类型</option>
          <option value="SINGLE_CHOICE">单选题</option>
          <option value="MULTIPLE_CHOICE">多选题</option>
          <option value="TRUE_FALSE">判断题</option>
          <option value="FILL_BLANK">填空题</option>
          <option value="SHORT_ANSWER">简答题</option>
        </select>
        <button @click="loadQuestions">搜索</button>
        <button v-if="searchKeyword || filterType !== 'all'" class="link-btn" @click="resetFilters">重置</button>
      </div>
      <div class="action-group">
        <button class="primary-btn" @click="showAddQuestionDialog">添加题目</button>
      </div>
    </div>

    <table class="question-table">
      <thead>
        <tr>
          <th style="width: 60px;">ID</th>
          <th>题目内容</th>
          <th style="width: 120px;">类型</th>
          <th style="width: 80px;">难度</th>
          <th style="width: 120px;">分值</th>
          <th style="width: 120px;">知识点</th>
          <th style="width: 120px;">状态</th>
          <th style="width: 120px;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="8" class="center">
            加载中...
          </td>
        </tr>
        <tr v-else-if="questions.length === 0">
          <td colspan="8" class="center">
            暂无题目
          </td>
        </tr>
        <tr v-for="question in questions" :key="question.id">
          <td>{{ question.id }}</td>
          <td class="content-cell">
            <div class="content-preview" v-html="getQuestionPreview(question.content)"></div>
          </td>
          <td>{{ getQuestionTypeName(question.questionType) }}</td>
          <td>{{ question.difficultyLevel || '-' }}</td>
          <td>{{ question.score || 0 }}</td>
          <td class="knowledge-cell">{{ question.knowledgePoint || '-' }}</td>
          <td>
            <span :class="['status-badge', question.isActive ? 'active' : 'inactive']">
              {{ question.isActive ? '启用' : '禁用' }}
            </span>
          </td>
          <td>
            <div class="action-buttons">
              <button class="edit-btn" @click="showEditQuestionDialog(question)">编辑</button>
              <button :class="['status-btn', question.isActive ? 'disable-btn' : 'enable-btn']"
                      @click="toggleQuestionStatus(question)">
                {{ question.isActive ? '禁用' : '启用' }}
              </button>
              <button class="danger-btn" @click="confirmDeleteQuestion(question.id)">删除</button>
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

    <!-- 添加/编辑题目对话框 -->
    <div v-if="showQuestionDialog" class="dialog-overlay">
      <div class="dialog-content">
        <div class="dialog-header">
          <h3>{{ editingQuestion ? '编辑题目' : '添加题目' }}</h3>
          <button class="close-btn" @click="closeQuestionDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveQuestion">
            <div class="form-group">
              <label>题目类型 <span class="required">*</span></label>
              <select v-model="formData.questionType" required>
                <option value="SINGLE_CHOICE">单选题</option>
                <option value="MULTIPLE_CHOICE">多选题</option>
                <option value="TRUE_FALSE">判断题</option>
                <option value="FILL_BLANK">填空题</option>
                <option value="SHORT_ANSWER">简答题</option>
              </select>
            </div>

            <div class="form-group">
              <label>题目内容 <span class="required">*</span></label>
              <textarea v-model="formData.content" rows="4" placeholder="请输入题目内容" required></textarea>
            </div>

            <div class="form-group" v-if="formData.questionType === 'SINGLE_CHOICE' || formData.questionType === 'MULTIPLE_CHOICE'">
              <label>选项 <span class="required">*</span></label>
              <div class="options-group">
                <div v-for="(option, index) in formData.options" :key="index" class="option-item">
                  <input
                    type="text"
                    v-model="option.value"
                    :placeholder="`选项${String.fromCharCode(65 + index)}`"
                    required
                  />
                  <button type="button" class="remove-option-btn" @click="removeOption(index)" :disabled="formData.options.length <= 2">删除</button>
                </div>
                <button type="button" class="add-option-btn" @click="addOption">添加选项</button>
              </div>
            </div>

            <div class="form-group">
              <label>正确答案 <span class="required">*</span></label>
              <input
                v-model="formData.correctAnswer"
                type="text"
                placeholder="请输入正确答案"
                required
              />
              <small v-if="formData.questionType === 'MULTIPLE_CHOICE'">多选题答案请用逗号分隔，如：A,B,C</small>
            </div>

            <div class="form-group">
              <label>答案解析</label>
              <textarea v-model="formData.explanation" rows="3" placeholder="请输入答案解析"></textarea>
            </div>

            <div class="form-group">
              <label>难度等级</label>
              <select v-model="formData.difficultyLevel">
                <option value="1">1 (简单)</option>
                <option value="2">2 (较简单)</option>
                <option value="3">3 (中等)</option>
                <option value="4">4 (较难)</option>
                <option value="5">5 (困难)</option>
              </select>
            </div>

            <div class="form-group">
              <label>知识点</label>
              <input
                v-model="formData.knowledgePoint"
                type="text"
                placeholder="请输入知识点，如：计算机网络"
              />
            </div>

            <div class="form-group">
              <label>分值</label>
              <input
                v-model.number="formData.score"
                type="number"
                min="0"
                step="1"
                placeholder="请输入题目分值"
              />
            </div>

            <div class="form-group">
              <label>状态</label>
              <div class="radio-group">
                <label>
                  <input v-model="formData.isActive" type="radio" value="true" />
                  启用
                </label>
                <label>
                  <input v-model="formData.isActive" type="radio" value="false" />
                  禁用
                </label>
              </div>
            </div>

            <div class="dialog-footer">
              <button type="button" class="cancel-btn" @click="closeQuestionDialog">取消</button>
              <button type="submit" class="primary-btn">{{ editingQuestion ? '保存修改' : '添加题目' }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import apiClient from '../../api/request'

export default {
  name: 'ExamQuestionManagement',
  data() {
    return {
      loading: false,
      questions: [],
      searchKeyword: '',
      filterType: 'all',
      currentPage: 1,
      pageSize: 20,
      totalPages: 1,
      showQuestionDialog: false,
      editingQuestion: false,
      formData: {
        questionType: 'SINGLE_CHOICE',
        content: '',
        options: [
          { key: 'A', value: '' },
          { key: 'B', value: '' }
        ],
        correctAnswer: '',
        explanation: '',
        difficultyLevel: 3,
        knowledgePoint: '',
        score: 10,
        isActive: true
      }
    }
  },
  created() {
    this.loadQuestions()
  },
  methods: {
    async loadQuestions() {
      this.loading = true
      try {
        let url = `/api/questions?page=${this.currentPage - 1}&size=${this.pageSize}`
        if (this.searchKeyword) {
          url += `&keyword=${encodeURIComponent(this.searchKeyword)}`
        }
        if (this.filterType !== 'all') {
          url += `&type=${this.filterType}`
        }
        // 使用 apiClient 而不是 fetch，以便自动设置 X-User-Id header
        const res = await apiClient.get(url)
        const data = res.data
        if (data.success) {
          this.questions = data.content || []
          this.totalPages = data.totalPages || 1
        } else {
          // 如果是权限错误，不显示 alert，只记录日志
          if (data.message && data.message.includes('Unauthorized')) {
            console.error('权限不足:', data.message)
            // 路由守卫应该已经拦截了，但如果还是到了这里，重定向到首页
            this.$router.push('/')
          } else {
            alert(data.message || '获取题目列表失败')
          }
        }
      } catch (e) {
        console.error('加载题目列表失败', e)
        // 如果是权限错误，不显示 alert
        if (e.response?.data?.message && e.response.data.message.includes('Unauthorized')) {
          console.error('权限不足:', e.response.data.message)
          this.$router.push('/')
        } else {
          alert('加载题目列表失败，请稍后重试')
        }
      } finally {
        this.loading = false
      }
    },
    resetFilters() {
      this.searchKeyword = ''
      this.filterType = 'all'
      this.loadQuestions()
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
    getQuestionPreview(content) {
      if (!content) return ''
      const text = content.length > 100 ? content.substring(0, 100) + '...' : content
      return text
    },
    showAddQuestionDialog() {
      this.editingQuestion = false
      this.formData = {
        questionType: 'SINGLE_CHOICE',
        content: '',
        options: [
          { key: 'A', value: '' },
          { key: 'B', value: '' }
        ],
        correctAnswer: '',
        explanation: '',
        difficultyLevel: 3,
        knowledgePoint: '',
        score: 10,
        isActive: true
      }
      this.showQuestionDialog = true
    },
    showEditQuestionDialog(question) {
      this.editingQuestion = true
      this.formData = {
        questionType: question.questionType,
        content: question.content,
        options: question.options ? Object.entries(question.options).map(([key, value]) => ({ key, value })) : [],
        correctAnswer: question.correctAnswer,
        explanation: question.explanation,
        difficultyLevel: question.difficultyLevel,
        knowledgePoint: question.knowledgePoint,
        score: question.score,
        isActive: question.isActive
      }
      // 确保选择题有至少两个选项
      if ((question.questionType === 'SINGLE_CHOICE' || question.questionType === 'MULTIPLE_CHOICE') && this.formData.options.length < 2) {
        this.formData.options = [
          { key: 'A', value: '' },
          { key: 'B', value: '' }
        ]
      }
      this.showQuestionDialog = true
    },
    closeQuestionDialog() {
      this.showQuestionDialog = false
    },
    addOption() {
      const nextKey = String.fromCharCode(65 + this.formData.options.length)
      this.formData.options.push({ key: nextKey, value: '' })
    },
    removeOption(index) {
      if (this.formData.options.length <= 2) {
        return
      }
      this.formData.options.splice(index, 1)
    },
    async saveQuestion() {
      try {
        // 将options转换为对象格式
        const optionsObj = {}
        this.formData.options.forEach(option => {
          if (option.key && option.value) {
            optionsObj[option.key] = option.value
          }
        })

        const questionData = {
          ...this.formData,
          options: optionsObj
        }

        let url = '/api/questions'
        let method = 'POST'
        if (this.editingQuestion) {
          url += `/${this.questions.find(q => q.content === this.formData.content).id}`
          method = 'PUT'
        }

        const res = await fetch(url, {
          method,
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(questionData)
        })

        const data = await res.json()
        if (data.success) {
          alert(this.editingQuestion ? '题目修改成功' : '题目添加成功')
          this.closeQuestionDialog()
          this.loadQuestions()
        } else {
          alert(data.message || '操作失败')
        }
      } catch (e) {
        console.error('保存题目失败', e)
        alert('保存题目失败，请稍后重试')
      }
    },
    async toggleQuestionStatus(question) {
      try {
        const res = await fetch(`/api/questions/${question.id}/status`, {
          method: 'PATCH',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({ isActive: !question.isActive })
        })

        const data = await res.json()
        if (data.success) {
          question.isActive = !question.isActive
          alert(question.isActive ? '题目已启用' : '题目已禁用')
        } else {
          alert(data.message || '操作失败')
        }
      } catch (e) {
        console.error('切换题目状态失败', e)
        alert('切换题目状态失败，请稍后重试')
      }
    },
    async confirmDeleteQuestion(id) {
      if (!confirm('确定要删除该题目吗？该操作不可恢复。')) {
        return
      }
      try {
        const res = await fetch(`/api/questions/${id}`, {
          method: 'DELETE'
        })

        const data = await res.json()
        if (data.success) {
          alert('题目删除成功')
          this.loadQuestions()
        } else {
          alert(data.message || '删除失败')
        }
      } catch (e) {
        console.error('删除题目失败', e)
        alert('删除题目失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.exam-question-management {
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

.question-table {
  width: 100%;
  border-collapse: collapse;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.question-table th,
.question-table td {
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
  font-size: 14px;
  vertical-align: top;
}

.question-table th {
  background: #f5f7fa;
  text-align: left;
  font-weight: 600;
}

.center {
  text-align: center;
}

.content-cell {
  max-width: 400px;
}

.content-preview {
  max-height: 50px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  color: #606266;
}

.knowledge-cell {
  max-width: 150px;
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

.status-badge.active {
  background: #e1f3d8;
  color: #67c23a;
}

.status-badge.inactive {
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

.status-btn {
  background: #f5f7fa;
  color: #606266;
  border-color: #ebeef5;
}

.disable-btn:hover {
  background: #fef0f0;
  color: #f56c6c;
  border-color: #fbc4c4;
}

.enable-btn:hover {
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

.required {
  color: #f56c6c;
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

.options-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-item input {
  flex: 1;
}

.remove-option-btn,
.add-option-btn {
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  background: #f5f7fa;
  color: #606266;
  cursor: pointer;
  font-size: 12px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-group label {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  font-weight: normal;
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
</style>
