<template>
  <div class="question-management">
    <h1 class="page-title">用户提问管理</h1>

    <div class="toolbar">
      <div class="search-group">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="按标题或内容搜索问题..."
          @keyup.enter="loadQuestions"
        />
        <button @click="loadQuestions">搜索</button>
        <button v-if="searchKeyword" class="link-btn" @click="resetSearch">重置</button>
      </div>
      <div class="filter-group">
        <select v-model="filterType" @change="loadQuestions">
          <option value="latest">最新</option>
          <option value="hot">热门</option>
          <option value="unsolved">未解决</option>
          <option value="solved">已解决</option>
        </select>
      </div>
    </div>

    <table class="question-table">
      <thead>
        <tr>
          <th style="width: 60px;">ID</th>
          <th style="width: 260px;">标题</th>
          <th>内容摘要</th>
          <th style="width: 120px;">提问者</th>
          <th style="width: 120px;">状态</th>
          <th style="width: 160px;">时间</th>
          <th style="width: 140px;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td colspan="7" class="center">
            加载中...
          </td>
        </tr>
        <tr v-else-if="questions.length === 0">
          <td colspan="7" class="center">
            暂无问题
          </td>
        </tr>
        <tr v-for="q in questions" :key="q.id">
          <td>{{ q.id }}</td>
          <td class="title-cell">
            <div class="title-text" :title="q.title">{{ q.title }}</div>
          </td>
          <td>
            <div
              class="content-preview"
              v-html="getContentPreview(q.content)"
            ></div>
          </td>
          <td>{{ q.user?.name || q.user?.username || '匿名' }}</td>
          <td>
            <span :class="['status-badge', q.isSolved ? 'solved' : 'unsolved']">
              {{ q.isSolved ? '已解决' : '未解决' }}
            </span>
          </td>
          <td>{{ formatDateTime(q.createdAt) }}</td>
          <td>
            <button class="danger-btn" @click="confirmDelete(q.id)">
              删除
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
export default {
  name: 'QuestionManagement',
  data() {
    return {
      loading: false,
      questions: [],
      filterType: 'latest',
      searchKeyword: ''
    }
  },
  created() {
    this.loadQuestions()
  },
  methods: {
    async loadQuestions() {
      this.loading = true
      try {
        let url = `/api/qa/questions?type=${this.filterType}&page=0&size=50`
        if (this.searchKeyword.trim()) {
          url = `/api/qa/questions/search?keyword=${encodeURIComponent(
            this.searchKeyword.trim()
          )}&page=0&size=50`
        }
        const res = await fetch(url)
        const data = await res.json()
        if (data.success) {
          this.questions = data.data || []
        } else {
          alert(data.message || '获取问题列表失败')
        }
      } catch (e) {
        console.error('加载问题列表失败', e)
        alert('加载问题列表失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    resetSearch() {
      this.searchKeyword = ''
      this.loadQuestions()
    },
    getContentPreview(content) {
      if (!content) return ''
      const text = content.length > 150 ? content.substring(0, 150) + '...' : content
      return text
    },
    formatDateTime(str) {
      if (!str) return ''
      try {
        const d = new Date(str)
        return d.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (e) {
        return str
      }
    },
    async confirmDelete(id) {
      if (!confirm(`确定要删除问题 ${id} 吗？该操作不可恢复。`)) {
        return
      }
      try {
        const res = await fetch(`/api/qa/questions/${id}`, {
          method: 'DELETE'
        })
        const data = await res.json()
        if (data.success) {
          alert('删除成功')
          this.loadQuestions()
        } else {
          alert(data.message || '删除失败')
        }
      } catch (e) {
        console.error('删除问题失败', e)
        alert('删除问题失败，请稍后重试')
      }
    }
  }
}
</script>

<style scoped>
.question-management {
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
}

.search-group input {
  padding: 6px 10px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  min-width: 240px;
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

.filter-group select {
  padding: 6px 10px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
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

.title-cell .title-text {
  max-width: 240px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.content-preview {
  max-height: 3.6em;
  overflow: hidden;
  color: #606266;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.status-badge.solved {
  background: #e1f3d8;
  color: #67c23a;
}

.status-badge.unsolved {
  background: #fef0f0;
  color: #f56c6c;
}

.danger-btn {
  padding: 4px 10px;
  border-radius: 4px;
  border: 1px solid #f56c6c;
  background: #fef0f0;
  color: #f56c6c;
  cursor: pointer;
}

.danger-btn:hover {
  background: #f56c6c;
  color: #fff;
}
</style>


